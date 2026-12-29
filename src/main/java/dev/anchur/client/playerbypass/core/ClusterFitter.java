package dev.anchur.client.playerbypass.core;

import java.util.Arrays;
import java.util.function.LongPredicate;

final class ClusterFitter {
   private static long ke32a74289693cffe(int var0, int var1) {
      return var0 & 4294967295L | (long)var1 << 32;
   }

   private ClusterFitter() {
   }

   static ClusterFitter.Fit k25b4e108d144c38d(int[] var0, int[] var1, int[] var2, int var3) {
      return k25b4e108d144c38d(var0, var1, var2, var3, 6, 25000L, var0x -> false);
   }

   static ClusterFitter.Fit k25b4e108d144c38d(int[] var0, int[] var1, int[] var2, int var3, int var4, long var5, LongPredicate var7) {
      if (var3 <= 0) {
         return null;
      } else {
         int var8 = Math.clamp((long)var4, 3, 12);
         long var9 = Math.max(5000L, var5);
         LongPredicate var11 = var7 != null ? var7 : var0x -> false;
         Integer[] var12 = new Integer[var3];

         for (int var13 = 0; var13 < var3; var13++) {
            var12[var13] = var13;
         }

         Arrays.sort(var12, (var1x, var2x) -> Integer.compare(var0[var1x], var0[var2x]));
         ClusterFitter.Fit var17 = null;
         int var14 = 0;

         while (var14 < var3) {
            int var15 = var14 + 1;

            while (var15 < var3 && (long)var0[var12[var15]] - var0[var12[var15 - 1]] < var9) {
               var15++;
            }

            ClusterFitter.Fit var16 = k25b4e108d144c38d(var12, var14, var15, var0, var1, var2, var8, var11);
            if (k25b4e108d144c38d(var16, var17)) {
               var17 = var16;
            }

            var14 = var15;
         }

         if (var17 != null && !var17.kcd9864a653fb5868 && var3 >= 5) {
            ClusterFitter.Fit var18 = k25b4e108d144c38d(var12, 0, var3, var0, var1, var2, var8, var11);
            if (k25b4e108d144c38d(var18, var17)) {
               var17 = var18;
            }
         }

         return var17;
      }
   }

   private static boolean k25b4e108d144c38d(ClusterFitter.Fit var0, ClusterFitter.Fit var1) {
      if (var0 == null) {
         return false;
      } else if (var1 == null) {
         return true;
      } else if (var0.kcd9864a653fb5868 != var1.kcd9864a653fb5868) {
         return var0.kcd9864a653fb5868;
      } else if (var0.k30d348ddd76d68e1 != var1.k30d348ddd76d68e1) {
         return var0.k30d348ddd76d68e1;
      } else {
         return var0.k7c5de6076626c1d0() != var1.k7c5de6076626c1d0()
            ? var0.k7c5de6076626c1d0() > var1.k7c5de6076626c1d0()
            : var0.k96a35282543b2b53 > var1.k96a35282543b2b53;
      }
   }

