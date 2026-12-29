package dev.anchur.client.module;

import dev.anchur.client.config.Settings;
import dev.anchur.client.hud.HudExtras;
import dev.anchur.client.hud.Notifications;
import dev.anchur.client.ui.Sounds;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_638;
import net.minecraft.class_742;

public final class PlayerDetect {
   private static class_638 world;
   private static final Map<UUID, Long> alerted = new HashMap<>();
   private static Set<UUID> present = Set.of();
   private static long ticks;

   public static void tick(class_310 mc) {
      if (!Modules.PLAYER_DETECT.isEnabled()) {
         reset();
      } else if (mc.field_1687 != null && mc.field_1724 != null) {
         if (world != mc.field_1687) {
            reset();
            world = mc.field_1687;
         }

         if (ticks++ % 5L == 0L) {
            double maximum = Settings.rangeSq(Settings.detectRange, 512);
            Set<UUID> now = new HashSet<>();

            for (class_742 player : mc.field_1687.method_18456()) {
               if (player != mc.field_1724 && !player.method_31481() && player.method_5805() && !(player.method_5858(mc.field_1724) > maximum)) {
                  UUID id = player.method_5667();
                  String name = player.method_5477().getString();
                  String staff = HudExtras.staffRole(mc, id, player.method_7334().name());
                  if (!player.method_7325() || staff != null) {
                     now.add(id);
                     Long last = alerted.get(id);
                     if (!present.contains(id) && (last == null || ticks - last >= Settings.detectCooldown * 20L)) {
                        if (staff != null) {
                           Notifications.found(Modules.STAFF_LIST, "Staff nearby", player.method_7334().name() + "  ·  " + staff, 15746906);
                           if (Settings.detectStaffSound) {
                              Sounds.staffNear();
                           }
                        } else {
                           Notifications.playerDetected(name);
                        }

                        if (Settings.detectSound && (staff == null || !Settings.detectStaffSound)) {
                           mc.field_1687
                              .method_45446(
                                 mc.field_1724.method_24515(), (class_3414)class_3417.field_14622.comp_349(), class_3419.field_15248, 0.6F, 1.5F, false
                              );
                        }

                        alerted.put(id, ticks);
                     }
                  }
               }
            }

            present = now;
            alerted.entrySet().removeIf(e -> !now.contains(e.getKey()) && ticks - e.getValue() > Settings.detectCooldown * 20L);
         }
      } else {
         if (world != null) {
            reset();
         }
      }
   }

   private static void reset() {
      world = null;
      ticks = 0L;
      alerted.clear();
      present = Set.of();
   }

   private PlayerDetect() {
   }
}
