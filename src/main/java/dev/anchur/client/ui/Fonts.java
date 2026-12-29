package dev.anchur.client.ui;

import dev.anchur.client.AnchurClient;
import dev.anchur.client.config.Settings;
import imgui.ImFont;
import imgui.ImFontAtlas;
import imgui.ImFontConfig;
import imgui.ImGui;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.function.Consumer;

public final class Fonts {
   public static Fonts.Family regular;
   public static Fonts.Family medium;
   public static Fonts.Family semibold;
   public static Fonts.Family bold;
   public static Fonts.Family icons;
   public static Fonts.Family intl;
   private static final float[] INTL_SIZES = new float[]{11.0F, 12.5F, 14.0F, 15.5F};
   private static final ConcurrentSkipListSet<Integer> EXTRA = new ConcurrentSkipListSet<>();
   private static volatile boolean extraDirty;
   private static long lastBuild;
   private static final float[] TEXT_SIZES = new float[]{11.0F, 12.5F, 14.0F, 15.5F, 17.0F, 19.0F, 22.0F, 26.0F};
   private static final float[] BOLD_SIZES = new float[]{14.0F, 17.0F, 20.0F, 24.0F, 30.0F, 38.0F, 48.0F, 60.0F};
   private static final float[] ICON_SIZES = new float[]{12.0F, 14.0F, 16.0F, 18.0F, 21.0F, 25.0F, 32.0F};
   private static byte[] reg;
   private static byte[] med;
   private static byte[] semi;
   private static byte[] bld;
   private static byte[] fa;
   public static final String[] NAMES = new String[]{
      "Inter",
      "Segoe UI",
      "Bahnschrift",
      "Arial",
      "Verdana",
      "Inter Semibold",
      "Inter Bold",
      "Segoe UI Bold",
      "Segoe UI Black",
      "Arial Bold",
      "Arial Black",
      "Verdana Bold",
      "Tahoma Bold",
      "Trebuchet Bold",
      "Calibri Bold"
   };
   private static final String[][] SYSTEM = new String[][]{
      null,
      {"segoeui.ttf", "segoeui.ttf", "seguisb.ttf", "segoeuib.ttf"},
      {"bahnschrift.ttf", "bahnschrift.ttf", "bahnschrift.ttf", "bahnschrift.ttf"},
      {"arial.ttf", "arial.ttf", "arialbd.ttf", "arialbd.ttf"},
      {"verdana.ttf", "verdana.ttf", "verdanab.ttf", "verdanab.ttf"},
      {"Inter-SemiBold.ttf", "Inter-SemiBold.ttf", "Inter-SemiBold.ttf", "Inter-Bold.ttf"},
      all("Inter-Bold.ttf"),
      all("segoeuib.ttf"),
      all("seguibl.ttf"),
      all("arialbd.ttf"),
      all("ariblk.ttf"),
      all("verdanab.ttf"),
      all("tahomabd.ttf"),
      all("trebucbd.ttf"),
      all("calibrib.ttf")
   };
   private static int builtFont = -1;

   public static Fonts.Family forText(Fonts.Family f, String t) {
      boolean extra = false;

      for (int i = 0; i < t.length(); i++) {
         char c = t.charAt(i);
         if (c > 255) {
            extra = true;
            if (!Character.isSurrogate(c) && EXTRA.add(Integer.valueOf(c))) {
               extraDirty = true;
            }
         }
      }

      return extra && intl != null ? intl : f;
   }

   public static void prepare(String t) {
      if (t != null) {
         forText(null, t);
      }
   }

   public static boolean needsRebuild() {
      return extraDirty && System.currentTimeMillis() - lastBuild > 500L;
   }

   private static String[] all(String file) {
      return new String[]{file, file, file, file};
   }

   public static boolean fontChanged() {
      return builtFont != -1 && builtFont != Settings.uiFont;
   }

