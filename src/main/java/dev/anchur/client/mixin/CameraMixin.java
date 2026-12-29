package dev.anchur.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.anchur.client.camera.CameraState;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_4184.class})
public abstract class CameraMixin {
   @Shadow
   private boolean field_18719;

   @Shadow
   protected abstract void method_19325(float var1, float var2);

   @Shadow
   protected abstract void method_19322(class_243 var1);

   @Inject(
      method = {"method_19321"},
      at = {@At("HEAD")}
   )
   private void anchurclient$animate(class_1937 level, class_1297 entity, boolean detached, boolean mirror, float pt, CallbackInfo ci) {
      CameraState.frame(pt);
   }

   @WrapOperation(
      method = {"method_19321"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_1297;method_5705(F)F"
      )}
   )
   private float anchurclient$freelookYaw(class_1297 e, float pt, Operation<Float> op) {
      return CameraState.freelook && e == class_310.method_1551().field_1724 ? CameraState.yaw : (Float)op.call(new Object[]{e, pt});
   }

   @WrapOperation(
      method = {"method_19321"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_1297;method_5695(F)F"
      )}
   )
   private float anchurclient$freelookPitch(class_1297 e, float pt, Operation<Float> op) {
      return CameraState.freelook && e == class_310.method_1551().field_1724 ? CameraState.pitch : (Float)op.call(new Object[]{e, pt});
   }

   @Inject(
      method = {"method_19318"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void anchurclient$freelookNoClip(float maxZoom, CallbackInfoReturnable<Float> cir) {
      if (CameraState.freelook) {
         cir.setReturnValue(CameraState.freelookZoom(maxZoom));
      }
   }

   @Inject(
      method = {"method_19321"},
      at = {@At("TAIL")}
   )
   private void anchurclient$freecam(class_1937 level, class_1297 entity, boolean detached, boolean mirror, float pt, CallbackInfo ci) {
      class_310 mc = class_310.method_1551();
      if (CameraState.freelook && !CameraState.freecam) {
         class_243 off = CameraState.followOffset(mc, pt);
         if (off.method_1027() > 1.0E-8) {
            this.method_19322(((class_4184)(Object)this).method_71156().method_1019(off));
         }
      } else if (CameraState.freecam) {
         if (mc.field_1687 != null) {
            this.method_19322(CameraState.freecamPosition(mc));
            this.method_19325(CameraState.yaw, CameraState.pitch);
            this.field_18719 = true;
         }
      }
   }
}
