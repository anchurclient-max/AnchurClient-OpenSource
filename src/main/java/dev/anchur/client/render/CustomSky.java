package dev.anchur.client.render;

import dev.anchur.client.AnchurClient;
import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Modules;
import dev.anchur.client.ui.Theme;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.EndMain;
import net.minecraft.class_10868;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_5636;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.system.MemoryStack;

public final class CustomSky {
   public static final String[] STYLES = new String[]{
      "Nebula Drift",
      "Amethyst Frost",
      "Event Horizon",
      "Royal Core",
      "Magenta Nova",
      "Synthwave Sunset",
      "Aurora Night",
      "Dreamy Clouds",
      "Blood Moon",
      "Aurora Veil",
      "Silk Waves",
      "Neon Pulse"
   };
   public static final String[] COLOURS = new String[]{"Original", "Theme", "Custom"};
   private static final int SPACE = 9;
   private static final String[] TINTED = new String[]{"aurora_veil", "silk_waves", "neon_pulse"};
   private static final int[] TINTED_COLOUR = new int[]{-11665488, -5210881, -45096};
   private static final float[] TINTED_INTENSITY = new float[]{0.03F, 0.004F, 0.02F};
   private static final Matrix4f VIEW = new Matrix4f();
   private static final Matrix4f PROJ = new Matrix4f();
   private static boolean captured;
   private static final int[] programs = new int[STYLES.length];
   private static final long[] failedUntil = new long[STYLES.length];
   private static int vao;
   private static int fbo;
   private static int noiseTex;
   private static boolean warned;
   private static float fade;
   private static int style = -1;
   private static int prevStyle;
   private static float styleMix = 1.0F;
   private static long lastNanos;
   private static float clock;
   private static final String HEADER = "uniform sampler2D viceDepth;\nuniform mat4 viceInvProj, viceInvView;\nuniform float viceAlpha, viceHorizon, viceFogStart, viceFogEnd, viceDaylight, viceRain, viceTint;\nuniform vec3 viceColor;\nin vec2 viceUv;\nout vec4 fragColor;\n";
   private static final String MAIN = "\nvec3 viceView(vec2 q, float depth) { vec4 p = viceInvProj * vec4(q * 2. - 1., depth * 2. - 1., 1.); return p.xyz / p.w; }\n\nvoid main() {\n    float depth = texelFetch(viceDepth, ivec2(gl_FragCoord.xy), 0).r;\n    vec3 dir = normalize(mat3(viceInvView) * viceView(viceUv, .99999));\n    float px = length(fwidth(dir));\n    viceDeriv(dFdx(dir), dFdy(dir));\n    float a = viceAlpha;\n    if (depth < .999999) {\n        if (viceHorizon <= 0.) discard;\n        a *= smoothstep(viceFogStart, viceFogEnd, length(viceView(viceUv, depth))) * viceHorizon;\n        if (a <= .002) discard;\n    }\n    vec3 c = skyColor(dir, px);\n    float l = dot(c, vec3(.299, .587, .114));\n    c = mix(c, viceColor * l * 1.6, viceTint);\n    c *= viceDaylight;\n    c = mix(c, vec3(dot(c, vec3(.333))) * .7, viceRain * .6);\n    fragColor = vec4(clamp(c, 0., 1.), a);\n}\n";

   public static void register() {
      WorldRenderEvents.END_MAIN.register((EndMain)ctx -> {
         boolean have = captured;
         captured = false;
         if (have) {
            render();
         }
      });
   }

   public static void capture(Matrix4f view, Matrix4f projection) {
      VIEW.set(view);
      PROJ.set(projection);
      captured = true;
   }

