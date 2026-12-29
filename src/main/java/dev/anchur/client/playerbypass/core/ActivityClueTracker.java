package dev.anchur.client.playerbypass.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;

public final class ActivityClueTracker {
   private static final int kd8ecd8d812b898fe = 128;
   private static final int kf2c486bc87daa000 = 256;
   private static final int k2cf58fabf0c414c1 = 8;
   private static final long ka21fbbb4970f9579 = 1500L;
   private static final long k87d5b7cd824cadce = 10000L;
   private final LinkedHashMap<UUID, ActivityClueTracker.PlayerTrack> k238b95002402972d = new LinkedHashMap<>();
   private final LinkedHashMap<String, ActivityClueTracker.ClueReport> k3a8058ba34797df3 = new LinkedHashMap<>();

   public void reset() {
      this.k238b95002402972d.clear();
      this.k3a8058ba34797df3.clear();
   }

   public void k25b4e108d144c38d(long var1, Collection<ActivityClueTracker.PlayerSample> var3, long var4) {
      long var6 = Math.max(1000L, var4);
      this.k238b95002402972d.entrySet().removeIf(var4x -> var1 - var4x.getValue().kde28e02d18c4d4e4 >= var6);
      HashSet var8 = new HashSet();

      for (ActivityClueTracker.PlayerSample var10 : var3) {
         if (var8.size() >= 128) {
            break;
         }

         if (var10 != null
            && var10.ke7cf08be3c5385e6 != null
            && kb761509ddc184d08(var10.k781fd854b376af68, var10.k6ec4e70383bdb17f, var10.k08c78f3c94eeaeb4)
            && var8.add(var10.ke7cf08be3c5385e6)) {
            ActivityClueTracker.PlayerTrack var11 = this.k238b95002402972d.get(var10.ke7cf08be3c5385e6);
            if (var11 == null) {
               k25b4e108d144c38d(this.k238b95002402972d, 128);
               var11 = new ActivityClueTracker.PlayerTrack();
               var11.k8a22b6d6ccd10bf0 = var10.k781fd854b376af68;
               var11.kb9dd1e12c1e44767 = var10.k6ec4e70383bdb17f;
               var11.k2283d6f9e28800ba = var10.k08c78f3c94eeaeb4;
               var11.k66887ce68530efac = var1;
               this.k238b95002402972d.put(var10.ke7cf08be3c5385e6, var11);
            }

            if (!var11.k7a839152680c2fd0
               || k669676139b96f42a(
                     var10.k781fd854b376af68,
                     var10.k6ec4e70383bdb17f,
                     var10.k08c78f3c94eeaeb4,
                     var11.k8a22b6d6ccd10bf0,
                     var11.kb9dd1e12c1e44767,
                     var11.k2283d6f9e28800ba
                  )
                  > 0.5625) {
               var11.k8a22b6d6ccd10bf0 = var10.k781fd854b376af68;
               var11.kb9dd1e12c1e44767 = var10.k6ec4e70383bdb17f;
               var11.k2283d6f9e28800ba = var10.k08c78f3c94eeaeb4;
               var11.k66887ce68530efac = var1;
            }

            var11.k1b99ab2dc95fc202 = var10;
            var11.kde28e02d18c4d4e4 = var1;
            var11.k7a839152680c2fd0 = true;

            for (ActivityClueTracker.TrackedClue var13 : var11.k557647d67af97f1f) {
               if (k669676139b96f42a(
                     var10.k781fd854b376af68,
                     var10.k6ec4e70383bdb17f,
                     var10.k08c78f3c94eeaeb4,
                     var13.kcd57e36f5d27b38e,
                     var13.kd454f1f11b2760b5,
                     var13.kbd681d9f2d31533b
                  )
                  >= 4096.0) {
                  var13.k7eb0c90b2280ac6d = true;
               }
            }

            if (var1 - var11.k66887ce68530efac >= 1500L) {
               k25b4e108d144c38d(var11, var1);
            }
         }
      }

      for (Entry var15 : this.k238b95002402972d.entrySet()) {
         if (!var8.contains(var15.getKey())) {
            ((ActivityClueTracker.PlayerTrack)var15.getValue()).k7a839152680c2fd0 = false;
         }
      }

      this.k3a8058ba34797df3.entrySet().removeIf(var4x -> var1 - var4x.getValue().k8961264a93157732 >= var6);
   }

