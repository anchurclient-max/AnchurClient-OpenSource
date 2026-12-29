package dev.anchur.client.mixin;

import dev.anchur.client.render.WorldOverlay;
import net.minecraft.class_1297;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_310.class})
public class GlowMixin {
   @Inject(
      method = {"method_27022"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void anchurclient$espGlow(class_1297 entity, CallbackInfoReturnable<Boolean> cir) {
      if (WorldOverlay.glowColor(entity) != 0) {
         cir.setReturnValue(true);
      }
   }
}
