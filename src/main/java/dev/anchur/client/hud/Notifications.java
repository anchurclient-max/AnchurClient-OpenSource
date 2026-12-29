package dev.anchur.client.hud;

import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Module;
import dev.anchur.client.module.Modules;
import dev.anchur.client.protect.NameProtect;
import dev.anchur.client.ui.Anim;
import dev.anchur.client.ui.Fonts;
import dev.anchur.client.ui.Gfx;
import dev.anchur.client.ui.Glass;
import dev.anchur.client.ui.Theme;
import imgui.ImDrawList;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_310;

public final class Notifications {
   private static final List<Notifications.Notice> LIST = new ArrayList<>();
   private static final float LIFE = 2.6F;
   private static final float ALERT_LIFE = 6.0F;
   private static final float W = 160.0F;
   private static final float MAX_W = 262.0F;
   private static final float H = 36.0F;
   private static final Notifications.Notice SAMPLE = new Notifications.Notice(Modules.NOTIFICATIONS, true, "Drag to move") {
      @Override
      float age() {
         return 1.2F;
      }
   };

   public static void toggled(Module m) {
      if (Modules.NOTIFICATIONS.isEnabled() && m != Modules.NOTIFICATIONS && m != Modules.CLICK_GUI) {
         LIST.removeIf(n -> n.module == m);

         while (LIST.size() >= 4) {
            LIST.remove(0);
         }

         LIST.add(new Notifications.Notice(m, m.isEnabled()));
      }
   }

   public static void playerDetected(String name) {
      if (Modules.NOTIFICATIONS.isEnabled()) {
         while (LIST.size() >= 4) {
            LIST.remove(0);
         }

         LIST.add(new Notifications.Notice(Modules.PLAYER_DETECT, true, name + " nearby"));
      }
   }

   public static void alert(Module m, String text, int rgb) {
      while (LIST.size() >= 4) {
         LIST.remove(0);
      }

      LIST.add(new Notifications.Notice(m, true, text, 0xFF000000 | rgb, 6.0F));
   }

   public static void found(Module m, String title, String line, int rgb) {
      while (LIST.size() >= 4) {
         LIST.remove(0);
      }

      Notifications.Notice n = new Notifications.Notice(m, true, line, 0xFF000000 | rgb, 6.0F);
      n.title = title;
      LIST.add(n);
   }

   private static String title(Notifications.Notice n) {
      return n.title != null ? n.title : n.module.name;
   }

   static float[] defaultSpot(float sw, float sh, float w, float h, float m) {
      float bottom = sh - m;
      HudOverlay.Element sp = HudOverlay.SPOTIFY;
      if (sp.rw > 0.0F && sp.rx + sp.rw > sw - w - m && sp.ry + sp.rh > sh - 160.0F * (sh / 1000.0F)) {
         bottom = sp.ry - m;
      }

      return new float[]{sw - m - w, bottom - h};
   }

   static void placeholder(class_310 mc, HudOverlay.Element e, boolean edit) {
      e.w = 160.0F;
      e.h = 36.0F;
      if (LIST.isEmpty()) {
         card(SAMPLE);
      }
   }

   static void draw(ImDrawList list, float sw, float sh, float dt) {
      LIST.removeIf(nx -> nx.age() > nx.life + 0.4F);
      if (!LIST.isEmpty()) {
         HudOverlay.Element home = HudOverlay.NOTIFY;
         float base = sh / 1000.0F * Settings.hudScale;
         float sc = base * home.scale;
         float cw = 160.0F * sc;
         float ch = 36.0F * sc;
         float gap = 6.0F * sc;
         float hx;
         float hy;
         if (home.rw > 0.0F) {
            hx = home.rx;
            hy = home.ry;
         } else {
            float[] p = HudOverlay.position(home, sw, sh, cw, ch, 8.0F * base);
            hx = p[0];
            hy = p[1];
         }

         boolean up = hy + ch / 2.0F > sh / 2.0F;
         float side = hx + cw / 2.0F > sw / 2.0F ? 1.0F : -1.0F;
         float k = Settings.animations ? 1.0F - (float)Math.exp(-dt * 14.0F) : 1.0F;
         int slot = 0;

         for (int i = LIST.size() - 1; i >= 0; slot++) {
            Notifications.Notice n = LIST.get(i);
            boolean leaving = n.age() > n.life;
            NameProtect.paused = n.module == Modules.STAFF_LIST;
            if (n.customText != null) {
               n.w = Math.max(
                  160.0F, Math.min(262.0F, 47.0F + Math.max(Gfx.textW(Fonts.semibold, 10.5F, n.customText), Gfx.textW(Fonts.bold, 12.5F, title(n))))
               );
            }

            float extra = (n.w - 160.0F) * sc;
            n.slide = n.slide + ((leaving ? 0.0F : 1.0F) - n.slide) * k;
            float ty = up ? hy - slot * (ch + gap) : hy + slot * (ch + gap);
            ty = Math.max(0.0F, Math.min(sh - ch, ty));
            if (Float.isNaN(n.y)) {
               n.y = ty;
            }

            n.y = n.y + (ty - n.y) * k;
            float x = Math.max(0.0F, Math.min(sw - cw - extra, hx - (side > 0.0F ? extra : 0.0F) + (1.0F - n.slide) * 24.0F * sc * side));
            Gfx.begin(list, x, n.y, sc);
            Gfx.alpha = Math.max(0.0F, Math.min(1.0F, n.slide));
            card(n);
            i--;
         }

         NameProtect.paused = false;
         Gfx.alpha = 1.0F;
      }
   }

