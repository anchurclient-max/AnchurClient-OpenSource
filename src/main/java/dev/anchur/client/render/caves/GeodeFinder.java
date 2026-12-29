package dev.anchur.client.render.caves;

import dev.anchur.client.AnchurClient;
import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Modules;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import net.minecraft.class_1937;
import net.minecraft.class_1959;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2919;
import net.minecraft.class_310;
import net.minecraft.class_3481;
import net.minecraft.class_3611;
import net.minecraft.class_5281;
import net.minecraft.class_5455;
import net.minecraft.class_638;
import net.minecraft.class_6673;
import net.minecraft.class_6677;
import net.minecraft.class_6796;
import net.minecraft.class_6812;
import net.minecraft.class_6880;
import net.minecraft.class_7510;
import net.minecraft.class_7924;
import net.minecraft.class_7510.class_6827;

public final class GeodeFinder {
   public static final int MAX_Y = 0;
   public static final int RANGE = 8;
   public static int devMaxY = 0;
   private static final int THREADS = 2;
   private static final ExecutorService POOL = Executors.newFixedThreadPool(2, r -> {
      Thread t = new Thread(r, "Anchur-Geodes");
      t.setDaemon(true);
      t.setPriority(1);
      return t;
   });
   private static final GeodeFinder.Geode NONE = new GeodeFinder.Geode(0, Integer.MIN_VALUE, 0, 0, 0, 0);
   private static volatile GeodeFinder.State state;
   private static long lastCenter = Long.MIN_VALUE;
   private static int lastRange = -1;
   private static volatile boolean loggedError;
   private static final int CHECK_LEAST = 16;
   private static final int CHECK_MOST = 36;

   private GeodeFinder() {
   }

