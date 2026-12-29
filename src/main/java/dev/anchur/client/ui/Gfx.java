package dev.anchur.client.ui;

import dev.anchur.client.config.Settings;
import dev.anchur.client.imgui.Backdrop;
import dev.anchur.client.protect.NameProtect;
import imgui.ImDrawList;
import imgui.ImFont;
import imgui.ImFontGlyph;
import imgui.ImGui;
import java.util.HashMap;
import java.util.IdentityHashMap;
import org.lwjgl.opengl.GL11;

public final class Gfx {
   public static ImDrawList dl;
   public static float ox;
   public static float oy;
   public static float s = 1.0F;
   public static float alpha = 1.0F;
   private static float uvx;
   private static float uvy;
   private static final int SEGS = 14;
   private static final int N = 60;
   private static final float[] CX = new float[60];
   private static final float[] CY = new float[60];
   private static final float[] NX = new float[60];
   private static final float[] NY = new float[60];
   private static float curR;
   private static final float AA = 1.0F;
   private static final int SOFT = 8;
   private static final int BN = 96;
   private static final float[] BDX = new float[96];
   private static final float[] BDY = new float[96];
   private static final float[] BR = new float[96];
   private static float bcx;
   private static float bcy;
   public static float squashX = 1.0F;
   public static float squashY = 1.0F;
   private static final float[] GLASS_INSETS = new float[]{-0.5F, 0.5F, 2.5F, 5.5F, 10.0F, 16.0F, 25.0F, 38.0F};
   public static int glow = 0;
   private static final float[][] HALO = new float[][]{
      {-1.0F, 0.0F}, {1.0F, 0.0F}, {0.0F, -1.0F}, {0.0F, 1.0F}, {-0.7F, -0.7F}, {0.7F, 0.7F}, {-0.7F, 0.7F}, {0.7F, -0.7F}
   };
   private static final float ICON_K = 1.18F;
   private static final IdentityHashMap<ImFont, HashMap<Character, float[]>> GLYPH_MID = new IdentityHashMap<>();

   public static void begin(ImDrawList list, float originX, float originY, float scale) {
      dl = list;
      ox = originX;
      oy = originY;
      s = scale;
      alpha = 1.0F;
      uvx = ImGui.getFontTexUvWhitePixelX();
      uvy = ImGui.getFontTexUvWhitePixelY();
   }

   public static float X(float x) {
      return ox + x * s;
   }

   public static float Y(float y) {
      return oy + y * s;
   }

   public static float S(float v) {
      return v * s;
   }

   public static float ux(float px) {
      return (px - ox) / s;
   }

   public static float uy(float py) {
      return (py - oy) / s;
   }

   public static int argb(int a, int r, int g, int b) {
      return (a & 0xFF) << 24 | (r & 0xFF) << 16 | (g & 0xFF) << 8 | b & 0xFF;
   }

   public static int withAlpha(int c, float a) {
      int na = Math.round((c >>> 24 & 0xFF) * Math.max(0.0F, Math.min(1.0F, a)));
      return c & 16777215 | na << 24;
   }

   public static int white(float a) {
      return withAlpha(-1, a);
   }

   public static int black(float a) {
      return withAlpha(-16777216, a);
   }

   public static int lerpColor(int a, int b, float t) {
      t = Math.max(0.0F, Math.min(1.0F, t));
      int aa = a >>> 24 & 0xFF;
      int ar = a >> 16 & 0xFF;
      int ag = a >> 8 & 0xFF;
      int ab = a & 0xFF;
      int ba = b >>> 24 & 0xFF;
      int br = b >> 16 & 0xFF;
      int bg = b >> 8 & 0xFF;
      int bb = b & 0xFF;
      return argb(Math.round(aa + (ba - aa) * t), Math.round(ar + (br - ar) * t), Math.round(ag + (bg - ag) * t), Math.round(ab + (bb - ab) * t));
   }

   public static int brighten(int c, float amt) {
      return lerpColor(c, c & 0xFF000000 | 16777215, amt);
   }

   public static int darken(int c, float amt) {
      return lerpColor(c, c & 0xFF000000, amt);
   }

   public static int im(int c) {
      int a = Math.round((c >>> 24 & 0xFF) * alpha);
      if (a < 0) {
         a = 0;
      } else if (a > 255) {
         a = 255;
      }

      int r = c >> 16 & 0xFF;
      int g = c >> 8 & 0xFF;
      int b = c & 0xFF;
      return a << 24 | b << 16 | g << 8 | r;
   }

   private static int imA0(int c) {
      return im(c) & 16777215;
   }

