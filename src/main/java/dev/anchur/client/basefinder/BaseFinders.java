package dev.anchur.client.basefinder;

import dev.anchur.client.config.Settings;
import dev.anchur.client.module.ChunkFinders;
import dev.anchur.client.module.Modules;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.class_1923;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_310;
import net.minecraft.class_3481;
import net.minecraft.class_638;
import net.minecraft.class_6862;
import net.minecraft.class_7923;

public final class BaseFinders {
   private static final Map<Long, BaseFinders.Entry> CHUNKS = new ConcurrentHashMap<>();
   private static final Map<Long, Long> SCANNED_AT = new ConcurrentHashMap<>();
   private static final AtomicInteger PENDING = new AtomicInteger();
   private static final ExecutorService SCANNER = Executors.newSingleThreadExecutor(r -> {
      Thread t = new Thread(r, "Anchur-BaseFinders");
      t.setDaemon(true);
      t.setPriority(1);
      return t;
   });
   private static final long RESCAN_MS = 4000L;
   private static final int MAX_BOXES = 24;
   private static volatile class_638 world;
   private static volatile int generation;
   private static String lastConfig = "";
   private static float medianTypes;
   private static int ticks;
   private static final Set<class_2248> STORAGE = Set.of(class_2246.field_10034, class_2246.field_10380, class_2246.field_16328);
   private static final Set<class_2248> TECH = Set.of(
      class_2246.field_10312,
      class_2246.field_10282,
      class_2246.field_10377,
      class_2246.field_10429,
      class_2246.field_10223,
      class_2246.field_22422,
      class_2246.field_10179
   );
   private static final Set<class_2248> HOMELY = Set.of(
      class_2246.field_10181,
      class_2246.field_16333,
      class_2246.field_16334,
      class_2246.field_9980,
      class_2246.field_16329,
      class_2246.field_16337,
      class_2246.field_10083,
      class_2246.field_16331,
      class_2246.field_16336,
      class_2246.field_16335,
      class_2246.field_16330,
      class_2246.field_17563,
      class_2246.field_10333,
      class_2246.field_10593,
      class_2246.field_10535,
      class_2246.field_10105,
      class_2246.field_10414
   );
   private static final Set<class_2248> LIGHTS = Set.of(
      class_2246.field_10336, class_2246.field_10099, class_2246.field_22092, class_2246.field_22093, class_2246.field_16541, class_2246.field_22110
   );
   private static final Set<class_2248> PATCH = Set.of(
      class_2246.field_10445, class_2246.field_29031, class_2246.field_10566, class_2246.field_10253, class_2246.field_10471
   );
   private static final Set<class_2248> NATURAL_CHANGE = Set.of(
      class_2246.field_27164,
      class_2246.field_27163,
      class_2246.field_27162,
      class_2246.field_27161,
      class_2246.field_28048,
      class_2246.field_28675,
      class_2246.field_28676,
      class_2246.field_9993,
      class_2246.field_10463,
      class_2246.field_10376,
      class_2246.field_10238,
      class_2246.field_37568,
      class_2246.field_37569,
      class_2246.field_28108,
      class_2246.field_43231,
      class_2246.field_10036,
      class_2246.field_22089,
      class_2246.field_10477,
      class_2246.field_10295,
      class_2246.field_10110,
      class_2246.field_10255,
      class_2246.field_10102,
      class_2246.field_10534,
      class_2246.field_10362,
      class_2246.field_10211,
      class_2246.field_10424,
      class_2246.field_10029,
      class_2246.field_10597,
      class_2246.field_10195,
      class_2246.field_43230,
      class_2246.field_37575,
      class_2246.field_10422,
      class_2246.field_10382,
      class_2246.field_10164,
      class_2246.field_10445,
      class_2246.field_10540,
      class_2246.field_10124,
      class_2246.field_10543,
      class_2246.field_10243
   );

