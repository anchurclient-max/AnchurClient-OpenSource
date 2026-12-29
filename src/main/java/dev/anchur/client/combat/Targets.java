package dev.anchur.client.combat;

import java.util.Random;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1531;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_746;
import net.minecraft.class_2828.class_2831;

public final class Targets {
   static final Random RNG = new Random();
   private static long lastTurn = System.nanoTime();

   private Targets() {
   }

   public static boolean valid(class_1297 e, boolean players, boolean mobs) {
      class_310 mc = class_310.method_1551();
      if (!(e instanceof class_1309 l && e != mc.field_1724 && l.method_5805() && !l.method_29504() && !(e instanceof class_1531))) {
         return false;
      } else {
         return !(e instanceof class_1657 p) ? mobs : players && !p.method_7325() && !p.method_68878();
      }
   }

   public static double reach(class_1297 e) {
      class_310 mc = class_310.method_1551();
      class_243 eye = mc.field_1724.method_33571();
      class_238 b = e.method_5829();
      class_243 c = new class_243(
         class_3532.method_15350(eye.field_1352, b.field_1323, b.field_1320),
         class_3532.method_15350(eye.field_1351, b.field_1322, b.field_1325),
         class_3532.method_15350(eye.field_1350, b.field_1321, b.field_1324)
      );
      return eye.method_1022(c);
   }

   public static class_1309 closest(double range, boolean players, boolean mobs, boolean throughWalls, float fov) {
      class_310 mc = class_310.method_1551();
      class_1309 best = null;
      double bestScore = Double.MAX_VALUE;

      for (class_1297 e : mc.field_1687.method_18112()) {
         if (valid(e, players, mobs)) {
            double d = reach(e);
            if (!(d > range) && (throughWalls || mc.field_1724.method_6057(e))) {
               float off = angleTo(e);
               if (!(off > fov / 2.0F)) {
                  double score = d + off * 0.02;
                  if (score < bestScore) {
                     bestScore = score;
                     best = (class_1309)e;
                  }
               }
            }
         }
      }

      return best;
   }

   public static float[] rotationTo(class_1297 e) {
      class_310 mc = class_310.method_1551();
      class_243 eye = mc.field_1724.method_33571();
      class_238 b = e.method_5829();
      class_243 aim = new class_243(
         class_3532.method_15350(eye.field_1352, b.field_1323 + 0.1, b.field_1320 - 0.1),
         class_3532.method_15350(eye.field_1351, b.field_1322 + 0.2, b.field_1325 - 0.15),
         class_3532.method_15350(eye.field_1350, b.field_1321 + 0.1, b.field_1324 - 0.1)
      );
      return rotationTo(aim);
   }

   public static float[] rotationTo(class_243 point) {
      class_243 d = point.method_1020(class_310.method_1551().field_1724.method_33571());
      float yaw = (float)(Math.toDegrees(Math.atan2(d.field_1350, d.field_1352)) - 90.0);
      float pitch = (float)(-Math.toDegrees(Math.atan2(d.field_1351, Math.sqrt(d.field_1352 * d.field_1352 + d.field_1350 * d.field_1350))));
      return new float[]{yaw, class_3532.method_15363(pitch, -90.0F, 90.0F)};
   }

   public static float angleTo(class_1297 e) {
      class_310 mc = class_310.method_1551();
      float[] r = rotationTo(e);
      float dy = class_3532.method_15393(r[0] - mc.field_1724.method_36454());
      float dp = r[1] - mc.field_1724.method_36455();
      return (float)Math.sqrt(dy * dy + dp * dp);
   }

   public static long clickDelay(float minCps, float maxCps) {
      float lo = Math.min(minCps, maxCps);
      float hi = Math.max(minCps, maxCps);
      float cps = lo + RNG.nextFloat() * (hi - lo);
      return Math.round(1000.0 / Math.max(1.0F, cps));
   }

   static boolean isWeapon(class_1799 s) {
      return s.method_31573(class_3489.field_42611) || s.method_31573(class_3489.field_42612);
   }

   static float lerpAngle(float from, float to, float t) {
      return from + class_3532.method_15393(to - from) * t;
   }

   static void turnTowards(class_1297 t, float strength) {
      class_310 mc = class_310.method_1551();
      long now = System.nanoTime();
      float dt = Math.min(0.05F, (float)(now - lastTurn) / 1.0E9F);
      lastTurn = now;
      float k = 1.0F - (float)Math.exp(-dt * 60.0F * strength);
      float[] r = rotationTo(t);
      mc.field_1724.method_36456(lerpAngle(mc.field_1724.method_36454(), r[0], k));
      mc.field_1724.method_36457(class_3532.method_15363(mc.field_1724.method_36455() + (r[1] - mc.field_1724.method_36455()) * k, -90.0F, 90.0F));
   }

   static void lookSilently(class_243 point) {
      class_310 mc = class_310.method_1551();
      float[] r = rotationTo(point);
      class_746 p = mc.field_1724;
      p.field_3944.method_52787(new class_2831(r[0], r[1], p.method_24828(), p.field_5976));
   }
}
