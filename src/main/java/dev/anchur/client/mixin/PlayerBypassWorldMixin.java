package dev.anchur.client.mixin;

import dev.anchur.client.playerbypass.PlayerBypassModule;
import net.minecraft.class_310;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_310.class})
public class PlayerBypassWorldMixin {
   @Inject(
      method = {"method_18097(Lnet/minecraft/class_638;Z)V"},
      at = {@At("TAIL")}
   )
   private void anchurclient$playerBypassWorld(class_638 var1, boolean var2, CallbackInfo var3) {
      PlayerBypassModule.worldChanged(var1);
   }
}
