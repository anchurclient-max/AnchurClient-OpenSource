package dev.anchur.client.combat;

import java.util.List;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_746;

public class HoleAnchor extends CombatModule {
   public final CombatModule.Num maxDistance = this.num("Max distance", 4.0F, 0.5F, 6.0F, 0.1F, "m");
   public final CombatModule.Num hSpeed = this.num("Horizontal speed", 0.3F, 0.0F, 2.0F, 0.05F, "");
   public final CombatModule.Num vSpeed = this.num("Vertical speed", 0.1F, 0.0F, 2.0F, 0.05F, "");
   private class_243 goal;

   public HoleAnchor() {
      super("holeanchor", "Hole Anchor", "Pulls you into nearby safe holes", "\ue121", "block/obsidian");
   }

   @Override
   protected void onEnable() {
      this.goal = null;
   }

   @Override
   public void onTick() {
      class_746 p = this.mc.field_1724;
      if (p.method_5805() && !p.method_7325() && !p.method_6128() && !p.method_5681() && !p.method_31549().field_7479) {
         int r = (int)Math.ceil(this.maxDistance.get());
         List<Holes.Hole> holes = Holes.scan(p.method_24515(), r, r);
         class_243 pos = p.method_73189();
         this.goal = null;

         for (Holes.Hole h : holes) {
            if (h.box().method_994(p.method_5829())) {
               this.goal = h.bottomCenter();
               break;
            }
         }

         if (this.goal == null) {
            double best = this.maxDistance.get() * this.maxDistance.get();

            for (Holes.Hole hx : holes) {
               if (!(hx.min().method_10264() + 1 > pos.field_1351 + 0.001)) {
                  class_243 c = hx.bottomCenter();
                  double d = c.method_1025(pos);
                  if (d < best) {
                     best = d;
                     this.goal = c;
                  }
               }
            }
         }

         if (this.goal != null) {
            class_243 delta = this.goal.method_1020(pos);
            class_243 mv = p.method_18798();
            double hxx = mv.field_1352;
            double hz = mv.field_1350;
            double y = mv.field_1351;
            double hd = Math.hypot(delta.field_1352, delta.field_1350);
            if (this.hSpeed.get() <= 0.0F) {
               class_238 bb = p.method_5829();
               if (bb.field_1323 > this.goal.field_1352 - 0.5
                  && bb.field_1320 < this.goal.field_1352 + 0.5
                  && bb.field_1321 > this.goal.field_1350 - 0.5
                  && bb.field_1324 < this.goal.field_1350 + 0.5) {
                  hz = 0.0;
                  hxx = 0.0;
               }
            } else {
               double lim = Math.max((double)this.hSpeed.get(), Math.hypot(mv.field_1352, mv.field_1350));
               if (hd > lim) {
                  hxx = delta.field_1352 / hd * lim;
                  hz = delta.field_1350 / hd * lim;
               } else {
                  hxx = delta.field_1352;
                  hz = delta.field_1350;
               }
            }

            if (this.vSpeed.get() > 0.0F && delta.field_1351 < -0.05) {
               y = Math.min(y, -Math.max((double)this.vSpeed.get(), Math.abs(mv.field_1351)));
            }

            p.method_18800(hxx, y, hz);
         }
      } else {
         this.goal = null;
      }
   }
}
