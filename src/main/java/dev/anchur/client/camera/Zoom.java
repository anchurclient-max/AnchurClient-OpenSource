package dev.anchur.client.camera;

import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Binds;
import dev.anchur.client.module.Modules;
import net.minecraft.class_310;

public final class Zoom {
   private static boolean active;
   private static boolean keyWas;
   private static float level = 4.0F;
   private static float shown = 1.0F;
   private static long last;

   public static void frame() {
      class_310 mc = class_310.method_1551();
      long now = System.nanoTime();
      float dt = last == 0L ? 0.0F : Math.min(0.1F, (float)(now - last) / 1.0E9F);
      last = now;
      boolean usable = Modules.ZOOM.isEnabled() && mc.field_1724 != null && mc.field_1687 != null;
      boolean down = usable && mc.field_1755 == null && Binds.isDown(mc.method_22683().method_4490(), Settings.zoomKey);
      boolean was = active;
      if (!usable) {
         active = false;
      } else if (Settings.zoomHold) {
         active = down;
      } else if (down && !keyWas) {
         active = !active;
      }

      keyWas = down;
      if (active && !was) {
         level = Math.max(1.1F, Settings.zoomLevel);
      }

      float target = active ? level : 1.0F;
      if (Settings.zoomSmooth) {
         shown = shown + (target - shown) * (1.0F - (float)Math.exp(-dt * 14.0F));
         if (Math.abs(shown - target) < 0.002F) {
            shown = target;
         }
      } else {
         shown = target;
      }
   }

   public static float factor() {
      return shown;
   }

   public static double mouseScale() {
      return Settings.zoomSlowMouse && shown > 1.0F ? 1.0 / shown : 1.0;
   }

   public static boolean usesScroll() {
      return active && Settings.zoomScroll;
   }

   public static void scroll(float wheel) {
      level = Math.max(1.1F, Math.min(50.0F, level * (float)Math.pow(1.2, wheel)));
   }

   private Zoom() {
   }
}
