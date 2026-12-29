package dev.anchur.client.module;

import dev.anchur.client.config.Settings;
import java.lang.reflect.Field;
import net.minecraft.class_1713;
import net.minecraft.class_1723;
import net.minecraft.class_1735;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_465;
import net.minecraft.class_490;

public final class HoverTotem {
   private static class_1735 lastHovered;
   private static int ticksHovering;

   public static void tick(class_310 mc) {
      if (!Modules.HOVER_TOTEM.isEnabled()) {
         reset();
      } else if (mc.field_1724 != null && mc.field_1761 != null) {
         if (mc.field_1755 instanceof class_490 inv) {
            if (mc.field_1724.method_6079().method_31574(class_1802.field_8288)) {
               reset();
            } else if (!((class_1723)inv.method_17577()).method_34255().method_7960()) {
               reset();
            } else {
               class_1735 slot = getHovered(inv);
               if (slot != null && slot.field_7874 != 45 && slot.method_7677().method_31574(class_1802.field_8288)) {
                  if (lastHovered != slot) {
                     lastHovered = slot;
                     ticksHovering = 0;
                  }

                  if (ticksHovering++ >= Settings.hoverTotemDelay) {
                     mc.field_1761.method_2906(((class_1723)inv.method_17577()).field_7763, slot.field_7874, 40, class_1713.field_7791, mc.field_1724);
                     ticksHovering = 0;
                  }
               } else {
                  reset();
               }
            }
         } else {
            reset();
         }
      } else {
         reset();
      }
   }

   private static class_1735 getHovered(class_465<?> screen) {
      try {
         Field field = class_465.class.getDeclaredField("hoveredSlot");
         field.setAccessible(true);
         return (class_1735)field.get(screen);
      } catch (ReflectiveOperationException var2) {
         return null;
      }
   }

   private static void reset() {
      lastHovered = null;
      ticksHovering = 0;
   }

   private HoverTotem() {
   }
}
