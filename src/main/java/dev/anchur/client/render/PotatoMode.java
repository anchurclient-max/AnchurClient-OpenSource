package dev.anchur.client.render;

import dev.anchur.client.AnchurClient;
import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Modules;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1011;
import net.minecraft.class_1058;
import net.minecraft.class_1087;
import net.minecraft.class_10889;
import net.minecraft.class_1294;
import net.minecraft.class_2248;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5636;
import net.minecraft.class_5819;
import net.minecraft.class_7923;

public final class PotatoMode {
   private static final Set<String> PLANT_BLOCKS = Set.of(
      "short_grass",
      "tall_grass",
      "short_dry_grass",
      "tall_dry_grass",
      "fern",
      "large_fern",
      "dead_bush",
      "bush",
      "firefly_bush",
      "seagrass",
      "tall_seagrass",
      "kelp",
      "kelp_plant",
      "vine",
      "glow_lichen",
      "hanging_roots",
      "pale_hanging_moss",
      "weeping_vines",
      "weeping_vines_plant",
      "twisting_vines",
      "twisting_vines_plant",
      "cave_vines",
      "cave_vines_plant",
      "dandelion",
      "poppy",
      "blue_orchid",
      "allium",
      "azure_bluet",
      "red_tulip",
      "orange_tulip",
      "white_tulip",
      "pink_tulip",
      "oxeye_daisy",
      "cornflower",
      "lily_of_the_valley",
      "wither_rose",
      "torchflower",
      "closed_eyeblossom",
      "open_eyeblossom",
      "cactus_flower",
      "sunflower",
      "lilac",
      "rose_bush",
      "peony",
      "pink_petals",
      "wildflowers",
      "leaf_litter",
      "brown_mushroom",
      "red_mushroom",
      "crimson_fungus",
      "warped_fungus",
      "crimson_roots",
      "warped_roots",
      "nether_sprouts",
      "sugar_cane",
      "spore_blossom"
   );
   private static final Set<String> WATER = Set.of("water_still", "water_flow", "water_overlay");
   private static final Map<class_2248, Boolean> IS_PLANT = new ConcurrentHashMap<>();
   private static final Map<class_1087, class_1087> EMPTY = new ConcurrentHashMap<>();
   private static String applied;
   private static String pending;
   private static int settle;

   private PotatoMode() {
   }

   static boolean isPlant(class_2248 block) {
      return IS_PLANT.computeIfAbsent(block, b -> {
         String n = class_7923.field_41175.method_10221(b).method_12832();
         return PLANT_BLOCKS.contains(n) || n.endsWith("_sapling") && !n.startsWith("potted_");
      });
   }

   public static class_1087 hiddenModel(class_2680 state, class_1087 original) {
      return original != null && Settings.potatoHidePlants && Modules.POTATO.isEnabled() && isPlant(state.method_26204())
         ? EMPTY.computeIfAbsent(original, o -> new class_1087() {
            public void method_68513(class_5819 random, List<class_10889> parts) {
            }

            public class_1058 method_68511() {
               return o.method_68511();
            }
         })
         : null;
   }

   public static void process(class_2960 id, class_1011 img) {
      if (Modules.POTATO.isEnabled() && img != null) {
         String path = id.method_12832();
         if (path.startsWith("block/")) {
            String name = path.substring(6);

            try {
               if (WATER.contains(name)) {
                  if (Settings.potatoFlat) {
                     flatten(img, false);
                  }

                  fadeAlpha(img, Settings.potatoWater);
               } else if (Settings.potatoFlat) {
                  flatten(img, Settings.potatoTwoTone);
               }
            } catch (Throwable var5) {
               AnchurClient.LOGGER.warn("Potato Mode could not change {}", id, var5);
            }
         }
      }
   }

   private static void fadeAlpha(class_1011 img, float k) {
      k = Math.max(0.0F, Math.min(1.0F, k));

      for (int y = 0; y < img.method_4323(); y++) {
         for (int x = 0; x < img.method_4307(); x++) {
            int c = img.method_61940(x, y);
            int a = Math.round((c >>> 24 & 0xFF) * k);
            img.method_61941(x, y, a << 24 | c & 16777215);
         }
      }
   }

