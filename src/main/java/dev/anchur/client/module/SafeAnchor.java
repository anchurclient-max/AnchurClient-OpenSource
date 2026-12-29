package dev.anchur.client.module;

import dev.anchur.client.config.Settings;
import net.minecraft.class_1268;
import net.minecraft.class_1661;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_4969;
import net.minecraft.class_638;
import net.minecraft.class_239.class_240;

public final class SafeAnchor {
   private static int cooldown;
   private static class_2338 anchor;
   private static class_2338 cover;
   private static boolean coverPlaced;

   public static void tick(class_310 mc) {
      if (!Modules.SAFE_ANCHOR.isEnabled()) {
         reset();
      } else if (mc.field_1724 == null || mc.field_1687 == null || mc.field_1761 == null || mc.field_1755 != null) {
         reset();
      } else if (!mc.field_1724.method_5805() || mc.field_1724.method_7325() || mc.field_1724.method_6115()) {
         reset();
      } else if (!mc.field_1690.field_1904.method_1434()) {
         reset();
      } else if (!Modules.ANCHOR_MACRO.isEnabled()) {
         if (cooldown > 0) {
            cooldown--;
         } else {
            class_3965 hit = target(mc);
            if (hit == null) {
               reset();
            } else {
               class_638 level = mc.field_1687;
               class_2338 current = hit.method_17777();
               if (!current.equals(anchor)) {
                  anchor = current.method_10062();
                  cover = null;
                  coverPlaced = false;
               }

               double dx = mc.field_1724.method_23317() - (anchor.method_10263() + 0.5);
               double dz = mc.field_1724.method_23321() - (anchor.method_10260() + 0.5);
               class_2350 front = Math.abs(dx) >= Math.abs(dz)
                  ? (dx >= 0.0 ? class_2350.field_11034 : class_2350.field_11039)
                  : (dz >= 0.0 ? class_2350.field_11035 : class_2350.field_11043);
               cover = anchor.method_10093(front);
               class_2680 coverState = level.method_8320(cover);
               boolean coverSolid = coverState.method_26234(level, cover);
               if (!coverSolid && !coverPlaced) {
                  class_1661 inv = mc.field_1724.method_31548();
                  int glow = findSlot(inv, true);
                  class_2680 anchorState = level.method_8320(anchor);
                  boolean uncharged = (Integer)anchorState.method_11654(class_4969.field_23153) == 0;
                  if (glow >= 0 && (!uncharged || hotbarGlowstoneCount(inv) > 1)) {
                     if (!coverState.method_45474()) {
                        coverPlaced = true;
                     } else {
                        class_3965 placeHit = placeHit(mc, cover);
                        if (placeHit != null) {
                           int prev = inv.method_67532();
                           inv.method_61496(glow);
                           if (mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, placeHit).method_23665()) {
                              mc.field_1724.method_6104(class_1268.field_5808);
                              coverPlaced = true;
                              cooldown = Settings.safeAnchorDelay;
                           }

                           inv.method_61496(prev);
                           return;
                        }

                        coverPlaced = true;
                     }
                  } else {
                     coverPlaced = true;
                  }
               }

               class_2680 state = level.method_8320(anchor);
               boolean charging = (Integer)state.method_11654(class_4969.field_23153) < Settings.safeAnchorCharges;
               class_1661 inv = mc.field_1724.method_31548();
               int slot = findSlot(inv, charging);
               class_1268 hand = class_1268.field_5808;
               if (slot < 0) {
                  if (!charging) {
                     return;
                  }

                  if (!mc.field_1724.method_6079().method_31574(class_1802.field_8801)) {
                     return;
                  }

                  hand = class_1268.field_5810;
                  slot = inv.method_67532();
               }

               int prev = inv.method_67532();
               inv.method_61496(slot);
               if (mc.field_1761.method_2896(mc.field_1724, hand, hit).method_23665()) {
                  mc.field_1724.method_6104(hand);
               }

               inv.method_61496(prev);
               cooldown = Settings.safeAnchorDelay;
            }
         }
      }
   }

   private static class_3965 target(class_310 mc) {
      return mc.field_1765 instanceof class_3965 bh
            && bh.method_17783() == class_240.field_1332
            && mc.field_1687.method_8320(bh.method_17777()).method_27852(class_2246.field_23152)
         ? bh
         : null;
   }

   private static int findSlot(class_1661 inv, boolean glowstone) {
      int fallback = -1;

      for (int s = 0; s < 9; s++) {
         class_1799 stack = inv.method_5438(s);
         boolean isGlow = stack.method_31574(class_1802.field_8801);
         if (glowstone && isGlow) {
            return s;
         }

         if (!glowstone && stack.method_31574(class_1802.field_8288)) {
            return s;
         }

         if (!glowstone && !isGlow && fallback < 0) {
            fallback = s;
         }
      }

      return fallback;
   }

   private static int hotbarGlowstoneCount(class_1661 inv) {
      int c = 0;

      for (int s = 0; s < 9; s++) {
         class_1799 st = inv.method_5438(s);
         if (st.method_31574(class_1802.field_8801)) {
            c += st.method_7947();
         }
      }

      return c;
   }

   private static class_3965 placeHit(class_310 mc, class_2338 pos) {
      for (class_2350 f : class_2350.values()) {
         class_2338 support = pos.method_10093(f.method_10153());
         class_2680 s = mc.field_1687.method_8320(support);
         if (s.method_26234(mc.field_1687, support) && !s.method_31709()) {
            class_243 point = class_243.method_24953(support).method_1031(f.method_10148() * 0.499, f.method_10164() * 0.499, f.method_10165() * 0.499);
            double reach = mc.field_1724.method_55754();
            if (!(mc.field_1724.method_33571().method_1025(point) > reach * reach)) {
               return new class_3965(point, f, support, false);
            }
         }
      }

      return null;
   }

   private static void reset() {
      cooldown = 0;
      anchor = null;
      cover = null;
      coverPlaced = false;
   }

   private SafeAnchor() {
   }
}
