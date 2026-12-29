package dev.anchur.client.hud;

import dev.anchur.client.config.Settings;
import dev.anchur.client.ui.Fonts;
import dev.anchur.client.ui.Gfx;
import dev.anchur.client.ui.Glass;
import dev.anchur.client.ui.Theme;
import java.nio.ByteBuffer;
import java.util.Locale;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1531;
import net.minecraft.class_1657;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3620;
import net.minecraft.class_638;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2902.class_2903;
import org.lwjgl.BufferUtils;

public final class Minimap {
   private static final int[] RANGES = new int[]{48, 64, 96, 128};
   private static int[] pixels = new int[0];
   private static int size;
   private static int cx0;
   private static int cz0;
   private static int tex;
   private static boolean dirty;
   private static int tickCounter;
   private static ByteBuffer buf;

   public static void tick(class_310 mc) {
      if (mc.field_1687 != null && mc.field_1724 != null && Settings.minimapStyle != 1) {
         if (++tickCounter % 5 == 0 || size != RANGES[range()]) {
            rebuild(mc.field_1687, mc.field_1724.method_31477(), mc.field_1724.method_31478(), mc.field_1724.method_31479());
         }
      }
   }

   private static int range() {
      return Math.max(0, Math.min(RANGES.length - 1, Settings.minimapRange));
   }

   private static void rebuild(class_638 level, int px, int py, int pz) {
      int n = RANGES[range()];
      if (pixels.length != n * n) {
         pixels = new int[n * n];
         buf = BufferUtils.createByteBuffer(n * n * 4);
      }

      size = n;
      cx0 = px;
      cz0 = pz;
      boolean ceiling = level.method_8597().comp_643();
      int minY = level.method_31607();
      class_2339 pos = new class_2339();
      int[] heights = new int[n];

      for (int j = 0; j < n; j++) {
         int z = pz - n / 2 + j;

         for (int i = 0; i < n; i++) {
            int x = px - n / 2 + i;
            int idx = j * n + i;
            if (!level.method_8393(x >> 4, z >> 4)) {
               pixels[idx] = 0;
               heights[i] = Integer.MIN_VALUE;
            } else {
               int y = ceiling ? Math.min(py + 1, level.method_31600()) : level.method_8624(class_2903.field_13202, x, z) - 1;
               int col = 0;
               int stop = ceiling ? Math.max(minY, py - 40) : Math.max(minY, y - 24);
               if (ceiling) {
                  while (y > stop) {
                     pos.method_10103(x, y, z);
                     if (level.method_8320(pos).method_26215()) {
                        break;
                     }

                     y--;
                  }
               }

               while (y > stop) {
                  pos.method_10103(x, y, z);
                  class_2680 st = level.method_8320(pos);
                  class_3620 mc = st.method_26205(level, pos);
                  if (mc != class_3620.field_16008) {
                     col = mc.field_16011;
                     break;
                  }

                  y--;
               }

               if (col == 0) {
                  pixels[idx] = 0;
                  heights[i] = Integer.MIN_VALUE;
               } else {
                  float k = 1.0F;
                  if (heights[i] != Integer.MIN_VALUE && j > 0) {
                     k = y > heights[i] ? 1.12F : (y < heights[i] ? 0.82F : 1.0F);
                  }

                  heights[i] = y;
                  int r = Math.min(255, Math.round((col >> 16 & 0xFF) * k));
                  int g = Math.min(255, Math.round((col >> 8 & 0xFF) * k));
                  int b = Math.min(255, Math.round((col & 0xFF) * k));
                  pixels[idx] = 0xFF000000 | r << 16 | g << 8 | b;
               }
            }
         }
      }

      dirty = true;
   }

   private static void upload() {
      if (dirty && size != 0) {
         dirty = false;
         buf.clear();

         for (int p : pixels) {
            buf.put((byte)(p >> 16)).put((byte)(p >> 8)).put((byte)p).put((byte)(p >>> 24));
         }

         buf.flip();
         tex = GlTex.upload(tex, size, size, buf, true);
      }
   }

