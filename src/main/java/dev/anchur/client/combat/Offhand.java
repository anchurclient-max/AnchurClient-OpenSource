package dev.anchur.client.combat;

import java.util.function.Predicate;
import net.minecraft.class_1304;
import net.minecraft.class_1511;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2371;
import net.minecraft.class_3489;
import net.minecraft.class_490;
import net.minecraft.class_746;
import net.minecraft.class_9334;

public class Offhand extends CombatModule {
   public final CombatModule.Mode mode = this.mode("Item", "Totem", new String[]{"Totem", "Crystal", "Gapple", "None"});
   public final CombatModule.Num health = this.num("Totem health", 14.0F, 0.0F, 36.0F, 1.0F, "hp");
   public final CombatModule.Bool crystalCheck = this.bool("Crystal danger", true);
   public final CombatModule.Num crystalRange = this.num("Crystal range", 6.0F, 1.0F, 16.0F, 0.5F, "m");
   public final CombatModule.Bool fallCheck = this.bool("Fall danger", true);
   public final CombatModule.Bool missingArmor = this.bool("Missing armor", true);
   public final CombatModule.Bool ignoreElytra = this.bool("Ignore elytra", false);
   public final CombatModule.Bool swordGapple = this.bool("Sword gapple", true);
   public final CombatModule.Bool whenNoTotems = this.bool("Gapple when no totems", true);
   public final CombatModule.Num delay = this.num("Delay", 0.0F, 0.0F, 500.0F, 10.0F, "ms");
   private long next;
   private static final Predicate<class_1799> TOTEM = s -> s.method_57826(class_9334.field_54274);
   private static final Predicate<class_1799> CRYSTAL = s -> s.method_31574(class_1802.field_8301);
   private static final Predicate<class_1799> GAPPLE = s -> s.method_31574(class_1802.field_8367) || s.method_31574(class_1802.field_8463);

   public Offhand() {
      super("offhand", "Offhand", "Keeps a totem, crystal or gapple in your offhand", "\ue1d7", "item/totem_of_undying");
      this.crystalRange.visibleWhen(this.crystalCheck::get);
   }

   @Override
   public void onTick() {
      class_746 p = this.mc.field_1724;
      if (p.method_5805() && !p.method_7325() && !p.method_68878()) {
         if (this.mc.field_1755 == null || this.mc.field_1755 instanceof class_490) {
            if (p.field_7512 == p.field_7498 && p.field_7498.method_34255().method_7960()) {
               if (System.currentTimeMillis() >= this.next) {
                  Predicate<class_1799> want = this.wanted();
                  if (want != null && !want.test(p.method_6079())) {
                     int slot = this.find(want);
                     if (slot >= 0) {
                        this.mc.field_1761.method_2906(p.field_7498.field_7763, slot, 40, class_1713.field_7791, p);
                        this.next = System.currentTimeMillis() + Math.round(this.delay.get());
                     }
                  }
               }
            }
         }
      }
   }

   private Predicate<class_1799> wanted() {
      class_746 p = this.mc.field_1724;
      if (this.danger()) {
         if (this.find(TOTEM) < 0 && !TOTEM.test(p.method_6079())) {
            return this.whenNoTotems.get() ? GAPPLE : null;
         } else {
            return TOTEM;
         }
      } else if (this.swordGapple.get() && this.mc.field_1690.field_1904.method_1434() && p.method_6047().method_31573(class_3489.field_42611)) {
         return GAPPLE;
      } else {
         String var2 = this.mode.get();

         return switch (var2) {
            case "Totem" -> TOTEM;
            case "Crystal" -> CRYSTAL;
            case "Gapple" -> GAPPLE;
            default -> null;
         };
      }
   }

   private boolean danger() {
      class_746 p = this.mc.field_1724;
      float hp = p.method_6032() + p.method_6067();
      if (hp <= this.health.get()) {
         return true;
      } else if (this.fallCheck.get() && !p.method_6128() && p.field_6017 > 3.0 && p.field_6017 - 3.0 >= hp - 1.0F) {
         return true;
      } else if (p.method_6128() && !this.ignoreElytra.get()) {
         return true;
      } else {
         if (this.missingArmor.get()) {
            for (class_1304 s : new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166}) {
               if (p.method_6118(s).method_7960() && (s != class_1304.field_6174 || !this.ignoreElytra.get())) {
                  return true;
               }
            }
         }

         if (this.crystalCheck.get()) {
            for (class_1511 c : this.mc.field_1687.method_18467(class_1511.class, p.method_5829().method_1014(this.crystalRange.get()))) {
               if (CrystalDamage.at(p, c.method_73189()) >= hp) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   private int find(Predicate<class_1799> want) {
      class_2371<class_1735> slots = this.mc.field_1724.field_7498.field_7761;

      for (int i = 9; i <= 44; i++) {
         if (want.test(((class_1735)slots.get(i)).method_7677())) {
            return i;
         }
      }

      return -1;
   }
}