   private static boolean ore(class_2680 st) {
      return st.method_26164(class_3481.field_29193)
         || st.method_26164(class_3481.field_28988)
         || st.method_26164(class_3481.field_29195)
         || st.method_26164(class_3481.field_23062)
         || st.method_26164(class_3481.field_28990)
         || st.method_26164(class_3481.field_28991)
         || st.method_26164(class_3481.field_28989)
         || st.method_26164(class_3481.field_29194)
         || st.method_27852(class_2246.field_10213)
         || st.method_27852(class_2246.field_22109)
         || st.method_27852(class_2246.field_33508)
         || st.method_27852(class_2246.field_33509);
   }

   private static boolean naturalChange(class_2248 b) {
      if (NATURAL_CHANGE.contains(b)) {
         return true;
      } else {
         class_2680 st = b.method_9564();
         return !st.method_26164(class_3481.field_15503) && !st.method_26164(class_3481.field_20341) && !st.method_26164(class_3481.field_15462)
            ? class_7923.field_41175.method_10221(b).method_12832().contains("copper")
            : true;
      }
   }

   private static boolean airOrFluid(class_2248 b) {
      return b == class_2246.field_10124
         || b == class_2246.field_10543
         || b == class_2246.field_10243
         || b == class_2246.field_10382
         || b == class_2246.field_10164
         || b == class_2246.field_10422;
   }

   private static boolean anyOn() {
      return Modules.CHUNK_SCANNER.isEnabled() || Modules.TUNNEL_BASE_FINDER.isEnabled();
   }

   public static void tick(class_310 mc) {
      if (mc.field_1724 != null && mc.field_1687 != null && anyOn()) {
         String config = Settings.baseDebugBelowY + "|" + Settings.scannerMinLength + "|" + Settings.scannerOpenShafts + "|" + Settings.scannerBelowY;
         if (world != mc.field_1687 || !config.equals(lastConfig)) {
            reset();
            world = mc.field_1687;
            lastConfig = config;
         }

         int radius = radius(mc);
         int cx = mc.field_1724.method_24515().method_10263() >> 4;
         int cz = mc.field_1724.method_24515().method_10260() >> 4;
         CHUNKS.keySet().removeIf(k -> Math.max(Math.abs(class_1923.method_8325(k) - cx), Math.abs(class_1923.method_8332(k) - cz)) > radius + 6);
         SCANNED_AT.keySet().removeIf(k -> Math.max(Math.abs(class_1923.method_8325(k) - cx), Math.abs(class_1923.method_8332(k) - cz)) > radius + 6);
         if (++ticks % 20 == 0) {
            median();
         }

         alerts(mc, cx, cz, radius);
         int room = 4 - PENDING.get();
         if (room > 0) {
            long now = System.currentTimeMillis();
            int gen = generation;
            class_638 level = mc.field_1687;
            boolean nether = level.method_27983() == class_1937.field_25180;
            BaseFinders.Config c = new BaseFinders.Config(
               level.method_31607(),
               Settings.baseDebugBelowY,
               Math.max(level.method_31607() + 1, Math.min(Settings.scannerBelowY, level.method_31600() + 1)),
               Math.max(2, Settings.scannerMinLength),
               Settings.scannerOpenShafts,
               nether,
               level.method_27983() == class_1937.field_25179
            );
            List<long[]> due = new ArrayList<>();

            for (int dx = -radius; dx <= radius; dx++) {
               for (int dz = -radius; dz <= radius; dz++) {
                  int x = cx + dx;
                  int z = cz + dz;
                  long key = class_1923.method_8331(x, z);
                  Long at = SCANNED_AT.get(key);
                  if ((at == null || now - at >= 4000L) && level.method_2935().method_12126(x, z, false) != null) {
                     long order = at == null ? dx * dx + dz * dz : 1000000L + Math.max(0L, 1000000000L - (now - at));
                     due.add(new long[]{order, key});
                  }
               }
            }

            due.sort((a, b) -> Long.compare(a[0], b[0]));

            for (int i = 0; i < due.size() && i < room; i++) {
               long key = due.get(i)[1];
               int x = class_1923.method_8325(key);
               int z = class_1923.method_8332(key);
               SCANNED_AT.put(key, now);
               PENDING.incrementAndGet();
               SCANNER.execute(() -> {
                  try {
                     if (gen != generation || level != world) {
                        return;
                     }

                     class_2818 ch = level.method_2935().method_12126(x, z, false);
                     if (ch == null) {
                        return;
                     }

                     BaseFinders.Report r = scan(ch, x, z, c);
                     if (gen == generation && level == world) {
                        BaseFinders.Entry e = CHUNKS.computeIfAbsent(key, k -> new BaseFinders.Entry());
                        if (e.lastHash != 0L && r.hash() != e.lastHash) {
                           e.changes++;
                        }

                        e.lastHash = r.hash();
                        e.report = r;
                        return;
                     }
                  } catch (RuntimeException var13x) {
                     return;
                  } finally {
                     PENDING.decrementAndGet();
                  }
               });
            }
         }
      } else {
         reset();
      }
   }

