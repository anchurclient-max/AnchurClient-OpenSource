package dev.anchur.client.hud;

import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Modules;
import dev.anchur.client.render.WorldOverlay;
import dev.anchur.client.ui.Anim;
import dev.anchur.client.ui.Fonts;
import dev.anchur.client.ui.Gfx;
import dev.anchur.client.ui.Theme;
import imgui.ImDrawList;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public final class WorldLyrics {
   private static final float FADE_IN = 0.35F;
   private static final float FADE_OUT = 0.7F;
   private static final float REF = 64.0F;
   private static final List<WorldLyrics.Line> LINES = new ArrayList<>();
   private static final Random RNG = new Random();
   private static String lastKey = "";
   private static int side = 1;

   public static void clear() {
      LINES.clear();
      lastKey = "";
   }

   public static void draw(ImDrawList dl) {
      class_310 mc = class_310.method_1551();
      int mode = Settings.spotifyLyricsMode;
      if (Modules.SPOTIFY.isEnabled() && (mode == 2 || mode == 3) && mc.field_1724 != null && mc.field_1687 != null) {
         boolean walls = mode == 3;
         float size = Settings.spotifyLyricsSize;
         String text = null;
         String key;
         if (Lyrics.state() == Lyrics.State.FOUND) {
            int i = Lyrics.current();
            Lyrics.Line l = Lyrics.line(i);
            text = l != null && !l.text().equals("...") ? l.text() : null;
            key = MediaInfo.title + "#" + i;
         } else if (Lyrics.state() == Lyrics.State.PLAIN) {
            text = Lyrics.plain();
            key = MediaInfo.title + "#plain";
         } else {
            key = "";
         }

         if (!key.equals(lastKey)) {
            lastKey = key;

            for (WorldLyrics.Line l : LINES) {
               if (l.gone < 0L) {
                  l.gone = System.nanoTime();
               }
            }

            if (text != null && !text.isBlank()) {
               LINES.add(place(mc, text, walls));
            }
         }

         LINES.removeIf(lx -> lx.gone >= 0L && lx.goneFor() > 0.7F);

         while (LINES.size() > 4) {
            LINES.remove(0);
         }

         if (!LINES.isEmpty()) {
            Gfx.begin(dl, 0.0F, 0.0F, 1.0F);
            float worldH = 0.42F * size;
            int light = Theme.secondary;

            for (WorldLyrics.Line lx : LINES) {
               float a = Math.min(1.0F, lx.age() / 0.35F) * (1.0F - Math.min(1.0F, lx.goneFor() / 0.7F));
               if (!(a <= 0.01F)) {
                  int fill = lx.gone < 0L ? Gfx.lerpColor(-1, light, 0.35F) : -2567467;
                  if (lx.up == null) {
                     billboard(lx, lx.age() * 0.06F, worldH, a, fill);
                  } else {
                     painted(lx, worldH, a, fill);
                  }
               }
            }

            Gfx.alpha = 1.0F;
         }
      } else {
         clear();
      }
   }

   private static WorldLyrics.Line place(class_310 mc, String text, boolean walls) {
      class_243 eye = mc.field_1724.method_33571();
      float yaw = mc.field_1724.method_36454();
      side = -side;
      if (walls) {
         for (int tries = 0; tries < 6; tries++) {
            float yo = side * (8.0F + RNG.nextFloat() * 32.0F) * (tries % 2 == 0 ? 1 : -1);
            float po = -4.0F + RNG.nextFloat() * 18.0F;
            class_243 dir = class_243.method_1030(Math.max(-30.0F, Math.min(60.0F, mc.field_1724.method_36455() * 0.4F + po)), yaw + yo);
            class_243 to = eye.method_1019(dir.method_1021(14.0));
            class_3965 hit = mc.field_1687.method_17742(new class_3959(eye, to, class_3960.field_17558, class_242.field_1348, mc.field_1724));
            if (hit.method_17783() == class_240.field_1332 && !(hit.method_17784().method_1022(eye) < 1.8)) {
               class_2350 d = hit.method_17780();
               class_243 n = new class_243(d.method_10148(), d.method_10164(), d.method_10165());
               class_243 up;
               class_243 right;
               if (d.method_10166().method_10179()) {
                  up = new class_243(0.0, 1.0, 0.0);
                  right = new class_243(n.field_1350, 0.0, -n.field_1352);
               } else {
                  class_243 f = new class_243(dir.field_1352, 0.0, dir.field_1350).method_1029();
                  up = f;
                  right = new class_243(-f.field_1350, 0.0, f.field_1352);
               }

               return new WorldLyrics.Line(text, hit.method_17784().method_1019(n.method_1021(0.03)), right, up);
            }
         }
      }

      float ang = yaw + side * (12.0F + RNG.nextFloat() * 26.0F);
      float dist = 3.6F + RNG.nextFloat() * 1.6F;
      class_243 dir = class_243.method_1030(0.0F, ang);
      class_243 pos = eye.method_1019(dir.method_1021(dist)).method_1031(0.0, -0.2 + RNG.nextFloat() * 0.8, 0.0);
      return new WorldLyrics.Line(text, pos, null, null);
   }

   private static void billboard(WorldLyrics.Line l, float rise, float worldH, float a, int fill) {
      class_243 at = l.pos.method_1031(0.0, rise, 0.0);
      float[] p = WorldOverlay.screenOf(at.field_1352, at.field_1351, at.field_1350);
      float[] q = WorldOverlay.screenOf(at.field_1352, at.field_1351 + worldH, at.field_1350);
      if (p != null && q != null) {
         float px = Math.min(150.0F, (float)Math.hypot(q[0] - p[0], q[1] - p[1]));
         if (!(px < 5.0F)) {
            float near = Math.min(1.0F, (p[2] - 0.6F) / 1.2F);
            float alpha = a * Math.max(0.0F, near);
            if (!(alpha <= 0.01F)) {
               float total = Gfx.textW(Fonts.semibold, px, l.text);
               float x = p[0] - total / 2.0F;

               for (int i = 0; i < l.text.length(); i++) {
                  String ch = String.valueOf(l.text.charAt(i));
                  float cw = Gfx.textW(Fonts.semibold, px, ch);
                  float e = letter(l, i);
                  if (e > 0.001F && !ch.isBlank()) {
                     float yo = (1.0F - e) * px * 0.6F;
                     Gfx.alpha = alpha * e;
                     Gfx.textV(Fonts.semibold, px, x + px * 0.04F, p[1] + yo + px * 0.05F, Gfx.black(0.45F), ch);
                     Gfx.textV(Fonts.semibold, px, x, p[1] + yo, fill, ch);
                  }

                  x += cw;
               }

               Gfx.alpha = 1.0F;
            }
         }
      }
   }

   private static void painted(WorldLyrics.Line l, float worldH, float a, int fill) {
      float total = Gfx.textW(Fonts.semibold, 64.0F, l.text);
      if (!(total <= 0.0F)) {
         float unit = worldH / 64.0F;
         float maxW = 7.5F;
         float scale = total * unit > maxW ? maxW / (total * unit) : 1.0F;
         float h = worldH * scale;
         float x = -total * unit * scale / 2.0F;

         for (int i = 0; i < l.text.length(); i++) {
            String ch = String.valueOf(l.text.charAt(i));
            float w = Gfx.textW(Fonts.semibold, 64.0F, ch) * unit * scale;
            class_243 c = l.pos.method_1019(l.right.method_1021(x + w / 2.0F));
            x += w;
            if (!ch.isBlank()) {
               class_243 tv = c.method_1019(l.up.method_1021(h / 2.0F));
               class_243 bv = c.method_1020(l.up.method_1021(h / 2.0F));
               float[] top = WorldOverlay.screenOf(tv.field_1352, tv.field_1351, tv.field_1350);
               float[] bot = WorldOverlay.screenOf(bv.field_1352, bv.field_1351, bv.field_1350);
               float[] mid = WorldOverlay.screenOf(c.field_1352, c.field_1351, c.field_1350);
               if (top != null && bot != null && mid != null) {
                  float px = (float)Math.hypot(top[0] - bot[0], top[1] - bot[1]);
                  if (!(px < 3.0F) && !(px > 260.0F)) {
                     float e = letter(l, i);
                     if (!(e <= 0.001F)) {
                        float yo = (1.0F - e) * px * 0.6F;
                        Gfx.alpha = a * e;
                        Gfx.textCentered(Fonts.semibold, px, mid[0] + px * 0.03F, mid[1] + yo + px * 0.04F, Gfx.black(0.35F), ch);
                        Gfx.textCentered(Fonts.semibold, px, mid[0], mid[1] + yo, fill, ch);
                     }
                  }
               }
            }
         }

         Gfx.alpha = 1.0F;
      }
   }

   private static float letter(WorldLyrics.Line l, int i) {
      return Anim.easeOutCubic(Math.max(0.0F, Math.min(1.0F, (l.age() - i * 0.018F) / 0.32F)));
   }

   private WorldLyrics() {
   }

   private static final class Line {
      final String text;
      final class_243 pos;
      final class_243 right;
      final class_243 up;
      final long born = System.nanoTime();
      long gone = -1L;

      Line(String text, class_243 pos, class_243 right, class_243 up) {
         this.text = text;
         this.pos = pos;
         this.right = right;
         this.up = up;
      }

      float age() {
         return (float)(System.nanoTime() - this.born) / 1.0E9F;
      }

      float goneFor() {
         return this.gone < 0L ? 0.0F : (float)(System.nanoTime() - this.gone) / 1.0E9F;
      }
   }
}
