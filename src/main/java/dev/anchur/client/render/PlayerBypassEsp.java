package dev.anchur.client.render;

import dev.anchur.client.AnchurClient;
import dev.anchur.client.config.Settings;
import dev.anchur.client.playerbypass.PlayerBypass;
import dev.anchur.client.playerbypass.PlayerBypassModule;
import dev.anchur.client.playerbypass.PlayerMarks;
import dev.anchur.client.playerbypass.core.ChunkOdds;
import dev.anchur.client.playerbypass.core.PinpointSolver;
import dev.anchur.client.ui.Gfx;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.class_1923;
import net.minecraft.class_310;

public final class PlayerBypassEsp {
   private static boolean failed;
   private static final double KEPT_RANGE = 1500.0;
   private static final double[][] PERSON = new double[][]{
      arc(arc(null, 256.0, 65.0, 65.0, 0.0, 180.0), 256.0, 65.0, 65.0, 180.0, 360.0),
      arc(arc(new double[]{405.0, 214.0, 107.0, 214.0}, 162.0, 195.0, 55.0, 180.0, 270.0), 350.0, 195.0, 55.0, 270.0, 360.0),
      arc(new double[]{107.0, 214.0, 163.0, 214.0}, 135.0, 317.0, 28.0, 0.0, 180.0),
      arc(new double[]{349.0, 214.0, 405.0, 214.0}, 377.0, 317.0, 28.0, 0.0, 180.0),
      {182.0, 214.0, 330.0, 214.0, 330.0, 345.0, 182.0, 345.0},
      arc(new double[]{182.0, 345.0, 247.0, 345.0}, 214.5, 479.5, 32.5, 0.0, 180.0),
      arc(new double[]{265.0, 345.0, 330.0, 345.0}, 297.5, 479.5, 32.5, 0.0, 180.0)
   };
   private static final double ICON = 0.078125;
   private static final double[] HEAD = circle(256.0, 65.0, 65.0, 32);
   private static final double[] FIGURE = figure();
   private static final int STEPS = 14;

   public static void render() {
      PlayerBypass var0 = PlayerBypassModule.active();
      if (var0 != null && !failed) {
         float var1 = Gfx.alpha;

         try {
            draw(var0);
         } catch (RuntimeException var6) {
            failed = true;
            AnchurClient.LOGGER.error("Player Finder markers were turned off after an error", var6);
         } finally {
            Gfx.alpha = var1;
         }
      }
   }

   private static void draw(PlayerBypass finder) {
      Gfx.alpha = 1.0F;
      Set<Integer> drawn = new HashSet<>();
      List<int[]> live = new ArrayList<>();

      for (PlayerBypass.Area area : finder.areas()) {
         if (drawn.add(area.number())) {
            ChunkOdds.Odds odds = finder.odds(area.number());
            if (odds != null) {
               chunk(odds.bestX(), odds.bestZ(), odds.clear());
               live.add(new int[]{odds.bestX(), odds.bestZ()});
            } else {
               chunk((int)Math.floor(area.x()) >> 4, (int)Math.floor(area.z()) >> 4, false);
               live.add(new int[]{(int)Math.floor(area.x()) >> 4, (int)Math.floor(area.z()) >> 4});
            }
         }
      }

      for (PlayerMarks.Mark m : PlayerMarks.here(class_310.method_1551())) {
         if (!(Math.hypot(m.x() * 16 + 8 - WorldOverlay.camX(), m.z() * 16 + 8 - WorldOverlay.camZ()) > 1500.0)
            && live.stream().noneMatch(l -> PlayerMarks.near(m, l[0], l[1]))) {
            chunk(m.x(), m.z(), m.sure());
         }
      }

      PinpointSolver.SolverStatus status = finder.pinpointStatus();
      if (status != null && !status.k8da28a46f421335b() && status.k594e041130851835()) {
         double x = status.k58ef1ee498a8ffcd();
         double z = status.k73488f05cffbf831();
         int y = Settings.pbPlateY;
         WorldOverlay.line(x, y - 24, z, x, y + 72, z, -530776182, 2.0F);
      }
   }