   private static void render() {
      class_310 mc = class_310.method_1551();
      long now = System.nanoTime();
      float dt = lastNanos == 0L ? 0.0F : Math.min(0.1F, (float)(now - lastNanos) / 1.0E9F);
      lastNanos = now;
      clock = (clock + dt * Settings.skySpeed) % 20000.0F;
      boolean want = Modules.CUSTOM_SKY.isEnabled() && mc.field_1687 != null && mc.field_1724 != null && !mc.field_1687.method_8597().comp_643();
      if (want) {
         class_5636 fog = mc.field_1773.method_19418().method_19334();
         if (fog == class_5636.field_27885 || fog == class_5636.field_27887) {
            want = false;
         }
      }

      fade = want ? Math.min(1.0F, fade + dt * 2.5F) : Math.max(0.0F, fade - dt * 2.5F);
      int target = Math.max(0, Math.min(STYLES.length - 1, Settings.skyStyle));
      if (style < 0) {
         prevStyle = target;
         style = target;
      }

      if (target != style) {
         prevStyle = style;
         style = target;
         styleMix = 0.0F;
      }

      styleMix = Math.min(1.0F, styleMix + dt / 0.9F);
      if (!(fade <= 0.001F) && !(Settings.skyOpacity <= 0.0F) && mc.field_1687 != null) {
         class_276 main = mc.method_1522();
         if (main.method_30277() instanceof class_10868 color && main.method_30278() instanceof class_10868 depth) {
            if (main.field_1482 >= 2 && main.field_1481 >= 2) {
               try {
                  MemoryStack stack = MemoryStack.stackPush();

                  label336: {
                     try {
                        int oldProgram = GL33C.glGetInteger(35725);
                        int oldVao = GL33C.glGetInteger(34229);
                        int oldRead = GL33C.glGetInteger(36010);
                        int oldDraw = GL33C.glGetInteger(36006);
                        int oldActive = GL33C.glGetInteger(34016);
                        GL33C.glActiveTexture(33986);
                        int oldTex2 = GL33C.glGetInteger(32873);
                        int oldSampler2 = GL33C.glGetInteger(35097);
                        GL33C.glActiveTexture(33985);
                        int oldTex1 = GL33C.glGetInteger(32873);
                        int oldSampler1 = GL33C.glGetInteger(35097);
                        IntBuffer vp = stack.mallocInt(4);
                        GL33C.glGetIntegerv(2978, vp);
                        boolean depthTest = GL33C.glIsEnabled(2929);
                        boolean blend = GL33C.glIsEnabled(3042);
                        boolean cull = GL33C.glIsEnabled(2884);
                        boolean scissor = GL33C.glIsEnabled(3089);
                        boolean stencil = GL33C.glIsEnabled(2960);
                        boolean depthMask = GL33C.glGetBoolean(2930);
                        ByteBuffer cm = stack.malloc(4);
                        GL33C.glGetBooleanv(3107, cm);
                        int srcRgb = GL33C.glGetInteger(32969);
                        int dstRgb = GL33C.glGetInteger(32968);
                        int srcA = GL33C.glGetInteger(32971);
                        int dstA = GL33C.glGetInteger(32970);
                        int eqRgb = GL33C.glGetInteger(32777);
                        int eqA = GL33C.glGetInteger(34877);
                        GL33C.glBindTexture(3553, depth.method_68427());
                        int oldCompare = GL33C.glGetTexParameteri(3553, 34892);

                        try {
                           int show = program(style);
                           int before = styleMix < 1.0F && prevStyle != style ? program(prevStyle) : 0;
                           if (show == 0) {
                              break label336;
                           }

                           if (vao == 0) {
                              vao = GL33C.glGenVertexArrays();
                           }

                           if (fbo == 0) {
                              fbo = GL33C.glGenFramebuffers();
                           }

                           if (noiseTex == 0) {
                              noiseTex = noiseTexture();
                           }

                           GL33C.glBindFramebuffer(36009, fbo);
                           GL33C.glFramebufferTexture2D(36009, 36064, 3553, color.method_68427(), 0);
                           if (GL33C.glCheckFramebufferStatus(36009) != 36053) {
                              throw new IllegalStateException("sky framebuffer incomplete");
                           }

                           GL33C.glViewport(0, 0, main.field_1482, main.field_1481);
                           GL33C.glTexParameteri(3553, 34892, 0);
                           GL33C.glBindSampler(1, 0);
                           GL33C.glActiveTexture(33986);
                           GL33C.glBindTexture(3553, noiseTex);
                           GL33C.glBindSampler(2, 0);
                           GL33C.glDisable(2929);
                           GL33C.glDisable(2884);
                           GL33C.glDisable(3089);
                           GL33C.glDisable(2960);
                           GL33C.glDepthMask(false);
                           GL33C.glColorMask(true, true, true, false);
                           GL33C.glEnable(3042);
                           GL33C.glBlendEquation(32774);
                           GL33C.glBlendFuncSeparate(770, 771, 0, 1);
                           GL33C.glBindVertexArray(vao);
                           if (before != 0) {
                              GL33C.glUseProgram(before);
                              uniforms(mc, stack, main, before, prevStyle, 1.0F);
                              GL33C.glDrawArrays(4, 0, 3);
                           }

                           GL33C.glUseProgram(show);
                           uniforms(mc, stack, main, show, style, before != 0 ? smooth(styleMix) : 1.0F);
                           GL33C.glDrawArrays(4, 0, 3);
                        } finally {
                           GL33C.glActiveTexture(33986);
                           GL33C.glBindTexture(3553, oldTex2);
                           GL33C.glBindSampler(2, oldSampler2);
                           GL33C.glActiveTexture(33985);
                           GL33C.glBindTexture(3553, depth.method_68427());
                           GL33C.glTexParameteri(3553, 34892, oldCompare);
                           GL33C.glBindTexture(3553, oldTex1);
                           GL33C.glBindSampler(1, oldSampler1);
                           GL33C.glActiveTexture(oldActive);
                           GL33C.glUseProgram(oldProgram);
                           GL33C.glBindVertexArray(oldVao);
                           GL33C.glBindFramebuffer(36008, oldRead);
                           GL33C.glBindFramebuffer(36009, oldDraw);
                           GL33C.glViewport(vp.get(0), vp.get(1), vp.get(2), vp.get(3));
                           set(2929, depthTest);
                           set(3042, blend);
                           set(2884, cull);
                           set(3089, scissor);
                           set(2960, stencil);
                           GL33C.glDepthMask(depthMask);
                           GL33C.glColorMask(cm.get(0) != 0, cm.get(1) != 0, cm.get(2) != 0, cm.get(3) != 0);
                           GL33C.glBlendFuncSeparate(srcRgb, dstRgb, srcA, dstA);
                           GL33C.glBlendEquationSeparate(eqRgb, eqA);
                        }
                     } catch (Throwable var43) {
                        if (stack != null) {
                           try {
                              stack.close();
                           } catch (Throwable var41) {
                              var43.addSuppressed(var41);
                           }
                        }

                        throw var43;
                     }

                     if (stack != null) {
                        stack.close();
                     }

                     return;
                  }

                  if (stack != null) {
                     stack.close();
                  }

                  return;
               } catch (RuntimeException var44) {
                  if (!warned) {
                     warned = true;
                     AnchurClient.LOGGER.error("Anchur Client: custom sky could not render", var44);
                  }
               }
            }
         }
      }
   }

