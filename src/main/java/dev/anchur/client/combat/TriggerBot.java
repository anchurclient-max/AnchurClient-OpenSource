package dev.anchur.client.combat;

import dev.anchur.client.camera.CameraState;
import net.minecraft.class_1268;
import net.minecraft.class_3966;

public class TriggerBot extends CombatModule {
   public final CombatModule.Bool players = this.bool("Players", true);
   public final CombatModule.Bool mobs = this.bool("Mobs", true);
   public final CombatModule.Mode timing = this.mode("Timing", "Cooldown", new String[]{"Cooldown", "CPS"});
   public final CombatModule.Num minCps = this.num("Min CPS", 9.0F, 1.0F, 20.0F, 1.0F, "");
   public final CombatModule.Num maxCps = this.num("Max CPS", 12.0F, 1.0F, 20.0F, 1.0F, "");
   public final CombatModule.Bool weaponOnly = this.bool("Weapon only", false);
   private long nextHit;

   public TriggerBot() {
      super("triggerbot", "Trigger Bot", "Attacks the player or mob under your crosshair", "\ue0ac", "item/iron_sword");
      this.minCps.visibleWhen(() -> this.timing.is("CPS"));
      this.maxCps.visibleWhen(() -> this.timing.is("CPS"));
   }

   @Override
   public void onTick() {
      if (this.mc.field_1755 == null && this.mc.field_1724.method_5805() && !CameraState.freecam && !this.mc.field_1724.method_6115()) {
         if (this.mc.field_1765 instanceof class_3966 hit && Targets.valid(hit.method_17782(), this.players.get(), this.mobs.get())) {
            if (!this.weaponOnly.get() || Targets.isWeapon(this.mc.field_1724.method_6047())) {
               boolean ready = this.timing.is("Cooldown") ? this.mc.field_1724.method_7261(0.5F) >= 0.94F : System.currentTimeMillis() >= this.nextHit;
               if (ready) {
                  this.mc.field_1761.method_2918(this.mc.field_1724, hit.method_17782());
                  this.mc.field_1724.method_6104(class_1268.field_5808);
                  this.nextHit = System.currentTimeMillis() + Targets.clickDelay(this.minCps.get(), this.maxCps.get());
               }
            }
         }
      }
   }
}
