package dev.anchur.client.ui;

import dev.anchur.client.AnchurClient;
import dev.anchur.client.config.Settings;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.FloatControl.Type;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_3419;

public final class Sounds {
   private static final float RATE = 44100.0F;
   private static final int POOL = 4;
   private static final Clip[][] CLIPS = new Clip[11][];
   private static final int[] NEXT = new int[11];
   private static boolean failed;
   private static final ExecutorService AUDIO = Executors.newSingleThreadExecutor(r -> {
      Thread t = new Thread(r, "Anchur-UI-Sounds");
      t.setDaemon(true);
      return t;
   });
   private static final double[][] MODES = new double[][]{
      {150.0, 70.0, 0.9}, {310.0, 95.0, 1.0}, {520.0, 120.0, 0.75}, {880.0, 170.0, 0.38}, {1450.0, 260.0, 0.16}, {2600.0, 420.0, 0.06}
   };

   public static void toggle(boolean on) {
      play(on ? 0 : 1);
   }

   public static void tick() {
      play(2);
   }

   public static void open() {
      play(6);
   }

   public static void close() {
      play(7);
   }

   public static void chunkFound() {
      play(9, 1.0F);
   }

   public static void staffNear() {
      play(10, 1.0F);
   }

   public static void hover() {
      play(8);
   }

   private static void play(int which) {
      if (Settings.creamySounds) {
         play(which, 1.0F);
      }
   }

   private static void play(int which, float gain) {
      if (!failed) {
         float vol;
         try {
            class_315 o = class_310.method_1551().field_1690;
            vol = o.method_1630(class_3419.field_15250) * o.method_1630(class_3419.field_61058);
         } catch (RuntimeException var4) {
            vol = 1.0F;
         }

          float volume = vol * gain;
          if (!(volume <= 0.001F)) {
            AUDIO.execute(() -> {
               try {
                  if (CLIPS[which] == null) {
                     AudioFormat fmt = new AudioFormat(44100.0F, 16, 1, true, false);
                     CLIPS[which] = new Clip[4];

                     for (int i = 0; i < 4; i++) {
                        long seed = which * 31L + i * 7L + 3L;

                        byte[] pcm = switch (which) {
                           case 0 -> key(1.0, 0.085, 0.45, 1.0, seed);
                           case 1 -> key(0.86, 0.095, 0.4, 0.95, seed);
                           default -> key(1.25, 0.0, 0.0, 0.55, seed);
                           case 3 -> key(0.95 + i % 3 * 0.06, 0.07, 0.38, 0.8, seed);
                           case 4 -> key(1.45, 0.05, 0.3, 0.6, seed);
                           case 5 -> key(1.8, 0.0, 0.0, 0.3, seed);
                           case 6 -> keys(new double[]{0.82, 1.08}, 0.075, 0.95, seed);
                           case 7 -> keys(new double[]{1.04, 0.78}, 0.07, 0.8, seed);
                           case 8 -> key(2.2, 0.0, 0.0, 0.14, seed);
                           case 9 -> mix(chime(new double[]{659.3, 830.6, 987.8, 1318.5}, 0.075, 0.55), 1.0, key(0.9, 0.0, 0.0, 0.7, seed), 0.8);
                           case 10 -> chime(new double[]{1174.7, 740.0, 1174.7, 740.0, 1174.7, 740.0}, 0.13, 0.95);
                        };
                        Clip c = AudioSystem.getClip();
                        c.open(fmt, pcm, 0, pcm.length);
                        CLIPS[which][i] = c;
                     }
                  }

                  Clip c = CLIPS[which][NEXT[which]];
                  NEXT[which] = (NEXT[which] + 1) % 4;
                  c.stop();
                  c.setFramePosition(0);
                  if (c.isControlSupported(Type.MASTER_GAIN)) {
                     FloatControl g = (FloatControl)c.getControl(Type.MASTER_GAIN);
                      float db = (float)(20.0 * Math.log10(Math.max(1.0E-4, (double)volume)));
                     g.setValue(Math.max(g.getMinimum(), Math.min(g.getMaximum(), db)));
                  }

                  c.start();
               } catch (Throwable var8) {
                  failed = true;
                  AnchurClient.LOGGER.warn("Anchur Client: UI sounds unavailable ({})", var8.toString());
               }
            });
         }
      }
   }

   private static byte[] key(double pitch, double releaseAt, double releaseLevel, double level, long seed) {
      Random rnd = new Random(seed);
      double seconds = releaseAt > 0.0 ? releaseAt + 0.06 : 0.07;
      int n = (int)(44100.0 * seconds);
      double[] mix = new double[n];
      strike(mix, 0, pitch * (0.97 + rnd.nextDouble() * 0.06), 1.0, rnd);
      if (releaseAt > 0.0) {
         strike(mix, (int)(releaseAt * 44100.0), pitch * 1.18 * (0.97 + rnd.nextDouble() * 0.06), releaseLevel, rnd);
      }

      double peak = 1.0E-9;

      for (double v : mix) {
         peak = Math.max(peak, Math.abs(v));
      }

      byte[] out = new byte[n * 2];

      for (int i = 0; i < n; i++) {
         double fade = Math.min(1.0, (n - i) / 176.4);
         double s = mix[i] / peak * 0.55 * level * fade;
         s = Math.tanh(s * 1.3) / Math.tanh(1.3);
         int v = (int)Math.max(-32767.0, Math.min(32767.0, s * 32767.0));
         out[i * 2] = (byte)v;
         out[i * 2 + 1] = (byte)(v >> 8);
      }

      return out;
   }

