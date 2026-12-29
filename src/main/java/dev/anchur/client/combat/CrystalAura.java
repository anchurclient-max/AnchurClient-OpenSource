package dev.anchur.client.combat;

import dev.anchur.client.camera.CameraState;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1511;
import net.minecraft.class_1661;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_746;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public class CrystalAura extends CombatModule {
   public final CombatModule.Num targetRange = this.num("Target range", 10.0F, 4.0F, 16.0F, 0.5F, "m");
   public final CombatModule.Bool players = this.bool("Players", true);
   public final CombatModule.Bool mobs = this.bool("Mobs", false);
   public final CombatModule.Bool place = this.bool("Place", true);
   public final CombatModule.Bool breakCrystals = this.bool("Break", true);
   public final CombatModule.Num range = this.num("Range", 4.5F, 1.0F, 6.0F, 0.1F, "m");
   public final CombatModule.Num wallsRange = this.num("Walls range", 3.0F, 0.0F, 6.0F, 0.1F, "m");
   public final CombatModule.Num placeDelay = this.num("Place delay", 50.0F, 0.0F, 1000.0F, 10.0F, "ms");
   public final CombatModule.Num breakDelay = this.num("Break delay", 50.0F, 0.0F, 1000.0F, 10.0F, "ms");
   public final CombatModule.Num minDamage = this.num("Min enemy damage", 5.0F, 0.0F, 20.0F, 0.5F, "");
   public final CombatModule.Num maxSelf = this.num("Max self damage", 6.0F, 0.0F, 20.0F, 0.5F, "");
   public final CombatModule.Bool antiSuicide = this.bool("Anti suicide", true);
   public final CombatModule.Bool efficient = this.bool("Efficient", true);
   public final CombatModule.Mode switchMode = this.mode("Switch", "Silent", new String[]{"None", "Normal", "Silent"});
   public final CombatModule.Bool rotate = this.bool("Rotate", true);
   public final CombatModule.Bool pauseEating = this.bool("Pause while eating", true);
   private long nextPlace;
   private long nextBreak;
   public class_1309 target;

   public CrystalAura() {
      super("crystalaura", "Crystal Aura", "Places and breaks crystals at the best spot to hurt the closest enemy", "\ue242", "item/end_crystal");
   }

   @Override
   protected void onDisable() {
      this.target = null;
   }

   @Override
   public void onTick() {
      class_746 p = this.mc.field_1724;
      if (this.mc.field_1755 == null && p.method_5805() && !p.method_7325() && !CameraState.freecam) {
         if (!this.pauseEating.get() || !p.method_6115()) {
            this.target = Targets.closest(this.targetRange.get(), this.players.get(), this.mobs.get(), true, 360.0F);
            if (this.target != null) {
               long now = System.currentTimeMillis();
               if (this.breakCrystals.get() && now >= this.nextBreak) {
                  class_1511 c = this.bestCrystal();
                  if (c != null) {
                     this.look(c.method_73189().method_1031(0.0, 0.5, 0.0));
                     this.mc.field_1761.method_2918(p, c);
                     p.method_6104(class_1268.field_5808);
                     this.nextBreak = now + Math.round(this.breakDelay.get());
                  }
               }

               if (this.place.get() && now >= this.nextPlace) {
                  class_3965 spot = this.bestPlace();
                  if (spot != null && this.placeAt(spot)) {
                     this.nextPlace = now + Math.round(this.placeDelay.get());
                  }
               }
            }
         }
      }
   }

   private boolean worth(float toTarget, float toSelf) {
      float hp = this.mc.field_1724.method_6032() + this.mc.field_1724.method_6067();
      if (toTarget < this.minDamage.get() && toTarget < this.target.method_6032() + this.target.method_6067()) {
         return false;
      } else if (toSelf > this.maxSelf.get()) {
         return false;
      } else {
         return this.antiSuicide.get() && toSelf >= hp ? false : !this.efficient.get() || toTarget > toSelf;
      }
   }

   private class_1511 bestCrystal() {
      class_1511 best = null;
      float bestDmg = -1.0F;
      class_238 area = this.mc.field_1724.method_5829().method_1014(this.range.get() + 1.0F);

      for (class_1511 c : this.mc.field_1687.method_8390(class_1511.class, area, e -> e.method_5805() && !e.method_31481())) {
         double r = Targets.reach(c);
         if (!(r > this.range.get()) && (this.mc.field_1724.method_6057(c) || !(r > this.wallsRange.get()))) {
            class_243 boom = c.method_73189();
            float t = CrystalDamage.at(this.target, boom);
            float s = CrystalDamage.at(this.mc.field_1724, boom);
            if (this.worth(t, s) && !(t <= bestDmg)) {
               bestDmg = t;
               best = c;
            }
         }
      }

      return best;
   }

   private class_3965 bestPlace() {
      class_746 p = this.mc.field_1724;
      class_243 eye = p.method_33571();
      int r = (int)Math.ceil(this.range.get());
      class_2338 c = p.method_24515();
      class_3965 best = null;
      float bestDmg = -1.0F;

      for (int x = -r; x <= r; x++) {
         for (int y = -r; y <= r; y++) {
            for (int z = -r; z <= r; z++) {
               class_2338 base = c.method_10069(x, y, z);
               class_2680 st = this.mc.field_1687.method_8320(base);
               if (st.method_27852(class_2246.field_10540) || st.method_27852(class_2246.field_9987)) {
                  class_2338 above = base.method_10084();
                  if (this.mc.field_1687.method_22347(above)
                     && this.mc
                        .field_1687
                        .method_8335(
                           (class_1297)null,
                           new class_238(
                              above.method_10263(),
                              above.method_10264(),
                              above.method_10260(),
                              above.method_10263() + 1,
                              above.method_10264() + 2,
                              above.method_10260() + 1
                           )
                        )
                        .isEmpty()) {
                     class_243 face = class_243.method_24953(base).method_1031(0.0, 0.5, 0.0);
                     double dist = eye.method_1022(face);
                     if (!(dist > this.range.get())) {
                        class_3965 hit = this.mc.field_1687.method_17742(new class_3959(eye, face, class_3960.field_17559, class_242.field_1348, p));
                        boolean visible = hit.method_17783() == class_240.field_1332 && hit.method_17777().equals(base);
                        if (visible || !(dist > this.wallsRange.get())) {
                           class_243 boom = new class_243(base.method_10263() + 0.5, base.method_10264() + 1, base.method_10260() + 0.5);
                           float t = CrystalDamage.at(this.target, boom);
                           if (!(t <= bestDmg)) {
                              float s = CrystalDamage.at(p, boom);
                              if (this.worth(t, s)) {
                                 bestDmg = t;
                                 best = visible ? hit : new class_3965(face, class_2350.field_11036, base, false);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return best;
   }

   private boolean placeAt(class_3965 hit) {
      class_746 p = this.mc.field_1724;
      class_1661 inv = p.method_31548();
      int back = -1;
      class_1268 hand;
      if (p.method_6079().method_31574(class_1802.field_8301)) {
         hand = class_1268.field_5810;
      } else if (p.method_6047().method_31574(class_1802.field_8301)) {
         hand = class_1268.field_5808;
      } else {
         if (this.switchMode.is("None")) {
            return false;
         }

         int slot = -1;

         for (int i = 0; i < 9; i++) {
            if (inv.method_5438(i).method_31574(class_1802.field_8301)) {
               slot = i;
               break;
            }
         }

         if (slot < 0) {
            return false;
         }

         if (this.switchMode.is("Silent")) {
            back = inv.method_67532();
         }

         inv.method_61496(slot);
         hand = class_1268.field_5808;
      }

      this.look(hit.method_17784());
      boolean ok = this.mc.field_1761.method_2896(p, hand, hit).method_23665();
      if (ok) {
         p.method_6104(hand);
      }

      if (back >= 0) {
         inv.method_61496(back);
      }

      return ok;
   }

   private void look(class_243 point) {
      if (this.rotate.get()) {
         Targets.lookSilently(point);
      }
   }
}
