package dev.anchur.client.render;

import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Modules;
import net.minecraft.class_4587;
import net.minecraft.class_7833;

public final class SwingAnimation {
   public static final String[] MODES = new String[]{
      "Vanilla", "Smooth", "Spin", "Stab", "Chop", "Slide", "Swirl", "Jab", "Dip", "Wave", "Tilted", "Tilted Spin", "Flip", "Sideways"
   };
   private static final float PI = (float) Math.PI;

   public static int swingDuration(int vanilla) {
      return Modules.SWING_ANIMATION.isEnabled() && Settings.swingAnimSpeed != 100.0F
         ? Math.max(1, Math.round(vanilla * 100.0F / Settings.swingAnimSpeed))
         : vanilla;
   }

   public static boolean swing(class_4587 pose, float p, int side) {
      if (!Modules.SWING_ANIMATION.isEnabled()) {
         return false;
      } else {
         int mode = Math.max(0, Math.min(MODES.length - 1, Settings.swingAnimMode));
         if (mode == 0) {
            return false;
         } else {
            float k = Settings.swingAnimStrength / 100.0F;
            float s = side;
            float sq = (float)Math.sqrt(p);
            float f1 = (float)Math.sin(p * p * (float) Math.PI);
            float f2 = (float)Math.sin(sq * (float) Math.PI);
            float e = (float)Math.sin(p * (float) Math.PI);
            float out = 1.0F - (1.0F - p) * (1.0F - p);
            String var11 = MODES[mode];
            switch (var11) {
               case "Smooth":
                  pose.method_46416(s * -0.25F * e * k, 0.12F * e * k, -0.15F * e * k);
                  rotY(pose, s * 45.0F);
                  rotZ(pose, s * e * -15.0F * k);
                  rotX(pose, e * -60.0F * k);
                  rotY(pose, s * -45.0F);
                  break;
               case "Spin":
                  pose.method_46416(s * -0.1F * f2 * k, 0.1F * f2 * k, -0.1F * f2 * k);
                  rotY(pose, s * 45.0F);
                  rotX(pose, -360.0F * out);
                  rotY(pose, s * -45.0F);
                  break;
               case "Stab":
                  pose.method_46416(s * -0.05F * f2 * k, 0.06F * f2 * k, -0.5F * f2 * k);
                  rotY(pose, s * 45.0F);
                  rotX(pose, -25.0F * f2 * k);
                  rotY(pose, s * -45.0F);
                  break;
               case "Chop":
                  pose.method_46416(0.0F, 0.2F * f2 * k - 0.15F * f1 * k, -0.15F * f2 * k);
                  rotX(pose, -100.0F * f2 * k + 30.0F * f1 * k);
                  break;
               case "Slide":
                  pose.method_46416(s * -0.12F * f2 * k, 0.08F, 0.0F);
                  rotY(pose, s * 45.0F);
                  rotZ(pose, s * f2 * -28.0F * k);
                  rotX(pose, -20.0F - f2 * 55.0F * k);
                  rotY(pose, s * -45.0F);
                  break;
               case "Swirl":
                  pose.method_46416(s * -0.15F * e * k, 0.1F * e * k, -0.1F * e * k);
                  rotZ(pose, s * -360.0F * out);
                  break;
               case "Jab":
                  float j = (float)Math.sqrt(e);
                  pose.method_46416(s * -0.18F * j * k, 0.04F * j * k, -0.32F * j * k);
                  rotX(pose, -18.0F * j * k);
                  break;
               case "Dip":
                  pose.method_46416(0.0F, -0.16F * f2 * k, -0.08F * f2 * k);
                  rotX(pose, 28.0F * f2 * k);
                  break;
               case "Wave":
                  float w = (float)Math.sin(p * 2.0F * (float) Math.PI);
                  pose.method_46416(s * -0.2F * w * k, 0.08F * e * k, -0.1F * e * k);
                  rotY(pose, s * -50.0F * w * k);
                  rotZ(pose, s * 20.0F * w * k);
                  break;
               case "Tilted":
                  tilt(pose, s);
                  pose.method_46416(s * -0.18F * f2 * k, 0.1F * f2 * k, -0.18F * f2 * k);
                  rotZ(pose, s * -55.0F * f2 * k);
                  rotX(pose, -25.0F * f2 * k);
                  break;
               case "Tilted Spin":
                  tilt(pose, s);
                  pose.method_46416(s * -0.1F * e * k, 0.08F * e * k, -0.1F * e * k);
                  rotZ(pose, s * -360.0F * out);
                  break;
               case "Flip":
                  tilt(pose, s);
                  pose.method_46416(0.0F, 0.12F * e * k, -0.12F * e * k);
                  rotX(pose, -360.0F * out);
                  break;
               case "Sideways":
                  pose.method_46416(s * -0.06F, 0.06F, 0.04F);
                  rotY(pose, s * -40.0F);
                  rotZ(pose, s * 55.0F);
                  pose.method_46416(s * -0.25F * f2 * k, 0.05F * f2 * k, -0.12F * f2 * k);
                  rotY(pose, s * 70.0F * f2 * k);
                  break;
               default:
                  return false;
            }

            return true;
         }
      }
   }

   private static void tilt(class_4587 pose, float s) {
      pose.method_46416(s * -0.12F, 0.14F, -0.06F);
      rotY(pose, s * 45.0F);
      rotZ(pose, s * -15.0F);
      rotX(pose, -60.0F);
      rotY(pose, s * -45.0F);
   }

   private static void rotX(class_4587 p, float deg) {
      p.method_22907(class_7833.field_40714.rotationDegrees(deg));
   }

   private static void rotY(class_4587 p, float deg) {
      p.method_22907(class_7833.field_40716.rotationDegrees(deg));
   }

   private static void rotZ(class_4587 p, float deg) {
      p.method_22907(class_7833.field_40718.rotationDegrees(deg));
   }

   private SwingAnimation() {
   }
}
