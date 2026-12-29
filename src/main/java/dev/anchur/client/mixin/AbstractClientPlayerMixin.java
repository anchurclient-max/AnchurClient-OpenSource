package dev.anchur.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.anchur.client.config.Settings;
import dev.anchur.client.protect.SkinProtect;
import net.minecraft.class_310;
import net.minecraft.class_742;
import net.minecraft.class_8685;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({class_742.class})
public class AbstractClientPlayerMixin {
   @ModifyReturnValue(
      method = {"method_52814"},
      at = {@At("RETURN")}
   )
   private class_8685 anchurclient$skinProtect(class_8685 original) {
      boolean me = (Object)this == class_310.method_1551().field_1724;
      class_8685 s = SkinProtect.skin();
      return s == null || !me && !Settings.skinProtectOthers ? original : s;
   }
}
