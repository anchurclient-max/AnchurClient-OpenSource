package dev.anchur.client.render;

import dev.anchur.client.AnchurClient;
import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Modules;
import dev.anchur.client.ui.Gfx;
import dev.anchur.client.ui.Theme;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2464;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_746;
import org.joml.Matrix4f;

public final class JumpEffects {
   public static final String[] STYLES = new String[]{"Ring + blocks", "Ring", "Blocks"};
   public static final String[] TRIGGERS = new String[]{"Jump + land", "Jump", "Land"};
   private static final List<JumpEffects.Burst> BURSTS = new ArrayList<>();
   private static class_1937 world;
   private static boolean grounded = true;
   private static int air;
   private static class_243 last = class_243.field_1353;
   private static final double WIDTH = 3.4;
   private static BooleanSupplier iris;
   private static final int SIDES = 72;

   public static void tick(class_310 mc) {
      class_746 p = mc.field_1724;
      if (p != null && mc.field_1687 != null && world == mc.field_1687) {
         boolean now = p.method_24828();
         boolean flying = p.method_31549().field_7479 || p.method_6128() || p.method_5765() || p.method_5799() || p.method_7325();
         boolean jumped = !flying && grounded && !now && p.method_18798().field_1351 > 0.0;
         boolean landed = !flying && !grounded && now && air >= 3;
         if (Modules.JUMP_EFFECTS.isEnabled() && (jumped && Settings.jumpTrigger != 2 || landed && Settings.jumpTrigger != 1)) {
            start(mc.field_1687, jumped ? last : p.method_73189());
         }

         if (now) {
            last = p.method_73189();
         }

         air = now ? 0 : air + 1;
         grounded = now;
      } else {
         BURSTS.clear();
         world = mc.field_1687;
         grounded = true;
         air = 0;
      }
   }

   private static void start(class_1937 level, class_243 at) {
      List<JumpEffects.Tile> tiles = Settings.jumpStyle == 1 ? List.of() : tiles(level, at, Settings.jumpRadius);

      while (BURSTS.size() >= 4) {
         BURSTS.remove(0);
      }

      BURSTS.add(new JumpEffects.Burst(at, System.nanoTime(), tiles, Settings.jumpStyle != 2));
   }

   private static List<JumpEffects.Tile> tiles(class_1937 level, class_243 at, float radius) {
      List<JumpEffects.Tile> out = new ArrayList<>();
      int r = (int)Math.ceil(radius);
      int cx = (int)Math.floor(at.field_1352);
      int cz = (int)Math.floor(at.field_1350);
      int y = (int)Math.floor(at.field_1351 + 0.01);

      for (int x = cx - r; x <= cx + r; x++) {
         for (int z = cz - r; z <= cz + r; z++) {
            if (!(Math.hypot(x + 0.5 - at.field_1352, z + 0.5 - at.field_1350) > radius)) {
               for (int up = 2; up >= -4; up--) {
                  class_2338 pos = new class_2338(x, y + up, z);
                  class_2680 state = level.method_8320(pos);
                  class_265 shape = state.method_26220(level, pos);
                  if (!shape.method_1110()) {
                     if (state.method_26217() != class_2464.field_11455
                        && level.method_8320(pos.method_10084()).method_26220(level, pos.method_10084()).method_1110()) {
                        class_238 b = shape.method_1107();
                        out.add(
                           new JumpEffects.Tile(
                              pos, state, x + b.field_1323, z + b.field_1321, x + b.field_1320, z + b.field_1324, pos.method_10264() + b.field_1325
                           )
                        );
                     }
                     break;
                  }
               }
            }
         }
      }

      return out;
   }

   static double strength(double distance, double t) {
      double p = (t - distance / Settings.jumpSpeed) * Settings.jumpSpeed / 3.4;
      return !(p <= 0.0) && !(p >= 1.0) ? Math.sin(p * Math.PI) * (1.0 - 0.6 * smooth((distance / Math.max(1.0F, Settings.jumpRadius) - 0.35) / 0.65)) : 0.0;
   }

