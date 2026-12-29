package dev.anchur.client.render.caves;

import java.util.Arrays;

public final class CaveWalls {
   public static final int SIDE_PX = 0;
   public static final int SIDE_NX = 1;
   public static final int SIDE_PY = 2;
   public static final int SIDE_NY = 3;
   public static final int SIDE_PZ = 4;
   public static final int SIDE_NZ = 5;
   public static final int FLUID_NONE = 0;
   public static final int FLUID_WATER = 1;
   public static final int FLUID_LAVA = 2;
   private static final byte SOLID = 1;
   private static final byte CAVE = 2;
   private static final int[][] DIRS = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

   private CaveWalls() {
   }

   public static int pack(int x, int z, int y, int side, int fluid) {
      return x | z << 4 | y << 8 | side << 17 | fluid << 20;
   }

   public static int x(int f) {
      return f & 15;
   }

   public static int z(int f) {
      return f >> 4 & 15;
   }

   public static int y(int f) {
      return f >> 8 & 511;
   }

   public static int side(int f) {
      return f >> 17 & 7;
   }

   public static int fluid(int f) {
      return f >> 20 & 3;
   }

   public static int du(int e) {
      return e & 4095;
   }

   public static int dv(int e) {
      return e >> 12 & 4095;
   }

   public static int scale(int e) {
      return e >> 24 & 15;
   }

   public static int[] quads(byte[] c, byte[] west, byte[] east, byte[] north, byte[] south, int height, int s) {
      int n = 16 / s;
      int ny = height / s;
      byte[] me = cells(c, height, s);
      byte[] w = cells(west, height, s);
      byte[] e = cells(east, height, s);
      byte[] no = cells(north, height, s);
      byte[] so = cells(south, height, s);
      int maxV = Math.max(1, 8 / s);
      int[] out = new int[256];
      int count = 0;

      for (int side = 0; side < 6; side++) {
         int nA = side < 2 ? n : (side < 4 ? ny : n);
         int nU = n;
         int nV = side < 2 ? ny : (side < 4 ? n : ny);
         boolean vertical = side != 2 && side != 3;
         int[] d = DIRS[side];
         byte[] mask = new byte[n * nV];

         for (int a = 0; a < nA; a++) {
            boolean any = false;

            for (int v = 0; v < nV; v++) {
               for (int u = 0; u < nU; u++) {
                  int x = side < 2 ? a : u;
                  int y = side < 2 ? v : (side < 4 ? a : v);
                  int z = side < 2 ? u : (side < 4 ? v : a);
                  byte code = me[(y * n + z) * n + x];
                  boolean wall = code >= 2 && at(me, w, e, no, so, n, ny, x + d[0], y + d[1], z + d[2]) == 1;
                  mask[v * nU + u] = wall ? code : 0;
                  any |= wall;
               }
            }

            if (any) {
               for (int v = 0; v < nV; v++) {
                  for (int u = 0; u < nU; u++) {
                     byte code = mask[v * nU + u];
                     if (code != 0) {
                        int du = 1;

                        while (u + du < nU && mask[v * nU + u + du] == code) {
                           du++;
                        }

                        int dv;
                        label177:
                        for (dv = 1; v + dv < nV && (!vertical || dv < maxV); dv++) {
                           for (int k = 0; k < du; k++) {
                              if (mask[(v + dv) * nU + u + k] != code) {
                                 break label177;
                              }
                           }
                        }

                        for (int j = 0; j < dv; j++) {
                           Arrays.fill(mask, (v + j) * nU + u, (v + j) * nU + u + du, (byte)0);
                        }

                        int x = side < 2 ? a : u;
                        int y = side < 2 ? v : (side < 4 ? a : v);
                        int z = side < 2 ? u : (side < 4 ? v : a);
                        if (count + 2 > out.length) {
                           out = Arrays.copyOf(out, out.length * 2);
                        }

                        out[count++] = pack(x * s, z * s, y * s, side, code - 2);
                        out[count++] = du * s | dv * s << 12 | s << 24;
                     }
                  }
               }
            }
         }
      }

      return Arrays.copyOf(out, count);
   }

   private static byte at(byte[] me, byte[] w, byte[] e, byte[] no, byte[] so, int n, int ny, int x, int y, int z) {
      if (y >= 0 && y < ny) {
         byte[] g = me;
         if (x < 0) {
            g = w;
            x += n;
         } else if (x >= n) {
            g = e;
            x -= n;
         } else if (z < 0) {
            g = no;
            z += n;
         } else if (z >= n) {
            g = so;
            z -= n;
         }

         return g == null ? 0 : g[(y * n + z) * n + x];
      } else {
         return 0;
      }
   }

   static byte[] cells(byte[] c, int height, int s) {
      if (c == null) {
         return null;
      } else {
         boolean[] sky = new boolean[c.length];

         for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
               for (int y = height - 1; y >= 0 && c[(y * 16 + z) * 16 + x] >= 2; y--) {
                  sky[(y * 16 + z) * 16 + x] = true;
               }
            }
         }

         int n = 16 / s;
         int ny = height / s;
         int total = s * s * s;
         byte[] out = new byte[n * n * ny];

         for (int cy = 0; cy < ny; cy++) {
            for (int cz = 0; cz < n; cz++) {
               for (int cx = 0; cx < n; cx++) {
                  int rock = 0;
                  int air = 0;
                  int water = 0;
                  int lava = 0;

                  for (int y = cy * s; y < cy * s + s; y++) {
                     for (int z = cz * s; z < cz * s + s; z++) {
                        for (int x = cx * s; x < cx * s + s; x++) {
                           int i = (y * 16 + z) * 16 + x;
                           byte t = c[i];
                           if (t == 1) {
                              rock++;
                           } else if (t >= 2 && !sky[i]) {
                              if (t == 3) {
                                 water++;
                              } else if (t == 4) {
                                 lava++;
                              } else {
                                 air++;
                              }
                           }
                        }
                     }
                  }

                  int cave = air + water + lava;
                  byte code = 0;
                  if (cave * 4 >= total) {
                     code = (byte)(2 + (water * 2 >= cave ? 1 : (lava * 2 >= cave ? 2 : 0)));
                  } else if (rock * 4 >= total * 3) {
                     code = 1;
                  }

                  out[(cy * n + cz) * n + cx] = code;
               }
            }
         }

         return out;
      }
   }
}
