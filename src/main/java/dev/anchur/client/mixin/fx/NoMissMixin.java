package dev.anchur.client.mixin.fx;

import dev.anchur.client.combat.Combat;
import dev.anchur.client.combat.NoMissCooldown;
import net.minecraft.class_239;
import net.minecraft.class_310;
import net.minecraft.class_239.class_240;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_310.class})
public class NoMissMixin {
   @Shadow
   private int field_1771;
   @Shadow
   @Nullable
   public class_239 field_1765;

   @Inject(
      method = {"method_1536"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void anchur$skipMiss(CallbackInfoReturnable<Boolean> cir) {
      NoMissCooldown m = Combat.NO_MISS_COOLDOWN;
      if (m.isEnabled() && m.cancelOnMiss.get() && this.field_1765 != null && this.field_1765.method_17783() == class_240.field_1333) {
         cir.setReturnValue(false);
      }
   }

   @Inject(
      method = {"method_1536"},
      at = {@At("RETURN")}
   )
   private void anchur$noMissDelay(CallbackInfoReturnable<Boolean> cir) {
      NoMissCooldown m = Combat.NO_MISS_COOLDOWN;
      if (m.isEnabled() && m.removeCooldown.get()) {
         this.field_1771 = 0;
      }
   }
}
