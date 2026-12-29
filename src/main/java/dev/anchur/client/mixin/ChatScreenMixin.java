package dev.anchur.client.mixin;

import dev.anchur.client.render.ViewModel;
import net.minecraft.class_11909;
import net.minecraft.class_408;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_408.class})
public class ChatScreenMixin {
   @Inject(
      method = {"method_25401"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void anchurclient$scrollHand(double x, double y, double sx, double sy, CallbackInfoReturnable<Boolean> cir) {
      if (ViewModel.scroll(sy)) {
         cir.setReturnValue(true);
      }
   }

   @Inject(
      method = {"method_25402"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void anchurclient$clickHand(class_11909 event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
      if (ViewModel.grabbing()) {
         cir.setReturnValue(true);
      }
   }
}
