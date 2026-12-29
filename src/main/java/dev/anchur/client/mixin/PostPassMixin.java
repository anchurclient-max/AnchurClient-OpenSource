package dev.anchur.client.mixin;

import com.mojang.blaze3d.buffers.GpuBuffer;
import dev.anchur.client.render.ItemGlow;
import java.util.Map;
import net.minecraft.class_283;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_283.class})
public class PostPassMixin {
   @Shadow
   @Final
   private Map<String, GpuBuffer> field_60123;

   @ModifyArg(
      method = {"<init>"},
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/systems/GpuDevice;createBuffer(Ljava/util/function/Supplier;ILjava/nio/ByteBuffer;)Lcom/mojang/blaze3d/buffers/GpuBuffer;"
      ),
      index = 1
   )
   private int anchurclient$writable(int usage) {
      return usage | 8;
   }

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void anchurclient$registerClock(CallbackInfo ci) {
      GpuBuffer clock = this.field_60123.get("AnchurGlow");
      if (clock != null) {
         ItemGlow.addClock(clock);
      }
   }
}
