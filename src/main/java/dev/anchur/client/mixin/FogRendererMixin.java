package dev.anchur.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.anchur.client.render.PotatoMode;
import java.nio.ByteBuffer;
import net.minecraft.class_758;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({class_758.class})
public class FogRendererMixin {
   private static final float FAR = 1.0E7F;

   @WrapOperation(
      method = {"method_3211"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_758;method_71110(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"
      )}
   )
   private void anchurclient$removeFog(
      class_758 self,
      ByteBuffer buffer,
      int pos,
      Vector4f color,
      float envStart,
      float envEnd,
      float distStart,
      float distEnd,
      float skyEnd,
      float cloudEnd,
      Operation<Void> original
   ) {
      if (PotatoMode.noFog()) {
         distEnd = 1.0E7F;
         distStart = 1.0E7F;
         envEnd = 1.0E7F;
         envStart = 1.0E7F;
         skyEnd = 1.0E7F;
         cloudEnd = 1.0E7F;
      }

      original.call(new Object[]{self, buffer, pos, color, envStart, envEnd, distStart, distEnd, skyEnd, cloudEnd});
   }
}