   private static void uniforms(class_310 mc, MemoryStack stack, class_276 main, int program, int sky, float mix) {
      GL33C.glUniform1i(loc(program, "viceDepth"), 1);
      GL33C.glUniform1i(loc(program, "NoiseTex"), 2);
      GL33C.glUniform1i(loc(program, "SkinAtlas"), 2);
      mat(stack, loc(program, "viceInvProj"), new Matrix4f(PROJ).invert());
      mat(stack, loc(program, "viceInvView"), new Matrix4f(VIEW).invert());
      GL33C.glUniform1f(loc(program, "viceAlpha"), Settings.skyOpacity * smooth(fade) * mix);
      GL33C.glUniform1f(loc(program, "viceHorizon"), PotatoMode.noFog() ? 0.0F : Settings.skyHorizonBlend);
      float far = mc.field_1690.method_38521() * 16.0F;
      GL33C.glUniform1f(loc(program, "viceFogStart"), far * 0.45F);
      GL33C.glUniform1f(loc(program, "viceFogEnd"), far * 0.98F);
      GL33C.glUniform1f(loc(program, "viceDaylight"), daylight(mc));
      GL33C.glUniform1f(
         loc(program, "viceRain"), Settings.skyWeather ? Math.min(1.0F, mc.field_1687.method_8430(1.0F) * 0.7F + mc.field_1687.method_8478(1.0F) * 0.3F) : 0.0F
      );

      int rgb = switch (Settings.skyColorMode) {
         case 1 -> Theme.primary;
         case 2 -> Settings.skyColor;
         default -> sky >= 9 ? TINTED_COLOUR[sky - 9] : -1;
      };
      float r = (rgb >> 16 & 0xFF) / 255.0F;
      float g = (rgb >> 8 & 0xFF) / 255.0F;
      float b = (rgb & 0xFF) / 255.0F;
      if (sky < 9) {
         GL33C.glUniform3f(loc(program, "viceColor"), r, g, b);
         GL33C.glUniform1f(loc(program, "viceTint"), Settings.skyColorMode == 0 ? 0.0F : 0.75F);
         GL33C.glUniform4f(loc(program, "Params"), clock, 1.0F, Settings.skyBrightness, Math.max(3, Math.min(8, Settings.skyQuality)));
         GL33C.glUniform4f(
            loc(program, "Toggles"),
            Settings.skyShootingStars ? 1.0F : 0.0F,
            Settings.skyShips ? 1.0F : 0.0F,
            Settings.skyStars,
            Settings.skyComets ? 1.0F : 0.0F
         );
         GL33C.glUniform4f(loc(program, "Anim"), clock * 0.004F, clock, clock, Settings.skySatellites ? 1.0F : 0.0F);
         GL33C.glUniform4f(loc(program, "Event"), 0.0F, 0.0F, 0.0F, 0.0F);
      } else {
         GL33C.glUniform3f(loc(program, "viceColor"), r, g, b);
         GL33C.glUniform1f(loc(program, "viceTint"), 0.0F);
         GL33C.glUniform3f(loc(program, "uColor"), r, g, b);
         GL33C.glUniform1f(loc(program, "uTime"), clock);
         GL33C.glUniform1f(loc(program, "uSpeed"), 1.0F);
         GL33C.glUniform1f(loc(program, "uScale"), 5.0F);
         GL33C.glUniform1f(loc(program, "uIntensity"), TINTED_INTENSITY[sky - 9] * Settings.skyBrightness);
      }
   }

