package dev.anchur.client.render;

import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Modules;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.class_1923;
import net.minecraft.class_1944;
import net.minecraft.class_2804;
import net.minecraft.class_310;
import net.minecraft.class_3562;
import net.minecraft.class_4076;
import net.minecraft.class_638;
import net.minecraft.class_2338.class_2339;

public final class LightFinder {
   private static final int MIN_Y = -64;
   private static final Map<Long, LightFinder.ChunkFaces> CHUNKS = new ConcurrentHashMap<>();
   private static final Map<Long, Long> SCANNED_AT = new HashMap<>();
   private static final AtomicInteger PENDING = new AtomicInteger();
   private static final int THREADS = 2;
   private static final ExecutorService SCANNER = Executors.newFixedThreadPool(2, r -> {
      Thread t = new Thread(r, "Anchur-LightFinder");
      t.setDaemon(true);
      t.setPriority(1);
      return t;
   });
   private static final long RESCAN_MS = 5000L;
   private static volatile class_638 world;
   private static volatile int generation;
   private static int lastMaxY = Integer.MIN_VALUE;
   private static final int[][] DIRS = new int[][]{{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};

   public static void tick(class_310 mc) {
      if (mc.field_1724 != null && mc.field_1687 != null && Modules.LIGHT_FINDER.isEnabled()) {
         int maxY = Settings.lightFinderTopY;
         if (world != mc.field_1687 || maxY != lastMaxY) {
            reset();
            world = mc.field_1687;
            lastMaxY = maxY;
         }

         int radius = Math.max(1, Settings.lightFinderChunkRadius);
         int cx = mc.field_1724.method_24515().method_10263() >> 4;
         int cz = mc.field_1724.method_24515().method_10260() >> 4;
         CHUNKS.keySet().removeIf(k -> Math.max(Math.abs(class_1923.method_8325(k) - cx), Math.abs(class_1923.method_8332(k) - cz)) > radius);
         SCANNED_AT.keySet().removeIf(k -> Math.max(Math.abs(class_1923.method_8325(k) - cx), Math.abs(class_1923.method_8332(k) - cz)) > radius);
         int room = 6 - PENDING.get();
         if (room > 0) {
            long now = System.currentTimeMillis();
            int gen = generation;
            class_638 level = mc.field_1687;
            List<long[]> due = new ArrayList<>();

            for (int dx = -radius; dx <= radius; dx++) {
               for (int dz = -radius; dz <= radius; dz++) {
                  int x = cx + dx;
                  int z = cz + dz;
                  long key = class_1923.method_8331(x, z);
                  Long at = SCANNED_AT.get(key);
                  if ((at == null || now - at >= 5000L) && level.method_2935().method_12126(x, z, false) != null) {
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

                     LightFinder.ChunkFaces f = scan(level, x, z, maxY);
                     if (gen == generation && level == world) {
                        if (f == null) {
                           CHUNKS.remove(key);
                        } else {
                           CHUNKS.put(key, f);
                        }

                        return;
                     }
                  } catch (RuntimeException var11x) {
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

   private static LightFinder.ChunkFaces scan(class_638 level, int cx, int cz, int maxY) {
      int height = maxY - -64 + 1;
      if (height <= 0) {
         return null;
      } else {
         class_3562 block = level.method_22336().method_15562(class_1944.field_9282);
         class_3562 sky = level.method_22336().method_15562(class_1944.field_9284);
         byte[] levels = new byte[height * 256];
         boolean any = false;
         class_2339 pos = new class_2339();

         for (int section = -4; section <= maxY >> 4; section++) {
            class_4076 sp = class_4076.method_18676(cx, section, cz);
            class_2804 lum = block.method_15544(sp);
            if (lum != null && !lum.method_51379(0)) {
               class_2804 skyLum = sky.method_15544(sp);

               for (int y = 0; y < 16 && section * 16 + y <= maxY; y++) {
                  int wy = section * 16 + y;
                  if (wy >= -64) {
                     int group = (wy - -64) * 256;

                     for (int column = 0; column < 256; column++) {
                        int lx = column & 15;
                        int lz = column >> 4;
                        int brightness = lum.method_12139(lx, y, lz);
                        if (brightness != 0) {
                           int outside;
                           if (skyLum != null) {
                              outside = skyLum.method_12139(lx, y, lz);
                           } else {
                              outside = level.method_8314(class_1944.field_9284, pos.method_10103((cx << 4) + lx, wy, (cz << 4) + lz));
                           }

                           if (brightness > outside) {
                              levels[group + column] = (byte)brightness;
                              any = true;
                           }
                        }
                     }
                  }
               }
            }
         }

         if (!any) {
            return null;
         } else {
            int ox = cx << 4;
            int oz = cz << 4;
            int[] out = new int[1024];
            int n = 0;

            for (int yx = height - 1; yx >= 0; yx--) {
               for (int z = 0; z < 16; z++) {
                  for (int x = 0; x < 16; x++) {
                     int lvl = levels[yx * 256 + z * 16 + x];
                     if (lvl != 0) {
                        for (int d = 0; d < 6; d++) {
                           int nx = x + DIRS[d][0];
                           int ny = yx + DIRS[d][1];
                           int nz = z + DIRS[d][2];
                           boolean lit = nx >= 0 && nx < 16 && nz >= 0 && nz < 16 && ny >= 0 && ny < height && levels[ny * 256 + nz * 16 + nx] != 0;
                           if (!lit) {
                              if (n == out.length) {
                                 out = Arrays.copyOf(out, n * 2);
                              }

                              out[n++] = pack(x, yx, z, d, lvl);
                           }
                        }
                     }
                  }
               }
            }

            return n == 0 ? null : LightFinder.ChunkFaces.of(ox, -64, oz, Arrays.copyOf(out, n));
         }
      }
   }

   private static int pack(int x, int y, int z, int dir, int level) {
      return y << 15 | dir << 12 | level << 8 | z << 4 | x;
   }

   public static int faceX(int p) {
      return p & 15;
   }

   public static int faceZ(int p) {
      return p >> 4 & 15;
   }

   public static int faceLevel(int p) {
      return p >> 8 & 15;
   }

   public static int faceDir(int p) {
      return p >> 12 & 7;
   }

   public static int faceY(int p) {
      return p >>> 15;
   }

   public static Iterable<LightFinder.ChunkFaces> chunks() {
      return CHUNKS.values();
   }

   private static void reset() {
      if (world != null || !CHUNKS.isEmpty()) {
         generation++;
         CHUNKS.clear();
         SCANNED_AT.clear();
         world = null;
         lastMaxY = Integer.MIN_VALUE;
      }
   }

   private LightFinder() {
   }

   public record ChunkFaces(int originX, int minY, int originZ, int[] faces, int[] levelStart, int lowY, int highY) {
      static LightFinder.ChunkFaces of(int ox, int minY, int oz, int[] unsorted) {
         int lo = Integer.MAX_VALUE;
         int hi = Integer.MIN_VALUE;
         int[] count = new int[17];

         for (int p : unsorted) {
            int y = minY + LightFinder.faceY(p);
            lo = Math.min(lo, y);
            hi = Math.max(hi, y + 1);
            count[LightFinder.faceLevel(p) + 1]++;
         }

         int[] start = new int[17];

         for (int l = 1; l <= 16; l++) {
            start[l] = start[l - 1] + count[l];
         }

         int[] next = Arrays.copyOf(start, 17);
         int[] sorted = new int[unsorted.length];

         for (int p : unsorted) {
            sorted[next[LightFinder.faceLevel(p)]++] = p;
         }

         return new LightFinder.ChunkFaces(ox, minY, oz, sorted, start, lo, hi);
      }
   }
}