   private static void k25b4e108d144c38d(ActivityClueTracker.PlayerTrack var0, long var1) {
      ActivityClueTracker.PlayerSample var3 = var0.k1b99ab2dc95fc202;

      for (ActivityClueTracker.TrackedClue var5 : var0.k557647d67af97f1f) {
         if (k669676139b96f42a(
               var3.k781fd854b376af68, var3.k6ec4e70383bdb17f, var3.k08c78f3c94eeaeb4, var5.kcd57e36f5d27b38e, var5.kd454f1f11b2760b5, var5.kbd681d9f2d31533b
            )
            <= 9.0) {
            if (var5.k7eb0c90b2280ac6d && var1 - var5.kde28e02d18c4d4e4 >= 10000L) {
               var5.ke637a7a7a7fee2c7++;
               var5.kde28e02d18c4d4e4 = var1;
               var5.kcd57e36f5d27b38e = var3.k781fd854b376af68;
               var5.kd454f1f11b2760b5 = var3.k6ec4e70383bdb17f;
               var5.kbd681d9f2d31533b = var3.k08c78f3c94eeaeb4;
               var5.k7eb0c90b2280ac6d = false;
            }

            return;
         }
      }

      if (var0.k557647d67af97f1f.size() >= 8) {
         var0.k557647d67af97f1f.remove(0);
      }

      ActivityClueTracker.TrackedClue var6 = new ActivityClueTracker.TrackedClue();
      var6.kcd57e36f5d27b38e = var3.k781fd854b376af68;
      var6.kd454f1f11b2760b5 = var3.k6ec4e70383bdb17f;
      var6.kbd681d9f2d31533b = var3.k08c78f3c94eeaeb4;
      var6.kde28e02d18c4d4e4 = var1;
      var6.ke637a7a7a7fee2c7 = 1;
      var0.k557647d67af97f1f.add(var6);
   }

   public static String k878289fa3c83b967(String var0) {
      if (var0 == null) {
         return null;
      } else if (!var0.startsWith("minecraft:block.")
         || !var0.endsWith("_door.open")
            && !var0.endsWith("_door.close")
            && !var0.endsWith("_trapdoor.open")
            && !var0.endsWith("_trapdoor.close")
            && !var0.endsWith("fence_gate.open")
            && !var0.endsWith("fence_gate.close")) {
         return switch (var0) {
            case "minecraft:block.chest.open", "minecraft:block.chest.close", "minecraft:block.trapped_chest.open", "minecraft:block.trapped_chest.close" -> "Chest interaction";
            case "minecraft:block.ender_chest.open", "minecraft:block.ender_chest.close" -> "Ender chest interaction";
            case "minecraft:block.shulker_box.open", "minecraft:block.shulker_box.close" -> "Shulker interaction";
            case "minecraft:block.barrel.open", "minecraft:block.barrel.close" -> "Barrel interaction";
            case "minecraft:block.anvil.use" -> "Anvil use";
            default -> null;
         };
      } else {
         return "Door or gate interaction";
      }
   }

   public static String k3058833edd26f131(String var0) {
      if (var0 == null) {
         return null;
      } else {
         return switch (var0) {
            case "minecraft:block.grindstone.use" -> "Grindstone use";
            case "minecraft:block.smithing_table.use" -> "Smithing table use";
            case "minecraft:block.enchantment_table.use" -> "Enchanting table use";
            case "minecraft:block.brewing_stand.brew" -> "Brewing activity";
            case "minecraft:item.axe.strip", "minecraft:item.axe.scrape", "minecraft:item.axe.wax_off" -> "Axe use";
            case "minecraft:item.shovel.flatten" -> "Shovel use";
            case "minecraft:item.hoe.till" -> "Hoe use";
            default -> null;
         };
      }
   }

   public static String k928ca3dc7a9dfc7a(String var0) {
      if (var0 == null) {
         return null;
      } else if (!var0.startsWith("minecraft:block.") || !var0.endsWith(".step") && !var0.endsWith(".fall")) {
         return switch (var0) {
            case "minecraft:entity.player.swim", "minecraft:entity.generic.swim", "minecraft:entity.player.splash", "minecraft:entity.generic.splash" -> "Swimming or splash";
            default -> null;
         };
      } else {
         return "Footstep or landing";
      }
   }

   public static String k17d80a29df5ebf64(String var0) {
      if (var0 == null) {
         return null;
      } else {
         return switch (var0) {
            case "minecraft:ender_pearl" -> "Ender pearl flight";
            case "minecraft:fishing_bobber" -> "Fishing line";
            case "minecraft:experience_bottle" -> "Experience bottle flight";
            case "minecraft:potion", "minecraft:splash_potion", "minecraft:lingering_potion" -> "Potion flight";
            case "minecraft:firework_rocket" -> "Firework flight";
            default -> null;
         };
      }
   }