   private static float daylight(class_310 mc) {
      if (Settings.skyDayNight && mc.field_1687.method_8597().comp_642()) {
         double t = Math.floorMod(mc.field_1687.method_8532(), 24000L) / 24000.0;
         double sun = Math.sin(t * Math.PI * 2.0);
         float day = (float)Math.max(0.0, Math.min(1.0, sun * 2.5 + 0.5));
         return 0.38F + 0.62F * day;
      } else {
         return 1.0F;
      }
   }

   private static float smooth(float x) {
      return x * x * (3.0F - 2.0F * x);
   }

   private static void set(int cap, boolean on) {
      if (on) {
         GL33C.glEnable(cap);
      } else {
         GL33C.glDisable(cap);
      }
   }

   private static int loc(int program, String name) {
      return GL33C.glGetUniformLocation(program, name);
   }

   private static void mat(MemoryStack stack, int loc, Matrix4f m) {
      GL33C.glUniformMatrix4fv(loc, false, m.get(stack.mallocFloat(16)));
   }

   private static int program(int sky) {
      if (programs[sky] != 0) {
         return programs[sky];
      } else if (System.nanoTime() < failedUntil[sky]) {
         return 0;
      } else {
         try {
            programs[sky] = compile(sky);
         } catch (RuntimeException var2) {
            failedUntil[sky] = System.nanoTime() + 10000000000L;
            AnchurClient.LOGGER.error("Anchur Client: sky {} could not be built", STYLES[sky], var2);
         }

         return programs[sky];
      }
   }

