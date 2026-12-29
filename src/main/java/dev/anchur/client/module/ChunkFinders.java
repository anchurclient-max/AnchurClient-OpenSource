package dev.anchur.client.module;

import dev.anchur.client.hud.Notifications;
import dev.anchur.client.ui.Sounds;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;

public final class ChunkFinders {
   public static void notify(class_310 mc, Module from, String text) {
      Notifications.alert(from, text, 16766282);
      if (mc.field_1687 != null && mc.field_1724 != null) {
         mc.field_1687.method_45446(mc.field_1724.method_24515(), (class_3414)class_3417.field_14622.comp_349(), class_3419.field_15248, 0.6F, 1.8F, false);
      }
   }

   public static void chunkFound(Module from, String coords) {
      Notifications.found(from, "Chunk found", coords, 16766282);
      Sounds.chunkFound();
   }

   private ChunkFinders() {
   }
}