   public static String k25b4e108d144c38d(String var0, int var1, int var2) {
      if (var0 != null && var1 == 1 && var2 > 0) {
         return switch (var0) {
            case "minecraft:chest", "minecraft:trapped_chest" -> "Chest viewer update";
            case "minecraft:ender_chest" -> "Ender chest viewer update";
            default -> !var0.startsWith("minecraft:") || !var0.equals("minecraft:shulker_box") && !var0.endsWith("_shulker_box")
               ? null
               : "Shulker viewer update";
         };
      } else {
         return null;
      }
   }

   public void k25b4e108d144c38d(long var1, String var3, double var4, double var6, double var8) {
      this.k25b4e108d144c38d(
         var1, ActivityClueTracker.ClueType.kd9da008c0a54988b, var3, var4, var6, var8, "Received event location; actor and home are unconfirmed"
      );
   }

   public void k25b4e108d144c38d(long var1, ActivityClueTracker.ClueType var3, String var4, double var5, double var7, double var9, String var11) {
      if (var3 != null
         && var4 != null
         && !var4.isBlank()
         && var4.length() <= 100
         && var11 != null
         && !var11.isBlank()
         && var11.length() <= 180
         && kb761509ddc184d08(var5, var7, var9)) {
         String var12 = var3 + ":" + var4 + ":" + k4ba24880bb3f25ec(var5) + ":" + k4ba24880bb3f25ec(var7) + ":" + k4ba24880bb3f25ec(var9);
         this.k3a8058ba34797df3.remove(var12);
         k25b4e108d144c38d(this.k3a8058ba34797df3, 256);
         this.k3a8058ba34797df3
            .put(var12, new ActivityClueTracker.ClueReport(ActivityClueTracker.Kind.k980b1673ef27602e, var4, var5, var7, var9, var1, false, 0, var11, var3));
      }
   }

   public List<ActivityClueTracker.ClueReport> k25b4e108d144c38d(
      long var1, long var3, boolean var5, boolean var6, boolean var7, int var8, int var9, double var10, double var12, double var14
   ) {
      return this.k25b4e108d144c38d(var1, var3, var5, var6, var7, var8, var9, var10, var12, var14, EnumSet.allOf(ActivityClueTracker.ClueType.class));
   }

   public List<ActivityClueTracker.ClueReport> k25b4e108d144c38d(
      long var1,
      long var3,
      boolean var5,
      boolean var6,
      boolean var7,
      int var8,
      int var9,
      double var10,
      double var12,
      double var14,
      Set<ActivityClueTracker.ClueType> var16
   ) {
      ArrayList var17 = new ArrayList();
      long var18 = Math.max(1000L, var3);

      for (ActivityClueTracker.PlayerTrack var21 : this.k238b95002402972d.values()) {
         ActivityClueTracker.PlayerSample var22 = var21.k1b99ab2dc95fc202;
         if (var22 != null && var1 - var21.kde28e02d18c4d4e4 < var18) {
            if (var5) {
               var17.add(
                  new ActivityClueTracker.ClueReport(
                     ActivityClueTracker.Kind.k11a57418abedd8ea,
                     var22.ke518e39fb5e9bfd5,
                     var22.k781fd854b376af68,
                     var22.k6ec4e70383bdb17f,
                     var22.k08c78f3c94eeaeb4,
                     var21.kde28e02d18c4d4e4,
                     var21.k7a839152680c2fd0,
                     0,
                     var21.k7a839152680c2fd0 ? "Received player position" : "Last received player position"
                  )
               );
            }

            if (var7) {
               for (ActivityClueTracker.TrackedClue var24 : var21.k557647d67af97f1f) {
                  if (var24.ke637a7a7a7fee2c7 >= Math.max(2, var8) && var1 - var24.kde28e02d18c4d4e4 < var18) {
                     var17.add(
                        new ActivityClueTracker.ClueReport(
                           ActivityClueTracker.Kind.k6fe50f9b5835003e,
                           var22.ke518e39fb5e9bfd5,
                           var24.kcd57e36f5d27b38e,
                           var24.kd454f1f11b2760b5,
                           var24.kbd681d9f2d31533b,
                           var24.kde28e02d18c4d4e4,
                           false,
                           var24.ke637a7a7a7fee2c7,
                           "Repeated settled visits; a home is not confirmed"
                        )
                     );
                  }
               }
            }
         }
      }

      if (var6) {
         for (ActivityClueTracker.ClueReport var26 : this.k3a8058ba34797df3.values()) {
            if (var1 - var26.k8961264a93157732 < var18 && var16.contains(var26.k3d7ffdda2436998d)) {
               var17.add(var26);
            }
         }
      }

      var17.sort(
         Comparator.<ActivityClueTracker.ClueReport>comparingInt(
               var0 -> var0.k21e1ee39a3e8a40a == ActivityClueTracker.Kind.k11a57418abedd8ea
                  ? 0
                  : (var0.k21e1ee39a3e8a40a == ActivityClueTracker.Kind.k6fe50f9b5835003e ? 1 : 2)
            )
            .thenComparingDouble(var6x -> k669676139b96f42a(var6x.k8ffdb28280640539, var6x.ka3e3e46599723272, var6x.kb9618d1e571a3d77, var10, var12, var14))
            .thenComparing(Comparator.comparingLong(ActivityClueTracker.ClueReport::kc8c743b5bbe6ae00).reversed())
      );
      return List.copyOf(var17.subList(0, Math.min(Math.max(1, Math.min(64, var9)), var17.size())));
   }