   private static void outline(float x, float y, float w, float h, float r) {
      r = Math.max(0.0F, Math.min(r, Math.min(w, h) / 2.0F));
      curR = r;
      float[][] c = new float[][]{{x + r, y + r, 180.0F}, {x + w - r, y + r, 270.0F}, {x + w - r, y + h - r, 0.0F}, {x + r, y + h - r, 90.0F}};
      int n = 0;

      for (float[] cc : c) {
         for (int i = 0; i <= 14; i++) {
            double a = Math.toRadians(cc[2] + 90.0 * i / 14.0);
            CX[n] = cc[0];
            CY[n] = cc[1];
            NX[n] = (float)Math.cos(a);
            NY[n] = (float)Math.sin(a);
            n++;
         }
      }
   }

   private static float px(int i, float d) {
      float rr = curR + d;
      if (rr < 0.0F) {
         rr = 0.0F;
      }

      return CX[i] + NX[i] * rr;
   }

   private static float py(int i, float d) {
      float rr = curR + d;
      if (rr < 0.0F) {
         rr = 0.0F;
      }

      return CY[i] + NY[i] * rr;
   }

   private static void fillAA(float x, float y, float w, float h, float r, Gfx.ColorAt col) {
      if (!(w <= 0.0F) && !(h <= 0.0F)) {
         outline(x, y, w, h, r);
         float cx = x + w / 2.0F;
         float cy = y + h / 2.0F;
         int base = dl.getVtxCurrentIdx();
         dl.primReserve(540, 121);
         dl.primWriteVtx(cx, cy, uvx, uvy, im(col.at(cx, cy)));

         for (int i = 0; i < 60; i++) {
            float ix = px(i, -0.5F);
            float iy = py(i, -0.5F);
            float ex = px(i, 0.5F);
            float ey = py(i, 0.5F);
            int c = col.at(ix, iy);
            dl.primWriteVtx(ix, iy, uvx, uvy, im(c));
            dl.primWriteVtx(ex, ey, uvx, uvy, imA0(c));
         }

         for (int i = 0; i < 60; i++) {
            int a = base + 1 + i * 2;
            int b = base + 1 + (i + 1) % 60 * 2;
            dl.primWriteIdx(base);
            dl.primWriteIdx(a);
            dl.primWriteIdx(b);
            dl.primWriteIdx(a);
            dl.primWriteIdx(b);
            dl.primWriteIdx(a + 1);
            dl.primWriteIdx(b);
            dl.primWriteIdx(b + 1);
            dl.primWriteIdx(a + 1);
         }
      }
   }

   private static void band(float x, float y, float w, float h, float r, float d0, float d1, float a0, float a1, Gfx.ColorAt col) {
      outline(x, y, w, h, r);
      int base = dl.getVtxCurrentIdx();
      dl.primReserve(360, 120);

      for (int i = 0; i < 60; i++) {
         float ix = px(i, d0);
         float iy = py(i, d0);
         float ex = px(i, d1);
         float ey = py(i, d1);
         int c = col.at(ix, iy);
         dl.primWriteVtx(ix, iy, uvx, uvy, im(withAlpha(c, a0)));
         dl.primWriteVtx(ex, ey, uvx, uvy, im(withAlpha(c, a1)));
      }

      for (int i = 0; i < 60; i++) {
         int a = base + i * 2;
         int b = base + (i + 1) % 60 * 2;
         dl.primWriteIdx(a);
         dl.primWriteIdx(b);
         dl.primWriteIdx(a + 1);
         dl.primWriteIdx(b);
         dl.primWriteIdx(b + 1);
         dl.primWriteIdx(a + 1);
      }
   }

   private static Gfx.ColorAt linear(float x, float y, float w, float h, int c1, int c2, float gx, float gy) {
      float len = (float)Math.sqrt(gx * gx + gy * gy);
      if (len == 0.0F) {
         gx = 0.0F;
         gy = 1.0F;
         len = 1.0F;
      }

      float dx = gx / len;
      float dy = gy / len;
      float cx = x + w / 2.0F;
      float cy = y + h / 2.0F;
      float ext = Math.max(0.001F, Math.abs(dx) * w / 2.0F + Math.abs(dy) * h / 2.0F);
      return (px, py) -> lerpColor(c1, c2, ((px - cx) * dx + (py - cy) * dy) / ext * 0.5F + 0.5F);
   }

   private static Gfx.ColorAt linear3(float x, float y, float w, float h, int c1, int c2, int c3, float gx, float gy) {
      Gfx.ColorAt t = linear(x, y, w, h, -16777216, -1, gx, gy);
      return (px, py) -> {
         float k = (t.at(px, py) & 0xFF) / 255.0F;
         return k < 0.5F ? lerpColor(c1, c2, k * 2.0F) : lerpColor(c2, c3, (k - 0.5F) * 2.0F);
      };
   }

   public static void rectGradPx(float x, float y, float w, float h, float r, int c1, int c2, float gx, float gy) {
      fillAA(x, y, w, h, r, linear(x, y, w, h, c1, c2, gx, gy));
   }

