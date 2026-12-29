package dev.anchur.client.mixin;

import dev.anchur.client.render.PotatoMode;
import net.minecraft.class_1087;
import net.minecraft.class_2680;
import net.minecraft.class_773;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_773.class})
public abstract class BlockModelShaperMixin {
   @Inject(
      method = {"method_3335"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void anchurclient$hidePlants(class_2680 state, CallbackInfoReturnable<class_1087> cir) {
      class_1087 hidden = PotatoMode.hiddenModel(state, (class_1087)cir.getReturnValue());
      if (hidden != null) {
         cir.setReturnValue(hidden);
      }
   }
}
