package dev.anchur.client.ui.title;

import dev.anchur.client.config.ConfigManager;
import dev.anchur.client.config.Settings;
import dev.anchur.client.ui.Anim;
import dev.anchur.client.ui.Fonts;
import dev.anchur.client.ui.Gfx;
import dev.anchur.client.ui.Theme;
import imgui.ImGui;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.class_10799;
import net.minecraft.class_1109;
import net.minecraft.class_2588;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_3417;
import net.minecraft.class_364;
import net.minecraft.class_4264;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_7077;
import net.minecraft.class_8662;
import net.minecraft.class_9848;
import org.lwjgl.glfw.GLFW;

public final class TitleMenu {
   private static final int HALF = 124;
   private static final Set<class_339> MOVED = Collections.newSetFromMap(new WeakHashMap<>());
   private static final Map<class_339, double[]> HOVER = new WeakHashMap<>();
   private static final class_2960 LOGO = class_2960.method_60655("anchurclient", "textures/gui/title_logo.png");
   private static final int LOGO_W = 715;
   private static final int LOGO_H = 256;
   private static final long START = System.nanoTime();
   private static final List<class_4264> QUEUE = new ArrayList<>();
   private static boolean switchWasDown = true;

   private TitleMenu() {
   }

   public static boolean enabled() {
      return Settings.anchurTitleMenu;
   }

   static boolean narrow(int sw) {
      return sw < 480;
   }

   public static int columnCenter(int sw) {
      return narrow(sw) ? sw / 2 : Math.round(Math.max(150.0F, sw * 0.24F));
   }

   static float columnRight(int sw) {
      return columnCenter(sw) + 124;
   }

   public static void renderBackground(class_437 screen, class_332 g) {
      if (enabled()) {
         moveWidgets(screen);
         TitleBackground.render(g, screen.field_22789, screen.field_22790);
         g.method_71048();
         if (!narrow(screen.field_22789)) {
            TitlePlayer.render(screen, g);
         }

         g.method_71048();
      }
   }

   public static int logoWidth(int sw) {
      return columnCenter(sw) * 2;
   }

   public static void renderLogo(class_332 g, int sw, float alpha) {
      class_310 mc = class_310.method_1551();
      int sh = mc.method_22683().method_4502();
      int h = Math.round(Math.max(40.0F, Math.min(72.0F, sh * 0.13F)));
      int w = Math.round(h * 2.7929688F);
      float t = (float)(System.nanoTime() - START) / 1.0E9F;
      float y = Math.max(10.0F, sh / 4.0F + 48.0F - h - 26.0F) + (float)Math.sin(t * 0.9F) * 2.2F;
      float x = columnCenter(sw) - w / 2.0F;
      g.method_51448().pushMatrix();
      g.method_51448().translate(x, y);
      g.method_25293(class_10799.field_56883, LOGO, 0, 0, 0.0F, 0.0F, w, h, 715, 256, 715, 256, class_9848.method_61317(alpha));
      g.method_51448().popMatrix();
   }

   public static boolean styled(class_4264 b) {
      return enabled() && class_310.method_1551().field_1755 instanceof class_442 && MOVED.contains(b);
   }

   public static void queue(class_4264 b) {
      if (!QUEUE.contains(b)) {
         QUEUE.add(b);
      }
   }

   public static void drawImGui() {
      class_310 mc = class_310.method_1551();
      if (!(mc.field_1755 instanceof class_442 screen)) {
         QUEUE.clear();
         switchWasDown = true;
      } else {
         float var5 = mc.method_22683().method_4495();
         Gfx.begin(ImGui.getBackgroundDrawList(), 0.0F, 0.0F, var5);
         if (enabled()) {
            for (class_4264 b : QUEUE) {
               if (b.field_22764) {
                  drawButton(b);
               }
            }
         }

         QUEUE.clear();
         drawSwitch(mc, screen);
      }
   }

   private static void drawSwitch(class_310 mc, class_442 screen) {
      String label = "Anchur menu";
      float fs = 8.0F;
      float tw = 20.0F;
      float th = 11.0F;
      float x = 6.0F;
      float y = screen.field_22790 - 34.0F;
      float lw = Gfx.textW(Fonts.semibold, fs, label);
      float w = 6.0F + tw + 6.0F + lw + 8.0F;
      float h = th + 8.0F;
      float mx = (float)mc.field_1729.method_68879(mc.method_22683());
      float my = (float)mc.field_1729.method_68883(mc.method_22683());
      boolean over = mx >= x && mx <= x + w && my >= y && my <= y + h;
      boolean down = GLFW.glfwGetMouseButton(mc.method_22683().method_4490(), 0) == 1;
      if (down && !switchWasDown && over) {
         Settings.anchurTitleMenu = !Settings.anchurTitleMenu;
         ConfigManager.save();
         mc.method_1483().method_4873(class_1109.method_47978(class_3417.field_15015, 1.0F));
         MOVED.clear();
         mc.method_1507(new class_442());
      }

      switchWasDown = down;
      boolean on = enabled();
      float k = Anim.to("title.switch", on ? 1.0F : 0.0F, 14.0F);
      float hk = Anim.to("title.switch.h", over ? 1.0F : 0.0F, 14.0F);
      int acc = Theme.primary | 0xFF000000;
      Gfx.shadow(x, y, w, h, h / 2.0F, 6.0F, 0.25F);
      Gfx.rect(x, y, w, h, h / 2.0F, Gfx.withAlpha(-15856109, 0.86F));
      Gfx.stroke(x, y, w, h, h / 2.0F, Gfx.lerpColor(Gfx.white(0.09F), Gfx.withAlpha(acc, 0.8F), hk), 0.6F);
      float sx = x + 6.0F;
      float sy = y + (h - th) / 2.0F;
      Gfx.rect(sx, sy, tw, th, th / 2.0F, Gfx.lerpColor(-14013901, acc, k));
      float kr = th / 2.0F - 1.5F;
      float kx = sx + th / 2.0F + (tw - th) * k;
      Gfx.circle(kx, sy + th / 2.0F, kr, Gfx.lerpColor(-4933952, Theme.on(acc) == -1 ? -1 : -15066336, k));
      Gfx.textV(Fonts.semibold, fs, sx + tw + 6.0F, y + h / 2.0F, Gfx.lerpColor(Theme.T2, Theme.T1, Math.max(k * 0.5F, hk)), label);
   }

