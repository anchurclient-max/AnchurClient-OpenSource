package dev.anchur.client.module;

import dev.anchur.client.config.Settings;
import net.minecraft.class_1661;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_490;

public final class AutoInvTotem {
   private static boolean lastHadTotem;
   private static int cooldown;
   private static int openedTicks = -1;
   private static boolean openedByUs;

   public static boolean isBusy() {
      return Modules.AUTO_INV_TOTEM.isEnabled() && openedByUs;
   }

   public static void tick(class_310 mc) {
      if (!Modules.AUTO_INV_TOTEM.isEnabled()) {
         reset();
         lastHadTotem = false;
      } else if (mc.field_1724 != null && mc.field_1687 != null) {
         boolean hasTotem = mc.field_1724.method_6079().method_31574(class_1802.field_8288);
         if (cooldown > 0) {
            cooldown--;
         }

         if (openedByUs) {
            if (mc.field_1755 == null) {
               reset();
            } else if (!(mc.field_1755 instanceof class_490)) {
               reset();
            } else {
               openedTicks++;
               if (openedTicks >= Math.max(1, Settings.autoInvTotemDelay)) {
                  if (hasTotem) {
                     mc.field_1724.method_7346();
                     reset();
                  } else {
                     trySwap(mc);
                     if (mc.field_1724.method_6079().method_31574(class_1802.field_8288)) {
                        mc.field_1724.method_7346();
                        reset();
                     } else if (openedTicks > 60) {
                        mc.field_1724.method_7346();
                        reset();
                     }
                  }
               }
            }
         } else {
            if (lastHadTotem && !hasTotem && cooldown == 0 && mc.field_1755 == null && findTotemSlot(mc) >= 0) {
               mc.method_1507(new class_490(mc.field_1724));
               openedByUs = true;
               openedTicks = 0;
            }

            lastHadTotem = hasTotem;
         }
      } else {
         reset();
         lastHadTotem = false;
      }
   }

   private static int findTotemSlot(class_310 mc) {
      class_1661 inv = mc.field_1724.method_31548();

      for (int i = 0; i < inv.method_5439(); i++) {
         class_1799 stack = inv.method_5438(i);
         if (stack.method_31574(class_1802.field_8288)) {
            return i;
         }
      }

      return -1;
   }

   private static void trySwap(class_310 mc) {
      if (mc.field_1761 != null) {
         int syncId = mc.field_1724.field_7498.field_7763;

         for (class_1735 slot : mc.field_1724.field_7498.field_7761) {
            if (slot.method_7677().method_31574(class_1802.field_8288) && slot.field_7874 != 45) {
               mc.field_1761.method_2906(syncId, slot.field_7874, 40, class_1713.field_7791, mc.field_1724);
               cooldown = 5;
               return;
            }
         }
      }
   }

   private static void reset() {
      openedByUs = false;
      openedTicks = -1;
   }

   private AutoInvTotem() {
   }
}
