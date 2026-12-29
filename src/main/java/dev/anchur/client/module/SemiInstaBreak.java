package dev.anchur.client.module;

import dev.anchur.client.config.Settings;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1657;
import net.minecraft.class_2248;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_7923;

public final class SemiInstaBreak {
   public static final String[] BLOCKS = new String[]{"Deepslate", "All blocks"};
   private static final Map<class_2248, Boolean> DEEPSLATE = new ConcurrentHashMap<>();

   private SemiInstaBreak() {
   }

   public static boolean on(class_2680 state) {
      class_310 mc = class_310.method_1551();
      if (Modules.SEMI_INSTA_BREAK.isEnabled() && mc.field_1724 != null && state != null && !state.method_26215()) {
         return Settings.semiBreakLookDown && mc.field_1724.method_36455() >= Settings.semiBreakAngle
            ? false
            : Settings.semiBreakBlocks == 1
               || DEEPSLATE.computeIfAbsent(state.method_26204(), b -> class_7923.field_41175.method_10221(b).method_12832().contains("deepslate"));
      } else {
         return false;
      }
   }

   public static float speed(class_1657 player, class_2680 state, float speed) {
      if (!(speed <= 0.0F) && player.method_73183().method_8608() && player == class_310.method_1551().field_1724 && on(state)) {
         float fast = speed * Settings.semiBreakSpeed;
         if (Settings.semiBreakInstant) {
            return fast;
         } else {
            float whole = state.method_26214(player.method_73183(), player.method_24515()) * (player.method_7305(state) ? 30 : 100);
            return !(whole <= 0.0F) && !(speed >= whole) ? Math.min(fast, Math.max(speed, whole * 0.9F)) : speed;
         }
      } else {
         return speed;
      }
   }
}
