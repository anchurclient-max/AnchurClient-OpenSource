package dev.anchur.client.render;

import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Modules;
import net.minecraft.class_1041;
import net.minecraft.class_310;

public final class AspectRatio {
   public static final String[] RATIOS = new String[]{"4:3", "5:4", "3:2", "16:10", "1:1", "Custom"};

   private static float target() {
      return switch (Settings.aspectRatioMode) {
         case 1 -> 1.25F;
         case 2 -> 1.5F;
         case 3 -> 1.6F;
         case 4 -> 1.0F;
         case 5 -> Settings.aspectRatioCustom;
         default -> 1.3333334F;
      };
   }

   public static float xScale() {
      if (!Modules.ASPECT_RATIO.isEnabled()) {
         return 1.0F;
      } else {
         class_1041 w = class_310.method_1551().method_22683();
         if (w.method_4489() > 0 && w.method_4506() > 0) {
            float window = (float)w.method_4489() / w.method_4506();
            return window / Math.max(0.1F, target());
         } else {
            return 1.0F;
         }
      }
   }

   public static float handXScale() {
      return Settings.aspectRatioHand ? xScale() : 1.0F;
   }

   private AspectRatio() {
   }
}
