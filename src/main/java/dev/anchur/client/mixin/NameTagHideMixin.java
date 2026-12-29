package dev.anchur.client.mixin;

import dev.anchur.client.module.Modules;
import net.minecraft.class_10017;
import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_12075;
import net.minecraft.class_4587;
import net.minecraft.class_897;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_897.class})
public class NameTagHideMixin {
   @Inject(
      method = {"method_3926"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void anchurclient$hideVanillaTag(class_10017 state, class_4587 pose, class_11659 nodes, class_12075 camera, CallbackInfo ci) {
      if (Modules.NAME_TAGS.isEnabled() && state instanceof class_10055) {
         ci.cancel();
      }
   }
}
