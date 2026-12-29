package dev.anchur.client.playerbypass.core;

public final class GridOverlap {
   private GridOverlap() {
   }

   public static int[] k25b4e108d144c38d(int var0, int var1, int var2, int var3, int[] var4, int[] var5, int[] var6, int var7, int var8) {
      int var9 = var2 + 1;
      int[] var10 = new int[var9 * (var3 + 1)];

      for (int var11 = 0; var11 < var7; var11++) {
         int var12 = Math.max(0, var4[var11] - var8 - var0);
         int var13 = Math.min(var2 - 1, var4[var11] + var8 - var0);
         int var14 = Math.max(0, var5[var11] - var8 - var1);
         int var15 = Math.min(var3 - 1, var5[var11] + var8 - var1);
         if (var12 <= var13 && var14 <= var15) {
            int var16 = var6[var11];
            var10[var12 + var14 * var9] = var10[var12 + var14 * var9] + var16;
            var10[var13 + 1 + var14 * var9] = var10[var13 + 1 + var14 * var9] - var16;
            var10[var12 + (var15 + 1) * var9] = var10[var12 + (var15 + 1) * var9] - var16;
            var10[var13 + 1 + (var15 + 1) * var9] = var10[var13 + 1 + (var15 + 1) * var9] + var16;
         }
      }

      int[] var17 = new int[var2 * var3];

      for (int var18 = 0; var18 < var3; var18++) {
         for (int var19 = 0; var19 < var2; var19++) {
            int var20 = var19 + var18 * var9;
            if (var19 > 0) {
               var10[var20] += var10[var20 - 1];
            }

            if (var18 > 0) {
               var10[var20] += var10[var20 - var9];
            }

            if (var19 > 0 && var18 > 0) {
               var10[var20] -= var10[var20 - 1 - var9];
            }

            var17[var19 + var18 * var2] = var10[var20];
         }
      }

      return var17;
   }

   public static boolean k25b4e108d144c38d(int var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      return var4 + var6 >= var0 && var4 - var6 <= var0 + var2 - 1 && var5 + var6 >= var1 && var5 - var6 <= var1 + var3 - 1;
   }
}
