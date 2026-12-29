package dev.anchur.client.render.caves;

import java.util.function.LongFunction;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_2682;
import net.minecraft.class_2826;
import net.minecraft.class_3486;
import net.minecraft.class_3610;

public final class CaveColumns {
   private CaveColumns() {
   }

   public static long key(int cx, int cz) {
      return (long)cx << 32 | cz & 4294967295L;
   }

   public static int keyX(long key) {
      return (int)(key >> 32);
   }

   public static int keyZ(long key) {
      return (int)key;
   }

   public static byte[] seedColumn(SeedTerrain terrain, int cx, int cz, int height) {
      return classifyChunk(terrain.generate(cx, cz).method_12006(), height);
   }

   public static Grid fromColumns(LongFunction<byte[]> columns, int chunkX, int chunkZ, int radiusChunks, int bottom, int height) {
      int side = radiusChunks * 2 + 1;
      int minX = (chunkX - radiusChunks) * 16;
      int minZ = (chunkZ - radiusChunks) * 16;
      Grid g = new Grid(minX, bottom, minZ, side * 16, height, side * 16);

      for (int dx = 0; dx < side; dx++) {
         for (int dz = 0; dz < side; dz++) {
            byte[] column = columns.apply(key(chunkX - radiusChunks + dx, chunkZ - radiusChunks + dz));
            if (column != null) {
               for (int y = 0; y < height; y++) {
                  for (int lz = 0; lz < 16; lz++) {
                     for (int lx = 0; lx < 16; lx++) {
                        g.set(minX + dx * 16 + lx, bottom + y, minZ + dz * 16 + lz, column[(y * 16 + lz) * 16 + lx]);
                     }
                  }
               }
            }
         }
      }

      return g;
   }

   private static byte[] classifyChunk(class_2826[] sections, int height) {
      byte[] out = new byte[256 * height];

      for (int s = 0; s < sections.length; s++) {
         boolean empty = sections[s] == null || sections[s].method_38292();

         for (int ly = 0; ly < 16; ly++) {
            int y = s * 16 + ly;
            if (y >= height) {
               break;
            }

            for (int lz = 0; lz < 16; lz++) {
               for (int lx = 0; lx < 16; lx++) {
                  out[(y * 16 + lz) * 16 + lx] = empty ? 2 : classify(sections[s].method_12254(lx, ly, lz));
               }
            }
         }
      }

      return out;
   }

   public static byte classify(class_2680 s) {
      if (s.method_26215()) {
         return 2;
      } else if (!s.method_26220(class_2682.field_12294, class_2338.field_10980).method_1110()) {
         return 1;
      } else {
         class_3610 fluid = s.method_26227();
         if (fluid.method_15767(class_3486.field_15518)) {
            return 4;
         } else {
            return (byte)(fluid.method_15767(class_3486.field_15517) ? 3 : 2);
         }
      }
   }
}
