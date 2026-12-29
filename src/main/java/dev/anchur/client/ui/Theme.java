package dev.anchur.client.ui;

import dev.anchur.client.config.Settings;

public final class Theme {
   public static final Theme.Palette[] PALETTES = new Theme.Palette[]{
      new Theme.Palette("Anchur", 0xFFFFD43B, 0xFFFFE066),
      new Theme.Palette("Ocean", -8734465, -4990977),
      new Theme.Palette("Rose", -28751, -15660),
      new Theme.Palette("Mint", -9508937, -4917798),
      new Theme.Palette("Amber", -278678, -139096),
      new Theme.Palette("Cyan", -9967367, -4852484),
      new Theme.Palette("Crimson", -38037, -22360),
      new Theme.Palette("Mono", -1250066, -1)
   };
   public static final int CUSTOM = PALETTES.length;
   public static int PANEL = -234157297;
   public static int PILL = -401929457;
   public static final int BORDER = 318767103;
   public static int T1 = -1184014;
   public static int T2 = -4933952;
   public static int T3 = -9736840;
   public static int primary;
   public static int secondary;

   public static String[] names() {
      String[] n = new String[PALETTES.length + 1];

      for (int i = 0; i < PALETTES.length; i++) {
         n[i] = PALETTES[i].name();
      }

      n[CUSTOM] = "Custom";
      return n;
   }

   public static int on(int c) {
      float l = (0.2126F * (c >> 16 & 0xFF) + 0.7152F * (c >> 8 & 0xFF) + 0.0722F * (c & 0xFF)) / 255.0F;
      return l > 0.62F ? -15658733 : -1;
   }

   public static Theme.Palette current() {
      if (Settings.theme == CUSTOM) {
         int c = Settings.customAccent | 0xFF000000;
         return new Theme.Palette("Custom", c, Gfx.brighten(c, 0.35F));
      } else {
         int i = Math.max(0, Math.min(PALETTES.length - 1, Settings.theme));
         return PALETTES[i];
      }
   }

   private static void refresh() {
      int panel = Settings.panelColor;
      int pill = Settings.pillColor;
      int text = Settings.textColor;
      float pa = Settings.panelOpacity;
      float ha = Settings.hudOpacity;
      PANEL = Gfx.withAlpha(panel | 0xFF000000, Math.max(0.05F, Math.min(1.0F, pa)));
      PILL = Gfx.withAlpha(pill | 0xFF000000, Math.max(0.05F, Math.min(1.0F, ha)));
      T1 = text | 0xFF000000;
      T2 = Gfx.lerpColor(T1, panel | 0xFF000000, 0.28F);
      T3 = Gfx.lerpColor(T1, panel | 0xFF000000, 0.58F);
   }

   public static void update(float dt) {
      refresh();
      Theme.Palette p = current();
      if (!Settings.animations) {
         primary = p.primary;
         secondary = p.secondary;
      } else {
         float k = 1.0F - (float)Math.exp(-dt * 8.0F);
         primary = Gfx.lerpColor(primary, p.primary, k);
         secondary = Gfx.lerpColor(secondary, p.secondary, k);
      }
   }

   public static void snap() {
      refresh();
      Theme.Palette p = current();
      primary = p.primary;
      secondary = p.secondary;
   }

   private Theme() {
   }

   static {
      primary = PALETTES[0].primary;
      secondary = PALETTES[0].secondary;
   }

   public record Palette(String name, int primary, int secondary) {
   }
}
