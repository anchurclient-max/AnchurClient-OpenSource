package dev.anchur.client.combat;

import dev.anchur.client.camera.CameraState;
import net.minecraft.class_1268;
import net.minecraft.class_1309;
import net.minecraft.class_746;
import net.minecraft.class_2828.class_2831;

public class KillAura extends CombatModule {
   public final CombatModule.Num range = this.num("Range", 3.2F, 2.5F, 6.0F, 0.1F, "m");
   public final CombatModule.Bool players = this.bool("Players", true);
   public final CombatModule.Bool mobs = this.bool("Mobs", false);
   public final CombatModule.Mode rotation = this.mode("Rotation", "Silent", new String[]{"Silent", "Client", "None"});
   public final CombatModule.Num turnSpeed = this.num("Turn speed", 12.0F, 2.0F, 30.0F, 1.0F, "");
   public final CombatModule.Mode timing = this.mode("Timing", "Cooldown", new String[]{"Cooldown", "CPS"});
   public final CombatModule.Num minCps = this.num("Min CPS", 9.0F, 1.0F, 20.0F, 1.0F, "");
   public final CombatModule.Num maxCps = this.num("Max CPS", 12.0F, 1.0F, 20.0F, 1.0F, "");
   public final CombatModule.Bool throughWalls = this.bool("Through walls", false);
   public final CombatModule.Num fov = this.num("FOV", 360.0F, 30.0F, 360.0F, 10.0F, "°");
   public final CombatModule.Bool weaponOnly = this.bool("Weapon only", false);
   private long nextHit;
   public class_1309 target;

   public KillAura() {
      super("killaura", "Kill Aura", "Attacks players and mobs around you", "\ue2b4", "item/netherite_sword");
      this.turnSpeed.visibleWhen(() -> this.rotation.is("Client"));
      this.minCps.visibleWhen(() -> this.timing.is("CPS"));
      this.maxCps.visibleWhen(() -> this.timing.is("CPS"));
   }

   @Override
   protected void onDisable() {
      this.target = null;
   }

   @Override
   public void onTick() {
      if (this.mc.field_1755 != null
         || !this.mc.field_1724.method_5805()
         || this.mc.field_1724.method_7325()
         || CameraState.freecam
         || this.mc.field_1724.method_6115()) {
         this.target = null;
      } else if (this.weaponOnly.get() && !Targets.isWeapon(this.mc.field_1724.method_6047())) {
         this.target = null;
      } else {
         this.target = Targets.closest(this.range.get(), this.players.get(), this.mobs.get(), this.throughWalls.get(), this.fov.get());
         if (this.target != null) {
            boolean ready = this.timing.is("Cooldown") ? this.mc.field_1724.method_7261(0.5F) >= 0.94F : System.currentTimeMillis() >= this.nextHit;
            if (ready) {
               if (!this.rotation.is("Client") || !(Targets.angleTo(this.target) > 25.0F)) {
                  if (this.rotation.is("Silent")) {
                     float[] r = Targets.rotationTo(this.target);
                     class_746 p = this.mc.field_1724;
                     p.field_3944.method_52787(new class_2831(r[0], r[1], p.method_24828(), p.field_5976));
                  }

                  this.mc.field_1761.method_2918(this.mc.field_1724, this.target);
                  this.mc.field_1724.method_6104(class_1268.field_5808);
                  this.nextHit = System.currentTimeMillis() + Targets.clickDelay(this.minCps.get(), this.maxCps.get());
               }
            }
         }
      }
   }

   @Override
   public void onFrame() {
      if (this.rotation.is("Client") && this.target != null && this.target.method_5805()) {
         Targets.turnTowards(this.target, this.turnSpeed.get() / 30.0F);
      }
   }
}
