package dev.anchur.client.mixin;

import dev.anchur.client.ui.title.TitleMenu;
import net.minecraft.class_332;
import net.minecraft.class_4264;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_4264.class})
public abstract class AbstractButtonMixin {
   @Inject(
      method = {"method_48579"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void anchur$style(class_332 g, int mouseX, int mouseY, float partial, CallbackInfo ci) {
      class_4264 self = (class_4264)(Object)this;
      if (TitleMenu.styled(self)) {
         TitleMenu.queue(self);
         ci.cancel();
      }
   }
}
