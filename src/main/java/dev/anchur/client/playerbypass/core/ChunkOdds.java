package dev.anchur.client.playerbypass.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public final class ChunkOdds {
   private static final double HEAT = 1.0;
   private static final double CAP = 2.0;
   private static final double SQUARE = 0.3;
   private static final double OUTSIDE = 0.04;
   private static final double FRESH = 0.06;
   private static final double SIZE = 0.6;
   private static final double STAY = 0.55;
   private static final double WALK = 0.33;
   private static final double STEP = 2.2;
   private static final double ROAM = 0.12;
   private static final double ROAM_LATE = 0.6;
   private static final double ROAM_MOST = 0.75;
   private static final int LEAST = 3;
   private static final int WIDEST = 12;
   private static final int EDGE = 11;
   private static final int WIDE = 56;
   private static final int MOST = 60;
   private static final double DOUBT = 0.03;

   private ChunkOdds() {
   }

   private static long key(int x, int z) {
      return x & 4294967295L | (long)z << 32;
   }

   public static ChunkOdds.Odds solve(List<PinpointSolver.Observation> marks, long[] fresh, List<ChunkOdds.Clue> clues, double rate) {
      long gap = (long)Math.clamp(rate * 2.3, 4000.0, 20000.0);
      List<PinpointSolver.Observation> sorted = new ArrayList<>(marks);
      sorted.sort((a, b) -> Integer.compare(a.id(), b.id()));
      Map<Long, Integer> oldest = new LinkedHashMap<>();

      for (PinpointSolver.Observation o : sorted) {
         oldest.putIfAbsent(key(o.cx(), o.cz()), o.id());
      }

      int n = oldest.size();
      if (n == 0) {
         return null;
      } else {
         int[] id = new int[n];
         int[] x = new int[n];
         int[] z = new int[n];
         int at = 0;
         int minX = Integer.MAX_VALUE;
         int maxX = Integer.MIN_VALUE;
         int minZ = Integer.MAX_VALUE;
         int maxZ = Integer.MIN_VALUE;

         for (Entry<Long, Integer> e : oldest.entrySet()) {
            id[at] = e.getValue();
            x[at] = (int)e.getKey().longValue();
            z[at] = (int)(e.getKey() >>> 32);
            minX = Math.min(minX, x[at]);
            maxX = Math.max(maxX, x[at]);
            minZ = Math.min(minZ, z[at]);
            maxZ = Math.max(maxZ, z[at++]);
         }

         fresh = Arrays.stream(fresh).filter(fx -> !oldest.containsKey(fx)).toArray();
         int from = 0;
         int to = 0;
         int i = 0;

         while (i < n) {
            int k = i + 1;

            while (k < n && (long)id[k] - id[k - 1] <= gap) {
               k++;
            }

            if (k - i > to - from) {
               from = i;
               to = k;
            }

            i = k;
         }

         double late = (double)(n - (to - from)) / n;
         int m = Math.min(60, to - from);
         int[] ax = new int[m];
         int[] az = new int[m];

         for (int ix = 0; ix < m; ix++) {
            int k = from + (int)((long)ix * (to - from) / m);
            ax[ix] = x[k];
            az[ix] = z[k];
         }

         int w = Math.min(56, maxX - minX + 22 + 1);
         int h = Math.min(56, maxZ - minZ + 22 + 1);
         int size = w * h;
         int x0 = Math.floorDiv(minX + maxX - w + 1, 2);
         int z0 = Math.floorDiv(minZ + maxZ - h + 1, 2);
         double[] order = new double[size];
         double[] d = new double[m];

         for (int k = 0; k < size; k++) {
            int px = x0 + k % w;
            int pz = z0 + k / w;

            for (int ix = 0; ix < m; ix++) {
               int dx = Math.abs(ax[ix] - px);
               int dz = Math.abs(az[ix] - pz);
               d[ix] = 0.3 * Math.max(dx, dz) + 0.7 * Math.sqrt(dx * dx + dz * dz);
            }

            double wrong = 0.0;

            for (int ix = 0; ix < m; ix++) {
               for (int j = ix + 1; j < m; j++) {
                  if (d[ix] > d[j]) {
                     wrong += Math.min(2.0, d[ix] - d[j]);
                  }
               }
            }

            order[k] = -1.0 * wrong / Math.sqrt(m);
         }

         double roam = Math.min(0.75, 0.12 + 0.6 * late);
         double stay = 0.55 * (1.0 - roam) / 0.8800000000000001;
         double walk = 1.0 - roam - stay;
         double[][] logs = new double[13][];
         int[] arrived = new int[13];
         double top = Double.NEGATIVE_INFINITY;

         for (int load = 3; load <= 12; load++) {
            double[] start = new double[size];
            double most = Double.NEGATIVE_INFINITY;

            for (int k = 0; k < size; k++) {
               double v = order[k];

               for (int ix = 0; ix < m; ix++) {
                  v += outside(ax[ix], az[ix], x0 + k % w, z0 + k / w, load);
               }

               start[k] = v;
               if (v > most) {
                  most = v;
                  arrived[load] = k;
               }
            }

            double all = 0.0;
            double spreadAll = 0.0;

            for (int k = 0; k < size; k++) {
               all += start[k] = Math.exp(start[k] - most);
            }

            double[] spread = spread(start, w, h);
            double[] out = logs[load] = new double[size];

            for (double v : spread) {
               spreadAll += v;
            }

            double small = 0.6 * Math.min(n, 20) * Math.log(Math.max((2 * load + 1) * (2 * load + 1), Math.min(n, 9)));

            for (int k = 0; k < size; k++) {
               int px = x0 + k % w;
               int pz = z0 + k / w;
               int inside = 0;
               double v = most - small + Math.log(stay * start[k] + walk * spread[k] * all / Math.max(1.0E-9, spreadAll) + roam * all / size + 1.0E-12);

               for (int ix = 0; ix < n; ix++) {
                  v += outside(x[ix], z[ix], px, pz, load + 1);
               }

               for (long f : fresh) {
                  if (Math.max(Math.abs((int)f - px), Math.abs((int)(f >>> 32) - pz)) <= load) {
                     inside++;
                  }
               }

               v += Math.log(0.06) * Math.min(inside, 6) - (inside > 6 ? Math.log(inside - 5) : 0.0);
               out[k] = v;
               top = Math.max(top, v);
            }
         }

         double[] p = new double[size];
         double[] radius = new double[13];

         for (int load = 3; load <= 12; load++) {
            for (int k = 0; k < size; k++) {
               double v = Math.exp(logs[load][k] - top);
               p[k] += v;
               radius[load] += v;
            }
         }

         double sum = 0.0;

         for (double v : p) {
            sum += v;
         }

         boolean seen = false;

         for (ChunkOdds.Clue c : clues) {
            double close = 0.0;
            double[] q = new double[size];

            for (int k = 0; k < size; k++) {
               double dx = x0 + k % w + 0.5 - c.x();
               double dz = z0 + k / w + 0.5 - c.z();
               double g = Math.exp(-(dx * dx + dz * dz) / (2.0 * c.off() * c.off()));
               q[k] = p[k] * (0.03 + g);
               if (g > 0.3) {
                  close += p[k];
               }
            }

            if (!(close < sum * 0.005)) {
               p = q;
               sum = 0.0;

               for (double v : q) {
                  sum += v;
               }

               seen = true;
            }
         }

         double best = -1.0;
         double chance = 0.0;
         int bx = 1;
         int bz = 1;

         for (int jx = 1; jx < h - 1; jx++) {
            for (int ix = 1; ix < w - 1; ix++) {
               double v = 0.0;

               for (int kx = 0; kx < 9; kx++) {
                  v += p[(jx - 1 + kx / 3) * w + ix - 1 + kx % 3];
               }

               double lean = v + 0.001 * p[jx * w + ix];
               if (lean > best) {
                  best = lean;
                  chance = v;
                  bx = ix;
                  bz = jx;
               }
            }
         }

         int likely = 3;

         for (int load = 3; load <= 12; load++) {
            if (radius[load] > radius[likely]) {
               likely = load;
            }
         }

         boolean moved = m >= 6 && Math.max(Math.abs(arrived[likely] % w - bx), Math.abs(arrived[likely] / w - bz)) >= 3;
         return new ChunkOdds.Odds(x0 + bx, z0 + bz, chance / sum, n, moved, seen);
      }
   }

   private static double outside(int x, int z, int px, int pz, int load) {
      int d = Math.max(Math.abs(x - px), Math.abs(z - pz));
      return d <= load ? 0.0 : Math.log(0.04) * Math.min(3.0, 1.0 + 0.35 * (d - load - 1));
   }

   private static double[] spread(double[] p, int w, int h) {
      double keep = Math.exp(-0.45454545454545453);
      double[] row = new double[p.length];
      double[] out = new double[p.length];

      for (int j = 0; j < h; j++) {
         line(p, row, j * w, 1, w, keep);
      }

      for (int i = 0; i < w; i++) {
         line(row, out, i, w, h, keep);
      }

      return out;
   }

   private static void line(double[] in, double[] out, int start, int step, int n, double keep) {
      double v = 0.0;

      for (int i = 0; i < n; i++) {
         out[start + i * step] = v = v * keep + in[start + i * step];
      }

      v = 0.0;

      for (int i = n - 1; i >= 0; i--) {
         out[start + i * step] = out[start + i * step] + v;
         v = (v + in[start + i * step]) * keep;
      }
   }

   public record Clue(double x, double z, double off) {
   }

   public record Odds(int x, int z, double square, int mobs, boolean moved, boolean seen) {
      public int bestX() {
         return this.x;
      }

      public int bestZ() {
         return this.z;
      }

      public boolean clear() {
         return (this.mobs >= 6 || this.seen) && this.square >= 0.75;
      }

      public int percent() {
         return (int)Math.min(90L, Math.round(this.square * 100.0));
      }
   }
}
