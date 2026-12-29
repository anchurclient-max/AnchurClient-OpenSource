package dev.anchur.client.module;

import dev.anchur.client.camera.CameraState;
import dev.anchur.client.config.Settings;
import dev.anchur.client.mixin.MinecraftAccessor;
import net.minecraft.class_1268;
import net.minecraft.class_1511;
import net.minecraft.class_1661;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_638;
import net.minecraft.class_640;
import net.minecraft.class_746;
import net.minecraft.class_239.class_240;

public final class AutoCrystal {
   private static int placeTimer;
   private static int breakTimer;
   private static class_638 world;
   private static boolean holding;
   private static int hitId = -1;
   private static long hitUntil;
   private static long placedUntil;
   private static class_2338 placed;

   public static void beforeKeys(class_310 mc) {
      class_746 player = mc.field_1724;
      if (Modules.AUTO_CRYSTAL.isEnabled()
         && player != null
         && mc.field_1687 != null
         && mc.field_1761 != null
         && mc.field_1755 == null
         && !CameraState.freecam
         && !player.method_7325()
         && player.method_5805()
         && !player.method_6115()
         && !player.method_3144()
         && !mc.field_1761.method_2923()
         && mc.field_1690.field_1904.method_1434()) {
         if (world != mc.field_1687) {
            reset();
            world = mc.field_1687;
         }

         if (!holding) {
            holding = true;
            breakTimer = 100;
            placeTimer = 100;
         } else {
            placeTimer++;
            breakTimer++;
         }

         if (mc.field_1765 instanceof class_3966 eh && eh.method_17782() instanceof class_1511 crystal) {
            if (!crystal.method_5805()
               || !isBase(mc.field_1687.method_8320(crystal.method_24515().method_10074()))
               || !withinRange(player, crystal.method_5829())) {
               return;
            }

            claim(mc);
            long now = System.currentTimeMillis();
            if (breakTimer <= Settings.autoCrystalBreakDelay || crystal.method_5628() == hitId && now < hitUntil) {
               return;
            }

            breakTimer = 0;
            hitId = crystal.method_5628();
            hitUntil = now + answerTime(player);
            placed = null;
            mc.field_1761.method_2918(player, crystal);
            player.method_6104(class_1268.field_5808);
            if (crystal.method_5805()) {
               return;
            }
         }

         if (mc.field_1765 instanceof class_3965 hit && hit.method_17783() == class_240.field_1332) {
            class_2338 base = hit.method_17777();
            if (isBase(mc.field_1687.method_8320(base)) && withinRange(player, new class_238(base))) {
               if (crystalHand(player, false) != null) {
                  claim(mc);
                  long nowx = System.currentTimeMillis();
                  if (placeTimer > Settings.autoCrystalPlaceDelay && (!base.equals(placed) || nowx >= placedUntil) && canPlace(mc.field_1687, base)) {
                     class_1268 hand = crystalHand(player, true);
                     placeTimer = 0;
                     placed = base.method_10062();
                     placedUntil = nowx + answerTime(player);
                     if (mc.field_1761.method_2896(player, hand, hit).method_23665()) {
                        player.method_6104(hand);
                     }
                  }
               }
            }
         }
      } else {
         reset();
      }
   }

   private static void claim(class_310 mc) {
      while (mc.field_1690.field_1904.method_1436()) {
      }

      ((MinecraftAccessor)mc).setRightClickDelay(2);
   }

   static long answerTime(class_746 player) {
      class_640 info = player.field_3944.method_2871(player.method_5667());
      int ping = info == null ? 0 : info.method_2959();
      return Math.max(150, Math.min(600, ping + 100));
   }

   static boolean isBase(class_2680 state) {
      return state.method_27852(class_2246.field_10540) || state.method_27852(class_2246.field_9987);
   }

   private static boolean withinRange(class_746 player, class_238 box) {
      class_243 eye = player.method_33571();
      double range = Settings.autoCrystalRange;
      double cx = Math.max(box.field_1323, Math.min(eye.field_1352, box.field_1320));
      double cy = Math.max(box.field_1322, Math.min(eye.field_1351, box.field_1325));
      double cz = Math.max(box.field_1321, Math.min(eye.field_1350, box.field_1324));
      return eye.method_1028(cx, cy, cz) <= range * range;
   }

   private static class_1268 crystalHand(class_746 player, boolean select) {
      if (player.method_6079().method_31574(class_1802.field_8301)) {
         return class_1268.field_5810;
      } else if (player.method_6047().method_31574(class_1802.field_8301)) {
         return class_1268.field_5808;
      } else if (!Settings.autoCrystalAutoSwitch) {
         return null;
      } else {
         class_1661 inv = player.method_31548();

         for (int s = 0; s < 9; s++) {
            if (inv.method_5438(s).method_31574(class_1802.field_8301)) {
               if (select) {
                  inv.method_61496(s);
               }

               return class_1268.field_5808;
            }
         }

         return null;
      }
   }

   private static boolean canPlace(class_638 level, class_2338 pos) {
      class_2338 above = pos.method_10084();
      if (!level.method_22347(above)) {
         return false;
      } else {
         class_238 box = new class_238(
            above.method_10263(), above.method_10264(), above.method_10260(), above.method_10263() + 1, above.method_10264() + 2, above.method_10260() + 1
         );
         return level.method_8335(null, box).isEmpty();
      }
   }

   private static void reset() {
      breakTimer = 0;
      placeTimer = 0;
      holding = false;
      world = null;
      placed = null;
      hitId = -1;
   }

   private AutoCrystal() {
   }
}
