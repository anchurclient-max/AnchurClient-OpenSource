package dev.anchur.client.combat;

import java.util.Iterator;
import java.util.function.Predicate;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_1542;
import net.minecraft.class_1661;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_746;
import net.minecraft.class_2828.class_2831;

public final class Place {
   public static final Predicate<class_1799> OBSIDIAN = s -> s.method_31574(class_2246.field_10540.method_8389())
      || s.method_31574(class_2246.field_22423.method_8389())
      || s.method_31574(class_2246.field_10443.method_8389());

   private Place() {
   }

   public static int hotbarSlot(Predicate<class_1799> want) {
      class_1661 inv = class_310.method_1551().field_1724.method_31548();

      for (int i = 0; i < 9; i++) {
         if (want.test(inv.method_5438(i)) && inv.method_5438(i).method_7909() instanceof class_1747) {
            return i;
         }
      }

      return -1;
   }

   public static boolean free(class_2338 pos) {
      class_310 mc = class_310.method_1551();
      if (!mc.field_1687.method_8320(pos).method_45474()) {
         return false;
      } else {
         for (class_1297 e : mc.field_1687.method_8335((class_1297)null, new class_238(pos))) {
            if (!(e instanceof class_1542) && !(e instanceof class_1511) && e.method_5805() && e.field_23807) {
               return false;
            }
         }

         return true;
      }
   }

   public static boolean clearCrystal(class_2338 pos) {
      class_310 mc = class_310.method_1551();
      Iterator var2 = mc.field_1687.method_18467(class_1511.class, new class_238(pos)).iterator();
      if (var2.hasNext()) {
         class_1511 c = (class_1511)var2.next();
         mc.field_1761.method_2918(mc.field_1724, c);
         mc.field_1724.method_6104(class_1268.field_5808);
         return true;
      } else {
         return false;
      }
   }

   public static boolean block(class_2338 pos, Predicate<class_1799> want, boolean rotate, double reach) {
      class_310 mc = class_310.method_1551();
      class_746 p = mc.field_1724;
      if (!free(pos)) {
         return false;
      } else {
         class_3965 hit = null;
         class_243 eye = p.method_33571();
         double best = Double.MAX_VALUE;

         for (class_2350 d : class_2350.values()) {
            class_2338 n = pos.method_10093(d);
            class_2680 st = mc.field_1687.method_8320(n);
            if (!st.method_26215() && !st.method_45474()) {
               class_243 face = class_243.method_24953(n).method_1019(class_243.method_24954(d.method_10153().method_62675()).method_1021(0.5));
               double dist = eye.method_1022(face);
               if (!(dist > reach) && !(dist >= best)) {
                  best = dist;
                  hit = new class_3965(face, d.method_10153(), n, false);
               }
            }
         }

         if (hit == null) {
            return false;
         } else {
            int slot = hotbarSlot(want);
            if (slot < 0) {
               return false;
            } else {
               clearCrystal(pos);
               class_1661 inv = p.method_31548();
               int back = inv.method_67532();
               inv.method_61496(slot);
               if (rotate) {
                  class_243 dx = hit.method_17784().method_1020(eye);
                  float yaw = (float)(Math.toDegrees(Math.atan2(dx.field_1350, dx.field_1352)) - 90.0);
                  float pitch = (float)(-Math.toDegrees(Math.atan2(dx.field_1351, Math.sqrt(dx.field_1352 * dx.field_1352 + dx.field_1350 * dx.field_1350))));
                  p.field_3944.method_52787(new class_2831(yaw, pitch, p.method_24828(), p.field_5976));
               }

               boolean ok = mc.field_1761.method_2896(p, class_1268.field_5808, hit).method_23665();
               if (ok) {
                  p.method_6104(class_1268.field_5808);
               }

               inv.method_61496(back);
               return ok;
            }
         }
      }
   }
}