   private static double smooth(double t) {
      t = Math.clamp(t, 0.0, 1.0);
      return t * t * (3.0 - 2.0 * t);
   }

   private static double tileTime() {
      return (Settings.jumpRadius + 0.7 + 3.4) / Settings.jumpSpeed;
   }

   public static void draw(class_4587 pose, class_11659 nodes, class_243 cam) {
      if (!BURSTS.isEmpty()) {
         class_310 mc = class_310.method_1551();
         long now = System.nanoTime();
         double longest = Math.max(tileTime(), (double)Settings.jumpDuration);
         BURSTS.removeIf(b -> (now - b.start) / 1.0E9 > longest);
         if (Modules.JUMP_EFFECTS.isEnabled() && mc.field_1687 != null && mc.field_1687 == world && !BURSTS.isEmpty()) {
            int rgb = 0xFF000000 | (Settings.jumpTheme ? Theme.primary : Settings.jumpColor);
            List<JumpEffects.Burst> list = List.copyOf(BURSTS);
            class_1937 level = mc.field_1687;
            nodes.method_73483(pose, shaderPack() ? class_12249.method_76003() : class_12249.method_76023(), (p, vc) -> {
               Matrix4f m = p.method_23761();

               for (int i = 0; i < list.size(); i++) {
                  JumpEffects.Burst b = list.get(i);
                  double t = (now - b.start) / 1.0E9;

                  for (JumpEffects.Tile tile : b.tiles) {
                     if (level.method_8320(tile.pos) == tile.state) {
                        tile(vc, m, tile, b.at, cam, t, 0.008 + i * 0.002, rgb);
                     }
                  }

                  if (b.ring && t < Settings.jumpDuration) {
                     ring(vc, m, b.at, cam, t / Settings.jumpDuration, 0.022 + i * 0.002, rgb);
                  }
               }
            });
         }
      }
   }

   public static boolean shaderPack() {
      if (iris == null) {
         iris = () -> false;
         if (FabricLoader.getInstance().isModLoaded("iris")) {
            try {
               Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
               Object it = api.getMethod("getInstance").invoke(null);
               Method inUse = api.getMethod("isShaderPackInUse");
               iris = () -> {
                  try {
                     return (Boolean)inUse.invoke(it);
                  } catch (ReflectiveOperationException var3x) {
                     return false;
                  }
               };
            } catch (LinkageError | ReflectiveOperationException var3) {
               AnchurClient.LOGGER.info("Anchur Client: no Iris API ({})", var3.toString());
            }
         }
      }

      return iris.getAsBoolean();
   }

   private static void tile(class_4588 vc, Matrix4f m, JumpEffects.Tile t, class_243 at, class_243 cam, double time, double lift, int rgb) {
      double[][] c = new double[][]{{t.x0, t.z0}, {t.x0, t.z1}, {t.x1, t.z1}, {t.x1, t.z0}};
      double[] k = new double[4];
      double most = 0.0;
      double bright = Settings.jumpBrightness / 100.0;

      for (int i = 0; i < 4; i++) {
         most = Math.max(most, k[i] = strength(Math.hypot(c[i][0] - at.field_1352, c[i][1] - at.field_1350), time) * bright);
      }

      if (!(most < 0.004)) {
         double mx = (t.x0 + t.x1) / 2.0;
         double mz = (t.z0 + t.z1) / 2.0;
         double far = Math.hypot(mx - cam.field_1352, mz - cam.field_1350);
         double line = Math.min(0.16, 0.04 + 0.004 * far);
         double[] in = new double[]{0.0, line, line, 0.34, 1.0};
         double[] a = new double[]{1.0, 0.9, 0.58, 0.34, 0.2};
         int hot = Gfx.lerpColor(rgb, -1, 0.45F);
         int[] col = new int[]{hot, hot, rgb, rgb, rgb};
         float y = (float)(t.y + lift - cam.field_1351);

         for (int s = 0; s < in.length - 1; s++) {
            if (in[s] != in[s + 1]) {
               for (int e = 0; e < 4; e++) {
                  int f = (e + 1) % 4;
                  put(vc, m, c[e], mx, mz, in[s], y, cam, col[s], a[s] * k[e]);
                  put(vc, m, c[f], mx, mz, in[s], y, cam, col[s], a[s] * k[f]);
                  put(vc, m, c[f], mx, mz, in[s + 1], y, cam, col[s + 1], a[s + 1] * k[f]);
                  put(vc, m, c[e], mx, mz, in[s + 1], y, cam, col[s + 1], a[s + 1] * k[e]);
               }
            }
         }
      }
   }

