package dev.anchur.client.render;

import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Modules;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_2246;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_310;
import net.minecraft.class_638;

public final class HoleEsp {
   private static final int MAX_DEPTH = 64;
   private static final int FRAME_MARKERS = 4096;
   private static final class_2680 AIR = class_2246.field_10124.method_9564();
   private static final Map<Long, HoleEsp.Hole[]> FOUND = new HashMap<>();
   private static final ArrayDeque<long[]> PENDING = new ArrayDeque<>();
   private static class_638 world;
   private static int lastCx = Integer.MIN_VALUE;
   private static int lastCz;
   private static int lastRange;
   private static int lastKey;
   private static long nextPass;

   private HoleEsp() {
   }

   public static int count() {
      int n = 0;

      for (HoleEsp.Hole[] h : FOUND.values()) {
         n += h.length;
      }

      return n;
   }

   private static int range(class_310 mc) {
      int r = Settings.holeEspRange;
      return r >= 128 ? Math.max(32, mc.field_1690.method_38521() * 16 + 16) : r;
   }

   public static void tick(class_310 mc) {
      if (Modules.HOLE_ESP.isEnabled() && mc.field_1687 != null && mc.field_1724 != null) {
         if (world != mc.field_1687) {
            reset();
            world = mc.field_1687;
         }

         int key = (Settings.holeSingles ? 1 : 0) | (Settings.holeTriples ? 2 : 0) | Settings.holeMinDepth << 2;
         if (key != lastKey) {
            lastKey = key;
            FOUND.clear();
            PENDING.clear();
            nextPass = 0L;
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
            nextPass = now + 2000L;
         }

         long deadline = System.nanoTime() + 2000000L;

         while (System.nanoTime() < deadline && !PENDING.isEmpty()) {
            long[] c = PENDING.pollFirst();
            scan(mc, (int)c[0], (int)c[1]);
         }
      } else {
         reset();
      }
   }

   private static void plan(class_310 mc, int cx, int cz, int range) {
      int r = (range >> 4) + 1;
      List<long[]> list = new ArrayList<>();

      for (int x = cx - r; x <= cx + r; x++) {
         for (int z = cz - r; z <= cz + r; z++) {
            if (mc.field_1687.method_2935().method_2857(x, z, class_2806.field_12803, false) != null) {
               list.add(new long[]{x, z});
            }
         }
      }

      list.sort(Comparator.comparingLong(c -> (c[0] - cx) * (c[0] - cx) + (c[1] - cz) * (c[1] - cz)));
      PENDING.clear();
      PENDING.addAll(list);
      FOUND.keySet().removeIf(k -> Math.abs((int)(k >> 32) - cx) > r || Math.abs((int)k.longValue() - cz) > r);
   }

   private static long key(int cx, int cz) {
      return (long)cx << 32 | cz & 4294967295L;
   }

   private static void scan(class_310 mc, int cx, int cz) {
      if (mc.field_1687.method_2935().method_2857(cx, cz, class_2806.field_12803, false) == null) {
         FOUND.remove(key(cx, cz));
      } else {
         HoleEsp.Grid g = new HoleEsp.Grid(mc, cx, cz);
         int depth = Math.max(1, Math.min(16, Settings.holeMinDepth));
         boolean singles = Settings.holeSingles;
         boolean triples = Settings.holeTriples;
         int minY = g.minY;
         int maxY = g.maxY - 1 - depth;
         List<HoleEsp.Hole> out = new ArrayList<>();
         int bx = cx << 4;
         int bz = cz << 4;

         for (int x = bx; x < bx + 16; x++) {
            for (int z = bz; z < bz + 16; z++) {
               for (int y = minY; y <= maxY; y++) {
                  if (HoleEsp.Grid.wall(g.get(x, y, z)) && HoleEsp.Grid.open(g.get(x, y + 1, z))) {
                     HoleEsp.Hole h = g.detect(x, y, z, depth, singles, triples);
                     if (h != null) {
                        out.add(h);
                     }
                  }
               }
            }
         }

         if (out.isEmpty()) {
            FOUND.remove(key(cx, cz));
         } else {
            FOUND.put(key(cx, cz), out.toArray(new HoleEsp.Hole[0]));
         }
      }
   }

   static void render() {
      class_310 mc = class_310.method_1551();
      if (mc.field_1724 != null && !FOUND.isEmpty()) {
         int range = range(mc);
         double maxSq = (double)range * range;
         class_243 p = mc.field_1724.method_73189();

         record D(HoleEsp.Hole h, double d) {
         }

         List<D> all = new ArrayList<>();

         for (HoleEsp.Hole[] hs : FOUND.values()) {
            for (HoleEsp.Hole h : hs) {
               double dx = h.x() + h.sx() / 2.0 - p.field_1352;
               double dy = h.y() - p.field_1351;
               double dz = h.z() + h.sz() / 2.0 - p.field_1350;
               double d = dx * dx + dy * dy + dz * dz;
               if (d <= maxSq || Settings.holeEspRange >= 128) {
                  all.add(new D(h, d));
               }
            }
         }

         all.sort(Comparator.comparingDouble(d -> -d.d()));
         int style = Settings.holeEspMode;
         float a = Settings.holeEspFillOn ? Math.max(0.0F, Math.min(1.0F, Settings.holeEspAlpha / 255.0F)) : 0.0F;
         float line = Settings.holeEspLine;

         for (int i = Math.max(0, all.size() - 4096); i < all.size(); i++) {
            HoleEsp.Hole hx = all.get(i).h();
            int c = (hx.triple() ? Settings.holeTripleColor : Settings.holeSingleColor) & 16777215;
            double x0 = hx.x();
            double y0 = hx.y();
            double z0 = hx.z();
            double x1 = x0 + hx.sx();
            double z1 = z0 + hx.sz();
            double y1 = y0 + (Settings.holeFullHeight ? hx.depth() : 1);
            if (style == 4) {
               WorldOverlay.solidBox(x0, y0, z0, x1, y1, z1, c, a);
            } else {
               WorldOverlay.box(x0, y0, z0, x1, y1, z1, c, style, a, line);
            }

            if (Settings.holeEspTracer) {
               WorldOverlay.tracer(x0 + hx.sx() / 2.0, y0 + 0.5, z0 + hx.sz() / 2.0, c, line);
            }
         }
      }
   }

