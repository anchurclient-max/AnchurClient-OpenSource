package dev.anchur.client.hud;

import dev.anchur.client.config.Settings;
import dev.anchur.client.protect.NameProtect;
import dev.anchur.client.ui.Anim;
import dev.anchur.client.ui.Fonts;
import dev.anchur.client.ui.Gfx;
import dev.anchur.client.ui.Theme;
import java.util.HashMap;
import java.util.Map;

final class HudText {
   private static final Map<String, HudText.Line> LINES = new HashMap<>();
   private static final long GONE = 400000000L;
   private static final float ROLL = 0.26F;
   private static final float ENTER = 0.42F;
   private static final float STEP = 0.022F;

   static float draw(String id, Fonts.Family f, float size, float x, float cy, int c, String t) {
      t = NameProtect.screen(t);
      if (Settings.hudTextAnim && Settings.animations) {
         f = Fonts.forText(f, t);
         long now = System.nanoTime();
         if (LINES.size() > 400) {
            LINES.values().removeIf(lx -> now - lx.drawn > 400000000L);
         }

         HudText.Line l = LINES.computeIfAbsent(id, k -> new HudText.Line());
         if (now - l.drawn > 400000000L) {
            l.born = now;
            l.text = "";
            l.empty = true;
            l.slots = new HudText.Slot[0];
         }

         l.drawn = now;
         update(l, t, now);
         float born = (float)(now - l.born) / 1.0E9F;
         float cx = x;
         float sa = Gfx.alpha;

         for (int i = 0; i < l.slots.length; i++) {
            HudText.Slot s = l.slots[i];
            float in = Anim.easeOutCubic(Anim.clamp01((born - Math.min(i, 24) * 0.022F) / 0.42F));
            float p = s.at == 0L ? 1.0F : ease(Anim.clamp01((float)(now - s.at) / 1.0E9F / 0.26F));
            float wTo = width(f, size, s.to);
            float w = p >= 1.0F ? wTo : wTo * p + width(f, size, s.from) * (1.0F - p);
            int col = light(c, Gfx.X(cx));
            float rise = (1.0F - in) * size * 0.75F;
            if (p < 1.0F && s.from != ' ') {
               float q = 1.0F - p;
               Gfx.alpha = sa * in * q * q;
               Gfx.textV(f, size, cx, cy - s.dir * p * size * 0.85F + rise, col, String.valueOf(s.from));
            }

            if (s.to != ' ' && in > 0.01F) {
               Gfx.alpha = sa * in * p;
               Gfx.textV(f, size, cx, cy + s.dir * (1.0F - p) * size * 0.85F + rise, col, String.valueOf(s.to));
            }

            cx += w;
         }

         Gfx.alpha = sa;
         return cx - x;
      } else {
         Gfx.textV(f, size, x, cy, c, t);
         return Gfx.textW(f, size, t);
      }
   }

   static void right(String id, Fonts.Family f, float size, float rx, float cy, int c, String t) {
      draw(id, f, size, rx - width(f, size, t), cy, c, t);
   }

   static float width(Fonts.Family f, float size, String t) {
      t = NameProtect.screen(t);
      if (Settings.hudTextAnim && Settings.animations) {
         f = Fonts.forText(f, t);
         float w = 0.0F;

         for (int i = 0; i < t.length(); i++) {
            w += width(f, size, t.charAt(i));
         }

         return w;
      } else {
         return Gfx.textW(f, size, t);
      }
   }

   private static void update(HudText.Line l, String t, long now) {
      if (!t.equals(l.text)) {
         boolean num = !t.isEmpty() && Character.isDigit(t.charAt(t.length() - 1));
         int n = t.length();
         boolean resized = n != l.slots.length;
         if (resized) {
            HudText.Slot[] old = l.slots;
            HudText.Slot[] next = new HudText.Slot[n];
            int shift = num ? n - old.length : 0;

            for (int i = 0; i < n; i++) {
               int j = i - shift;
               next[i] = j >= 0 && j < old.length ? old[j] : new HudText.Slot();
            }

            l.slots = next;
         }

         double v = num ? value(t) : 0.0;
         int dir = num && v < l.value ? -1 : 1;
         boolean waiting = false;

         for (int i = 0; i < n; i++) {
            HudText.Slot s = l.slots[i];
            char ch = t.charAt(i);
            if (s.to != ch) {
               if (!l.empty && !resized && s.at != 0L && now - s.at < 259999990L) {
                  waiting = true;
               } else {
                  s.from = l.empty ? 32 : s.to;
                  s.to = ch;
                  s.dir = dir;
                  s.at = l.empty ? 0L : now;
               }
            }
         }

         l.value = v;
         l.empty = n == 0;
         l.text = waiting ? null : t;
      }
   }

   private static double value(String t) {
      try {
         return Double.parseDouble(t.substring(t.lastIndexOf(32) + 1));
      } catch (NumberFormatException var2) {
         return 0.0;
      }
   }

   private static float width(Fonts.Family f, float size, char ch) {
      return Gfx.textW(f, size, String.valueOf(ch));
   }

   private static float ease(float t) {
      return t * t * (3.0F - 2.0F * t);
   }

   private static int light(int c, float px) {
      int low = Math.min(c >> 16 & 0xFF, Math.min(c >> 8 & 0xFF, c & 0xFF));
      if (low < 215) {
         return c;
      } else {
         double t = System.nanoTime() / 1000000L % 1000000L / 1000.0;
         double wave = 0.5 + 0.5 * Math.sin(px * 0.0085 - t * 2.2);
         double w2 = wave * wave;
         float k = (float)(w2 * w2 * w2) * 0.9F * Math.min(1.0F, (low - 215) / 20.0F);
         return Gfx.lerpColor(c, Gfx.withAlpha(Theme.primary, (c >>> 24 & 0xFF) / 255.0F), k);
      }
   }

   private HudText() {
   }

   private static final class Line {
      HudText.Slot[] slots = new HudText.Slot[0];
      String text = "";
      double value;
      boolean empty = true;
      long drawn;
      long born;
   }

   private static final class Slot {
      char from = ' ';
      char to = ' ';
      long at;
      int dir = 1;
   }
}
