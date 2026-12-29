package dev.anchur.client.mixin;

import dev.anchur.client.ui.title.TitleMenu;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(
   targets = {"meteordevelopment/meteorclient/utils/player/TitleScreenCredits"},
   remap = false
)
public abstract class MeteorCreditsMixin {
   @Inject(
      method = {"render"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private static void anchur$hide(class_332 g, CallbackInfo ci) {
      if (TitleMenu.enabled()) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"onClicked"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private static void anchur$noClick(double x, double y, CallbackInfoReturnable<Boolean> cir) {
      if (TitleMenu.enabled()) {
         cir.setReturnValue(false);
      }
   }
}
