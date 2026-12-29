package dev.anchur.client.mixin.fx;

import dev.anchur.client.combat.Velocity;
import net.minecraft.class_243;
import net.minecraft.class_2664;
import net.minecraft.class_2743;
import net.minecraft.class_310;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_634.class})
public class VelocityMixin {
   private static class_243 anchur$before;

   @Inject(
      method = {"method_11132"},
      at = {@At("HEAD")}
   )
   private void anchur$motionHead(class_2743 packet, CallbackInfo ci) {
      class_310 mc = class_310.method_1551();
      anchur$before = mc.method_18854() && mc.field_1724 != null && packet.method_11818() == mc.field_1724.method_5628() ? Velocity.before(false) : null;
   }

   @Inject(
      method = {"method_11132"},
      at = {@At("TAIL")}
   )
   private void anchur$motionTail(class_2743 packet, CallbackInfo ci) {
      if (anchur$before != null && class_310.method_1551().method_18854()) {
         Velocity.after(anchur$before);
      }

      anchur$before = null;
   }

   @Inject(
      method = {"method_11124"},
      at = {@At("HEAD")}
   )
   private void anchur$boomHead(class_2664 packet, CallbackInfo ci) {
      class_310 mc = class_310.method_1551();
      anchur$before = mc.method_18854() ? Velocity.before(true) : null;
   }

   @Inject(
      method = {"method_11124"},
      at = {@At("TAIL")}
   )
   private void anchur$boomTail(class_2664 packet, CallbackInfo ci) {
      if (anchur$before != null && class_310.method_1551().method_18854()) {
         Velocity.after(anchur$before);
      }

      anchur$before = null;
   }
}
