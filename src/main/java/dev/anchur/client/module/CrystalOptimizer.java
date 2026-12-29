package dev.anchur.client.module;

import dev.anchur.client.config.Settings;
import dev.anchur.client.mixin.MinecraftAccessor;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1511;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_5134;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_1297.class_5529;
import net.minecraft.class_1322.class_1323;

public final class CrystalOptimizer {
   private static final Map<Integer, CrystalOptimizer.Hidden> HIDDEN = new HashMap<>();
   private static final Set<Integer> KEPT = new HashSet<>();
   private static class_638 world;

   public static void attacked(class_310 mc, class_1297 target) {
      if (Modules.CRYSTAL_OPTIMIZER.isEnabled() && Settings.crystalOptInstant && mc.field_1687 != null && mc.field_1724 != null) {
         if (target instanceof class_1511 crystal && crystal.method_5805() && !mc.field_1724.method_7325()) {
            sameWorld(mc);
            if (!KEPT.contains(crystal.method_5628()) && breaks(mc.field_1724)) {
               HIDDEN.put(
                  crystal.method_5628(), new CrystalOptimizer.Hidden(crystal, System.currentTimeMillis() + 400L + 2L * AutoCrystal.answerTime(mc.field_1724))
               );
               mc.field_1687.method_2945(crystal.method_5628(), class_5529.field_26999);
               mc.field_1773.method_3190(1.0F);
            }
         }
      }
   }

   private static boolean breaks(class_746 player) {
      double[] damage = new double[]{player.method_45326(class_5134.field_23721)};
      player.method_6047().method_57354(class_1304.field_6173, (attribute, modifier) -> {
         if (attribute.equals(class_5134.field_23721) && modifier.comp_2450() == class_1323.field_6328) {
            damage[0] += modifier.comp_2449();
         }
      });
      class_1293 strength = player.method_6112(class_1294.field_5910);
      class_1293 weakness = player.method_6112(class_1294.field_5911);
      if (strength != null) {
         damage[0] += 3 * (strength.method_5578() + 1);
      }

      if (weakness != null) {
         damage[0] -= 4 * (weakness.method_5578() + 1);
      }

      return damage[0] > 0.0;
   }

   public static void removedByServer(int id) {
      HIDDEN.remove(id);
      KEPT.remove(id);
   }

   public static void tick(class_310 mc) {
      if (!HIDDEN.isEmpty() || !KEPT.isEmpty()) {
         if (mc.field_1687 == null) {
            HIDDEN.clear();
            KEPT.clear();
            world = null;
         } else {
            sameWorld(mc);
            long now = System.currentTimeMillis();
            Iterator<Entry<Integer, CrystalOptimizer.Hidden>> it = HIDDEN.entrySet().iterator();

            while (it.hasNext()) {
               Entry<Integer, CrystalOptimizer.Hidden> e = it.next();
               if (now >= e.getValue().until()) {
                  it.remove();
                  if (mc.field_1687.method_8469(e.getKey()) == null) {
                     class_1511 old = e.getValue().crystal();
                     class_1511 back = new class_1511(mc.field_1687, old.method_23317(), old.method_23318(), old.method_23321());
                     back.method_5838(old.method_5628());
                     back.method_5826(old.method_5667());
                     back.method_6839(old.method_6836());
                     back.method_6837(old.method_6838());
                     back.field_7034 = old.field_7034;
                     KEPT.add(old.method_5628());
                     mc.field_1687.method_53875(back);
                  }
               }
            }
         }
      }
   }

   private static void sameWorld(class_310 mc) {
      if (world != mc.field_1687) {
         HIDDEN.clear();
         KEPT.clear();
         world = mc.field_1687;
      }
   }

   public static void beforeKeys(class_310 mc) {
      if (Modules.CRYSTAL_OPTIMIZER.isEnabled() && mc.field_1724 != null && mc.field_1687 != null && mc.field_1765 != null) {
         MinecraftAccessor clicks = (MinecraftAccessor)mc;
         boolean atCrystal = mc.field_1765 instanceof class_3966 eh && eh.method_17782() instanceof class_1511;
         if (Settings.crystalOptNoMiss && atCrystal && clicks.getMissTime() > 0) {
            clicks.setMissTime(0);
         }

         if (Settings.crystalOptFastPlace) {
            if (mc.field_1724.method_6047().method_31574(class_1802.field_8301) || mc.field_1724.method_6079().method_31574(class_1802.field_8301)) {
               boolean atBase = mc.field_1765 instanceof class_3965 hit && AutoCrystal.isBase(mc.field_1687.method_8320(hit.method_17777()));
               int left = clicks.getRightClickDelay();
               if ((atCrystal || atBase) && left > 0 && 4 - left >= Settings.crystalOptPlaceDelay) {
                  clicks.setRightClickDelay(0);
               }
            }
         }
      }
   }

   private CrystalOptimizer() {
   }

   private record Hidden(class_1511 crystal, long until) {
   }
}
