package dev.anchur.client.playerbypass.core;

import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2596;
import net.minecraft.class_2604;
import net.minecraft.class_2620;
import net.minecraft.class_2623;
import net.minecraft.class_2663;
import net.minecraft.class_2765;
import net.minecraft.class_2767;
import net.minecraft.class_3414;
import net.minecraft.class_7923;
import net.minecraft.class_8043;

public final class PacketClues {
   private PacketClues() {
   }

   private static PacketClues.ClueMatch ka96457c8f843eb89(String var0) {
      String var1 = ActivityClueTracker.k878289fa3c83b967(var0);
      if (var1 != null) {
         return new PacketClues.ClueMatch(ActivityClueTracker.ClueType.kd9da008c0a54988b, var1);
      } else {
         var1 = ActivityClueTracker.k3058833edd26f131(var0);
         if (var1 != null) {
            return new PacketClues.ClueMatch(ActivityClueTracker.ClueType.kc900a7085d38bcc8, var1);
         } else {
            var1 = ActivityClueTracker.k928ca3dc7a9dfc7a(var0);
            return var1 == null ? null : new PacketClues.ClueMatch(ActivityClueTracker.ClueType.k2b27cb8b64fd4f97, var1);
         }
      }
   }

   public static boolean kf7a3ff42fed72de1(class_2596<?> var0) {
      return k9cce32cf63c58126(var0) != null;
   }

   public static ActivityClueTracker.ClueType k9cce32cf63c58126(class_2596<?> var0) {
      PacketClues.ClueMatch var1 = null;
      if (var0 instanceof class_2767 var2) {
         var1 = ka96457c8f843eb89(String.valueOf(class_7923.field_41172.method_10221((class_3414)var2.method_11894().comp_349())));
      } else if (var0 instanceof class_2765 var3) {
         var1 = ka96457c8f843eb89(String.valueOf(class_7923.field_41172.method_10221((class_3414)var3.method_11882().comp_349())));
      }

      if (var1 != null) {
         return var1.k87d8e95f5d041802;
      } else if (!(var0 instanceof class_2620 var6)) {
         if (var0 instanceof class_2604 var7) {
            return ActivityClueTracker.k17d80a29df5ebf64(String.valueOf(class_7923.field_41177.method_10221(var7.method_11169()))) != null
               ? ActivityClueTracker.ClueType.k25f37f0b39d2a01c
               : null;
         } else if (var0 instanceof class_2623 var4) {
            return ActivityClueTracker.k25b4e108d144c38d(
                     String.valueOf(class_7923.field_41175.method_10221(var4.method_11295())), var4.method_11294(), var4.method_11296()
                  )
                  != null
               ? ActivityClueTracker.ClueType.k3f633adfda97a727
               : null;
         } else if (var0 instanceof class_2663 var5) {
            return k25b4e108d144c38d(var5.method_11470()) != null ? ActivityClueTracker.ClueType.kc6328d88b815c91c : null;
         } else {
            return var0 instanceof class_8043 ? ActivityClueTracker.ClueType.kc6328d88b815c91c : null;
         }
      } else {
         return var6.method_11278() >= 0 && var6.method_11278() <= 9 ? ActivityClueTracker.ClueType.kd9da008c0a54988b : null;
      }
   }

