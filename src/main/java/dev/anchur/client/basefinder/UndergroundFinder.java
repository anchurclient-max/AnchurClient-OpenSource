package dev.anchur.client.basefinder;

import dev.anchur.client.config.Settings;
import dev.anchur.client.module.ChunkFinders;
import dev.anchur.client.module.Modules;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.class_1923;
import net.minecraft.class_1937;
import net.minecraft.class_1944;
import net.minecraft.class_2246;
import net.minecraft.class_2672;
import net.minecraft.class_2680;
import net.minecraft.class_2804;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3562;
import net.minecraft.class_4076;
import net.minecraft.class_638;
import net.minecraft.class_7923;

public final class UndergroundFinder {
   private static final Set<String> CONTAINERS = Set.of(
      "chest",
      "trapped_chest",
      "ender_chest",
      "barrel",
      "hopper",
      "shulker_box",
      "furnace",
      "blast_furnace",
      "smoker",
      "dropper",
      "dispenser",
      "crafter",
      "brewing_stand",
      "beacon",
      "enchanting_table",
      "conduit",
      "bed",
      "comparator",
      "jukebox",
      "lectern"
   );
   private static final Map<Long, UndergroundFinder.Entry> CHUNKS = new ConcurrentHashMap<>();
   private static final Map<Long, Long> SCANNED_AT = new ConcurrentHashMap<>();
   private static final Map<Long, List<int[]>> SENT = new ConcurrentHashMap<>();
   private static final AtomicInteger PENDING = new AtomicInteger();
   private static final ExecutorService SCANNER = Executors.newSingleThreadExecutor(r -> {
      Thread t = new Thread(r, "Anchur-UndergroundFinder");
      t.setDaemon(true);
      t.setPriority(1);
      return t;
   });
   private static final long RESCAN_MS = 20000L;
   private static final long CONFIRM_MS = 1500L;
   private static final float COMMON = 0.12F;
   private static final int ENOUGH_CHUNKS = 60;
   private static volatile class_638 world;
   private static class_638 sentWorld;
   private static volatile int generation;
   private static String lastConfig = "";
   private static int ticks;
   private static volatile Set<Long> marks = Set.of();
   private static volatile List<int[]> rooms = List.of();

