package dev.anchur.client.camera;

import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Modules;
import net.minecraft.class_10185;
import net.minecraft.class_1937;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_5498;

public final class CameraState {
   public static boolean freelook;
   private static boolean lookExiting;
   private static class_5498 savedType;
   private static final float NEAR = 0.0F;
   private static final float ENTER_TIME = 0.5F;
   private static final float EXIT_TIME = 0.45F;
   private static final float INSIDE_HEAD = 0.36F;
   private static float tYaw;
   private static float tPitch;
   private static float lYaw;
   private static float lPitch;
   private static float shownDist = 4.0F;
   private static float lookT = 1.0F;
   private static float fromYaw;
   private static float fromPitch;
   private static float fromDist;
   private static class_243 pivot;
   private static long lastLookFrame;
   private static float lookDt;
   public static boolean freecam;
   private static class_243 camPos = class_243.field_1353;
   private static class_243 vel = class_243.field_1353;
   private static class_1937 camLevel;
   private static long lastFrame;
   public static class_10185 heldKeys = class_10185.field_54098;
   public static class_241 heldMove = class_241.field_1340;
   public static float yaw;
   public static float pitch;
   public static float distance = 4.0F;
   private static float targetDistance = 4.0F;
   private static long lastZoomFrame;
   private static boolean cullingOff;

   public static float zoomDistance() {
      long now = System.nanoTime();
      float dt = lastZoomFrame == 0L ? 0.0F : Math.min(0.1F, (float)(now - lastZoomFrame) / 1.0E9F);
      lastZoomFrame = now;
      if (!Settings.freelookSmoothZoom) {
         distance = targetDistance;
      } else {
         distance = distance + (targetDistance - distance) * (1.0F - (float)Math.exp(-dt * 12.0F));
      }

      return distance;
   }

   public static boolean usesScroll() {
      return Zoom.usesScroll() || freecam || freelook && Settings.freelookZoom;
   }

   public static void frameScroll(class_310 mc, float wheel) {
      if (wheel != 0.0F && mc.field_1755 == null && usesScroll()) {
         if (Zoom.usesScroll()) {
            Zoom.scroll(wheel);
         } else {
            scroll(wheel);
         }
      }
   }

   public static boolean scroll(double dy) {
      if (dy == 0.0) {
         return false;
      } else {
         int dir = dy > 0.0 ? 1 : -1;
         if (freecam) {
            Settings.freecamSpeed = Math.max(0.1F, Math.min(20.0F, Settings.freecamSpeed * (float)Math.pow(1.2, dir)));
            Settings.freecamSpeed = Math.round(Settings.freecamSpeed * 20.0F) / 20.0F;
            return true;
         } else if (freelook && Settings.freelookZoom) {
            float step = 1.0F + 0.12F * Math.max(0.2F, Settings.freelookZoomSpeed);
            float max = Math.max(4.0F, Settings.freelookMaxDist);
            targetDistance = Math.max(1.0F, Math.min(max, targetDistance * (float)Math.pow(step, -dir)));
            return true;
         } else {
            return false;
         }
      }
   }