   public static void strokeGradPx(float x, float y, float w, float h, float r, float th, int c1, int c2, float gx, float gy) {
      Gfx.ColorAt c = linear(x, y, w, h, c1, c2, gx, gy);
      band(x, y, w, h, r, -th - 0.5F, -th + 0.5F, 0.0F, 1.0F, c);
      band(x, y, w, h, r, -th + 0.5F, -0.5F, 1.0F, 1.0F, c);
      band(x, y, w, h, r, -0.5F, 0.5F, 1.0F, 0.0F, c);
   }

   public static void radialPx(float cx, float cy, float rad, int inner, int outer) {
      int n = 56;
      int base = dl.getVtxCurrentIdx();
      dl.primReserve(n * 3, n + 1);
      dl.primWriteVtx(cx, cy, uvx, uvy, im(inner));
      int o = im(outer);

      for (int i = 0; i < n; i++) {
         double a = (Math.PI * 2) * i / n;
         dl.primWriteVtx(cx + (float)Math.cos(a) * rad, cy + (float)Math.sin(a) * rad, uvx, uvy, o);
      }

      for (int i = 0; i < n; i++) {
         dl.primWriteIdx(base);
         dl.primWriteIdx(base + 1 + i);
         dl.primWriteIdx(base + 1 + (i + 1) % n);
      }
   }

   public static void rect(float x, float y, float w, float h, float r, int c) {
      fillAA(X(x), Y(y), S(w), S(h), S(r), (a, b) -> c);
   }

   public static void rectGrad(float x, float y, float w, float h, float r, int c1, int c2, float gx, float gy) {
      rectGradPx(X(x), Y(y), S(w), S(h), S(r), c1, c2, gx, gy);
   }

   public static void stroke(float x, float y, float w, float h, float r, int c, float th) {
      strokeGradPx(X(x), Y(y), S(w), S(h), S(r), Math.max(1.0F, S(th)), c, c, 0.0F, 1.0F);
   }

   public static void strokeGrad(float x, float y, float w, float h, float r, float th, int c1, int c2, float gx, float gy) {
      strokeGradPx(X(x), Y(y), S(w), S(h), S(r), Math.max(1.0F, S(th)), c1, c2, gx, gy);
   }

   public static void rim(float x, float y, float w, float h, float r, float th, int c1, int c2, int c3) {
      float px0 = X(x);
      float py0 = Y(y);
      float pw = S(w);
      float ph = S(h);
      float pr = S(r);
      float t = Math.max(1.0F, S(th));
      Gfx.ColorAt c = linear3(px0, py0, pw, ph, c1, c2, c3, 0.55F, 1.0F);
      band(px0, py0, pw, ph, pr, -t - 0.5F, -t + 0.5F, 0.0F, 1.0F, c);
      band(px0, py0, pw, ph, pr, -t + 0.5F, -0.5F, 1.0F, 1.0F, c);
      band(px0, py0, pw, ph, pr, -0.5F, 0.5F, 1.0F, 0.0F, c);
   }

   public static void glow(float x, float y, float w, float h, float r, int c, float size) {
      float k = Settings.glowIntensity;
      if (!(k <= 0.01F) && (c >>> 24 & 0xFF) != 0) {
         float px0 = X(x);
         float py0 = Y(y);
         float pw = S(w);
         float ph = S(h);
         float pr = S(r);
         float sz = S(size);
         int cc = withAlpha(c, 0.55F * k);
         band(px0, py0, pw, ph, pr, 0.0F, sz * 0.35F, 1.0F, 0.35F, (a, b) -> cc);
         band(px0, py0, pw, ph, pr, sz * 0.35F, sz, 0.35F, 0.0F, (a, b) -> cc);
      }
   }

   public static void feather(float x, float y, float w, float h, float r, int c, float size) {
      float px0 = X(x);
      float py0 = Y(y);
      float pw = S(w);
      float ph = S(h);
      float pr = S(r);
      float sz = S(size);
      band(px0, py0, pw, ph, pr, -0.5F, sz * 0.4F, 1.0F, 0.35F, (a, b) -> c);
      band(px0, py0, pw, ph, pr, sz * 0.4F, sz, 0.35F, 0.0F, (a, b) -> c);
   }

   private static float softEase(float t) {
      return (1.0F - t) * (1.0F - t) * (1.0F + 2.0F * t);
   }

   public static void softFill(float x, float y, float w, float h, float r, int c1, int c2, float size) {
      Gfx.ColorAt c = linear(X(x), Y(y), S(w), S(h), c1, c2, 1.0F, 0.0F);
      softMesh(x, y, w, h, r, size, 0.0F, 0.0F, c);
   }

