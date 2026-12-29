package dev.anchur.client.ui;

import dev.anchur.client.config.Settings;
import dev.anchur.client.imgui.Backdrop;
import imgui.ImGui;
import net.minecraft.class_310;

public final class Glass {
   public static final int TINT = -15987438;
   public static final float EDGE = 9.0F;

   public static boolean on() {
      return Settings.glassUi;
   }

   public static void panel(float x, float y, float w, float h, float r) {
      surface(x, y, w, h, r, Settings.glassTint, 16.0F, true, 0.22F);
   }

   public static void chip(float x, float y, float w, float h, float r) {
      surface(x, y, w, h, r, Math.min(0.92F, Settings.glassTint + 0.08F), 7.0F, false, 0.14F);
   }

   public static void tinted(float x, float y, float w, float h, float r, int color, float amount) {
      surface(x, y, w, h, r, Math.min(0.92F, Settings.glassTint + 0.05F), 9.0F, false, 0.16F);
      if (amount > 0.0F) {
         Gfx.rectGrad(x, y, w, h, r, Gfx.withAlpha(color, 0.3F * amount), Gfx.withAlpha(color, 0.06F * amount), 1.0F, 1.0F);
      }
   }

   public static void frost(float x, float y, float w, float h, float r, float tint, boolean big) {
      Gfx.shadow(x, y + (big ? 4 : 1), w, h, r, big ? 24.0F : 10.0F, big ? 0.22F : 0.14F);
      int base = (big ? Settings.panelColor : Settings.pillColor) | 0xFF000000;
      if (!Gfx.glassFill(x, y, w, h, r, 0.0F)) {
         Gfx.rect(x, y, w, h, r, Gfx.withAlpha(base, Math.max(0.85F, tint)));
      } else {
         Gfx.rect(x, y, w, h, r, Gfx.withAlpha(base, tint));
         Gfx.rectGrad(x, y, w, Math.min(h, 120.0F), r, Gfx.white(0.035F), Gfx.white(0.0F), 0.0F, 1.0F);
      }
   }

   public static void menu(float x, float y, float w, float h, float r, boolean big) {
      if (big) {
         Gfx.shadow(x, y + 4.0F, w, h, r, 40.0F, 0.12F);
      }

      int tint = tint();
      Backdrop.requestMenu();
      float a = seeThrough(Settings.hudOpacity);
      if (!big && r > 1.0F) {
         int c = Gfx.withAlpha(tint, Gfx.softGlass(x, y, w, h, r, 9.0F) ? a : Math.max(0.8F, a));
         Gfx.softFill(x, y, w, h, r, c, c, 9.0F);
      } else {
         if (Gfx.glassFill(x, y, w, h, r, 0.0F)) {
            Gfx.rect(x, y, w, h, r, Gfx.withAlpha(tint, a));
         } else {
            Gfx.rect(x, y, w, h, r, Gfx.withAlpha(tint, Math.max(0.8F, a)));
         }

         Gfx.feather(x, y, w, h, r, Gfx.withAlpha(tint, a * (big ? 0.8F : 0.55F)), big ? 14.0F : 5.0F);
      }
   }

   public static float seeThrough(float opacity) {
      return Math.max(0.0F, Math.min(0.95F, opacity * 0.95F));
   }

   public static int tint() {
      return Gfx.lerpColor(Settings.pillColor | 0xFF000000, -16777216, 0.45F);
   }

   public static boolean fadeOn() {
      return Settings.hudStyle == 8;
   }

   public static void fade(float x, float y, float w, float h, float r, int c, float a, float feather) {
      int body = Gfx.withAlpha(c | 0xFF000000, a);
      Gfx.rect(x, y, w, h, r, body);
      Gfx.feather(x, y, w, h, r, Gfx.withAlpha(c | 0xFF000000, a * 0.85F), feather);
   }

   private static void surface(float x, float y, float w, float h, float r, float tint, float bend, boolean big, float shadowK) {
      Gfx.shadow(x, y + (big ? 6 : 2), w, h, r, big ? 40.0F : 14.0F, shadowK);
      if (Settings.glassUi && Gfx.glassFill(x, y, w, h, r, bend)) {
         int t = Gfx.lerpColor(-15987438, Theme.primary, 0.05F);
         Gfx.rect(x, y, w, h, r, Gfx.withAlpha(t, tint));
         Gfx.rectGrad(x, y, w, h * 0.55F, r, Gfx.white(0.075F), Gfx.white(0.0F), 0.0F, 1.0F);
         Gfx.rectGrad(x, y + h * 0.6F, w, h * 0.4F, r, Gfx.black(0.0F), Gfx.black(0.1F), 0.0F, 1.0F);
         float mx = Gfx.ux(ImGui.getMousePosX());
         float my = Gfx.uy(ImGui.getMousePosY());
         boolean pointer = class_310.method_1551().field_1755 != null;
         if (pointer && mx > x - 40.0F && mx < x + w + 40.0F && my > y - 40.0F && my < y + h + 40.0F) {
            float cx = Math.max(x + r, Math.min(x + w - r, mx));
            float cy = Math.max(y + r, Math.min(y + h - r, my));
            float rad = Math.min(160.0F, Math.max(w, h) * 0.45F);
            Gfx.pushClip(x, y, w, h);
            Gfx.radial(cx, cy, rad, Gfx.white(big ? 0.045F : 0.06F), Gfx.white(0.0F));
            Gfx.popClip();
         }

         Gfx.innerGlow(x, y, w, h, r, Gfx.white(big ? 0.06F : 0.08F), big ? 10.0F : 5.0F);
         Gfx.rim(x, y, w, h, r, big ? 1.2F : 1.0F, Gfx.white(0.55F), Gfx.white(0.06F), Gfx.white(0.26F));
      } else {
         int body = big ? -351005673 : -434891753;
         Gfx.rect(x, y, w, h, r, body);
         Gfx.feather(x, y, w, h, r, Gfx.withAlpha(body, big ? 0.6F : 0.44F), big ? 10.0F : 3.0F);
         if (big) {
            Gfx.rectGrad(x, y, w, Math.min(90.0F, h), r, Gfx.white(0.025F), Gfx.white(0.0F), 0.0F, 1.0F);
         }
      }
   }

   private Glass() {
   }
}