   private static boolean wanted(class_310 mc) {
      return (Modules.SUS_CHUNK_FINDER.isEnabled() && Settings.susChunkSeedGeodes || Modules.SUS_CHUNK_V2.isEnabled())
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
         GeodeFinder.State s = state;
         if (s == null || s.level != mc.field_1687 || s.seed != seed) {
            state = s = new GeodeFinder.State(seed, mc.field_1687);
            lastCenter = Long.MIN_VALUE;
         }

         int cx = mc.field_1724.method_31477() >> 4;
         int cz = mc.field_1724.method_31479() >> 4;
         int r = 8;
         long center = CaveColumns.key(cx, cz);
         if (center != lastCenter || r != lastRange) {
            lastCenter = center;
            lastRange = r;
            s.order = order(cx, cz, r);
            int keep = r + 4;
            s.done.keySet().removeIf(k -> far(k, cx, cz, keep));
            s.columns.keySet().removeIf(k -> far(k, cx, cz, keep + 1));
         }

         if (s.columns.size() > 400) {
            s.columns.clear();
         }

         int room = 4 - s.inFlight.get();
         if (s.verdict == 0) {
            for (int i = 0; i < s.order.length && room > 0 && s.compared.size() < 36; i += 7) {
               long key = s.order[i];
               if (!s.compared.contains(key)) {
                  class_2818 ch = mc.field_1687.method_2935().method_12126(CaveColumns.keyX(key), CaveColumns.keyZ(key), false);
                  if (ch != null) {
                     s.compared.add(key);
                     room--;
                     s.inFlight.incrementAndGet();
                     GeodeFinder.State st = s;
                     POOL.execute(() -> {
                        try {
                           if (state == st) {
                              compare(st, ch, key);
                           }
                        } catch (Throwable var8) {
                           judge(st, 0);
                           if (!loggedError) {
                              loggedError = true;
                              AnchurClient.LOGGER.error("Seed check failed", var8);
                           }
                        } finally {
                           st.inFlight.decrementAndGet();
                        }
                     });
                  }
               }
            }
         }

         for (long key : s.order) {
            if (room <= 0) {
               break;
            }

            if (!s.done.containsKey(key) && s.queued.add(key)) {
               room--;
               s.inFlight.incrementAndGet();
               GeodeFinder.State st = s;
               POOL.execute(() -> {
                  try {
                     if (state == st) {
                        st.done.put(key, decorate(st, CaveColumns.keyX(key), CaveColumns.keyZ(key)));
                     }
                  } catch (Throwable var7x) {
                     st.done.put(key, NONE);
                     if (!loggedError) {
                        loggedError = true;
                        AnchurClient.LOGGER.error("Seed geodes failed", var7x);
                     }
                  } finally {
                     st.queued.remove(key);
                     st.inFlight.decrementAndGet();
                  }
               });
            }
         }
      }
   }

   private static void compare(GeodeFinder.State s, class_2818 ch, long key) {
      s.init();
      byte[] col = column(s, key);
      class_2826[] secs = ch.method_12006();
      int hits = 0;

      for (int i = 0; i < 16; i++) {
         int x = (i & 3) * 4 + 2;
         int z = (i >> 2) * 4 + 2;
         int top = s.height - 1;

         while (top > 0 && col[(top * 16 + z) * 16 + x] != 1) {
            top--;
         }

         if (Math.abs(realTop(secs, x, z) - top) <= 1) {
            hits++;
         }
      }

      judge(s, hits);
   }

   private static int realTop(class_2826[] secs, int x, int z) {
      for (int i = secs.length - 1; i >= 0; i--) {
         if (!secs[i].method_38292()) {
            for (int y = 15; y >= 0; y--) {
               class_2680 st = secs[i].method_12254(x, y, z);
               if (!st.method_26215()
                  && !st.method_26164(class_3481.field_15503)
                  && !st.method_26164(class_3481.field_15475)
                  && !st.method_27852(class_2246.field_10477)
                  && !st.method_27852(class_2246.field_10295)
                  && CaveColumns.classify(st) == 1) {
                  return i * 16 + y;
               }
            }
         }
      }

      return 0;
   }

   private static void judge(GeodeFinder.State s, int hits) {
      int m = s.matches.addAndGet(hits);
      int n = s.checked.incrementAndGet();
      if (s.verdict == 0) {
         if (n >= 16 && m * 100 >= n * 16 * 40) {
            s.verdict = 1;
         } else if (n >= 36) {
            s.verdict = -1;
         }

         if (s.verdict != 0) {
            AnchurClient.LOGGER.info("Seed check: {} ({}/{} surface columns match)", new Object[]{s.verdict > 0 ? "fits" : "doesn't fit", m, n * 16});
         }
      }
   }

   public static int verdict(class_310 mc) {
      if (mc.field_1687 == null) {
         return 0;
      } else if (mc.field_1687.method_27983() != class_1937.field_25179) {
         return -1;
      } else {
         GeodeFinder.State s = state;
         return s != null && s.level == mc.field_1687 ? s.verdict : 0;
      }
   }

   private static long[] order(int cx, int cz, int r) {
      List<long[]> list = new ArrayList<>();

      for (int dx = -r; dx <= r; dx++) {
         for (int dz = -r; dz <= r; dz++) {
            list.add(new long[]{dx * dx + dz * dz, CaveColumns.key(cx + dx, cz + dz)});
         }
      }

      list.sort((a, b) -> Long.compare(a[0], b[0]));
      long[] out = new long[list.size()];

      for (int i = 0; i < out.length; i++) {
         out[i] = list.get(i)[1];
      }

      return out;
   }

   private static boolean far(long key, int cx, int cz, int r) {
      return Math.abs(CaveColumns.keyX(key) - cx) > r || Math.abs(CaveColumns.keyZ(key) - cz) > r;
   }

   private static GeodeFinder.Geode decorate(GeodeFinder.State s, int cx, int cz) {
      s.init();
      class_2919 random = new class_2919(new class_6677(class_6673.method_39001()));
      long decoration = random.method_12661(s.seed, cx << 4, cz << 4);
      random.method_12664(decoration, s.index, s.step);
      GeodeFinder.FakeLevel fake = new GeodeFinder.FakeLevel(s);
      class_5281 level = (class_5281)Proxy.newProxyInstance(class_5281.class.getClassLoader(), new Class[]{class_5281.class}, fake);
      boolean placed = s.geode.method_39650(level, s.terrain.generator(), random, new class_2338(cx << 4, s.bottom, cz << 4));
      if (placed && fake.writes != 0L) {
         long n = fake.budding > 0 ? fake.budding : fake.writes;
         return new GeodeFinder.Geode(
            (int)Math.floorDiv(fake.sx, n), (int)Math.floorDiv(fake.sy, n), (int)Math.floorDiv(fake.sz, n), fake.budding, fake.faces(), fake.natural()
         );
      } else {
         return NONE;
      }
   }

   private static byte[] column(GeodeFinder.State s, long key) {
      FutureTask<byte[]> task = new FutureTask<>(() -> CaveColumns.seedColumn(s.terrain, CaveColumns.keyX(key), CaveColumns.keyZ(key), s.height));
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

   public static List<GeodeFinder.Geode> geodes(int maxY) {
      GeodeFinder.State s = state;
      if (s == null) {
         return List.of();
      } else {
         List<GeodeFinder.Geode> out = new ArrayList<>();

         for (GeodeFinder.Geode g : s.done.values()) {
            if (g != NONE && g.y() <= maxY) {
               out.add(g);
            }
         }

         return out;
      }
   }

   public static int doneChunks() {
      GeodeFinder.State s = state;
      return s == null ? 0 : s.done.size();
   }

   private static final class FakeLevel implements InvocationHandler {
      private final GeodeFinder.State s;
      private final Map<Long, class_2680> written = new HashMap<>();
      private final Map<Long, byte[]> cols = new HashMap<>();
      long sx;
      long sy;
      long sz;
      long writes;
      int budding;
      private static final Map<Method, String> ROUTE = new HashMap<>();

      FakeLevel(GeodeFinder.State s) {
         this.s = s;
      }

      int faces() {
         int faces = 0;

         for (Entry<Long, class_2680> e : this.written.entrySet()) {
            if (e.getValue().method_27852(class_2246.field_27160)) {
               class_2338 p = class_2338.method_10092(e.getKey());

               for (class_2350 d : class_2350.values()) {
                  class_2680 o = this.at(p.method_10093(d));
                  if (o.method_26215()
                     || o.method_27852(class_2246.field_10382)
                     || o.method_27852(class_2246.field_27161)
                     || o.method_27852(class_2246.field_27162)
                     || o.method_27852(class_2246.field_27163)
                     || o.method_27852(class_2246.field_27164)) {
                     faces++;
                  }
               }
            }
         }

         return faces;
      }

      int natural() {
         int halves = 0;

         for (class_2680 st : this.written.values()) {
            halves += st.method_27852(class_2246.field_27161) ? 2 : (st.method_27852(class_2246.field_27162) ? 1 : 0);
         }

         return halves / 2;
      }

      private class_2680 at(class_2338 pos) {
         class_2680 w = this.written.get(pos.method_10063());
         if (w != null) {
            return w;
         } else {
            int y = pos.method_10264() - this.s.bottom;
            if (y < 0 || y >= this.s.height) {
               return class_2246.field_10124.method_9564();
            } else if (y == 0) {
               return class_2246.field_9987.method_9564();
            } else {
               long key = CaveColumns.key(pos.method_10263() >> 4, pos.method_10260() >> 4);
               byte[] col = this.cols.computeIfAbsent(key, k -> GeodeFinder.column(this.s, k));

               return switch (col[(y * 16 + (pos.method_10260() & 15)) * 16 + (pos.method_10263() & 15)]) {
                  case 1 -> pos.method_10264() < 0 ? class_2246.field_28888.method_9564() : class_2246.field_10340.method_9564();
                  default -> class_2246.field_10124.method_9564();
                  case 3 -> class_2246.field_10382.method_9564();
                  case 4 -> class_2246.field_10164.method_9564();
               };
            }
         }
      }

      private static Object zero(Class<?> t) {
         if (t == int.class) {
            return 0;
         } else if (t == long.class) {
            return 0L;
         } else if (t == boolean.class) {
            return false;
         } else if (t == float.class) {
            return 0.0F;
         } else {
            return t == double.class ? 0.0 : null;
         }
      }

      @Override
      public Object invoke(Object proxy, Method m, Object[] a) {
         if (a == null) {
            boolean var10000 = false;
         } else {
            int var10 = a.length;
         }

         String name = ROUTE.get(m);
         if (name == null) {
            name = m.getName();
         }

         switch (name) {
            case "getMinY":
               return this.s.bottom;
            case "getHeight":
               return this.s.height;
            case "getSeed":
               return this.s.seed;
            case "getBiome":
               return this.s.terrain.biomeAt((class_2338)a[0]);
            case "ensureCanWrite":
               return true;
            case "getBlockState":
               return this.at((class_2338)a[0]);
            case "getFluidState":
               return this.at((class_2338)a[0]).method_26227();
            case "isStateAtPosition":
               return ((Predicate)a[1]).test(this.at((class_2338)a[0]));
            case "setBlock":
               class_2338 p = (class_2338)a[0];
               class_2680 st = (class_2680)a[1];
               this.written.put(p.method_10063(), st);
               if (!st.method_26215()) {
                  this.writes++;
                  if (st.method_27852(class_2246.field_27160)) {
                     if (this.budding == 0) {
                        this.sx = this.sy = this.sz = 0L;
                     }

                     this.budding++;
                  }

                  if (this.budding == 0 || st.method_27852(class_2246.field_27160)) {
                     this.sx = this.sx + p.method_10263();
                     this.sy = this.sy + p.method_10264();
                     this.sz = this.sz + p.method_10260();
                  }
               }

               return true;
            case "scheduleTick":
               return null;
            case "hashCode":
               return System.identityHashCode(proxy);
            case "equals":
               return proxy == a[0];
            case "toString":
               return "GeodeLevel";
            default:
               throw new UnsupportedOperationException("seed geodes: " + m);
         }
      }

      static {
         String[] label = new String[]{""};
         class_5281 probe = (class_5281)Proxy.newProxyInstance(class_5281.class.getClassLoader(), new Class[]{class_5281.class}, (p, m, a) -> {
            ROUTE.put(m, label[0]);
            return zero(m.getReturnType());
         });
         label[0] = "getMinY";
         probe.method_31607();
         label[0] = "getHeight";
         probe.method_31605();
         label[0] = "getSeed";
         probe.method_8412();
         label[0] = "getBiome";
         probe.method_23753(null);
         label[0] = "ensureCanWrite";
         probe.method_37368(null);
         label[0] = "getBlockState";
         probe.method_8320(null);
         label[0] = "getFluidState";
         probe.method_8316(null);
         label[0] = "isStateAtPosition";
         probe.method_16358(null, null);
         label[0] = "setBlock";
         probe.method_8652(null, null, 0);
         probe.method_30092(null, null, 0, 0);
         label[0] = "scheduleTick";
         probe.method_64310(null, (class_2248)null, 0);
         probe.method_64311(null, (class_2248)null, 0, null);
         probe.method_64312(null, (class_3611)null, 0);
         probe.method_64313(null, (class_3611)null, 0, null);
      }
   }

   public record Geode(int x, int y, int z, int budding, int faces, int natural) {
   }

   private static final class State {
      final long seed;
      final class_638 level;
      final class_5455 registries;
      final int bottom;
      final int height;
      final Map<Long, GeodeFinder.Geode> done = new ConcurrentHashMap<>();
      final Map<Long, FutureTask<byte[]>> columns = new ConcurrentHashMap<>();
      final Set<Long> queued = ConcurrentHashMap.newKeySet();
      final AtomicInteger inFlight = new AtomicInteger();
      volatile long[] order = new long[0];
      private SeedTerrain terrain;
      private class_6796 geode;
      private int index;
      private int step;
      final Set<Long> compared = ConcurrentHashMap.newKeySet();
      final AtomicInteger checked = new AtomicInteger();
      final AtomicInteger matches = new AtomicInteger();
      volatile int verdict;

      State(long seed, class_638 level) {
         this(seed, level, level.method_30349(), level.method_31607(), level.method_31605());
      }

      State(long seed, class_638 level, class_5455 registries, int bottom, int height) {
         this.seed = seed;
         this.level = level;
         this.registries = registries;
         this.bottom = bottom;
         this.height = height;
      }

      synchronized void init() {
         if (this.terrain == null) {
            SeedTerrain t = new SeedTerrain(this.seed, this.registries, this.bottom, this.height);
            class_6796 g = (class_6796)SeedTerrain.lookup().method_46762(class_7924.field_41245).method_46747(class_6812.field_35996).comp_349();
            List<class_6880<class_1959>> biomes = List.copyOf(t.biomeSource().method_28443());
            List<class_6827> steps = class_7510.method_44210(biomes, b -> ((class_1959)b.comp_349()).method_30970().method_30983(), true);

            for (int s = 0; s < steps.size(); s++) {
               int i = steps.get(s).comp_303().indexOf(g);
               if (i >= 0) {
                  this.step = s;
                  this.index = i;
                  break;
               }
            }

            this.geode = g;
            this.terrain = t;
            AnchurClient.LOGGER.info("Seed geodes ready (feature {} in step {})", this.index, this.step);
         }
      }
   }
}
