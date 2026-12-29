package dev.anchur.client.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.anchur.client.AnchurClient;
import dev.anchur.client.config.Settings;
import dev.anchur.client.mixin.PostChainAccessor;
import dev.anchur.client.mixin.PostPassAccessor;
import dev.anchur.client.module.Modules;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;
import java.util.Map;
import net.minecraft.class_243;
import net.minecraft.class_279;
import net.minecraft.class_283;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_9922;
import net.minecraft.class_9960;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;

public final class MotionBlur {
   private static final class_2960 EFFECT = class_2960.method_60655("anchurclient", "motion_blur");
   private static final String BLOCK = "AnchurMotionBlur";
   private static final int UBO_SIZE = 304;
   private static final Matrix4f MV_INV = new Matrix4f();
   private static final Matrix4f PROJ_INV = new Matrix4f();
   private static final Matrix4f PREV_MV = new Matrix4f();
   private static final Matrix4f PREV_PROJ = new Matrix4f();
   private static final ByteBuffer DATA = ByteBuffer.allocateDirect(304).order(ByteOrder.nativeOrder());
   private static class_9922 allocator;
   private static boolean havePrev;
   private static boolean failedLogged;
   private static double prevX;
   private static double prevY;
   private static double prevZ;
   private static float dx;
   private static float dy;
   private static float dz;
   private static long lastFrameNs;
   private static float fps;
   private static class_279 owner;
   private static GpuBuffer buffer;
   private static final Matrix4f nextMv = new Matrix4f();
   private static final Matrix4f nextProj = new Matrix4f();
   private static class_243 nextPos;
   private static boolean uploadPending;
   private static int cachedHz;
   private static long hzChecked;

   private MotionBlur() {
   }

   public static void begin(class_9922 pool, class_4184 camera, Matrix4f modelView, Matrix4f projection) {
      long now = System.nanoTime();
      float sec = lastFrameNs == 0L ? 0.0F : (float)(now - lastFrameNs) / 1.0E9F;
      lastFrameNs = now;
      fps = sec > 0.0F && sec < 1.0F ? 1.0F / sec : 0.0F;
      class_243 p = camera.method_71156();
      if (!Modules.MOTION_BLUR.isEnabled()) {
         allocator = null;
         remember(modelView, projection, p);
      } else {
         allocator = pool;
         MV_INV.set(modelView).invert();
         PROJ_INV.set(projection).invert();
         if (!havePrev) {
            PREV_MV.set(modelView);
            PREV_PROJ.set(projection);
            dz = 0.0F;
            dy = 0.0F;
            dx = 0.0F;
         } else {
            dx = (float)(p.field_1352 - prevX);
            dy = (float)(p.field_1351 - prevY);
            dz = (float)(p.field_1350 - prevZ);
            if (dx * dx + dy * dy + dz * dz > 100.0F) {
               dz = 0.0F;
               dy = 0.0F;
               dx = 0.0F;
               PREV_MV.set(modelView);
               PREV_PROJ.set(projection);
            }
         }

         uploadPending = true;
         nextMv.set(modelView);
         nextProj.set(projection);
         nextPos = p;
      }
   }

   private static void remember(Matrix4f mv, Matrix4f proj, class_243 p) {
      PREV_MV.set(mv);
      PREV_PROJ.set(proj);
      prevX = p.field_1352;
      prevY = p.field_1351;
      prevZ = p.field_1350;
      havePrev = true;
   }

   public static void apply() {
      class_9922 pool = allocator;
      allocator = null;
      if (pool != null && uploadPending) {
         uploadPending = false;
         class_310 mc = class_310.method_1551();

         try {
            float strength = Math.max(0.0F, Settings.motionBlurStrength);
            int samples = Math.max(8, Math.min(200, Settings.motionBlurSamples));
            if (Settings.motionBlurRefreshScale) {
               int hz = refreshRate();
               float ratio = hz > 0 && fps > 0.0F ? fps / hz : 1.0F;
               if (ratio > 1.0F) {
                  strength *= ratio;
                  samples = Math.min(400, (int)(samples * ratio));
               }
            }

            class_279 chain = mc.method_62887().method_62941(EFFECT, class_9960.field_53902);
            if (chain == null) {
               return;
            }

            List<class_283> passes = ((PostChainAccessor)chain).anchurclient$passes();
            if (passes.isEmpty()) {
               return;
            }

            Map<String, GpuBuffer> uniforms = ((PostPassAccessor)passes.getFirst()).anchurclient$customUniforms();
            if (uniforms.containsKey("AnchurMotionBlur")) {
               if (chain != owner || buffer == null || buffer.isClosed()) {
                  if (buffer != null && !buffer.isClosed()) {
                     buffer.close();
                  }

                  buffer = RenderSystem.getDevice().createBuffer(() -> "Anchur motion blur", 136, 304L);
                  owner = chain;
               }

               GpuBuffer old = uniforms.get("AnchurMotionBlur");
               if (old != buffer) {
                  uniforms.put("AnchurMotionBlur", buffer);
                  if (old != null && !old.isClosed()) {
                     old.close();
                  }
               }

               for (int i = 0; i < 304; i++) {
                  DATA.put(i, (byte)0);
               }

               DATA.clear();
               Std140Builder.intoBuffer(DATA)
                  .putMat4f(MV_INV)
                  .putMat4f(PROJ_INV)
                  .putMat4f(PREV_MV)
                  .putMat4f(PREV_PROJ)
                  .putVec3(dx, dy, dz)
                  .putVec2(mc.method_1522().field_1482, mc.method_1522().field_1481)
                  .putFloat(strength)
                  .putInt(samples)
                  .putInt(Settings.motionBlurProfile)
                  .putInt(1);
               DATA.position(0).limit(304);
               RenderSystem.getDevice().createCommandEncoder().writeToBuffer(buffer.slice(0L, 304L), DATA);
               chain.method_1258(mc.method_1522(), pool);
               return;
            }
         } catch (RuntimeException var12) {
            if (!failedLogged) {
               failedLogged = true;
               AnchurClient.LOGGER.warn("Motion Blur could not run", var12);
            }

            buffer = null;
            owner = null;
            return;
         } finally {
            remember(nextMv, nextProj, nextPos);
         }
      }
   }

   private static int refreshRate() {
      long now = System.currentTimeMillis();
      if (now - hzChecked > 5000L) {
         hzChecked = now;

         try {
            long mon = GLFW.glfwGetWindowMonitor(class_310.method_1551().method_22683().method_4490());
            if (mon == 0L) {
               mon = GLFW.glfwGetPrimaryMonitor();
            }

            GLFWVidMode mode = mon == 0L ? null : GLFW.glfwGetVideoMode(mon);
            cachedHz = mode != null ? mode.refreshRate() : 60;
         } catch (RuntimeException var5) {
            cachedHz = 60;
         }
      }

      return cachedHz;
   }
}
