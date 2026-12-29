package dev.anchur.client.render;

import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Modules;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2363;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_310;
import net.minecraft.class_4076;
import net.minecraft.class_638;
import net.minecraft.class_8922;
import net.minecraft.class_2338.class_2339;

public final class ActivityEsp {
   private static final int FRAME_MARKERS = 4096;
   private static final HashMap<Long, ActivityEsp.Box> BOXES = new HashMap<>();
   private static final HashMap<Long, Set<Long>> BY_SECTION = new HashMap<>();
   private static final ArrayDeque<long[]> PENDING = new ArrayDeque<>();
   private static class_638 world;
   private static int lastCx = Integer.MIN_VALUE;
   private static int lastCz;
   private static int lastRange;
   private static long nextPass;
   private static final HashMap<Long, long[]> TRIAL = new HashMap<>();

   private ActivityEsp() {
   }

   private static boolean trialBlock(class_2680 s) {
      class_2248 b = s.method_26204();
      return b == class_2246.field_47336
         || b == class_2246.field_48851
         || b == class_2246.field_47035
         || b == class_2246.field_47039
         || b == class_2246.field_47034
         || b == class_2246.field_47030
         || b == class_2246.field_47068
         || b == class_2246.field_47071
         || b == class_2246.field_47070
         || b == class_2246.field_47069;
   }

   private static boolean trialSection(class_310 mc, int sx, int sy, int sz, long now) {
      long key = class_4076.method_18685(sx, sy, sz);
      long[] c = TRIAL.get(key);
      if (c != null && now - c[1] < 10000L) {
         return c[0] == 1L;
      } else {
         boolean has = false;
         class_2818 chunk = mc.field_1687.method_2935().method_2857(sx, sz, class_2806.field_12803, false);
         int idx = sy - (mc.field_1687.method_31607() >> 4);
         if (chunk != null && idx >= 0 && idx < chunk.method_12006().length) {
            class_2826 data = chunk.method_12006()[idx];
            if (!data.method_38292() && data.method_19523(ActivityEsp::trialBlock)) {
               label57:
               for (int y = 0; y < 16; y++) {
                  for (int z = 0; z < 16; z++) {
                     for (int x = 0; x < 16; x++) {
                        if (trialBlock(data.method_12254(x, y, z))) {
                           has = true;
                           break label57;
                        }
                     }
                  }
               }
            }
         }

         if (TRIAL.size() > 20000) {
            TRIAL.clear();
         }

         TRIAL.put(key, new long[]{has ? 1L : 0L, now});
         return has;
      }
   }

