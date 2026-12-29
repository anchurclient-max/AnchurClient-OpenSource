package dev.anchur.client.render.knife;

import java.util.Arrays;
import net.minecraft.class_4588;
import org.joml.Vector3f;

final class KnifeGlow {
   private static final int MAX = 62;
   private static final int MARGIN = 10;
   private float[] pts = new float[28672];
   private int count;
   private final float[][] grid = new float[5][];
   private final float[][] wide = new float[5][];
   private float[] tight;
   private float[] scratch;

   void clear() {
      this.count = 0;
   }

   void add(float x, float y, float z, float shine, int rgb) {
      if (this.count * 7 + 7 > this.pts.length) {
         this.pts = Arrays.copyOf(this.pts, this.pts.length * 2);
      }

      int i = this.count++ * 7;
      this.pts[i] = x;
      this.pts[i + 1] = y;
      this.pts[i + 2] = z;
      this.pts[i + 3] = shine;
      this.pts[i + 4] = rgb >> 16 & 0xFF;
      this.pts[i + 5] = rgb >> 8 & 0xFF;
      this.pts[i + 6] = rgb & 0xFF;
   }

   void draw(class_4588 vc, float unit, float strength) {
      if (this.count != 0) {
         Vector3f f = new Vector3f();

         for (int i = 0; i < this.count; i++) {
            f.add(this.pts[i * 7], this.pts[i * 7 + 1], this.pts[i * 7 + 2]);
         }

         f.div(this.count);
         float away = f.length();
         if (!(away < 0.001F)) {
            f.div(away);
            Vector3f r = Math.abs(f.y) < 0.95F ? new Vector3f(f).cross(0.0F, 1.0F, 0.0F).normalize() : new Vector3f(f).cross(1.0F, 0.0F, 0.0F).normalize();
            Vector3f u = new Vector3f(r).cross(f);
            float x0 = Float.MAX_VALUE;
            float y0 = Float.MAX_VALUE;
            float x1 = -Float.MAX_VALUE;
            float y1 = -Float.MAX_VALUE;

            for (int i = 0; i < this.count; i++) {
               int o = i * 7;
               float x = this.pts[o];
               float y = this.pts[o + 1];
               float z = this.pts[o + 2];
               float d = f.x * x + f.y * y + f.z * z;
               if (d < away * 0.15F) {
                  this.pts[o + 3] = 0.0F;
               } else {
                  float px = (r.x * x + r.y * y + r.z * z) / d;
                  float py = (u.x * x + u.y * y + u.z * z) / d;
                  this.pts[o] = px;
                  this.pts[o + 1] = py;
                  this.pts[o + 2] = d;
                  x0 = Math.min(x0, px);
                  y0 = Math.min(y0, py);
                  x1 = Math.max(x1, px);
                  y1 = Math.max(y1, py);
               }
            }

            if (!(x1 < x0)) {
               float cell = Math.max(unit * 0.4F / away, Math.max(x1 - x0, y1 - y0) / 42.0F);
               int w = (int)Math.ceil((x1 - x0) / cell) + 20 + 1;
               int h = (int)Math.ceil((y1 - y0) / cell) + 20 + 1;
               int n = w * h;

               for (int c = 0; c < 5; c++) {
                  if (this.grid[c] != null && this.grid[c].length >= n) {
                     Arrays.fill(this.grid[c], 0, n, 0.0F);
                  } else {
                     this.grid[c] = new float[n];
                     this.wide[c] = new float[n];
                  }
               }

               if (this.tight == null || this.tight.length < n) {
                  this.tight = new float[n];
                  this.scratch = new float[n];
               }

               float full = 1.6F * (cell * away / unit) * (cell * away / unit);

               for (int ix = 0; ix < this.count; ix++) {
                  int o = ix * 7;
                  float shine = this.pts[o + 3];
                  if (!(shine <= 0.0F)) {
                     shine /= full;
                     float gx = (this.pts[o] - x0) / cell + 10.0F;
                     float gy = (this.pts[o + 1] - y0) / cell + 10.0F;
                     int ixx = (int)gx;
                     int iy = (int)gy;
                     float fx = gx - ixx;
                     float fy = gy - iy;

                     for (int k = 0; k < 4; k++) {
                        int at = (iy + (k >> 1)) * w + ixx + (k & 1);
                        float a = shine * ((k & 1) == 1 ? fx : 1.0F - fx) * (k >= 2 ? fy : 1.0F - fy);
                        this.grid[0][at] = this.grid[0][at] + a;
                        this.grid[1][at] = this.grid[1][at] + a * this.pts[o + 2];
                        this.grid[2][at] = this.grid[2][at] + a * this.pts[o + 4];
                        this.grid[3][at] = this.grid[3][at] + a * this.pts[o + 5];
                        this.grid[4][at] = this.grid[4][at] + a * this.pts[o + 6];
                     }
                  }
               }

               for (int ixx = 0; ixx < n; ixx++) {
                  if (this.grid[0][ixx] > 1.0F) {
                     float k = 1.0F / this.grid[0][ixx];

                     for (int cx = 0; cx < 5; cx++) {
                        this.grid[cx][ixx] = this.grid[cx][ixx] * k;
                     }
                  }
               }

               System.arraycopy(this.grid[0], 0, this.tight, 0, n);
               this.blur(this.tight, w, h, 1, 1);

               for (int cx = 0; cx < 5; cx++) {
                  System.arraycopy(this.grid[cx], 0, this.wide[cx], 0, n);
                  this.blur(this.wide[cx], w, h, 3, 3);
               }

               float[] alpha = this.scratch;

               for (int ixxx = 0; ixxx < n; ixxx++) {
                  alpha[ixxx] = strength * (float)(1.0 - Math.exp(-(0.55 * this.tight[ixxx] + 2.1 * this.wide[0][ixxx])));
               }

               for (int y = 0; y + 1 < h; y++) {
                  for (int x = 0; x + 1 < w; x++) {
                     int ixxx = y * w + x;
                     if (!(alpha[ixxx] < 0.004F) || !(alpha[ixxx + 1] < 0.004F) || !(alpha[ixxx + w] < 0.004F) || !(alpha[ixxx + w + 1] < 0.004F)) {
                        this.corner(vc, f, r, u, x, y, ixxx, x0, y0, cell, unit, alpha);
                        this.corner(vc, f, r, u, x + 1, y, ixxx + 1, x0, y0, cell, unit, alpha);
                        this.corner(vc, f, r, u, x + 1, y + 1, ixxx + w + 1, x0, y0, cell, unit, alpha);
                        this.corner(vc, f, r, u, x, y + 1, ixxx + w, x0, y0, cell, unit, alpha);
                     }
                  }
               }
            }
         }
      }
   }

