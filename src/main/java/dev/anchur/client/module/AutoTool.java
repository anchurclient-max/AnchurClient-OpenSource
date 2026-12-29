package dev.anchur.client.module;

import dev.anchur.client.config.Settings;
import dev.anchur.client.mixin.InventoryAccessor;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_310;

public final class AutoTool {
   private static int previousSlot = -1;

   public static void onStartMining(class_2338 pos) {
      if (Modules.AUTO_TOOL.isEnabled()) {
         class_310 mc = class_310.method_1551();
         if (mc.field_1724 != null && mc.field_1687 != null) {
            class_2680 state = mc.field_1687.method_8320(pos);
            int best = -1;
            float bestSpeed = 1.0F;

            for (int i = 0; i < 9; i++) {
               class_1799 stack = mc.field_1724.method_31548().method_5438(i);
               float speed = stack.method_7924(state);
               if (speed > bestSpeed) {
                  bestSpeed = speed;
                  best = i;
               }
            }

            InventoryAccessor inv = (InventoryAccessor)mc.field_1724.method_31548();
            if (best >= 0 && best != inv.getSelected()) {
               if (Settings.autoToolSwitchBack) {
                  previousSlot = inv.getSelected();
               }

               inv.setSelected(best);
            }
         }
      }
   }

   public static void onStopMining() {
      if (Settings.autoToolSwitchBack && previousSlot >= 0) {
         class_310 mc = class_310.method_1551();
         if (mc.field_1724 != null) {
            ((InventoryAccessor)mc.field_1724.method_31548()).setSelected(previousSlot);
         }

         previousSlot = -1;
      }
   }

   private AutoTool() {
   }
}
