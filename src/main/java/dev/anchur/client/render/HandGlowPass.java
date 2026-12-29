package dev.anchur.client.render;

import dev.anchur.client.AnchurClient;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.class_10868;
import net.minecraft.class_276;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;
import org.lwjgl.system.MemoryStack;

public final class HandGlowPass {
   private static int program;
   private static int vao;
   private static int vbo;
   private static int uCur;
   private static int uBefore;
   private static int uDepth;
   private static int uRes;
   private static int uTime;
   private static int uInten;
   private static int uRadius;
   private static int uMode;
   private static int uC1;
   private static int uC2;
   private static int curTex;
   private static int beforeTex;
   private static int curFbo;
   private static int beforeFbo;
   private static int mainFbo;
   private static int w;
   private static int h;
   private static boolean failed;
   private static boolean haveBefore;
   private static int probeFbo;
   private static final String FRAG = "#version 150\nuniform sampler2D cur;     // world + hand\nuniform sampler2D before;  // world only\nuniform sampler2D depth;   // < 1 where the hand is\nuniform vec2 res;\nuniform float time, inten, radius;\nuniform int mode;\nuniform vec3 c1, c2;\nin vec2 uv;\nout vec4 outColor;\n\nconst float TAU = 6.2831853;\n\nfloat hand(vec2 p) {\n    if (p.x < 0.0 || p.y < 0.0 || p.x > 1.0 || p.y > 1.0) return 0.0;\n    return texture(depth, p).r < 0.99999 ? 1.0 : 0.0;\n}\n// how much hand is around p within r pixels (0..1), for glows\nfloat halo(vec2 p, float r) {\n    float s = 0.0, wsum = 0.0;\n    for (int k = 1; k <= 3; k++) {\n        float f = float(k) / 3.0, wt = 1.0 - f * 0.65;\n        for (int i = 0; i < 12; i++) {\n            float a = TAU * (float(i) + 0.5 * float(k)) / 12.0;\n            s += hand(p + vec2(cos(a), sin(a)) * r * f / res) * wt;\n            wsum += wt;\n        }\n    }\n    return s / wsum;\n}\n// 1 if any hand pixel within r pixels\nfloat near(vec2 p, float r) {\n    float m = 0.0;\n    for (int i = 0; i < 12; i++) {\n        float a = TAU * float(i) / 12.0;\n        m = max(m, hand(p + vec2(cos(a), sin(a)) * r / res));\n    }\n    return m;\n}\n// for a hand pixel: how close to the hand's edge (0 inside .. 1 at the edge)\nfloat rim(vec2 p, float r) {\n    float s = 0.0;\n    for (int i = 0; i < 8; i++) {\n        float a = TAU * float(i) / 8.0;\n        s += hand(p + vec2(cos(a), sin(a)) * r / res);\n    }\n    return 1.0 - s / 8.0;\n}\nfloat hash(vec2 p) { return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453); }\nfloat noise(vec2 p) {\n    vec2 i = floor(p), f = fract(p);\n    f = f * f * (3.0 - 2.0 * f);\n    return mix(mix(hash(i), hash(i + vec2(1, 0)), f.x), mix(hash(i + vec2(0, 1)), hash(i + vec2(1, 1)), f.x), f.y);\n}\nfloat fbm(vec2 p) {\n    float v = 0.0, a = 0.5;\n    for (int i = 0; i < 5; i++) { v += a * noise(p); p = p * 2.03 + 17.1; a *= 0.5; }\n    return v;\n}\nvec3 hsv(float h, float s, float v) {\n    vec3 k = clamp(abs(fract(h + vec3(0.0, 2.0 / 3.0, 1.0 / 3.0)) * 6.0 - 3.0) - 1.0, 0.0, 1.0);\n    return v * mix(vec3(1.0), k, s);\n}\nfloat luma(vec3 c) { return dot(c, vec3(0.299, 0.587, 0.114)); }\nvec3 glow(vec3 base, vec3 c, float g) { g = clamp(g, 0.0, 1.5); return mix(base, c, clamp(g * 0.55, 0.0, 0.85)) + c * g * 0.45; }\n// glow strength around the hand: about the distance to the nearest hand pixel, 1 at the edge .. 0 at r pixels\nfloat glowAt(vec2 p, float r) {\n    for (int k = 1; k <= 8; k++) {\n        float rr = r * float(k) / 8.0;\n        for (int i = 0; i < 12; i++) {\n            float a = TAU * (float(i) + 0.5 * float(k & 1)) / 12.0;\n            if (hand(p + vec2(cos(a), sin(a)) * rr / res) > 0.5) { float g = 1.0 - (float(k) - 1.0) / 8.0; return pow(g, 1.25) * 1.25; }\n        }\n    }\n    return 0.0;\n}\n\nvoid main() {\n    float sc = res.y / 1080.0;\n    float R = max(2.0, radius * sc);\n    float M = hand(uv);\n    vec3 col = texture(cur, uv).rgb;\n    vec3 bg = texture(before, uv).rgb;\n    float L = luma(col);\n    float t = time;\n    vec3 o = col;\n\n    if (mode == 0) { // Glow\n        float pulse = 0.85 + 0.15 * sin(t * 3.0);\n        if (M > 0.5) {\n            float e = rim(uv, R * 0.25);\n            o = col * (1.0 + 0.15 * inten) + c1 * e * 1.4 * inten;\n        } else {\n            o = glow(col, c1, glowAt(uv, R) * inten * pulse);\n        }\n    }\n    outColor = vec4(o, 1.0);\n}\n";

