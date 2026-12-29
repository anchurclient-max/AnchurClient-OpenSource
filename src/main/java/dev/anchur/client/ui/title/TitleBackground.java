package dev.anchur.client.ui.title;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import dev.anchur.client.ui.Theme;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import org.lwjgl.system.MemoryUtil;

public final class TitleBackground {
   private static final class_2960 ID = class_2960.method_60655("anchurclient", "title_contours");
   private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(rx -> {
      Thread t = new Thread(rx, "Anchur title background");
      t.setDaemon(true);
      t.setPriority(4);
      return t;
   });
   private static final long START = System.nanoTime();
   private static final float FPS = 40.0F;
   private static TitleBackground.Tex tex;
   private static int tw;
   private static int th;
   private static int[] buf;
   private static CompletableFuture<int[]> pending;
   private static long lastStart;
   private static boolean hasFrame;
   private static final int CELL = 4;
   private static final float LEVELS = 12.0F;
   private static final int[] P = new int[512];

   private TitleBackground() {
   }

   public static void render(class_332 g, int width, int height) {
      class_310 mc = class_310.method_1551();
      int fbW = mc.method_22683().method_4489();
      int fbH = mc.method_22683().method_4506();
      g.method_25294(0, 0, width, height, -16119282);
      if (fbW > 0 && fbH > 0) {
         int w = Math.max(320, Math.min(960, fbW / 2));
         int h = Math.max(1, Math.round(w * ((float)fbH / fbW)));
         if (tex == null || w != tw || h != th) {
            resize(mc, w, h);
         }

         if (pending != null && pending.isDone()) {
            int[] done = pending.getNow(null);
            pending = null;
            if (done != null && done == buf && done.length == tw * th) {
               class_1011 img = tex.method_4525();
               if (img != null) {
                  MemoryUtil.memIntBuffer(img.method_67769(), tw * th).put(done, 0, tw * th);
                  tex.method_4524();
                  hasFrame = true;
               }
            }
         }

         long now = System.nanoTime();
         if (pending == null && now - lastStart >= 25000000L) {
            lastStart = now;
            int[] out = buf;
            int cw = tw;
            int ch = th;
            float t = (float)(now - START) / 1.0E9F;
            int c1 = Theme.primary;
            int c2 = Theme.secondary;
            pending = CompletableFuture.supplyAsync(() -> {
               compute(out, cw, ch, t, c1, c2);
               return out;
            }, WORKER);
         }

         if (hasFrame) {
            g.method_25302(class_10799.field_56883, ID, 0, 0, 0.0F, 0.0F, width, height, tw, th, tw, th);
         }
      }
   }

   private static void resize(class_310 mc, int w, int h) {
      if (tex != null) {
         mc.method_1531().method_4615(ID);
      }

      tex = new TitleBackground.Tex(w, h);
      mc.method_1531().method_4616(ID, tex);
      tw = w;
      th = h;
      buf = new int[w * h];
      pending = null;
      hasFrame = false;
      lastStart = 0L;
   }

