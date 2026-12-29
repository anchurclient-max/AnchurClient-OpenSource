package dev.anchur.client.basefinder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2680;
import net.minecraft.class_3481;
import net.minecraft.class_7923;

public final class BaseSigns {
   public static final int TRIAL = 1;
   public static final int ANCIENT = 2;
   public static final int STRONGHOLD = 4;
   public static final int MINESHAFT = 8;
   public static final int DUNGEON = 16;
   private static final int AIR = 0;
   private static final int SOLID = 1;
   private static final int FLUID = 2;
   private static final int UNKNOWN = 3;
   private static final int PAD = 8;
   private static final int SIZE = 32;
   private static final int MIN_SIDE = 4;
   private static final int MIN_AREA = 20;
   private static final int MAX_HEIGHT = 24;
   private static final int HUGE = 300;
   private static final int LAMP_LIGHT = 10;
   private static final int BERRY_LIGHT = 14;
   private static final Map<class_2680, BaseSigns.Info> INFO = new ConcurrentHashMap<>();
   private static final BaseSigns.Info NOTHING = new BaseSigns.Info(3, BaseSigns.Kind.NATURAL, 0);
   private static final Set<class_2248> RARE = Set.of(
      class_2246.field_10443,
      class_2246.field_10327,
      class_2246.field_23152,
      class_2246.field_22108,
      class_2246.field_10201,
      class_2246.field_10234,
      class_2246.field_10502,
      class_2246.field_23261,
      class_2246.field_10485
   );
   private static final Set<class_2248> MACHINES = Set.of(
      class_2246.field_10312,
      class_2246.field_10282,
      class_2246.field_10377,
      class_2246.field_10450,
      class_2246.field_10560,
      class_2246.field_10615,
      class_2246.field_10228,
      class_2246.field_10200,
      class_2246.field_46797,
      class_2246.field_10429,
      class_2246.field_10179,
      class_2246.field_10223,
      class_2246.field_22422,
      class_2246.field_10030,
      class_2246.field_21211
   );
   private static final Set<class_2248> STORAGE = Set.of(class_2246.field_10034, class_2246.field_10380, class_2246.field_16328);
   private static final Set<class_2248> HOMELY = Set.of(
      class_2246.field_10181,
      class_2246.field_16333,
      class_2246.field_16334,
      class_2246.field_9980,
      class_2246.field_16329,
      class_2246.field_16337,
      class_2246.field_10083,
      class_2246.field_16336,
      class_2246.field_16331,
      class_2246.field_16335,
      class_2246.field_16330,
      class_2246.field_17563,
      class_2246.field_10333,
      class_2246.field_10535,
      class_2246.field_10105,
      class_2246.field_10414
   );
   private static final Set<class_2248> FARM = Set.of(
      class_2246.field_10362,
      class_2246.field_9974,
      class_2246.field_46283,
      class_2246.field_46282,
      class_2246.field_46287,
      class_2246.field_46286,
      class_2246.field_46285,
      class_2246.field_46284,
      class_2246.field_10029,
      class_2246.field_10424,
      class_2246.field_10211,
      class_2246.field_16999,
      class_2246.field_10302
   );
   private static final Set<class_2248> LAMPS = Set.of(
      class_2246.field_10336,
      class_2246.field_10099,
      class_2246.field_22092,
      class_2246.field_22093,
      class_2246.field_16541,
      class_2246.field_22110,
      class_2246.field_10174,
      class_2246.field_10171,
      class_2246.field_22122,
      class_2246.field_37572,
      class_2246.field_37574,
      class_2246.field_37573,
      class_2246.field_10455,
      class_2246.field_10009,
      class_2246.field_10524
   );
   private static final Set<String> NATURAL = Set.of(
      "stone",
      "deepslate",
      "tuff",
      "granite",
      "diorite",
      "andesite",
      "dirt",
      "coarse_dirt",
      "rooted_dirt",
      "gravel",
      "sand",
      "red_sand",
      "sandstone",
      "red_sandstone",
      "clay",
      "calcite",
      "smooth_basalt",
      "basalt",
      "dripstone_block",
      "pointed_dripstone",
      "bedrock",
      "obsidian",
      "crying_obsidian",
      "magma_block",
      "cobblestone",
      "mossy_cobblestone",
      "cobbled_deepslate",
      "raw_iron_block",
      "raw_copper_block",
      "bone_block",
      "powder_snow",
      "snow",
      "snow_block",
      "ice",
      "packed_ice",
      "blue_ice",
      "mud",
      "mycelium",
      "podzol",
      "brown_mushroom",
      "red_mushroom",
      "sea_pickle",
      "leaf_litter",
      "vine",
      "glow_lichen",
      "grass_block",
      "short_grass",
      "tall_grass",
      "fern",
      "large_fern",
      "spore_blossom",
      "hanging_roots",
      "cobweb",
      "spawner",
      "fire",
      "terracotta",
      "white_terracotta",
      "orange_terracotta",
      "yellow_terracotta",
      "brown_terracotta",
      "red_terracotta",
      "light_gray_terracotta",
      "bubble_column",
      "turtle_egg",
      "sponge",
      "wet_sponge",
      "bee_nest",
      "decorated_pot",
      "suspicious_sand",
      "suspicious_gravel",
      "end_portal_frame",
      "end_portal",
      "trial_spawner",
      "vault",
      "heavy_core",
      "reinforced_deepslate"
   );
   private static final String[] NATURAL_PARTS = new String[]{
      "amethyst", "moss", "azalea", "dripleaf", "cave_vines", "sculk", "infested_", "kelp", "seagrass", "coral", "_ore", "flower", "resin", "eyeblossom"
   };

