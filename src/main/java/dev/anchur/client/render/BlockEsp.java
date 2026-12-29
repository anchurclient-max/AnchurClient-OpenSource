package dev.anchur.client.render;

import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Lists;
import dev.anchur.client.module.Module;
import dev.anchur.client.module.Modules;
import dev.anchur.client.module.Setting;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.class_2248;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_2338.class_2339;

public final class BlockEsp {
   private static final int FRAME_MARKERS = 8192;
   public static final BlockEsp BLOCKS = new BlockEsp(() -> Modules.BLOCK_ESP, () -> Settings.blockEspRange, 0.0);
   public static final BlockEsp STORAGE = new BlockEsp(() -> Modules.STORAGE_ESP, () -> Settings.storageEspRange, 0.08);
   private final Supplier<Module> module;
   private final IntSupplier rangeSetting;
   private final double inset;
   private final Map<BlockEsp.Section, BlockEsp.Hit[]> matches = new HashMap<>();
   private final ArrayDeque<BlockEsp.Section> pending = new ArrayDeque<>();
   private class_638 world;
   private Map<String, Integer> lastSelection;
   private Map<class_2248, Integer> targets = Map.of();
   private int lastCx = Integer.MIN_VALUE;
   private int lastCz;
   private int lastRange;
   private long nextPass;

   private BlockEsp(Supplier<Module> module, IntSupplier rangeSetting, double inset) {
      this.module = module;
      this.rangeSetting = rangeSetting;
      this.inset = inset;
   }

   public static void tick(class_310 mc) {
      BLOCKS.update(mc);
      STORAGE.update(mc);
   }

   int range(class_310 mc) {
      int r = this.rangeSetting.getAsInt();
      return r >= 128 ? Math.max(32, mc.field_1690.method_38521() * 16 + 16) : r;
   }

   private void update(class_310 mc) {
      if (this.module.get().isEnabled() && mc.field_1687 != null && mc.field_1724 != null) {
         if (this.world != mc.field_1687) {
            this.reset();
            this.world = mc.field_1687;
         }

         Map<String, Integer> sel = this.selection();
         if (sel != this.lastSelection) {
            this.lastSelection = sel;
            Map<class_2248, Integer> t = new HashMap<>();

            for (Entry<String, Integer> e : sel.entrySet()) {
               class_2248 b = Lists.block(e.getKey());
               if (b != null && (this != STORAGE || Lists.isStorage(b))) {
                  t.put(b, e.getValue());
               }
            }

            this.targets = t;
            this.matches.clear();
            this.pending.clear();
            this.nextPass = 0L;
         }

         if (this.targets.isEmpty()) {
            this.matches.clear();
         } else {
            int cx = mc.field_1724.method_31477() >> 4;
            int cz = mc.field_1724.method_31479() >> 4;
            int range = this.range(mc);
            long now = System.currentTimeMillis();
            if (cx != this.lastCx || cz != this.lastCz || range != this.lastRange || this.pending.isEmpty() && now >= this.nextPass) {
               this.lastCx = cx;
               this.lastCz = cz;
               this.lastRange = range;
               this.plan(mc, cx, cz, range);
               this.nextPass = now + 1500L;
            }

            long deadline = System.nanoTime() + 1000000L;

            while (System.nanoTime() < deadline && !this.pending.isEmpty()) {
               this.scan(mc, this.pending.pollFirst());
            }
         }
      } else {
         this.reset();
      }
   }

   private Map<String, Integer> selection() {
      for (Setting st : this.module.get().settings) {
         if (st.type == Setting.Type.LIST) {
            return st.selection();
         }
      }

      return Map.of();
   }