   private static void compute(int[] out, int w, int h, float t, int c1, int c2) {
      int gw = w / 4 + 3;
      int gh = h / 4 + 3;
      int n = gw * gh;
      float[] f = new float[n];
      float[] sh = new float[n];
      float[] mix = new float[n];
      double s = 1.55 / h;
      double tw1 = t * 0.045;
      double tf = t * 0.03;

      for (int gy = 0; gy < gh; gy++) {
         double y = gy * 4 * s;

         for (int gx = 0; gx < gw; gx++) {
            double x = gx * 4 * s;
            double wx = noise(x * 0.8 + 3.1, y * 0.8, tw1);
            double wy = noise(x * 0.8 - 1.7, y * 0.8 + 4.4, tw1 + 10.0);
            double qx = x + 0.6 * wx + t * 0.012;
            double qy = y + 0.6 * wy - t * 0.008;
            double v = noise(qx, qy, tf) + 0.42 * noise(qx * 2.03 + 7.0, qy * 2.03 - 3.0, tf * 1.6 + 4.0);
            int i = gy * gw + gx;
            f[i] = (float)v;
            double nx = x / 1.55;
            double ny = y / 1.55;
            sh[i] = (float)(0.62 + 0.38 * Math.sin(nx * 2.4 + ny * 1.6 - t * 0.55 + v * 9.0));
            mix[i] = (float)(0.5 + 0.5 * Math.sin(nx * 1.3 - ny * 0.7 + t * 0.12));
         }
      }

      float[] gxa = new float[n];
      float[] gya = new float[n];

      for (int gy = 0; gy < gh; gy++) {
         for (int gx = 0; gx < gw; gx++) {
            int i = gy * gw + gx;
            int l = gx > 0 ? i - 1 : i;
            int r = gx < gw - 1 ? i + 1 : i;
            int u = gy > 0 ? i - gw : i;
            int d = gy < gh - 1 ? i + gw : i;
            gxa[i] = (f[r] - f[l]) / ((r - l) * 4.0F);
            gya[i] = (f[d] - f[u]) / ((d - u) / gw * 4.0F);
         }
      }

      float r1 = (c1 >> 16 & 0xFF) / 255.0F;
      float g1 = (c1 >> 8 & 0xFF) / 255.0F;
      float b1 = (c1 & 0xFF) / 255.0F;
      float r2 = (c2 >> 16 & 0xFF) / 255.0F;
      float g2 = (c2 >> 8 & 0xFF) / 255.0F;
      float b2 = (c2 & 0xFF) / 255.0F;
      float br = 0.8F + 0.2F * r1;
      float bg = 0.8F + 0.2F * g1;
      float bb = 0.8F + 0.2F * b1;
      float invW = 2.0F / w;
      float invH = 2.0F / h;

      for (int y = 0; y < h; y++) {
         float fy = y / 4.0F;
         int cy = (int)fy;
         float ty = fy - cy;
         float vy = y * invH - 1.0F;

         for (int x = 0; x < w; x++) {
            float fx = x / 4.0F;
            int cx = (int)fx;
            float tx = fx - cx;
            int i00 = cy * gw + cx;
            int i10 = i00 + 1;
            int i01 = i00 + gw;
            int i11 = i01 + 1;
            float a00 = (1.0F - tx) * (1.0F - ty);
            float a10 = tx * (1.0F - ty);
            float a01 = (1.0F - tx) * ty;
            float a11 = tx * ty;
            float v = (f[i00] * a00 + f[i10] * a10 + f[i01] * a01 + f[i11] * a11) * 12.0F;
            float gxv = gxa[i00] * a00 + gxa[i10] * a10 + gxa[i01] * a01 + gxa[i11] * a11;
            float gyv = gya[i00] * a00 + gya[i10] * a10 + gya[i01] * a01 + gya[i11] * a11;
            float grad = (float)Math.sqrt(gxv * gxv + gyv * gyv) * 12.0F + 1.0E-5F;
            float shine = sh[i00] * a00 + sh[i10] * a10 + sh[i01] * a01 + sh[i11] * a11;
            float m = mix[i00] * a00 + mix[i10] * a10 + mix[i01] * a01 + mix[i11] * a11;
            int k = (int)Math.floor(v);
            float fr = v - k;
            float dist = Math.min(fr, 1.0F - fr) / grad;
            int li = fr < 0.5F ? k : k + 1;
            boolean major = Math.floorMod(li, 4) == 0;
            float core = 1.0F - smooth(0.25F, 1.15F, dist);
            float glow = 1.0F / (1.0F + dist * dist * 0.3F);
            float lineAmt = (core * (major ? 1.0F : 0.62F) + glow * (major ? 0.3F : 0.16F)) * shine;
            float band = 0.04F + 0.016F * Math.floorMod(k, 5) / 4.0F;
            float shadow = 0.5F + 0.5F * smooth(0.0F, 0.38F, fr);
            float vx = x * invW - 1.0F;
            float vign = 1.0F - 0.42F * (vx * vx * 0.6F + vy * vy);
            float base = band * shadow * vign;
            float lr = r1 + (r2 - r1) * m;
            float lg = g1 + (g2 - g1) * m;
            float lb = b1 + (b2 - b1) * m;
            float rr = base * br + lr * lineAmt;
            float gg = base * bg + lg * lineAmt;
            float bbv = base * bb + lb * lineAmt;
            float hot = core * core * (major ? 0.22F : 0.1F) * shine;
            rr += hot;
            gg += hot;
            bbv += hot;
            int R = clamp255(rr);
            int G = clamp255(gg);
            int B = clamp255(bbv);
            out[y * w + x] = 0xFF000000 | B << 16 | G << 8 | R;
         }
      }
   }

   private static float smooth(float e0, float e1, float x) {
      float t = (x - e0) / (e1 - e0);
      t = t < 0.0F ? 0.0F : (t > 1.0F ? 1.0F : t);
      return t * t * (3.0F - 2.0F * t);
   }

   private static int clamp255(float v) {
      int i = (int)(v * 255.0F + 0.5F);
      return i < 0 ? 0 : (i > 255 ? 255 : i);
   }

   private static double noise(double x, double y, double z) {
      int X = (int)Math.floor(x) & 0xFF;
      int Y = (int)Math.floor(y) & 0xFF;
      int Z = (int)Math.floor(z) & 0xFF;
      x -= Math.floor(x);
      y -= Math.floor(y);
      z -= Math.floor(z);
      double u = fade(x);
      double v = fade(y);
      double w = fade(z);
      int A = P[X] + Y;
      int AA = P[A] + Z;
      int AB = P[A + 1] + Z;
      int B = P[X + 1] + Y;
      int BA = P[B] + Z;
      int BB = P[B + 1] + Z;
      return lerp(
         w,
         lerp(v, lerp(u, grad(P[AA], x, y, z), grad(P[BA], x - 1.0, y, z)), lerp(u, grad(P[AB], x, y - 1.0, z), grad(P[BB], x - 1.0, y - 1.0, z))),
         lerp(
            v,
            lerp(u, grad(P[AA + 1], x, y, z - 1.0), grad(P[BA + 1], x - 1.0, y, z - 1.0)),
            lerp(u, grad(P[AB + 1], x, y - 1.0, z - 1.0), grad(P[BB + 1], x - 1.0, y - 1.0, z - 1.0))
         )
      );
   }

   private static double fade(double t) {
      return t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
   }

   private static double lerp(double t, double a, double b) {
      return a + t * (b - a);
   }

   private static double grad(int hash, double x, double y, double z) {
      int h = hash & 15;
      double u = h < 8 ? x : y;
      double v = h < 4 ? y : (h != 12 && h != 14 ? z : x);
      return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
   }

   static {
      int[] p = new int[256];
      int i = 0;

      while (i < 256) {
         p[i] = i++;
      }

      Random r = new Random(1372479213L);

      for (int ix = 255; ix > 0; ix--) {
         int j = r.nextInt(ix + 1);
         int tmp = p[ix];
         p[ix] = p[j];
         p[j] = tmp;
      }

      for (int ix = 0; ix < 512; ix++) {
         P[ix] = p[ix & 0xFF];
      }
   }

   private static final class Tex extends class_1043 {
      Tex(int w, int h) {
         super(() -> "vice title contours", w, h, false);
         this.field_63613 = RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR);
      }
   }
}