   public static void chunk(class_2672 packet) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1687 != null) {
         if (sentWorld != mc.field_1687) {
            SENT.clear();
            sentWorld = mc.field_1687;
         }

         List<int[]> list = new ArrayList<>();
         packet.method_38598().method_38587(packet.method_11523(), packet.method_11524()).accept((pos, type, tag) -> {
            class_2960 id = class_7923.field_41181.method_10221(type);
            if (id != null && pos.method_10264() < 64 && CONTAINERS.contains(id.method_12832()) && !mc.field_1687.method_8320(pos).method_31709()) {
               list.add(new int[]{pos.method_10263(), pos.method_10264(), pos.method_10260()});
            }
         });
         long key = class_1923.method_8331(packet.method_11523(), packet.method_11524());
         if (list.isEmpty()) {
            SENT.remove(key);
         } else {
            SENT.put(key, list);
         }

         SCANNED_AT.remove(key);
      }
   }

   public static void tick(class_310 mc) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         ticks++;
         int cx = mc.field_1724.method_24515().method_10263() >> 4;
         int cz = mc.field_1724.method_24515().method_10260() >> 4;
         if (ticks % 100 == 0) {
            SENT.keySet().removeIf(k -> away(k, cx, cz) > 40);
         }

         if (Modules.CHUNK_FINDER.isEnabled() && mc.field_1687.method_27983() == class_1937.field_25179) {
            String config = Settings.underBelowY + "";
            if (world != mc.field_1687 || !config.equals(lastConfig)) {
               reset();
               world = mc.field_1687;
               lastConfig = config;
            }

            int radius = Math.max(3, Math.min(16, mc.field_1690.method_38521()));
            if (ticks % 20 == 0) {
               CHUNKS.keySet().removeIf(k -> away(k, cx, cz) > radius + 6);
               SCANNED_AT.keySet().removeIf(k -> away(k, cx, cz) > radius + 6);
            }

            if (ticks % 10 == 0) {
               judge(mc);
            }

            int room = 4 - PENDING.get();
            if (room > 0) {
               class_638 level = mc.field_1687;
               long now = System.currentTimeMillis();
               List<long[]> due = new ArrayList<>();

               for (int dx = -radius; dx <= radius; dx++) {
                  for (int dz = -radius; dz <= radius; dz++) {
                     long key = class_1923.method_8331(cx + dx, cz + dz);
                     Long at = SCANNED_AT.get(key);
                     UndergroundFinder.Entry e = CHUNKS.get(key);
                     if ((at == null || now - at >= (e != null && e.agreed == 1 ? 1500L : 20000L))
                        && level.method_2935().method_12126(cx + dx, cz + dz, false) != null) {
                        due.add(new long[]{at == null ? dx * dx + dz * dz : 1000000L + Math.max(0L, 1000000000L - (now - at)), key});
                     }
                  }
               }

               due.sort((a, b) -> Long.compare(a[0], b[0]));
               int gen = generation;
               int minY = level.method_31607();
               int top = Math.min(level.method_31600(), Math.max(minY + 16, Settings.underBelowY));

               for (int i = 0; i < due.size() && i < room; i++) {
                  long key = due.get(i)[1];
                  SCANNED_AT.put(key, now);
                  PENDING.incrementAndGet();
                  SCANNER.execute(() -> {
                     try {
                        if (gen != generation || level != world) {
                           return;
                        }

                        int x = class_1923.method_8325(key);
                        int z = class_1923.method_8332(key);
                        UndergroundFinder.Around view = new UndergroundFinder.Around(level, x, z, minY, top);
                        if (view.chunks[4] == null) {
                           return;
                        }

                        BaseSigns.Signs s = BaseSigns.scan(view, x, z, minY, top);
                        int containers = 0;

                        for (int[] p : SENT.getOrDefault(key, List.of())) {
                           if (p[1] >= minY && p[1] < top) {
                              class_2680 st = view.state(p[0], p[1], p[2]);
                              if (st != null && !st.method_31709()) {
                                 containers++;
                              }
                           }
                        }

                        if (gen == generation && level == world) {
                           UndergroundFinder.Entry ex = CHUNKS.computeIfAbsent(key, k -> new UndergroundFinder.Entry());
                           ex.signs = s;
                           ex.containers = containers;
                           ex.scans++;
                           return;
                        }
                     } catch (RuntimeException var17x) {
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
      } else {
         reset();
         SENT.clear();
         sentWorld = null;
      }
   }

   private static int away(long key, int cx, int cz) {
      return Math.max(Math.abs(class_1923.method_8325(key) - cx), Math.abs(class_1923.method_8332(key) - cz));
   }

   private static void reset() {
      if (world != null || !CHUNKS.isEmpty()) {
         generation++;
         CHUNKS.clear();
         SCANNED_AT.clear();
         world = null;
         marks = Set.of();
         rooms = List.of();
      }
   }

   private static void judge(class_310 mc) {
      int all = 0;
      int lights = 0;
      int holds = 0;
      int dug = 0;

      for (UndergroundFinder.Entry e : CHUNKS.values()) {
         BaseSigns.Signs s = e.signs;
         if (s != null) {
            all++;
            if (s.hiddenLights() >= 2) {
               lights++;
            }

            if (e.containers > 2) {
               holds++;
            }

            if (s.roomVolume() >= 50 && s.structures() == 0) {
               dug++;
            }
         }
      }

      boolean judgeable = all >= 60;
      boolean light = Settings.underLight && judgeable && lights <= Math.max(3.0F, all * 0.12F);
      boolean hidden = Settings.underContainers && judgeable && holds <= Math.max(3.0F, all * 0.12F);
      boolean room = Settings.underRooms && (!judgeable || dug <= Math.max(3.0F, all * 0.12F));

      for (Map.Entry<Long, UndergroundFinder.Entry> me : CHUNKS.entrySet()) {
         UndergroundFinder.Entry ex = me.getValue();
         if (ex.signs != null) {
            int x = class_1923.method_8325(me.getKey());
            int z = class_1923.method_8332(me.getKey());
            int near = 0;
            int known = 0;

            for (int dx = -1; dx <= 1; dx++) {
               for (int dz = -1; dz <= 1; dz++) {
                  UndergroundFinder.Entry o = CHUNKS.get(class_1923.method_8331(x + dx, z + dz));
                  if (o != null && o.signs != null) {
                     known++;
                     near |= o.signs.structures();
                  }
               }
            }

            if (known < 9) {
               if (!ex.marked) {
                  ex.parts = List.of();
                  ex.points = 0;
               }
            } else {
               ex.parts = BaseSigns.points(ex.signs, near, ex.containers, Settings.underBlocks, room, light, hidden);
               ex.points = BaseSigns.total(ex.parts);
            }
         }
      }

      Set<Long> keys = new HashSet<>();
      List<int[]> boxes = new ArrayList<>();
      List<Long> fresh = new ArrayList<>();

      for (Map.Entry<Long, UndergroundFinder.Entry> mex : CHUNKS.entrySet()) {
         UndergroundFinder.Entry ex = mex.getValue();
         if (ex.signs != null) {
            if (proof(mex.getKey(), ex) < Settings.underProof) {
               ex.agreed = 0;
            } else if (ex.agreed == 0) {
               ex.agreed = 1;
               ex.counted = ex.scans;
            } else if (ex.counted != ex.scans) {
               ex.agreed = 2;
            }

            ex.marked = ex.agreed >= 2;
            if (ex.marked) {
               keys.add(mex.getKey());
               if (Settings.underShowRooms) {
                  boxes.addAll(ex.signs.rooms());
               }

               if (!ex.told) {
                  fresh.add(mex.getKey());
               }
            }
         }
      }

      marks = keys;
      rooms = boxes;
      fresh.sort((a, b) -> CHUNKS.get(b).points - CHUNKS.get(a).points);

      for (long key : fresh) {
         UndergroundFinder.Entry ex = CHUNKS.get(key);
         ex.told = true;
         if (!toldNear(key) && Settings.underNotify) {
            ChunkFinders.chunkFound(
               Modules.CHUNK_FINDER,
               "X " + (class_1923.method_8325(key) * 16 + 8) + "   Y " + ex.signs.y() + "   Z " + (class_1923.method_8332(key) * 16 + 8) + why(ex)
            );
         }
      }
   }

   private static int proof(long key, UndergroundFinder.Entry e) {
      if (e.points < 4) {
         return e.points;
      } else {
         int x = class_1923.method_8325(key);
         int z = class_1923.method_8332(key);
         int a = 0;
         int b = 0;

         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               UndergroundFinder.Entry o = dx == 0 && dz == 0 ? null : CHUNKS.get(class_1923.method_8331(x + dx, z + dz));
               if (o != null) {
                  if (o.points > a) {
                     b = a;
                     a = o.points;
                  } else {
                     b = Math.max(b, o.points);
                  }
               }
            }
         }

         return e.points + (a + b) / 2;
      }
   }

   private static boolean toldNear(long key) {
      for (Map.Entry<Long, UndergroundFinder.Entry> me : CHUNKS.entrySet()) {
         if (me.getKey() != key && me.getValue().told && away(me.getKey(), class_1923.method_8325(key), class_1923.method_8332(key)) <= 4) {
            return true;
         }
      }

      return false;
   }

   private static String why(UndergroundFinder.Entry e) {
      BaseSigns.Part best = null;

      for (BaseSigns.Part p : e.parts) {
         if (best == null || p.points() > best.points()) {
            best = p;
         }
      }

      return best == null ? "" : "   " + best.text();
   }

   public static Set<Long> marks() {
      return marks;
   }

   public static List<int[]> rooms() {
      return rooms;
   }

   static String near(int cx, int cz, int radius) {
      for (long k : marks) {
         if (away(k, cx, cz) <= radius) {
            return "underground base at " + (class_1923.method_8325(k) * 16 + 8) + ", " + (class_1923.method_8332(k) * 16 + 8);
         }
      }

      return null;
   }

   private UndergroundFinder() {
   }

   private static final class Around implements BaseSigns.View {
      final class_2818[] chunks = new class_2818[9];
      final class_2804[][] light = new class_2804[9][];
      final int cx;
      final int cz;
      final int minY;
      private static final class_2680 NONE = class_2246.field_10124.method_9564();

      Around(class_638 level, int cx, int cz, int minY, int top) {
         this.cx = cx;
         this.cz = cz;
         this.minY = minY;
         int secs = (top - minY >> 4) + 2;
         class_3562 engine = level.method_22336().method_15562(class_1944.field_9282);

         for (int i = 0; i < 9; i++) {
            int x = cx - 1 + i % 3;
            int z = cz - 1 + i / 3;
            this.chunks[i] = level.method_2935().method_12126(x, z, false);
            this.light[i] = new class_2804[secs];
            if (this.chunks[i] != null) {
               for (int s = 0; s < secs; s++) {
                  this.light[i][s] = engine.method_15544(class_4076.method_18676(x, (minY >> 4) + s, z));
               }
            }
         }
      }

      private int index(int x, int z) {
         int dx = (x >> 4) - this.cx + 1;
         int dz = (z >> 4) - this.cz + 1;
         return dx >= 0 && dx <= 2 && dz >= 0 && dz <= 2 ? dz * 3 + dx : -1;
      }

      @Override
      public class_2680 state(int x, int y, int z) {
         int i = this.index(x, z);
         if (i >= 0 && this.chunks[i] != null) {
            class_2826[] all = this.chunks[i].method_12006();
            int s = y - this.minY >> 4;
            if (s >= 0 && s < all.length) {
               class_2826 sec = all[s];
               return sec != null && !sec.method_38292() ? sec.method_12254(x & 15, y & 15, z & 15) : NONE;
            } else {
               return null;
            }
         } else {
            return null;
         }
      }

      @Override
      public int light(int x, int y, int z) {
         int i = this.index(x, z);
         int s = y - this.minY >> 4;
         if (i >= 0 && this.chunks[i] != null && y >= this.minY && s < this.light[i].length) {
            class_2804 d = this.light[i][s];
            return d == null ? 0 : d.method_12139(x & 15, y & 15, z & 15);
         } else {
            return -1;
         }
      }
   }

   private static final class Entry {
      volatile BaseSigns.Signs signs;
      volatile int containers;
      volatile long scans;
      long counted;
      volatile int agreed;
      boolean marked;
      boolean told;
      List<BaseSigns.Part> parts = List.of();
      int points;
   }
}
