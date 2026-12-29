package dev.anchur.client.mixin;

import dev.anchur.client.playerbypass.PlayerBypassModule;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.class_2535;
import net.minecraft.class_2596;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_2535.class})
public class PlayerBypassPacketMixin {
   @Inject(
      method = {"method_10770(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/class_2596;)V"},
      at = {@At("HEAD")}
   )
   private void anchurclient$playerBypassPacket(ChannelHandlerContext var1, class_2596<?> var2, CallbackInfo var3) {
      PlayerBypassModule.packet(var2);
   }
}
