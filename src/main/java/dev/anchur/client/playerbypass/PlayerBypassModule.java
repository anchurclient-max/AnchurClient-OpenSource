package dev.anchur.client.playerbypass;

import dev.anchur.client.AnchurClient;
import dev.anchur.client.config.Settings;
import dev.anchur.client.module.AutoRtp;
import dev.anchur.client.module.Module;
import dev.anchur.client.module.Modules;
import dev.anchur.client.module.Setting;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents.Load;
import net.minecraft.class_2596;
import net.minecraft.class_310;
import net.minecraft.class_638;

public final class PlayerBypassModule {
   public static final Module MODULE = new Module(
         "playerbypass",
         "Player Finder",
         "Estimates where players are or were recently, by spotting mobs that were already loaded before you arrived",
         Module.Category.DONUT,
         "\ue1a4",
         false
      )
      .item("item/ender_eye")
      .with(
         Setting.color("Colour", () -> Settings.pbColor, var0 -> Settings.pbColor = var0),
         Setting.number("Y level", -64.0F, 320.0F, 1.0F, "", () -> Settings.pbPlateY, var0 -> Settings.pbPlateY = (int)Math.round(var0)),
         Modules.chunkEdge(),
         Setting.bool("Tracer", () -> Settings.pbTracer, var0 -> Settings.pbTracer = var0),
         Setting.number("Keep marks", 0.0F, 1440.0F, 15.0F, "min", () -> Settings.pbKeep, var0 -> Settings.pbKeep = (int)Math.round(var0)),
         Setting.action("Clear marks", PlayerMarks::clear),
         Setting.bool("Auto RTP", AutoRtp::isRunning, var0 -> {
            if (var0) {
               AutoRtp.start();
            } else {
               AutoRtp.stop();
            }
         }),
         Setting.bool("RTP East", () -> Settings.autoRtpEast, var0 -> Settings.autoRtpEast = var0),
         Setting.bool("RTP West", () -> Settings.autoRtpWest, var0 -> Settings.autoRtpWest = var0),
         Setting.bool("RTP EU West", () -> Settings.autoRtpEuWest, var0 -> Settings.autoRtpEuWest = var0),
         Setting.bool("RTP EU Central", () -> Settings.autoRtpEuCentral, var0 -> Settings.autoRtpEuCentral = var0),
         Setting.bool("RTP Asia", () -> Settings.autoRtpAsia, var0 -> Settings.autoRtpAsia = var0),
         Setting.bool("RTP Oceania", () -> Settings.autoRtpOceania, var0 -> Settings.autoRtpOceania = var0),
         Setting.number("RTP delay", 0.0F, 200.0F, 5.0F, "t", () -> Settings.autoRtpDelay, var0 -> Settings.autoRtpDelay = (int)Math.round(var0)),
         Setting.bool("Stop RTP on find", () -> Settings.autoRtpStop, var0 -> Settings.autoRtpStop = var0),
         Setting.bool("Disconnect on find", () -> Settings.autoRtpLeave, var0 -> Settings.autoRtpLeave = var0),
         Setting.number(
               "Disconnect delay", 0.0F, 100.0F, 5.0F, "t", () -> Settings.autoRtpLeaveDelay, var0 -> Settings.autoRtpLeaveDelay = (int)Math.round(var0)
            )
            .visibleWhen(() -> Settings.autoRtpLeave)
      );
   private static PlayerBypass detector;
   private static volatile boolean running;
   private static class_638 world;

   public static void register() {
      if (!Modules.ALL.contains(MODULE)) {
         Modules.ALL.add(Modules.ALL.indexOf(Modules.CHUNK_FINDER) + 1, MODULE);
         ClientTickEvents.START_CLIENT_TICK.register(PlayerBypassModule::tick);
         ClientEntityEvents.ENTITY_LOAD.register((Load)(var0, var1) -> {
            if (running) {
               guard(() -> detector.onEntityLoad(var0));
            }
         });
      }
   }

   private static void tick(class_310 var0) {
      boolean var1 = MODULE.isEnabled();
      if (var1 != running) {
         if (var1) {
            if (detector == null) {
               detector = new PlayerBypass();
            }

            world = var0.field_1687;
            running = true;
            guard(detector::onEnable);
         } else {
            running = false;
            detector.onDisable();
         }
      }

      if (running) {
         if (var0.field_1687 == null && world != null) {
            world = null;
            guard(detector::onLeave);
         }

         guard(detector::onTick);
      }

      PlayerMarks.tick(var0, active());
   }

   public static void worldChanged(class_638 var0) {
      if (running && var0 != world) {
         class_638 var1 = world;
         world = var0;
         if (var1 != null) {
            guard(detector::onLeave);
         }

         if (var0 != null) {
            guard(detector::onJoin);
         }
      }
   }

   public static void packet(class_2596<?> var0) {
      if (running) {
         try {
            detector.onPacket(var0);
         } catch (RuntimeException var2) {
            AnchurClient.LOGGER.warn("Player Finder skipped a packet", var2);
         }
      }
   }

   public static PlayerBypass active() {
      return running ? detector : null;
   }

   public static Set<String> privateSettings(Set<String> var0) {
      HashSet var1 = new HashSet<>(var0);
      var1.addAll(List.of("pbAutoTp", "pbTpCommand", "pbMenuItem"));
      return Set.copyOf(var1);
   }

   private static void guard(Runnable var0) {
      try {
         var0.run();
      } catch (RuntimeException var2) {
         AnchurClient.LOGGER.error("Player Finder hit an error and was turned off", var2);
         running = false;
         MODULE.setEnabled(false);
         detector = null;
      }
   }

   private PlayerBypassModule() {
   }
}
