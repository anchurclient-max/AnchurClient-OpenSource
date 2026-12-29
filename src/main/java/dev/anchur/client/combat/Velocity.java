package dev.anchur.client.combat;

import net.minecraft.class_243;
import net.minecraft.class_310;

public class Velocity extends CombatModule {
   public final CombatModule.Num horizontal = this.num("Horizontal", 0.0F, 0.0F, 100.0F, 5.0F, "%");
   public final CombatModule.Num vertical = this.num("Vertical", 0.0F, 0.0F, 100.0F, 5.0F, "%");
   public final CombatModule.Bool explosions = this.bool("Explosions", true);

   public Velocity() {
      super("velocity", "Velocity", "Reduces the knockback you take", "\ue1b0", "item/slime_ball");
   }

   public static class_243 before(boolean explosion) {
      Velocity v = Combat.VELOCITY;
      class_310 mc = class_310.method_1551();
      return v.isEnabled() && mc.field_1724 != null && (!explosion || v.explosions.get()) ? mc.field_1724.method_18798() : null;
   }

   public static void after(class_243 before) {
      Velocity v = Combat.VELOCITY;
      class_310 mc = class_310.method_1551();
      if (v.isEnabled() && before != null && mc.field_1724 != null) {
         class_243 now = mc.field_1724.method_18798();
         class_243 d = now.method_1020(before);
         if (!(d.method_1027() < 1.0E-8)) {
            double h = v.horizontal.get() / 100.0;
            double y = v.vertical.get() / 100.0;
            mc.field_1724.method_18800(before.field_1352 + d.field_1352 * h, before.field_1351 + d.field_1351 * y, before.field_1350 + d.field_1350 * h);
         }
      }
   }
}
