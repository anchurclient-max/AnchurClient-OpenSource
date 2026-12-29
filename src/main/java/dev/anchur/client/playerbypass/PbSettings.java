package dev.anchur.client.playerbypass;

import dev.anchur.client.config.Settings;
import dev.anchur.client.hud.Notifications;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;
import net.minecraft.class_2561;
import net.minecraft.class_310;

abstract class PbSettings {
   protected final class_310 mc = class_310.method_1551();
   protected final PbSettings.Num minAge = new PbSettings.Num(() -> 10.0);
   protected final PbSettings.Num minSigns = new PbSettings.Num(() -> 2.0);
   protected final PbSettings.Num memory = new PbSettings.Num(() -> 15.0);
   protected final PbSettings.Flag chat = new PbSettings.Flag(() -> true, var0 -> {});
   protected final PbSettings.Flag popUp = new PbSettings.Flag(() -> true, var0 -> {});
   protected final PbSettings.Flag sound = new PbSettings.Flag(() -> true, var0 -> {});
   protected final PbSettings.Flag packetClues = new PbSettings.Flag(() -> true, var0 -> {});
   protected final PbSettings.Flag returnSurvey = new PbSettings.Flag(() -> false, var0 -> {});
   protected final PbSettings.Num surveyAway = new PbSettings.Num(() -> 20.0);
   protected final PbSettings.Num surveySimDist = new PbSettings.Num(() -> 4.0);
   protected final PbSettings.Flag pinpoint = new PbSettings.Flag(() -> true, var0 -> {});
   protected final PbSettings.Flag autoTP = new PbSettings.Flag(() -> false, var0 -> {});
   protected final PbSettings.Flag stopOnFind = new PbSettings.Flag(() -> true, var0 -> {});
   protected final PbSettings.Str tPCommand = new PbSettings.Str(() -> "/rtp");
   protected final PbSettings.Str menuItem = new PbSettings.Str(() -> "");
   protected final PbSettings.Num tPDelay = new PbSettings.Num(() -> 3.0);
   protected final PbSettings.Num tPTimeout = new PbSettings.Num(() -> 8.0);
   protected final PbSettings.Num maxRTPs = new PbSettings.Num(() -> 0.0);
   protected final PbSettings.Flag debugLogs = new PbSettings.Flag(() -> false, var0 -> {});

   protected void chatLine(String var1) {
      if (this.mc.field_1724 != null) {
         this.mc.field_1724.method_7353(class_2561.method_43470(var1), false);
      }
   }

   protected void alert(String var1, String var2) {
      Notifications.found(PlayerBypassModule.MODULE, var1, var2, Settings.pbColor);
   }

   protected record Flag(BooleanSupplier get, Consumer<Boolean> put) {
      Boolean getValue() {
         return this.get.getAsBoolean();
      }

      void set(boolean var1) {
         this.put.accept(var1);
      }
   }

   protected record Num(DoubleSupplier get) {
      Double getValue() {
         return this.get.getAsDouble();
      }
   }

   protected record Str(Supplier<String> get) {
      String getValue() {
         return this.get.get();
      }
   }
}
