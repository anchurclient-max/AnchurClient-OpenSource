package dev.anchur.client.mixin.fx;

import dev.anchur.client.combat.Hitbox;
import net.minecraft.class_1297;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_1297.class})
public class HitboxMixin {
   @Inject(
      method = {"method_5871"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void anchur$bigger(CallbackInfoReturnable<Float> cir) {
      float extra = Hitbox.extra((class_1297)(Object)this);
      if (extra > 0.0F) {
         cir.setReturnValue((Float)cir.getReturnValue() + extra);
      }
   }
}