   private static int radius(class_310 mc) {
      return Math.max(2, Math.min(12, mc.field_1690.method_38521()));
   }

   private static void reset() {
      generation++;
      CHUNKS.clear();
      SCANNED_AT.clear();
      world = null;
      medianTypes = 0.0F;
   }

   private static void median() {
      float[] v = new float[CHUNKS.size()];
      int n = 0;

      for (BaseFinders.Entry e : CHUNKS.values()) {
         BaseFinders.Report r = e.report;
         if (r != null && r.types() > 0 && n < v.length) {
            v[n++] = r.types();
         }
      }

      if (n < 9) {
         medianTypes = 0.0F;
      } else {
         Arrays.sort(v, 0, n);
         medianTypes = v[n / 2];
      }
   }

   public static boolean chunkFlag(BaseFinders.Report r) {
      return r != null && r.score() >= Settings.chunkFinderMinScore;
   }

   public static boolean scannerFlag(BaseFinders.Report r) {
      return r != null && !r.shafts().isEmpty();
   }

   public static boolean bigFlag(BaseFinders.Report r) {
      if (r != null && r.types() > 0) {
         float need = Math.max((float)Settings.baseDebugMinTypes, medianTypes * Settings.baseDebugSensitivity);
         return r.types() >= need;
      } else {
         return false;
      }
   }

   public static boolean changeFlag(BaseFinders.Entry e) {
      return e.changes >= Settings.baseDebugChanges;
   }

   public static Map<Long, BaseFinders.Entry> chunks() {
      return CHUNKS;
   }

   private static void alerts(class_310 mc, int cx, int cz, int radius) {
      for (Map.Entry<Long, BaseFinders.Entry> me : CHUNKS.entrySet()) {
         BaseFinders.Entry e = me.getValue();
         BaseFinders.Report r = e.report;
         if (r != null) {
            int x = class_1923.method_8325(me.getKey());
            int z = class_1923.method_8332(me.getKey());
            if (Math.max(Math.abs(x - cx), Math.abs(z - cz)) <= radius && Modules.CHUNK_SCANNER.isEnabled() && !e.scannerSeen && scannerFlag(r)) {
               e.scannerSeen = true;
               int[] s = r.shafts().get(0);
               if (Settings.scannerNotify) {
                  ChunkFinders.chunkFound(Modules.CHUNK_SCANNER, "X " + s[0] + "   Y " + s[1] + "   Z " + s[2]);
               }
            }
         }
      }
   }

   public static String baseNear(int bx, int bz, int radius) {
      int cx = bx >> 4;
      int cz = bz >> 4;

      for (Map.Entry<Long, BaseFinders.Entry> me : CHUNKS.entrySet()) {
         int x = class_1923.method_8325(me.getKey());
         int z = class_1923.method_8332(me.getKey());
         if (Math.max(Math.abs(x - cx), Math.abs(z - cz)) <= radius) {
            BaseFinders.Entry e = me.getValue();
            BaseFinders.Report r = e.report;
            if (r != null) {
               String at = " at " + (x * 16 + 8) + ", " + (z * 16 + 8);
               if (chunkFlag(r)) {
                  return r.evidence() + at;
               }

               if (Settings.tunnelUseFinders && Modules.CHUNK_SCANNER.isEnabled() && scannerFlag(r)) {
                  return "patched shaft" + at;
               }
            }
         }
      }

      return Settings.tunnelUseFinders && Modules.CHUNK_FINDER.isEnabled() ? UndergroundFinder.near(cx, cz, radius) : null;
   }

