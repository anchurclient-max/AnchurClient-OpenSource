package dev.anchur.client.mixin;

import dev.anchur.client.module.AutoCrystal;
import dev.anchur.client.module.CrystalOptimizer;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_310.class})
public class CrystalClicksMixin {
   @Inject(
      method = {"method_1508"},
      at = {@At("HEAD")}
   )
   private void anchurclient$crystals(CallbackInfo ci) {
      class_310 mc = (class_310)(Object)this;
      CrystalOptimizer.beforeKeys(mc);
      AutoCrystal.beforeKeys(mc);
   }
}
