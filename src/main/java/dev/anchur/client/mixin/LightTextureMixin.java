package dev.anchur.client.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import dev.anchur.client.module.Modules;
import net.minecraft.class_765;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_765.class})
public class LightTextureMixin {
   @Shadow
   @Final
   private GpuTexture field_57927;

   @Inject(
      method = {"method_3313"},
      at = {@At("RETURN")}
   )
   private void anchurclient$fullbright(float partialTick, CallbackInfo ci) {
      if (Modules.FULLBRIGHT.isEnabled()) {
         RenderSystem.getDevice().createCommandEncoder().clearColorTexture(this.field_57927, -1);
      }
   }
}