   private static ClusterFitter.Fit k25b4e108d144c38d(Integer[] var0, int var1, int var2, int[] var3, int[] var4, int[] var5, int var6, LongPredicate var7) {
      int var8 = var2 - var1;
      long[] var9 = new long[var8];
      int[] var10 = new int[var8];
      int[] var11 = new int[var8];
      int[] var12 = new int[var8];
      int var13 = 0;

      label124:
      for (int var14 = var1; var14 < var2; var14++) {
         int var15 = var0[var14];
         long var16 = ke32a74289693cffe(var4[var15], var5[var15]);

         for (int var18 = 0; var18 < var13; var18++) {
            if (var9[var18] == var16) {
               var12[var18]++;
               continue label124;
            }
         }

         var9[var13] = var16;
         var10[var13] = var4[var15];
         var11[var13] = var5[var15];
         var12[var13] = 1;
         var13++;
      }

      ClusterFitter.Fit var35 = new ClusterFitter.Fit();
      var35.k96a35282543b2b53 = var13;
      if (var13 == 0) {
         return var35;
      } else {
         double var36 = 0.0;
         double var17 = 0.0;
         double var19 = 0.0;
         int var21 = Integer.MAX_VALUE;
         int var22 = Integer.MIN_VALUE;
         int var23 = Integer.MAX_VALUE;
         int var24 = Integer.MIN_VALUE;

         for (int var25 = 0; var25 < var13; var25++) {
            double var26 = 1.0 + (var13 - var25) * 0.15;
            double var28 = var12[var25] * var26;
            var17 += var10[var25] * var28;
            var19 += var11[var25] * var28;
            var36 += var28;
            var21 = Math.min(var21, var10[var25]);
            var22 = Math.max(var22, var10[var25]);
            var23 = Math.min(var23, var11[var25]);
            var24 = Math.max(var24, var11[var25]);
         }

         var35.k3b54004643430f7f = var35.kf315431d2ef41543 = (int)Math.round(var17 / var36);
         var35.kd48162d0a621b179 = var35.kc6996b23c4c33959 = (int)Math.round(var19 / var36);
         int var37 = var6 <= 4 ? 5 : 6;
         if (var13 < var37) {
            return var35;
         } else {
            int var38 = Math.max(var6 + 6, 13);
            int var27 = var22 - var38;
            int var39 = var21 + var38;
            int var29 = var24 - var38;
            int var30 = var23 + var38;
            if (var13 >= 6 && var27 <= var39 && var29 <= var30) {
               ClusterFitter.FitStateA var31 = k25b4e108d144c38d(var10, var11, var13, var27, var39, var29, var30, false);
               if (var31 == null) {
                  return var35;
               }

               ClusterFitter.FitStateA var32 = k25b4e108d144c38d(var10, var11, var13, var27, var39, var29, var30, true);
               if (var32 == null) {
                  return var35;
               }

               var35.k3b54004643430f7f = var31.k6da31f8d80745987;
               var35.kd48162d0a621b179 = var31.kbe51c68058f207ab;
               var35.kf3399f6c4361a740 = var31.k3e47e4f1280cd5dd;
               var35.k0b5de665b3ff35fd = var31.k133adabf2ddc2825;
               var35.kcf644de9a017ae5c = var31.kb8490a64bed9dc5c;
               int var33 = var6 <= 4 ? 7 : 9;
               var35.kcd9864a653fb5868 = var13 >= var33 && var31.k3e47e4f1280cd5dd >= 0.84 && var31.k133adabf2ddc2825 <= 1 && !var31.kb8490a64bed9dc5c;
               var35.kf315431d2ef41543 = var32.k6da31f8d80745987;
               var35.kc6996b23c4c33959 = var32.kbe51c68058f207ab;
               var35.k7711452be5ac920b = var32.kdabeb020bdf32d13 - 3;
               var35.k984879329fe7c76c = var32.k5fa428020c8b0548 + 3;
               var35.k440052d650f9e3e5 = var32.k5a8b91b98410c5a4 - 3;
               var35.k110b13c3a3a2275b = var32.kcfd45c283a4606e9 + 3;
               var35.k30d348ddd76d68e1 = !var35.kcd9864a653fb5868
                  && var32.k3e47e4f1280cd5dd >= 0.8
                  && var35.k984879329fe7c76c - var35.k7711452be5ac920b + 1 <= 13
                  && var35.k110b13c3a3a2275b - var35.k440052d650f9e3e5 + 1 <= 13;
               if (var35.kcd9864a653fb5868) {
                  var35.kf315431d2ef41543 = var35.k3b54004643430f7f;
                  var35.kc6996b23c4c33959 = var35.kd48162d0a621b179;
                  return var35;
               }
            }

            int var40 = var22 - var21 + 1;
            int var41 = var24 - var23 + 1;
            int var42 = (var6 + 1) * 2 + 3;
            if (var40 <= var42 && var41 <= var42) {
               ClusterFitter.FitStateB var34 = k25b4e108d144c38d(var10, var11, var12, var13, var21, var22, var23, var24, var6, var7);
               if (var34 != null && var34.k92bfedb4c502d3cd >= 0.85) {
                  if (var34.kcd9864a653fb5868) {
                     var35.k3b54004643430f7f = var35.kf315431d2ef41543 = var34.k6da31f8d80745987;
                     var35.kd48162d0a621b179 = var35.kc6996b23c4c33959 = var34.kbe51c68058f207ab;
                     var35.k0b5de665b3ff35fd = var34.k133adabf2ddc2825;
                     var35.kcf644de9a017ae5c = false;
                     var35.kf3399f6c4361a740 = Math.max(var35.kf3399f6c4361a740, var34.kd0907850e23720f8);
                     var35.kcd9864a653fb5868 = true;
                     var35.k30d348ddd76d68e1 = false;
                     var35.k7711452be5ac920b = var34.k6da31f8d80745987 - 1;
                     var35.k984879329fe7c76c = var34.k6da31f8d80745987 + 1;
                     var35.k440052d650f9e3e5 = var34.kbe51c68058f207ab - 1;
                     var35.k110b13c3a3a2275b = var34.kbe51c68058f207ab + 1;
                     return var35;
                  }

                  if (var35.kf3399f6c4361a740 < 0.75 || !var35.k30d348ddd76d68e1) {
                     var35.k3b54004643430f7f = var35.kf315431d2ef41543 = var34.k6da31f8d80745987;
                     var35.kd48162d0a621b179 = var35.kc6996b23c4c33959 = var34.kbe51c68058f207ab;
                     var35.k0b5de665b3ff35fd = var34.k133adabf2ddc2825;
                     var35.kcf644de9a017ae5c = var34.k4c19e059461b2d1c < 4;
                     var35.k4c19e059461b2d1c = var34.k4c19e059461b2d1c;
                     var35.kf3399f6c4361a740 = Math.max(var35.kf3399f6c4361a740, var34.kd0907850e23720f8);
                     var35.k7711452be5ac920b = var34.kdabeb020bdf32d13 - 1;
                     var35.k984879329fe7c76c = var34.k5fa428020c8b0548 + 1;
                     var35.k440052d650f9e3e5 = var34.k5a8b91b98410c5a4 - 1;
                     var35.k110b13c3a3a2275b = var34.kcfd45c283a4606e9 + 1;
                     if (var34.k133adabf2ddc2825 <= 3 && var34.k92bfedb4c502d3cd >= 0.88) {
                        var35.k30d348ddd76d68e1 = true;
                     }
                  }
               }
            }

            return var35;
         }
      }
   }

