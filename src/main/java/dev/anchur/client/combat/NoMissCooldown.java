package dev.anchur.client.combat;

public class NoMissCooldown extends CombatModule {
   public final CombatModule.Bool removeCooldown = this.bool("Remove cooldown", true);
   public final CombatModule.Bool cancelOnMiss = this.bool("Cancel attack on miss", false);

   public NoMissCooldown() {
      super("nomisscooldown", "No Miss Delay", "Removes the delay after you miss an attack", "\ue087", "item/clock_00");
   }
}