   private static void card(Notifications.Notice n) {
      float W = n.w;
      float r = HudOverlay.shape(10.0F);
      float sa = Gfx.alpha;
      int acc = Theme.primary;
      Gfx.alpha = sa * Modules.NOTIFICATIONS.opacity;
      if (Settings.hudStyle == 9) {
         Glass.menu(0.0F, 0.0F, W, 36.0F, r, false);
      } else if (Glass.fadeOn()) {
         Glass.fade(0.0F, 0.0F, W, 36.0F, r, Theme.PILL, Math.max(0.15F, Math.min(1.0F, Settings.hudOpacity)) * 0.7F, 10.0F);
      } else if (Settings.glassUi) {
         Glass.chip(0.0F, 0.0F, W, 36.0F, r);
      } else {
         Gfx.shadow(0.0F, 1.0F, W, 36.0F, r, 12.0F, 0.22F);
         Gfx.rect(0.0F, 0.0F, W, 36.0F, r, Theme.PILL);
      }

      if (Settings.hudStyle == 9 || Settings.hudStyle <= 1) {
         HudOverlay.themeWash(0.0F, 0.0F, W, 36.0F, r);
      }

      Gfx.alpha = sa;
      HudOverlay.outline(0.0F, 0.0F, W, 36.0F, r);
      float in = Settings.animations ? Anim.easeOutCubic(Math.max(0.0F, Math.min(1.0F, (n.age() - 0.08F) / 0.45F))) : 1.0F;
      float pad = 6.0F;
      float barW = 3.0F;
      float bh0 = 36.0F - pad * 2.0F;
      float bx = pad * in;
      float by = pad * in;
      float bw = W + (barW - W) * in;
      float bhh = 36.0F + (bh0 - 36.0F) * in;
      float br = Math.min(r + (barW / 2.0F - r) * in, Math.min(bw, bhh) / 2.0F);
      Gfx.rect(bx, by, bw, bhh, br, acc);
      if (in < 0.99F) {
         Gfx.feather(bx, by, bw, bhh, br, Gfx.withAlpha(acc, 0.3F * (1.0F - in)), 8.0F);
      }

      bw = Math.max(bw, barW);
      float lx = pad + barW + 8.0F;
      float ta = sa * Math.max(0.0F, Math.min(1.0F, (in - 0.15F) / 0.85F));
      Gfx.alpha = ta;
      Gfx.pushClip(Math.min(W, bx + bw + 2.0F), 0.0F, Math.max(0.0F, W - bx - bw - 2.0F), 36.0F);
      String ic = n.customText == null
         ? (n.on ? "\uf8f1" : "\uf8f2")
         : (n.module != Modules.STAFF_LIST && n.module != Modules.PLAYER_DETECT ? "\uf8f4" : "\uf8f3");
      Gfx.icon(ic, 15.0F * (0.6F + 0.4F * in), lx + 7.0F, 18.0F, n.customText == null ? (n.on ? acc : -1030310) : n.textColor);
      lx += 22.0F;
      Gfx.textV(Fonts.bold, 12.5F, lx, 11.5F, Theme.T1, Gfx.ellipsize(Fonts.bold, 12.5F, title(n), W - lx - 8.0F));
      if (n.customText != null) {
         Gfx.textV(Fonts.semibold, 10.5F, lx, 25.0F, n.textColor, Gfx.ellipsize(Fonts.semibold, 10.5F, n.customText, W - lx - 8.0F));
      } else {
         Gfx.textV(Fonts.semibold, 10.5F, lx, 25.0F, Theme.T2, "Toggled");
         float ow = Gfx.textW(Fonts.semibold, 10.5F, "Toggled") + 3.5F;
         Gfx.textV(Fonts.semibold, 10.5F, lx + ow, 25.0F, n.on ? -11870592 : -1030310, n.on ? "on" : "off");
      }

      Gfx.popClip();
      Gfx.alpha = sa;
   }

   private Notifications() {
   }

   private static class Notice {
      final Module module;
      final boolean on;
      final String customText;
      final int textColor;
      final float life;
      String title;
      final long created = System.nanoTime();
      float slide = 0.0F;
      float y = Float.NaN;
      float w = 160.0F;

      Notice(Module m, boolean on) {
         this(m, on, null);
      }

      Notice(Module m, boolean on, String customText) {
         this(m, on, customText, -23296, 2.6F);
      }

      Notice(Module m, boolean on, String customText, int textColor, float life) {
         this.module = m;
         this.on = on;
         this.customText = customText;
         this.textColor = textColor;
         this.life = life;
      }

      float age() {
         return (float)(System.nanoTime() - this.created) / 1.0E9F;
      }
   }
}
