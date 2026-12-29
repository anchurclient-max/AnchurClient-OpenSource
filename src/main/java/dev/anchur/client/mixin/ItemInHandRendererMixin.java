package dev.anchur.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.anchur.client.render.ItemGlow;
import dev.anchur.client.render.SwingAnimation;
import dev.anchur.client.render.ViewModel;
import dev.anchur.client.render.knife.Knife;
import net.minecraft.class_11659;
import net.minecraft.class_1268;
import net.minecraft.class_1306;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_742;
import net.minecraft.class_759;
import net.minecraft.class_811;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_759.class})
public class ItemInHandRendererMixin {
   @ModifyArg(
      method = {"method_3233"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_10444;method_65604(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;III)V"
      ),
      index = 4
   )
   private int anchurclient$handGlow(
      int outline, @Local(argsOnly = true) class_1309 entity, @Local(argsOnly = true) class_1799 stack, @Local(argsOnly = true) class_811 ctx
   ) {
      if (entity == class_310.method_1551().field_1724 && (ctx == class_811.field_4321 || ctx == class_811.field_4322)) {
         int c = ItemGlow.firstPerson(stack);
         return c != 0 ? c : outline;
      } else {
         return outline;
      }
   }

   @WrapMethod(
      method = {"method_3228"}
   )
   private void anchurclient$viewModel(
      class_742 player,
      float pt,
      float pitch,
      class_1268 hand,
      float attack,
      class_1799 stack,
      float equip,
      class_4587 pose,
      class_11659 nodes,
      int light,
      Operation<Void> op
   ) {
      pose.method_22903();

      try {
         boolean main = hand == class_1268.field_5808;
         class_1306 arm = main ? player.method_6068() : player.method_6068().method_5928();
         ViewModel.apply(pose, arm == class_1306.field_6183, main);
         if (!Knife.firstPerson(player, hand, attack, stack, equip, pose, nodes, light)) {
            op.call(new Object[]{player, pt, pitch, hand, attack, stack, equip, pose, nodes, light});
         }
      } finally {
         pose.method_22909();
      }
   }

   @Inject(
      method = {"method_65816"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void anchurclient$swing(float progress, class_4587 pose, int side, class_1306 arm, CallbackInfo ci) {
      if (SwingAnimation.swing(pose, progress, side)) {
         ci.cancel();
      }
   }
}