   private static ClusterFitter.FitStateB k25b4e108d144c38d(
      int[] var0, int[] var1, int[] var2, int var3, int var4, int var5, int var6, int var7, int var8, LongPredicate var9
   ) {
      int var10 = var4 - 2;
      int var11 = var5 + 2;
      int var12 = var6 - 2;
      int var13 = var7 + 2;
      int var14 = var11 - var10 + 1;
      int var15 = var13 - var12 + 1;
      if (var14 > 0 && var15 > 0 && var14 * var15 <= 2500) {
         double var16 = 0.0;

         for (int var18 = 0; var18 < var3; var18++) {
            var16 += 1.0 + Math.min(3, var2[var18] - 1) * 0.35;
         }

         if (var16 <= 0.0) {
            return null;
         } else {
            double[] var47 = new double[var14 * var15];
            double[] var19 = new double[var14 * var15];
            int[] var20 = new int[var14 * var15];
            double var21 = Double.NEGATIVE_INFINITY;
            int var23 = (var4 + var5) / 2;
            int var24 = (var6 + var7) / 2;

            for (int var25 = var12; var25 <= var13; var25++) {
               if (Thread.currentThread().isInterrupted()) {
                  return null;
               }

               for (int var26 = var10; var26 <= var11; var26++) {
                  double var27 = 0.0;
                  double var29 = 0.0;
                  double var31 = 0.0;
                  double var33 = 0.0;

                  for (int var35 = 0; var35 < var3; var35++) {
                     double var36 = 1.0 + Math.min(3, var2[var35] - 1) * 0.35;
                     int var38 = var0[var35] - var26;
                     int var39 = var1[var35] - var25;
                     int var40 = Math.max(Math.abs(var38), Math.abs(var39));
                     if (var40 <= var8) {
                        var27 += var36;
                        var31 += var38 * var36;
                        var33 += var39 * var36;
                     } else if (var40 == var8 + 1) {
                        var27 += var36 * 0.45;
                        var29 += var36 * 0.35;
                     } else {
                        var29 += var36 * (1.5 + (var40 - var8 - 1) * 0.8);
                     }
                  }

                  double var53 = var27 / var16;
                  int var37 = k25b4e108d144c38d(var26, var25, var8, var9);
                  double var59 = Math.hypot(var31 / var16, var33 / var16) * 0.08;
                  double var66 = var53 * 10.0 - var29 / var16 * 6.0 + var37 * 0.45 - var59;
                  int var42 = var26 - var10 + (var25 - var12) * var14;
                  var47[var42] = var66;
                  var19[var42] = var53;
                  var20[var42] = var37;
                  if (var66 > var21) {
                     var21 = var66;
                     var23 = var26;
                     var24 = var25;
                  }
               }
            }

            double var48 = 0.0;
            double var49 = 0.0;
            double var50 = 0.0;
            int var51 = Integer.MAX_VALUE;
            int var32 = Integer.MIN_VALUE;
            int var52 = Integer.MAX_VALUE;
            int var34 = Integer.MIN_VALUE;
            int var54 = 0;

            for (int var55 = var12; var55 <= var13; var55++) {
               for (int var57 = var10; var57 <= var11; var57++) {
                  int var60 = var57 - var10 + (var55 - var12) * var14;
                  if (var47[var60] >= var21 - 0.35) {
                     double var63 = 1.0 + (var47[var60] - (var21 - 0.35));
                     var48 += var57 * var63;
                     var49 += var55 * var63;
                     var50 += var63;
                     var51 = Math.min(var51, var57);
                     var32 = Math.max(var32, var57);
                     var52 = Math.min(var52, var55);
                     var34 = Math.max(var34, var55);
                  }
               }
            }

            int var56 = var50 > 0.0 ? (int)Math.round(var48 / var50) : var23;
            int var58 = var50 > 0.0 ? (int)Math.round(var49 / var50) : var24;

            for (int var61 = var12; var61 <= var13; var61++) {
               for (int var64 = var10; var64 <= var11; var64++) {
                  int var67 = var64 - var10 + (var61 - var12) * var14;
                  if (var47[var67] >= var21 - 0.35) {
                     var54 = Math.max(var54, Math.max(Math.abs(var64 - var56), Math.abs(var61 - var58)));
                  }
               }
            }

            int var62 = Math.clamp((long)(var56 - var10), 0, var14 - 1) + Math.clamp((long)(var58 - var12), 0, var15 - 1) * var14;
            double var65 = var19[var62];
            int var41 = var20[var62];
            int var68 = var8 <= 4 ? 5 : 6;
            boolean var43 = var3 >= var68 && var65 >= 0.9 && var41 >= 4 && var54 <= 1;
            double var44 = Math.clamp(0.55 + var65 * 0.25 + var41 * 0.045 - var54 * 0.03, 0.0, 0.96);
            ClusterFitter.FitStateB var46 = new ClusterFitter.FitStateB();
            var46.k6da31f8d80745987 = var56;
            var46.kbe51c68058f207ab = var58;
            var46.k133adabf2ddc2825 = var54;
            var46.k92bfedb4c502d3cd = var65;
            var46.k4c19e059461b2d1c = var41;
            var46.kcd9864a653fb5868 = var43;
            var46.kd0907850e23720f8 = var44;
            var46.kdabeb020bdf32d13 = var51;
            var46.k5fa428020c8b0548 = var32;
            var46.k5a8b91b98410c5a4 = var52;
            var46.kcfd45c283a4606e9 = var34;
            return var46;
         }
      } else {
         return null;
      }
   }