   private static void put(class_4588 vc, Matrix4f m, double[] c, double mx, double mz, double in, float y, class_243 cam, int rgb, double alpha) {
      vc.method_22918(m, (float)(c[0] + (mx - c[0]) * in - cam.field_1352), y, (float)(c[1] + (mz - c[1]) * in - cam.field_1350))
         .method_39415(Glow.shade(rgb, alpha));
   }

   private static void ring(class_4588 vc, Matrix4f m, class_243 at, class_243 cam, double t, double lift, int rgb) {
      double open = 1.0 - Math.pow(1.0 - Math.min(1.0, t * 1.15), 5.0);
      double r = Settings.jumpSize * (0.14 + 0.86 * open);
      double fade = 1.0 - smooth((t - 0.4) / 0.6);
      double w = Settings.jumpThickness * 0.011 * (0.5 + 0.5 * fade);
      int hot = Gfx.lerpColor(rgb, -1, 0.65F);
      double[] at2 = new double[]{0.0, r * 0.6, r - 9.0 * w, r - 3.0 * w, r - w, r, r + 2.0 * w, r + 6.0 * w, r + 13.0 * w};
      double[] a = new double[]{0.03, 0.08, 0.16, 0.46, 1.0, 1.0, 0.5, 0.18, 0.0};
      int[] col = new int[]{rgb, rgb, rgb, rgb, hot, hot, rgb, rgb, rgb};
      float x = (float)(at.field_1352 - cam.field_1352);
      float y = (float)(at.field_1351 + lift - cam.field_1351);
      float z = (float)(at.field_1350 - cam.field_1350);

      for (int s = 1; s < at2.length; s++) {
         at2[s] = Math.max(at2[s], at2[s - 1]);
      }

      for (int i = 0; i < 72; i++) {
         double u = i * Math.PI * 2.0 / 72.0;
         double v = (i + 1) * Math.PI * 2.0 / 72.0;
         float cu = (float)Math.cos(u);
         float su = (float)Math.sin(u);
         float cv = (float)Math.cos(v);
         float sv = (float)Math.sin(v);

         for (int s = 0; s + 1 < at2.length; s++) {
            float in = (float)at2[s];
            float out = (float)at2[s + 1];
            if (!(out - in < 1.0E-5F)) {
               int ci = Glow.shade(col[s], a[s] * fade);
               int co = Glow.shade(col[s + 1], a[s + 1] * fade);
               vc.method_22918(m, x + cu * in, y, z + su * in).method_39415(ci);
               vc.method_22918(m, x + cv * in, y, z + sv * in).method_39415(ci);
               vc.method_22918(m, x + cv * out, y, z + sv * out).method_39415(co);
               vc.method_22918(m, x + cu * out, y, z + su * out).method_39415(co);
            }
         }
      }
   }

   private JumpEffects() {
   }

   private record Burst(class_243 at, long start, List<JumpEffects.Tile> tiles, boolean ring) {
   }

   private record Tile(class_2338 pos, class_2680 state, double x0, double z0, double x1, double z1, double y) {
   }
}
