package dev.anchur.client.combat;

import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_746;

public class HoleFiller extends CombatModule {
   public final CombatModule.Num range = this.num("Range", 4.5F, 1.0F, 6.0F, 0.5F, "m");
   public final CombatModule.Bool smart = this.bool("Only near enemies", true);
   public final CombatModule.Num area = this.num("Enemy area", 2.0F, 1.0F, 5.0F, 1.0F, "m");
   public final CombatModule.Bool doubles = this.bool("Double holes", true);
   public final CombatModule.Num perTick = this.num("Blocks per tick", 2.0F, 1.0F, 6.0F, 1.0F, "");
   public final CombatModule.Num delay = this.num("Delay", 2.0F, 0.0F, 20.0F, 1.0F, "t");
   public final CombatModule.Bool rotate = this.bool("Rotate", true);
   private int wait;

   public HoleFiller() {
      super("holefiller", "Hole Filler", "Fills holes near enemies with obsidian", "\ue061", "block/crying_obsidian");
      this.area.visibleWhen(this.smart::get);
   }

   @Override
   public void onTick() {
      if (this.wait-- <= 0) {
         class_746 p = this.mc.field_1724;
         if (p.method_5805() && Place.hotbarSlot(Place.OBSIDIAN) >= 0) {
            int r = (int)Math.ceil(this.range.get());
            class_2338 me = p.method_24515();
            int placed = 0;

            for (Holes.Hole h : Holes.scan(me, r, r)) {
               if ((this.doubles.get() || h.w() <= 1 && h.d() <= 1)
                  && !h.box().method_1014(0.5).method_994(p.method_5829())
                  && (!this.smart.get() || this.enemyNear(h))) {
                  for (int x = 0; x < h.w(); x++) {
                     for (int z = 0; z < h.d() && !(placed >= this.perTick.get()); z++) {
                        class_2338 cell = h.min().method_10069(x, 0, z);
                        if (!(p.method_33571().method_1022(cell.method_46558()) > this.range.get())
                           && Place.block(cell, Place.OBSIDIAN, this.rotate.get(), this.range.get())) {
                           placed++;
                        }
                     }
                  }
               }
            }

            if (placed > 0) {
               this.wait = Math.round(this.delay.get());
            }
         }
      }
   }

   private boolean enemyNear(Holes.Hole h) {
      class_238 box = h.box().method_1009(this.area.get(), 3.0, this.area.get());

      for (class_1657 o : this.mc.field_1687.method_18456()) {
         if (Targets.valid(o, true, false) && o.method_5829().method_994(box) && !h.box().method_994(o.method_5829())) {
            return true;
         }
      }

      return false;
   }
}