   private static void add(Map<class_2248, int[]> into, Map<class_2248, int[]> from) {
      for (Map.Entry<class_2248, int[]> e : from.entrySet()) {
         into.computeIfAbsent(e.getKey(), b -> new int[1])[0] += ((int[])e.getValue())[0];
      }
   }

   private static int count(Map<class_2248, int[]> m, class_2248 b) {
      int[] v = m.get(b);
      return v == null ? 0 : v[0];
   }

   private static int count(Map<class_2248, int[]> m, Set<class_2248> set) {
      int n = 0;

      for (class_2248 b : set) {
         n += count(m, b);
      }

      return n;
   }

   private static int countTag(Map<class_2248, int[]> m, class_6862<class_2248> tag) {
      int n = 0;

      for (Map.Entry<class_2248, int[]> e : m.entrySet()) {
         if (e.getKey().method_9564().method_26164(tag)) {
            n += ((int[])e.getValue())[0];
         }
      }

      return n;
   }

   private static long mix(long z) {
      z = (z ^ z >>> 30) * -4658895280553007687L;
      z = (z ^ z >>> 27) * -7723592293110705685L;
      return z ^ z >>> 31;
   }

   private static BaseFinders.Report scan(class_2818 ch, int chunkX, int chunkZ, BaseFinders.Config c) {
      class_2826[] secs = ch.method_12006();
      Map<class_2248, int[]> all = new IdentityHashMap<>();
      Map<class_2248, int[]> deep = new IdentityHashMap<>();
      Map<class_2248, int[]> below = new IdentityHashMap<>();
      long hash = 1L;
      boolean shaftWork = false;

      for (int i = 0; i < secs.length; i++) {
         class_2826 s = secs[i];
         if (s != null && !s.method_38292()) {
            int bottom = c.minY() + i * 16;
            Map<class_2248, int[]> sec = new IdentityHashMap<>();
            s.method_12265().method_21732((st, n) -> {
               if (n > 0) {
                  sec.computeIfAbsent(st.method_26204(), bx -> new int[1])[0] += n;
               }
            });
            add(all, sec);
            if (bottom < 40) {
               add(deep, sec);
            }

            if (bottom < c.belowY()) {
               add(below, sec);

               for (Map.Entry<class_2248, int[]> e : sec.entrySet()) {
                  if (!naturalChange(e.getKey())) {
                     hash += mix((long)i << 40 ^ (long)class_7923.field_41175.method_10206(e.getKey()) << 20 ^ e.getValue()[0]);
                  }
               }
            }

            if (bottom < c.shaftMaxY() && !shaftWork) {
               boolean hasOre = false;
               boolean hasPatch = c.openShafts() && sec.containsKey(class_2246.field_10124);

               for (class_2248 b : sec.keySet()) {
                  if (!hasOre && ore(b.method_9564())) {
                     hasOre = true;
                  }

                  if (!hasPatch && (PATCH.contains(b) || b == class_2246.field_10515 && !c.nether())) {
                     hasPatch = true;
                  }
               }

               shaftWork = hasOre && hasPatch;
            }
         }
      }

      boolean village = count(all, class_2246.field_16332) > 0;
      boolean trial = count(all, class_2246.field_48851) + count(all, class_2246.field_47336) > 0;
      boolean ancient = count(all, class_2246.field_38420) + count(all, class_2246.field_37571) > 0;
      boolean stronghold = count(all, class_2246.field_10398) > 0 || count(all, class_2246.field_10576) + count(all, class_2246.field_10056) > 200;
      boolean dungeon = count(all, class_2246.field_10260) > 0;
      boolean mineshaft = count(all, class_2246.field_10343) >= 3
         || count(all, class_2246.field_10167) > 0 && count(all, class_2246.field_10620) + count(all, class_2246.field_10132) > 0;
      boolean structure = village || trial || ancient || stronghold || dungeon || mineshaft;
      BaseFinders.Points p = new BaseFinders.Points();
      p.add(countTag(all, class_3481.field_21490), 8, 40, "a shulker box", "shulker boxes");
      p.add(count(all, class_2246.field_10443), 8, 24, "an ender chest", "ender chests");
      p.add(count(all, class_2246.field_10327), 12, 24, "a beacon", "beacons");
      p.add(count(all, class_2246.field_23152), 8, 16, "a respawn anchor", "respawn anchors");
      p.add(count(all, class_2246.field_22108), 12, 24, "a netherite block", "netherite blocks");
      p.add(count(all, class_2246.field_10201), 8, 24, "a diamond block", "diamond blocks");
      p.add(count(all, class_2246.field_10234), 6, 18, "an emerald block", "emerald blocks");
      p.add(count(all, class_2246.field_23261), 6, 12, "a lodestone", "lodestones");
      p.add(count(all, class_2246.field_10485), 5, 10, "an enchanting table", "enchanting tables");
      p.add(count(all, TECH), 3, 12, "a redstone part", "redstone parts");
      if (!c.nether() && count(all, class_2246.field_10316) > 0) {
         p.add(1, 6, 6, "a lit nether portal", "lit nether portals");
      }

      int chests = count(all, STORAGE);
      int allowed = structure ? 6 : 2;
      if (chests > allowed) {
         p.add(chests, 2, 20, "a chest", "chests");
      }

      if (!village) {
         int beds = countTag(all, class_3481.field_16443) / 2;
         p.add(count(all, HOMELY) + beds, 1, 10, "a furnace / bed / table", "furnaces, beds and tables");
      }

      if (c.overworld() && !stronghold && !ancient) {
         p.add(count(deep, LIGHTS), 1, 8, "a torch underground", "torches underground");
      }

      List<int[]> shafts = shaftWork ? shafts(secs, chunkX, chunkZ, c, dungeon) : List.of();
      int types = 0;

      for (class_2248 b : below.keySet()) {
         if (!airOrFluid(b)) {
            types++;
         }
      }

      return new BaseFinders.Report(p.total, p.why(), shafts, types, hash);
   }

