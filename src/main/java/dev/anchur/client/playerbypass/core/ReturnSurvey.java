package dev.anchur.client.playerbypass.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class ReturnSurvey {
   private static final int k123c6862d32fb632 = 128;
   private static final int k5180ce7984319d2b = 1024;
   private static final int kf415206bec14cfc0 = 16;
   private final Map<UUID, ReturnSurvey.EntitySample> k724d669408f272bf = new LinkedHashMap<>();
   private final Set<UUID> k6d08d0170fc4f164 = new HashSet<>();
   private final Set<UUID> kd7c7bf34daf9c9fc = new HashSet<>();
   private final List<ReturnSurvey.EntitySample> k32bbfb48fd35213b = new ArrayList<>();
   private final List<ReturnSurvey.SurveyData> kaf55846ed04039b9 = new ArrayList<>();
   private List<ReturnSurvey.Cell> kd6955be1c3703eaa = List.of();
   private List<ReturnSurvey.RankedCell> ke640fce3aaaa1737 = List.of();
   private ReturnSurvey.SurveyConfig k0b619fa9923b7bd8;
   private ReturnSurvey.Phase k54eb30173655afe5 = ReturnSurvey.Phase.k2568cf1ce132c448;
   private double k6e867434561fe237;
   private double kb08b8ea22dfcf917;
   private double kf74905d5605fe076;
   private double ke0fd8288261047bf;
   private double k6b78549017699e3c;
   private long k1e9de0fc66278d10;
   private long kcb08cd9c6b36941f;
   private long ke39049035eea9047;
   private long k9a7e04cf2de09289;
   private long kd4bd0791f8f2d4a5;
   private boolean k2ed0d63faaaee41c;
   private int kde436a983884820f;
   private int k6acf8420381faba4;
   private String kb92b4cef5369c21a = "Start a survey near a possible area";

   public void reset() {
      this.k54eb30173655afe5 = ReturnSurvey.Phase.k2568cf1ce132c448;
      this.k724d669408f272bf.clear();
      this.k6d08d0170fc4f164.clear();
      this.kd7c7bf34daf9c9fc.clear();
      this.k32bbfb48fd35213b.clear();
      this.kaf55846ed04039b9.clear();
      this.kd6955be1c3703eaa = List.of();
      this.ke640fce3aaaa1737 = List.of();
      this.k2ed0d63faaaee41c = false;
      this.k0b619fa9923b7bd8 = null;
      this.kb92b4cef5369c21a = "Start a survey near a possible area";
   }

   public void k25b4e108d144c38d(long var1, double var3, double var5, Collection<ReturnSurvey.Cell> var7, ReturnSurvey.SurveyConfig var8) {
      if (kb761509ddc184d08(var3, 0.0, var5) && var8 != null) {
         boolean var9 = this.k0b619fa9923b7bd8 != null
            && this.k0b619fa9923b7bd8.equals(var8)
            && Math.hypot(var3 - this.k6e867434561fe237, var5 - this.kb08b8ea22dfcf917) <= 16.0;
         if (!var9) {
            this.reset();
         }

         if (!var9 || this.kd6955be1c3703eaa.isEmpty()) {
            this.k6e867434561fe237 = var3;
            this.kb08b8ea22dfcf917 = var5;
            this.kd6955be1c3703eaa = var7.stream()
               .filter(var0 -> var0 != null && Math.abs((long)var0.k5671c54c747447df) <= 1875000L && Math.abs((long)var0.kd8206a94c137d8aa) <= 1875000L)
               .distinct()
               .limit(1024L)
               .toList();
            if (this.kd6955be1c3703eaa.isEmpty()) {
               ArrayList<ReturnSurvey.Cell> var10 = new ArrayList<>();
               int var11 = kc55f795266caebff(var3);
               int var12 = kc55f795266caebff(var5);
               int var13 = Math.max(1, var8.k80f93b007d6d71f5 / 16);

               for (int var14 = -var13; var14 <= var13; var14++) {
                  for (int var15 = -var13; var15 <= var13; var15++) {
                     var10.add(new ReturnSurvey.Cell(var11 + var14, var12 + var15));
                  }
               }

               this.kd6955be1c3703eaa = List.copyOf(var10);
            }
         }

         this.k0b619fa9923b7bd8 = var8;
         this.kf74905d5605fe076 = Math.sqrt(2.0) * (var8.k80f93b007d6d71f5 + (var8.k73c747febfeff7ed + 3) * 16.0);
         this.k724d669408f272bf.clear();
         this.k6d08d0170fc4f164.clear();
         this.kd7c7bf34daf9c9fc.clear();
         this.k32bbfb48fd35213b.clear();
         this.kde436a983884820f = 0;
         this.kcb08cd9c6b36941f = this.ke39049035eea9047 = this.kd4bd0791f8f2d4a5 = 0L;
         this.k1e9de0fc66278d10 = this.k9a7e04cf2de09289 = var1;
         this.k2ed0d63faaaee41c = false;
         this.k54eb30173655afe5 = ReturnSurvey.Phase.ka5271f60a3b10fac;
         this.kb92b4cef5369c21a = "Sampling area for 3 seconds";
      }
   }

   public void k25b4e108d144c38d(long var1, double var3, double var5, Collection<ReturnSurvey.EntitySample> var7) {
      if (this.k54eb30173655afe5 != ReturnSurvey.Phase.k2568cf1ce132c448 && this.k54eb30173655afe5 != ReturnSurvey.Phase.k2fdc1d6f37688da3) {
         if (!kb761509ddc184d08(var3, 0.0, var5)) {
            this.k9423ad9fb21d9143("Survey stopped after invalid coordinates");
         } else if (var1 >= this.k9a7e04cf2de09289
            && var1 - this.k9a7e04cf2de09289 <= 15000L
            && var1 - this.k1e9de0fc66278d10 <= 900000L
            && (!this.k2ed0d63faaaee41c || !(Math.hypot(var3 - this.ke0fd8288261047bf, var5 - this.k6b78549017699e3c) > 96.0))) {
            this.ke0fd8288261047bf = var3;
            this.k6b78549017699e3c = var5;
            this.k2ed0d63faaaee41c = true;
            this.k9a7e04cf2de09289 = var1;
            LinkedHashMap<UUID, ReturnSurvey.EntitySample> var8 = new LinkedHashMap<>();

            for (ReturnSurvey.EntitySample var10 : var7) {
               if (var8.size() >= 128) {
                  break;
               }

               if (var10 != null
                  && var10.k810e3cd8699f8bad != null
                  && kb761509ddc184d08(var10.k15b9c36c90c2ac80, var10.keee442ae2c39f389, var10.k73ed2ed79412fca1)) {
                  var8.putIfAbsent(var10.k810e3cd8699f8bad, var10);
               }
            }

            double var16 = Math.hypot(var3 - this.k6e867434561fe237, var5 - this.kb08b8ea22dfcf917);
            switch (this.k54eb30173655afe5) {
               case ka5271f60a3b10fac:
                  for (ReturnSurvey.EntitySample var20 : var8.values()) {
                     if ((this.k724d669408f272bf.containsKey(var20.k810e3cd8699f8bad) || this.k724d669408f272bf.size() < 128)
                        && Math.hypot(var20.k15b9c36c90c2ac80 - this.k6e867434561fe237, var20.k73ed2ed79412fca1 - this.kb08b8ea22dfcf917)
                           <= this.k0b619fa9923b7bd8.k80f93b007d6d71f5) {
                        this.k724d669408f272bf.put(var20.k810e3cd8699f8bad, var20);
                     }
                  }

                  if (var1 - this.k1e9de0fc66278d10 >= 3000L && this.k724d669408f272bf.size() >= 2) {
                     this.k54eb30173655afe5 = ReturnSurvey.Phase.kc96d8cc7394d9958;
                     this.kb92b4cef5369c21a = "Leave the assumed-range circle";
                  } else if (var1 - this.k1e9de0fc66278d10 >= 30000L) {
                     this.k9423ad9fb21d9143("Need more samples near the centre");
                  }
                  break;
               case kc96d8cc7394d9958:
                  for (ReturnSurvey.EntitySample var19 : var8.values()) {
                     if (this.k724d669408f272bf.containsKey(var19.k810e3cd8699f8bad)) {
                        this.k724d669408f272bf.put(var19.k810e3cd8699f8bad, var19);
                     }
                  }

                  this.k724d669408f272bf
                     .values()
                     .removeIf(
                        var1x -> Math.hypot(var1x.k15b9c36c90c2ac80 - this.k6e867434561fe237, var1x.k73ed2ed79412fca1 - this.kb08b8ea22dfcf917)
                           > this.k0b619fa9923b7bd8.k80f93b007d6d71f5
                     );
                  if (var16 > this.kf74905d5605fe076) {
                     this.kcb08cd9c6b36941f = var1;
                     this.k54eb30173655afe5 = ReturnSurvey.Phase.k46e245af73c1d8e7;
                     this.k6acf8420381faba4 = ke32a74289693cffe(var3 - this.k6e867434561fe237, var5 - this.kb08b8ea22dfcf917);
                     this.k6d08d0170fc4f164.clear();
                     this.ke6deea22ac6e338b(var8);
                     this.kb92b4cef5369c21a = "Stay outside the assumed-range circle";
                  }
                  break;
               case k46e245af73c1d8e7:
                  this.ke6deea22ac6e338b(var8);
                  if (var16 <= this.kf74905d5605fe076) {
                     this.k54eb30173655afe5 = ReturnSurvey.Phase.kc96d8cc7394d9958;
                     this.kcb08cd9c6b36941f = 0L;
                     this.k6d08d0170fc4f164.clear();
                     this.kb92b4cef5369c21a = "Away period interrupted; leave the circle again";
                  } else if (var1 - this.kcb08cd9c6b36941f >= this.k0b619fa9923b7bd8.k4f41205a9b844ff6) {
                     this.kd4bd0791f8f2d4a5 = var1 - this.kcb08cd9c6b36941f;
                     this.k54eb30173655afe5 = ReturnSurvey.Phase.kd12a5421cb2560bd;
                     this.kb92b4cef5369c21a = "Return to the centre to compare";
                  } else {
                     this.kb92b4cef5369c21a = "Stay outside for "
                        + Math.max(0L, (this.k0b619fa9923b7bd8.k4f41205a9b844ff6 - (var1 - this.kcb08cd9c6b36941f) + 999L) / 1000L)
                        + "s";
                  }
                  break;
               case kd12a5421cb2560bd:
                  for (ReturnSurvey.EntitySample var12 : var8.values()) {
                     ReturnSurvey.EntitySample var13 = this.k724d669408f272bf.get(var12.k810e3cd8699f8bad);
                     if (var13 != null && !this.k6d08d0170fc4f164.contains(var12.k810e3cd8699f8bad) && this.kd7c7bf34daf9c9fc.add(var12.k810e3cd8699f8bad)) {
                        double var14 = Math.sqrt(
                           Math.pow(var12.k15b9c36c90c2ac80 - var13.k15b9c36c90c2ac80, 2.0)
                              + Math.pow(var12.keee442ae2c39f389 - var13.keee442ae2c39f389, 2.0)
                              + Math.pow(var12.k73ed2ed79412fca1 - var13.k73ed2ed79412fca1, 2.0)
                        );
                        if (!(var14 > 64.0)) {
                           this.kde436a983884820f++;
                           if (this.ke39049035eea9047 == 0L) {
                              this.ke39049035eea9047 = var1;
                           }

                           if (var14 >= this.k0b619fa9923b7bd8.ke76f87fbee655b6d) {
                              this.k32bbfb48fd35213b.add(var13);
                           }
                        }
                     }
                  }

                  if (this.ke39049035eea9047 == 0L && var16 <= this.k0b619fa9923b7bd8.k80f93b007d6d71f5) {
                     this.ke39049035eea9047 = var1;
                  }

                  if (this.ke39049035eea9047 != 0L && var1 - this.ke39049035eea9047 >= 10000L) {
                     this.kd0cada9a272d3b74();
                  }
            }
         } else {
            this.k9423ad9fb21d9143("Survey stopped after a teleport, long gap or timeout");
         }
      }
   }

   private void ke6deea22ac6e338b(Map<UUID, ReturnSurvey.EntitySample> var1) {
      for (UUID var3 : var1.keySet()) {
         if (this.k724d669408f272bf.containsKey(var3)) {
            this.k6d08d0170fc4f164.add(var3);
         }
      }
   }

   private void k9423ad9fb21d9143(String var1) {
      this.k54eb30173655afe5 = ReturnSurvey.Phase.k2fdc1d6f37688da3;
      this.kb92b4cef5369c21a = var1;
   }

   private void kd0cada9a272d3b74() {
      ReturnSurvey.SurveyResult var1 = new ReturnSurvey.SurveyResult(
         this.kde436a983884820f, this.k32bbfb48fd35213b.size(), this.kd4bd0791f8f2d4a5, this.k6acf8420381faba4
      );
      HashSet<ReturnSurvey.Cell> var2 = new HashSet<>();
      if (var1.k4192be3ff638e9e7()) {
         for (ReturnSurvey.Cell var4 : this.kd6955be1c3703eaa) {
            long var5 = this.k32bbfb48fd35213b
               .stream()
               .filter(
                  var2x -> Math.abs(kc55f795266caebff(var2x.k15b9c36c90c2ac80) - var4.k5671c54c747447df) <= this.k0b619fa9923b7bd8.k73c747febfeff7ed
                     && Math.abs(kc55f795266caebff(var2x.k73ed2ed79412fca1) - var4.kd8206a94c137d8aa) <= this.k0b619fa9923b7bd8.k73c747febfeff7ed
               )
               .count();
            if (var5 >= 2L) {
               var2.add(var4);
            }
         }
      }

      if (this.kaf55846ed04039b9.size() == 16) {
         this.kaf55846ed04039b9.removeFirst();
      }

      this.kaf55846ed04039b9.add(new ReturnSurvey.SurveyData(var1, Set.copyOf(var2)));
      HashMap<ReturnSurvey.Cell, Integer> var8 = new HashMap<>();

      for (ReturnSurvey.SurveyData var10 : this.kaf55846ed04039b9) {
         for (ReturnSurvey.Cell var7 : var10.k8e7d365b4658c5ed) {
            var8.merge(var7, 1, Integer::sum);
         }
      }

      this.ke640fce3aaaa1737 = this.kd6955be1c3703eaa
         .stream()
         .map(var1x -> new ReturnSurvey.RankedCell(var1x, var8.getOrDefault(var1x, 0)))
         .sorted(
            Comparator.comparingInt(ReturnSurvey.RankedCell::k3177da327406258d)
               .reversed()
               .thenComparingDouble(
                  var1x -> Math.hypot(
                     var1x.keb9df51142ae48c9.k5671c54c747447df * 16 + 8 - this.k6e867434561fe237,
                     var1x.keb9df51142ae48c9.kd8206a94c137d8aa * 16 + 8 - this.kb08b8ea22dfcf917
                  )
               )
         )
         .toList();
      this.k54eb30173655afe5 = ReturnSurvey.Phase.k2fdc1d6f37688da3;
      this.kb92b4cef5369c21a = this.kde436a983884820f < 2
         ? "Check inconclusive; need more samples"
         : this.k32bbfb48fd35213b.size() + "/" + this.kde436a983884820f + " updated across the gap; start again to repeat";
   }

   public ReturnSurvey.Phase kc0e0c2b73791361a() {
      return this.k54eb30173655afe5;
   }

   public boolean ke0f7b1fc05225b4d() {
      return this.k54eb30173655afe5 != ReturnSurvey.Phase.k2568cf1ce132c448;
   }

   public double k5687f6a3b194c039() {
      return this.k6e867434561fe237;
   }

   public double k6b3a998afc482d43() {
      return this.kb08b8ea22dfcf917;
   }

   public double k91e0073af3d1908c() {
      return this.kf74905d5605fe076;
   }

   public List<ReturnSurvey.RankedCell> kad6d973bd5b547c2() {
      return this.ke640fce3aaaa1737;
   }

   public List<ReturnSurvey.EntitySample> k92cd2d3011822639() {
      return List.copyOf(this.k32bbfb48fd35213b);
   }

   public String k7751dc85bb4423e7() {
      return this.kb92b4cef5369c21a;
   }

   public int k0ea27dae71dba8df() {
      int[] var1 = new int[4];

      for (ReturnSurvey.SurveyData var3 : this.kaf55846ed04039b9) {
         if (var3.k6e968409d2cf6436.k4192be3ff638e9e7()) {
            var1[var3.k6e968409d2cf6436.k8cdfe2c36be1072f]++;
         }
      }

      int var4 = 0;

      for (int var5 = 1; var5 < 4; var5++) {
         if (var1[var5] < var1[var4]) {
            var4 = var5;
         }
      }

      return var4;
   }

   public String kfed3506dc2312c5f() {
      long var1 = this.kaf55846ed04039b9.stream().filter(var0 -> var0.k6e968409d2cf6436.k4192be3ff638e9e7()).count();
      long var3 = this.kaf55846ed04039b9
         .stream()
         .filter(var0 -> var0.k6e968409d2cf6436.k4192be3ff638e9e7() && var0.k6e968409d2cf6436.k2efa6db07fbed214())
         .count();
      return "Movement on "
         + var3
         + "/"
         + var1
         + " comparable checks; "
         + this.k724d669408f272bf.size()
         + " mobs; assumed range "
         + (this.k0b619fa9923b7bd8 == null ? "?" : this.k0b619fa9923b7bd8.k73c747febfeff7ed)
         + " chunks";
   }

   public String k298f17fed0a84bc4() {
      StringBuilder var1 = new StringBuilder("\nMob return survey\n")
         .append(this.k7751dc85bb4423e7())
         .append('\n')
         .append(this.kfed3506dc2312c5f())
         .append('\n')
         .append("Movement is across an observation gap; player cause, exact home and Y remain unconfirmed.\n")
         .append("Positions can change before departure or during return. Range is configured, not measured.\n")
         .append("Mobs still received during the outside wait are excluded: ")
         .append(this.k6d08d0170fc4f164.size())
         .append('\n');
      if (this.k0b619fa9923b7bd8 != null) {
         var1.append("Centre X/Z: ")
            .append(this.k6e867434561fe237)
            .append(", ")
            .append(this.kb08b8ea22dfcf917)
            .append("\nDeparture radius: ")
            .append(Math.round(this.kf74905d5605fe076))
            .append(" blocks\n");
      }

      for (int var2 = 0; var2 < this.kaf55846ed04039b9.size(); var2++) {
         ReturnSurvey.SurveyResult var3 = this.kaf55846ed04039b9.get(var2).k6e968409d2cf6436;
         var1.append("Check ")
            .append(var2 + 1)
            .append(": ")
            .append(var3.k7cf54714f8ad54c4)
            .append('/')
            .append(var3.k7c32f8481ddb9cc2)
            .append(" moved/matched, outside ")
            .append(var3.kbbfb99b319ea376e / 1000L)
            .append("s, direction ")
            .append(var3.k8cdfe2c36be1072f)
            .append('\n');
      }

      int var7 = this.ke640fce3aaaa1737.isEmpty() ? 0 : this.ke640fce3aaaa1737.getFirst().k185dc2de076da6dd;
      long var8 = this.ke640fce3aaaa1737.stream().filter(var1x -> var1x.k185dc2de076da6dd == var7).count();
      var1.append("Highest support: ").append(var7).append(" independent checks, shared by ").append(var8).append(" candidate chunks\n");

      for (ReturnSurvey.RankedCell var6 : this.ke640fce3aaaa1737.stream().filter(var0 -> var0.k185dc2de076da6dd > 0).limit(16L).toList()) {
         var1.append("Candidate chunk ")
            .append(var6.keb9df51142ae48c9.k5671c54c747447df)
            .append(", ")
            .append(var6.keb9df51142ae48c9.kd8206a94c137d8aa)
            .append(": ")
            .append(var6.k185dc2de076da6dd)
            .append(" supporting checks; Y unknown\n");
      }

      return var1.toString();
   }

   private static int ke32a74289693cffe(double var0, double var2) {
      return Math.abs(var0) >= Math.abs(var2) ? (var0 >= 0.0 ? 0 : 2) : (var2 >= 0.0 ? 1 : 3);
   }

   private static int kc55f795266caebff(double var0) {
      return (int)Math.floor(var0 / 16.0);
   }

   private static boolean kb761509ddc184d08(double var0, double var2, double var4) {
      return Double.isFinite(var0)
         && Double.isFinite(var2)
         && Double.isFinite(var4)
         && Math.abs(var0) <= 3.0E7
         && Math.abs(var4) <= 3.0E7
         && var2 >= -2048.0
         && var2 <= 2048.0;
   }

   public record Cell(int k5671c54c747447df, int kd8206a94c137d8aa) {
      public int kdcd657cad113e0c2() {
         return this.k5671c54c747447df;
      }

      public int k0d518eca96692129() {
         return this.kd8206a94c137d8aa;
      }
   }

   public record EntitySample(UUID k810e3cd8699f8bad, double k15b9c36c90c2ac80, double keee442ae2c39f389, double k73ed2ed79412fca1) {
      public UUID kcb91952fb0550355() {
         return this.k810e3cd8699f8bad;
      }

      public double kf7a3ff42fed72de1() {
         return this.k15b9c36c90c2ac80;
      }

      public double k9cce32cf63c58126() {
         return this.keee442ae2c39f389;
      }

      public double k4ebb98bebf91585e() {
         return this.k73ed2ed79412fca1;
      }
   }

   public static enum Phase {
      k2568cf1ce132c448,
      ka5271f60a3b10fac,
      kc96d8cc7394d9958,
      k46e245af73c1d8e7,
      kd12a5421cb2560bd,
      k2fdc1d6f37688da3;
   }

   public record RankedCell(ReturnSurvey.Cell keb9df51142ae48c9, int k185dc2de076da6dd) {
      public ReturnSurvey.Cell k6791a0812836f872() {
         return this.keb9df51142ae48c9;
      }

      public int k3177da327406258d() {
         return this.k185dc2de076da6dd;
      }
   }

   public record SurveyConfig(int k73c747febfeff7ed, int k80f93b007d6d71f5, long k4f41205a9b844ff6, double ke76f87fbee655b6d) {
      public SurveyConfig(int k73c747febfeff7ed, int k80f93b007d6d71f5, long k4f41205a9b844ff6, double ke76f87fbee655b6d) {
         k73c747febfeff7ed = Math.clamp((long)k73c747febfeff7ed, 3, 32);
         k80f93b007d6d71f5 = Math.clamp((long)k80f93b007d6d71f5, 16, 128);
         k4f41205a9b844ff6 = Math.clamp(k4f41205a9b844ff6, 10000, 180000);
         ke76f87fbee655b6d = Double.isFinite(ke76f87fbee655b6d) ? Math.clamp(ke76f87fbee655b6d, 1.0, 16.0) : 3.0;
         this.k73c747febfeff7ed = k73c747febfeff7ed;
         this.k80f93b007d6d71f5 = k80f93b007d6d71f5;
         this.k4f41205a9b844ff6 = k4f41205a9b844ff6;
         this.ke76f87fbee655b6d = ke76f87fbee655b6d;
      }

      public int k7d029d7946cfbc0b() {
         return this.k73c747febfeff7ed;
      }

      public int k7884a43e983dcea2() {
         return this.k80f93b007d6d71f5;
      }

      public long k584b67c85e332f85() {
         return this.k4f41205a9b844ff6;
      }

      public double k6201edf8a07e9baa() {
         return this.ke76f87fbee655b6d;
      }
   }

   private record SurveyData(ReturnSurvey.SurveyResult k6e968409d2cf6436, Set<ReturnSurvey.Cell> k8e7d365b4658c5ed) {
      public ReturnSurvey.SurveyResult k2199db6377e34d35() {
         return this.k6e968409d2cf6436;
      }

      public Set<ReturnSurvey.Cell> k3afb9402d146b577() {
         return this.k8e7d365b4658c5ed;
      }
   }

   public record SurveyResult(int k7c32f8481ddb9cc2, int k7cf54714f8ad54c4, long kbbfb99b319ea376e, int k8cdfe2c36be1072f) {
      public boolean k4192be3ff638e9e7() {
         return this.k7c32f8481ddb9cc2 >= 2;
      }

      public boolean k2efa6db07fbed214() {
         return this.k7cf54714f8ad54c4 >= 2;
      }

      public int k353173decc4b4ba4() {
         return this.k7c32f8481ddb9cc2;
      }

      public int k76c6159dca910ad6() {
         return this.k7cf54714f8ad54c4;
      }

      public long k584b67c85e332f85() {
         return this.kbbfb99b319ea376e;
      }

      public int k2d0c1bf998357391() {
         return this.k8cdfe2c36be1072f;
      }
   }
}
