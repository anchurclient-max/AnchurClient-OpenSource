package dev.anchur.client.render.caves;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public final class CaveScanner {
   public static final int[] RATING_CELLS = new int[]{2000, 4000, 8000, 16000, 32000, 64000, 128000};

   private CaveScanner() {
   }

   public static int rating(int cells) {
      int r = 0;

      while (r < RATING_CELLS.length && cells >= RATING_CELLS[r]) {
         r++;
      }

      return r;
   }

   public static boolean[] sky(Grid g) {
      int sx = g.sizeX;
      int sy = g.sizeY;
      int sz = g.sizeZ;
      boolean[] sky = new boolean[sx * sy * sz];

      for (int x = 0; x < sx; x++) {
         for (int z = 0; z < sz; z++) {
            for (int y = sy - 1; y >= 0 && g.open(g.minX + x, g.minY + y, g.minZ + z); y--) {
               sky[(y * sz + z) * sx + x] = true;
            }
         }
      }

      return sky;
   }

   public static List<CaveScanner.Cave> scan(Grid g, int minCells) {
      int sx = g.sizeX;
      int sy = g.sizeY;
      int sz = g.sizeZ;
      boolean[] visited = sky(g);
      List<CaveScanner.Cave> caves = new ArrayList<>();
      int[] queue = new int[1024];
      int[][] dirs = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

      for (int start = 0; start < visited.length; start++) {
         if (!visited[start] && open(g, start)) {
            int head = 0;
            int tail = 0;
            int water = 0;
            int lava = 0;
            boolean cut = false;
            queue[tail++] = start;
            visited[start] = true;

            while (head < tail) {
               int i = queue[head++];
               int x = i % sx;
               int z = i / sx % sz;
               int y = i / (sx * sz);
               byte type = g.get(g.minX + x, g.minY + y, g.minZ + z);
               if (type == 3) {
                  water++;
               }

               if (type == 4) {
                  lava++;
               }

               for (int[] d : dirs) {
                  int nx = x + d[0];
                  int ny = y + d[1];
                  int nz = z + d[2];
                  if (nx >= 0 && ny >= 0 && nz >= 0 && nx < sx && ny < sy && nz < sz) {
                     int n = (ny * sz + nz) * sx + nx;
                     if (!visited[n] && open(g, n)) {
                        visited[n] = true;
                        if (tail == queue.length) {
                           queue = Arrays.copyOf(queue, queue.length * 2);
                        }

                        queue[tail++] = n;
                     }
                  } else {
                     cut = true;
                  }
               }
            }

            if (tail >= minCells) {
               double cx = 0.0;
               double cy = 0.0;
               double cz = 0.0;

               for (int k = 0; k < tail; k++) {
                  int ix = queue[k];
                  cx += ix % sx;
                  cz += ix / sx % sz;
                  cy += ix / (sx * sz);
               }

               cx /= tail;
               cy /= tail;
               cz /= tail;
               int best = queue[0];
               double bestD = Double.MAX_VALUE;

               for (int k = 0; k < tail; k++) {
                  int ix = queue[k];
                  double dx = ix % sx - cx;
                  double dz = ix / sx % sz - cz;
                  double dy = ix / (sx * sz) - cy;
                  double dxx = dx * dx + dy * dy + dz * dz;
                  if (dxx < bestD) {
                     bestD = dxx;
                     best = ix;
                  }
               }

               int ax = g.minX + best % sx;
               int az = g.minZ + best / sx % sz;
               int ay = g.minY + best / (sx * sz);

               while (g.open(ax, ay - 1, az)) {
                  ay--;
               }

               caves.add(new CaveScanner.Cave(ax, ay, az, tail, rating(tail), cut, water, lava));
            }
         }
      }

      caves.sort(Comparator.comparingInt(CaveScanner.Cave::cells).reversed());
      return caves;
   }

   private static boolean open(Grid g, int i) {
      int x = i % g.sizeX;
      int z = i / g.sizeX % g.sizeZ;
      int y = i / (g.sizeX * g.sizeZ);
      return g.open(g.minX + x, g.minY + y, g.minZ + z);
   }

   public record Cave(int x, int y, int z, int cells, int rating, boolean cut, int water, int lava) {
   }
}
