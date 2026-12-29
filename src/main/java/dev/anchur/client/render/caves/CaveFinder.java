package dev.anchur.client.render.caves;

import dev.anchur.client.AnchurClient;
import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Modules;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.class_1937;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_310;
import net.minecraft.class_5455;
import net.minecraft.class_638;

public final class CaveFinder {
   private static final int RATING_RANGE = 6;
   private static final long RATING_EVERY_MS = 4000L;
   private static final int THREADS = Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors() - 2));
   private static final ExecutorService GENERATORS = Executors.newFixedThreadPool(THREADS, r -> {
      Thread t = new Thread(r, "Anchur-Caves-gen");
      t.setDaemon(true);
      t.setPriority(1);
      return t;
   });
   private static final ExecutorService RATER = Executors.newSingleThreadExecutor(r -> {
      Thread t = new Thread(r, "Anchur-Caves-rate");
      t.setDaemon(true);
      t.setPriority(1);
      return t;
   });
   private static volatile CaveFinder.State state;
   private static Future<?> rating;
   private static long lastRating;
   private static long lastCenter = Long.MIN_VALUE;
   private static int lastRange = -1;
   private static volatile boolean loggedError;

   private CaveFinder() {
   }

   private static boolean wanted(class_310 mc) {
      return Modules.LIGHT_FINDER.isEnabled()
         && Settings.lightFinderCaveMode != 0
         && mc.field_1687 != null
         && mc.field_1724 != null
         && mc.field_1687.method_27983() == class_1937.field_25179;
   }

   public static void tick(class_310 mc) {
      if (!wanted(mc)) {
         if (state != null) {
            state = null;
            lastCenter = Long.MIN_VALUE;
         }
      } else {
         long seed = SeedTerrain.parseSeed(Settings.lightFinderCaveSeed);
         CaveFinder.State s = state;
         if (s == null || s.level != mc.field_1687 || s.seed != seed) {
            state = s = new CaveFinder.State(seed, mc.field_1687);
            lastCenter = Long.MIN_VALUE;
            lastRating = 0L;
         }

         int cx = mc.field_1724.method_31477() >> 4;
         int cz = mc.field_1724.method_31479() >> 4;
         int r = Math.max(1, Settings.lightFinderCaveRange);
         long center = CaveColumns.key(cx, cz);
         if (center != lastCenter || r != lastRange) {
            lastCenter = center;
            lastRange = r;
            s.drawOrder = order(cx, cz, r);
            forgetFar(s, cx, cz, r);
         }

         feed(s);
         long now = System.currentTimeMillis();
         if (!Settings.lightFinderCaveRatings) {
            s.caves = List.of();
         } else if (now - lastRating >= 4000L && (rating == null || rating.isDone())) {
            lastRating = now;
            int near = Math.min(r, 6);
            CaveFinder.State st = s;
            rating = RATER.submit(() -> {
               try {
                  Grid g = CaveColumns.fromColumns(k -> columnIfReady(st, k), cx, cz, near, st.bottom, st.height);
                  st.caves = CaveScanner.scan(g, CaveScanner.RATING_CELLS[0]);
               } catch (Throwable var5x) {
                  logOnce(var5x);
               }
            });
         }
      }
   }

   private static long[] order(int cx, int cz, int r) {
      List<long[]> list = new ArrayList<>();

      for (int dx = -r; dx <= r; dx++) {
         for (int dz = -r; dz <= r; dz++) {
            if (dx * dx + dz * dz <= r * r + r) {
               list.add(new long[]{dx * dx + dz * dz, CaveColumns.key(cx + dx, cz + dz)});
            }
         }
      }

      list.sort((a, b) -> Long.compare(a[0], b[0]));
      long[] out = new long[list.size()];

      for (int i = 0; i < out.length; i++) {
         out[i] = list.get(i)[1];
      }

      return out;
   }

   private static void forgetFar(CaveFinder.State s, int cx, int cz, int r) {
      int keepFaces = r + 4;
      int keepColumns = 8;
      s.faces.keySet().removeIf(k -> far(k, cx, cz, keepFaces));
      s.columns.keySet().removeIf(k -> far(k, cx, cz, keepColumns) && s.faces.containsKey(k));
   }

   private static boolean far(long key, int cx, int cz, int r) {
      return Math.abs(CaveColumns.keyX(key) - cx) > r || Math.abs(CaveColumns.keyZ(key) - cz) > r;
   }

   private static void feed(CaveFinder.State s) {
      if (s.columns.size() > 700) {
         int cx = CaveColumns.keyX(lastCenter);
         int cz = CaveColumns.keyZ(lastCenter);
         s.columns
            .keySet()
            .removeIf(
               k -> {
                  int x = CaveColumns.keyX(k);
                  int z = CaveColumns.keyZ(k);
                  return far(k, cx, cz, 8)
                     && s.faces.containsKey(k)
                     && s.faces.containsKey(CaveColumns.key(x + 1, z))
                     && s.faces.containsKey(CaveColumns.key(x - 1, z))
                     && s.faces.containsKey(CaveColumns.key(x, z + 1))
                     && s.faces.containsKey(CaveColumns.key(x, z - 1));
               }
            );
      }

      int room = THREADS * 2 - s.inFlight.get();

      for (long key : s.drawOrder) {
         if (room <= 0) {
            return;
         }

         if (!s.faces.containsKey(key) && s.queued.add(key)) {
            room--;
            s.inFlight.incrementAndGet();
            GENERATORS.execute(() -> {
               try {
                  if (state == s && s.queued.contains(key)) {
                     buildFaces(s, key);
                  }
               } catch (Throwable var7x) {
                  logOnce(var7x);
               } finally {
                  s.queued.remove(key);
                  s.inFlight.decrementAndGet();
               }
            });
         }
      }
   }

   private static void buildFaces(CaveFinder.State s, long key) {
      int x = CaveColumns.keyX(key);
      int z = CaveColumns.keyZ(key);
      byte[] c = column(s, key);
      byte[] w = column(s, CaveColumns.key(x - 1, z));
      byte[] e = column(s, CaveColumns.key(x + 1, z));
      byte[] n = column(s, CaveColumns.key(x, z - 1));
      byte[] so = column(s, CaveColumns.key(x, z + 1));
      int h = s.height;
      s.faces.put(key, new int[][]{CaveWalls.quads(c, w, e, n, so, h, 1), CaveWalls.quads(c, w, e, n, so, h, 4), CaveWalls.quads(c, w, e, n, so, h, 8)});
   }

   private static byte[] column(CaveFinder.State s, long key) {
      FutureTask<byte[]> task = new FutureTask<>(() -> CaveColumns.seedColumn(s.terrain(), CaveColumns.keyX(key), CaveColumns.keyZ(key), s.height));
      FutureTask<byte[]> existing = s.columns.putIfAbsent(key, task);
      if (existing == null) {
         task.run();
         existing = task;
      }

      try {
         return existing.get();
      } catch (Exception var6) {
         s.columns.remove(key, existing);
         throw new IllegalStateException("chunk generation failed", var6);
      }
   }

   private static byte[] columnIfReady(CaveFinder.State s, long key) {
      FutureTask<byte[]> t = s.columns.get(key);
      if (t != null && t.isDone()) {
         try {
            return t.get();
         } catch (Exception var5) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static void logOnce(Throwable t) {
      if (!loggedError) {
         loggedError = true;
         AnchurClient.LOGGER.error("Light Finder caves failed", t);
      }
   }

   public static long[] drawOrder() {
      CaveFinder.State s = state;
      return s == null ? new long[0] : s.drawOrder;
   }

   public static int[][] faces(long key) {
      CaveFinder.State s = state;
      return s == null ? null : s.faces.get(key);
   }

   public static int worldBottom() {
      CaveFinder.State s = state;
      return s == null ? 0 : s.bottom;
   }

   public static List<CaveScanner.Cave> caves() {
      CaveFinder.State s = state;
      return s == null ? List.of() : s.caves;
   }

   public static int[] devCompare(class_638 level, int cx, int cz) {
      CaveFinder.State s = state;
      if (s == null) {
         return null;
      } else {
         class_2818 real = level.method_2935().method_12126(cx, cz, false);
         if (real == null) {
            return null;
         } else {
            byte[] seedCol = column(s, CaveColumns.key(cx, cz));
            class_2826[] sections = real.method_12006();
            int match = 0;
            int total = 0;

            for (int y = 0; y < Math.min(s.height, 40 - s.bottom); y++) {
               class_2826 sec = sections[y >> 4];

               for (int z = 0; z < 16; z++) {
                  for (int x = 0; x < 16; x++) {
                     byte a = sec != null && !sec.method_38292() ? CaveColumns.classify(sec.method_12254(x, y & 15, z)) : 2;
                     byte b = seedCol[(y * 16 + z) * 16 + x];
                     if (a == 1 == (b == 1)) {
                        match++;
                     }

                     total++;
                  }
               }
            }

            return new int[]{match, total};
         }
      }
   }

   public static int readyChunks() {
      CaveFinder.State s = state;
      return s == null ? 0 : s.faces.size();
   }

   private static final class State {
      final long seed;
      final class_638 level;
      final class_5455 registries;
      final int bottom;
      final int height;
      final Map<Long, int[][]> faces = new ConcurrentHashMap<>();
      final Map<Long, FutureTask<byte[]>> columns = new ConcurrentHashMap<>();
      final Set<Long> queued = ConcurrentHashMap.newKeySet();
      final AtomicInteger inFlight = new AtomicInteger();
      volatile SeedTerrain terrain;
      volatile List<CaveScanner.Cave> caves = List.of();
      volatile long[] drawOrder = new long[0];

      State(long seed, class_638 level) {
         this.seed = seed;
         this.level = level;
         this.registries = level.method_30349();
         this.bottom = level.method_31607();
         this.height = level.method_31605();
      }

      synchronized SeedTerrain terrain() {
         if (this.terrain == null) {
            this.terrain = new SeedTerrain(this.seed, this.registries, this.bottom, this.height);
         }

         return this.terrain;
      }
   }
}
