package dev.anchur.client.combat;

import net.minecraft.class_10192;
import net.minecraft.class_1304;
import net.minecraft.class_1713;
import net.minecraft.class_1723;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_1887;
import net.minecraft.class_1890;
import net.minecraft.class_1893;
import net.minecraft.class_2378;
import net.minecraft.class_490;
import net.minecraft.class_5134;
import net.minecraft.class_746;
import net.minecraft.class_7924;
import net.minecraft.class_9285;
import net.minecraft.class_9334;
import net.minecraft.class_9285.class_9287;

public class AutoArmor extends CombatModule {
   private static final class_1304[] SLOTS = new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166};
   public final CombatModule.Num delay = this.num("Delay", 2.0F, 0.0F, 10.0F, 1.0F, "t");
   public final CombatModule.Bool onlyInInventory = this.bool("Only in inventory", false);
   public final CombatModule.Bool skipBreaking = this.bool("Skip low durability", true);
   private int wait;

   public AutoArmor() {
      super("autoarmor", "Auto Armor", "Puts on the best armor in your inventory", "\ue158", "item/diamond_chestplate");
   }

   @Override
   public void onTick() {
      if (this.wait > 0) {
         this.wait--;
      } else {
         class_746 p = this.mc.field_1724;
         if (p.method_5805() && !p.method_7325() && !p.method_68878()) {
            boolean invOpen = this.mc.field_1755 instanceof class_490;
            if (this.onlyInInventory.get() ? invOpen : this.mc.field_1755 == null || invOpen) {
               class_1723 menu = p.field_7498;
               if (p.field_7512 == menu && menu.method_34255().method_7960()) {
                  for (int a = 0; a < 4; a++) {
                     class_1304 slot = SLOTS[a];
                     int armorIndex = 5 + a;
                     class_1799 worn = ((class_1735)menu.field_7761.get(armorIndex)).method_7677();
                     double wornScore = worn.method_7960() ? -1.0 : this.score(worn);
                     int best = -1;
                     double bestScore = Math.max(0.0, wornScore);

                     for (int i = 9; i <= 44; i++) {
                        class_1799 s = ((class_1735)menu.field_7761.get(i)).method_7677();
                        if (!s.method_7960()) {
                           class_10192 eq = (class_10192)s.method_58694(class_9334.field_54196);
                           if (eq != null
                              && eq.comp_3174() == slot
                              && (!this.skipBreaking.get() || !s.method_7963() || s.method_7936() - s.method_7919() >= 10)) {
                              double sc = this.score(s);
                              if (sc > bestScore + 1.0E-6) {
                                 bestScore = sc;
                                 best = i;
                              }
                           }
                        }
                     }

                     if (best >= 0) {
                        int id = menu.field_7763;
                        if (worn.method_7960()) {
                           this.mc.field_1761.method_2906(id, best, 0, class_1713.field_7794, p);
                        } else {
                           this.mc.field_1761.method_2906(id, best, 0, class_1713.field_7790, p);
                           this.mc.field_1761.method_2906(id, armorIndex, 0, class_1713.field_7790, p);
                           this.mc.field_1761.method_2906(id, best, 0, class_1713.field_7790, p);
                        }

                        this.wait = Math.round(this.delay.get());
                        return;
                     }
                  }
               }
            }
         }
      }
   }

   private double score(class_1799 s) {
      class_9285 mods = (class_9285)s.method_58695(class_9334.field_49636, class_9285.field_49326);
      double armor = 0.0;
      double tough = 0.0;

      for (class_9287 e : mods.comp_2393()) {
         if (e.comp_2395().equals(class_5134.field_23724)) {
            armor += e.comp_2396().comp_2449();
         } else if (e.comp_2395().equals(class_5134.field_23725)) {
            tough += e.comp_2396().comp_2449();
         }
      }

      if (armor <= 0.0) {
         return 0.0;
      } else {
         int prot = 0;

         try {
            class_2378<class_1887> reg = this.mc.field_1687.method_30349().method_30530(class_7924.field_41265);
            prot = class_1890.method_8225(reg.method_46747(class_1893.field_9111), s);
         } catch (Exception var9) {
         }

         return armor + tough * 0.5 + prot * 0.75;
      }
   }
}