   private static byte[] keys(double[] pitches, double gap, double level, long seed) {
      byte[] out = new byte[0];

      for (int k = 0; k < pitches.length; k++) {
         byte[] one = key(pitches[k], 0.07, 0.35, level * (k == pitches.length - 1 ? 1.0 : 0.85), seed + k * 11L);
         int start = (int)(k * gap * 44100.0) * 2;
         byte[] grown = new byte[Math.max(out.length, start + one.length)];
         System.arraycopy(out, 0, grown, 0, out.length);

         for (int i = 0; i < one.length / 2; i++) {
            int at = start + i * 2;
            int sum = (short)(grown[at] & 255 | grown[at + 1] << 8) + (short)(one[i * 2] & 255 | one[i * 2 + 1] << 8);
            sum = Math.max(-32767, Math.min(32767, sum));
            grown[at] = (byte)sum;
            grown[at + 1] = (byte)(sum >> 8);
         }

         out = grown;
      }

      return out;
   }

   private static byte[] mix(byte[] a, double ga, byte[] b, double gb) {
      byte[] out = new byte[Math.max(a.length, b.length)];

      for (int i = 0; i + 1 < out.length; i += 2) {
         double va = i + 1 < a.length ? (short)(a[i] & 255 | a[i + 1] << 8) : 0.0;
         double vb = i + 1 < b.length ? (short)(b[i] & 255 | b[i + 1] << 8) : 0.0;
         int v = (int)Math.max(-32767.0, Math.min(32767.0, va * ga + vb * gb));
         out[i] = (byte)v;
         out[i + 1] = (byte)(v >> 8);
      }

      return out;
   }

   private static void strike(double[] mix, int start, double pitch, double gain, Random rnd) {
      int n = mix.length - start;
      if (n > 0) {
         double[] exc = new double[n];
         double lp = 0.0;

         for (int i = 0; i < Math.min(n, 176); i++) {
            double t = i / 44100.0;
            lp += (rnd.nextDouble() * 2.0 - 1.0 - lp) * 0.35;
            exc[i] = lp * Math.exp(-t * 900.0) + (i == 0 ? 0.6 : 0.0);
         }

         for (double[] m : MODES) {
            double f = m[0] * pitch * (0.98 + rnd.nextDouble() * 0.04);
            double r = Math.exp(-m[1] / 44100.0);
            double c = 2.0 * r * Math.cos((Math.PI * 2) * f / 44100.0);
            double y1 = 0.0;
            double y2 = 0.0;
            double g = m[2] * gain * (0.9 + rnd.nextDouble() * 0.2) * (1.0 - r);

            for (int i = 0; i < n; i++) {
               double y = exc[i] + c * y1 - r * r * y2;
               y2 = y1;
               y1 = y;
               mix[start + i] = mix[start + i] + y * g;
            }
         }
      }
   }

   private static byte[] chime(double[] notes, double gap, double level) {
      double seconds = gap * (notes.length - 1) + 0.42;
      int n = (int)(44100.0 * seconds);
      double[] mix = new double[n];
      double[][] partials = new double[][]{{1.0, 1.0}, {2.0, 0.22}, {3.0, 0.06}, {4.2, 0.03}};

      for (int k = 0; k < notes.length; k++) {
         int start = (int)(k * gap * 44100.0);
         double amp = k == notes.length - 1 ? 1.0 : 0.8;

         for (int i = start; i < n; i++) {
            double t = (i - start) / 44100.0;
            double env = Math.min(1.0, t / 0.004) * Math.exp(-t * 9.5);
            double v = 0.0;

            for (double[] p : partials) {
               v += Math.sin((Math.PI * 2) * notes[k] * p[0] * t) * p[1] * Math.exp(-t * 6.0 * p[0]);
            }

            mix[i] += v * env * amp;
         }
      }

      double peak = 1.0E-9;

      for (double v : mix) {
         peak = Math.max(peak, Math.abs(v));
      }

      byte[] out = new byte[n * 2];

      for (int i = 0; i < n; i++) {
         double fade = Math.min(1.0, (n - i) / 882.0);
         double s = mix[i] / peak * 0.5 * level * fade;
         int v = (int)Math.max(-32767.0, Math.min(32767.0, s * 32767.0));
         out[i * 2] = (byte)v;
         out[i * 2 + 1] = (byte)(v >> 8);
      }

      return out;
   }

   private Sounds() {
   }
}