   static void flatten(class_1011 img, boolean twoTone) {
      int w = img.method_4307();
      int h = img.method_4323();
      int fh = Math.min(h, w);
      int n = 0;
      double[] sum = new double[3];
      int[] dark = null;
      int[] light = null;
      double lo = Double.MAX_VALUE;
      double hi = -1.0;

      for (int y = 0; y < fh; y++) {
         for (int x = 0; x < w; x++) {
            int c = img.method_61940(x, y);
            if ((c >>> 24 & 0xFF) > 8) {
               int r = c >> 16 & 0xFF;
               int g = c >> 8 & 0xFF;
               int b = c & 0xFF;
               sum[0] += r;
               sum[1] += g;
               sum[2] += b;
               n++;
               double l = r * 0.3 + g * 0.59 + b * 0.11;
               if (l < lo) {
                  lo = l;
                  dark = new int[]{r, g, b};
               }

               if (l > hi) {
                  hi = l;
                  light = new int[]{r, g, b};
               }
            }
         }
      }

      if (n != 0) {
         int avg = rgb(sum[0] / n, sum[1] / n, sum[2] / n);
         int c0 = avg;
         int c1 = avg;
         if (twoTone && dark != null) {
            double[] a = new double[]{dark[0], dark[1], dark[2]};
            double[] bx = new double[]{light[0], light[1], light[2]};
            int na = 0;
            int nb = 0;

            for (int it = 0; it < 8; it++) {
               double[] sa = new double[3];
               double[] sb = new double[3];
               nb = 0;
               na = 0;

               for (int y = 0; y < fh; y++) {
                  for (int xx = 0; xx < w; xx++) {
                     int c = img.method_61940(xx, y);
                     if ((c >>> 24 & 0xFF) > 8) {
                        int rx = c >> 16 & 0xFF;
                        int gx = c >> 8 & 0xFF;
                        int bl = c & 0xFF;
                        if (d2(rx, gx, bl, a) <= d2(rx, gx, bl, bx)) {
                           na++;
                           sa[0] += rx;
                           sa[1] += gx;
                           sa[2] += bl;
                        } else {
                           nb++;
                           sb[0] += rx;
                           sb[1] += gx;
                           sb[2] += bl;
                        }
                     }
                  }
               }

               if (na > 0) {
                  for (int k = 0; k < 3; k++) {
                     a[k] = sa[k] / na;
                  }
               }

               if (nb > 0) {
                  for (int k = 0; k < 3; k++) {
                     bx[k] = sb[k] / nb;
                  }
               }
            }

            double minor = (double)Math.min(na, nb) / n;
            double dist = Math.sqrt(d2(a[0], a[1], a[2], bx));
            double ma = (a[0] + a[1] + a[2]) / 3.0;
            double mb = (bx[0] + bx[1] + bx[2]) / 3.0;
            double chroma = Math.sqrt(sq(a[0] - ma - bx[0] + mb) + sq(a[1] - ma - bx[1] + mb) + sq(a[2] - ma - bx[2] + mb));
            boolean hue = chroma >= 38.0 && minor >= 0.05;
            boolean specks = dist >= 100.0 && minor >= 0.05 && minor <= 0.2;
            if (hue || specks) {
               c0 = rgb(a[0], a[1], a[2]);
               c1 = rgb(bx[0], bx[1], bx[2]);
            }
         }

         int[] ca = new int[]{c0 >> 16 & 0xFF, c0 >> 8 & 0xFF, c0 & 0xFF};
         double[] da = new double[]{ca[0], ca[1], ca[2]};
         double[] db = new double[]{c1 >> 16 & 0xFF, c1 >> 8 & 0xFF, c1 & 0xFF};
         boolean one = c0 == c1;

         for (int y = 0; y < h; y++) {
            for (int xxx = 0; xxx < w; xxx++) {
               int c = img.method_61940(xxx, y);
               int al = c >>> 24 & 0xFF;
               if (al != 0) {
                  int col = c0;
                  if (!one) {
                     int rx = c >> 16 & 0xFF;
                     int gx = c >> 8 & 0xFF;
                     int bx = c & 0xFF;
                     col = d2(rx, gx, bx, da) <= d2(rx, gx, bx, db) ? c0 : c1;
                  }

                  img.method_61941(xxx, y, al << 24 | col);
               }
            }
         }
      }
   }

   private static double d2(double r, double g, double b, double[] c) {
      return sq(r - c[0]) + sq(g - c[1]) + sq(b - c[2]);
   }

   private static double sq(double v) {
      return v * v;
   }

   private static int rgb(double r, double g, double b) {
      int ri = (int)Math.round(Math.max(0.0, Math.min(255.0, r)));
      int gi = (int)Math.round(Math.max(0.0, Math.min(255.0, g)));
      int bi = (int)Math.round(Math.max(0.0, Math.min(255.0, b)));
      return ri << 16 | gi << 8 | bi;
   }

   private static String textures() {
      return !Modules.POTATO.isEnabled() ? "off" : "on/" + Settings.potatoFlat + "/" + Settings.potatoTwoTone + "/" + Settings.potatoWater;
   }

   private static String signature() {
      return textures() + "|" + (Modules.POTATO.isEnabled() && Settings.potatoHidePlants);
   }

   public static void tick(class_310 mc) {
      String now = signature();
      if (applied == null) {
         applied = now;
      } else if (now.equals(applied)) {
         pending = null;
      } else if (mc.method_18506() == null) {
         if (!now.equals(pending)) {
            pending = now;
            settle = 0;
         }

         if (++settle >= 10) {
            boolean texturesChanged = !applied.substring(0, applied.indexOf(124)).equals(textures());
            applied = now;
            pending = null;
            EMPTY.clear();
            if (texturesChanged) {
               AnchurClient.LOGGER.info("Potato Mode: reloading textures ({})", now);
               mc.method_1521();
            } else if (mc.field_1769 != null && mc.field_1687 != null) {
               AnchurClient.LOGGER.info("Potato Mode: rebuilding chunks ({})", now);
               mc.field_1769.method_3279();
            }
         }
      }
   }

   public static boolean noFog() {
      if (Modules.POTATO.isEnabled() && Settings.potatoNoFog) {
         class_310 mc = class_310.method_1551();
         class_5636 type = mc.field_1773.method_19418().method_19334();
         return type != class_5636.field_60563 && type != class_5636.field_27888
            ? false
            : mc.field_1724 == null || !mc.field_1724.method_6059(class_1294.field_5919) && !mc.field_1724.method_6059(class_1294.field_38092);
      } else {
         return false;
      }
   }
}