   private static int k25b4e108d144c38d(int var0, int var1, int var2, LongPredicate var3) {
      int var4 = var2 + 1;
      int var5 = 0;
      int var6 = 0;
      int var7 = 0;
      int var8 = 0;

      for (int var9 = -var2; var9 <= var2; var9++) {
         if (var3.test(ke32a74289693cffe(var0 + var9, var1 - var4)) || var3.test(ke32a74289693cffe(var0 + var9, var1 - var4 - 1))) {
            var5++;
         }

         if (var3.test(ke32a74289693cffe(var0 + var9, var1 + var4)) || var3.test(ke32a74289693cffe(var0 + var9, var1 + var4 + 1))) {
            var6++;
         }

         if (var3.test(ke32a74289693cffe(var0 - var4, var1 + var9)) || var3.test(ke32a74289693cffe(var0 - var4 - 1, var1 + var9))) {
            var7++;
         }

         if (var3.test(ke32a74289693cffe(var0 + var4, var1 + var9)) || var3.test(ke32a74289693cffe(var0 + var4 + 1, var1 + var9))) {
            var8++;
         }
      }

      int var11 = Math.max(2, var2);
      int var10 = 0;
      if (var5 >= var11) {
         var10++;
      }

      if (var6 >= var11) {
         var10++;
      }

      if (var7 >= var11) {
         var10++;
      }

      if (var8 >= var11) {
         var10++;
      }

      return var10;
   }

