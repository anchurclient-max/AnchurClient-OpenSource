package dev.anchur.client.mixin.fx;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.anchur.client.combat.CrystalView;
import net.minecraft.class_10014;
import net.minecraft.class_11659;
import net.minecraft.class_12075;
import net.minecraft.class_1511;
import net.minecraft.class_4587;
import net.minecraft.class_892;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_892.class})
public class CrystalViewMixin {
   @Inject(
      method = {"method_62417(Lnet/minecraft/class_1511;Lnet/minecraft/class_10014;F)V"},
      at = {@At("RETURN")}
   )
   private void anchur$spin(class_1511 crystal, class_10014 state, float pt, CallbackInfo ci) {
      CrystalView v = CrystalView.on();
      if (v != null) {
         state.field_53328 = state.field_53328 * v.spin.get();
      }
   }

   @Inject(
      method = {"method_3908(Lnet/minecraft/class_10014;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V"},
      at = {@At("HEAD")}
   )
   private void anchur$push(class_10014 state, class_4587 pose, class_11659 nodes, class_12075 camera, CallbackInfo ci) {
      pose.method_22903();
      CrystalView v = CrystalView.on();
      if (v != null) {
         pose.method_46416(0.0F, v.yOffset.get(), 0.0F);
         float s = v.size.get();
         pose.method_22905(s, s, s);
      }
   }

   @Inject(
      method = {"method_3908(Lnet/minecraft/class_10014;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V"},
      at = {@At("RETURN")}
   )
   private void anchur$pop(class_10014 state, class_4587 pose, class_11659 nodes, class_12075 camera, CallbackInfo ci) {
      pose.method_22909();
   }

   @WrapOperation(
      method = {"method_3908(Lnet/minecraft/class_10014;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_892;method_23155(F)F"
      )}
   )
   private float anchur$bounce(float age, Operation<Float> op) {
      float y = (Float)op.call(new Object[]{age});
      CrystalView v = CrystalView.on();
      return v == null ? y : (y + 1.4F) * v.bounce.get() - 1.4F;
   }
}