   public static PacketClues.PacketClue k25b4e108d144c38d(class_2596<?> var0, class_1937 var1, class_1657 var2) {
      if (var0 instanceof class_2767 var3) {
         PacketClues.ClueMatch var14 = ka96457c8f843eb89(String.valueOf(class_7923.field_41172.method_10221((class_3414)var3.method_11894().comp_349())));
         return var14 == null
            ? null
            : new PacketClues.PacketClue(
               var14.k87d8e95f5d041802,
               var14.k2e4d3362effca09a,
               var3.method_11890(),
               var3.method_11889(),
               var3.method_11893(),
               "Sound location; actor unconfirmed"
            );
      } else if (var0 instanceof class_2765 var4) {
         PacketClues.ClueMatch var13 = ka96457c8f843eb89(String.valueOf(class_7923.field_41172.method_10221((class_3414)var4.method_11882().comp_349())));
         class_1297 var17 = var1 == null ? null : var1.method_8469(var4.method_11883());
         return var13 != null && var17 != null && !k25b4e108d144c38d(var17, var2)
            ? new PacketClues.PacketClue(
               var13.k87d8e95f5d041802,
               var13.k2e4d3362effca09a,
               var17.method_23317(),
               var17.method_23318(),
               var17.method_23321(),
               var17 instanceof class_1657 ? "Entity sound at received player position" : "Entity sound; player unconfirmed"
            )
            : null;
      } else if (var0 instanceof class_2620 var5) {
         if (var5.method_11278() >= 0 && var5.method_11278() <= 9 && (var2 == null || var5.method_11280() != var2.method_5628())) {
            class_1297 var12 = var1 == null ? null : var1.method_8469(var5.method_11280());
            String var16 = var12 instanceof class_1657 ? "Block breaking · " + var12.method_5477().getString() : "Block-breaking event";
            return new PacketClues.PacketClue(
               ActivityClueTracker.ClueType.kd9da008c0a54988b,
               var16,
               var5.method_11277().method_10263() + 0.5,
               var5.method_11277().method_10264(),
               var5.method_11277().method_10260() + 0.5,
               var12 instanceof class_1657 ? "Breaking block; received player ID" : "Breaking block; actor unconfirmed"
            );
         } else {
            return null;
         }
      } else if (!(var0 instanceof class_2604 var6)) {
         if (var0 instanceof class_2623 var11) {
            String var19 = ActivityClueTracker.k25b4e108d144c38d(
               String.valueOf(class_7923.field_41175.method_10221(var11.method_11295())), var11.method_11294(), var11.method_11296()
            );
            return var19 == null
               ? null
               : new PacketClues.PacketClue(
                  ActivityClueTracker.ClueType.k3f633adfda97a727,
                  var19,
                  var11.method_11298().method_10263() + 0.5,
                  var11.method_11298().method_10264(),
                  var11.method_11298().method_10260() + 0.5,
                  "Storage viewer update; actor unconfirmed"
               );
         } else if (var0 instanceof class_2663 var15) {
            String var18 = k25b4e108d144c38d(var15.method_11470());
            class_1297 var10 = var1 == null ? null : var15.method_11469(var1);
            return var18 == null ? null : k25b4e108d144c38d(var18, var10, var2);
         } else {
            return var0 instanceof class_8043 var9 ? k25b4e108d144c38d("Player hurt", var1 == null ? null : var1.method_8469(var9.comp_1202()), var2) : null;
         }
      } else {
         String var7 = ActivityClueTracker.k17d80a29df5ebf64(String.valueOf(class_7923.field_41177.method_10221(var6.method_11169())));
         if (var7 != null && (var2 == null || var6.method_11166() == 0 || var6.method_11166() != var2.method_5628())) {
            class_1297 var8 = var1 != null && var6.method_11166() != 0 ? var1.method_8469(var6.method_11166()) : null;
            if (var8 instanceof class_1657) {
               var7 = var7 + " · " + var8.method_5477().getString();
            }

            return new PacketClues.PacketClue(
               ActivityClueTracker.ClueType.k25f37f0b39d2a01c,
               var7,
               var6.method_11175(),
               var6.method_11174(),
               var6.method_11176(),
               var8 instanceof class_1657 ? "Projectile point; received owner ID" : "Projectile point; thrower unconfirmed"
            );
         } else {
            return null;
         }
      }
   }

   private static boolean k25b4e108d144c38d(class_1297 var0, class_1657 var1) {
      return var1 != null && (var0 == var1 || var0.method_5628() == var1.method_5628());
   }

   private static PacketClues.PacketClue k25b4e108d144c38d(String var0, class_1297 var1, class_1657 var2) {
      return var1 instanceof class_1657 && !k25b4e108d144c38d(var1, var2)
         ? new PacketClues.PacketClue(
            ActivityClueTracker.ClueType.kc6328d88b815c91c,
            var0 + " · " + var1.method_5477().getString(),
            var1.method_23317(),
            var1.method_23318(),
            var1.method_23321(),
            "Player event at received player position"
         )
         : null;
   }

   private static String k25b4e108d144c38d(byte var0) {
      return switch (var0) {
         case 3 -> "Player death";
         case 9 -> "Finished using item";
         case 35 -> "Totem use";
         case 47, 48, 49, 50, 51, 52 -> "Equipment break";
         default -> null;
      };
   }

   private record ClueMatch(ActivityClueTracker.ClueType k87d8e95f5d041802, String k2e4d3362effca09a) {
      public ActivityClueTracker.ClueType kf7f7172d66c8b70e() {
         return this.k87d8e95f5d041802;
      }

      public String k00c2ef7d47089e2c() {
         return this.k2e4d3362effca09a;
      }
   }

   public record PacketClue(
      ActivityClueTracker.ClueType k3a7272728c858a33,
      String k1d955c735ba155c6,
      double k694a11bd66771a3a,
      double kac9be2da38990e87,
      double k9cc7cb4ff26f330e,
      String k2ba75e3e7de6fe19
   ) {
      public ActivityClueTracker.ClueType kf7f7172d66c8b70e() {
         return this.k3a7272728c858a33;
      }

      public String k00c2ef7d47089e2c() {
         return this.k1d955c735ba155c6;
      }

      public double kf7a3ff42fed72de1() {
         return this.k694a11bd66771a3a;
      }

      public double k9cce32cf63c58126() {
         return this.kac9be2da38990e87;
      }

      public double k4ebb98bebf91585e() {
         return this.k9cc7cb4ff26f330e;
      }

      public String k4dd3965dfd23c2d6() {
         return this.k2ba75e3e7de6fe19;
      }
   }
}