   private void plan(class_310 mc, int cx, int cz, int range) {
      int r = (range >> 4) + 1;
      int py = mc.field_1724.method_31478();
      boolean whole = this.rangeSetting.getAsInt() >= 128;
      int minSec = whole ? mc.field_1687.method_31607() >> 4 : Math.max(mc.field_1687.method_31607() >> 4, py - range >> 4);
      int maxSec = whole ? mc.field_1687.method_31600() - 1 >> 4 : Math.min(mc.field_1687.method_31600() - 1 >> 4, py + range >> 4);
      List<BlockEsp.Section> list = new ArrayList<>();

      for (int x = cx - r; x <= cx + r; x++) {
         for (int z = cz - r; z <= cz + r; z++) {
            if (mc.field_1687.method_2935().method_2857(x, z, class_2806.field_12803, false) != null) {
               for (int y = minSec; y <= maxSec; y++) {
                  list.add(new BlockEsp.Section(x, y, z));
               }
            }
         }
      }

      list.sort(Comparator.comparingInt(s -> (s.x - cx) * (s.x - cx) + (s.z - cz) * (s.z - cz)));
      this.pending.clear();
      this.pending.addAll(list);
      this.matches.keySet().removeIf(s -> Math.abs(s.x - cx) > r || Math.abs(s.z - cz) > r || s.y < minSec || s.y > maxSec);
   }

