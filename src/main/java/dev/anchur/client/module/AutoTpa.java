package dev.anchur.client.module;

import dev.anchur.client.config.Settings;
import dev.anchur.client.hud.Notifications;
import net.minecraft.class_124;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_634;

public final class AutoTpa {
   private static int tickCounter;
   private static boolean wasEnabled;

   public static void tick(class_310 mc) {
      boolean on = Modules.AUTO_TPA.isEnabled();
      if (!on) {
         wasEnabled = false;
      } else if (mc.field_1724 != null && mc.field_1687 != null) {
         String target = Settings.autoTpaTarget.trim();
         if (!target.isEmpty()) {
            class_634 connection = mc.method_1562();
            if (connection != null) {
               if (!target.equalsIgnoreCase(mc.field_1724.method_7334().name())) {
                  for (class_1657 player : mc.field_1687.method_18456()) {
                     if (player != mc.field_1724
                        && !player.method_31481()
                        && player.method_5805()
                        && player.method_5477().getString().equalsIgnoreCase(target)
                        && mc.field_1724.method_5858(player) <= 9.0) {
                        notify(mc, target + " is beside you, stopped", class_124.field_1060);
                        Modules.AUTO_TPA.setEnabled(false);
                        wasEnabled = false;
                        return;
                     }
                  }

                  if (!wasEnabled) {
                     tickCounter = 0;
                     wasEnabled = true;
                  }

                  int delayTicks = Math.max(20, Settings.autoTpaDelay * 20);
                  if (++tickCounter >= delayTicks) {
                     tickCounter = 0;
                     String cmd = Settings.autoTpaMode == 0 ? "tpa " + target : "tpahere " + target;

                     try {
                        connection.method_45730(cmd);
                     } catch (RuntimeException var7) {
                     }
                  }
               }
            }
         }
      }
   }

   private static void notify(class_310 mc, String text, class_124 colour) {
      Notifications.alert(Modules.AUTO_TPA, text, colour.method_532() == null ? 16777215 : colour.method_532());
   }

   private AutoTpa() {
   }
}