   static void draw(class_310 mc, HudOverlay.Element e, boolean edit) {
      float R = 62.0F;
      float D = R * 2.0F;
      float cx = R;
      float cy = R;
      upload();
      boolean plain = Settings.minimapStyle == 1;
      float textAlpha = Gfx.alpha;
      Gfx.alpha = textAlpha * HudOverlay.bgAlpha;
      if (Settings.glassUi) {
         Glass.chip(0.0F, 0.0F, D, D, R);
      } else {
         Gfx.shadow(0.0F, 0.0F, D, D, R, 12.0F, 0.22F);
      }

      if (plain) {
         Gfx.circle(R, R, R, Gfx.withAlpha(Settings.minimapColor, Settings.glassUi ? Settings.hudOpacity * 0.45F : Settings.hudOpacity));
      } else if (!Settings.glassUi) {
         Gfx.circle(R, R, R, Theme.PILL);
      }

      Gfx.alpha = textAlpha;
      double px = mc.field_1724.method_23317();
      double pz = mc.field_1724.method_23321();
      float yaw = Settings.minimapRotate ? mc.field_1724.method_36454() : 180.0F;
      double a = Math.toRadians(yaw);
      double fx = -Math.sin(a);
      double fz = Math.cos(a);
      double rx = -Math.cos(a);
      double rz = -Math.sin(a);
      if (!plain && tex != 0 && size > 0) {
         float blocksPerUnit = (size / 2.0F - 1.0F) / R;
         int segs = 72;
         Gfx.dl.pushTextureID(tex);
         Gfx.dl.primReserve(segs * 3, segs + 1);
         int base = Gfx.dl.getVtxCurrentIdx();
         int tint = Gfx.im(-1);
         Gfx.dl.primWriteVtx(Gfx.X(R), Gfx.Y(R), uvU(px), uvV(pz), tint);

         for (int i = 0; i < segs; i++) {
            double ang = i * 2 * Math.PI / segs;
            float sx = (float)Math.cos(ang) * (R - 1.0F);
            float sy = (float)Math.sin(ang) * (R - 1.0F);
            double wx = px + (sx * rx - sy * fx) * blocksPerUnit;
            double wz = pz + (sx * rz - sy * fz) * blocksPerUnit;
            Gfx.dl.primWriteVtx(Gfx.X(cx + sx), Gfx.Y(cy + sy), uvU(wx), uvV(wz), tint);
         }

         for (int i = 0; i < segs; i++) {
            Gfx.dl.primWriteIdx(base);
            Gfx.dl.primWriteIdx(base + 1 + i);
            Gfx.dl.primWriteIdx(base + 1 + (i + 1) % segs);
         }

         Gfx.dl.popTextureID();
      }

      if (Settings.minimapPlayers || Settings.minimapMobs) {
         float bpu = (RANGES[range()] / 2.0F - 1.0F) / R;

         for (class_1297 en : mc.field_1687.method_18112()) {
            if (en != mc.field_1724 && en instanceof class_1309 && !(en instanceof class_1531) && en.method_5805()) {
               boolean isPlayer = en instanceof class_1657;
               if (isPlayer ? Settings.minimapPlayers : Settings.minimapMobs) {
                  double dx = en.method_23317() - px;
                  double dz = en.method_23321() - pz;
                  float sx = (float)((dx * rx + dz * rz) / bpu);
                  float sy = (float)(-(dx * fx + dz * fz) / bpu);
                  if (!(sx * sx + sy * sy > (R - 4.0F) * (R - 4.0F))) {
                     int c = isPlayer ? Settings.minimapPlayerColor : Settings.minimapMobColor;
                     float dr = isPlayer ? 3.2F : 2.6F;
                     Gfx.circle(cx + sx, cy + sy, dr, c);
                  }
               }
            }
         }
      }

      String[] names = new String[]{"N", "E", "S", "W"};
      double[][] dirs = new double[][]{{0.0, -1.0}, {1.0, 0.0}, {0.0, 1.0}, {-1.0, 0.0}};

      for (int i = 0; i < 4; i++) {
         double sx = dirs[i][0] * rx + dirs[i][1] * rz;
         double sy = -(dirs[i][0] * fx + dirs[i][1] * fz);
         float lx = cx + (float)sx * (R - 10.0F);
         float ly = cy + (float)sy * (R - 10.0F);
         Gfx.textCentered(Fonts.bold, 11.0F, lx, ly, i == 0 ? Theme.primary : Theme.T1, names[i]);
      }

      Gfx.circle(cx, cy, 5.5F, Gfx.black(0.45F));
      Gfx.circle(cx, cy, 4.0F, -1);
      HudOverlay.outline(0.0F, 0.0F, D, D, R);
      if (Settings.minimapCoords) {
         String c = String.format(Locale.ROOT, "%d, %d", mc.field_1724.method_31477(), mc.field_1724.method_31479());
         float tw = Gfx.textW(Fonts.semibold, 11.0F, c) + 16.0F;
         float th = 18.0F;
         float ty = D + 5.0F;
         HudOverlay.panel(e, cx - tw / 2.0F, ty, tw, th, th / 2.0F);
         Gfx.textCentered(Fonts.semibold, 11.0F, cx, ty + th / 2.0F, Theme.T1, c);
         e.h = ty + th;
      } else {
         e.h = D;
      }

      e.w = D;
   }

   private static float uvU(double wx) {
      return (float)((wx - (cx0 - size / 2.0)) / size);
   }

   private static float uvV(double wz) {
      return (float)((wz - (cz0 - size / 2.0)) / size);
   }

   private Minimap() {
   }
}
