package dev.anchur.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.anchur.client.camera.CameraState;
import dev.anchur.client.camera.Zoom;
import net.minecraft.class_310;
import net.minecraft.class_312;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_312.class})
public class MouseHandlerMixin {
   @Inject(
      method = {"method_1598"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void anchurclient$scroll(long window, double dx, double dy, CallbackInfo ci) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1755 == null && window == mc.method_22683().method_4490()) {
         if (CameraState.usesScroll()) {
            ci.cancel();
         }
      }
   }

   @WrapOperation(
      method = {"method_1606"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_746;method_5872(DD)V"
      )}
   )
   private void anchurclient$zoomMouse(class_746 player, double dx, double dy, Operation<Void> op) {
      double k = Zoom.mouseScale();
      op.call(new Object[]{player, dx * k, dy * k});
   }
}