   public static String k25b4e108d144c38d(ActivityClueTracker.ClueReport var0) {
      return k4ba24880bb3f25ec(var0.k8ffdb28280640539) + ", " + k4ba24880bb3f25ec(var0.ka3e3e46599723272) + ", " + k4ba24880bb3f25ec(var0.kb9618d1e571a3d77);
   }

   public static String kf3eebb5b8305b77a(long var0, long var2) {
      long var4 = Math.max(0L, var0 - var2) / 1000L;
      return var4 < 60L ? var4 + "s ago" : (var4 < 3600L ? var4 / 60L + "m ago" : var4 / 3600L + "h ago");
   }

   public String kf94b7056567308d8(long var1) {
      StringBuilder var3 = new StringBuilder("Player Finder\nReceived players: ")
         .append(this.k238b95002402972d.size())
         .append("\nInteraction locations: ")
         .append(this.k3a8058ba34797df3.size())
         .append('\n');
      EnumMap<ActivityClueTracker.ClueType, Integer> var4 = new EnumMap<>(ActivityClueTracker.ClueType.class);

      for (ActivityClueTracker.ClueReport var6 : this.k3a8058ba34797df3.values()) {
         var4.merge(var6.k3d7ffdda2436998d, 1, Integer::sum);
      }

      for (ActivityClueTracker.ClueType var8 : ActivityClueTracker.ClueType.values()) {
         var3.append(var8.k35bd2c20147a3c5e).append(" clues: ").append(var4.getOrDefault(var8, 0)).append('\n');
      }

      for (ActivityClueTracker.PlayerTrack var12 : this.k238b95002402972d.values()) {
         if (var12.k1b99ab2dc95fc202 != null) {
            ActivityClueTracker.PlayerSample var13 = var12.k1b99ab2dc95fc202;
            var3.append(var13.ke518e39fb5e9bfd5)
               .append(" | ")
               .append(k4ba24880bb3f25ec(var13.k781fd854b376af68))
               .append(' ')
               .append(k4ba24880bb3f25ec(var13.k6ec4e70383bdb17f))
               .append(' ')
               .append(k4ba24880bb3f25ec(var13.k08c78f3c94eeaeb4))
               .append(" | ")
               .append(var12.k7a839152680c2fd0 ? "received/loaded" : "last received")
               .append(" | ")
               .append(kf3eebb5b8305b77a(var1, var12.kde28e02d18c4d4e4))
               .append('\n');
         }
      }

      var3.append("Recent activity (up to 64 stored locations):\n");
      this.k3a8058ba34797df3
         .values()
         .stream()
         .sorted(Comparator.comparingLong(ActivityClueTracker.ClueReport::kc8c743b5bbe6ae00).reversed())
         .limit(64L)
         .forEach(
            var3xx -> var3.append(var3xx.k3d7ffdda2436998d.k35bd2c20147a3c5e)
               .append(" | ")
               .append(var3xx.kc4ad7e5617176600)
               .append(" | ")
               .append(k25b4e108d144c38d(var3xx))
               .append(" | ")
               .append(kf3eebb5b8305b77a(var1, var3xx.k8961264a93157732))
               .append(" | ")
               .append(var3xx.kfae2c16f1b8d315f)
               .append('\n')
         );
      return var3.append("Entity-age areas remain estimates. Event positions do not identify their actor.\n")
         .append("Repeated locations are observed visits, not server /home records.\n")
         .toString();
   }

   private static int k4ba24880bb3f25ec(double var0) {
      return (int)Math.floor(var0);
   }

   private static double k669676139b96f42a(double var0, double var2, double var4, double var6, double var8, double var10) {
      double var12 = var0 - var6;
      double var14 = var2 - var8;
      double var16 = var4 - var10;
      return var12 * var12 + var14 * var14 + var16 * var16;
   }

