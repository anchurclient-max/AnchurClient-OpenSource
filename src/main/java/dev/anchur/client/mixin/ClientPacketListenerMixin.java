package dev.anchur.client.mixin;

import dev.anchur.client.basefinder.UndergroundFinder;
import dev.anchur.client.hud.Stats;
import dev.anchur.client.module.CrystalOptimizer;
import dev.anchur.client.render.ActivityEsp;
import net.minecraft.class_2626;
import net.minecraft.class_2637;
import net.minecraft.class_2672;
import net.minecraft.class_2716;
import net.minecraft.class_2761;
import net.minecraft.class_310;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_634.class})
public class ClientPacketListenerMixin {
   @Inject(
      method = {"method_11079"},
      at = {@At("HEAD")}
   )
   private void anchurclient$tps(class_2761 packet, CallbackInfo ci) {
      if (class_310.method_1551().method_18854()) {
         Stats.onTimePacket();
      }
   }

   @Inject(
      method = {"method_11095"},
      at = {@At("TAIL")}
   )
   private void anchurclient$removed(class_2716 packet, CallbackInfo ci) {
      if (class_310.method_1551().method_18854()) {
         for (int id : packet.method_36548().toIntArray()) {
            CrystalOptimizer.removedByServer(id);
         }
      }
   }

   @Inject(
      method = {"method_11128"},
      at = {@At("TAIL")}
   )
   private void anchurclient$chunk(class_2672 packet, CallbackInfo ci) {
      try {
         UndergroundFinder.chunk(packet);
      } catch (RuntimeException var4) {
      }
   }

   @Inject(
      method = {"method_11136"},
      at = {@At("TAIL")}
   )
   private void anchurclient$blockUpdate(class_2626 packet, CallbackInfo ci) {
      if (class_310.method_1551().method_18854()) {
         try {
            ActivityEsp.changed(packet.method_11309(), packet.method_11308());
         } catch (RuntimeException var4) {
         }
      }
   }

   @Inject(
      method = {"method_11100"},
      at = {@At("TAIL")}
   )
   private void anchurclient$sectionUpdate(class_2637 packet, CallbackInfo ci) {
      if (class_310.method_1551().method_18854()) {
         try {
            packet.method_30621((pos, state) -> ActivityEsp.changed(pos.method_10062(), state));
         } catch (RuntimeException var4) {
         }
      }
   }
}