   public static void tick(class_310 mc) {
      boolean inGame = mc.field_1724 != null && mc.field_1687 != null;
      boolean wantCam = inGame && Modules.FREECAM.isEnabled() && mc.field_1724.method_5805();
      if (wantCam && freecam && camLevel != mc.field_1687) {
         wantCam = false;
      }

      if (wantCam && !freecam) {
         freecam = true;
         camPos = mc.field_1724.method_33571();
         vel = class_243.field_1353;
         camLevel = mc.field_1687;
         yaw = mc.field_1724.method_36454();
         pitch = mc.field_1724.method_36455();
         lastFrame = System.nanoTime();
         heldKeys = mc.field_1724.field_3913 != null ? mc.field_1724.field_3913.field_54155 : class_10185.field_54098;
         heldMove = mc.field_1724.field_3913 != null ? mc.field_1724.field_3913.method_3128() : class_241.field_1340;
      } else if (!wantCam && freecam) {
         freecam = false;
         if (Modules.FREECAM.isEnabled()) {
            Modules.FREECAM.toggle();
         }
      }

      boolean wantLook = inGame && Modules.FREELOOK.isEnabled() && !freecam;
      if (!freelook || inGame && !freecam) {
         if (wantLook && (!freelook || lookExiting)) {
            if (!freelook) {
               distance = targetDistance = Math.max(1.0F, Math.min(Math.max(4.0F, Settings.freelookMaxDist), Settings.freelookStartDist));
               lastZoomFrame = 0L;
               tYaw = lYaw = yaw = mc.field_1724.method_36454();
               tPitch = lPitch = pitch = mc.field_1724.method_36455();
               savedType = mc.field_1690.method_31044();
               boolean fp = savedType.method_31034();
               if (fp) {
                  mc.field_1690.method_31043(class_5498.field_26665);
               }

               shownDist = fp ? 0.0F : 4.0F;
               pivot = null;
            } else {
               tYaw = lYaw = yaw;
               tPitch = lPitch = pitch;
            }

            fromYaw = yaw;
            fromPitch = pitch;
            fromDist = shownDist;
            lookT = Settings.freelookSmooth ? 0.0F : 1.0F;
            freelook = true;
            lookExiting = false;
         } else if (!wantLook && freelook && !lookExiting) {
            if (Settings.freelookSmooth) {
               lookExiting = true;
               fromYaw = yaw;
               fromPitch = pitch;
               fromDist = shownDist;
               lookT = 0.0F;
            } else {
               endLook(mc);
            }
         }
      } else {
         endLook(mc);
      }

      boolean detached = freecam || freelook;
      if (detached != cullingOff && mc.field_1769 != null) {
         cullingOff = detached;
         mc.field_1730 = !detached;
         mc.field_1769.method_3292();
      }
   }

   public static boolean turn(double dx, double dy) {
      if (freecam) {
         yaw += (float)dx * 0.15F;
         pitch = Math.max(-90.0F, Math.min(90.0F, pitch + (float)dy * 0.15F));
         return true;
      } else if (freelook && !lookExiting) {
         float sens = Settings.freelookSensitivity;
         tYaw += (float)dx * 0.15F * sens;
         tPitch = Math.max(-90.0F, Math.min(90.0F, tPitch + (float)dy * 0.15F * sens));
         return true;
      } else {
         return false;
      }
   }

   private static void endLook(class_310 mc) {
      freelook = false;
      lookExiting = false;
      lookT = 1.0F;
      pivot = null;
      if (savedType != null && mc.field_1690.method_31044() != savedType) {
         mc.field_1690.method_31043(savedType);
      }

      savedType = null;
   }

   private static float ease(float t) {
      t = class_3532.method_15363(t, 0.0F, 1.0F);
      return t * t * t * (t * (t * 6.0F - 15.0F) + 10.0F);
   }

   private static float easeOut(float t) {
      float u = 1.0F - class_3532.method_15363(t, 0.0F, 1.0F);
      return 1.0F - u * u * u * u;
   }

   private static float easeIn(float t) {
      t = class_3532.method_15363(t, 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t) * (0.4F + 0.6F * t);
   }

