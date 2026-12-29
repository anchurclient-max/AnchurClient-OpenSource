package dev.anchur.client.mixin;

import dev.anchur.client.camera.CameraState;
import dev.anchur.client.render.WorldOverlay;
import net.minecraft.class_1297;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_1297.class})
public class EntityMixin {
   @Inject(
      method = {"method_5872"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void anchurclient$turn(double dx, double dy, CallbackInfo ci) {
      if ((Object)this == class_310.method_1551().field_1724) {
         if (CameraState.turn(dx, dy)) {
            ci.cancel();
         }
      }
   }

   @Inject(
      method = {"method_22861"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void anchurclient$espColor(CallbackInfoReturnable<Integer> cir) {
      int c = WorldOverlay.glowColor((class_1297)(Object)this);
      if (c != 0) {
         cir.setReturnValue(c & 16777215);
      }
   }
}
