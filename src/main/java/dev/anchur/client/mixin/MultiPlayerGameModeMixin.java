package dev.anchur.client.mixin;

import dev.anchur.client.config.Settings;
import dev.anchur.client.module.AutoTool;
import dev.anchur.client.module.CrystalOptimizer;
import dev.anchur.client.module.SemiInstaBreak;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_636;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_636.class})
public class MultiPlayerGameModeMixin {
   @Shadow
   private int field_3716;
   @Unique
   private class_2680 anchurclient$mining;

   @Inject(
      method = {"method_2902"},
      at = {@At("HEAD")}
   )
   private void anchurclient$mining(class_2338 pos, class_2350 face, CallbackInfoReturnable<Boolean> cir) {
      class_638 level = class_310.method_1551().field_1687;
      this.anchurclient$mining = level == null ? null : level.method_8320(pos);
   }

   @Inject(
      method = {"method_2902"},
      at = {@At("RETURN")}
   )
   private void anchurclient$breakDelay(class_2338 pos, class_2350 face, CallbackInfoReturnable<Boolean> cir) {
      if (this.field_3716 == 5 && SemiInstaBreak.on(this.anchurclient$mining)) {
         this.field_3716 = Settings.semiBreakDelay;
      }
   }

   @Inject(
      method = {"method_2910"},
      at = {@At("HEAD")}
   )
   private void anchurclient$autoTool(class_2338 pos, class_2350 face, CallbackInfoReturnable<Boolean> cir) {
      AutoTool.onStartMining(pos);
   }

   @Inject(
      method = {"method_2918"},
      at = {@At("TAIL")}
   )
   private void anchurclient$crystalHit(class_1657 player, class_1297 target, CallbackInfo ci) {
      CrystalOptimizer.attacked(class_310.method_1551(), target);
   }

   @Inject(
      method = {"method_2925"},
      at = {@At("HEAD")}
   )
   private void anchurclient$autoToolStop(CallbackInfo ci) {
      AutoTool.onStopMining();
   }
}