   private static class_2680 at(class_2826[] secs, int minY, int x, int y, int z) {
      int i = y - minY >> 4;
      if (i >= 0 && i < secs.length) {
         class_2826 s = secs[i];
         return s != null && !s.method_38292() ? s.method_12254(x, y - minY & 15, z) : class_2246.field_10124.method_9564();
      } else {
         return class_2246.field_10124.method_9564();
      }
   }

   private static List<int[]> shafts(class_2826[] secs, int chunkX, int chunkZ, BaseFinders.Config c, boolean dungeon) {
      int h = c.shaftMaxY() - c.minY();
      if (h <= 0) {
         return List.of();
      } else {
         byte[] g = new byte[256 * h];
         Map<class_2680, Byte> cache = new IdentityHashMap<>();

         for (int y = 0; y < h; y++) {
            for (int z = 0; z < 16; z++) {
               for (int x = 0; x < 16; x++) {
                  class_2680 st = at(secs, c.minY(), x, c.minY() + y, z);
                  Byte k = cache.get(st);
                  if (k == null) {
                     class_2248 b = st.method_26204();
                     k = Byte.valueOf(
                        (byte)(ore(st)
                           ? 1
                           : (!PATCH.contains(b) && (b != class_2246.field_10515 || c.nether()) && (!c.openShafts() || !st.method_26215()) ? 0 : 2))
                     );
                     cache.put(st, k);
                  }

                  g[(y * 16 + z) * 16 + x] = k;
               }
            }
         }

         List<int[]> out = new ArrayList<>();
         int ox = chunkX << 4;
         int oz = chunkZ << 4;

         for (int axis = 0; axis < 3 && out.size() < 24; axis++) {
            int len = axis == 0 ? h : 16;
            int la = axis == 0 ? 16 : (axis == 1 ? h : h);
            int lb = 16;

            for (int a = 0; a < la && out.size() < 24; a++) {
               for (int b = 0; b < lb && out.size() < 24; b++) {
                  int run = 0;

                  for (int t = 0; t <= len; t++) {
                     int[] xyz = t < len ? cell(axis, a, b, t) : null;
                     boolean patch = xyz != null && g[(xyz[1] * 16 + xyz[2]) * 16 + xyz[0]] == 2;
                     if (patch) {
                        run++;
                     } else {
                        if (run >= c.minLength() && throughOre(g, h, axis, a, b, t - run, run, dungeon)) {
                           int[] s = cell(axis, a, b, t - run);
                           int[] e = cell(axis, a, b, t - 1);
                           out.add(new int[]{ox + s[0], c.minY() + s[1], oz + s[2], ox + e[0] + 1, c.minY() + e[1] + 1, oz + e[2] + 1});
                           if (out.size() >= 24) {
                              break;
                           }
                        }

                        run = 0;
                     }
                  }
               }
            }
         }

         return out;
      }
   }

