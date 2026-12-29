package dev.anchur.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.anchur.client.ui.title.TitlePlayer;
import net.minecraft.class_11238;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_591;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({class_11238.class})
public abstract class GuiSkinRendererMixin {
   @WrapOperation(
      method = {"method_70912(Lnet/minecraft/class_11255;Lnet/minecraft/class_4587;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_591;method_60879(Lnet/minecraft/class_4587;Lnet/minecraft/class_4588;II)V"
      )}
   )
   private void anchur$tint(class_591 model, class_4587 pose, class_4588 consumer, int light, int overlay, Operation<Void> original) {
      int tint = TitlePlayer.tintFor(model);
      if (tint != -1) {
         model.method_62100(pose, consumer, light, overlay, tint);
      } else {
         original.call(new Object[]{model, pose, consumer, light, overlay});
      }
   }
}
