package dev.anchur.client.mixin;

import dev.anchur.client.config.Settings;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_310.class})
public class WindowTitleMixin {
   @Inject(
      method = {"method_24287"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void anchurclient$title(CallbackInfoReturnable<String> cir) {
      String t = Settings.windowTitle == null ? "" : Settings.windowTitle.trim();
      if (!t.isEmpty()) {
         String vanilla = (String)cir.getReturnValue();
         int dash = vanilla.indexOf(" - ");
         cir.setReturnValue(Settings.windowTitleMode == 1 && dash >= 0 ? t + vanilla.substring(dash) : t);
      }
   }
}
