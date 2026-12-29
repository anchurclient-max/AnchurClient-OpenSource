package dev.anchur.client.mixin;

import dev.anchur.client.protect.NameProtect;
import net.minecraft.class_266;
import net.minecraft.class_269;
import net.minecraft.class_332;
import net.minecraft.class_355;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_355.class})
public class PlayerTabOverlayMixin {
   @Inject(
      method = {"method_1919"},
      at = {@At("HEAD")}
   )
   private void anchurclient$tabStart(class_332 g, int width, class_269 sb, class_266 obj, CallbackInfo ci) {
      NameProtect.inTab = true;
   }

   @Inject(
      method = {"method_1919"},
      at = {@At("RETURN")}
   )
   private void anchurclient$tabEnd(class_332 g, int width, class_269 sb, class_266 obj, CallbackInfo ci) {
      NameProtect.inTab = false;
   }
}