   public static void frame(float partialTick) {
      long now = System.nanoTime();
      lookDt = lastLookFrame == 0L ? 0.0F : Math.min(0.1F, (float)(now - lastLookFrame) / 1.0E9F);
      lastLookFrame = now;
      if (freelook) {
         class_310 mc = class_310.method_1551();
         if (mc.field_1724 != null) {
            float live = Settings.freelookZoom ? zoomDistance() : 4.0F;
            if (Settings.freelookSmooth) {
               float sm = 1.0F - (float)Math.exp(-lookDt * 30.0F);
               lYaw = lYaw + (tYaw - lYaw) * sm;
               lPitch = class_3532.method_15363(lPitch + (tPitch - lPitch) * sm, -90.0F, 90.0F);
            } else {
               lYaw = tYaw;
               lPitch = tPitch;
            }

            if (lookExiting) {
               lookT = Math.min(1.0F, lookT + lookDt / 0.45F);
               float e = ease(lookT);
               float pYaw = mc.field_1724.method_5705(partialTick);
               float pPitch = mc.field_1724.method_5695(partialTick);
               float home = savedType != null && savedType.method_31034() ? 0.0F : 4.0F;
               yaw = fromYaw + class_3532.method_15393(pYaw - fromYaw) * e;
               pitch = fromPitch + (pPitch - fromPitch) * e;
               shownDist = fromDist + (home - fromDist) * (home < fromDist ? easeIn(lookT) : e);
               if (lookT >= 1.0F) {
                  endLook(mc);
               }
            } else if (lookT < 1.0F) {
               lookT = Math.min(1.0F, lookT + lookDt / 0.5F);
               float e = ease(lookT);
               yaw = fromYaw + class_3532.method_15393(lYaw - fromYaw) * e;
               pitch = fromPitch + (lPitch - fromPitch) * e;
               shownDist = fromDist + (live - fromDist) * (fromDist < live ? easeOut(lookT) : e);
            } else {
               yaw = lYaw;
               pitch = lPitch;
               shownDist = live;
            }
         }
      }
   }

   public static float freelookZoom(float maxZoom) {
      return maxZoom / 4.0F * shownDist;
   }

   public static boolean hideSelf() {
      return freelook && shownDist < 0.36F;
   }

   public static class_243 followOffset(class_310 mc, float partialTick) {
      if (freelook && !freecam && mc.field_1724 != null && Settings.freelookFollow) {
         class_243 eye = mc.field_1724.method_5836(partialTick);
         if (pivot == null || pivot.method_1025(eye) > 64.0) {
            pivot = eye;
         }

         pivot = pivot.method_1019(eye.method_1020(pivot).method_1021(1.0F - (float)Math.exp(-lookDt * 7.0F)));
         class_243 off = pivot.method_1020(eye);
         if (off.method_1033() > 2.5) {
            off = off.method_1029().method_1021(2.5);
         }

         float w = lookExiting ? 1.0F - ease(lookT) : (lookT < 1.0F ? ease(lookT) : 1.0F);
         return off.method_1021(w);
      } else {
         pivot = null;
         return class_243.field_1353;
      }
   }

   public static class_243 freecamPosition(class_310 mc) {
      long now = System.nanoTime();
      float dt = Math.min(0.1F, (float)(now - lastFrame) / 1.0E9F);
      lastFrame = now;
      if (mc.field_1755 == null) {
         double f = (mc.field_1690.field_1894.method_1434() ? 1 : 0) - (mc.field_1690.field_1881.method_1434() ? 1 : 0);
         double s = (mc.field_1690.field_1913.method_1434() ? 1 : 0) - (mc.field_1690.field_1849.method_1434() ? 1 : 0);
         double u = (mc.field_1690.field_1903.method_1434() ? 1 : 0) - (mc.field_1690.field_1832.method_1434() ? 1 : 0);
         double a = Math.toRadians(yaw);
         double fx = -Math.sin(a);
         double fz = Math.cos(a);
         double lz = -fx;
         class_243 dir = new class_243(fx * f + fz * s, u, fz * f + lz * s);
         if (dir.method_1027() > 1.0) {
            dir = dir.method_1029();
         }

         double speed = 10.0 * Settings.freecamSpeed * (mc.field_1690.field_1867.method_1434() ? 2 : 1);
         class_243 target = dir.method_1021(speed);
         float k = Settings.freecamSmooth ? 1.0F - (float)Math.exp(-dt * 8.0F) : 1.0F;
         vel = vel.method_1019(target.method_1020(vel).method_1021(k));
      } else {
         vel = class_243.field_1353;
      }

      camPos = camPos.method_1019(vel.method_1021(dt));
      return camPos;
   }

   private CameraState() {
   }
}
