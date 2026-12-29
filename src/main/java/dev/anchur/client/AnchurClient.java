package dev.anchur.client;

import dev.anchur.client.basefinder.BaseFinders;
import dev.anchur.client.basefinder.TunnelBaseFinder;
import dev.anchur.client.basefinder.UndergroundFinder;
import dev.anchur.client.camera.CameraState;
import dev.anchur.client.chunkfinder.finder.ChunkFinderManager;
import dev.anchur.client.combat.Combat;
import dev.anchur.client.config.ConfigManager;
import dev.anchur.client.config.Settings;
import dev.anchur.client.hud.HudExtras;
import dev.anchur.client.hud.Minimap;
import dev.anchur.client.hud.Notifications;
import dev.anchur.client.hud.Stats;
import dev.anchur.client.module.AnchorMacro;
import dev.anchur.client.module.AutoInvTotem;
import dev.anchur.client.module.AutoRtp;
import dev.anchur.client.module.AutoTpa;
import dev.anchur.client.module.Binds;
import dev.anchur.client.module.BlockNotify;
import dev.anchur.client.module.ChatMacros;
import dev.anchur.client.module.CrystalOptimizer;
import dev.anchur.client.module.FastPlace;
import dev.anchur.client.module.HoverTotem;
import dev.anchur.client.module.Module;
import dev.anchur.client.module.Modules;
import dev.anchur.client.module.PlayerDetect;
import dev.anchur.client.module.SafeAnchor;
import dev.anchur.client.playerbypass.PlayerBypassModule;
import dev.anchur.client.protect.SkinProtect;
import dev.anchur.client.render.ActivityEsp;
import dev.anchur.client.render.BlockEsp;
import dev.anchur.client.render.CustomSky;
import dev.anchur.client.render.HoleEsp;
import dev.anchur.client.render.JumpEffects;
import dev.anchur.client.render.LightFinder;
import dev.anchur.client.render.PotatoMode;
import dev.anchur.client.render.WorldOverlay;
import dev.anchur.client.render.caves.GeodeFinder;
import dev.anchur.client.render.knife.Knife;
import dev.anchur.client.ui.Sounds;
import dev.anchur.client.ui.AnchurScreen;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.class_124;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3675;
import net.minecraft.class_442;
import net.minecraft.class_3675.class_306;
import net.minecraft.class_3675.class_307;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AnchurClient implements ClientModInitializer {
   public static final String MOD_ID = "anchurclient";
   public static final Logger LOGGER = LoggerFactory.getLogger("Anchur Client");
   private static final Set<String> BIND_DOWN = new HashSet<>();
   private static boolean menuKeyWasDown;
   private static String lastTitle;
   private static boolean sprintWasOn;
   private static Object weatherLevel;
   private static boolean wasRaining;
   private static boolean wasThundering;

   public void onInitializeClient() {
      PlayerBypassModule.register();
      LOGGER.debug("Anchur Client modules: {}", Modules.ALL.size());
      ConfigManager.load();
      AutoRtp.register();
      ClientTickEvents.END_CLIENT_TICK.register(AnchurClient::tick);
      CustomSky.register();
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)mc -> ConfigManager.save());
      LOGGER.info("Anchur Client loaded (mobile={}) - press the ClickGUI bind (Right Shift by default) to open the click GUI", Mobile.IS_MOBILE);
   }

   private static void tick(class_310 mc) {
      long win = mc.method_22683().method_4490();
      int menuKey = Modules.CLICK_GUI.key >= 0 ? Modules.CLICK_GUI.key : Modules.CLICK_GUI.defaultKey;
      boolean menuDown = Binds.isDown(win, menuKey);
      if (menuDown && !menuKeyWasDown && (mc.field_1755 == null || mc.field_1755 instanceof class_442)) {
         mc.method_1507(new AnchurScreen());
      }

      menuKeyWasDown = menuDown;
      String title = Settings.windowTitle + "|" + Settings.windowTitleMode;
      if (!title.equals(lastTitle)) {
         lastTitle = title;
         mc.method_24288();
      }

      Stats.tick(mc);
      CameraState.tick(mc);
      PotatoMode.tick(mc);
      SkinProtect.tick(mc);
      if (Modules.MINIMAP.isEnabled()) {
         Minimap.tick(mc);
      }

      PlayerDetect.tick(mc);
      FastPlace.tick(mc);
      AutoTpa.tick(mc);
      AutoRtp.tick(mc);
      ChatMacros.tick(mc);
      BlockNotify.tick(mc);
      AutoInvTotem.tick(mc);
      HoverTotem.tick(mc);
      CrystalOptimizer.tick(mc);
      AnchorMacro.tick(mc);
      SafeAnchor.tick(mc);
      Combat.tick(mc);
      ChunkFinderManager.tick(mc);
      BaseFinders.tick(mc);
      TunnelBaseFinder.tick(mc);
      GeodeFinder.tick(mc);
      LightFinder.tick(mc);
      BlockEsp.tick(mc);
      HoleEsp.tick(mc);
      ActivityEsp.tick(mc);
      JumpEffects.tick(mc);
      Knife.tick(mc);
      UndergroundFinder.tick(mc);
      HudExtras.tick(mc);
      WorldOverlay.tick(mc);

      for (Module m : Modules.ALL) {
         if (m != Modules.CLICK_GUI) {
            boolean kd = Binds.isDown(win, m.key);
            boolean was = BIND_DOWN.contains(m.id);
            if (kd && !was && mc.field_1755 == null && mc.field_1724 != null) {
               m.toggle();
               Sounds.toggle(m.isEnabled());
               ConfigManager.save();
            }

            if (kd) {
               BIND_DOWN.add(m.id);
            } else {
               BIND_DOWN.remove(m.id);
            }
         }
      }

      sprint(mc);
      weather(mc);
   }

   private static void sprint(class_310 mc) {
      if (mc.field_1724 != null) {
         if (Modules.SPRINT.isEnabled()) {
            boolean forward = mc.field_1690.field_1894.method_1434();
            boolean canSprint = forward
               && !mc.field_1724.method_5715()
               && !mc.field_1724.method_6115()
               && (mc.field_1724.method_7344().method_7586() > 6 || mc.field_1724.method_31549().field_7478);
            mc.field_1690.field_1867.method_23481(canSprint || isPhysicallyDown(mc, mc.field_1690.field_1867));
            sprintWasOn = true;
         } else if (sprintWasOn) {
            mc.field_1690.field_1867.method_23481(isPhysicallyDown(mc, mc.field_1690.field_1867));
            sprintWasOn = false;
         }
      }
   }

   private static void weather(class_310 mc) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         boolean rain = mc.field_1687.method_8419();
         boolean thunder = mc.field_1687.method_8546();
         if (weatherLevel != mc.field_1687) {
            weatherLevel = mc.field_1687;
            wasRaining = rain;
            wasThundering = thunder;
         } else {
            if (Modules.WEATHER.isEnabled()) {
               if (Settings.weatherThunder && thunder != wasThundering) {
                  notify(mc, thunder ? "A thunderstorm has started" : "The thunderstorm is over", thunder ? class_124.field_1054 : class_124.field_1060);
               } else if (Settings.weatherRain && rain != wasRaining) {
                  notify(mc, rain ? "It started raining" : "The rain stopped", rain ? class_124.field_1075 : class_124.field_1060);
               }
            }

            wasRaining = rain;
            wasThundering = thunder;
         }
      } else {
         weatherLevel = null;
      }
   }

   private static void notify(class_310 mc, String text, class_124 colour) {
      Notifications.alert(Modules.WEATHER, text, colour.method_532() == null ? 16777215 : colour.method_532());
   }

   private static boolean isPhysicallyDown(class_310 mc, class_304 key) {
      class_306 k = KeyBindingHelper.getBoundKeyOf(key);
      return k.method_1442() == class_307.field_1668 && k.method_1444() >= 0 ? class_3675.method_15987(mc.method_22683(), k.method_1444()) : false;
   }
}