   public static boolean softGlass(float x, float y, float w, float h, float r, float size) {
      Backdrop.request();
      int tex = Backdrop.texture();
      float sw = ImGui.getIO().getDisplaySizeX();
      float sh = ImGui.getIO().getDisplaySizeY();
      if (tex >= 0 && !(sw <= 0.0F) && !(sh <= 0.0F)) {
         dl.pushTextureID(tex);
         softMesh(x, y, w, h, r, size, sw, sh, (a, b) -> -1);
         dl.popTextureID();
         return true;
      } else {
         return false;
      }
   }

   private static void softMesh(float x, float y, float w, float h, float r, float size, float sw, float sh, Gfx.ColorAt col) {
      if (!(w <= 0.0F) && !(h <= 0.0F)) {
         float px0 = X(x);
         float py0 = Y(y);
         float pw = S(w);
         float ph = S(h);
         float sz = S(size);
         outline(px0, py0, pw, ph, S(r));
         float cx = px0 + pw / 2.0F;
         float cy = py0 + ph / 2.0F;
         boolean pic = sw > 0.0F;
         int base = dl.getVtxCurrentIdx();
         dl.primReserve(3060, 541);
         dl.primWriteVtx(cx, cy, pic ? cx / sw : uvx, pic ? 1.0F - cy / sh : uvy, im(col.at(cx, cy)));

         for (int k = 0; k <= 8; k++) {
            float t = k / 8.0F;
            float a = softEase(t);

            for (int i = 0; i < 60; i++) {
               float vx = px(i, sz * t);
               float vy = py(i, sz * t);
               dl.primWriteVtx(vx, vy, pic ? vx / sw : uvx, pic ? 1.0F - vy / sh : uvy, im(withAlpha(col.at(px(i, 0.0F), py(i, 0.0F)), a)));
            }
         }

         for (int i = 0; i < 60; i++) {
            dl.primWriteIdx(base);
            dl.primWriteIdx(base + 1 + i);
            dl.primWriteIdx(base + 1 + (i + 1) % 60);
         }

         for (int k = 0; k < 8; k++) {
            for (int i = 0; i < 60; i++) {
               int a = base + 1 + k * 60 + i;
               int b = base + 1 + k * 60 + (i + 1) % 60;
               dl.primWriteIdx(a);
               dl.primWriteIdx(b);
               dl.primWriteIdx(b + 60);
               dl.primWriteIdx(a);
               dl.primWriteIdx(b + 60);
               dl.primWriteIdx(a + 60);
            }
         }
      }
   }

   public static void shadow(float x, float y, float w, float h, float r, float size, float strength) {
      float px0 = X(x);
      float py0 = Y(y + size * 0.12F);
      float pw = S(w);
      float ph = S(h);
      float pr = S(r);
      float sz = S(size);
      int c = black(strength);
      fillAA(px0, py0, pw, ph, pr, (a, b) -> c);
      band(px0, py0, pw, ph, pr, 0.0F, sz * 0.3F, 1.0F, 0.45F, (a, b) -> c);
      band(px0, py0, pw, ph, pr, sz * 0.3F, sz, 0.45F, 0.0F, (a, b) -> c);
   }

   public static void quad(float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3, int c0, int c1, int c2, int c3) {
      int base = dl.getVtxCurrentIdx();
      dl.primReserve(6, 4);
      dl.primWriteVtx(X(x0), Y(y0), uvx, uvy, im(c0));
      dl.primWriteVtx(X(x1), Y(y1), uvx, uvy, im(c1));
      dl.primWriteVtx(X(x2), Y(y2), uvx, uvy, im(c2));
      dl.primWriteVtx(X(x3), Y(y3), uvx, uvy, im(c3));
      dl.primWriteIdx(base);
      dl.primWriteIdx(base + 1);
      dl.primWriteIdx(base + 2);
      dl.primWriteIdx(base);
      dl.primWriteIdx(base + 2);
      dl.primWriteIdx(base + 3);
   }

   public static void circle(float cx, float cy, float rad, int c) {
      if (!(rad <= 0.0F)) {
         rect(cx - rad, cy - rad, rad * 2.0F, rad * 2.0F, rad, c);
      }
   }

   public static void circleGrad(float cx, float cy, float rad, int c1, int c2, float gx, float gy) {
      if (!(rad <= 0.0F)) {
         rectGrad(cx - rad, cy - rad, rad * 2.0F, rad * 2.0F, rad, c1, c2, gx, gy);
      }
   }

   public static void discConic(float cx, float cy, float rad, int[] stops, float rot, int center) {
      float pcx = X(cx);
      float pcy = Y(cy);
      float pr = S(rad);
      fillAA(pcx - pr, pcy - pr, pr * 2.0F, pr * 2.0F, pr, (px, py) -> {
         float dx = px - pcx;
         float dy = py - pcy;
         if (dx * dx + dy * dy < 1.0F) {
            return center;
         } else {
            float a = (float)((Math.atan2(dy, dx) + rot) / (Math.PI * 2));
            a -= (float)Math.floor(a);
            float f = a * stops.length;
            int i = (int)f % stops.length;
            return lerpColor(stops[i], stops[(i + 1) % stops.length], Anim.easeInOutCubic(f - (int)f));
         }
      });
   }

