package dev.anchur.client.module;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.anchur.client.config.Settings;
import dev.anchur.client.playerbypass.PlayerBypass;
import dev.anchur.client.playerbypass.PlayerBypassModule;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_419;
import net.minecraft.class_442;
import net.minecraft.class_500;
import net.minecraft.class_638;

public final class AutoRtp {
   private static final int NO_TELEPORT = 200;
   private static final int LOOK = 30;
   private static boolean running;
   private static boolean waiting;
   private static int index;
   private static int sinceSent;
   private static int timer;
   private static int leaveIn = -1;
   private static int foundX;
   private static int foundZ;
   private static class_638 level;
   private static double lastX;
   private static double lastZ;

   private AutoRtp() {
   }

   public static void register() {
      ClientCommandRegistrationCallback.EVENT
         .register(
            (ClientCommandRegistrationCallback)(dispatcher, access) -> dispatcher.register(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal("artp")
                           .executes(AutoRtp::startCommand))
                        .then(ClientCommandManager.literal("start").executes(AutoRtp::startCommand)))
                     .then(ClientCommandManager.literal("stop").executes(c -> {
                        stop();
                        return 1;
                     })))
                  .then(ClientCommandManager.literal("status").executes(c -> {
                     status();
                     return 1;
                  }))
            )
         );
   }

   private static int startCommand(CommandContext<FabricClientCommandSource> c) {
      start();
      return 1;
   }

   public static boolean isRunning() {
      return running;
   }

   public static void start() {
      class_310 mc = class_310.method_1551();
      if (mc.field_1724 != null) {
         if (commands().isEmpty()) {
            halt();
            say("no region is switched on. Pick at least one in the Player Finder settings.");
         } else {
            if (!PlayerBypassModule.MODULE.isEnabled()) {
               PlayerBypassModule.MODULE.setEnabled(true);
               say("switched Player Finder on, it does the searching.");
            }

            halt();
            running = true;
            level = mc.field_1687;
            lastX = mc.field_1724.method_23317();
            lastZ = mc.field_1724.method_23321();
            say("started: " + String.join(", ", commands()));
         }
      }
   }

   public static void stop() {
      halt();
      say("stopped.");
   }

   private static void halt() {
      waiting = false;
      running = false;
      sinceSent = 0;
      timer = 0;
      index = 0;
      leaveIn = -1;
   }

   private static void status() {
      say(
         (running ? "running" : "not running")
            + ", waits "
            + Settings.autoRtpDelay
            + " ticks, regions: "
            + (commands().isEmpty() ? "none" : String.join(", ", commands()))
      );
   }

   public static void found(int x, int z) {
      if (running) {
         if (Settings.autoRtpStop || Settings.autoRtpLeave) {
            halt();
            say("found somebody around " + x + ", " + z + ". Stopped, switch it on again or type /artp to go on.");
         }

         if (Settings.autoRtpLeave) {
            foundX = x;
            foundZ = z;
            leaveIn = Settings.autoRtpLeaveDelay;
         }
      }
   }

   public static void tick(class_310 mc) {
      if (running || leaveIn >= 0) {
         if (mc.field_1687 != null && mc.field_1724 != null) {
            if (leaveIn >= 0 && leaveIn-- == 0) {
               leaveIn = -1;
               if (mc.method_1562() != null) {
                  mc.method_1562().method_48296().method_10747(class_2561.method_43470("Anchur Auto RTP: player found around " + foundX + ", " + foundZ));
               }
            } else if (running) {
               PlayerBypass detector = PlayerBypassModule.active();
               if (!PlayerBypassModule.MODULE.isEnabled()) {
                  halt();
                  say("stopped, because Player Finder is off.");
               } else {
                  double x = mc.field_1724.method_23317();
                  double z = mc.field_1724.method_23321();
                  boolean teleported = mc.field_1687 != level || Math.hypot(x - lastX, z - lastZ) >= 64.0;
                  level = mc.field_1687;
                  lastX = x;
                  lastZ = z;
                  if (teleported) {
                     waiting = false;
                     timer = 30 + Settings.autoRtpDelay;
                  }

                  if (waiting) {
                     if (++sinceSent < 200) {
                        return;
                     }

                     waiting = false;
                  }

                  if (detector == null || detector.scanning()) {
                     timer = Math.max(timer, 30 + Settings.autoRtpDelay);
                  } else if (timer > 0) {
                     timer--;
                  } else if (mc.field_1724.method_5805() && mc.method_1562() != null) {
                     List<String> commands = commands();
                     if (!commands.isEmpty()) {
                        mc.method_1562().method_45730(commands.get(index % commands.size()));
                        index = (index + 1) % commands.size();
                        waiting = true;
                        sinceSent = 0;
                        timer = Settings.autoRtpDelay;
                     }
                  }
               }
            }
         } else {
            if (mc.field_1755 instanceof class_442 || mc.field_1755 instanceof class_500 || mc.field_1755 instanceof class_419) {
               halt();
            }
         }
      }
   }

   private static List<String> commands() {
      List<String> out = new ArrayList<>(6);
      if (Settings.autoRtpEast) {
         out.add("rtp east");
      }

      if (Settings.autoRtpWest) {
         out.add("rtp west");
      }

      if (Settings.autoRtpEuWest) {
         out.add("rtp eu west");
      }

      if (Settings.autoRtpEuCentral) {
         out.add("rtp eu central");
      }

      if (Settings.autoRtpAsia) {
         out.add("rtp asia");
      }

      if (Settings.autoRtpOceania) {
         out.add("rtp oceania");
      }

      return out;
   }

   private static void say(String text) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1724 != null) {
         mc.field_1724.method_7353(class_2561.method_43470("§d[Anchur] §fAuto RTP: " + text), false);
      }
   }
}
