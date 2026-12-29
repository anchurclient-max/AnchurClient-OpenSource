package dev.anchur.client.imgui;

import dev.anchur.client.AnchurClient;
import dev.anchur.client.config.Settings;
import java.nio.ByteBuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;

public final class Backdrop {
   private static int fboA;
   private static int fboB;
   private static int texA;
   private static int texB;
   private static int sharpFbo;
   private static int sharpTex;
   private static int w;
   private static int h;
   private static int fullW;
   private static int fullH;
   private static int program;
   private static int vao;
   private static int uDir;
   private static int uTex;
   private static boolean failed;
   private static boolean wanted;
   private static boolean wantedMenu;
   private static boolean ready;
   private static final int UNUSED = 32774;

   public static void request() {
      wanted = true;
   }

   public static void requestMenu() {
      wantedMenu = true;
   }

   public static int texture() {
      return ready && !failed ? texA : -1;
   }

   public static int sharpTexture() {
      return ready && !failed ? sharpTex : -1;
   }

   public static void capture(int screenW, int screenH) {
      boolean menu = wantedMenu;
      boolean want = wanted || menu;
      wanted = false;
      wantedMenu = false;
      if (want && !failed && screenW > 0 && screenH > 0) {
         try {
            int[] saved = save();

            try {
               setup(screenW, screenH);
               GL30.glBindFramebuffer(36008, 0);
               GL30.glBindFramebuffer(36009, sharpFbo);
               GL30.glBlitFramebuffer(0, 0, screenW, screenH, 0, 0, fullW, fullH, 16384, 9729);
               GL30.glBindFramebuffer(36008, sharpFbo);
               GL30.glBindFramebuffer(36009, fboA);
               GL30.glBlitFramebuffer(0, 0, fullW, fullH, 0, 0, w, h, 16384, 9729);
               GL11.glDisable(3042);
               GL11.glDisable(2929);
               GL11.glDisable(3089);
               GL11.glDisable(2884);
               GL11.glColorMask(true, true, true, true);
               GL20.glUseProgram(program);
               GL30.glBindVertexArray(vao);
               GL13.glActiveTexture(33984);
               GL20.glUniform1i(uTex, 0);
               GL11.glViewport(0, 0, w, h);
               if (Settings.frostUi) {
                  Math.max(Settings.glassBlur, 1.6F);
               }

               float strength = Math.max(0.0F, Settings.menuBlurStrength);
               float radius = Math.max(0.6F, Math.min(1.5F, strength * 0.9F));
               int passes = Math.max(1, Math.round(strength * 1.5F));

               for (int i = 0; i < passes; i++) {
                  float k = Math.min(1.6F, radius * (1.0F + i * 0.2F));
                  blurPass(texA, fboB, k / w, 0.0F);
                  blurPass(texB, fboA, 0.0F, k / h);
               }

               ready = true;
            } finally {
               restore(saved);
            }
         } catch (Throwable var15) {
            failed = true;
            ready = false;
            AnchurClient.LOGGER.error("Anchur Client: glass backdrop disabled", var15);
         }
      } else {
         ready = false;
      }
   }

   private static void blurPass(int src, int dst, float dx, float dy) {
      GL30.glBindFramebuffer(36160, dst);
      GL11.glBindTexture(3553, src);
      GL20.glUniform2f(uDir, dx, dy);
      GL11.glDrawArrays(4, 0, 3);
   }

   private static void setup(int sw, int sh) {
      if (program == 0) {
         program = compile();
         uDir = GL20.glGetUniformLocation(program, "Dir");
         uTex = GL20.glGetUniformLocation(program, "Src");
         int prevVao = GL11.glGetInteger(34229);
         vao = GL30.glGenVertexArrays();
         GL30.glBindVertexArray(prevVao);
      }

      int nw = Math.max(1, sw / 2);
      int nh = Math.max(1, sh / 2);
      int fw = Math.max(1, sw / 2);
      int fh = Math.max(1, sh / 2);
      if (nw != w || nh != h || fw != fullW || fh != fullH || fboA == 0) {
         destroyTargets();
         w = nw;
         h = nh;
         fullW = fw;
         fullH = fh;
         int prevTex = GL11.glGetInteger(32873);
         int prevFb = GL11.glGetInteger(36006);
         texA = tex(w, h);
         texB = tex(w, h);
         sharpTex = tex(fullW, fullH);
         fboA = fbo(texA);
         fboB = fbo(texB);
         sharpFbo = fbo(sharpTex);
         GL11.glBindTexture(3553, prevTex);
         GL30.glBindFramebuffer(36160, prevFb);
      }
   }

   private static int tex(int tw, int th) {
      int t = GL11.glGenTextures();
      GL11.glBindTexture(3553, t);
      GL11.glTexImage2D(3553, 0, 32856, tw, th, 0, 6408, 5121, (ByteBuffer)null);
      GL11.glTexParameteri(3553, 10241, 9729);
      GL11.glTexParameteri(3553, 10240, 9729);
      GL11.glTexParameteri(3553, 10242, 33071);
      GL11.glTexParameteri(3553, 10243, 33071);
      return t;
   }

