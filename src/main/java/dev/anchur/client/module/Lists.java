package dev.anchur.client.module;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.class_1299;
import net.minecraft.class_1311;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2260;
import net.minecraft.class_2281;
import net.minecraft.class_2315;
import net.minecraft.class_2336;
import net.minecraft.class_2363;
import net.minecraft.class_2377;
import net.minecraft.class_2480;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3300;
import net.minecraft.class_3708;
import net.minecraft.class_7923;
import net.minecraft.class_8886;

public final class Lists {
   private static List<Lists.Entry> blocks;
   private static List<Lists.Entry> mobs;
   private static Map<String, class_2248> blockById;
   private static Map<String, class_1299<?>> mobById;
   private static List<Lists.Entry> storage;

   public static List<Lists.Entry> entries(Setting.ListKind kind) {
      return switch (kind) {
         case BLOCKS -> blocks();
         case STORAGE -> storageBlocks();
         case MOBS -> mobs();
      };
   }

   private static List<Lists.Entry> storageBlocks() {
      if (storage != null) {
         return storage;
      } else {
         List<Lists.Entry> out = new ArrayList<>();

         for (Lists.Entry e : blocks()) {
            if (e.obj() instanceof class_2248 b && isStorage(b)) {
               out.add(e);
            }
         }

         storage = out;
         return out;
      }
   }

   public static boolean isStorage(class_2248 b) {
      return storageColor(b) != null;
   }

   private static List<Lists.Entry> blocks() {
      if (blocks != null) {
         return blocks;
      } else {
         List<Lists.Entry> out = new ArrayList<>();
         Map<String, class_2248> byId = new HashMap<>();

         for (class_2248 b : class_7923.field_41175) {
            if (b != class_2246.field_10124 && b != class_2246.field_10543 && b != class_2246.field_10243) {
               String id = class_7923.field_41175.method_10221(b).toString();
               String name = b.method_9518().getString();
               out.add(new Lists.Entry(id, name, (name + " " + id).toLowerCase(Locale.ROOT), b));
               byId.put(id, b);
            }
         }

         out.sort(Comparator.comparing(Lists.Entry::name, String.CASE_INSENSITIVE_ORDER));
         blockById = byId;
         blocks = out;
         return out;
      }
   }

   private static List<Lists.Entry> mobs() {
      if (mobs != null) {
         return mobs;
      } else {
         List<Lists.Entry> out = new ArrayList<>();
         Map<String, class_1299<?>> byId = new HashMap<>();
         class_3300 rm = class_310.method_1551().method_1478();

         for (class_1299<?> t : class_7923.field_41177) {
            if (t != class_1299.field_6097) {
               class_2960 key = class_7923.field_41177.method_10221(t);
               boolean living = t.method_5891() != class_1311.field_17715
                  || rm.method_14486(class_2960.method_60655(key.method_12836(), "textures/item/" + key.method_12832() + "_spawn_egg.png")).isPresent();
               if (living) {
                  String id = key.toString();
                  String name = t.method_5897().getString();
                  out.add(new Lists.Entry(id, name, (name + " " + id).toLowerCase(Locale.ROOT), t));
                  byId.put(id, t);
               }
            }
         }

         out.sort(Comparator.comparing(Lists.Entry::name, String.CASE_INSENSITIVE_ORDER));
         mobById = byId;
         mobs = out;
         return out;
      }
   }

   public static class_2248 block(String id) {
      blocks();
      return blockById.get(id);
   }

   public static class_1299<?> mob(String id) {
      mobs();
      return mobById.get(id);
   }

   public static int defaultColor(Setting.ListKind kind, Object obj) {
      if (kind == Setting.ListKind.STORAGE && obj instanceof class_2248 b && storageColor(b) != null) {
         return storageColor(b);
      } else if (kind != Setting.ListKind.MOBS && obj instanceof class_2248 b) {
         int c = b.method_26403().field_16011;
         return c == 0 ? -1 : 0xFF000000 | c;
      } else if (obj instanceof class_1299<?> t) {
         return switch (t.method_5891()) {
            case field_6302 -> -1030310;
            case field_6294 -> -11870592;
            case field_6300, field_24460, field_30092, field_34447 -> -9967367;
            default -> -278678;
         };
      } else {
         return -1;
      }
   }

   public static Map<String, Integer> defaultStorage() {
      Map<String, Integer> m = new LinkedHashMap<>();

      for (class_2248 b : class_7923.field_41175) {
         Integer c = storageColor(b);
         if (c != null) {
            m.put(class_7923.field_41175.method_10221(b).toString(), c);
         }
      }

      return m;
   }

   private static Integer storageColor(class_2248 b) {
      if (b == class_2246.field_10260) {
         return -42406;
      } else if (b == class_2246.field_47336) {
         return -30118;
      } else if (b == class_2246.field_10380) {
         return -22195;
      } else if (b instanceof class_2281) {
         return -10645;
      } else if (b instanceof class_2336) {
         return -5215233;
      } else if (b instanceof class_2480) {
         return -28712;
      } else if (b instanceof class_3708) {
         return -3632550;
      } else if (b instanceof class_2377) {
         return -7693392;
      } else if (b instanceof class_2315) {
         return -6250328;
      } else if (b instanceof class_2363) {
         return -4671304;
      } else if (b instanceof class_2260) {
         return -865972;
      } else {
         return b instanceof class_8886 ? -2061750 : null;
      }
   }

   public static Map<String, Integer> defaultDiamonds() {
      Map<String, Integer> m = new LinkedHashMap<>();
      m.put("minecraft:diamond_ore", -10690074);
      m.put("minecraft:deepslate_diamond_ore", -10690074);
      return m;
   }

   public static Map<String, Integer> defaultHostile() {
      Map<String, Integer> m = new LinkedHashMap<>();

      for (class_1299<?> t : class_7923.field_41177) {
         if (t.method_5891() == class_1311.field_6302) {
            m.put(class_7923.field_41177.method_10221(t).toString(), -1030310);
         }
      }

      return m;
   }

   public static Map<String, Integer> defaultOres() {
      Map<String, Integer> m = new LinkedHashMap<>();
      m.put("minecraft:diamond_ore", -10690074);
      m.put("minecraft:deepslate_diamond_ore", -10690074);
      m.put("minecraft:ancient_debris", -4158870);
      return m;
   }

   private Lists() {
   }

   public record Entry(String id, String name, String lower, Object obj) {
   }
}