   private static ClusterFitter.FitStateA k25b4e108d144c38d(int[] var0, int[] var1, int var2, int var3, int var4, int var5, int var6, boolean var7) {
      double[] var8 = new double[var2];

      for (int var9 = 0; var9 < var2; var9++) {
         var8[var9] = var9;
      }

      int var30 = var4 - var3 + 1;
      int var10 = var6 - var5 + 1;
      double[] var11 = new double[var30 * var10];
      double var12 = -2.0;
      int var14 = 0;
      int var15 = 0;
      double[] var16 = new double[var2];

      for (int var17 = var5; var17 <= var6; var17++) {
         if (Thread.currentThread().isInterrupted()) {
            return null;
         }

         for (int var18 = var3; var18 <= var4; var18++) {
            for (int var19 = 0; var19 < var2; var19++) {
               int var20 = var0[var19] - var18;
               int var21 = var1[var19] - var17;
               var16[var19] = var7 ? (double)var20 * var20 + (double)var21 * var21 : Math.max(Math.abs(var20), Math.abs(var21));
            }

            double var33 = ke6deea22ac6e338b(var8, ke6deea22ac6e338b(var16));
            var11[var18 - var3 + (var17 - var5) * var30] = var33;
            if (var33 > var12) {
               var12 = var33;
               var14 = var18;
               var15 = var17;
            }
         }
      }

      ClusterFitter.FitStateA var31 = new ClusterFitter.FitStateA();
      double var32 = 0.0;
      double var34 = 0.0;
      double var22 = 0.0;
      var31.kdabeb020bdf32d13 = var31.k5a8b91b98410c5a4 = Integer.MAX_VALUE;
      var31.k5fa428020c8b0548 = var31.kcfd45c283a4606e9 = Integer.MIN_VALUE;

      for (int var24 = var5; var24 <= var6; var24++) {
         for (int var25 = var3; var25 <= var4; var25++) {
            double var26 = var11[var25 - var3 + (var24 - var5) * var30];
            if (!(var26 < var12 - 0.02)) {
               double var28 = 1.0 + (var26 - (var12 - 0.02)) * 25.0;
               var22 += var28;
               var32 += var25 * var28;
               var34 += var24 * var28;
               var31.k133adabf2ddc2825 = Math.max(var31.k133adabf2ddc2825, Math.max(Math.abs(var25 - var14), Math.abs(var24 - var15)));
               var31.kdabeb020bdf32d13 = Math.min(var31.kdabeb020bdf32d13, var25);
               var31.k5fa428020c8b0548 = Math.max(var31.k5fa428020c8b0548, var25);
               var31.k5a8b91b98410c5a4 = Math.min(var31.k5a8b91b98410c5a4, var24);
               var31.kcfd45c283a4606e9 = Math.max(var31.kcfd45c283a4606e9, var24);
            }
         }
      }

      var31.k6da31f8d80745987 = var22 > 0.0 ? (int)Math.round(var32 / var22) : var14;
      var31.kbe51c68058f207ab = var22 > 0.0 ? (int)Math.round(var34 / var22) : var15;
      var31.k3e47e4f1280cd5dd = var12;
      var31.kb8490a64bed9dc5c = var14 == var3 || var14 == var4 || var15 == var5 || var15 == var6;
      return var31;
   }

   static ClusterFitter.FitStateC k25b4e108d144c38d(int var0, int var1, int var2, int var3, LongPredicate var4) {
      return k25b4e108d144c38d(var0, var1, var2, var3, 6, var4);
   }

