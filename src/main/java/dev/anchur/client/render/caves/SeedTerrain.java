package dev.anchur.client.render.caves;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_11897;
import net.minecraft.class_1923;
import net.minecraft.class_1959;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2839;
import net.minecraft.class_2843;
import net.minecraft.class_2919;
import net.minecraft.class_2922;
import net.minecraft.class_3754;
import net.minecraft.class_4543;
import net.minecraft.class_4766;
import net.minecraft.class_5284;
import net.minecraft.class_5455;
import net.minecraft.class_5485;
import net.minecraft.class_5539;
import net.minecraft.class_5742;
import net.minecraft.class_5817;
import net.minecraft.class_5820;
import net.minecraft.class_5873;
import net.minecraft.class_6350;
import net.minecraft.class_6568;
import net.minecraft.class_6643;
import net.minecraft.class_6748;
import net.minecraft.class_6880;
import net.minecraft.class_7138;
import net.minecraft.class_7887;
import net.minecraft.class_7924;
import net.minecraft.class_8198;
import net.minecraft.class_6350.class_6351;
import net.minecraft.class_6350.class_6565;
import net.minecraft.class_7225.class_7874;

public final class SeedTerrain {
   private static volatile class_7874 builtins;
   public final long seed;
   private final class_6880<class_5284> settings;
   private final class_4766 biomes;
   private final class_3754 generator;
   private final class_7138 noise;
   private final class_4543 biomeManager;
   private final class_6565 fluidLevels;
   private final class_5455 registries;
   private final class_11897 palettes;
   private final class_5539 height;
   private final Map<Long, class_5485> carversByChunk = new ConcurrentHashMap<>();

   public SeedTerrain(long seed, class_5455 registries, int bottomY, int height) {
      class_7874 lookup = builtins();
      this.seed = seed;
      this.registries = registries;
      this.settings = lookup.method_46762(class_7924.field_41243).method_46747(class_5284.field_26355);
      this.biomes = class_4766.method_49503(lookup.method_46762(class_7924.field_43089).method_46747(class_8198.field_42992));
      this.generator = new class_3754(this.biomes, this.settings);
      this.noise = class_7138.method_41556((class_5284)this.settings.comp_349(), lookup.method_46762(class_7924.field_41244), seed);
      this.biomeManager = new class_4543((x, y, z) -> this.biomes.method_38109(x, y, z, this.noise.method_42371()), class_4543.method_27984(seed));
      this.fluidLevels = fluidLevels((class_5284)this.settings.comp_349());
      this.palettes = class_11897.method_74159(registries);
      this.height = class_5539.method_39034(bottomY, height);
   }

   public static class_7874 lookup() {
      return builtins();
   }

   public class_3754 generator() {
      return this.generator;
   }

   public class_4766 biomeSource() {
      return this.biomes;
   }

   public class_6880<class_1959> biomeAt(class_2338 pos) {
      return this.biomeManager.method_22393(pos);
   }

   private static class_7874 builtins() {
      class_7874 b = builtins;
      if (b == null) {
         synchronized (SeedTerrain.class) {
            b = builtins;
            if (b == null) {
               builtins = b = class_7887.method_46817();
            }
         }
      }

      return b;
   }

   private static class_6565 fluidLevels(class_5284 s) {
      class_6351 lava = new class_6351(-54, class_2246.field_10164.method_9564());
      int sea = s.comp_479();
      class_6351 water = new class_6351(sea, s.comp_476());
      return (x, y, z) -> y < Math.min(-54, sea) ? lava : water;
   }

   public class_2839 generate(int chunkX, int chunkZ) {
      class_1923 pos = new class_1923(chunkX, chunkZ);
      class_2839 chunk = new class_2839(pos, class_2843.field_12950, this.height, this.palettes, null);
      class_6568 sampler = chunk.method_38255(
         c -> class_6568.method_39543(c, this.noise, class_5817.field_61464, (class_5284)this.settings.comp_349(), this.fluidLevels, class_6748.method_39336())
      );
      this.generator.method_12088(class_6748.method_39336(), this.noise, null, chunk).join();
      this.carve(chunk, sampler, pos);
      return chunk;
   }

   private void carve(class_2839 chunk, class_6568 sampler, class_1923 pos) {
      class_2919 random = new class_2919(new class_5820(0L));
      class_6350 aquifer = sampler.method_38354();
      class_5873 context = new class_5873(
         this.generator, this.registries, chunk.method_39460(), sampler, this.noise, ((class_5284)this.settings.comp_349()).comp_478()
      );
      class_6643 mask = chunk.method_28510();

      for (int dx = -8; dx <= 8; dx++) {
         for (int dz = -8; dz <= 8; dz++) {
            class_1923 from = new class_1923(pos.field_9181 + dx, pos.field_9180 + dz);
            int index = 0;

            for (class_6880<class_2922<?>> entry : this.carversAt(from).method_30976()) {
               class_2922<?> carver = (class_2922<?>)entry.comp_349();
               random.method_12663(this.seed + index, from.field_9181, from.field_9180);
               if (carver.method_12669(random)) {
                  carver.method_12668(context, chunk, this.biomeManager::method_22393, random, aquifer, from, mask);
               }

               index++;
            }
         }
      }
   }

   private class_5485 carversAt(class_1923 pos) {
      long key = pos.method_8324();
      class_5485 cached = this.carversByChunk.get(key);
      if (cached != null) {
         return cached;
      } else {
         class_5485 gs = this.generator
            .method_44216(
               this.biomes.method_38109(class_5742.method_33100(pos.method_8326()), 0, class_5742.method_33100(pos.method_8328()), this.noise.method_42371())
            );
         if (this.carversByChunk.size() > 50000) {
            this.carversByChunk.clear();
         }

         this.carversByChunk.put(key, gs);
         return gs;
      }
   }

   public static long parseSeed(String text) {
      String s = text == null ? "" : text.trim();

      try {
         return Long.parseLong(s);
      } catch (NumberFormatException var3) {
         return s.hashCode();
      }
   }
}
