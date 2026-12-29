package dev.anchur.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.anchur.client.protect.NameProtect;
import net.minecraft.class_2583;
import net.minecraft.class_5224;
import net.minecraft.class_5225;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({class_5225.class})
public class StringSplitterMixin {
   @WrapOperation(
      method = {"method_27485(Ljava/lang/String;ILnet/minecraft/class_2583;ZLnet/minecraft/class_5225$class_5229;)V", "method_29971(Lnet/minecraft/class_5348;ILnet/minecraft/class_2583;Ljava/util/function/BiConsumer;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_5223;method_27473(Ljava/lang/String;ILnet/minecraft/class_2583;Lnet/minecraft/class_2583;Lnet/minecraft/class_5224;)Z"
      )}
   )
   private boolean anchurclient$rawSplit(String text, int skip, class_2583 current, class_2583 reset, class_5224 sink, Operation<Boolean> original) {
      NameProtect.RAW.set(NameProtect.RAW.get() + 1);

      boolean var7;
      try {
         var7 = (Boolean)original.call(new Object[]{text, skip, current, reset, sink});
      } finally {
         NameProtect.RAW.set(NameProtect.RAW.get() - 1);
      }

      return var7;
   }

   @WrapOperation(
      method = {"method_35717"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_5223;method_27479(Ljava/lang/String;Lnet/minecraft/class_2583;Lnet/minecraft/class_5224;)Z"
      )}
   )
   private boolean anchurclient$rawBreak(String text, class_2583 style, class_5224 sink, Operation<Boolean> original) {
      NameProtect.RAW.set(NameProtect.RAW.get() + 1);

      boolean var5;
      try {
         var5 = (Boolean)original.call(new Object[]{text, style, sink});
      } finally {
         NameProtect.RAW.set(NameProtect.RAW.get() - 1);
      }

      return var5;
   }
}
