package dev.anchur.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import dev.anchur.client.render.CustomSky;
import dev.anchur.client.render.ItemGlow;
import dev.anchur.client.render.JumpEffects;
import dev.anchur.client.render.MotionBlur;
import dev.anchur.client.render.WorldOverlay;
import java.util.Set;
import net.minecraft.class_10151;
import net.minecraft.class_11658;
import net.minecraft.class_11659;
import net.minecraft.class_276;
import net.minecraft.class_279;
import net.minecraft.class_2960;
import net.minecraft.class_3695;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4604;
import net.minecraft.class_761;
import net.minecraft.class_9779;
import net.minecraft.class_9909;
import net.minecraft.class_9922;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_761.class})
public class LevelRendererMixin {
   private static final class_2960 ENTITY_OUTLINE = class_2960.method_60656("entity_outline");
   @Shadow
   private class_276 field_53080;

   @Inject(
      method = {"method_22710"},
      at = {@At("HEAD")}
   )
   private void anchurclient$captureMatrices(
      class_9922 allocator,
      class_9779 delta,
      boolean outline,
      class_4184 camera,
      Matrix4f modelView,
      Matrix4f projection,
      Matrix4f cullProjection,
      GpuBufferSlice fog,
      Vector4f fogColor,
      boolean sky,
      CallbackInfo ci
   ) {
      WorldOverlay.capture(camera, modelView, projection, delta.method_60637(false));
      CustomSky.capture(modelView, projection);
      ItemGlow.VIEW.set(modelView);
      MotionBlur.begin(allocator, camera, modelView, projection);
   }

   @Inject(
      method = {"method_72916"},
      at = {@At("TAIL")}
   )
   private void anchurclient$jumpEffects(class_4587 pose, class_11658 state, class_11659 nodes, CallbackInfo ci) {
      JumpEffects.draw(pose, nodes, state.field_63082.field_63078);
   }

   @Inject(
      method = {"method_22710"},
      at = {@At("TAIL")}
   )
   private void anchurclient$motionBlur(
      class_9922 allocator,
      class_9779 delta,
      boolean outline,
      class_4184 camera,
      Matrix4f modelView,
      Matrix4f projection,
      Matrix4f cullProjection,
      GpuBufferSlice fog,
      Vector4f fogColor,
      boolean sky,
      CallbackInfo ci
   ) {
      MotionBlur.apply();
   }

   @Inject(
      method = {"method_62202"},
      at = {@At("HEAD")}
   )
   private void anchurclient$keepOutline(
      class_9909 graph,
      class_4604 frustum,
      Matrix4f modelView,
      GpuBufferSlice fog,
      boolean outline,
      class_11658 state,
      class_9779 delta,
      class_3695 profiler,
      CallbackInfo ci
   ) {
      if (ItemGlow.deferred) {
         state.field_61736 = true;
      }
   }

   @WrapOperation(
      method = {"method_22710"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_10151;method_62941(Lnet/minecraft/class_2960;Ljava/util/Set;)Lnet/minecraft/class_279;"
      )}
   )
   private class_279 anchurclient$deferOutline(class_10151 shaders, class_2960 id, Set<class_2960> targets, Operation<class_279> original) {
      return ItemGlow.deferred && ENTITY_OUTLINE.equals(id) ? null : (class_279)original.call(new Object[]{shaders, id, targets});
   }

   @Inject(
      method = {"method_22990"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void anchurclient$lateOutlineTarget(CallbackInfoReturnable<class_276> cir) {
      if (cir.getReturnValue() == null && ItemGlow.late) {
         cir.setReturnValue(this.field_53080);
      }
   }
}
