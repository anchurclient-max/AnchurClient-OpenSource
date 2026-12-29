package dev.anchur.client.mixin;

import dev.anchur.client.imgui.AnchurImGui;
import net.minecraft.class_10219;
import net.minecraft.class_1041;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_1041.class})
public class WindowMixin {
   @Inject(
      method = {"method_15998"},
      at = {@At("HEAD")}
   )
   private void anchurclient$renderImGui(class_10219 capture, CallbackInfo ci) {
      AnchurImGui.renderFrame();
   }
}
