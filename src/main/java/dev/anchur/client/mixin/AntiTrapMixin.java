package dev.anchur.client.mixin;

import dev.anchur.client.camera.CameraState;
import dev.anchur.client.module.Modules;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_310;
import net.minecraft.class_4604;
import net.minecraft.class_898;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_898.class})
public abstract class AntiTrapMixin {
   @Inject(
      method = {"method_3950"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private <E extends class_1297> void anchurclient$antiTrap(E entity, class_4604 frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
      if (entity == class_310.method_1551().field_1724 && CameraState.hideSelf()) {
         cir.setReturnValue(false);
      } else if (Modules.ANTI_TRAP.isEnabled()) {
         class_1299<?> type = entity.method_5864();
         if (type == class_1299.field_6126 || type == class_1299.field_6131) {
            cir.setReturnValue(false);
         }
      }
   }
}