   private static void loadFaces() {
      int want = Math.max(0, Math.min(NAMES.length - 1, Settings.uiFont));
      if (reg == null || want != builtFont) {
         byte[][] sys = null;
         if (SYSTEM[want] != null) {
            try {
               Path dir = Path.of(System.getenv().getOrDefault("WINDIR", "C:\\Windows"), "Fonts");
               byte[][] f = new byte[4][];

               for (int i = 0; i < 4; i++) {
                  String n = SYSTEM[want][i];
                  f[i] = n.startsWith("Inter-") ? read(n) : Files.readAllBytes(dir.resolve(n));
               }

               sys = f;
            } catch (Exception var6) {
               AnchurClient.LOGGER.info("Font {} not found, using Inter", NAMES[want]);
            }
         }

         if (sys != null) {
            reg = sys[0];
            med = sys[1];
            semi = sys[2];
            bld = sys[3];
         } else {
            reg = read("Inter-Regular.ttf");
            med = read("Inter-Medium.ttf");
            semi = read("Inter-SemiBold.ttf");
            bld = read("Inter-Bold.ttf");
         }

         if (fa == null) {
            fa = read("lucide.ttf");
         }

         builtFont = want;
      }
   }

   public static void build(float scale) {
      loadFaces();
      scale = Math.max(0.5F, Math.min(scale, 3.0F));
      ImFontAtlas atlas = ImGui.getIO().getFonts();
      atlas.clear();
      Gfx.clearGlyphCache();
      regular = family(atlas, reg, TEXT_SIZES, scale, null);
      medium = family(atlas, med, TEXT_SIZES, scale, null);
      semibold = family(atlas, semi, TEXT_SIZES, scale, null);
      bold = family(atlas, bld, BOLD_SIZES, scale, null);
      icons = family(atlas, fa, ICON_SIZES, scale, Icons.glyphRanges());
      intl = intlFamily(atlas, scale);
      atlas.build();
      atlas.clearInputData();
      lastBuild = System.currentTimeMillis();
   }

   private static Fonts.Family family(ImFontAtlas atlas, byte[] data, float[] sizes, float scale, short[] ranges) {
      ImFont[] out = new ImFont[sizes.length];
      float[] px = new float[sizes.length];
      short[] r = ranges != null ? ranges : atlas.getGlyphRangesDefault();

      for (int i = 0; i < sizes.length; i++) {
         ImFontConfig cfg = new ImFontConfig();
         cfg.setOversampleH(2);
         cfg.setOversampleV(1);
         cfg.setPixelSnapH(true);
         px[i] = Math.max(6.0F, (float)Math.round(sizes[i] * scale));
         out[i] = atlas.addFontFromMemoryTTF(data, px[i], cfg, r);
         cfg.destroy();
      }

      return new Fonts.Family(out, px);
   }

   private static Fonts.Family intlFamily(ImFontAtlas atlas, float scale) {
      extraDirty = false;
      if (EXTRA.isEmpty()) {
         return null;
      } else {
         int[] chars = EXTRA.stream().mapToInt(Integer::intValue).toArray();
         List<Short> r = new ArrayList<>();
         r.add((short)32);
         r.add((short)255);
         int start = chars[0];
         int prev = chars[0];

         for (int i = 1; i <= chars.length; i++) {
            if (i < chars.length && chars[i] == prev + 1) {
               prev = chars[i];
            } else {
               r.add((short)start);
               r.add((short)prev);
               if (i < chars.length) {
                  start = chars[i];
                  prev = chars[i];
               }
            }
         }

         r.add((short)0);
         short[] ranges = new short[r.size()];

         for (int ix = 0; ix < ranges.length; ix++) {
            ranges[ix] = r.get(ix);
         }

         List<String> fallbacks = fallbackFonts(chars);
         ImFont[] out = new ImFont[INTL_SIZES.length];
         float[] px = new float[INTL_SIZES.length];

         for (int ix = 0; ix < INTL_SIZES.length; ix++) {
            px[ix] = Math.max(6.0F, (float)Math.round(INTL_SIZES[ix] * scale));
            ImFontConfig cfg = new ImFontConfig();
            cfg.setOversampleH(1);
            cfg.setOversampleV(1);
            cfg.setPixelSnapH(true);
            out[ix] = atlas.addFontFromMemoryTTF(semi, px[ix], cfg, ranges);
            cfg.destroy();

            for (String path : fallbacks) {
               ImFontConfig m = new ImFontConfig();
               m.setMergeMode(true);
               m.setOversampleH(1);
               m.setOversampleV(1);
               m.setPixelSnapH(true);
               m.setFontNo(0);
               atlas.addFontFromFileTTF(path, px[ix], m, ranges);
               m.destroy();
            }
         }

         AnchurClient.LOGGER.info("Anchur Client: fonts now cover {} extra characters using {}", chars.length, fallbacks);
         return new Fonts.Family(out, px);
      }
   }

