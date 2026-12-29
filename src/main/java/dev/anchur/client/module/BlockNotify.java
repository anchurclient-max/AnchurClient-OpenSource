package dev.anchur.client.module;

import dev.anchur.client.config.Settings;
import dev.anchur.client.hud.Notifications;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_638;

public final class BlockNotify {
   private static class_638 world;
   private static class_2338 center;
   private static int scanRange;
   private static long ticks;
   private static final ArrayDeque<int[]> PENDING = new ArrayDeque<>();
   private static int[] activeSection;
   private static class_2826 activeData;
   private static int activeCell;
   private static Map<class_2248, Integer> targets = Map.of();
   private static Map<String, Integer> lastSelection;
   private static final Map<class_2248, Long> alerted = new HashMap<>();

   public static void tick(class_310 mc) {
      if (!Modules.BLOCK_NOTIFY.isEnabled()) {
         reset();
      } else if (mc.field_1687 != null && mc.field_1724 != null) {
         if (world != mc.field_1687) {
            reset();
            world = mc.field_1687;
         }

         ticks++;
         Map<String, Integer> sel = selection();
         if (sel != lastSelection) {
            lastSelection = sel;
            Map<class_2248, Integer> t = new HashMap<>();

            for (Entry<String, Integer> e : sel.entrySet()) {
               class_2248 b = Lists.block(e.getKey());
               if (b != null) {
                  t.put(b, e.getValue());
               }
            }

            targets = t;
            center = null;
            alerted.clear();
         }

         if (!targets.isEmpty()) {
            class_2338 eye = mc.field_1724.method_24515();
            int range = Settings.blockNotifyRange >= 128 ? Math.max(32, mc.field_1690.method_38521() * 16) : Settings.blockNotifyRange;
            if (center == null || range != scanRange || center.method_10262(eye) > 256.0) {
               center = eye;
               scanRange = range;
               beginPass(mc.field_1687);
            }

            long deadline = System.nanoTime() + 2000000L;

            while (System.nanoTime() < deadline) {
               if (activeSection == null) {
                  int[] sec = PENDING.pollFirst();
                  if (sec == null) {
                     break;
                  }

                  if (!mc.field_1687.method_2935().method_12123(sec[0], sec[2])) {
                     continue;
                  }

                  class_2818 chunk = mc.field_1687.method_8497(sec[0], sec[2]);
                  int idx = sec[1] - (mc.field_1687.method_31607() >> 4);
                  class_2826[] sections = chunk.method_12006();
                  if (idx < 0 || idx >= sections.length) {
                     continue;
                  }

                  class_2826 data = sections[idx];
                  if (data.method_38292()) {
                     continue;
                  }

                  Map<class_2248, Integer> t = targets;
                  if (!data.method_19523(statex -> t.containsKey(statex.method_26204()))) {
                     continue;
                  }

                  activeSection = sec;
                  activeData = data;
                  activeCell = 0;
               }

               for (int until = Math.min(4096, activeCell + 128); activeCell < until; activeCell++) {
                  int x = activeCell & 15;
                  int z = activeCell >> 4 & 15;
                  int y = activeCell >> 8;
                  class_2680 state = activeData.method_12254(x, y, z);
                  class_2248 block = state.method_26204();
                  Integer colour = targets.get(block);
                  if (colour != null) {
                     int wx = (activeSection[0] << 4) + x;
                     int wy = (activeSection[1] << 4) + y;
                     int wz = (activeSection[2] << 4) + z;
                     double distSq = mc.field_1724.method_24515().method_10262(new class_2338(wx, wy, wz));
                     if (!(distSq > (double)scanRange * scanRange)) {
                        Long last = alerted.get(block);
                        if (last == null || ticks - last >= Settings.blockNotifyDelay * 20L) {
                           alerted.put(block, ticks);
                           notify(mc, block.method_9518().getString(), colour, wx + ", " + wy + ", " + wz);
                        }
                     }
                  }
               }

               if (activeCell >= 4096) {
                  activeSection = null;
                  activeData = null;
               }
            }

            if (activeSection == null && PENDING.isEmpty()) {
               beginPass(mc.field_1687);
            }
         }
      } else {
         if (world != null) {
            reset();
         }
      }
   }

   private static Map<String, Integer> selection() {
      for (Setting st : Modules.BLOCK_NOTIFY.settings) {
         if (st.type == Setting.Type.LIST) {
            return st.selection();
         }
      }

      return Map.of();
   }

   private static void beginPass(class_638 level) {
      PENDING.clear();
      activeSection = null;
      activeData = null;
      if (center != null && !targets.isEmpty()) {
         int minSec = level.method_31607() >> 4;
         int maxSec = level.method_31600() - 1 >> 4;
         int bottom = Math.max(minSec, center.method_10264() - scanRange >> 4);
         int top = Math.min(maxSec, center.method_10264() + scanRange >> 4);
         List<int[]> sections = new ArrayList<>();

         for (int cx = center.method_10263() - scanRange >> 4; cx <= center.method_10263() + scanRange >> 4; cx++) {
            for (int cz = center.method_10260() - scanRange >> 4; cz <= center.method_10260() + scanRange >> 4; cz++) {
               if (level.method_2935().method_12123(cx, cz)) {
                  for (int sy = bottom; sy <= top; sy++) {
                     sections.add(new int[]{cx, sy, cz});
                  }
               }
            }
         }

         sections.sort(Comparator.comparingDouble(s -> {
            double dx = s[0] * 16 + 8 - center.method_10263();
            double dy = s[1] * 16 + 8 - center.method_10264();
            double dz = s[2] * 16 + 8 - center.method_10260();
            return dx * dx + dy * dy + dz * dz;
         }));
         PENDING.addAll(sections);
      }
   }

   private static void notify(class_310 mc, String name, int colour, String where) {
      Notifications.alert(Modules.BLOCK_NOTIFY, name + " at " + where, colour & 16777215);
      if (Settings.blockNotifySound) {
         mc.field_1687.method_45446(mc.field_1724.method_24515(), (class_3414)class_3417.field_14622.comp_349(), class_3419.field_15248, 0.6F, 1.8F, false);
      }
   }

   private static void reset() {
      world = null;
      center = null;
      ticks = 0L;
      PENDING.clear();
      activeSection = null;
      activeData = null;
      alerted.clear();
      targets = Map.of();
      lastSelection = null;
   }

   private BlockNotify() {
   }
}
