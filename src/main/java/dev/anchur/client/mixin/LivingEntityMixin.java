package dev.anchur.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Modules;
import dev.anchur.client.render.SwingAnimation;
import net.minecraft.class_1291;
import net.minecraft.class_1294;
import net.minecraft.class_1309;
import net.minecraft.class_310;
import net.minecraft.class_6880;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({class_1309.class})
public class LivingEntityMixin {
   @ModifyReturnValue(
      method = {"method_6028"},
      at = {@At("RETURN")}
   )
   private int anchurclient$swingSpeed(int ticks) {
      if ((Object)this != class_310.method_1551().field_1724) {
         return ticks;
      } else {
         if (Modules.SWING.isEnabled() && Settings.swingSpeed != 1.0F) {
            ticks = Math.max(1, Math.round(ticks / Settings.swingSpeed));
         }

         return SwingAnimation.swingDuration(ticks);
      }
   }

   @ModifyReturnValue(
      method = {"method_6059"},
      at = {@At("RETURN")}
   )
   private boolean anchurclient$fullbright(boolean has, class_6880<class_1291> effect) {
      return has || Modules.FULLBRIGHT.isEnabled() && (Object)this == class_310.method_1551().field_1724 && effect == class_1294.field_5925;
   }
}