   private static int compile(int sky) {
      String file = sky < 9 ? "space" : TINTED[sky - 9];

      String body;
      try (InputStream in = CustomSky.class.getResourceAsStream("/assets/anchurclient/sky/" + file + ".fsh")) {
         if (in == null) {
            throw new IllegalStateException("missing sky shader " + file);
         }

         body = new String(in.readAllBytes(), StandardCharsets.UTF_8);
      } catch (IOException var17) {
         throw new IllegalStateException(var17);
      }

      String fragment = "#version 330 core\n#define SKY "
         + (sky < 9 ? sky : 0)
         + "\nuniform sampler2D viceDepth;\nuniform mat4 viceInvProj, viceInvView;\nuniform float viceAlpha, viceHorizon, viceFogStart, viceFogEnd, viceDaylight, viceRain, viceTint;\nuniform vec3 viceColor;\nin vec2 viceUv;\nout vec4 fragColor;\n"
         + body
         + "\nvec3 viceView(vec2 q, float depth) { vec4 p = viceInvProj * vec4(q * 2. - 1., depth * 2. - 1., 1.); return p.xyz / p.w; }\n\nvoid main() {\n    float depth = texelFetch(viceDepth, ivec2(gl_FragCoord.xy), 0).r;\n    vec3 dir = normalize(mat3(viceInvView) * viceView(viceUv, .99999));\n    float px = length(fwidth(dir));\n    viceDeriv(dFdx(dir), dFdy(dir));\n    float a = viceAlpha;\n    if (depth < .999999) {\n        if (viceHorizon <= 0.) discard;\n        a *= smoothstep(viceFogStart, viceFogEnd, length(viceView(viceUv, depth))) * viceHorizon;\n        if (a <= .002) discard;\n    }\n    vec3 c = skyColor(dir, px);\n    float l = dot(c, vec3(.299, .587, .114));\n    c = mix(c, viceColor * l * 1.6, viceTint);\n    c *= viceDaylight;\n    c = mix(c, vec3(dot(c, vec3(.333))) * .7, viceRain * .6);\n    fragColor = vec4(clamp(c, 0., 1.), a);\n}\n";
      int vs = shader(
         35633,
         "#version 330 core\nout vec2 viceUv;\nvoid main() { vec2 p = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2); viceUv = p; gl_Position = vec4(p * 2. - 1., 0., 1.); }\n"
      );
      int fs = 0;
      int p = 0;

      int var8;
      try {
         fs = shader(35632, fragment);
         p = GL33C.glCreateProgram();
         GL33C.glAttachShader(p, vs);
         GL33C.glAttachShader(p, fs);
         GL33C.glLinkProgram(p);
         if (GL33C.glGetProgrami(p, 35714) == 0) {
            throw new IllegalStateException(GL33C.glGetProgramInfoLog(p));
         }

         int done = p;
         p = 0;
         var8 = done;
      } finally {
         if (p != 0) {
            GL33C.glDeleteProgram(p);
         }

         GL33C.glDeleteShader(vs);
         if (fs != 0) {
            GL33C.glDeleteShader(fs);
         }
      }

      return var8;
   }

   private static int noiseTexture() {
      int n = 256;
      ByteBuffer px = BufferUtils.createByteBuffer(n * n * 2);
      byte[] red = new byte[n * n];
      long s = -7046029254386353131L;

      for (int i = 0; i < red.length; i++) {
         long var11 = s ^ s << 13;
         long var12 = var11 ^ var11 >>> 7;
         s = var12 ^ var12 << 17;
         red[i] = (byte)(s >>> 56);
      }

      for (int y = 0; y < n; y++) {
         for (int x = 0; x < n; x++) {
            px.put(red[y * n + x]);
            px.put(red[(y - 17 & 0xFF) * n + (x - 37 & 0xFF)]);
         }
      }

      px.flip();
      int unpackBuffer = GL33C.glGetInteger(35055);
      int align = GL33C.glGetInteger(3317);
      int rowLength = GL33C.glGetInteger(3314);
      int skipRows = GL33C.glGetInteger(3315);
      int skipPixels = GL33C.glGetInteger(3316);
      GL33C.glBindBuffer(35052, 0);
      GL33C.glPixelStorei(3317, 1);
      GL33C.glPixelStorei(3314, 0);
      GL33C.glPixelStorei(3315, 0);
      GL33C.glPixelStorei(3316, 0);
      int tex = GL33C.glGenTextures();
      GL33C.glActiveTexture(33986);
      GL33C.glBindTexture(3553, tex);
      GL33C.glTexImage2D(3553, 0, 33323, n, n, 0, 33319, 5121, px);
      GL33C.glTexParameteri(3553, 10241, 9729);
      GL33C.glTexParameteri(3553, 10240, 9729);
      GL33C.glTexParameteri(3553, 10242, 10497);
      GL33C.glTexParameteri(3553, 10243, 10497);
      GL33C.glTexParameteri(3553, 33085, 0);
      GL33C.glBindBuffer(35052, unpackBuffer);
      GL33C.glPixelStorei(3317, align);
      GL33C.glPixelStorei(3314, rowLength);
      GL33C.glPixelStorei(3315, skipRows);
      GL33C.glPixelStorei(3316, skipPixels);
      return tex;
   }

   private static int shader(int type, String source) {
      int s = GL33C.glCreateShader(type);
      GL33C.glShaderSource(s, source);
      GL33C.glCompileShader(s);
      if (GL33C.glGetShaderi(s, 35713) == 0) {
         String log = GL33C.glGetShaderInfoLog(s);
         GL33C.glDeleteShader(s);
         throw new IllegalStateException(log);
      } else {
         return s;
      }
   }

   private CustomSky() {
   }
}