   private static boolean kb761509ddc184d08(double var0, double var2, double var4) {
      return Double.isFinite(var0)
         && Double.isFinite(var2)
         && Double.isFinite(var4)
         && Math.abs(var0) <= 3.0E7
         && Math.abs(var4) <= 3.0E7
         && Math.abs(var2) <= 2.0E7;
   }

   private static <K, V> void k25b4e108d144c38d(LinkedHashMap<K, V> var0, int var1) {
      while (var0.size() >= var1) {
         var0.remove(var0.keySet().iterator().next());
      }
   }

   public record ClueReport(
      ActivityClueTracker.Kind k21e1ee39a3e8a40a,
      String kc4ad7e5617176600,
      double k8ffdb28280640539,
      double ka3e3e46599723272,
      double kb9618d1e571a3d77,
      long k8961264a93157732,
      boolean k7a839152680c2fd0,
      int kead3126b914a563a,
      String kfae2c16f1b8d315f,
      ActivityClueTracker.ClueType k3d7ffdda2436998d
   ) {
      public ClueReport(ActivityClueTracker.Kind var1, String var2, double var3, double var5, double var7, long var9, boolean var11, int var12, String var13) {
         this(var1, var2, var3, var5, var7, var9, var11, var12, var13, ActivityClueTracker.ClueType.kd9da008c0a54988b);
      }

      public ActivityClueTracker.Kind k971d227f53c72449() {
         return this.k21e1ee39a3e8a40a;
      }

      public String k4e428029f9ae7bfc() {
         return this.kc4ad7e5617176600;
      }

      public double kf7a3ff42fed72de1() {
         return this.k8ffdb28280640539;
      }

      public double k9cce32cf63c58126() {
         return this.ka3e3e46599723272;
      }

      public double k4ebb98bebf91585e() {
         return this.kb9618d1e571a3d77;
      }

      public long kc8c743b5bbe6ae00() {
         return this.k8961264a93157732;
      }

      public boolean k5b70fa83c93d6689() {
         return this.k7a839152680c2fd0;
      }

      public int k0bfb35d45adda69e() {
         return this.kead3126b914a563a;
      }

      public String k4dd3965dfd23c2d6() {
         return this.kfae2c16f1b8d315f;
      }

      public ActivityClueTracker.ClueType kf7f7172d66c8b70e() {
         return this.k3d7ffdda2436998d;
      }
   }

   public static enum ClueType {
      kd9da008c0a54988b("Interaction"),
      kc900a7085d38bcc8("Tools and workstations"),
      k2b27cb8b64fd4f97("Movement"),
      k25f37f0b39d2a01c("Projectiles"),
      k3f633adfda97a727("Storage events"),
      kc6328d88b815c91c("Player effects");

      public final String k35bd2c20147a3c5e;

      private ClueType(String nullxx) {
         this.k35bd2c20147a3c5e = nullxx;
      }
   }

   public static enum Kind {
      k11a57418abedd8ea,
      k980b1673ef27602e,
      k6fe50f9b5835003e;
   }

   public record PlayerSample(UUID ke7cf08be3c5385e6, String ke518e39fb5e9bfd5, double k781fd854b376af68, double k6ec4e70383bdb17f, double k08c78f3c94eeaeb4) {
      public UUID kcb91952fb0550355() {
         return this.ke7cf08be3c5385e6;
      }

      public String k4e428029f9ae7bfc() {
         return this.ke518e39fb5e9bfd5;
      }

      public double kf7a3ff42fed72de1() {
         return this.k781fd854b376af68;
      }

      public double k9cce32cf63c58126() {
         return this.k6ec4e70383bdb17f;
      }

      public double k4ebb98bebf91585e() {
         return this.k08c78f3c94eeaeb4;
      }
   }

   private static final class PlayerTrack {
      ActivityClueTracker.PlayerSample k1b99ab2dc95fc202;
      long kde28e02d18c4d4e4;
      long k66887ce68530efac;
      double k8a22b6d6ccd10bf0;
      double kb9dd1e12c1e44767;
      double k2283d6f9e28800ba;
      boolean k7a839152680c2fd0;
      final List<ActivityClueTracker.TrackedClue> k557647d67af97f1f = new ArrayList<>();
   }

   private static final class TrackedClue {
      double kcd57e36f5d27b38e;
      double kd454f1f11b2760b5;
      double kbd681d9f2d31533b;
      long kde28e02d18c4d4e4;
      int ke637a7a7a7fee2c7;
      boolean k7eb0c90b2280ac6d;
   }
}