   private static List<String> fallbackFonts(int[] chars) {
      boolean kana = false;
      boolean han = false;
      boolean hangul = false;
      boolean thai = false;
      boolean indic = false;
      boolean other = false;
      boolean sym = false;

      for (int c : chars) {
         if ((c < 12352 || c > 12543) && (c < 12784 || c > 12799) && (c < 65382 || c > 65439)) {
            if ((c < 19968 || c > 40959) && (c < 13312 || c > 19903) && (c < 63744 || c > 64255) && (c < 12288 || c > 12351) && (c < 65280 || c > 65381)) {
               if ((c < 44032 || c > 55215) && (c < 4352 || c > 4607) && (c < 12592 || c > 12687)) {
                  if (c >= 3584 && c <= 3711) {
                     thai = true;
                  } else if (c >= 2304 && c <= 3583) {
                     indic = true;
                  } else if (c >= 8592 && c <= 11263) {
                     sym = true;
                  } else if (c > 1327) {
                     other = true;
                  }
               } else {
                  hangul = true;
               }
            } else {
               han = true;
            }
         } else {
            kana = true;
         }
      }

      String dir = System.getenv().getOrDefault("WINDIR", "C:\\Windows") + "\\Fonts\\";
      List<String> out = new ArrayList<>();
      Consumer<String> add = n -> {
         if (new File(dir + n).isFile() && !out.contains(dir + n)) {
            out.add(dir + n);
         }
      };
      if (other || sym) {
         add.accept("segoeui.ttf");
      }

      if (kana) {
         add.accept("YuGothM.ttc");
         add.accept("msgothic.ttc");
      }

      if (han) {
         add.accept(kana ? "YuGothM.ttc" : "msyh.ttc");
         add.accept("msyh.ttc");
      }

      if (hangul) {
         add.accept("malgun.ttf");
      }

      if (thai) {
         add.accept("LeelawUI.ttf");
      }

      if (indic) {
         add.accept("Nirmala.ttc");
      }

      if (sym) {
         add.accept("seguisym.ttf");
      }

      return out;
   }

   private static byte[] read(String name) {
      try {
         byte[] var2;
         try (InputStream in = Fonts.class.getResourceAsStream("/assets/anchurclient/fonts/" + name)) {
            if (in == null) {
               throw new IllegalStateException("missing font " + name);
            }

            var2 = in.readAllBytes();
         }

         return var2;
      } catch (Exception var6) {
         AnchurClient.LOGGER.error("Failed to load font {}", name, var6);
         throw new RuntimeException(var6);
      }
   }

   private Fonts() {
   }

   public static final class Family {
      final ImFont[] fonts;
      final float[] px;

      Family(ImFont[] fonts, float[] px) {
         this.fonts = fonts;
         this.px = px;
      }

      public ImFont pick(float sizePx) {
         for (int i = 0; i < this.px.length; i++) {
            if (this.px[i] >= sizePx * 0.97F) {
               return this.fonts[i];
            }
         }

         return this.fonts[this.fonts.length - 1];
      }
   }
}
