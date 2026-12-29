package dev.anchur.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.anchur.client.render.ItemGlow;
import dev.anchur.client.render.knife.Knife;
import net.minecraft.class_10055;
import net.minecraft.class_10426;
import net.minecraft.class_10444;
import net.minecraft.class_11659;
import net.minecraft.class_1306;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_989;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({class_989.class})
public class ItemInHandLayerMixin {
   @ModifyArg(
      method = {"method_4192"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_10444;method_65604(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;III)V"
      ),
      index = 4
   )
   private int anchurclient$heldGlow(int outline, @Local(argsOnly = true) class_10426 state, @Local(argsOnly = true) class_1799 stack) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1724 == null) {
         return outline;
      } else {
         boolean self = state instanceof class_10055 a && a.field_53528 == mc.field_1724.method_5628();
         int c = ItemGlow.held(stack, self, state.field_53332, System.identityHashCode(stack));
         return c != 0 ? c : outline;
      }
   }

   @WrapOperation(
      method = {"method_4192"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_10444;method_65604(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;III)V"
      )}
   )
   private void anchurclient$knife(
      class_10444 item,
      class_4587 pose,
      class_11659 nodes,
      int light,
      int overlay,
      int outline,
      Operation<Void> op,
      @Local(argsOnly = true) class_10426 state,
      @Local(argsOnly = true) class_1799 stack,
      @Local(argsOnly = true) class_1306 arm
   ) {
      class_310 mc = class_310.method_1551();
      if (!(mc.field_1724 != null && state instanceof class_10055 a)
         || a.field_53528 != mc.field_1724.method_5628()
         || arm != state.field_55303
         || !Knife.thirdPerson(stack, arm == class_1306.field_6182, pose, nodes, light)) {
         op.call(new Object[]{item, pose, nodes, light, overlay, outline});
      }
   }
}
