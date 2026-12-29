package dev.anchur.client.combat;

import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_3532;
import net.minecraft.class_746;
import net.minecraft.class_2350.class_2353;

public class Surround extends CombatModule {
   public final CombatModule.Bool down = this.bool("Floor", true);
   public final CombatModule.Bool extend = this.bool("Extend", true);
   public final CombatModule.Bool corners = this.bool("Corners", false);
   public final CombatModule.Bool center = this.bool("Center", false);
   public final CombatModule.Num perTick = this.num("Blocks per tick", 4.0F, 1.0F, 8.0F, 1.0F, "");
   public final CombatModule.Bool disableOnY = this.bool("Disable on Y change", true);
   public final CombatModule.Bool rotate = this.bool("Rotate", true);
   private double startY;

   public Surround() {
      super("surround", "Surround", "Surrounds your feet with obsidian", "\ue158", "block/obsidian");
   }

   @Override
   protected void onEnable() {
      if (this.mc.field_1724 != null) {
         this.startY = this.mc.field_1724.method_23318();
         if (this.center.get() && this.mc.field_1724.method_24828()) {
            class_2338 b = this.mc.field_1724.method_24515();
            this.mc.field_1724.method_5814(b.method_10263() + 0.5, this.mc.field_1724.method_23318(), b.method_10260() + 0.5);
            this.mc.field_1724.method_18800(0.0, this.mc.field_1724.method_18798().field_1351, 0.0);
         }
      }
   }

   @Override
   public void onTick() {
      class_746 p = this.mc.field_1724;
      if (p.method_5805()) {
         if (this.disableOnY.get() && Math.abs(p.method_23318() - this.startY) > 0.6) {
            this.setEnabled(false);
         } else if (Place.hotbarSlot(Place.OBSIDIAN) >= 0) {
            int placed = 0;

            for (class_2338 pos : this.targets()) {
               if (placed >= this.perTick.get()) {
                  break;
               }

               if (Place.block(pos, Place.OBSIDIAN, this.rotate.get(), p.method_55754())) {
                  placed++;
               }
            }
         }
      }
   }

   private Set<class_2338> targets() {
      class_746 p = this.mc.field_1724;
      class_238 bb = p.method_5829();
      int y = class_3532.method_15357(p.method_23318() + 0.2);
      Set<class_2338> feet = new LinkedHashSet<>();
      if (this.extend.get()) {
         for (int x = class_3532.method_15357(bb.field_1323 + 0.001); x <= class_3532.method_15357(bb.field_1320 - 0.001); x++) {
            for (int z = class_3532.method_15357(bb.field_1321 + 0.001); z <= class_3532.method_15357(bb.field_1324 - 0.001); z++) {
               feet.add(new class_2338(x, y, z));
            }
         }
      } else {
         feet.add(new class_2338(p.method_31477(), y, p.method_31479()));
      }

      Set<class_2338> out = new LinkedHashSet<>();

      for (class_2338 f : feet) {
         if (this.down.get()) {
            out.add(f.method_10074());
         }

         for (class_2350 d : class_2353.field_11062) {
            class_2338 n = f.method_10093(d);
            if (!feet.contains(n)) {
               out.add(n);
            }
         }

         if (this.corners.get()) {
            for (int[] c : new int[][]{{1, 1}, {1, -1}, {-1, 1}, {-1, -1}}) {
               class_2338 n = f.method_10069(c[0], 0, c[1]);
               if (!feet.contains(n)) {
                  out.add(n);
               }
            }
         }
      }

      return out;
   }
}