   private static void drawButton(class_4264 b) {
      float x = b.method_46426();
      float y = b.method_46427();
      float w = b.method_25368();
      float h = b.method_25364();
      float alpha = b.method_75798();
      if (!(alpha <= 0.01F)) {
         boolean hot = b.field_22763 && b.method_25367();
         String id = "title.btn." + System.identityHashCode(b);
         float k = Anim.to(id, hot ? 1.0F : 0.0F, hot ? 16.0F : 10.0F);
         int acc = Theme.primary | 0xFF000000;
         int acc2 = Theme.secondary | 0xFF000000;
         float r = Math.min(6.0F, h / 2.0F);
         float dim = b.field_22763 ? 1.0F : 0.45F;
         Gfx.shadow(x, y, w, h, r, 8.0F, 0.28F * alpha);
         Gfx.rect(x, y, w, h, r, Gfx.withAlpha(-15856109, 0.86F * alpha));
         if (k > 0.01F) {
            Gfx.glow(x, y, w, h, r, Gfx.withAlpha(acc, 0.55F * k * alpha), 7.0F);
            Gfx.rectGrad(x, y, w, h, r, Gfx.withAlpha(acc, k * alpha), Gfx.withAlpha(acc2, k * alpha), 1.0F, 0.0F);
         }

         int edge = Gfx.lerpColor(Gfx.white(0.09F), Gfx.withAlpha(acc, 0.9F), k);
         Gfx.stroke(x, y, w, h, r, Gfx.withAlpha(edge, (edge >>> 24) / 255.0F * alpha), 0.6F);
         int on = Theme.on(acc);
         int tc = Gfx.lerpColor(Theme.T1, on, k);
         tc = Gfx.withAlpha(tc, alpha * dim);
         String icon = iconFor(b);
         String label = b.method_25369().getString();
         boolean iconOnly = b instanceof class_8662 || w <= h + 2.0F;
         float fs = Math.min(9.0F, h * 0.45F);
         if (iconOnly) {
            Gfx.icon(icon != null ? icon : "\ue154", h * 0.5F, x + w / 2.0F, y + h / 2.0F, tc);
         } else {
            float tw = Gfx.textW(Fonts.semibold, fs, label);
            float iw = icon != null ? fs * 1.15F + 5.0F : 0.0F;
            float sx = x + (w - tw - iw) / 2.0F;
            if (icon != null) {
               int ic = Gfx.lerpColor(Gfx.withAlpha(acc, alpha * dim), tc, k);
               Gfx.icon(icon, fs * 1.1F, sx + fs * 0.55F, y + h / 2.0F, ic);
            }

            Gfx.textV(Fonts.semibold, fs, sx + iw, y + h / 2.0F, tc, label);
         }
      }
   }

   private static String iconFor(class_4264 b) {
      if (b.method_25369().method_10851() instanceof class_2588 t) {
         String key = t.method_11022();
         switch (key) {
            case "menu.singleplayer":
               return "\ue19f";
            case "menu.multiplayer":
               return "\ue1a4";
            case "menu.online":
               return "\ue088";
            case "menu.options":
               return "\ue154";
            case "menu.quit":
               return "\ue140";
            case "narrator.button.language":
               return "\ue0e8";
            case "narrator.button.accessibility":
               return "\ue0ba";
            default:
               if (key.startsWith("modmenu")) {
                  return "\ue129";
               }
         }
      }

      return null;
   }

   private static int mix(int a, int b, float t) {
      int r = Math.round((a >> 16 & 0xFF) + ((b >> 16 & 0xFF) - (a >> 16 & 0xFF)) * t);
      int gg = Math.round((a >> 8 & 0xFF) + ((b >> 8 & 0xFF) - (a >> 8 & 0xFF)) * t);
      int bb = Math.round((a & 0xFF) + ((b & 0xFF) - (a & 0xFF)) * t);
      return r << 16 | gg << 8 | bb;
   }

   private static void moveWidgets(class_437 screen) {
      int sw = screen.field_22789;
      int sh = screen.field_22790;

      for (class_364 l : screen.method_25396()) {
         if (l instanceof class_7077 t && t.field_22764) {
            t.field_22764 = false;
            t.field_22763 = false;
         }
      }

      if (!narrow(sw)) {
         int dx = columnCenter(sw) - sw / 2;
         if (dx != 0) {
            for (class_364 lx : screen.method_25396()) {
               if (lx instanceof class_339 w && !MOVED.contains(w)) {
                  int cx = w.method_46426() + w.method_25368() / 2;
                  boolean inColumn = Math.abs(cx - sw / 2) <= 130 && w.method_46427() < sh - 16;
                  if (inColumn) {
                     w.method_46421(w.method_46426() + dx);
                     MOVED.add(w);
                  }
               }
            }
         }
      }
   }
}