   private void corner(class_4588 vc, Vector3f f, Vector3f r, Vector3f u, int x, int y, int i, float x0, float y0, float cell, float unit, float[] alpha) {
      float px = x0 + (x - 10) * cell;
      float py = y0 + (y - 10) * cell;
      float m = this.wide[0][i];
      if (m < 1.0E-7F) {
         float d = this.near(i, x, y);
         vc.method_22912((f.x + r.x * px + u.x * py) * d, (f.y + r.y * px + u.y * py) * d, (f.z + r.z * px + u.z * py) * d).method_39415(0);
      } else {
         float d = this.wide[1][i] / m + unit * 0.35F;
         int red = Math.clamp((long)Math.round(this.wide[2][i] / m), 0, 255);
         int green = Math.clamp((long)Math.round(this.wide[3][i] / m), 0, 255);
         int blue = Math.clamp((long)Math.round(this.wide[4][i] / m), 0, 255);
         vc.method_22912((f.x + r.x * px + u.x * py) * d, (f.y + r.y * px + u.y * py) * d, (f.z + r.z * px + u.z * py) * d)
            .method_39415(Math.clamp((long)Math.round(alpha[i] * 255.0F), 0, 255) << 24 | red << 16 | green << 8 | blue);
      }
   }

   private float near(int i, int x, int y) {
      float best = 0.0F;
      float sum = 0.0F;
      int c = 0;

      while (c < this.count) {
         if (this.pts[c * 7 + 3] > 0.0F) {
            best += this.pts[c * 7 + 2];
            sum++;
         }

         c += Math.max(1, this.count / 16);
      }

      return sum == 0.0F ? 1.0F : best / sum;
   }

   private void blur(float[] a, int w, int h, int radius, int passes) {
      float k = 1.0F / (radius * 2 + 1);
      float[] line = new float[Math.max(w, h)];

      for (int p = 0; p < passes; p++) {
         for (int y = 0; y < h; y++) {
            run(a, y * w, 1, w, radius, k, line);
         }

         for (int x = 0; x < w; x++) {
            run(a, x, w, h, radius, k, line);
         }
      }
   }

   private static void run(float[] a, int from, int step, int n, int radius, float k, float[] line) {
      for (int i = 0; i < n; i++) {
         line[i] = a[from + i * step];
      }

      float sum = 0.0F;

      for (int i = 0; i <= radius && i < n; i++) {
         sum += line[i];
      }

      for (int i = 0; i < n; i++) {
         a[from + i * step] = Math.max(0.0F, sum * k);
         if (i + radius + 1 < n) {
            sum += line[i + radius + 1];
         }

         if (i - radius >= 0) {
            sum -= line[i - radius];
         }
      }
   }
}
