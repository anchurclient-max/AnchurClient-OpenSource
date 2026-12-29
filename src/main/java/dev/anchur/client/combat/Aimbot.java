package dev.anchur.client.combat;

import dev.anchur.client.camera.CameraState;
import net.minecraft.class_1297;

public class Aimbot extends CombatModule {
   public final CombatModule.Num range = this.num("Range", 4.5F, 2.0F, 8.0F, 0.1F, "m");
   public final CombatModule.Num fov = this.num("FOV", 90.0F, 10.0F, 360.0F, 5.0F, "°");
   public final CombatModule.Num speed = this.num("Speed", 8.0F, 1.0F, 30.0F, 1.0F, "");
   public final CombatModule.Bool onlyClicking = this.bool("Only while clicking", true);
   public final CombatModule.Bool players = this.bool("Players", true);
   public final CombatModule.Bool mobs = this.bool("Mobs", false);
   public final CombatModule.Bool throughWalls = this.bool("Through walls", false);

   public Aimbot() {
      super("aimbot", "Aim Assist", "Smoothly aims at the closest player or mob in view", "\ue180", "item/spyglass");
   }

   @Override
   public void onFrame() {
      if (!CameraState.freecam && !CameraState.freelook && this.mc.field_1755 == null) {
         if (!this.onlyClicking.get() || this.mc.field_1690.field_1886.method_1434()) {
            class_1297 t = Targets.closest(this.range.get(), this.players.get(), this.mobs.get(), this.throughWalls.get(), this.fov.get());
            if (t != null) {
               Targets.turnTowards(t, this.speed.get() / 30.0F);
            }
         }
      }
   }
}