   public static int conicAt(int[] stops, double angle, float rot) {
      float a = (float)((angle + rot) / (Math.PI * 2));
      a -= (float)Math.floor(a);
      float f = a * stops.length;
      int i = (int)f % stops.length;
      return lerpColor(stops[i], stops[(i + 1) % stops.length], Anim.easeInOutCubic(f - (int)f));
   }

   public static float wobble(double a, float t, float amt, float seed) {
      return 1.0F
         + amt
            * (float)(
               0.5 * Math.sin(2.0 * a + t * 1.3 + seed)
                  + 0.3 * Math.sin(3.0 * a - t * 1.7 + seed * 1.7 + 1.0)
                  + 0.2 * Math.sin(5.0 * a + t * 2.1 + seed * 0.6 + 2.0)
            );
   }

   private static void blobShape(float cx, float cy, float r, float t, float amt, float seed) {
      bcx = X(cx);
      bcy = Y(cy);
      float pr = S(r);

      for (int i = 0; i < 96; i++) {
         double a = (Math.PI * 2) * i / 96.0;
         BDX[i] = (float)Math.cos(a) * squashX;
         BDY[i] = (float)Math.sin(a) * squashY;
         BR[i] = pr * wobble(a, t, amt, seed);
      }
   }

   private static float bx(int i, float d) {
      return bcx + BDX[i] * Math.max(0.0F, BR[i] + d);
   }

   private static float by(int i, float d) {
      return bcy + BDY[i] * Math.max(0.0F, BR[i] + d);
   }

   private static void blobFillAA(Gfx.ColorAt col) {
      int base = dl.getVtxCurrentIdx();
      dl.primReserve(864, 193);
      dl.primWriteVtx(bcx, bcy, uvx, uvy, im(col.at(bcx, bcy)));

      for (int i = 0; i < 96; i++) {
         float ix = bx(i, -0.5F);
         float iy = by(i, -0.5F);
         int c = col.at(ix, iy);
         dl.primWriteVtx(ix, iy, uvx, uvy, im(c));
         dl.primWriteVtx(bx(i, 0.5F), by(i, 0.5F), uvx, uvy, imA0(c));
      }

      for (int i = 0; i < 96; i++) {
         int a = base + 1 + i * 2;
         int b = base + 1 + (i + 1) % 96 * 2;
         dl.primWriteIdx(base);
         dl.primWriteIdx(a);
         dl.primWriteIdx(b);
         dl.primWriteIdx(a);
         dl.primWriteIdx(b);
         dl.primWriteIdx(a + 1);
         dl.primWriteIdx(b);
         dl.primWriteIdx(b + 1);
         dl.primWriteIdx(a + 1);
      }
   }

   private static void blobBand(float d0, float d1, float a0, float a1, Gfx.ColorAt col) {
      int base = dl.getVtxCurrentIdx();
      dl.primReserve(576, 192);

      for (int i = 0; i < 96; i++) {
         float ix = bx(i, d0);
         float iy = by(i, d0);
         int c = col.at(ix, iy);
         dl.primWriteVtx(ix, iy, uvx, uvy, im(withAlpha(c, a0)));
         dl.primWriteVtx(bx(i, d1), by(i, d1), uvx, uvy, im(withAlpha(c, a1)));
      }

      for (int i = 0; i < 96; i++) {
         int a = base + i * 2;
         int b = base + (i + 1) % 96 * 2;
         dl.primWriteIdx(a);
         dl.primWriteIdx(b);
         dl.primWriteIdx(a + 1);
         dl.primWriteIdx(b);
         dl.primWriteIdx(b + 1);
         dl.primWriteIdx(a + 1);
      }
   }

   public static void blob(float cx, float cy, float r, float t, float amt, float seed, int c1, int c2, float gx, float gy) {
      blobShape(cx, cy, r, t, amt, seed);
      float pr = S(r);
      blobFillAA(linear(bcx - pr, bcy - pr, pr * 2.0F, pr * 2.0F, c1, c2, gx, gy));
   }

   public static void blobConic(float cx, float cy, float r, float t, float amt, float seed, int[] stops, float rot, int center) {
      blobShape(cx, cy, r, t, amt, seed);
      float ccx = bcx;
      float ccy = bcy;
      blobFillAA((px, py) -> {
         float dx = px - ccx;
         float dy = py - ccy;
         return dx * dx + dy * dy < 1.0F ? center : conicAt(stops, Math.atan2(dy, dx), rot);
      });
   }

