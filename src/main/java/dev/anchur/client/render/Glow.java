package dev.anchur.client.render;

import dev.anchur.client.config.Settings;
import dev.anchur.client.ui.Gfx;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class Glow {
   private static final int[] DX = new int[]{1, 0, -1, 0};
   private static final int[] DZ = new int[]{0, 1, 0, -1};
   private static final int[] TURNS = new int[]{1, 0, 3};

   private Glow() {
   }

   static void light(Glow.Outline line, double reach, double strength, int tint, int steps) {
      int core = Gfx.lerpColor(tint, -1, 0.8F);
      double[][] lines = new double[steps + 1][];
      int[] colors = new int[steps + 1];
      lines[0] = line.at(0.0);
      colors[0] = shade(core, strength);

      for (int i = 1; i <= steps; i++) {
         double d = Math.pow((double)i / steps, 2.0);
         double ease = (1.0 - d) * (1.0 - d) * (1.0 + 2.0 * d);
         double left = ease * (0.62 / (1.0 + 40.0 * d) + 0.38 / (1.0 + 5.0 * d));
         lines[i] = line.at(reach * d);
         colors[i] = shade(Gfx.lerpColor(core, tint, (float)smooth(Math.min(1.0, d * 11.0))), strength * left);
      }

      WorldOverlay.strip(lines, colors);
   }

   private static double smooth(double t) {
      return t * t * (3.0 - 2.0 * t);
   }

   static double breath() {
      long now = System.currentTimeMillis();
      return 0.86 + 0.09 * Math.sin(now % 3100L / 3100.0 * Math.PI * 2.0) + 0.05 * Math.sin(now % 1270L / 1270.0 * Math.PI * 2.0);
   }

   static int tint(int color) {
      int rgb = 0xFF000000 | color;
      int most = Math.max(rgb >> 16 & 0xFF, Math.max(rgb >> 8 & 0xFF, rgb & 0xFF));
      return most < 150 ? Gfx.lerpColor(rgb, -1, 0.4F) : rgb;
   }

   static int shade(int rgb, double alpha) {
      return (int)Math.round(Math.clamp(alpha, 0.0, 1.0) * 255.0) << 24 | rgb & 16777215;
   }

   static void chunks(Set<Long> keys, double y, int color) {
      List<int[]> loops = loops(keys);
      double shine = 0.95 * breath();
      double r = Math.clamp(Settings.chunkRoundness, 0.0F, 8.0F);
      int tint = tint(color);

      for (int[] loop : loops) {
         double near = Double.MAX_VALUE;

         for (int i = 0; i < loop.length; i += 4) {
            near = Math.min(near, Math.hypot(loop[i] * 16 - WorldOverlay.camX(), loop[i + 1] * 16 - WorldOverlay.camZ()));
         }

         int level = (near < 130.0 ? 0 : (near < 280.0 ? 1 : 2)) + (loops.size() > 80 ? 1 : 0);
         int steps = level == 0 ? 14 : (level == 1 ? 8 : 5);
         int bends = level == 0 ? 6 : (level == 1 ? 3 : 2);
         Glow.Outline line = by -> outline(loop, r, by, y, bends);
         light(line, gap(loop) ? 7.9 : 15.0, shine, tint, steps);
         light(line, -7.5, shine * 0.85, tint, steps);
      }
   }

   static void fade(Set<Long> keys, double y, int color, double alpha) {
      double r = Math.clamp(Settings.chunkRoundness, 0.0F, 8.0F);
      List<int[]> loops = loops(keys);
      int steps = loops.size() > 80 ? 6 : 12;

      for (int[] loop : loops) {
         double reach = gap(loop) ? 7.0 : 9.0;
         double[][] lines = new double[steps + 1][];
         int[] colors = new int[steps + 1];

         for (int i = 0; i <= steps; i++) {
            double d = (double)i / steps;
            lines[i] = outline(loop, r, reach * d, y, 8);
            colors[i] = shade(color, alpha * (1.0 - smooth(d)) * (1.0 - 0.35 * d));
         }

         WorldOverlay.strip(lines, colors);
      }
   }

   private static boolean gap(int[] loop) {
      long area = 0L;

      for (int i = 0; i < loop.length; i += 4) {
         int j = (i + 4) % loop.length;
         area += (long)loop[i] * loop[j + 1] - (long)loop[j] * loop[i + 1];
      }

      return area < 0L;
   }

   static List<int[]> loops(Set<Long> keys) {
      Map<Long, Integer> out = new HashMap<>();

      for (long key : keys) {
         int x = (int)key;
         int z = (int)(key >> 32);
         if (!keys.contains(at(x, z - 1))) {
            out.merge(at(x, z), 1, (a, b) -> a | b);
         }

         if (!keys.contains(at(x + 1, z))) {
            out.merge(at(x + 1, z), 2, (a, b) -> a | b);
         }

         if (!keys.contains(at(x, z + 1))) {
            out.merge(at(x + 1, z + 1), 4, (a, b) -> a | b);
         }

         if (!keys.contains(at(x - 1, z))) {
            out.merge(at(x, z + 1), 8, (a, b) -> a | b);
         }
      }

      List<int[]> loops = new ArrayList<>();

      for (long start : new ArrayList<>(out.keySet())) {
         while (out.get(start) != 0) {
            int first = Integer.numberOfTrailingZeros(out.get(start));
            int dir = first;
            int xx = (int)start;
            int zx = (int)(start >> 32);
            List<Integer> corners = new ArrayList<>();

            while (true) {
               long here = at(xx, zx);
               int left = out.get(here);
               if ((left & 1 << dir) == 0) {
                  break;
               }

               out.put(here, left & ~(1 << dir));
               xx += DX[dir];
               zx += DZ[dir];
               int next = out.getOrDefault(at(xx, zx), 0);
               int turn = -1;
               if (at(xx, zx) == start) {
                  next |= 1 << first;
               }

               for (int t : TURNS) {
                  if (turn < 0 && (next & 1 << (dir + t & 3)) != 0) {
                     turn = dir + t & 3;
                  }
               }

               if (turn < 0) {
                  break;
               }

               if (turn != dir) {
                  corners.add(xx);
                  corners.add(zx);
                  corners.add(dir);
                  corners.add(turn);
               }

               dir = turn;
            }

            if (corners.size() >= 16) {
               loops.add(corners.stream().mapToInt(Integer::intValue).toArray());
            }
         }
      }

      return loops;
   }

   private static long at(int x, int z) {
      return x & 4294967295L | (long)z << 32;
   }

   private static double[] outline(int[] loop, double r, double by, double y, int bends) {
      int points = 0;

      for (int i = 0; i < loop.length; i += 4) {
         points += (loop[i + 3] - loop[i + 2] & 3) == 1 ? bends + 1 : 1;
      }

      double[] out = new double[points * 3];
      double bend = Math.max(0.0, r + by);
      int k = 0;

      for (int i = 0; i < loop.length; i += 4) {
         int in = loop[i + 2];
         int to = loop[i + 3];
         double ax = DZ[in];
         double az = -DX[in];
         double bx = DZ[to];
         double bz = -DX[to];
         double x = loop[i] * 16 + by * (ax + bx);
         double z = loop[i + 1] * 16 + by * (az + bz);
         if ((to - in & 3) != 1) {
            out[k++] = x;
            out[k++] = y;
            out[k++] = z;
         } else {
            for (int j = 0; j <= bends; j++) {
               double a = (Math.PI / 2) * j / bends;
               double c = Math.cos(a) - 1.0;
               double d = Math.sin(a) - 1.0;
               out[k++] = x + bend * (ax * c + bx * d);
               out[k++] = y;
               out[k++] = z + bend * (az * c + bz * d);
            }
         }
      }

      return out;
   }

   interface Outline {
      double[] at(double var1);
   }
}
