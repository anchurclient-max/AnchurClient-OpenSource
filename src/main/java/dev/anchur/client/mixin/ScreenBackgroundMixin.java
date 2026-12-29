package dev.anchur.client.mixin;

import dev.anchur.client.ui.title.TitleBackground;
import dev.anchur.client.ui.title.TitleMenu;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_500;
import net.minecraft.class_526;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_437.class})
public abstract class ScreenBackgroundMixin {
   private boolean anchur$contours() {
      return !TitleMenu.enabled() ? false : (Object)this instanceof class_526 || (Object)this instanceof class_500;
   }

   @Inject(
      method = {"method_57728"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void anchur$panorama(class_332 g, float partial, CallbackInfo ci) {
      if (this.anchur$contours()) {
         class_437 self = (class_437)(Object)this;
         TitleBackground.render(g, self.field_22789, self.field_22790);
         g.method_71048();
         ci.cancel();
      }
   }

   @Inject(
      method = {"method_57734"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void anchur$noBlur(class_332 g, CallbackInfo ci) {
      if (this.anchur$contours()) {
         ci.cancel();
      }
   }
}