   public static void blobRim(float cx, float cy, float r, float t, float amt, float seed, float th, int c1, int c2, int c3) {
      blobShape(cx, cy, r, t, amt, seed);
      float pr = S(r);
      float tt = Math.max(1.0F, S(th));
      Gfx.ColorAt c = linear3(bcx - pr, bcy - pr, pr * 2.0F, pr * 2.0F, c1, c2, c3, 0.55F, 1.0F);
      blobBand(-tt - 0.5F, -tt + 0.5F, 0.0F, 1.0F, c);
      blobBand(-tt + 0.5F, -0.5F, 1.0F, 1.0F, c);
      blobBand(-0.5F, 0.5F, 1.0F, 0.0F, c);
   }

   public static void blobGlow(float cx, float cy, float r, float t, float amt, float seed, int c, float size) {
      blobShape(cx, cy, r, t, amt, seed);
      float sz = S(size);
      blobBand(0.0F, sz * 0.35F, 1.0F, 0.35F, (a, b) -> c);
      blobBand(sz * 0.35F, sz, 0.35F, 0.0F, (a, b) -> c);
   }

   public static void circleStroke(float cx, float cy, float rad, int c, float th) {
      stroke(cx - rad, cy - rad, rad * 2.0F, rad * 2.0F, rad, c, th);
   }

   public static void radial(float cx, float cy, float rad, int inner, int outer) {
      radialPx(X(cx), Y(cy), S(rad), inner, outer);
   }

   public static void line(float x1, float y1, float x2, float y2, int c, float th) {
      dl.addLine(X(x1), Y(y1), X(x2), Y(y2), im(c), Math.max(1.0F, S(th)));
   }

   public static void star(float cx, float cy, float r, int fill, int outline, float th) {
      float ri = r * 0.48F;
      float[] px = new float[10];
      float[] py = new float[10];

      for (int i = 0; i < 10; i++) {
         double a = (-Math.PI / 2) + i * Math.PI / 5.0;
         float rr = i % 2 == 0 ? r : ri;
         px[i] = X(cx + (float)Math.cos(a) * rr);
         py[i] = Y(cy + (float)Math.sin(a) * rr);
      }

      if ((fill >>> 24 & 0xFF) > 0) {
         int col = im(fill);
         int flags = dl.getFlags();
         dl.setFlags(flags & -5);
         float ccx = X(cx);
         float ccy = Y(cy);

         for (int i = 0; i < 10; i++) {
            int j = (i + 1) % 10;
            dl.addTriangleFilled(ccx, ccy, px[i], py[i], px[j], py[j], col);
         }

         dl.setFlags(flags);
      }

      for (int i = 0; i < 10; i++) {
         dl.pathLineTo(px[i], py[i]);
      }

      dl.pathStroke(im(outline), 1, Math.max(1.0F, S(th)));
   }

   public static boolean glassFill(float x, float y, float w, float h, float r, float bend) {
      Backdrop.request();
      int tex = Backdrop.texture();
      if (tex < 0) {
         return false;
      } else {
         float sw = ImGui.getIO().getDisplaySizeX();
         float sh = ImGui.getIO().getDisplaySizeY();
         if (!(sw <= 0.0F) && !(sh <= 0.0F)) {
            float px0 = X(x);
            float py0 = Y(y);
            float pw = S(w);
            float ph = S(h);
            float pr = S(r);
            if (!(pw <= 1.0F) && !(ph <= 1.0F)) {
               outline(px0, py0, pw, ph, pr);
               float bendPx = S(bend) * Settings.glassRefraction;
               float range = S(26.0F);
               float maxInset = Math.min(pw, ph) / 2.0F - 1.0F;
               int rings = 0;

               for (float d : GLASS_INSETS) {
                  if (d < maxInset) {
                     rings++;
                  }
               }

               float cx = px0 + pw / 2.0F;
               float cy = py0 + ph / 2.0F;
               int base = dl.getVtxCurrentIdx();
               dl.pushTextureID(tex);
               dl.primReserve(360 * (rings - 1) + 180, 60 * rings + 1);
               int full = im(-1);
               int clear = im(16777215);

               for (int k = 0; k < rings; k++) {
                  float dx = GLASS_INSETS[k];
                  float t = Math.max(0.0F, 1.0F - Math.max(0.0F, dx) / range);
                  float off = bendPx * t * t;
                  int col = k == 0 ? clear : full;

                  for (int i = 0; i < 60; i++) {
                     float vx = px(i, -dx);
                     float vy = py(i, -dx);
                     float sx = vx + NX[i] * off;
                     float sy = vy + NY[i] * off;
                     dl.primWriteVtx(vx, vy, sx / sw, 1.0F - sy / sh, col);
                  }
               }

               dl.primWriteVtx(cx, cy, cx / sw, 1.0F - cy / sh, full);

               for (int k = 0; k < rings - 1; k++) {
                  for (int i = 0; i < 60; i++) {
                     int a = base + k * 60 + i;
                     int b = base + k * 60 + (i + 1) % 60;
                     int c = base + (k + 1) * 60 + (i + 1) % 60;
                     int e = base + (k + 1) * 60 + i;
                     dl.primWriteIdx(a);
                     dl.primWriteIdx(b);
                     dl.primWriteIdx(c);
                     dl.primWriteIdx(a);
                     dl.primWriteIdx(c);
                     dl.primWriteIdx(e);
                  }
               }

               int ctr = base + rings * 60;
               int last = base + (rings - 1) * 60;

               for (int i = 0; i < 60; i++) {
                  dl.primWriteIdx(ctr);
                  dl.primWriteIdx(last + i);
                  dl.primWriteIdx(last + (i + 1) % 60);
               }

               dl.popTextureID();
               return true;
            } else {
               return true;
            }
         } else {
            return false;
         }
      }
   }

