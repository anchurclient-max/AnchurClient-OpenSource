package dev.anchur.client.mixin.fx;

import dev.anchur.client.chunkfinder.finder.ChunkFinderManager;
import net.minecraft.class_2818;
import net.minecraft.class_631;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_631.class})
public class FinderChunkMixin {
   @Inject(
      method = {"method_16020"},
      at = {@At("RETURN")}
   )
   private void anchur$chunkLoaded(CallbackInfoReturnable<class_2818> cir) {
      ChunkFinderManager.chunkLoaded((class_2818)cir.getReturnValue());
   }
}
