package dev.anchur.client.mixin;

import dev.anchur.client.protect.NameProtect;
import net.minecraft.class_2583;
import net.minecraft.class_5223;
import net.minecraft.class_5224;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_5223.class})
public class StringDecomposerMixin {
   @Unique
   private static final ThreadLocal<Boolean> anchurclient$busy = ThreadLocal.withInitial(() -> false);

   @Inject(
      method = {"method_27473(Ljava/lang/String;ILnet/minecraft/class_2583;Lnet/minecraft/class_2583;Lnet/minecraft/class_5224;)Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void anchurclient$nameProtect(String text, int skip, class_2583 current, class_2583 reset, class_5224 sink, CallbackInfoReturnable<Boolean> cir) {
      if (skip == 0 && !anchurclient$busy.get()) {
         String out = NameProtect.apply(text);
         if (out != text && !out.equals(text)) {
            anchurclient$busy.set(true);

            try {
               cir.setReturnValue(class_5223.method_27473(out, 0, current, reset, sink));
            } finally {
               anchurclient$busy.set(false);
            }
         }
      }
   }
}
