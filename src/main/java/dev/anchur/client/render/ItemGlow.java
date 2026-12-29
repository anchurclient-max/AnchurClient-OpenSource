package dev.anchur.client.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Modules;
import dev.anchur.client.ui.Theme;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1799;
import net.minecraft.class_1814;
import net.minecraft.class_276;
import net.minecraft.class_279;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_9922;
import net.minecraft.class_9960;
import org.joml.Matrix4f;

public final class ItemGlow {
   public static final String[] STYLES = new String[]{
      "Outline", "Glow", "Filled", "Fade", "Snow", "Fire", "Pulse", "Sparkle", "Rainbow wave", "Hologram", "Electric", "Double outline", "Galaxy", "Aura"
   };
   public static final String[] COLOURS = new String[]{"Custom", "Rarity", "Rainbow", "Theme"};
   public static final String[] FILTERS = new String[]{"All", "Uncommon and up", "Enchanted only"};
   public static final String[] HELD = new String[]{"Off", "Yours", "Everyone"};
   private static final int[] CODES = new int[]{0, 3, 1, 2, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13};
   private static final List<GpuBuffer> CLOCKS = new ArrayList<>();
   private static final ByteBuffer CLOCK_DATA = ByteBuffer.allocateDirect(16).order(ByteOrder.nativeOrder());
   private static final long START = System.nanoTime();
   private static final class_2960 LATE_OUTLINE = class_2960.method_60655("anchurclient", "item_glow_outline");
   public static boolean deferred;
   public static boolean late;
   public static final List<Runnable> HAND = new ArrayList<>();
   public static final Matrix4f VIEW = new Matrix4f();

   private ItemGlow() {
   }

   public static int color(class_1799 s, int seed) {
      if (s != null && !s.method_7960()) {
         class_1814 r = s.method_7932();
         if (Settings.itemGlowFilter == 1 && r == class_1814.field_8906) {
            return 0;
         } else if (Settings.itemGlowFilter == 2 && !s.method_7942()) {
            return 0;
         } else {
            int rgb = Settings.itemGlowColor;
            if (Settings.itemGlowColorMode == 1) {
               Integer c = r == class_1814.field_8906 ? null : r.method_58413().method_532();
               if (c != null) {
                  rgb = c;
               }
            } else if (Settings.itemGlowColorMode == 2) {
               double t = System.currentTimeMillis() / 4000.0 * Settings.itemGlowRainbowSpeed + seed * 0.137;
               rgb = class_3532.method_15369((float)(t - Math.floor(t)), 0.75F, 1.0F);
            } else if (Settings.itemGlowColorMode == 3) {
               rgb = Theme.primary;
            }

            return encode(rgb, CODES[Math.max(0, Math.min(CODES.length - 1, Settings.itemGlowStyle))]);
         }
      } else {
         return 0;
      }
   }

   static int encode(int rgb, int id) {
      int r = rgb >> 16 & 0xFF;
      int g = rgb >> 8 & 0xFF;
      int b = rgb & 0xFF;
      if (id == 0) {
         return WorldOverlay.encode(rgb, 5);
      } else {
         if (id <= 3) {
            r = r & -4 | 2;
            g = g & -4 | 1;
            b = b & -4 | id;
         } else {
            int ext = id - 4;
            r = r & -16 | ext >> 2 << 2 | 2;
            g = g & -16 | (ext & 3) << 2 | 1;
            b &= -4;
         }

         return 0xFF000000 | r << 16 | g << 8 | b;
      }
   }

   public static void addClock(GpuBuffer buffer) {
      CLOCKS.add(buffer);
   }

   private static void tickClocks() {
      if (!CLOCKS.isEmpty()) {
         float seconds = (float)((System.nanoTime() - START) / 1.0E9 % 3600.0);
         CLOCK_DATA.clear();
         CLOCK_DATA.putFloat(seconds).putFloat(0.0F).putFloat(0.0F).putFloat(0.0F).flip();
         CommandEncoder enc = RenderSystem.getDevice().createCommandEncoder();
         CLOCKS.removeIf(GpuBuffer::isClosed);

         for (GpuBuffer b : CLOCKS) {
            if (b.size() >= 16L) {
               CLOCK_DATA.rewind();
               enc.writeToBuffer(b.slice(0L, 16L), CLOCK_DATA);
            }
         }
      }
   }

   private static boolean heldOn() {
      class_310 mc = class_310.method_1551();
      return Modules.ITEM_GLOW.isEnabled() && Settings.itemGlowHeld != 0 && mc.field_1724 != null && mc.field_1687 != null;
   }

   public static boolean deferWanted() {
      return heldOn() && !class_310.method_1551().field_1773.method_35765();
   }

   public static void beginFrame() {
      HAND.clear();
      deferred = deferWanted();
      tickClocks();
   }

   public static int firstPerson(class_1799 s) {
      return heldOn() && deferred ? color(s, 7) : 0;
   }

   public static int held(class_1799 s, boolean self, double distSq, int seed) {
      if (!heldOn()) {
         return 0;
      } else if (Settings.itemGlowHeld == 1 && !self) {
         return 0;
      } else {
         return !self && distSq > Settings.rangeSq(Settings.itemGlowRange, 256) ? 0 : color(s, seed);
      }
   }

   public static void processLate(class_9922 pool) {
      if (deferred) {
         class_310 mc = class_310.method_1551();
         late = true;
         class_276 target = mc.field_1769.method_22990();
         late = false;
         if (target != null) {
            class_279 chain = mc.method_62887().method_62941(LATE_OUTLINE, class_9960.field_53902);
            if (chain != null) {
               chain.method_1258(target, pool);
            }
         }
      }
   }
}
