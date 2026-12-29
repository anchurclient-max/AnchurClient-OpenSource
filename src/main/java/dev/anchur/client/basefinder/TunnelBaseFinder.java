package dev.anchur.client.basefinder;

import dev.anchur.client.config.Settings;
import dev.anchur.client.hud.Notifications;
import dev.anchur.client.module.ChunkFinders;
import dev.anchur.client.module.Modules;
import net.minecraft.class_1268;
import net.minecraft.class_1661;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3486;
import net.minecraft.class_638;
import net.minecraft.class_746;

public final class TunnelBaseFinder {
   private static boolean active;
   private static class_2350 dir = class_2350.field_11043;
   private static class_2338 start;
   private static int ticks;
   private static boolean walking;

   public static void tick(class_310 mc) {
      boolean on = Modules.TUNNEL_BASE_FINDER.isEnabled() && mc.field_1724 != null && mc.field_1687 != null && mc.field_1761 != null;
      if (!on) {
         if (active) {
            stop(mc);
         }
      } else {
         class_746 p = mc.field_1724;
         if (!active) {
            active = true;
            dir = p.method_5735();
            start = p.method_24515();
            ticks = 0;
            Notifications.alert(Modules.TUNNEL_BASE_FINDER, "Tunnelling " + dir.method_10151(), 16766282);
         }

         if (mc.field_1755 != null) {
            release(mc);
         } else {
            ticks++;
            class_2338 feet = p.method_24515();
            int gone = Math.abs(
               (feet.method_10263() - start.method_10263()) * dir.method_10148() + (feet.method_10260() - start.method_10260()) * dir.method_10165()
            );
            if (Settings.tunnelMaxDistance > 0 && gone >= Settings.tunnelMaxDistance) {
               finish(mc, "Dug " + gone + " blocks, stopped");
            } else if (p.field_6235 > 0) {
               finish(mc, "Took damage, stopped");
            } else {
               if (ticks % 10 == 0) {
                  String base = BaseFinders.baseNear(feet.method_10263(), feet.method_10260(), Math.max(0, Settings.tunnelBaseRadius));
                  if (base != null) {
                     finish(mc, "Base found: " + base);
                     return;
                  }
               }

               class_638 level = mc.field_1687;
               String hazard = hazard(level, feet);
               if (hazard != null) {
                  finish(mc, hazard + ", stopped at " + feet.method_10263() + ", " + feet.method_10264() + ", " + feet.method_10260());
               } else {
                  class_2338 f = feet.method_10093(dir);
                  class_2338 h = f.method_10084();
                  if (blocks(level, h)) {
                     mine(mc, h);
                  } else if (blocks(level, f)) {
                     mine(mc, f);
                  } else {
                     class_243 target = class_243.method_24955(f);
                     double dx = target.field_1352 - p.method_23317();
                     double dz = target.field_1350 - p.method_23321();
                     float yaw = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
                     p.method_36456(yaw);
                     p.method_5847(yaw);
                     p.method_36457(12.0F);
                     mc.field_1690.field_1894.method_23481(true);
                     walking = true;
                  }
               }
            }
         }
      }
   }

   private static boolean blocks(class_638 level, class_2338 pos) {
      class_2680 st = level.method_8320(pos);
      return !st.method_26215() && !st.method_26220(level, pos).method_1110();
   }

   private static String hazard(class_638 level, class_2338 feet) {
      class_2350 left = dir.method_10160();
      class_2350 right = dir.method_10170();
      int look = Math.max(1, Math.min(5, Settings.tunnelLookahead));

      for (int i = 1; i <= look; i++) {
         class_2338 lo = feet.method_10079(dir, i);
         class_2338 hi = lo.method_10084();
         class_2338[] around = new class_2338[]{
            lo.method_10093(left),
            lo.method_10093(right),
            hi.method_10093(left),
            hi.method_10093(right),
            hi.method_10084(),
            lo.method_10074(),
            i == look ? lo.method_10093(dir) : null,
            i == look ? hi.method_10093(dir) : null
         };

         for (class_2338 q : new class_2338[]{lo, hi}) {
            class_2680 st = level.method_8320(q);
            if (st.method_26227().method_15767(class_3486.field_15518)) {
               return "Lava ahead";
            }

            if (st.method_26227().method_15767(class_3486.field_15517)) {
               return "Water ahead";
            }

            if (i >= 2 && st.method_26215() && Settings.tunnelStopCaves) {
               return "Cave ahead";
            }
         }

         for (class_2338 q : around) {
            if (q != null) {
               class_2680 stx = level.method_8320(q);
               if (stx.method_26227().method_15767(class_3486.field_15518)) {
                  return "Lava next to the tunnel";
               }

               if (stx.method_26227().method_15767(class_3486.field_15517)) {
                  return "Water next to the tunnel";
               }

               if (q.equals(lo.method_10074())) {
                  if (stx.method_26215() || stx.method_26220(level, q).method_1110()) {
                     return "Drop ahead";
                  }
               } else if (stx.method_26215() && Settings.tunnelStopCaves) {
                  return "Cave ahead";
               }
            }
         }
      }

      return null;
   }

   private static void mine(class_310 mc, class_2338 pos) {
      class_746 p = mc.field_1724;
      if (walking) {
         mc.field_1690.field_1894.method_23481(false);
         walking = false;
      }

      class_2680 st = mc.field_1687.method_8320(pos);
      if (Settings.tunnelAutoTool) {
         bestTool(p, st);
      }

      class_1799 held = p.method_6047();
      if (held.method_7963() && held.method_7936() - held.method_7919() <= 5) {
         finish(mc, "Tool almost broken, stopped");
      } else {
         class_243 eye = p.method_33571();
         class_243 c = class_243.method_24953(pos);
         double dx = c.field_1352 - eye.field_1352;
         double dy = c.field_1351 - eye.field_1351;
         double dz = c.field_1350 - eye.field_1350;
         float yaw = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
         float pitch = (float)(-Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz))));
         p.method_36456(yaw);
         p.method_5847(yaw);
         p.method_36457(pitch);
         mc.field_1761.method_2902(pos, dir.method_10153());
         p.method_6104(class_1268.field_5808);
      }
   }

   private static void bestTool(class_746 p, class_2680 st) {
      class_1661 inv = p.method_31548();
      int best = -1;
      float speed = 1.0F;

      for (int i = 0; i < 9; i++) {
         class_1799 s = inv.method_5438(i);
         if (!s.method_7963() || s.method_7936() - s.method_7919() > 5) {
            float v = s.method_7924(st);
            if (v > speed) {
               speed = v;
               best = i;
            }
         }
      }

      if (best >= 0 && best != inv.method_67532()) {
         inv.method_61496(best);
      }
   }

   private static void release(class_310 mc) {
      if (walking) {
         mc.field_1690.field_1894.method_23481(false);
         walking = false;
      }

      if (mc.field_1761 != null) {
         mc.field_1761.method_2925();
      }
   }

   private static void finish(class_310 mc, String why) {
      stop(mc);
      Modules.TUNNEL_BASE_FINDER.setEnabled(false);
      ChunkFinders.notify(mc, Modules.TUNNEL_BASE_FINDER, why);
   }

   private static void stop(class_310 mc) {
      release(mc);
      active = false;
   }

   private TunnelBaseFinder() {
   }
}