   private static BaseSigns.Info info(class_2680 st) {
      if (st == null) {
         return NOTHING;
      } else {
         BaseSigns.Info i = INFO.get(st);
         if (i == null) {
            INFO.put(st, i = work(st));
         }

         return i;
      }
   }

   private static BaseSigns.Info work(class_2680 st) {
      class_2248 b = st.method_26204();
      int shape = !st.method_26227().method_15769() && !st.method_51366() ? 2 : (st.method_51366() ? 1 : 0);
      return new BaseSigns.Info(shape, kind(st, b), st.method_26213());
   }

   private static BaseSigns.Kind kind(class_2680 st, class_2248 b) {
      if (st.method_26215()) {
         return BaseSigns.Kind.NATURAL;
      } else if (RARE.contains(b) || st.method_26164(class_3481.field_21490)) {
         return BaseSigns.Kind.RARE;
      } else if (MACHINES.contains(b)) {
         return BaseSigns.Kind.MACHINE;
      } else if (STORAGE.contains(b)) {
         return BaseSigns.Kind.STORAGE;
      } else if (HOMELY.contains(b) || st.method_26164(class_3481.field_16443)) {
         return BaseSigns.Kind.HOMELY;
      } else if (FARM.contains(b) || st.method_26164(class_3481.field_20341) || st.method_26164(class_3481.field_15462)) {
         return BaseSigns.Kind.FARM;
      } else if (LAMPS.contains(b)) {
         return BaseSigns.Kind.LAMP;
      } else if (!st.method_26164(class_3481.field_15503) && (st.method_26227().method_15769() || st.method_51366())) {
         String n = class_7923.field_41175.method_10221(b).method_12832();
         if (NATURAL.contains(n)) {
            return BaseSigns.Kind.NATURAL;
         } else {
            for (String part : NATURAL_PARTS) {
               if (n.contains(part)) {
                  return BaseSigns.Kind.NATURAL;
               }
            }

            return BaseSigns.Kind.BUILD;
         }
      } else {
         return BaseSigns.Kind.NATURAL;
      }
   }

   private static int structure(String n) {
      if (!n.contains("tuff_brick")
         && !n.contains("polished_tuff")
         && !n.equals("chiseled_tuff")
         && !n.equals("trial_spawner")
         && !n.equals("vault")
         && (!n.startsWith("waxed_") || !n.contains("copper"))) {
         if (n.contains("deepslate_brick")
            || n.contains("deepslate_tile")
            || n.contains("polished_deepslate")
            || n.equals("reinforced_deepslate")
            || n.equals("sculk_shrieker")) {
            return 2;
         } else if ((!n.contains("stone_brick") || n.contains("blackstone")) && !n.equals("end_portal_frame")) {
            if (n.equals("cobweb") || n.equals("rail") || n.endsWith("oak_fence")) {
               return 8;
            } else {
               return !n.equals("spawner") && !n.equals("mossy_cobblestone") ? 0 : 16;
            }
         } else {
            return 4;
         }
      } else {
         return 1;
      }
   }

