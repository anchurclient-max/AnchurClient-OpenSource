package dev.anchur.client.combat;

import net.minecraft.class_1267;
import net.minecraft.class_1280;
import net.minecraft.class_1282;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1887;
import net.minecraft.class_1890;
import net.minecraft.class_1893;
import net.minecraft.class_2378;
import net.minecraft.class_243;
import net.minecraft.class_5134;
import net.minecraft.class_7924;
import net.minecraft.class_9892;
import net.minecraft.class_6880.class_6883;

public final class CrystalDamage {
   private static final class_1304[] ARMOR = new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166};

   private CrystalDamage() {
   }

   public static float at(class_1309 e, class_243 boom) {
      if (!(e instanceof class_1657 p && (p.method_68878() || p.method_7325()))) {
         double diameter = 12.0;
         double dist = Math.sqrt(e.method_5707(boom)) / diameter;
         if (dist > 1.0) {
            return 0.0F;
         } else {
            double seen;
            try {
               seen = class_9892.method_61731(boom, e);
            } catch (Throwable var22) {
               seen = 1.0;
            }

            double impact = (1.0 - dist) * seen;
            float dmg = (float)((impact * impact + impact) / 2.0 * 7.0 * diameter + 1.0);
            if (e instanceof class_1657) {
               class_1267 diff = e.method_73183().method_8407();

               dmg = switch (diff) {
                  case field_5801 -> 0.0F;
                  case field_5805 -> Math.min(dmg / 2.0F + 1.0F, dmg);
                  case field_5802 -> dmg;
                  case field_5807 -> dmg * 1.5F;
                  default -> throw new MatchException(null, null);
               };
            }

            class_1282 src = e.method_73183().method_48963().method_48819(null, null);
            dmg = class_1280.method_5496(e, dmg, src, e.method_6096(), (float)e.method_45325(class_5134.field_23725));
            class_1293 res = e.method_6112(class_1294.field_5907);
            if (res != null) {
               dmg *= Math.max(0.0F, 1.0F - (res.method_5578() + 1) * 0.2F);
            }

            int prot = 0;

            try {
               class_2378<class_1887> reg = e.method_73183().method_30349().method_30530(class_7924.field_41265);
               class_6883<class_1887> px = reg.method_46747(class_1893.field_9111);
               class_6883<class_1887> b = reg.method_46747(class_1893.field_9107);

               for (class_1304 s : ARMOR) {
                  class_1799 st = e.method_6118(s);
                  prot += class_1890.method_8225(px, st) + class_1890.method_8225(b, st) * 2;
               }
            } catch (Exception var23) {
            }

            return class_1280.method_5497(dmg, Math.min(20, prot));
         }
      } else {
         return 0.0F;
      }
   }
}