   private static boolean inTrialChamber(class_310 mc, int sx, int sy, int sz, long now) {
      if (!Settings.activityIgnoreTrial) {
         return false;
      } else {
         for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
               for (int dz = -1; dz <= 1; dz++) {
                  if (trialSection(mc, sx + dx, sy + dy, sz + dz, now)) {
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   public static boolean active(class_2680 s) {
      class_2248 b = s.method_26204();
      if (b == class_2246.field_10523 || b == class_2246.field_10301) {
         return false;
      } else if (b == class_2246.field_10080 || b == class_2246.field_29030) {
         return false;
      } else if (s.method_28498(class_2741.field_12484) && (Boolean)s.method_11654(class_2741.field_12484)) {
         return true;
      } else if (s.method_28498(class_2741.field_12511) && (Integer)s.method_11654(class_2741.field_12511) > 0) {
         return true;
      } else if (s.method_28498(class_2741.field_12522) && (Boolean)s.method_11654(class_2741.field_12522)) {
         return true;
      } else if (s.method_28498(class_2741.field_12552) && (Boolean)s.method_11654(class_2741.field_12552)) {
         return true;
      } else if (!s.method_28498(class_2741.field_12548) || !(Boolean)s.method_11654(class_2741.field_12548)) {
         return false;
      } else {
         return b != class_2246.field_10524 && !(b instanceof class_8922) ? Settings.activityFurnaces && b instanceof class_2363 : true;
      }
   }

   private static int range(class_310 mc) {
      int r = Settings.activityRange;
      return r >= 128 ? Math.max(32, mc.field_1690.method_38521() * 16 + 16) : r;
   }

   private static void reset() {
      BOXES.clear();
      BY_SECTION.clear();
      PENDING.clear();
      TRIAL.clear();
      world = null;
      lastCx = Integer.MIN_VALUE;
      nextPass = 0L;
   }

   public static void tick(class_310 mc) {
      if (Modules.ACTIVITY_ESP.isEnabled() && mc.field_1687 != null && mc.field_1724 != null) {
         if (world != mc.field_1687) {
            reset();
            world = mc.field_1687;
         }

         int cx = mc.field_1724.method_31477() >> 4;
         int cz = mc.field_1724.method_31479() >> 4;
         int range = range(mc);
         long now = System.currentTimeMillis();
         if (cx != lastCx || cz != lastCz || range != lastRange || PENDING.isEmpty() && now >= nextPass) {
            lastCx = cx;
            lastCz = cz;
            lastRange = range;
            plan(mc, cx, cz, range);
            nextPass = now + 1000L;
         }

         long deadline = System.nanoTime() + 1000000L;

         while (System.nanoTime() < deadline && !PENDING.isEmpty()) {
            long[] s = PENDING.pollFirst();
            scan(mc, (int)s[0], (int)s[1], (int)s[2], now);
         }

         long linger = (long)(Math.max(0.0F, Settings.activityLinger) * 1000.0F);
         Iterator<Entry<Long, ActivityEsp.Box>> it = BOXES.entrySet().iterator();

         while (it.hasNext()) {
            Entry<Long, ActivityEsp.Box> e = it.next();
            if (!e.getValue().on && now - e.getValue().last > linger) {
               it.remove();
               Set<Long> set = BY_SECTION.get(sectionKey(e.getKey()));
               if (set != null) {
                  set.remove(e.getKey());
                  if (set.isEmpty()) {
                     BY_SECTION.remove(sectionKey(e.getKey()));
                  }
               }
            }
         }
      } else {
         if (world != null || !BOXES.isEmpty()) {
            reset();
         }
      }
   }

   private static long sectionKey(long pos) {
      return class_4076.method_18685(class_2338.method_10061(pos) >> 4, class_2338.method_10071(pos) >> 4, class_2338.method_10083(pos) >> 4);
   }

   private static void plan(class_310 mc, int cx, int cz, int range) {
      int r = (range >> 4) + 1;
      int py = mc.field_1724.method_31478();
      boolean whole = Settings.activityRange >= 128;
      int minSec = whole ? mc.field_1687.method_31607() >> 4 : Math.max(mc.field_1687.method_31607() >> 4, py - range >> 4);
      int maxSec = whole ? mc.field_1687.method_31600() - 1 >> 4 : Math.min(mc.field_1687.method_31600() - 1 >> 4, py + range >> 4);
      List<long[]> list = new ArrayList<>();

      for (int x = cx - r; x <= cx + r; x++) {
         for (int z = cz - r; z <= cz + r; z++) {
            if (mc.field_1687.method_2935().method_2857(x, z, class_2806.field_12803, false) != null) {
               for (int y = minSec; y <= maxSec; y++) {
                  list.add(new long[]{x, y, z});
               }
            }
         }
      }

      list.sort(Comparator.comparingLong(s -> (s[0] - cx) * (s[0] - cx) + (s[2] - cz) * (s[2] - cz)));
      PENDING.clear();
      PENDING.addAll(list);
      Iterator<Entry<Long, Set<Long>>> it = BY_SECTION.entrySet().iterator();

      while (it.hasNext()) {
         Entry<Long, Set<Long>> e = it.next();
         int sx = class_4076.method_18686(e.getKey());
         int sy = class_4076.method_18689(e.getKey());
         int sz = class_4076.method_18690(e.getKey());
         if (Math.abs(sx - cx) > r || Math.abs(sz - cz) > r || sy < minSec || sy > maxSec) {
            for (long p : e.getValue()) {
               BOXES.remove(p);
            }

            it.remove();
         }
      }
   }

   private static void scan(class_310 mc, int sx, int sy, int sz, long now) {
      long key = class_4076.method_18685(sx, sy, sz);
      Set<Long> found = new HashSet<>();
      class_2818 chunk = mc.field_1687.method_2935().method_2857(sx, sz, class_2806.field_12803, false);
      int idx = sy - (mc.field_1687.method_31607() >> 4);
      if (chunk != null && idx >= 0 && idx < chunk.method_12006().length) {
         class_2826 data = chunk.method_12006()[idx];
         if (!data.method_38292() && data.method_19523(ActivityEsp::active) && !inTrialChamber(mc, sx, sy, sz, now)) {
            class_2339 mp = new class_2339();

            for (int y = 0; y < 16; y++) {
               for (int z = 0; z < 16; z++) {
                  for (int x = 0; x < 16; x++) {
                     class_2680 st = data.method_12254(x, y, z);
                     if (active(st)) {
                        mp.method_10103((sx << 4) + x, (sy << 4) + y, (sz << 4) + z);
                        put(mc, mp, st, now);
                        found.add(mp.method_10063());
                     }
                  }
               }
            }
         }
      }

      Set<Long> old = BY_SECTION.get(key);
      if (old != null) {
         for (long p : old) {
            if (!found.contains(p)) {
               ActivityEsp.Box b = BOXES.get(p);
               if (b != null && b.on) {
                  b.on = false;
                  b.last = now;
               }
            }
         }
      }
   }

   private static void put(class_310 mc, class_2338 pos, class_2680 st, long now) {
      long p = pos.method_10063();
      ActivityEsp.Box b = BOXES.get(p);
      if (b == null) {
         b = new ActivityEsp.Box();

         class_238 a;
         try {
            class_265 shape = st.method_26218(mc.field_1687, pos);
            a = shape.method_1110() ? new class_238(0.0, 0.0, 0.0, 1.0, 1.0, 1.0) : shape.method_1107();
         } catch (RuntimeException var10) {
            a = new class_238(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
         }

         b.x0 = pos.method_10263() + a.field_1323;
         b.y0 = pos.method_10264() + a.field_1322;
         b.z0 = pos.method_10260() + a.field_1321;
         b.x1 = pos.method_10263() + a.field_1320;
         b.y1 = pos.method_10264() + Math.max(a.field_1325, a.field_1322 + 0.0625);
         b.z1 = pos.method_10260() + a.field_1324;
         BOXES.put(p, b);
         BY_SECTION.computeIfAbsent(sectionKey(p), k -> new HashSet<>()).add(p);
      }

      b.on = true;
      b.last = now;
   }

   public static void changed(class_2338 pos, class_2680 st) {
      class_310 mc = class_310.method_1551();
      if (Modules.ACTIVITY_ESP.isEnabled() && mc.field_1687 != null && world == mc.field_1687) {
         long now = System.currentTimeMillis();
         if (active(st) && !inTrialChamber(mc, pos.method_10263() >> 4, pos.method_10264() >> 4, pos.method_10260() >> 4, now)) {
            ActivityEsp.Box old = BOXES.get(pos.method_10063());
            if (old != null && !old.on) {
               BOXES.remove(pos.method_10063());
            }

            put(mc, pos, st, now);
            ActivityEsp.Box nb = BOXES.get(pos.method_10063());
            if (nb != null) {
               nb.powered = now;
            }
         } else {
            ActivityEsp.Box b = BOXES.get(pos.method_10063());
            if (b != null && b.on) {
               b.on = false;
               b.last = now;
            }
         }
      }
   }

   static void render() {
      class_310 mc = class_310.method_1551();
      if (mc.field_1724 != null && !BOXES.isEmpty()) {
         int range = range(mc);
         double maxSq = (double)range * range;
         class_243 p = mc.field_1724.method_73189();

         record D(ActivityEsp.Box b, double d) {
         }

         List<D> all = new ArrayList<>();

         for (ActivityEsp.Box b : BOXES.values()) {
            double dx = (b.x0 + b.x1) / 2.0 - p.field_1352;
            double dy = (b.y0 + b.y1) / 2.0 - p.field_1351;
            double dz = (b.z0 + b.z1) / 2.0 - p.field_1350;
            double d = dx * dx + dy * dy + dz * dz;
            if (d <= maxSq || Settings.activityRange >= 128) {
               all.add(new D(b, d));
            }
         }

         all.sort(Comparator.comparingDouble(d -> -d.d()));
         int c = Settings.activityColor & 16777215;
         int style = Settings.activityEspMode;
         float base = Math.max(0.0F, Math.min(1.0F, Settings.activityAlpha / 255.0F));
         float line = Settings.activityLine;
         long now = System.currentTimeMillis();
         long recent = (long)(Math.max(1.0F, Settings.activityRecent) * 1000.0F);
         float linger = Math.max(0.001F, Settings.activityLinger * 1000.0F);

         for (int i = Math.max(0, all.size() - 4096); i < all.size(); i++) {
            ActivityEsp.Box bx = all.get(i).b();
            if (!Settings.activityRecentOnly || now - bx.powered <= recent) {
               float a = bx.on ? base : base * Math.max(0.0F, 1.0F - (float)(now - bx.last) / linger);
               if (style == 4) {
                  WorldOverlay.solidBox(bx.x0, bx.y0, bx.z0, bx.x1, bx.y1, bx.z1, c, a);
               } else {
                  WorldOverlay.box(bx.x0, bx.y0, bx.z0, bx.x1, bx.y1, bx.z1, c, style, a, line);
               }

               if (Settings.activityTracer) {
                  WorldOverlay.tracer((bx.x0 + bx.x1) / 2.0, (bx.y0 + bx.y1) / 2.0, (bx.z0 + bx.z1) / 2.0, c, line);
               }
            }
         }
      }
   }

   private static final class Box {
      double x0;
      double y0;
      double z0;
      double x1;
      double y1;
      double z1;
      boolean on;
      long last;
      long powered;
   }
}