   private static int structures(Map<class_2248, Integer> seen) {
      int[] n = new int[5];

      for (Entry<class_2248, Integer> e : seen.entrySet()) {
         String name = class_7923.field_41175.method_10221(e.getKey()).method_12832();
         int s = structure(name);
         if (s != 0) {
            boolean sure = name.equals("trial_spawner")
               || name.equals("vault")
               || name.equals("reinforced_deepslate")
               || name.equals("sculk_shrieker")
               || name.equals("end_portal_frame")
               || name.equals("spawner");
            n[Integer.numberOfTrailingZeros(s)] += sure ? 100 : e.getValue();
         }
      }

      return (n[0] >= 24 ? 1 : 0) | (n[1] >= 24 ? 2 : 0) | (n[2] >= 40 ? 4 : 0) | (n[3] >= 3 ? 8 : 0) | (n[4] >= 8 ? 16 : 0);
   }

   public static BaseSigns.Signs scan(BaseSigns.View w, int cx, int cz, int minY, int topY) {
      int h = topY - minY;
      int ox = (cx << 4) - 8;
      int oz = (cz << 4) - 8;
      byte[] g = new byte[1024 * h];
      Map<class_2248, int[]> seen = new IdentityHashMap<>();
      List<int[]> made = new ArrayList<>();
      List<BaseSigns.Kind> madeKind = new ArrayList<>();
      List<class_2248> madeBlock = new ArrayList<>();
      int hidden = 0;
      int berries = 0;
      long hiddenY = 0L;
      long berryY = 0L;

      for (int y = 0; y < h; y++) {
         for (int z = 0; z < 32; z++) {
            for (int x = 0; x < 32; x++) {
               class_2680 st = w.state(ox + x, minY + y, oz + z);
               BaseSigns.Info i = info(st);
               g[(y * 32 + z) * 32 + x] = (byte)i.shape;
               if (x >= 8 && x < 24 && z >= 8 && z < 24 && st != null) {
                  if (!st.method_26215()) {
                     seen.computeIfAbsent(st.method_26204(), b -> new int[1])[0]++;
                  }

                  if (i.kind != BaseSigns.Kind.NATURAL && made.size() < 6000) {
                     made.add(new int[]{x, y, z});
                     madeKind.add(i.kind);
                     madeBlock.add(st.method_26204());
                  }

                  int light = w.light(ox + x, minY + y, oz + z);
                  if (light >= 10 && i.light < light && brightest(w, ox + x, minY + y, oz + z, light)) {
                     if (light == 14) {
                        berries++;
                        berryY += minY + y;
                     } else {
                        hidden++;
                        hiddenY += minY + y;
                     }
                  }
               }
            }
         }
      }

      if (!lush(seen)) {
         hidden += berries;
         hiddenY += berryY;
      }

      int[] n = new int[BaseSigns.Kind.values().length];
      Map<class_2248, Integer> kinds = new IdentityHashMap<>();
      int rare = 0;
      int placed = 0;
      long placedY = 0L;

      for (int i = 0; i < made.size(); i++) {
         int[] p = made.get(i);
         if (open(g, h, p[0], p[1], p[2])) {
            BaseSigns.Kind k = madeKind.get(i);
            n[k.ordinal()]++;
            placed++;
            placedY += minY + p[1];
            if (k == BaseSigns.Kind.RARE) {
               rare++;
            }

            if (k == BaseSigns.Kind.BUILD) {
               kinds.merge(madeBlock.get(i), 1, Integer::sum);
            }
         }
      }

      List<int[]> rooms = rooms(g, h);
      int volume = 0;

      for (int[] r : rooms) {
         volume += (r[3] - r[0]) * (r[4] - r[1]) * (r[5] - r[2]);
         r[0] += ox;
         r[3] += ox;
         r[1] += minY;
         r[4] += minY;
         r[2] += oz;
         r[5] += oz;
      }

      int y = placed > 0 ? (int)(placedY / placed) : (!rooms.isEmpty() ? rooms.get(0)[1] : (hidden > 0 ? (int)(hiddenY / hidden) : minY));
      Map<class_2248, Integer> counts = new IdentityHashMap<>();
      seen.forEach((b, c) -> counts.put(b, c[0]));
      return new BaseSigns.Signs(
         rare,
         n[BaseSigns.Kind.MACHINE.ordinal()],
         n[BaseSigns.Kind.STORAGE.ordinal()],
         n[BaseSigns.Kind.HOMELY.ordinal()],
         n[BaseSigns.Kind.FARM.ordinal()],
         n[BaseSigns.Kind.LAMP.ordinal()],
         n[BaseSigns.Kind.BUILD.ordinal()],
         kinds.size(),
         hidden,
         rooms,
         volume,
         structures(counts),
         y,
         counts
      );
   }