   private static void reset() {
      FOUND.clear();
      PENDING.clear();
      world = null;
      lastCx = Integer.MIN_VALUE;
      nextPass = 0L;
   }

   private static final class Grid {
      final class_2818[] chunks = new class_2818[9];
      final int cx;
      final int cz;
      final int minY;
      final int maxY;

      Grid(class_310 mc, int cx, int cz) {
         this.cx = cx;
         this.cz = cz;
         this.minY = mc.field_1687.method_31607();
         this.maxY = mc.field_1687.method_31600();

         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               this.chunks[(dx + 1) * 3 + dz + 1] = mc.field_1687.method_2935().method_2857(cx + dx, cz + dz, class_2806.field_12803, false);
            }
         }
      }

      class_2680 get(int x, int y, int z) {
         if (y >= this.minY && y < this.maxY) {
            int gx = (x >> 4) - this.cx + 1;
            int gz = (z >> 4) - this.cz + 1;
            if (gx >= 0 && gx <= 2 && gz >= 0 && gz <= 2) {
               class_2818 c = this.chunks[gx * 3 + gz];
               if (c == null) {
                  return HoleEsp.AIR;
               } else {
                  class_2826[] secs = c.method_12006();
                  int i = y - this.minY >> 4;
                  if (i >= 0 && i < secs.length) {
                     class_2826 s = secs[i];
                     return s != null && !s.method_38292() ? s.method_12254(x & 15, y & 15, z & 15) : HoleEsp.AIR;
                  } else {
                     return HoleEsp.AIR;
                  }
               }
            } else {
               return HoleEsp.AIR;
            }
         } else {
            return HoleEsp.AIR;
         }
      }

      static boolean open(class_2680 s) {
         return s.method_26215() || s.method_27852(class_2246.field_10382);
      }

      static boolean wall(class_2680 s) {
         return !open(s) && s.method_51366();
      }

      HoleEsp.Hole detect(int x, int floorY, int z, int depth, boolean singles, boolean triples) {
         if (singles) {
            int n = this.length(x, floorY, z, depth, 1, 1);
            if (n > 0) {
               return new HoleEsp.Hole(x, floorY + 1, z, 1, 1, n, false);
            }
         }

         if (triples) {
            int n = this.length(x, floorY, z, depth, 3, 1);
            if (n > 0) {
               return new HoleEsp.Hole(x, floorY + 1, z, 3, 1, n, true);
            }

            n = this.length(x, floorY, z, depth, 1, 3);
            if (n > 0) {
               return new HoleEsp.Hole(x, floorY + 1, z, 1, 3, n, true);
            }
         }

         return null;
      }

      private int length(int x, int y, int z, int depth, int sx, int sz) {
         for (int i = 0; i < sx; i++) {
            for (int k = 0; k < sz; k++) {
               if (!wall(this.get(x + i, y, z + k))) {
                  return 0;
               }
            }
         }

         for (int d = 1; d <= depth; d++) {
            if (!this.footprintOpen(x, y + d, z, sx, sz) || this.openSides(x, y + d, z, sx, sz) != 0) {
               return 0;
            }
         }

         int n;
         for (n = depth; n < 64; n++) {
            int ly = y + n + 1;
            if (!this.footprintOpen(x, ly, z, sx, sz) || this.openSides(x, ly, z, sx, sz) > 1) {
               break;
            }
         }

         return n;
      }

      private int openSides(int x, int y, int z, int sx, int sz) {
         int n = 0;
         if (!this.walled(x - 1, y, z, 1, sz)) {
            n++;
         }

         if (!this.walled(x + sx, y, z, 1, sz)) {
            n++;
         }

         if (!this.walled(x, y, z - 1, sx, 1)) {
            n++;
         }

         if (!this.walled(x, y, z + sz, sx, 1)) {
            n++;
         }

         return n;
      }

      private boolean walled(int x, int y, int z, int sx, int sz) {
         for (int i = 0; i < sx; i++) {
            for (int k = 0; k < sz; k++) {
               if (!wall(this.get(x + i, y, z + k))) {
                  return false;
               }
            }
         }

         return true;
      }

      private boolean footprintOpen(int x, int y, int z, int sx, int sz) {
         for (int i = 0; i < sx; i++) {
            for (int k = 0; k < sz; k++) {
               if (!open(this.get(x + i, y, z + k))) {
                  return false;
               }
            }
         }

         return true;
      }
   }

   record Hole(int x, int y, int z, int sx, int sz, int depth, boolean triple) {
   }
}