   static ClusterFitter.FitStateC k25b4e108d144c38d(int var0, int var1, int var2, int var3, int var4, LongPredicate var5) {
      int var6 = Math.clamp((long)var4, 3, 12);
      int var7 = var6 + 1;
      int[][] var8 = new int[][]{
         {var0, var1 - var7},
         {var0 + var7, var1 - var7},
         {var0 + var7, var1},
         {var0 + var7, var1 + var7},
         {var0, var1 + var7},
         {var0 - var7, var1 + var7},
         {var0 - var7, var1},
         {var0 - var7, var1 - var7}
      };
      ClusterFitter.FitStateC var9 = null;
      double var10 = -1.0;
      int var12 = Math.max(2, var6 - 1);

      for (int[] var16 : var8) {
         int var17 = var16[0];
         int var18 = var16[1];
         int var19 = 0;

         for (int var20 = -var12; var20 <= var12; var20++) {
            for (int var21 = -var12; var21 <= var12; var21++) {
               if (!var5.test(ke32a74289693cffe(var17 + var20, var18 + var21))) {
                  var19++;
               }
            }
         }

         if (var19 >= 3) {
            int var40 = Math.max(Math.abs(var17 - var2), Math.abs(var18 - var3));
            if (var40 > 1) {
               double var42 = var19 / (1.0 + var40 / 6.0);
               if (var42 > var10) {
                  var10 = var42;
                  var9 = new ClusterFitter.FitStateC(var17, var18, var19, var19);
               }
            }
         }
      }

      if (var9 != null) {
         return var9;
      } else {
         byte var31 = 21;
         int[][] var32 = new int[var31 + 1][var31 + 1];

         for (int var33 = 0; var33 < var31; var33++) {
            for (int var35 = 0; var35 < var31; var35++) {
               int var37 = var5.test(ke32a74289693cffe(var0 - 10 + var33, var1 - 10 + var35)) ? 0 : 1;
               var32[var33 + 1][var35 + 1] = var32[var33][var35 + 1] + var32[var33 + 1][var35] - var32[var33][var35] + var37;
            }
         }

         int var34 = var32[var31][var31];
         if (var34 < 4) {
            return null;
         } else {
            ClusterFitter.FitStateC var36 = null;
            double var38 = -1.0;

            for (int var39 = 0; var39 < var31; var39++) {
               for (int var41 = 0; var41 < var31; var41++) {
                  int var43 = Math.max(0, var39 - var12);
                  int var22 = Math.min(var31, var39 + var12 + 1);
                  int var23 = Math.max(0, var41 - var12);
                  int var24 = Math.min(var31, var41 + var12 + 1);
                  int var25 = var32[var22][var24] - var32[var43][var24] - var32[var22][var23] + var32[var43][var23];
                  if (var25 != 0) {
                     int var26 = var0 - 10 + var39;
                     int var27 = var1 - 10 + var41;
                     int var28 = Math.max(Math.abs(var26 - var2), Math.abs(var27 - var3));
                     if (var28 > 1) {
                        double var29 = var25 / (1.0 + var28 / 8.0);
                        if (var29 > var38) {
                           var38 = var29;
                           var36 = new ClusterFitter.FitStateC(var26, var27, var25, var34);
                        }
                     }
                  }
               }
            }

            return var36;
         }
      }
   }

   static int k669676139b96f42a(int var0, int var1, int var2, int var3, LongPredicate var4) {
      return k669676139b96f42a(var0, var1, var2, var3, 6, var4);
   }

   static int k669676139b96f42a(int var0, int var1, int var2, int var3, int var4, LongPredicate var5) {
      int var6 = Math.max(2, Math.clamp((long)var4, 3, 12) - 1);
      int var7 = 0;

      for (int var8 = Math.max(var0 - 10, var2 - var6); var8 <= Math.min(var0 + 10, var2 + var6); var8++) {
         for (int var9 = Math.max(var1 - 10, var3 - var6); var9 <= Math.min(var1 + 10, var3 + var6); var9++) {
            if (!var5.test(ke32a74289693cffe(var8, var9))) {
               var7++;
            }
         }
      }

      return var7;
   }

   private static double[] ke6deea22ac6e338b(double[] var0) {
      int var1 = var0.length;
      Integer[] var2 = new Integer[var1];

      for (int var3 = 0; var3 < var1; var3++) {
         var2[var3] = var3;
      }

      Arrays.sort(var2, (var1x, var2x) -> Double.compare(var0[var1x], var0[var2x]));
      double[] var9 = new double[var1];
      int var4 = 0;

      while (var4 < var1) {
         int var5 = var4;

         while (var5 + 1 < var1 && var0[var2[var5 + 1]] == var0[var2[var4]]) {
            var5++;
         }

         double var6 = (var4 + var5) / 2.0;

         for (int var8 = var4; var8 <= var5; var8++) {
            var9[var2[var8]] = var6;
         }

         var4 = var5 + 1;
      }

      return var9;
   }