   private HandGlowPass() {
   }

   public static void snapshot(class_276 target) {
      haveBefore = false;
      if (!failed && target.method_30277() instanceof class_10868 gl) {
         int var14 = target.field_1482;
         int th = target.field_1481;
         if (var14 > 0 && th > 0) {
            int prevRead = GL11.glGetInteger(36010);
            int prevDraw = GL11.glGetInteger(36006);
            int prevTex = GL11.glGetInteger(32873);
            boolean scissor = GL11.glIsEnabled(3089);

            try {
               if (program == 0) {
                  init();
               }

               if (var14 != w || th != h) {
                  resize(var14, th);
               }

               attachMain(gl.method_68427());
               GL11.glDisable(3089);
               blit(mainFbo, beforeFbo);
               haveBefore = true;
            } catch (Throwable var12) {
               fail(var12);
            } finally {
               GL30.glBindFramebuffer(36008, prevRead);
               GL30.glBindFramebuffer(36009, prevDraw);
               GL11.glBindTexture(3553, prevTex);
               setCap(3089, scissor);
            }
         }
      }
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void apply(class_276 target, float time, float inten, float radius, int c1) {
      if (!failed && haveBefore) {
         haveBefore = false;
         if (target.method_30277() instanceof class_10868 color && target.method_30278() instanceof class_10868 depth) {
            if (target.field_1482 == w && target.field_1481 == h) {
               int prevRead = GL11.glGetInteger(36010);
               int prevDraw = GL11.glGetInteger(36006);
               int prevProgram = GL11.glGetInteger(35725);
               int prevVao = GL11.glGetInteger(34229);
               int prevBuf = GL11.glGetInteger(34964);
               int prevActive = GL11.glGetInteger(34016);
               int[] prevTex = new int[3];
               int[] prevSampler = new int[3];

               for (int i = 0; i < 3; i++) {
                  GL13.glActiveTexture(33984 + i);
                  prevTex[i] = GL11.glGetInteger(32873);
                  prevSampler[i] = GL11.glGetInteger(35097);
               }

               boolean blend = GL11.glIsEnabled(3042);
               boolean depthTest = GL11.glIsEnabled(2929);
               boolean cull = GL11.glIsEnabled(2884);
               boolean scissor = GL11.glIsEnabled(3089);
               boolean depthMask = GL11.glGetBoolean(2930);
               int[] vp = new int[4];
               int[] cm = new int[4];
               MemoryStack st = MemoryStack.stackPush();

               try {
                  IntBuffer b = st.mallocInt(4);
                  GL11.glGetIntegerv(2978, b);
                  b.get(vp);
                  ByteBuffer bb = st.malloc(4);
                  GL11.glGetBooleanv(3107, bb);

                  for (int i = 0; i < 4; i++) {
                     cm[i] = bb.get(i);
                  }
               } catch (Throwable var36) {
                  if (st != null) {
                     try {
                        st.close();
                     } catch (Throwable var33) {
                        var36.addSuppressed(var33);
                     }
                  }

                  throw var36;
               }

               if (st != null) {
                  st.close();
               }

               int depthMin = -1;
               int depthMag = -1;
               int depthCompare = -1;
               boolean var32 = false /* VF: Semaphore variable */;

               label299: {
                  try {
                     var32 = true;
                     attachMain(color.method_68427());
                     GL11.glDisable(3089);
                     blit(mainFbo, curFbo);
                     GL30.glBindFramebuffer(36160, mainFbo);
                     GL11.glViewport(0, 0, w, h);
                     GL11.glColorMask(true, true, true, true);
                     GL11.glDepthMask(false);
                     GL11.glDisable(2929);
                     GL11.glDisable(2884);
                     GL11.glDisable(3042);
                     GL13.glActiveTexture(33984);
                     GL11.glBindTexture(3553, curTex);
                     GL33.glBindSampler(0, 0);
                     GL13.glActiveTexture(33985);
                     GL11.glBindTexture(3553, beforeTex);
                     GL33.glBindSampler(1, 0);
                     GL13.glActiveTexture(33986);
                     GL11.glBindTexture(3553, depth.method_68427());
                     GL33.glBindSampler(2, 0);
                     depthMin = GL11.glGetTexParameteri(3553, 10241);
                     depthMag = GL11.glGetTexParameteri(3553, 10240);
                     depthCompare = GL11.glGetTexParameteri(3553, 34892);
                     GL11.glTexParameteri(3553, 10241, 9728);
                     GL11.glTexParameteri(3553, 10240, 9728);
                     GL11.glTexParameteri(3553, 34892, 0);
                     GL20.glUseProgram(program);
                     GL20.glUniform1i(uCur, 0);
                     GL20.glUniform1i(uBefore, 1);
                     GL20.glUniform1i(uDepth, 2);
                     GL20.glUniform2f(uRes, w, h);
                     GL20.glUniform1f(uTime, time);
                     GL20.glUniform1f(uInten, inten);
                     GL20.glUniform1f(uRadius, radius);
                     GL20.glUniform1i(uMode, 0);
                     GL20.glUniform3f(uC1, (c1 >> 16 & 0xFF) / 255.0F, (c1 >> 8 & 0xFF) / 255.0F, (c1 & 0xFF) / 255.0F);
                     GL30.glBindVertexArray(vao);
                     GL11.glDrawArrays(4, 0, 3);
                     var32 = false;
                     break label299;
                  } catch (Throwable var34) {
                     fail(var34);
                     var32 = false;
                  } finally {
                     if (var32) {
                        if (depthMin != -1) {
                           GL13.glActiveTexture(33986);
                           GL11.glBindTexture(3553, depth.method_68427());
                           GL11.glTexParameteri(3553, 10241, depthMin);
                           GL11.glTexParameteri(3553, 10240, depthMag);
                           GL11.glTexParameteri(3553, 34892, depthCompare);
                        }

                        GL30.glBindFramebuffer(36008, prevRead);
                        GL30.glBindFramebuffer(36009, prevDraw);
                        GL20.glUseProgram(prevProgram);
                        GL30.glBindVertexArray(prevVao);
                        GL15.glBindBuffer(34962, prevBuf);

                        for (int i = 2; i >= 0; i--) {
                           GL13.glActiveTexture(33984 + i);
                           GL11.glBindTexture(3553, prevTex[i]);
                           GL33.glBindSampler(i, prevSampler[i]);
                        }

                        GL13.glActiveTexture(prevActive);
                        setCap(3042, blend);
                        setCap(2929, depthTest);
                        setCap(2884, cull);
                        setCap(3089, scissor);
                        GL11.glDepthMask(depthMask);
                        GL11.glColorMask(cm[0] != 0, cm[1] != 0, cm[2] != 0, cm[3] != 0);
                        GL11.glViewport(vp[0], vp[1], vp[2], vp[3]);
                     }
                  }

                  if (depthMin != -1) {
                     GL13.glActiveTexture(33986);
                     GL11.glBindTexture(3553, depth.method_68427());
                     GL11.glTexParameteri(3553, 10241, depthMin);
                     GL11.glTexParameteri(3553, 10240, depthMag);
                     GL11.glTexParameteri(3553, 34892, depthCompare);
                  }

                  GL30.glBindFramebuffer(36008, prevRead);
                  GL30.glBindFramebuffer(36009, prevDraw);
                  GL20.glUseProgram(prevProgram);
                  GL30.glBindVertexArray(prevVao);
                  GL15.glBindBuffer(34962, prevBuf);

                  for (int i = 2; i >= 0; i--) {
                     GL13.glActiveTexture(33984 + i);
                     GL11.glBindTexture(3553, prevTex[i]);
                     GL33.glBindSampler(i, prevSampler[i]);
                  }

                  GL13.glActiveTexture(prevActive);
                  setCap(3042, blend);
                  setCap(2929, depthTest);
                  setCap(2884, cull);
                  setCap(3089, scissor);
                  GL11.glDepthMask(depthMask);
                  GL11.glColorMask(cm[0] != 0, cm[1] != 0, cm[2] != 0, cm[3] != 0);
                  GL11.glViewport(vp[0], vp[1], vp[2], vp[3]);
                  return;
               }

               if (depthMin != -1) {
                  GL13.glActiveTexture(33986);
                  GL11.glBindTexture(3553, depth.method_68427());
                  GL11.glTexParameteri(3553, 10241, depthMin);
                  GL11.glTexParameteri(3553, 10240, depthMag);
                  GL11.glTexParameteri(3553, 34892, depthCompare);
               }

               GL30.glBindFramebuffer(36008, prevRead);
               GL30.glBindFramebuffer(36009, prevDraw);
               GL20.glUseProgram(prevProgram);
               GL30.glBindVertexArray(prevVao);
               GL15.glBindBuffer(34962, prevBuf);

               for (int i = 2; i >= 0; i--) {
                  GL13.glActiveTexture(33984 + i);
                  GL11.glBindTexture(3553, prevTex[i]);
                  GL33.glBindSampler(i, prevSampler[i]);
               }

               GL13.glActiveTexture(prevActive);
               setCap(3042, blend);
               setCap(2929, depthTest);
               setCap(2884, cull);
               setCap(3089, scissor);
               GL11.glDepthMask(depthMask);
               GL11.glColorMask(cm[0] != 0, cm[1] != 0, cm[2] != 0, cm[3] != 0);
               GL11.glViewport(vp[0], vp[1], vp[2], vp[3]);
            }
         }
      }
   }

   public static float depthAt(class_276 target, int x, int y) {
      if (!(!failed && target.method_30278() instanceof class_10868 depth)) {
         return 1.0F;
      } else if (x >= 0 && y >= 0 && x < target.field_1482 && y < target.field_1481) {
         int prevRead = GL11.glGetInteger(36010);
         int prevPack = GL11.glGetInteger(35053);
         int prevRow = GL11.glGetInteger(3330);
         int prevSkipR = GL11.glGetInteger(3331);
         int prevSkipP = GL11.glGetInteger(3332);
         int prevAlign = GL11.glGetInteger(3333);

         float out;
         try {
            MemoryStack st = MemoryStack.stackPush();

            float var12;
            try {
               if (probeFbo == 0) {
                  probeFbo = GL30.glGenFramebuffers();
               }

               GL30.glBindFramebuffer(36008, probeFbo);
               GL30.glFramebufferTexture2D(36008, 36096, 3553, depth.method_68427(), 0);
               GL11.glReadBuffer(0);
               GL15.glBindBuffer(35051, 0);
               GL11.glPixelStorei(3330, 0);
               GL11.glPixelStorei(3331, 0);
               GL11.glPixelStorei(3332, 0);
               GL11.glPixelStorei(3333, 4);
               FloatBuffer outx = st.mallocFloat(1);
               GL11.glReadPixels(x, y, 1, 1, 6402, 5126, outx);
               var12 = outx.get(0);
            } catch (Throwable var19) {
               if (st != null) {
                  try {
                     st.close();
                  } catch (Throwable var18) {
                     var19.addSuppressed(var18);
                  }
               }

               throw var19;
            }

            if (st != null) {
               st.close();
            }

            return var12;
         } catch (Throwable var20) {
            out = 1.0F;
         } finally {
            GL30.glBindFramebuffer(36008, prevRead);
            GL15.glBindBuffer(35051, prevPack);
            GL11.glPixelStorei(3330, prevRow);
            GL11.glPixelStorei(3331, prevSkipR);
            GL11.glPixelStorei(3332, prevSkipP);
            GL11.glPixelStorei(3333, prevAlign);
         }

         return out;
      } else {
         return 1.0F;
      }
   }

   private static void fail(Throwable t) {
      failed = true;
      AnchurClient.LOGGER.warn("View Model glow turned off: it could not run on this graphics driver", t);
   }

   private static void setCap(int cap, boolean on) {
      if (on) {
         GL11.glEnable(cap);
      } else {
         GL11.glDisable(cap);
      }
   }

   private static void attachMain(int id) {
      GL30.glBindFramebuffer(36160, mainFbo);
      GL30.glFramebufferTexture2D(36160, 36064, 3553, id, 0);
   }

   private static void blit(int from, int to) {
      GL30.glBindFramebuffer(36008, from);
      GL30.glBindFramebuffer(36009, to);
      GL30.glBlitFramebuffer(0, 0, w, h, 0, 0, w, h, 16384, 9728);
   }

   private static void resize(int tw, int th) {
      if (curTex != 0) {
         GL11.glDeleteTextures(curTex);
      }

      if (beforeTex != 0) {
         GL11.glDeleteTextures(beforeTex);
      }

      if (curFbo != 0) {
         GL30.glDeleteFramebuffers(curFbo);
      }

      if (beforeFbo != 0) {
         GL30.glDeleteFramebuffers(beforeFbo);
      }

      w = tw;
      h = th;
      curTex = texture();
      beforeTex = texture();
      curFbo = fboFor(curTex);
      beforeFbo = fboFor(beforeTex);
   }

   private static int texture() {
      int t = GL11.glGenTextures();
      GL11.glBindTexture(3553, t);
      GL11.glTexImage2D(3553, 0, 32856, w, h, 0, 6408, 5121, (ByteBuffer)null);
      GL11.glTexParameteri(3553, 10241, 9729);
      GL11.glTexParameteri(3553, 10240, 9729);
      GL11.glTexParameteri(3553, 10242, 33071);
      GL11.glTexParameteri(3553, 10243, 33071);
      return t;
   }

   private static int fboFor(int tex) {
      int fbo = GL30.glGenFramebuffers();
      GL30.glBindFramebuffer(36160, fbo);
      GL30.glFramebufferTexture2D(36160, 36064, 3553, tex, 0);
      int status = GL30.glCheckFramebufferStatus(36160);
      if (status != 36053) {
         throw new IllegalStateException("framebuffer incomplete: " + status);
      } else {
         return fbo;
      }
   }

   private static void init() {
      int vs = shader(35633, "#version 150\nin vec2 pos;\nout vec2 uv;\nvoid main() { uv = pos * 0.5 + 0.5; gl_Position = vec4(pos, 0.0, 1.0); }\n");
      int fs = shader(
         35632,
         "#version 150\nuniform sampler2D cur;     // world + hand\nuniform sampler2D before;  // world only\nuniform sampler2D depth;   // < 1 where the hand is\nuniform vec2 res;\nuniform float time, inten, radius;\nuniform int mode;\nuniform vec3 c1, c2;\nin vec2 uv;\nout vec4 outColor;\n\nconst float TAU = 6.2831853;\n\nfloat hand(vec2 p) {\n    if (p.x < 0.0 || p.y < 0.0 || p.x > 1.0 || p.y > 1.0) return 0.0;\n    return texture(depth, p).r < 0.99999 ? 1.0 : 0.0;\n}\n// how much hand is around p within r pixels (0..1), for glows\nfloat halo(vec2 p, float r) {\n    float s = 0.0, wsum = 0.0;\n    for (int k = 1; k <= 3; k++) {\n        float f = float(k) / 3.0, wt = 1.0 - f * 0.65;\n        for (int i = 0; i < 12; i++) {\n            float a = TAU * (float(i) + 0.5 * float(k)) / 12.0;\n            s += hand(p + vec2(cos(a), sin(a)) * r * f / res) * wt;\n            wsum += wt;\n        }\n    }\n    return s / wsum;\n}\n// 1 if any hand pixel within r pixels\nfloat near(vec2 p, float r) {\n    float m = 0.0;\n    for (int i = 0; i < 12; i++) {\n        float a = TAU * float(i) / 12.0;\n        m = max(m, hand(p + vec2(cos(a), sin(a)) * r / res));\n    }\n    return m;\n}\n// for a hand pixel: how close to the hand's edge (0 inside .. 1 at the edge)\nfloat rim(vec2 p, float r) {\n    float s = 0.0;\n    for (int i = 0; i < 8; i++) {\n        float a = TAU * float(i) / 8.0;\n        s += hand(p + vec2(cos(a), sin(a)) * r / res);\n    }\n    return 1.0 - s / 8.0;\n}\nfloat hash(vec2 p) { return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453); }\nfloat noise(vec2 p) {\n    vec2 i = floor(p), f = fract(p);\n    f = f * f * (3.0 - 2.0 * f);\n    return mix(mix(hash(i), hash(i + vec2(1, 0)), f.x), mix(hash(i + vec2(0, 1)), hash(i + vec2(1, 1)), f.x), f.y);\n}\nfloat fbm(vec2 p) {\n    float v = 0.0, a = 0.5;\n    for (int i = 0; i < 5; i++) { v += a * noise(p); p = p * 2.03 + 17.1; a *= 0.5; }\n    return v;\n}\nvec3 hsv(float h, float s, float v) {\n    vec3 k = clamp(abs(fract(h + vec3(0.0, 2.0 / 3.0, 1.0 / 3.0)) * 6.0 - 3.0) - 1.0, 0.0, 1.0);\n    return v * mix(vec3(1.0), k, s);\n}\nfloat luma(vec3 c) { return dot(c, vec3(0.299, 0.587, 0.114)); }\nvec3 glow(vec3 base, vec3 c, float g) { g = clamp(g, 0.0, 1.5); return mix(base, c, clamp(g * 0.55, 0.0, 0.85)) + c * g * 0.45; }\n// glow strength around the hand: about the distance to the nearest hand pixel, 1 at the edge .. 0 at r pixels\nfloat glowAt(vec2 p, float r) {\n    for (int k = 1; k <= 8; k++) {\n        float rr = r * float(k) / 8.0;\n        for (int i = 0; i < 12; i++) {\n            float a = TAU * (float(i) + 0.5 * float(k & 1)) / 12.0;\n            if (hand(p + vec2(cos(a), sin(a)) * rr / res) > 0.5) { float g = 1.0 - (float(k) - 1.0) / 8.0; return pow(g, 1.25) * 1.25; }\n        }\n    }\n    return 0.0;\n}\n\nvoid main() {\n    float sc = res.y / 1080.0;\n    float R = max(2.0, radius * sc);\n    float M = hand(uv);\n    vec3 col = texture(cur, uv).rgb;\n    vec3 bg = texture(before, uv).rgb;\n    float L = luma(col);\n    float t = time;\n    vec3 o = col;\n\n    if (mode == 0) { // Glow\n        float pulse = 0.85 + 0.15 * sin(t * 3.0);\n        if (M > 0.5) {\n            float e = rim(uv, R * 0.25);\n            o = col * (1.0 + 0.15 * inten) + c1 * e * 1.4 * inten;\n        } else {\n            o = glow(col, c1, glowAt(uv, R) * inten * pulse);\n        }\n    }\n    outColor = vec4(o, 1.0);\n}\n"
      );
      program = GL20.glCreateProgram();
      GL20.glAttachShader(program, vs);
      GL20.glAttachShader(program, fs);
      GL20.glBindAttribLocation(program, 0, "pos");
      GL20.glLinkProgram(program);
      if (GL20.glGetProgrami(program, 35714) == 0) {
         throw new IllegalStateException(GL20.glGetProgramInfoLog(program));
      } else {
         GL20.glDeleteShader(vs);
         GL20.glDeleteShader(fs);
         uCur = GL20.glGetUniformLocation(program, "cur");
         uBefore = GL20.glGetUniformLocation(program, "before");
         uDepth = GL20.glGetUniformLocation(program, "depth");
         uRes = GL20.glGetUniformLocation(program, "res");
         uTime = GL20.glGetUniformLocation(program, "time");
         uInten = GL20.glGetUniformLocation(program, "inten");
         uRadius = GL20.glGetUniformLocation(program, "radius");
         uMode = GL20.glGetUniformLocation(program, "mode");
         uC1 = GL20.glGetUniformLocation(program, "c1");
         uC2 = GL20.glGetUniformLocation(program, "c2");
         int prevVao = GL11.glGetInteger(34229);
         int prevBuf = GL11.glGetInteger(34964);
         vao = GL30.glGenVertexArrays();
         vbo = GL15.glGenBuffers();
         GL30.glBindVertexArray(vao);
         GL15.glBindBuffer(34962, vbo);
         MemoryStack st = MemoryStack.stackPush();

         try {
            FloatBuffer fb = st.floats(new float[]{-1.0F, -1.0F, 3.0F, -1.0F, -1.0F, 3.0F});
            GL15.glBufferData(34962, fb, 35044);
         } catch (Throwable var8) {
            if (st != null) {
               try {
                  st.close();
               } catch (Throwable var7) {
                  var8.addSuppressed(var7);
               }
            }

            throw var8;
         }

         if (st != null) {
            st.close();
         }

         GL20.glEnableVertexAttribArray(0);
         GL20.glVertexAttribPointer(0, 2, 5126, false, 8, 0L);
         GL30.glBindVertexArray(prevVao);
         GL15.glBindBuffer(34962, prevBuf);
         mainFbo = GL30.glGenFramebuffers();
      }
   }

   private static int shader(int type, String src) {
      int s = GL20.glCreateShader(type);
      GL20.glShaderSource(s, src);
      GL20.glCompileShader(s);
      if (GL20.glGetShaderi(s, 35713) == 0) {
         throw new IllegalStateException(GL20.glGetShaderInfoLog(s));
      } else {
         return s;
      }
   }
}