   private static boolean lush(Map<class_2248, int[]> seen) {
      int[] moss = seen.get(class_2246.field_28681);
      return moss != null && moss[0] >= 8
         || seen.containsKey(class_2246.field_28675)
         || seen.containsKey(class_2246.field_28676)
         || seen.containsKey(class_2246.field_28677)
         || seen.containsKey(class_2246.field_28678)
         || seen.containsKey(class_2246.field_28679);
   }

   private static boolean brightest(BaseSigns.View w, int x, int y, int z, int light) {
      return dimmer(w.light(x + 1, y, z), light)
         && dimmer(w.light(x - 1, y, z), light)
         && dimmer(w.light(x, y, z + 1), light)
         && dimmer(w.light(x, y, z - 1), light)
         && dimmer(w.light(x, y + 1, z), light)
         && dimmer(w.light(x, y - 1, z), light);
   }

   private static boolean dimmer(int near, int light) {
      return near >= 0 && near <= light;
   }

   private static int shape(byte[] g, int h, int x, int y, int z) {
      return x >= 0 && x < 32 && z >= 0 && z < 32 && y >= 0 && y < h ? g[(y * 32 + z) * 32 + x] : 3;
   }

   private static boolean open(byte[] g, int h, int x, int y, int z) {
      return shape(g, h, x, y, z) == 0
         || shape(g, h, x + 1, y, z) == 0
         || shape(g, h, x - 1, y, z) == 0
         || shape(g, h, x, y + 1, z) == 0
         || shape(g, h, x, y - 1, z) == 0
         || shape(g, h, x, y, z + 1) == 0
         || shape(g, h, x, y, z - 1) == 0;
   }

   private static List<int[]> rooms(byte[] g, int h) {
      List<int[]> out = new ArrayList<>();
      int[] tall = new int[1024];
      int[] many = new int[25];
      int[] up = new int[32];

      for (int y = 1; y < h - 2; y++) {
         Arrays.fill(many, 0);

         for (int z = 0; z < 32; z++) {
            for (int x = 0; x < 32; x++) {
               int t = 0;
               if (g[(y * 32 + z) * 32 + x] == 0 && g[((y - 1) * 32 + z) * 32 + x] == 1) {
                  t = 1;

                  while (t <= 24 && y + t < h && g[((y + t) * 32 + z) * 32 + x] == 0) {
                     t++;
                  }

                  if (t < 2 || t > 24 || y + t >= h || g[((y + t) * 32 + z) * 32 + x] != 1) {
                     t = 0;
                  }
               }

               tall[z * 32 + x] = t;
               many[t]++;
            }
         }

         for (int t = 2; t <= 24; t++) {
            if (many[t] >= 20) {
               int[] r = largest(tall, t, up);
               if (r != null) {
                  int mx = (r[0] + r[2]) / 2;
                  int mz = (r[1] + r[3]) / 2;
                  if (mx >= 8 && mx < 24 && mz >= 8 && mz < 24 && walls(g, h, r, y, t)) {
                     out.add(new int[]{r[0], y, r[1], r[2], y + t, r[3]});
                  }
               }
            }
         }
      }

      return out;
   }

   private static int[] largest(int[] tall, int t, int[] up) {
      Arrays.fill(up, 0);
      int best = 19;
      int[] out = null;

      for (int z = 0; z < 32; z++) {
         for (int x = 0; x < 32; x++) {
            up[x] = tall[z * 32 + x] == t ? up[x] + 1 : 0;
         }

         for (int x = 0; x < 32; x++) {
            int low = up[x];

            for (int e = x; e < 32 && low >= 4; e++) {
               low = Math.min(low, up[e]);
               int wide = e - x + 1;
               if (low >= 4 && wide >= 4 && wide * low > best) {
                  best = wide * low;
                  out = new int[]{x, z - low + 1, e + 1, z + 1};
               }
            }
         }
      }

      return out;
   }

