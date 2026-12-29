package dev.anchur.client.render;

import dev.anchur.client.config.ConfigManager;
import dev.anchur.client.config.Settings;
import dev.anchur.client.hud.HudOverlay;
import dev.anchur.client.module.Modules;
import dev.anchur.client.ui.Theme;
import net.minecraft.class_1041;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_408;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import org.lwjgl.glfw.GLFW;

public final class ViewModel {
   private static final float[] SHOWN = new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F};
   private static long lastGlide;
   private static boolean hovered;
   private static boolean handDrawn;
   private static boolean changed;
   private static int dragging = -1;
   private static final boolean[] WAS_DOWN = new boolean[3];
   private static double lastX;
   private static double lastY;
   private static double totX;
   private static double totY;
   private static float[] base = new float[5];
   private static float editA;
   private static float hoverA;
   private static float time;
   private static long lastFrame;

   private ViewModel() {
   }

   public static void reset() {
      Settings.vmZ = 0.0F;
      Settings.vmY = 0.0F;
      Settings.vmX = 0.0F;
      Settings.vmRotZ = 0.0F;
      Settings.vmRotY = 0.0F;
      Settings.vmRotX = 0.0F;
      Settings.vmScale = 1.0F;
   }

   private static void glide() {
      long now = System.nanoTime();
      if (lastGlide == 0L || now - lastGlide >= 1000000L) {
         float dt = lastGlide == 0L ? 1.0F : Math.min(0.1F, (float)(now - lastGlide) / 1.0E9F);
         lastGlide = now;
         float[] t = new float[]{Settings.vmX, Settings.vmY, Settings.vmZ, Settings.vmRotX, Settings.vmRotY, Settings.vmRotZ, Settings.vmScale};
         float k = 1.0F - (float)Math.exp(-dt * 16.0F);

         for (int i = 0; i < t.length; i++) {
            boolean angle = i >= 3 && i <= 5;
            float d = t[i] - SHOWN[i];
            if (angle) {
               d = wrap(d);
            }

            SHOWN[i] = SHOWN[i] + d * k;
            if (angle) {
               SHOWN[i] = wrap(SHOWN[i]);
            }
         }
      }
   }

   public static void apply(class_4587 pose, boolean rightSide, boolean mainHand) {
      if (!Modules.VIEW_MODEL.isEnabled()) {
         lastGlide = 0L;

         for (int i = 0; i < SHOWN.length; i++) {
            SHOWN[i] = i == 6 ? 1.0F : 0.0F;
         }
      } else {
         glide();
         if (mainHand || Settings.vmOffHand) {
            float s = rightSide ? 1.0F : -1.0F;
            float px = s * 0.56F;
            float py = -0.52F;
            float pz = -0.72F;
            pose.method_46416(s * SHOWN[0] + px, SHOWN[1] + py, SHOWN[2] + pz);
            pose.method_22907(class_7833.field_40714.rotationDegrees(SHOWN[3]));
            pose.method_22907(class_7833.field_40716.rotationDegrees(s * SHOWN[4]));
            pose.method_22907(class_7833.field_40718.rotationDegrees(s * SHOWN[5]));
            pose.method_22905(SHOWN[6], SHOWN[6], SHOWN[6]);
            pose.method_46416(-px, -py, -pz);
         }
      }
   }

   public static boolean editing() {
      class_310 mc = class_310.method_1551();
      return Modules.VIEW_MODEL.isEnabled() && Settings.vmFreeMove && mc.field_1724 != null && mc.field_1755 instanceof class_408;
   }

   public static boolean grabbing() {
      return editing() && (hovered || dragging >= 0);
   }

   public static void beforeHand() {
      if (editing() || !(editA < 0.01F)) {
         handDrawn = true;
         HandGlowPass.snapshot(class_310.method_1551().method_1522());
      }
   }

   public static void afterHand() {
      long now = System.nanoTime();
      float dt = lastFrame == 0L ? 0.0F : Math.min(0.1F, (float)(now - lastFrame) / 1.0E9F);
      lastFrame = now;
      boolean open = editing();
      boolean drawn = handDrawn;
      handDrawn = false;
      editA = editA + ((open ? 1.0F : 0.0F) - editA) * Math.min(1.0F, dt * 10.0F);
      hovered = open && drawn && !HudOverlay.hovering() && onHand();
      drag(open);
      hoverA = hoverA + ((!hovered && dragging < 0 ? 0.0F : 1.0F) - hoverA) * Math.min(1.0F, dt * 12.0F);
      if (drawn && !(editA < 0.01F)) {
         time += dt;
         float pulse = 0.5F + 0.5F * (float)Math.sin(time * 3.2F);
         float strength = editA * (0.45F + 0.12F * pulse + 0.55F * hoverA + (dragging >= 0 ? 0.25F : 0.0F));
         HandGlowPass.apply(class_310.method_1551().method_1522(), time, strength, 14.0F + 12.0F * hoverA, Theme.primary);
      }
   }

   private static boolean onHand() {
      class_310 mc = class_310.method_1551();
      class_276 target = mc.method_1522();
      class_1041 w = mc.method_22683();
      int x = (int)(mc.field_1729.method_1603() * target.field_1482 / Math.max(1, w.method_4480()));
      int y = target.field_1481 - 1 - (int)(mc.field_1729.method_1604() * target.field_1481 / Math.max(1, w.method_4507()));
      int[][] around = new int[][]{{0, 0}, {4, 0}, {-4, 0}, {0, 4}, {0, -4}};

      for (int[] o : around) {
         if (HandGlowPass.depthAt(target, x + o[0], y + o[1]) < 0.99999F) {
            return true;
         }
      }

      return false;
   }

   private static void drag(boolean open) {
      if (!open) {
         end();

         for (int i = 0; i < 3; i++) {
            WAS_DOWN[i] = true;
         }
      } else {
         class_310 mc = class_310.method_1551();
         long win = mc.method_22683().method_4490();
         double x = mc.field_1729.method_1603();
         double y = mc.field_1729.method_1604();
         int[] buttons = new int[]{0, 1, 2};

         for (int i = 0; i < 3; i++) {
            boolean down = GLFW.glfwGetMouseButton(win, buttons[i]) == 1;
            if (down && !WAS_DOWN[i] && dragging < 0 && hovered) {
               dragging = i;
               lastX = x;
               lastY = y;
               totY = 0.0;
               totX = 0.0;
               base = new float[]{Settings.vmX, Settings.vmY, Settings.vmRotX, Settings.vmRotY, Settings.vmRotZ};
            }

            if (!down && dragging == i) {
               end();
            }

            WAS_DOWN[i] = down;
         }

         if (dragging >= 0 && (x != lastX || y != lastY)) {
            totX = totX + (x - lastX);
            totY = totY + (y - lastY);
            lastX = x;
            lastY = y;
            boolean shift = held(win, 340, 344);
            float k = 2.4F / Math.max(1, mc.method_22683().method_4480());
            if (dragging == 0 && !shift) {
               Settings.vmX = clamp(base[0] + (float)totX * k, -1.0F, 1.0F);
               Settings.vmY = clamp(base[1] - (float)totY * k, -1.0F, 1.0F);
            } else if (dragging == 1) {
               Settings.vmRotY = wrap(base[3] + (float)totX * 0.25F);
               Settings.vmRotX = wrap(base[2] + (float)totY * 0.25F);
            } else {
               Settings.vmRotZ = wrap(base[4] - (float)totX * 0.25F);
            }

            changed = true;
         }
      }
   }

   public static boolean scroll(double amount) {
      if (!grabbing()) {
         return false;
      } else {
         long win = class_310.method_1551().method_22683().method_4490();
         if (held(win, 341, 345)) {
            Settings.vmZ = clamp(Settings.vmZ - (float)amount * 0.04F, -1.0F, 1.0F);
         } else {
            Settings.vmScale = clamp(Settings.vmScale + (float)amount * 0.05F, 0.2F, 2.5F);
         }

         changed = true;
         return true;
      }
   }

   private static void end() {
      dragging = -1;
      if (changed) {
         changed = false;
         ConfigManager.save();
      }
   }

   private static boolean held(long win, int a, int b) {
      return GLFW.glfwGetKey(win, a) == 1 || GLFW.glfwGetKey(win, b) == 1;
   }

   private static float clamp(float v, float lo, float hi) {
      return Math.max(lo, Math.min(hi, v));
   }

   private static float wrap(float v) {
      return class_3532.method_15393(v);
   }
}