   private void scan(class_310 mc, BlockEsp.Section sec) {
      class_2818 chunk = mc.field_1687.method_2935().method_2857(sec.x, sec.z, class_2806.field_12803, false);
      if (chunk == null) {
         this.matches.remove(sec);
      } else {
         int idx = sec.y - (mc.field_1687.method_31607() >> 4);
         class_2826[] sections = chunk.method_12006();
         if (idx >= 0 && idx < sections.length) {
            class_2826 data = sections[idx];
            Map<class_2248, Integer> t = this.targets;
            if (!data.method_38292() && data.method_19523(s -> t.containsKey(s.method_26204()))) {
               List<BlockEsp.Hit> hits = new ArrayList<>();
               int bx = sec.x << 4;
               int by = sec.y << 4;
               int bz = sec.z << 4;
               int[] cube = this.inset > 0.0 ? null : new int[4096];
               boolean anyCube = false;
               class_2339 mp = new class_2339();

               for (int y = 0; y < 16; y++) {
                  for (int z = 0; z < 16; z++) {
                     for (int x = 0; x < 16; x++) {
                        class_2680 state = data.method_12254(x, y, z);
                        Integer c = t.get(state.method_26204());
                        if (c != null) {
                           mp.method_10103(bx + x, by + y, bz + z);

                           class_238 b;
                           try {
                              class_265 shape = state.method_26218(mc.field_1687, mp);
                              b = shape.method_1110() ? new class_238(0.0, 0.0, 0.0, 1.0, 1.0, 1.0) : shape.method_1107();
                           } catch (RuntimeException var27) {
                              b = new class_238(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                           }

                           if (cube != null
                              && b.field_1323 == 0.0
                              && b.field_1322 == 0.0
                              && b.field_1321 == 0.0
                              && b.field_1320 == 1.0
                              && b.field_1325 == 1.0
                              && b.field_1324 == 1.0) {
                              cube[y << 8 | z << 4 | x] = c | 0xFF000000;
                              anyCube = true;
                           } else {
                              if (this.inset > 0.0) {
                                 double ix = Math.min(this.inset, (b.field_1320 - b.field_1323) * 0.2);
                                 double iy = Math.min(this.inset, (b.field_1325 - b.field_1322) * 0.2);
                                 double iz = Math.min(this.inset, (b.field_1324 - b.field_1321) * 0.2);
                                 b = new class_238(
                                    b.field_1323 + ix, b.field_1322 + iy, b.field_1321 + iz, b.field_1320 - ix, b.field_1325 - iy, b.field_1324 - iz
                                 );
                              }

                              hits.add(
                                 new BlockEsp.Hit(
                                    mp.method_10263() + b.field_1323,
                                    mp.method_10264() + b.field_1322,
                                    mp.method_10260() + b.field_1321,
                                    mp.method_10263() + b.field_1320,
                                    mp.method_10264() + b.field_1325,
                                    mp.method_10260() + b.field_1324,
                                    c
                                 )
                              );
                           }
                        }
                     }
                  }
               }

               if (anyCube) {
                  mergeCubes(cube, bx, by, bz, hits);
               }

               if (hits.isEmpty()) {
                  this.matches.remove(sec);
               } else {
                  this.matches.put(sec, hits.toArray(new BlockEsp.Hit[0]));
               }
            } else {
               this.matches.remove(sec);
            }
         } else {
            this.matches.remove(sec);
         }
      }
   }

   private static void mergeCubes(int[] cube, int bx, int by, int bz, List<BlockEsp.Hit> out) {
      for (int y = 0; y < 16; y++) {
         for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
               int c = cube[y << 8 | z << 4 | x];
               if (c != 0) {
                  int x1 = x + 1;

                  while (x1 < 16 && cube[y << 8 | z << 4 | x1] == c) {
                     x1++;
                  }

                  int z1;
                  label103:
                  for (z1 = z + 1; z1 < 16; z1++) {
                     for (int i = x; i < x1; i++) {
                        if (cube[y << 8 | z1 << 4 | i] != c) {
                           break label103;
                        }
                     }
                  }

                  int y1;
                  label91:
                  for (y1 = y + 1; y1 < 16; y1++) {
                     for (int k = z; k < z1; k++) {
                        for (int ix = x; ix < x1; ix++) {
                           if (cube[y1 << 8 | k << 4 | ix] != c) {
                              break label91;
                           }
                        }
                     }
                  }

                  for (int j = y; j < y1; j++) {
                     for (int k = z; k < z1; k++) {
                        for (int ixx = x; ixx < x1; ixx++) {
                           cube[j << 8 | k << 4 | ixx] = 0;
                        }
                     }
                  }

                  out.add(
                     new BlockEsp.Hit(
                        (double)(bx + x), (double)(by + y), (double)(bz + z), (double)(bx + x1), (double)(by + y1), (double)(bz + z1), c & 16777215
                     )
                  );
               }
            }
         }
      }
   }

   void forEach(BlockEsp.BoxConsumer out) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1724 != null) {
         int range = this.range(mc);
         double maxSq = (double)range * range;
         class_243 p = mc.field_1724.method_73189();

         record D(BlockEsp.Hit h, double d) {
         }

         List<D> all = new ArrayList<>();

         for (BlockEsp.Hit[] hits : this.matches.values()) {
            for (BlockEsp.Hit h : hits) {
               double dx = (h.x0 + h.x1) / 2.0 - p.field_1352;
               double dy = (h.y0 + h.y1) / 2.0 - p.field_1351;
               double dz = (h.z0 + h.z1) / 2.0 - p.field_1350;
               double d = dx * dx + dy * dy + dz * dz;
               if (d <= maxSq || this.rangeSetting.getAsInt() >= 128) {
                  all.add(new D(h, d));
               }
            }
         }

         all.sort(Comparator.comparingDouble(dxx -> -dxx.d));
         int start = Math.max(0, all.size() - 8192);

         for (int i = start; i < all.size(); i++) {
            BlockEsp.Hit hx = all.get(i).h;
            out.accept(hx.x0, hx.y0, hx.z0, hx.x1, hx.y1, hx.z1, hx.color);
         }
      }
   }

   private void reset() {
      this.matches.clear();
      this.pending.clear();
      this.world = null;
      this.lastSelection = null;
      this.targets = Map.of();
      this.lastCx = Integer.MIN_VALUE;
      this.nextPass = 0L;
   }

   public interface BoxConsumer {
      void accept(double var1, double var3, double var5, double var7, double var9, double var11, int var13);
   }

   private record Hit(double x0, double y0, double z0, double x1, double y1, double z1, int color) {
   }

   private record Section(int x, int y, int z) {
   }
}
