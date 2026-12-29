package dev.anchur.client.module;

import dev.anchur.client.config.Settings;
import dev.anchur.client.mixin.MinecraftAccessor;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;

public final class FastPlace {
   public static void tick(class_310 mc) {
      if (Modules.FAST_PLACE.isEnabled() && mc.field_1724 != null) {
         MinecraftAccessor acc = (MinecraftAccessor)mc;
         if (acc.getRightClickDelay() > Settings.fastPlaceDelay) {
            class_1799 held = mc.field_1724.method_6047();
            boolean xp = held.method_31574(class_1802.field_8287);
            boolean block = held.method_7909() instanceof class_1747;
            if (xp && Settings.fastPlaceOnlyXp || block && Settings.fastPlaceBlocks || !Settings.fastPlaceOnlyXp && !block) {
               acc.setRightClickDelay(Settings.fastPlaceDelay);
            }
         }
      }
   }

   private FastPlace() {
   }
}
