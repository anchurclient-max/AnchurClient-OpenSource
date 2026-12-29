package dev.anchur.client.hud;

import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_640;

public final class Stats {
   private static long lastTimePacket = -1L;
   private static float tps = 20.0F;
   private static class_243 lastPos;
   private static float bps;
   private static Object lastLevel;

   public static void onTimePacket() {
      long now = System.nanoTime();
      if (lastTimePacket > 0L) {
         float secs = (float)(now - lastTimePacket) / 1.0E9F;
         if (secs > 0.05F) {
            float measured = Math.max(0.0F, Math.min(20.0F, 20.0F / secs));
            tps = tps + (measured - tps) * 0.35F;
         }
      }

      lastTimePacket = now;
   }

   public static void tick(class_310 mc) {
      if (mc.field_1687 != lastLevel) {
         lastLevel = mc.field_1687;
         lastTimePacket = -1L;
         tps = 20.0F;
         lastPos = null;
      }

      if (mc.field_1724 == null) {
         lastPos = null;
         bps = 0.0F;
      } else {
         class_243 p = mc.field_1724.method_73189();
         if (lastPos != null) {
            double dx = p.field_1352 - lastPos.field_1352;
            double dz = p.field_1350 - lastPos.field_1350;
            float speed = (float)Math.sqrt(dx * dx + dz * dz) * 20.0F;
            bps = bps + (speed - bps) * 0.5F;
            if (bps < 0.05F) {
               bps = 0.0F;
            }
         }

         lastPos = p;
      }
   }

   public static float tps() {
      if (lastTimePacket > 0L) {
         float since = (float)(System.nanoTime() - lastTimePacket) / 1.0E9F;
         if (since > 1.5F) {
            return Math.min(tps, 20.0F / since);
         }
      }

      return tps;
   }

   public static float bps() {
      return bps;
   }

   public static int ping(class_310 mc) {
      if (mc.method_1562() != null && mc.field_1724 != null) {
         class_640 pi = mc.method_1562().method_2871(mc.field_1724.method_5667());
         return pi == null ? 0 : pi.method_2959();
      } else {
         return 0;
      }
   }

   private Stats() {
   }
}
