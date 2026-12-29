package dev.anchur.client.combat;

import net.minecraft.class_1297;

public class Hitbox extends CombatModule {
   public final CombatModule.Num size = this.num("Size", 0.1F, 0.0F, 1.0F, 0.05F, "m");
   public final CombatModule.Bool players = this.bool("Players", true);
   public final CombatModule.Bool mobs = this.bool("Mobs", true);

   public Hitbox() {
      super("hitbox", "Hitboxes", "Makes other players' and mobs' hitboxes bigger", "\ue112", "item/target");
   }

   public static float extra(class_1297 e) {
      Hitbox h = Combat.HITBOX;
      if (h.isEnabled() && h.mc.field_1724 != null) {
         return Targets.valid(e, h.players.get(), h.mobs.get()) ? h.size.get() : 0.0F;
      } else {
         return 0.0F;
      }
   }
}
