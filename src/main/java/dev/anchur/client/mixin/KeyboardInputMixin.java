package dev.anchur.client.mixin;

import dev.anchur.client.camera.CameraState;
import dev.anchur.client.config.Settings;
import net.minecraft.class_10185;
import net.minecraft.class_241;
import net.minecraft.class_743;
import net.minecraft.class_744;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_743.class})
public abstract class KeyboardInputMixin extends class_744 {
   @Inject(
      method = {"method_3129"},
      at = {@At("TAIL")}
   )
   private void anchurclient$freecam(CallbackInfo ci) {
      if (CameraState.freecam) {
         boolean keep = Settings.freecamKeepMovement;
         this.field_54155 = keep ? CameraState.heldKeys : class_10185.field_54098;
         this.field_55868 = keep ? CameraState.heldMove : class_241.field_1340;
      }
   }
}