   private static int[] cell(int axis, int a, int b, int t) {
      return switch (axis) {
         case 0 -> new int[]{a, t, b};
         case 1 -> new int[]{t, a, b};
         default -> new int[]{b, a, t};
      };
   }

   private static boolean throughOre(byte[] g, int h, int axis, int a, int b, int start, int run, boolean dungeon) {
      int beside = 0;
      boolean opposite = false;

      for (int t = start; t < start + run; t++) {
         int[] p = cell(axis, a, b, t);

         int[][] sides = switch (axis) {
            case 0 -> new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}};
            case 1 -> new int[][]{{0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
            default -> new int[][]{{0, 1, 0}, {0, -1, 0}, {1, 0, 0}, {-1, 0, 0}};
         };
         boolean[] ore = new boolean[4];
         boolean any = false;

         for (int i = 0; i < 4; i++) {
            int x = p[0] + sides[i][0];
            int y = p[1] + sides[i][1];
            int z = p[2] + sides[i][2];
            if (x >= 0 && x <= 15 && z >= 0 && z <= 15 && y >= 0 && y < h) {
               ore[i] = g[(y * 16 + z) * 16 + x] == 1;
               any |= ore[i];
            }
         }

         if (any) {
            beside++;
         }

         if (ore[0] && ore[1] || ore[2] && ore[3]) {
            opposite = true;
         }
      }

      return opposite ? beside >= 2 : !dungeon && beside >= 3;
   }

   private BaseFinders() {
   }

   private record Config(int minY, int belowY, int shaftMaxY, int minLength, boolean openShafts, boolean nether, boolean overworld) {
   }

   public static final class Entry {
      volatile BaseFinders.Report report;
      volatile int changes;
      long lastHash;
      boolean scannerSeen;
      boolean bigSeen;
      boolean changeSeen;

      public BaseFinders.Report report() {
         return this.report;
      }

      public int changes() {
         return this.changes;
      }
   }

   private static final class Points {
      final List<Object[]> parts = new ArrayList<>();
      int total;

      void add(int count, int each, int cap, String one, String many) {
         if (count > 0) {
            int pts = Math.min(cap, count * each);
            this.total += pts;
            this.parts.add(new Object[]{pts, count == 1 ? one : count + " " + many});
         }
      }

      String why() {
         this.parts.sort((a, b) -> Integer.compare((Integer)b[0], (Integer)a[0]));
         StringBuilder sb = new StringBuilder();

         for (int i = 0; i < this.parts.size() && i < 3; i++) {
            sb.append(i == 0 ? "" : ", ").append(this.parts.get(i)[1]);
         }

         return sb.toString();
      }
   }

   public record Report(int score, String evidence, List<int[]> shafts, int types, long hash) {
   }
}