   private static void chunk(int cx, int cz, boolean sure) {
      int y = Settings.pbPlateY;
      Set<Long> keys = new HashSet<>();

      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            keys.add(class_1923.method_8331(cx + dx, cz + dz));
         }
      }

      mark(keys, Settings.pbColor, sure ? 0.3F : 0.1F);
      rim(cx * 16 + 8, y, cz * 16 + 8, sure ? 1.0F : 0.6F);
      icon(cx * 16 + 8, y, cz * 16 + 8, sure ? 0.9F : 0.45F);
      spot(cx * 16 + 8, cz * 16 + 8, y);
   }

   private static double[] arc(double[] start, double x, double y, double radius, double from, double to) {
      int n = start == null ? 0 : start.length;
      int steps = 16;
      double[] out = new double[n + (steps + 1) * 2];
      if (n > 0) {
         System.arraycopy(start, 0, out, 0, n);
      }

      for (int i = 0; i <= steps; i++) {
         double a = Math.toRadians(from + (to - from) * i / steps);
         out[n + i * 2] = x + Math.cos(a) * radius;
         out[n + i * 2 + 1] = y + Math.sin(a) * radius;
      }

      return out;
   }

   private static double[] figure() {
      double[] p = arc(arc(null, 162.0, 195.0, 55.0, 180.0, 270.0), 350.0, 195.0, 55.0, 270.0, 360.0);
      p = arc(p, 377.0, 317.0, 28.0, 0.0, 180.0);
      p = arc(add(p, 349.0, 214.0, 330.0, 214.0), 297.5, 479.5, 32.5, 0.0, 180.0);
      p = arc(add(p, 265.0, 345.0, 247.0, 345.0), 214.5, 479.5, 32.5, 0.0, 180.0);
      return arc(add(p, 182.0, 214.0, 163.0, 214.0), 135.0, 317.0, 28.0, 0.0, 180.0);
   }

   private static double[] add(double[] p, double... more) {
      double[] out = Arrays.copyOf(p, p.length + more.length);
      System.arraycopy(more, 0, out, p.length, more.length);
      return out;
   }

   private static double[] circle(double x, double y, double radius, int n) {
      double[] out = new double[n * 2];

      for (int i = 0; i < n; i++) {
         out[i * 2] = x + Math.cos((Math.PI * 2) * i / n) * radius;
         out[i * 2 + 1] = y + Math.sin((Math.PI * 2) * i / n) * radius;
      }

      return out;
   }

   private static double[] grow(double[] p, double by) {
      int n = p.length / 2;
      double[] out = new double[p.length];

      for (int i = 0; i < n; i++) {
         int a = (i + n - 1) % n;
         int b = (i + 1) % n;
         double dx = p[b * 2] - p[a * 2];
         double dy = p[b * 2 + 1] - p[a * 2 + 1];
         double l = Math.max(1.0E-6, Math.hypot(dx, dy));
         out[i * 2] = p[i * 2] + dy / l * by;
         out[i * 2 + 1] = p[i * 2 + 1] - dx / l * by;
      }

      return out;
   }

   private static void light(Glow.Outline line, double reach, double strength, int tint) {
      Glow.light(line, reach, strength, tint, 14);
   }

   private static void icon(double x, double y, double z, float alpha) {
      double ax = x - WorldOverlay.camX();
      double az = z - WorldOverlay.camZ();
      double far = Math.hypot(ax, az);
      double ux = far < 0.01 ? 0.0 : ax / far;
      double uz = far < 0.01 ? -1.0 : az / far;
      double shine = alpha * Glow.breath();
      int rgb = 0xFF000000 | Settings.pbColor;
      int bright = (rgb >> 16 & 0xFF) * 3 + (rgb >> 8 & 0xFF) * 6 + (rgb & 0xFF);
      int tint = Glow.tint(Settings.pbColor);
      boolean dark = bright < 500;
      int top = Gfx.lerpColor(rgb, dark ? -1 : -16777216, dark ? 0.55F : 0.5F);
      int bottom = Gfx.lerpColor(rgb, dark ? -1 : -16777216, dark ? 0.25F : 0.78F);
      Glow.Outline round = by -> place(circle(256.0, 256.0, 1.0 + by, 48), x, y, z, ux, uz);
      light(round, 280.0, shine * 0.55, tint);
      long now = System.currentTimeMillis();

      for (int i = 0; i < 2; i++) {
         double t = (now % 4200L / 4200.0 + i / 2.0) % 1.0;
         double size = 50.0 + 225.0 * (1.0 - (1.0 - t) * (1.0 - t));
         double strength = alpha * 0.55 * Math.min(1.0, t * 4.0) * (1.0 - t) * (1.0 - t);
         Glow.Outline ring = by -> place(circle(256.0, 256.0, size + by, 64), x, y, z, ux, uz);
         light(ring, -Math.min(70.0, size - 2.0), strength, tint);
         light(ring, 14.0, strength, tint);
      }

      for (double[] line : new double[][]{HEAD, FIGURE}) {
         light(by -> place(grow(line, by), x, y, z, ux, uz), 75.0, shine, tint);
      }

      for (double[] part : PERSON) {
         int n = part.length / 2;
         int[] colors = new int[n];
         double sum = 0.0;

         for (int i = 0; i < n; i++) {
            colors[i] = Glow.shade(Gfx.lerpColor(top, bottom, (float)(part[i * 2 + 1] / 512.0)), alpha);
            sum += part[i * 2 + 1];
         }

         WorldOverlay.poly(place(part, x, y, z, ux, uz), colors, Glow.shade(Gfx.lerpColor(top, bottom, (float)(sum / n / 512.0)), alpha));
      }

      for (double[] line : new double[][]{HEAD, FIGURE}) {
         light(by -> place(grow(line, by), x, y, z, ux, uz), -24.0, shine * 0.7, tint);
      }
   }

   private static void rim(double x, double y, double z, float alpha) {
      if (!Settings.chunkFade && Settings.chunkGlow) {
         double shine = alpha * Glow.breath();
         light(by -> plate(x, y, z, by), 17.0, shine, Glow.tint(Settings.pbColor));
         light(by -> plate(x, y, z, by), -18.0, shine * 0.9, Glow.tint(Settings.pbColor));
      }
   }

   private static double[] plate(double x, double y, double z, double by) {
      double r = Math.clamp(Settings.chunkRoundness, 0.0F, 8.0F);
      double bend = Math.max(0.0, r + by);
      double side = 24.0 + by - bend;
      double[] out = new double[108];

      for (int c = 0; c < 4; c++) {
         double sx = c != 0 && c != 3 ? -1.0 : 1.0;
         double sz = c < 2 ? 1.0 : -1.0;

         for (int i = 0; i <= 8; i++) {
            double a = (Math.PI / 2) * (c + i / 8.0);
            int k = (c * 9 + i) * 3;
            out[k] = x + sx * side + Math.cos(a) * bend;
            out[k + 1] = y;
            out[k + 2] = z + sz * side + Math.sin(a) * bend;
         }
      }

      return out;
   }

   private static double[] place(double[] p, double x, double y, double z, double ux, double uz) {
      double[] out = new double[p.length / 2 * 3];

      for (int i = 0; i < p.length / 2; i++) {
         double right = (p[i * 2] - 256.0) * 0.078125;
         double up = (256.0 - p[i * 2 + 1]) * 0.078125;
         out[i * 3] = x - uz * right + ux * up;
         out[i * 3 + 1] = y;
         out[i * 3 + 2] = z + ux * right + uz * up;
      }

      return out;
   }

   private static void mark(Set<Long> var0, int var1, float var2) {
      if (!var0.isEmpty()) {
         WorldOverlay.roundedChunks(var0, Settings.pbPlateY, var1, var2, false, false);
      }
   }

   private static void spot(double x, double z, int y) {
      WorldOverlay.line(x, y - 64, z, x, 320.0, z, -1879048192 | Settings.pbColor & 16777215, 3.0F);
      WorldOverlay.line(x, y - 64, z, x, 320.0, z, -1056964609, 1.0F);
      if (Settings.pbTracer) {
         WorldOverlay.tracer(x, y, z, Settings.pbColor, 1.2F);
      }
   }

   private PlayerBypassEsp() {
   }
}
