package dev.anchur.client.module;

import dev.anchur.client.config.Settings;
import net.minecraft.class_1268;
import net.minecraft.class_1661;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2680;
import net.minecraft.class_2868;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_4969;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_239.class_240;

public final class AnchorMacro {
   private static int cooldown;
   private static int prevSlot = -1;
   private static int selectedSlot = -1;
   private static class_746 owner;
   private static class_638 world;

   public static void tick(class_310 mc) {
      if (!Modules.ANCHOR_MACRO.isEnabled()) {
         reset(mc);
      } else if (mc.field_1724 == null || mc.field_1687 == null || mc.field_1761 == null || mc.field_1755 != null) {
         reset(mc);
      } else if (!mc.field_1724.method_5805() || mc.field_1724.method_7325() || mc.field_1724.method_6115()) {
         reset(mc);
      } else if (!mc.field_1690.field_1904.method_1434()) {
         restore(mc);
         cooldown = 0;
      } else {
         if (owner != mc.field_1724 || world != mc.field_1687) {
            resetState();
         }

         class_3965 hit = target(mc);
         if (hit == null) {
            restore(mc);
         } else if (cooldown > 0) {
            cooldown--;
         } else {
            class_1661 inv = mc.field_1724.method_31548();
            if (prevSlot >= 0 && inv.method_67532() != selectedSlot) {
               resetState();
            }

            class_2680 state = mc.field_1687.method_8320(hit.method_17777());
            boolean charging = (Integer)state.method_11654(class_4969.field_23153) < Settings.anchorMacroCharges;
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

            selectSlot(mc, slot);
            if (mc.field_1761.method_2896(mc.field_1724, hand, hit).method_23665()) {
               mc.field_1724.method_6104(hand);
            }

            cooldown = Settings.anchorMacroDelay;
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

   private static void selectSlot(class_310 mc, int slot) {
      if (prevSlot < 0) {
         prevSlot = mc.field_1724.method_31548().method_67532();
         owner = mc.field_1724;
         world = mc.field_1687;
      }

      selectedSlot = slot;
      mc.field_1724.method_31548().method_61496(slot);
   }

   private static void restore(class_310 mc) {
      if (Settings.anchorMacroSwitchBack
         && owner != null
         && mc.field_1724 == owner
         && mc.field_1687 == world
         && prevSlot >= 0
         && owner.method_31548().method_67532() == selectedSlot) {
         owner.method_31548().method_61496(prevSlot);
         owner.field_3944.method_52787(new class_2868(prevSlot));
      }

      resetState();
   }

   private static void resetState() {
      cooldown = 0;
      selectedSlot = -1;
      prevSlot = -1;
      owner = null;
      world = null;
   }

   private static void reset(class_310 mc) {
      if (mc != null && owner != null) {
         restore(mc);
      } else {
         resetState();
      }
   }

   private AnchorMacro() {
   }
}
