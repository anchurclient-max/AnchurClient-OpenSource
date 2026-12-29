package dev.anchur.client.playerbypass.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public final class PinpointSolver {
   private static final int k2ad4788bba20830d = 8192;
   private static final int k1c90eaa2f2c414c5 = 1024;
   private static final int ka08cdbbc99283fc2 = 65536;
   private static final ThreadPoolExecutor kc3bd61b94b823c79 = new ThreadPoolExecutor(1, 1, 30L, TimeUnit.SECONDS, new ArrayBlockingQueue<>(1), var0 -> {
      Thread var1 = new Thread(var0, "Anchur Player Finder");
      var1.setDaemon(true);
      var1.setPriority(1);
      return var1;
   }, (var0, var1) -> {
      Runnable var2 = var1.getQueue().poll();
      if (var2 instanceof Future var3) {
         var3.cancel(false);
      }

      if (!var1.isShutdown()) {
         var1.execute(var0);
      } else if (var0 instanceof Future var4) {
         var4.cancel(false);
      }
   });
   private final LinkedHashMap<Integer, PinpointSolver.Observation> kdf1794db48b3ed6d = new LinkedHashMap<>();
   private final LinkedHashSet<Long> k0a05e2d37ed8a00f = new LinkedHashSet<>();
   private final LinkedHashSet<Long> kc9caafc02543ca01 = new LinkedHashSet<>();
   private List<PinpointSolver.SolverArea> kf46032954c61317b = List.of();
   private int ke2f41c0cd80876af;
   private int kaa771ac797bef45d = Integer.MIN_VALUE;
   private int kc7446dc8bf56076e = Integer.MIN_VALUE;
   private boolean k9daa862933953843;
   private long k377b94c4b7e00844;
   private long k9fb3144602a1477b;
   private long k2c8cf7371c967615;
   private long k142e657cfd799faf = Long.MIN_VALUE;
   private long k0ddada2d9414cf71 = Long.MIN_VALUE;
   private Future<PinpointSolver.SolveJob> k1c9e2724c63b5411;
   private PinpointSolver.SolverSnapshot k79694fd5fc036c76;
   private ClusterFitter.FitStateC k26947707717161bd;
   private long k78e8706c23ab1255;
   private PinpointSolver.SolverStatus k3af912261d9f4429;
   private int k6fe1e5936e656360 = 6;
   private long kb0f5714df6d467e5 = 35000L;
   private int k52313282da642908 = -1;
   private long k3f005af05adb017d = Long.MIN_VALUE;
   private int k8ef611a92436de25 = 0;
   private boolean k88f5acf96f55b02d = false;
   private long k37a958753c620fc6 = 0L;

   public void kc4b0e6f0d3b3168a(int var1, double var2) {
      this.k6fe1e5936e656360 = Math.clamp((long)var1, 3, 12);
      double var4 = Double.isFinite(var2) && var2 > 0.0 ? var2 : 3500.0;
      this.kb0f5714df6d467e5 = Math.clamp(Math.round(var4 * 22.0), 15000L, 350000L);
   }

   public void reset() {
      this.k377b94c4b7e00844++;
      if (this.k1c9e2724c63b5411 != null) {
         this.k1c9e2724c63b5411.cancel(true);
      }

      this.k1c9e2724c63b5411 = null;
      this.kdf1794db48b3ed6d.clear();
      this.k0a05e2d37ed8a00f.clear();
      this.kc9caafc02543ca01.clear();
      this.kf46032954c61317b = List.of();
      this.k9daa862933953843 = false;
      this.k79694fd5fc036c76 = null;
      this.k26947707717161bd = null;
      this.k3af912261d9f4429 = null;
      this.k9fb3144602a1477b++;
      this.k2c8cf7371c967615 = 0L;
      this.k142e657cfd799faf = this.k0ddada2d9414cf71 = Long.MIN_VALUE;
      this.kaa771ac797bef45d = this.kc7446dc8bf56076e = Integer.MIN_VALUE;
      this.k52313282da642908 = -1;
      this.k3f005af05adb017d = Long.MIN_VALUE;
      this.k8ef611a92436de25 = 0;
      this.k88f5acf96f55b02d = false;
      this.k37a958753c620fc6 = 0L;
   }

   public List<int[]> k8cb41611afb24760() {
      ArrayList var1 = new ArrayList(this.kc9caafc02543ca01.size());

      for (long var3 : this.kc9caafc02543ca01) {
         var1.add(new int[]{(int)var3, (int)(var3 >> 32)});
      }

      return var1;
   }

   public void k25b4e108d144c38d(PinpointSolver.Observation var1) {
      if (var1 != null
         && var1.kd5bf7a05c002a0d1 > 0
         && Math.abs((long)var1.k2852b888ab872669) <= 1875000L
         && Math.abs((long)var1.kb6d75e522a5586bb) <= 1875000L
         && !this.kdf1794db48b3ed6d.containsKey(var1.kd5bf7a05c002a0d1)) {
         if (this.kdf1794db48b3ed6d.size() == 8192) {
            this.kdf1794db48b3ed6d.remove(this.kdf1794db48b3ed6d.keySet().iterator().next());
         }

         this.kdf1794db48b3ed6d.put(var1.kd5bf7a05c002a0d1, var1);
         this.k9fb3144602a1477b++;
      }
   }

   public void k1a7cc36da2e353f4() {
      if (!this.kf46032954c61317b.isEmpty()) {
         int var1 = 0;

         for (int var2 = 0; var2 < this.kf46032954c61317b.size(); var2++) {
            if (this.kf46032954c61317b.get(var2).kb736d5cd02783778 == this.ke2f41c0cd80876af) {
               var1 = var2 + 1;
               break;
            }
         }

         this.kbd9f84f48a1de44c(this.kf46032954c61317b.get(var1 % this.kf46032954c61317b.size()).kb736d5cd02783778);
      }
   }

   private void kbd9f84f48a1de44c(int var1) {
      if (!this.k9daa862933953843 || this.ke2f41c0cd80876af != var1) {
         this.k377b94c4b7e00844++;
         if (this.k1c9e2724c63b5411 != null) {
            this.k1c9e2724c63b5411.cancel(true);
         }

         this.k1c9e2724c63b5411 = null;
         this.ke2f41c0cd80876af = var1;
         this.k9daa862933953843 = true;
         this.k79694fd5fc036c76 = null;
         this.k26947707717161bd = null;
         this.k3af912261d9f4429 = null;
         this.k2c8cf7371c967615 = 0L;
         this.k142e657cfd799faf = this.k0ddada2d9414cf71 = Long.MIN_VALUE;
         this.k52313282da642908 = -1;
         this.k3f005af05adb017d = Long.MIN_VALUE;
         this.k8ef611a92436de25 = 0;
         this.k88f5acf96f55b02d = false;
         this.k37a958753c620fc6 = 0L;
      }
   }

   public PinpointSolver.SolverStatus k5bcd181253fb76e3() {
      return this.k3af912261d9f4429;
   }

   public int ke9e62d1fa08c2cd2() {
      return this.kdf1794db48b3ed6d.size();
   }

   public int ke0625d8c9c617a20() {
      return this.k0a05e2d37ed8a00f.size();
   }

   public boolean k87a4b1ab1208c2cd() {
      return this.k1c9e2724c63b5411 != null && !this.k1c9e2724c63b5411.isDone();
   }

   private static int kc55f795266caebff(double var0) {
      return (int)Math.floor(var0 / 16.0);
   }

   private static long kcb5e7d9d0dcb002c(int var0, int var1) {
      return var0 & 4294967295L | (long)var1 << 32;
   }

   public PinpointSolver.SolverStatus k25b4e108d144c38d(long var1, double var3, double var5, float var7, List<PinpointSolver.SolverArea> var8) {
      if (Double.isFinite(var3) && Double.isFinite(var5) && !(Math.abs(var3) > 3.0E7) && !(Math.abs(var5) > 3.0E7)) {
         int var9 = kc55f795266caebff(var3);
         int var10 = kc55f795266caebff(var5);
         int var11 = Math.max(2, this.k6fe1e5936e656360 - 1);
         if (var9 != this.kaa771ac797bef45d || var10 != this.kc7446dc8bf56076e) {
            for (int var12 = -var11; var12 <= var11; var12++) {
               for (int var13 = -var11; var13 <= var11; var13++) {
                  this.k0a05e2d37ed8a00f.add(kcb5e7d9d0dcb002c(var9 + var12, var10 + var13));
               }
            }

            while (this.k0a05e2d37ed8a00f.size() > 65536) {
               this.k0a05e2d37ed8a00f.remove(this.k0a05e2d37ed8a00f.iterator().next());
            }

            this.kaa771ac797bef45d = var9;
            this.kc7446dc8bf56076e = var10;
         }

         this.kf46032954c61317b = var8.stream()
            .filter(
               var0 -> var0 != null && Double.isFinite(var0.ka97a5cfd5aaa6352) && Double.isFinite(var0.kc108d07609045e29) && !var0.k93e83a4cb0280fa1.isEmpty()
            )
            .limit(32L)
            .toList();
         if (this.kf46032954c61317b.isEmpty()) {
            if (this.k9daa862933953843) {
               this.k377b94c4b7e00844++;
               if (this.k1c9e2724c63b5411 != null) {
                  this.k1c9e2724c63b5411.cancel(true);
               }

               this.k1c9e2724c63b5411 = null;
            }

            this.k9daa862933953843 = false;
            this.k79694fd5fc036c76 = null;
            this.k26947707717161bd = null;
            this.k3af912261d9f4429 = null;
            return null;
         } else {
            PinpointSolver.SolverArea var39 = this.k9daa862933953843
               ? this.kf46032954c61317b.stream().filter(var1x -> var1x.kb736d5cd02783778 == this.ke2f41c0cd80876af).findFirst().orElse(null)
               : null;
            if (var39 == null) {
               var39 = this.kf46032954c61317b
                  .stream()
                  .min(Comparator.comparingDouble(var4 -> Math.hypot(var4.ka97a5cfd5aaa6352 - var3, var4.kc108d07609045e29 - var5)))
                  .orElseThrow();
               this.kbd9f84f48a1de44c(var39.kb736d5cd02783778);
            }

            long var40 = ((this.k9fb3144602a1477b * 31L + var39.kb736d5cd02783778) * 31L + this.k0a05e2d37ed8a00f.size() / 4) * 31L + this.k6fe1e5936e656360;

            for (PinpointSolver.Observation var16 : var39.k93e83a4cb0280fa1) {
               var40 = var40 * 31L + var16.kd5bf7a05c002a0d1;
            }

            if (this.k1c9e2724c63b5411 != null && this.k1c9e2724c63b5411.isDone()) {
               try {
                  PinpointSolver.SolveJob var41 = this.k1c9e2724c63b5411.get();
                  if (var41.kacd87d086cce8c40 == this.k377b94c4b7e00844 && var41.k1062f8ab1b555c67 == this.ke2f41c0cd80876af) {
                     this.k79694fd5fc036c76 = var41.k1849b5eadb37eacd;
                     this.k0ddada2d9414cf71 = var41.ka412fe38d2644b3e;
                  }
               } catch (CancellationException | ExecutionException var37) {
                  this.k142e657cfd799faf = Long.MIN_VALUE;
               } catch (InterruptedException var38) {
                  Thread.currentThread().interrupt();
               }

               this.k1c9e2724c63b5411 = null;
            }

            if (this.k1c9e2724c63b5411 == null && var40 != this.k0ddada2d9414cf71 && var40 != this.k142e657cfd799faf && var1 - this.k2c8cf7371c967615 >= 300L) {
               long var42 = this.k377b94c4b7e00844;
               long var17 = var40;
               int var19 = this.ke2f41c0cd80876af;
               int var20 = this.k6fe1e5936e656360;
               long var21 = this.kb0f5714df6d467e5;
               Set<Long> var23 = Set.copyOf(this.k0a05e2d37ed8a00f);
               List<PinpointSolver.Observation> var24 = this.k25b4e108d144c38d(var39, var21);
               long var25 = var39.k85168432a5736ca5;

               for (PinpointSolver.Observation var28 : var24) {
                  var25 = Math.max(var25, var28.kde28e02d18c4d4e4);
               }
               long maxObservedTimestamp = var25;

               this.k2c8cf7371c967615 = var1;
               this.k142e657cfd799faf = var40;
               this.k1c9e2724c63b5411 = kc3bd61b94b823c79.submit(
                  () -> new PinpointSolver.SolveJob(var42, var19, var17, k25b4e108d144c38d(var24, maxObservedTimestamp, var20, var21, var23))
               );
            }

            boolean var43 = this.k79694fd5fc036c76 != null && this.k79694fd5fc036c76.ka0cb9bc3e4166bab && !this.k79694fd5fc036c76.ka8d68a02fd82e504;
            if (var43) {
               this.kc9caafc02543ca01.add(kcb5e7d9d0dcb002c(this.k79694fd5fc036c76.k3331b3f5afc88956, this.k79694fd5fc036c76.k6d1c4d21812376a9));
               if (this.k52313282da642908 < 0) {
                  this.k52313282da642908 = var39.k93e83a4cb0280fa1.size();
                  this.k3f005af05adb017d = var39.k85168432a5736ca5;
                  this.k8ef611a92436de25 = this.k79694fd5fc036c76.k2098ddf833a19024;
                  this.k88f5acf96f55b02d = false;
               } else if (!this.k88f5acf96f55b02d) {
                  if (var39.k93e83a4cb0280fa1.size() > this.k52313282da642908 || var39.k85168432a5736ca5 > this.k3f005af05adb017d) {
                     this.k88f5acf96f55b02d = true;
                     this.k37a958753c620fc6 = var1;
                     this.k26947707717161bd = null;
                  }
               } else if (this.k79694fd5fc036c76.k2098ddf833a19024 >= this.k8ef611a92436de25 + 3
                  && var1 - this.k37a958753c620fc6 >= 5000L
                  && (var39.k93e83a4cb0280fa1.size() > this.k52313282da642908 || var39.k85168432a5736ca5 > this.k3f005af05adb017d)) {
                  this.k52313282da642908 = var39.k93e83a4cb0280fa1.size();
                  this.k3f005af05adb017d = var39.k85168432a5736ca5;
                  this.k8ef611a92436de25 = this.k79694fd5fc036c76.k2098ddf833a19024;
                  this.k88f5acf96f55b02d = false;
               }
            }

            boolean var44 = var43 && !this.k88f5acf96f55b02d;
            double var45 = var44
               ? this.k79694fd5fc036c76.k3331b3f5afc88956 * 16.0 + 8.0
               : (
                  this.k79694fd5fc036c76 != null && this.k79694fd5fc036c76.k2098ddf833a19024 >= 5
                     ? this.k79694fd5fc036c76.k42e43d53e1327f82 * 16.0 + 8.0
                     : var39.ka97a5cfd5aaa6352
               );
            double var46 = var44
               ? this.k79694fd5fc036c76.k6d1c4d21812376a9 * 16.0 + 8.0
               : (
                  this.k79694fd5fc036c76 != null && this.k79694fd5fc036c76.k2098ddf833a19024 >= 5
                     ? this.k79694fd5fc036c76.k20278e3e6ecb9426 * 16.0 + 8.0
                     : var39.kc108d07609045e29
               );
            int var47 = this.k79694fd5fc036c76 != null && this.k79694fd5fc036c76.k2098ddf833a19024 >= 5
               ? this.k79694fd5fc036c76.k42e43d53e1327f82
               : kc55f795266caebff(var39.ka97a5cfd5aaa6352);
            int var22 = this.k79694fd5fc036c76 != null && this.k79694fd5fc036c76.k2098ddf833a19024 >= 5
               ? this.k79694fd5fc036c76.k20278e3e6ecb9426
               : kc55f795266caebff(var39.kc108d07609045e29);
            double var48 = var44 ? Math.sqrt(2.0) * 24.0 : Math.clamp((Math.max(this.k6fe1e5936e656360, var39.k367883794a543495) + 2) * 16.0, 64.0, 224.0);
            if (!var44) {
               boolean var49 = this.k26947707717161bd != null
                  && Math.max(Math.abs(this.k26947707717161bd.k3e3902b5fd1e41ef() - var9), Math.abs(this.k26947707717161bd.kd40ed5596e635256() - var10)) <= 1;
               boolean var26 = this.k26947707717161bd != null
                  && ClusterFitter.k669676139b96f42a(
                        var47,
                        var22,
                        this.k26947707717161bd.k3e3902b5fd1e41ef(),
                        this.k26947707717161bd.kd40ed5596e635256(),
                        this.k6fe1e5936e656360,
                        this.k0a05e2d37ed8a00f::contains
                     )
                     < 2;
               if (this.k26947707717161bd == null || var49 || var26 || var1 - this.k78e8706c23ab1255 >= 16000L) {
                  this.k26947707717161bd = ClusterFitter.k25b4e108d144c38d(var47, var22, var9, var10, this.k6fe1e5936e656360, this.k0a05e2d37ed8a00f::contains);
                  this.k78e8706c23ab1255 = var1;
                  if (this.k26947707717161bd == null && this.k88f5acf96f55b02d) {
                     int var52 = this.k6fe1e5936e656360 + 3;

                     for (int var54 = -var52; var54 <= var52; var54++) {
                        for (int var29 = -var52; var29 <= var52; var29++) {
                           int var30 = var47 + var54;
                           int var31 = var22 + var29;
                           if (Math.max(Math.abs(var30 - var9), Math.abs(var31 - var10)) > 2) {
                              this.k0a05e2d37ed8a00f.remove(kcb5e7d9d0dcb002c(var30, var31));
                           }
                        }
                     }

                     this.k26947707717161bd = ClusterFitter.k25b4e108d144c38d(
                        var47, var22, var9, var10, this.k6fe1e5936e656360, this.k0a05e2d37ed8a00f::contains
                     );
                     this.k78e8706c23ab1255 = var1;
                  }

                  if (this.k26947707717161bd == null && this.k79694fd5fc036c76 != null && this.k79694fd5fc036c76.k234cd0133f14d3f2) {
                     this.k26947707717161bd = new ClusterFitter.FitStateC(
                        (this.k79694fd5fc036c76.k4ee11d9df9d861bf + this.k79694fd5fc036c76.kba46072d25b479e4) / 2,
                        (this.k79694fd5fc036c76.k6ee6a7edfbd6f52a + this.k79694fd5fc036c76.k7b960c33db0bb920) / 2,
                        0,
                        0
                     );
                  }
               }
            } else {
               this.k26947707717161bd = null;
            }

            int var50 = this.k6fe1e5936e656360 + 3;
            int var51 = (var50 * 2 + 1) * (var50 * 2 + 1);
            int var53 = 0;

            for (int var55 = -var50; var55 <= var50; var55++) {
               for (int var57 = -var50; var57 <= var50; var57++) {
                  if (!this.k0a05e2d37ed8a00f.contains(kcb5e7d9d0dcb002c(var47 + var55, var22 + var57))) {
                     var53++;
                  }
               }
            }

            double var56 = 1.0 - Math.clamp((double)var53 / var51, 0.0, 1.0);
            int var58 = this.k79694fd5fc036c76 == null
               ? (int)var39.k93e83a4cb0280fa1.stream().map(var0 -> kcb5e7d9d0dcb002c(var0.k2852b888ab872669, var0.kb6d75e522a5586bb)).distinct().count()
               : this.k79694fd5fc036c76.k2098ddf833a19024;
            int var59 = this.k79694fd5fc036c76 == null ? Math.min(29, var58 * 6) : this.k79694fd5fc036c76.k4e348b054fd55a44;
            int var32 = this.k6fe1e5936e656360 <= 4 ? 5 : 6;
            String var33 = var44
               ? "Narrowed to 3×3 chunks"
               : (
                  this.k79694fd5fc036c76 != null && this.k79694fd5fc036c76.ka8d68a02fd82e504
                     ? "Sample limit · keep investigating"
                     : (
                        var58 < var32
                           ? "Need more distinct chunks (" + var58 + "/" + var32 + ")"
                           : (
                              this.k79694fd5fc036c76 != null && this.k79694fd5fc036c76.k84f0994152c1fe71
                                 ? (
                                    this.k79694fd5fc036c76.kaadd70aed93956db != null
                                       ? "Need " + this.k79694fd5fc036c76.kaadd70aed93956db
                                       : "Sweep outer perimeter"
                                 )
                                 : "Refining the search area"
                           )
                     )
               );
            long var34 = this.k79694fd5fc036c76 == null ? var39.k85168432a5736ca5 : this.k79694fd5fc036c76.ka5354296122c6291;
            String var36 = var44
               ? "Search the highlighted 3×3 region · Y unknown"
               : (
                  this.k26947707717161bd != null
                     ? "Follow the arrow to bound the area"
                     : (var1 - var34 > 15000L ? "No fresh signals · fly lower / check edges" : "Perimeter covered · checking interior")
               );
            this.k3af912261d9f4429 = new PinpointSolver.SolverStatus(
               var39.k173002cba5ac6522,
               var45,
               var46,
               var48,
               this.k26947707717161bd == null ? var45 : this.k26947707717161bd.k3e3902b5fd1e41ef() * 16.0 + 8.0,
               this.k26947707717161bd == null ? var46 : this.k26947707717161bd.kd40ed5596e635256() * 16.0 + 8.0,
               this.k26947707717161bd != null,
               var3,
               var5,
               var7,
               var59,
               var58,
               this.k79694fd5fc036c76 == null ? Double.NaN : this.k79694fd5fc036c76.k1ac5718e815700f1,
               var44,
               this.k79694fd5fc036c76 != null && this.k79694fd5fc036c76.k234cd0133f14d3f2,
               var56,
               var33,
               var36,
               var34,
               this.k87a4b1ab1208c2cd()
            );
            return this.k3af912261d9f4429;
         }
      } else {
         this.k3af912261d9f4429 = null;
         return null;
      }
   }

   public List<PinpointSolver.Observation> marks(PinpointSolver.SolverArea var1) {
      return this.k25b4e108d144c38d(var1, this.kb0f5714df6d467e5);
   }

   private List<PinpointSolver.Observation> k25b4e108d144c38d(PinpointSolver.SolverArea var1, long var2) {
      LinkedHashMap<Integer, PinpointSolver.Observation> var4 = new LinkedHashMap<>();

      for (PinpointSolver.Observation var6 : var1.k93e83a4cb0280fa1) {
         var4.putIfAbsent(var6.kd5bf7a05c002a0d1, var6);
      }

      int[] var14 = var4.keySet().stream().mapToInt(Integer::intValue).sorted().toArray();
      int var15 = kc55f795266caebff(var1.ka97a5cfd5aaa6352);
      int var7 = kc55f795266caebff(var1.kc108d07609045e29);
      int var8 = Math.max(14, this.k6fe1e5936e656360 * 3);
      long var9 = Math.max(10000L, var2 / 2L);

      for (PinpointSolver.Observation var12 : this.kdf1794db48b3ed6d.values()) {
         if (!var4.containsKey(var12.kd5bf7a05c002a0d1)
            && Math.max(Math.abs(var12.k2852b888ab872669 - var15), Math.abs(var12.kb6d75e522a5586bb - var7)) <= var8) {
            int var13 = Arrays.binarySearch(var14, var12.kd5bf7a05c002a0d1);
            if (var13 < 0) {
               var13 = -var13 - 1;
               if (var13 < var14.length && (long)var14[var13] - var12.kd5bf7a05c002a0d1 < var9
                  || var13 > 0 && (long)var12.kd5bf7a05c002a0d1 - var14[var13 - 1] < var9) {
                  var4.put(var12.kd5bf7a05c002a0d1, var12);
               }
            }
         }
      }

      return List.copyOf(var4.values());
   }

   public static PinpointSolver.SolverSnapshot k25b4e108d144c38d(List<PinpointSolver.Observation> var0, long var1) {
      return k25b4e108d144c38d(var0, var1, 6, 35000L, Set.of());
   }

   public static PinpointSolver.SolverSnapshot k25b4e108d144c38d(List<PinpointSolver.Observation> var0, long var1, int var3, long var4, Set<Long> var6) {
      boolean var7 = var0.size() > 1024;
      List<PinpointSolver.Observation> var8 = var0;
      if (var7) {
         ArrayList<PinpointSolver.Observation> var9 = new ArrayList<>(1024);

         for (int var10 = 0; var10 < 1024; var10++) {
            var9.add(var0.get((int)((long)var10 * var0.size() / 1024L)));
         }

         var8 = var9;
      }

      int var15 = var8.size();
      int[] var16 = new int[var15];
      int[] var11 = new int[var15];
      int[] var12 = new int[var15];

      for (int var13 = 0; var13 < var15; var13++) {
         PinpointSolver.Observation var14 = var8.get(var13);
         var16[var13] = var14.kd5bf7a05c002a0d1;
         var11[var13] = var14.k2852b888ab872669;
         var12[var13] = var14.kb6d75e522a5586bb;
      }

      ClusterFitter.Fit var17 = ClusterFitter.k25b4e108d144c38d(var16, var11, var12, var15, var3, var4, var6 != null ? var6::contains : var0x -> false);
      return var17 == null
         ? null
         : new PinpointSolver.SolverSnapshot(
            var17.k3b54004643430f7f,
            var17.kd48162d0a621b179,
            var17.kf315431d2ef41543,
            var17.kc6996b23c4c33959,
            var17.kf3399f6c4361a740,
            var17.k0b5de665b3ff35fd,
            var17.kcf644de9a017ae5c,
            var17.k96a35282543b2b53,
            var17.kcd9864a653fb5868 && !var7,
            var17.k30d348ddd76d68e1,
            var17.k7711452be5ac920b,
            var17.k440052d650f9e3e5,
            var17.k984879329fe7c76c,
            var17.k110b13c3a3a2275b,
            var7 ? Math.min(85, var17.k7c5de6076626c1d0()) : var17.k7c5de6076626c1d0(),
            var17.ke3eba4b839985b28(),
            var7,
            var1
         );
   }

   public String k298f17fed0a84bc4() {
      StringBuilder var1 = new StringBuilder("\nEntity-age pinpoint\nObservations: ")
         .append(this.kdf1794db48b3ed6d.size())
         .append("; visited chunks: ")
         .append(this.k0a05e2d37ed8a00f.size())
         .append("; computing: ")
         .append(this.k87a4b1ab1208c2cd())
         .append('\n');
      if (this.k3af912261d9f4429 != null) {
         var1.append(
            String.format(
               Locale.ROOT,
               "Find %d X/Z %.1f, %.1f; progress %d%% (heuristic); %d chunks; rank %.3f; narrowed %s; evidence %d; Y unknown\n",
               this.k3af912261d9f4429.k956a03abab9989fc,
               this.k3af912261d9f4429.kfda56565a1960b82,
               this.k3af912261d9f4429.ka1ec6201984757d7,
               this.k3af912261d9f4429.k854d98321d63f5ba,
               this.k3af912261d9f4429.kdb9055f9d4ad2917,
               this.k3af912261d9f4429.k37de8ec28a0c06d0,
               this.k3af912261d9f4429.k115caf4fe0b0a8a6,
               this.k3af912261d9f4429.kadbdb939227abb9d
            )
         );
      }

      return var1.append("Pinpoint labels describe an estimated 3×3-chunk region, not an exact player block or a measured probability.\n").toString();
   }

   public record Observation(int kd5bf7a05c002a0d1, int k2852b888ab872669, int kb6d75e522a5586bb, long kde28e02d18c4d4e4) {
      public int id() {
         return this.kd5bf7a05c002a0d1;
      }

      public int cx() {
         return this.k2852b888ab872669;
      }

      public int cz() {
         return this.kb6d75e522a5586bb;
      }

      public int k9ce1b31acbf097ce() {
         return this.kd5bf7a05c002a0d1;
      }

      public int kb05e9df0c98e29ca() {
         return this.k2852b888ab872669;
      }

      public int k51f4c742ba9154b9() {
         return this.kb6d75e522a5586bb;
      }

      public long kc8c743b5bbe6ae00() {
         return this.kde28e02d18c4d4e4;
      }
   }

   private record SolveJob(long kacd87d086cce8c40, int k1062f8ab1b555c67, long ka412fe38d2644b3e, PinpointSolver.SolverSnapshot k1849b5eadb37eacd) {
      public long k7cb06446f3003aaa() {
         return this.kacd87d086cce8c40;
      }

      public int k2af694b0e0c34a65() {
         return this.k1062f8ab1b555c67;
      }

      public long k5b5365091d3abc74() {
         return this.ka412fe38d2644b3e;
      }

      public PinpointSolver.SolverSnapshot k3d1e191a6d3a9561() {
         return this.k1849b5eadb37eacd;
      }
   }

   public record SolverArea(
      int kb736d5cd02783778,
      int k173002cba5ac6522,
      double ka97a5cfd5aaa6352,
      double kc108d07609045e29,
      int k367883794a543495,
      long k85168432a5736ca5,
      List<PinpointSolver.Observation> k93e83a4cb0280fa1
   ) {
      public SolverArea(
         int kb736d5cd02783778,
         int k173002cba5ac6522,
         double ka97a5cfd5aaa6352,
         double kc108d07609045e29,
         int k367883794a543495,
         long k85168432a5736ca5,
         List<PinpointSolver.Observation> k93e83a4cb0280fa1
      ) {
         k93e83a4cb0280fa1 = List.copyOf(k93e83a4cb0280fa1);
         this.kb736d5cd02783778 = kb736d5cd02783778;
         this.k173002cba5ac6522 = k173002cba5ac6522;
         this.ka97a5cfd5aaa6352 = ka97a5cfd5aaa6352;
         this.kc108d07609045e29 = kc108d07609045e29;
         this.k367883794a543495 = k367883794a543495;
         this.k85168432a5736ca5 = k85168432a5736ca5;
         this.k93e83a4cb0280fa1 = k93e83a4cb0280fa1;
      }

      public int number() {
         return this.k173002cba5ac6522;
      }

      public int k2af694b0e0c34a65() {
         return this.kb736d5cd02783778;
      }

      public int kbe816cb3ccd44858() {
         return this.k173002cba5ac6522;
      }

      public double kf7a3ff42fed72de1() {
         return this.ka97a5cfd5aaa6352;
      }

      public double k4ebb98bebf91585e() {
         return this.kc108d07609045e29;
      }

      public int k2bc8a092f646aa1a() {
         return this.k367883794a543495;
      }

      public long k8b0eb7f9ac6231f5() {
         return this.k85168432a5736ca5;
      }

      public List<PinpointSolver.Observation> kfa6b3239c79cd53e() {
         return this.k93e83a4cb0280fa1;
      }
   }

   public record SolverSnapshot(
      int k3331b3f5afc88956,
      int k6d1c4d21812376a9,
      int k42e43d53e1327f82,
      int k20278e3e6ecb9426,
      double k1ac5718e815700f1,
      int k6c533db7cf2aa74f,
      boolean k84f0994152c1fe71,
      int k2098ddf833a19024,
      boolean ka0cb9bc3e4166bab,
      boolean k234cd0133f14d3f2,
      int k4ee11d9df9d861bf,
      int k6ee6a7edfbd6f52a,
      int kba46072d25b479e4,
      int k7b960c33db0bb920,
      int k4e348b054fd55a44,
      String kaadd70aed93956db,
      boolean ka8d68a02fd82e504,
      long ka5354296122c6291
   ) {
      public int kb05e9df0c98e29ca() {
         return this.k3331b3f5afc88956;
      }

      public int k51f4c742ba9154b9() {
         return this.k6d1c4d21812376a9;
      }

      public int ke8bf354e162ffadc() {
         return this.k42e43d53e1327f82;
      }

      public int k664941c680ed9410() {
         return this.k20278e3e6ecb9426;
      }

      public double keeefcdc7ee6d5580() {
         return this.k1ac5718e815700f1;
      }

      public int k2bc8a092f646aa1a() {
         return this.k6c533db7cf2aa74f;
      }

      public boolean kdcd40638cbcb8dc7() {
         return this.k84f0994152c1fe71;
      }

      public int k435ed5391068b507() {
         return this.k2098ddf833a19024;
      }

      public boolean k8da28a46f421335b() {
         return this.ka0cb9bc3e4166bab;
      }

      public boolean kb9d9ed129a5d7859() {
         return this.k234cd0133f14d3f2;
      }

      public int k7c56d819267e7cab() {
         return this.k4ee11d9df9d861bf;
      }

      public int k1f89a999346072f1() {
         return this.k6ee6a7edfbd6f52a;
      }

      public int k17aaa957d9d954c3() {
         return this.kba46072d25b479e4;
      }

      public int k477beb5eab5a2b44() {
         return this.k7b960c33db0bb920;
      }

      public int k8cfb342063373abf() {
         return this.k4e348b054fd55a44;
      }

      public String ke2a9459bcef66c9b() {
         return this.kaadd70aed93956db;
      }

      public boolean k149b15b045b1f218() {
         return this.ka8d68a02fd82e504;
      }

      public long kc44f286034bc7368() {
         return this.ka5354296122c6291;
      }
   }

   public record SolverStatus(
      int k956a03abab9989fc,
      double kfda56565a1960b82,
      double ka1ec6201984757d7,
      double kbc0acfe033251f03,
      double k47df1de4512cd619,
      double k779a1cec954fc64c,
      boolean k2128cfa115a3da54,
      double k424d7d4adef1fe06,
      double k11c74ce70dd778ea,
      float k2c32e84b11dc2ccf,
      int k854d98321d63f5ba,
      int kdb9055f9d4ad2917,
      double k37de8ec28a0c06d0,
      boolean k115caf4fe0b0a8a6,
      boolean k18decfd0111285fd,
      double ke3738544009f6d07,
      String k24821c7063f60295,
      String k89a27df3c6163c45,
      long kadbdb939227abb9d,
      boolean ka90fb5f3cbe1d649
   ) {
      public int k796cd59dd468d311() {
         return this.k956a03abab9989fc;
      }

      public double k544b4f330da3fa5c() {
         return this.kfda56565a1960b82;
      }

      public double kb88b56a69418f0d7() {
         return this.ka1ec6201984757d7;
      }

      public double kb5b955d04c84915b() {
         return this.kbc0acfe033251f03;
      }

      public double k58ef1ee498a8ffcd() {
         return this.k47df1de4512cd619;
      }

      public double k73488f05cffbf831() {
         return this.k779a1cec954fc64c;
      }

      public boolean k594e041130851835() {
         return this.k2128cfa115a3da54;
      }

      public double ka0a8f9ca3724ffcb() {
         return this.k424d7d4adef1fe06;
      }

      public double ka69fd203db42d987() {
         return this.k11c74ce70dd778ea;
      }

      public float k37f523b74313d60d() {
         return this.k2c32e84b11dc2ccf;
      }

      public int k8cfb342063373abf() {
         return this.k854d98321d63f5ba;
      }

      public int k435ed5391068b507() {
         return this.kdb9055f9d4ad2917;
      }

      public double keeefcdc7ee6d5580() {
         return this.k37de8ec28a0c06d0;
      }

      public boolean k8da28a46f421335b() {
         return this.k115caf4fe0b0a8a6;
      }

      public boolean kb9d9ed129a5d7859() {
         return this.k18decfd0111285fd;
      }

      public double ka58128f5a2ff9425() {
         return this.ke3738544009f6d07;
      }

      public String k7751dc85bb4423e7() {
         return this.k24821c7063f60295;
      }

      public String k8b95006e2026c998() {
         return this.k89a27df3c6163c45;
      }

      public long kc44f286034bc7368() {
         return this.kadbdb939227abb9d;
      }

      public boolean k87a4b1ab1208c2cd() {
         return this.ka90fb5f3cbe1d649;
      }
   }
}
