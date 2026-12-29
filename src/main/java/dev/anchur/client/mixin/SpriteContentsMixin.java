package dev.anchur.client.mixin;

import dev.anchur.client.render.PotatoMode;
import java.util.List;
import java.util.Optional;
import net.minecraft.class_1011;
import net.minecraft.class_2960;
import net.minecraft.class_7764;
import net.minecraft.class_7771;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_7764.class})
public abstract class SpriteContentsMixin {
   @Inject(
      method = {"<init>(Lnet/minecraft/class_2960;Lnet/minecraft/class_7771;Lnet/minecraft/class_1011;Ljava/util/Optional;Ljava/util/List;Ljava/util/Optional;)V"},
      at = {@At("RETURN")}
   )
   private void anchurclient$potato(
      class_2960 name, class_7771 size, class_1011 image, Optional<?> animation, List<?> metadata, Optional<?> texture, CallbackInfo ci
   ) {
      PotatoMode.process(name, image);
   }
}