   private static int fbo(int t) {
      int f = GL30.glGenFramebuffers();
      GL30.glBindFramebuffer(36160, f);
      GL30.glFramebufferTexture2D(36160, 36064, 3553, t, 0);
      return f;
   }

   private static void destroyTargets() {
      if (fboA != 0) {
         GL30.glDeleteFramebuffers(fboA);
         GL30.glDeleteFramebuffers(fboB);
         GL30.glDeleteFramebuffers(sharpFbo);
      }

      if (texA != 0) {
         GL11.glDeleteTextures(texA);
         GL11.glDeleteTextures(texB);
         GL11.glDeleteTextures(sharpTex);
      }

      sharpTex = 0;
      texB = 0;
      texA = 0;
      sharpFbo = 0;
      fboB = 0;
      fboA = 0;
   }

   private static int compile() {
      String vs = "#version 150\nout vec2 uv;\nvoid main() {\n    vec2 p = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);\n    uv = p;\n    gl_Position = vec4(p * 2.0 - 1.0, 0.0, 1.0);\n}\n";
      String fs = "#version 150\nuniform sampler2D Src;\nuniform vec2 Dir;\nin vec2 uv;\nout vec4 color;\nvoid main() {\n    // 9-tap gaussian using linear filtering (17 effective samples)\n    vec4 c = texture(Src, uv) * 0.1964825501511404;\n    c += texture(Src, uv + Dir * 1.411764705882353) * 0.2969069646728344;\n    c += texture(Src, uv - Dir * 1.411764705882353) * 0.2969069646728344;\n    c += texture(Src, uv + Dir * 3.2941176470588234) * 0.09447039785044732;\n    c += texture(Src, uv - Dir * 3.2941176470588234) * 0.09447039785044732;\n    c += texture(Src, uv + Dir * 5.176470588235294) * 0.010381362401148057;\n    c += texture(Src, uv - Dir * 5.176470588235294) * 0.010381362401148057;\n    color = vec4(c.rgb, 1.0);\n}\n";
      int v = shader(35633, vs);
      int f = shader(35632, fs);
      int p = GL20.glCreateProgram();
      GL20.glAttachShader(p, v);
      GL20.glAttachShader(p, f);
      GL30.glBindFragDataLocation(p, 0, "color");
      GL20.glLinkProgram(p);
      if (GL20.glGetProgrami(p, 35714) == 0) {
         throw new IllegalStateException("glass blur link: " + GL20.glGetProgramInfoLog(p));
      } else {
         GL20.glDeleteShader(v);
         GL20.glDeleteShader(f);
         return p;
      }
   }

   private static int shader(int type, String src) {
      int s = GL20.glCreateShader(type);
      GL20.glShaderSource(s, src);
      GL20.glCompileShader(s);
      if (GL20.glGetShaderi(s, 35713) == 0) {
         throw new IllegalStateException("glass blur shader: " + GL20.glGetShaderInfoLog(s));
      } else {
         return s;
      }
   }

   private static int[] save() {
      int[] vp = new int[4];
      GL11.glGetIntegerv(2978, vp);
      boolean[] mask = new boolean[4];
      ByteBuffer mb = BufferUtils.createByteBuffer(16);
      GL11.glGetBooleanv(3107, mb);

      for (int i = 0; i < 4; i++) {
         mask[i] = mb.get(i) != 0;
      }

      int active = GL11.glGetInteger(34016);
      GL13.glActiveTexture(33984);
      int tex0 = GL11.glGetInteger(32873);
      int sampler0 = GL11.glGetInteger(35097);
      GL33.glBindSampler(0, 0);
      return new int[]{
         GL11.glGetInteger(36006),
         GL11.glGetInteger(36010),
         GL11.glGetInteger(35725),
         GL11.glGetInteger(34229),
         active,
         tex0,
         vp[0],
         vp[1],
         vp[2],
         vp[3],
         GL11.glIsEnabled(3042) ? 1 : 0,
         GL11.glIsEnabled(2929) ? 1 : 0,
         GL11.glIsEnabled(3089) ? 1 : 0,
         GL11.glIsEnabled(2884) ? 1 : 0,
         mask[0] ? 1 : 0,
         mask[1] ? 1 : 0,
         mask[2] ? 1 : 0,
         mask[3] ? 1 : 0,
         GL11.glGetInteger(34964),
         sampler0
      };
   }

   private static void restore(int[] s) {
      GL30.glBindFramebuffer(36009, s[0]);
      GL30.glBindFramebuffer(36008, s[1]);
      GL20.glUseProgram(s[2]);
      GL30.glBindVertexArray(s[3]);
      GL15.glBindBuffer(34962, s[18]);
      GL13.glActiveTexture(33984);
      GL11.glBindTexture(3553, s[5]);
      GL33.glBindSampler(0, s[19]);
      GL13.glActiveTexture(s[4]);
      GL11.glViewport(s[6], s[7], s[8], s[9]);
      set(3042, s[10]);
      set(2929, s[11]);
      set(3089, s[12]);
      set(2884, s[13]);
      GL11.glColorMask(s[14] == 1, s[15] == 1, s[16] == 1, s[17] == 1);
   }

   private static void set(int cap, int on) {
      if (on == 1) {
         GL11.glEnable(cap);
      } else {
         GL11.glDisable(cap);
      }
   }

   private Backdrop() {
   }
}
