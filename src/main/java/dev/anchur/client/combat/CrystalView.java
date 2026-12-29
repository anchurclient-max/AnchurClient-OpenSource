package dev.anchur.client.combat;

public class CrystalView extends CombatModule {
   public final CombatModule.Num size = this.num("Size", 1.0F, 0.2F, 2.0F, 0.05F, "x");
   public final CombatModule.Num yOffset = this.num("Y offset", 0.0F, -1.0F, 1.0F, 0.05F, "");
   public final CombatModule.Num spin = this.num("Spin speed", 1.0F, 0.0F, 5.0F, 0.1F, "x");
   public final CombatModule.Num bounce = this.num("Bounce", 1.0F, 0.0F, 2.0F, 0.05F, "x");

   public CrystalView() {
      super("crystalview", "Crystal View", "Changes the size, spin and bounce of end crystals", "\ue0ba", "item/end_crystal");
   }

   public static CrystalView on() {
      return Combat.CRYSTAL_VIEW.isEnabled() ? Combat.CRYSTAL_VIEW : null;
   }
}
