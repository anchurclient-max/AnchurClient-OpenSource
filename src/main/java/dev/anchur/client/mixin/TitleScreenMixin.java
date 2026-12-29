package dev.anchur.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.anchur.client.ui.title.TitleMenu;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_8020;
import net.minecraft.class_8519;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({class_442.class})
public abstract class TitleScreenMixin {
   @WrapOperation(
      method = {"method_25394"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_442;method_57728(Lnet/minecraft/class_332;F)V"
      )}
   )
   private void anchur$background(class_442 self, class_332 g, float partial, Operation<Void> original) {
      if (TitleMenu.enabled()) {
          TitleMenu.renderBackground((class_437)(Object)this, g);
      } else {
         original.call(new Object[]{self, g, partial});
      }
   }

   @WrapOperation(
      method = {"method_25394"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_8020;method_48209(Lnet/minecraft/class_332;IF)V"
      )}
   )
   private void anchur$logo(class_8020 logo, class_332 g, int width, float alpha, Operation<Void> original) {
      if (TitleMenu.enabled()) {
         TitleMenu.renderLogo(g, width, alpha);
      } else {
         original.call(new Object[]{logo, g, width, alpha});
      }
   }

   @WrapOperation(
      method = {"method_25394"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_8519;method_51453(Lnet/minecraft/class_332;ILnet/minecraft/class_327;F)V"
      )}
   )
   private void anchur$splash(class_8519 splash, class_332 g, int width, class_327 font, float alpha, Operation<Void> original) {
      if (!TitleMenu.enabled()) {
         original.call(new Object[]{splash, g, width, font, alpha});
      }
   }

   @WrapOperation(
      method = {"method_25394"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_332;method_25303(Lnet/minecraft/class_327;Ljava/lang/String;III)V"
      )}
   )
   private void anchur$version(class_332 g, class_327 font, String text, int x, int y, int color, Operation<Void> original) {
      if (!TitleMenu.enabled()) {
         original.call(new Object[]{g, font, text, x, y, color});
      }
   }
}
