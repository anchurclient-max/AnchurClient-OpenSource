package dev.anchur.client.combat;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2353;

public final class Holes {
   private static final int[][][] SHAPES = new int[][][]{{{0, 0}}, {{0, 0}, {1, 0}}, {{0, 0}, {0, 1}}, {{0, 0}, {1, 0}, {0, 1}, {1, 1}}};

   private Holes() {
   }

   public static boolean blastProof(class_2680 s) {
      return !s.method_26215() && s.method_26204().method_9520() >= 600.0F;
   }

   private static boolean open(class_1937 l, class_2338 p) {
      return l.method_8320(p).method_26220(l, p).method_1110() && l.method_8320(p.method_10084()).method_26220(l, p.method_10084()).method_1110();
   }

   public static List<Holes.Hole> scan(class_2338 center, int h, int v) {
      class_1937 l = class_310.method_1551().field_1687;
      List<Holes.Hole> out = new ArrayList<>();
      if (l == null) {
         return out;
      } else {
         class_2339 m = new class_2339();

         for (int y = center.method_10264() - v; y <= center.method_10264() + v; y++) {
            for (int x = center.method_10263() - h; x <= center.method_10263() + h; x++) {
               for (int z = center.method_10260() - h; z <= center.method_10260() + h; z++) {
                  m.method_10103(x, y, z);
                  if (open(l, m)) {
                     class_2680 below = l.method_8320(m.method_10074());
                     if (blastProof(below)) {
                        for (int[][] shape : SHAPES) {
                           Holes.Hole hole = tryShape(l, m.method_10062(), shape);
                           if (hole != null) {
                              out.add(hole);
                              break;
                           }
                        }
                     }
                  }
               }
            }
         }

         return out;
      }
   }

   private static Holes.Hole tryShape(class_1937 l, class_2338 origin, int[][] shape) {
      boolean bedrock = true;
      int w = 1;
      int d = 1;

      for (int[] c : shape) {
         w = Math.max(w, c[0] + 1);
         d = Math.max(d, c[1] + 1);
      }

      for (int[] c : shape) {
         class_2338 cell = origin.method_10069(c[0], 0, c[1]);
         if (!open(l, cell)) {
            return null;
         }

         class_2680 below = l.method_8320(cell.method_10074());
         if (!blastProof(below)) {
            return null;
         }

         bedrock &= below.method_27852(class_2246.field_9987);

         for (class_2350 dir : class_2353.field_11062) {
            int nx = c[0] + dir.method_10148();
            int nz = c[1] + dir.method_10165();
            boolean inside = false;

            for (int[] o : shape) {
               if (o[0] == nx && o[1] == nz) {
                  inside = true;
               }
            }

            if (!inside) {
               class_2680 side = l.method_8320(cell.method_10093(dir));
               if (!blastProof(side)) {
                  return null;
               }

               bedrock &= side.method_27852(class_2246.field_9987);
            }
         }
      }

      return new Holes.Hole(origin, w, d, bedrock);
   }

   public record Hole(class_2338 min, int w, int d, boolean bedrock) {
      public class_238 box() {
         return new class_238(
            this.min.method_10263(),
            this.min.method_10264(),
            this.min.method_10260(),
            this.min.method_10263() + this.w,
            this.min.method_10264() + 1,
            this.min.method_10260() + this.d
         );
      }

      public class_243 bottomCenter() {
         return new class_243(this.min.method_10263() + this.w / 2.0, this.min.method_10264(), this.min.method_10260() + this.d / 2.0);
      }

      public boolean contains(class_2338 p) {
         return p.method_10264() == this.min.method_10264()
            && p.method_10263() >= this.min.method_10263()
            && p.method_10263() < this.min.method_10263() + this.w
            && p.method_10260() >= this.min.method_10260()
            && p.method_10260() < this.min.method_10260() + this.d;
      }
   }
}