   private static boolean walls(byte[] g, int h, int[] r, int y, int t) {
      int good = 0;
      int unknown = 0;

      for (int side = 0; side < 4; side++) {
         boolean alongX = side < 2;
         int fixed = side == 0 ? r[1] - 1 : (side == 1 ? r[3] : (side == 2 ? r[0] - 1 : r[2]));
         int from = alongX ? r[0] : r[1];
         int to = alongX ? r[2] : r[3];
         int solid = 0;
         int all = 0;
         int off = 0;

         for (int a = from; a < to; a++) {
            for (int k = 0; k < t; k++) {
               int s = alongX ? shape(g, h, a, y + k, fixed) : shape(g, h, fixed, y + k, a);
               all++;
               if (s == 1) {
                  solid++;
               }

               if (s == 3) {
                  off++;
               }
            }
         }

         if (off == all) {
            unknown++;
         } else if (solid >= all * 0.85F) {
            good++;
         }
      }

      return good >= 3 || good == 2 && unknown > 0 || good + unknown >= 3 && (r[2] - r[0]) * (r[3] - r[1]) >= 300;
   }

   public static List<BaseSigns.Part> points(BaseSigns.Signs s, int near, int containers, boolean blocks, boolean rooms, boolean light, boolean hidden) {
      List<BaseSigns.Part> out = new ArrayList<>();
      if (blocks) {
         add(out, s.rare, 6, 24, "rare block", "rare blocks");
      }

      if ((near & 7) != 0) {
         if (blocks && (near & 3) == 0) {
            if (s.machines >= 3) {
               add(out, s.machines, 2, 14, "redstone part", "redstone parts");
            }

            if (s.storage > 8) {
               add(out, s.storage, 1, 12, "chest", "chests");
            }

            if (s.farm >= 8) {
               out.add(new BaseSigns.Part(6, "a farm"));
            }
         }

         return out;
      } else {
         boolean simple = near == 0;
         if (blocks) {
            add(out, s.machines, 2, 14, "redstone part", "redstone parts");
            if (s.storage > (simple ? 2 : 4)) {
               add(out, s.storage, 1, 12, "chest", "chests");
            }

            if (s.homely > 0 && simple) {
               add(out, s.homely, 2, 8, "furnace / bed / table", "furnaces, beds and tables");
            }

            if (s.farm >= 8) {
               out.add(new BaseSigns.Part(6, "a farm"));
            }

            if (simple) {
               add(out, s.lamps, 1, 5, "lamp", "lamps");
            }

            if (simple && s.build >= 16) {
               out.add(new BaseSigns.Part(Math.min(12, 3 + s.build / 24 + s.kinds / 2), s.build + " building blocks"));
            }
         }

         if (rooms && simple && s.roomVolume >= 50) {
            out.add(
               new BaseSigns.Part(
                  s.roomVolume >= 250 ? Math.min(12, 9 + s.roomVolume / 250) : 3 + s.roomVolume / 60,
                  s.rooms.size() == 1 ? "a dug out room" : s.rooms.size() + " dug out rooms"
               )
            );
         }

         if (light && s.hiddenLights >= 2) {
            add(out, s.hiddenLights, 3, 12, "hidden lamp", "hidden lamps");
         }

         if (hidden && containers > 2) {
            add(out, containers, 3, 15, "hidden container", "hidden containers");
         }

         return out;
      }
   }

   private static void add(List<BaseSigns.Part> out, int count, int each, int cap, String one, String many) {
      if (count > 0) {
         out.add(new BaseSigns.Part(Math.min(cap, count * each), count + " " + (count == 1 ? one : many)));
      }
   }

   public static int total(List<BaseSigns.Part> parts) {
      int n = 0;

      for (BaseSigns.Part p : parts) {
         n += p.points;
      }

      return n;
   }

   private BaseSigns() {
   }

   private record Info(int shape, BaseSigns.Kind kind, int light) {
   }

   private static enum Kind {
      NATURAL,
      RARE,
      MACHINE,
      STORAGE,
      HOMELY,
      FARM,
      LAMP,
      BUILD;
   }

   public record Part(int points, String text) {
   }

   public record Signs(
      int rare,
      int machines,
      int storage,
      int homely,
      int farm,
      int lamps,
      int build,
      int kinds,
      int hiddenLights,
      List<int[]> rooms,
      int roomVolume,
      int structures,
      int y,
      Map<class_2248, Integer> seen
   ) {
   }

   public interface View {
      class_2680 state(int var1, int var2, int var3);

      int light(int var1, int var2, int var3);
   }
}