   public static void innerGlow(float x, float y, float w, float h, float r, int c, float size) {
      float px0 = X(x);
      float py0 = Y(y);
      float pw = S(w);
      float ph = S(h);
      float pr = S(r);
      float sz = Math.min(S(size), Math.min(pw, ph) / 2.0F - 1.0F);
      if (!(sz <= 0.5F)) {
         band(px0, py0, pw, ph, pr, -sz, 0.0F, 0.0F, 1.0F, (a, b) -> c);
      }
   }

   public static void imageRotated(int glId, float cx, float cy, float w, float h, float angle, int tint) {
      float c = (float)Math.cos(angle);
      float sn = (float)Math.sin(angle);
      float hw = w / 2.0F;
      float hh = h / 2.0F;
      float[] xs = new float[]{-hw, hw, hw, -hw};
      float[] ys = new float[]{-hh, -hh, hh, hh};
      float[] px = new float[4];
      float[] py = new float[4];

      for (int i = 0; i < 4; i++) {
         px[i] = X(cx + xs[i] * c - ys[i] * sn);
         py[i] = Y(cy + xs[i] * sn + ys[i] * c);
      }

      dl.addImageQuad(glId, px[0], py[0], px[1], py[1], px[2], py[2], px[3], py[3], 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F, 1.0F, im(tint));
   }

   public static void image(int glId, float x, float y, float w, float h, float u0, float v0, float u1, float v1, float r, int tint) {
      dl.addImageRounded(glId, X(x), Y(y), X(x + w), Y(y + h), u0, v0, u1, v1, im(tint), S(r));
   }

   public static void prepareTexture(int glId) {
      int prev = GL11.glGetInteger(32873);
      GL11.glBindTexture(3553, glId);
      GL11.glTexParameteri(3553, 10241, 9729);
      GL11.glTexParameteri(3553, 10240, 9729);
      GL11.glTexParameteri(3553, 10242, 10497);
      GL11.glTexParameteri(3553, 10243, 33071);
      GL11.glBindTexture(3553, prev);
   }

   public static void chevron(float cx, float cy, float t, int c) {
      float d = 3.0F * (1.0F - 2.0F * t);
      line(cx - 4.0F, cy - d / 1.5F, cx, cy + d / 1.5F + 0.0F, c, 1.6F);
      line(cx, cy + d / 1.5F, cx + 4.0F, cy - d / 1.5F, c, 1.6F);
   }

   public static void pushClip(float x, float y, float w, float h) {
      float x0 = Math.max(X(x), dl.getClipRectMinX());
      float y0 = Math.max(Y(y), dl.getClipRectMinY());
      float x1 = Math.min(X(x + w), dl.getClipRectMaxX());
      float y1 = Math.min(Y(y + h), dl.getClipRectMaxY());
      if (x1 < x0) {
         x1 = x0;
      }

      if (y1 < y0) {
         y1 = y0;
      }

      dl.pushClipRect(x0, y0, x1, y1, false);
   }

   public static void popClip() {
      dl.popClipRect();
   }

   private static float pxs(float size) {
      return Math.max(1.0F, S(size));
   }

   public static float textW(Fonts.Family f, float size, String t) {
      t = NameProtect.screen(t);
      f = Fonts.forText(f, t);
      float p = pxs(size);
      ImFont font = f.pick(p);
      return font.calcTextSizeAX(p, Float.MAX_VALUE, 0.0F, t) / s;
   }

   private static float alphaOf(int c) {
      return (c >>> 24 & 0xFF) / 255.0F;
   }

