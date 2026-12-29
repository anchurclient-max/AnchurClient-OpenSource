package dev.anchur.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.anchur.client.module.SemiInstaBreak;
import net.minecraft.class_1657;
import net.minecraft.class_2680;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({class_1657.class})
public class PlayerMineSpeedMixin {
   @ModifyReturnValue(
      method = {"method_7351"},
      at = {@At("RETURN")}
   )
   private float anchurclient$mineSpeed(float speed, class_2680 state) {
      return SemiInstaBreak.speed((class_1657)(Object)this, state, speed);
   }
}
