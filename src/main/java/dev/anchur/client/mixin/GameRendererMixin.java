package dev.anchur.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.anchur.client.camera.Zoom;
import dev.anchur.client.module.Modules;
import dev.anchur.client.render.AspectRatio;
import dev.anchur.client.render.ItemGlow;
import dev.anchur.client.render.ViewModel;
import dev.anchur.client.render.knife.Knife;
import net.minecraft.class_11279;
import net.minecraft.class_1309;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_4618;
import net.minecraft.class_757;
import net.minecraft.class_9920;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_757.class})
public class GameRendererMixin {
   @Shadow
   @Final
   private class_9920 field_53066;

   @Inject(
      method = {"method_3188"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_11684;method_73002()V",
         shift = Shift.AFTER
      )}
   )
   private void anchurclient$flushHandOutline(CallbackInfo ci) {
      if (ItemGlow.deferred) {
         ItemGlow.late = true;
         Matrix4fStack mv = RenderSystem.getModelViewStack();
         mv.pushMatrix();
         mv.set(ItemGlow.VIEW);

         try {
            class_4618 outlines = class_310.method_1551().method_22940().method_23003();
            outlines.method_23285();

            for (Runnable shape : ItemGlow.HAND) {
               shape.run();
            }

            outlines.method_23285();
            ItemGlow.HAND.clear();
         } finally {
            mv.popMatrix();
            ItemGlow.late = false;
         }
      }
   }

   @Inject(
      method = {"method_22973"},
      at = {@At("RETURN")}
   )
   private void anchurclient$stretch(float fov, CallbackInfoReturnable<Matrix4f> cir) {
      float s = AspectRatio.xScale();
      if (s != 1.0F) {
         ((Matrix4f)cir.getReturnValue()).m00(((Matrix4f)cir.getReturnValue()).m00() * s);
      }
   }

   @Inject(
      method = {"method_74751"},
      at = {@At("RETURN")}
   )
   private void anchurclient$stretchCulling(float fov, CallbackInfoReturnable<Matrix4f> cir) {
      float s = AspectRatio.xScale();
      if (s < 1.0F) {
         ((Matrix4f)cir.getReturnValue()).m00(((Matrix4f)cir.getReturnValue()).m00() * s);
      }
   }

   @WrapOperation(
      method = {"method_3188"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_11279;method_71095(IIF)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"
      )}
   )
   private GpuBufferSlice anchurclient$stretchHand(class_11279 buf, int width, int height, float fov, Operation<GpuBufferSlice> op) {
      float s = AspectRatio.handXScale();
      if (s != 1.0F) {
         width = Math.max(1, Math.round(width / s));
      }

      return (GpuBufferSlice)op.call(new Object[]{buf, width, height, fov});
   }

   @ModifyReturnValue(
      method = {"method_3196"},
      at = {@At("RETURN")}
   )
   private float anchurclient$zoom(float fov, class_4184 camera, float pt, boolean world) {
      float z = Zoom.factor();
      return world && z != 1.0F ? (float)Math.toDegrees(2.0 * Math.atan(Math.tan(Math.toRadians(fov) / 2.0) / z)) : fov;
   }

   @Inject(
      method = {"method_3172"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_759;method_22976(FLnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_746;I)V"
      )}
   )
   private void anchurclient$beforeHand(CallbackInfo ci) {
      ViewModel.beforeHand();
      Knife.frame();
   }

   @Inject(
      method = {"method_3188"},
      at = {@At("TAIL")}
   )
   private void anchurclient$afterHand(CallbackInfo ci) {
      ViewModel.afterHand();
   }

   @Inject(
      method = {"method_3174"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void anchurclient$fullbrightVision(class_1309 entity, float pt, CallbackInfoReturnable<Float> cir) {
      if (Modules.FULLBRIGHT.isEnabled() && entity == class_310.method_1551().field_1724) {
         cir.setReturnValue(1.0F);
      }
   }

   @Inject(
      method = {"method_3192"},
      at = {@At("HEAD")}
   )
   private void anchurclient$frameStart(CallbackInfo ci) {
      ItemGlow.beginFrame();
      Zoom.frame();
   }

   @Inject(
      method = {"method_3192"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_761;method_3254()V"
      )}
   )
   private void anchurclient$lateOutline(CallbackInfo ci) {
      ItemGlow.processLate(this.field_53066);
   }
}