   private static boolean greyish(int c) {
      int r = c >> 16 & 0xFF;
      int g = c >> 8 & 0xFF;
      int b = c & 0xFF;
      return Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) < 36;
   }

   public static void text(Fonts.Family f, float size, float x, float y, int c, String t) {
      t = NameProtect.screen(t);
      f = Fonts.forText(f, t);
      float p = pxs(size);
      ImFont font = f.pick(p);
      int ip = Math.round(p);
      float px = Math.round(X(x));
      float py = Math.round(Y(y));
      if (glow != 0 && alphaOf(c) > 0.05F) {
         int hc = im(withAlpha(glow, 0.13F * alphaOf(c)));
         float d = Math.max(1.0F, S(1.3F));

         for (float[] o : HALO) {
            dl.addText(font, ip, px + o[0] * d, py + o[1] * d, hc, t);
         }
      }

      dl.addText(font, ip, px, py, im(c), t);
   }

   public static void textV(Fonts.Family f, float size, float x, float cy, int c, String t) {
      text(f, size, x, cy - size * 0.6F, c, t);
   }

   public static void textCentered(Fonts.Family f, float size, float cx, float cy, int c, String t) {
      text(f, size, cx - textW(f, size, t) / 2.0F, cy - size * 0.6F, c, t);
   }

   public static void textRight(Fonts.Family f, float size, float rx, float cy, int c, String t) {
      text(f, size, rx - textW(f, size, t), cy - size * 0.6F, c, t);
   }

   static void clearGlyphCache() {
      GLYPH_MID.clear();
   }

   public static void icon(String icon, float size, float cx, float cy, int c) {
      int pic = ImageIcons.texture(icon);
      if (pic != 0) {
         float s = size * ImageIcons.size(icon);
         if (glow != 0 && alphaOf(c) > 0.05F) {
            float a = alphaOf(c);
            if (greyish(c)) {
               c = withAlpha(glow, a);
            }

            radial(cx, cy, size * 1.1F, withAlpha(c | 0xFF000000, 0.22F * a), withAlpha(c | 0xFF000000, 0.0F));
         }

         dl.addImage(pic, X(cx - s / 2.0F), Y(cy - s / 2.0F), X(cx + s / 2.0F), Y(cy + s / 2.0F), 0.0F, 0.0F, 1.0F, 1.0F, im(c));
      } else {
         float p = pxs(size * 1.18F);
         ImFont font = Fonts.icons.pick(p);
         int ip = Math.round(p);
         char ch = icon.charAt(0);
         float[] mid = GLYPH_MID.computeIfAbsent(font, k -> new HashMap<>()).computeIfAbsent(ch, k -> {
            ImFontGlyph g = font.findGlyphNoFallback(k);
            if (g == null) {
               return new float[]{0.5F, 0.5F};
            } else {
               float fs = font.getFontSize();
               return new float[]{(g.getX0() + g.getX1()) * 0.5F / fs, (g.getY0() + g.getY1()) * 0.5F / fs};
            }
         });
         float ix = Math.round(X(cx) - mid[0] * ip);
         float iy = Math.round(Y(cy) - mid[1] * ip);
         if (glow != 0 && alphaOf(c) > 0.05F) {
            float a = alphaOf(c);
            if (greyish(c)) {
               c = withAlpha(glow, a);
            }

            int gc = c | 0xFF000000;
            radial(cx, cy, size * 1.1F, withAlpha(gc, 0.22F * a), withAlpha(gc, 0.0F));
            int hc = im(withAlpha(gc, 0.3F * a));
            float d = Math.max(1.0F, S(1.4F));

            for (float[] o : HALO) {
               dl.addText(font, ip, ix + o[0] * d, iy + o[1] * d, hc, icon);
            }
         }

         dl.addText(font, ip, ix, iy, im(c), icon);
      }
   }

   public static void textAnim(Fonts.Family f, float size, float x, float cy, int c, String t, float p) {
      t = NameProtect.screen(t);
      if (p >= 0.999F) {
         textV(f, size, x, cy, c, t);
      } else {
         int n = t.length();
         if (n != 0 && !(p <= 0.001F)) {
            float spread = 5.0F;
            float sa = alpha;
            float cx = x;

            for (int i = 0; i < n; i++) {
               String ch = t.substring(i, i + 1);
               float w = textW(f, size, t.substring(0, i + 1)) - (cx - x);
               float e = Anim.easeOutCubic(Anim.clamp01((p * (n + spread) - i) / spread));
               if (e > 0.01F) {
                  alpha = sa * e;
                  text(f, size, cx, cy - size * 0.6F + (1.0F - e) * size * 0.55F, c, ch);
               }

               cx += w;
            }

            alpha = sa;
         }
      }
   }

   public static String ellipsize(Fonts.Family f, float size, String t, float maxW) {
      t = NameProtect.screen(t);
      if (textW(f, size, t) <= maxW) {
         return t;
      } else {
         String s2 = t;

         while (s2.length() > 1 && textW(f, size, s2 + "...") > maxW) {
            s2 = s2.substring(0, s2.length() - 1);
         }

         return s2.trim() + "...";
      }
   }

   private Gfx() {
   }

   private interface ColorAt {
      int at(float var1, float var2);
   }
}