   private static double ke6deea22ac6e338b(double[] var0, double[] var1) {
      int var2 = var0.length;
      double var3 = 0.0;
      double var5 = 0.0;

      for (int var7 = 0; var7 < var2; var7++) {
         var3 += var0[var7];
         var5 += var1[var7];
      }

      var3 /= var2;
      var5 /= var2;
      double var20 = 0.0;
      double var9 = 0.0;
      double var11 = 0.0;

      for (int var13 = 0; var13 < var2; var13++) {
         double var14 = var0[var13] - var3;
         double var16 = var1[var13] - var5;
         var20 += var14 * var16;
         var9 += var14 * var14;
         var11 += var16 * var16;
      }

      return var9 != 0.0 && var11 != 0.0 ? var20 / Math.sqrt(var9 * var11) : 0.0;
   }

   static final class Fit {
      int k3b54004643430f7f;
      int kd48162d0a621b179;
      int kf315431d2ef41543;
      int kc6996b23c4c33959;
      double kf3399f6c4361a740;
      int k0b5de665b3ff35fd = -1;
      boolean kcf644de9a017ae5c;
      int k96a35282543b2b53;
      int k4c19e059461b2d1c;
      boolean kcd9864a653fb5868;
      boolean k30d348ddd76d68e1;
      int k7711452be5ac920b;
      int k440052d650f9e3e5;
      int k984879329fe7c76c;
      int k110b13c3a3a2275b;

      int k7c5de6076626c1d0() {
         if (this.kcd9864a653fb5868) {
            return 100;
         } else if (this.k96a35282543b2b53 >= 5 && this.k0b5de665b3ff35fd >= 0) {
            double var1 = Math.clamp((this.k96a35282543b2b53 - 5) / 4.0, 0.0, 1.0);
            double var3 = Math.clamp((6.0 - this.k0b5de665b3ff35fd) / 5.0, 0.0, 1.0);
            double var5 = Math.clamp((this.kf3399f6c4361a740 - 0.55) / 0.3, 0.0, 1.0);
            double var7 = this.k4c19e059461b2d1c * 0.08;
            double var9 = Math.clamp(0.55 * var3 + 0.45 * var5 + var7, 0.0, 1.0);
            double var11 = 30.0 + 69.0 * (0.45 * var1 + 0.55 * var9 * Math.min(1.0, 0.35 + var1));
            if (this.kcf644de9a017ae5c && this.k4c19e059461b2d1c < 3) {
               var11 = Math.min(var11, 88.0);
            }

            return (int)Math.min(99L, Math.round(var11));
         } else {
            return (int)Math.round(Math.min(this.k96a35282543b2b53, 5) * 30.0 / 5.0);
         }
      }

      String ke3eba4b839985b28() {
         if (this.kcd9864a653fb5868) {
            return null;
         } else if (this.k96a35282543b2b53 < 6) {
            return "more signal";
         } else if (this.k0b5de665b3ff35fd < 0) {
            return "a tighter signal";
         } else if (this.kcf644de9a017ae5c) {
            return "perimeter sweep (" + this.k4c19e059461b2d1c + "/4 sides)";
         } else {
            return this.k0b5de665b3ff35fd > 1 ? "one spot to stand out" : "a clearer signal";
         }
      }
   }

   private static final class FitStateA {
      int k6da31f8d80745987;
      int kbe51c68058f207ab;
      int k133adabf2ddc2825;
      int kdabeb020bdf32d13;
      int k5fa428020c8b0548;
      int k5a8b91b98410c5a4;
      int kcfd45c283a4606e9;
      double k3e47e4f1280cd5dd;
      boolean kb8490a64bed9dc5c;
   }

   private static final class FitStateB {
      int k6da31f8d80745987;
      int kbe51c68058f207ab;
      int k133adabf2ddc2825;
      double k92bfedb4c502d3cd;
      int k4c19e059461b2d1c;
      boolean kcd9864a653fb5868;
      double kd0907850e23720f8;
      int kdabeb020bdf32d13;
      int k5fa428020c8b0548;
      int k5a8b91b98410c5a4;
      int kcfd45c283a4606e9;
   }

   record FitStateC(int kcba0812b262e9738, int k5edbc72f1e80ac4e, int kd317d86b2ec3d2a2, int kaf10317792fc4841) {
      public int k3e3902b5fd1e41ef() {
         return this.kcba0812b262e9738;
      }

      public int kd40ed5596e635256() {
         return this.k5edbc72f1e80ac4e;
      }

      public int k659c6858ed4fce57() {
         return this.kd317d86b2ec3d2a2;
      }

      public int k2a0860d6fb597815() {
         return this.kaf10317792fc4841;
      }
   }
}
