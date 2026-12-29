package dev.anchur.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.anchur.client.AnchurClient;
import dev.anchur.client.chunkfinder.finder.ChunkFinderManager;
import dev.anchur.client.combat.Combat;
import dev.anchur.client.hud.HudOverlay;
import dev.anchur.client.module.Module;
import dev.anchur.client.module.Modules;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.loader.api.FabricLoader;

public final class ConfigManager {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("anchurclient.json");

   public static void save() {
      JsonObject root = build();
      ChunkFinderManager.save();
      Combat.save();

      try {
         Files.createDirectories(FILE.getParent());
         Files.writeString(FILE, GSON.toJson(root), StandardCharsets.UTF_8);
      } catch (Exception var2) {
         AnchurClient.LOGGER.warn("Could not save Anchur Client config", var2);
      }
   }

   public static JsonObject build() {
      JsonObject root = new JsonObject();
      JsonObject mods = new JsonObject();

      for (Module m : Modules.ALL) {
         JsonObject o = new JsonObject();
         o.addProperty("enabled", m.isEnabled());
         o.addProperty("key", m.key);
         o.addProperty("opacity", m.opacity);
         mods.add(m.id, o);
      }

      root.add("modules", mods);
      JsonObject panels = new JsonObject();

      for (Module.Category c : Module.Category.values()) {
         JsonObject o = new JsonObject();
         if (!Float.isNaN(c.x)) {
            o.addProperty("x", c.x);
            o.addProperty("y", c.y);
         }

         o.addProperty("collapsed", c.collapsed);
         panels.add(c.name(), o);
      }

      root.add("panels", panels);
      JsonObject hud = new JsonObject();

      for (HudOverlay.Element e : HudOverlay.ELEMENTS) {
         JsonObject o = new JsonObject();
         o.addProperty("x", e.ax);
         o.addProperty("y", e.ay);
         o.addProperty("scale", e.scale);
         if (e.link != null) {
            o.addProperty("link", e.link);
         }

         hud.add(e.id, o);
      }

      root.add("hud", hud);
      JsonObject s = new JsonObject();

      for (Field f : Settings.class.getFields()) {
         if (saved(f)) {
            try {
               Object v = f.get(null);
               if (v instanceof Number n) {
                  s.addProperty(f.getName(), n);
               } else if (v instanceof Boolean b) {
                  s.addProperty(f.getName(), b);
               } else if (v instanceof String str) {
                  s.addProperty(f.getName(), str);
               }
            } catch (IllegalAccessException var13) {
            }
         }
      }

      root.add("settings", s);
      return root;
   }

   private static void extractBundledConfigs() {
      try {
         Path dir = FabricLoader.getInstance().getConfigDir();
         String[] names = {"anchurclient-combat.json", "anchurclient-finders.json"};
         for (String name : names) {
            Path target = dir.resolve(name);
            if (!Files.exists(target)) {
               try (java.io.InputStream in = ConfigManager.class.getResourceAsStream("/configs/" + name)) {
                  if (in != null) {
                     Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                  }
               }
            }
         }
      } catch (Exception var4) {
         AnchurClient.LOGGER.warn("Could not extract bundled configs", var4);
      }
   }

   public static void load() {
      extractBundledConfigs();
      ChunkFinderManager.load();
      Combat.load();
      if (!Files.exists(FILE)) {
         save();
      } else {
         try {
            JsonObject root = (JsonObject)GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), JsonObject.class);
            if (root != null) {
               apply(root, false);
            }
         } catch (Exception var1) {
            AnchurClient.LOGGER.warn("Could not load Anchur Client config", var1);
         }
      }
   }

   public static void apply(JsonObject root, boolean shared) {
      if (root.has("modules")) {
         JsonObject mods = root.getAsJsonObject("modules");

         for (Module m : Modules.ALL) {
            if (mods.has(m.id)) {
               JsonObject o = mods.getAsJsonObject(m.id);
               if (o.has("enabled") && m != Modules.CLICK_GUI) {
                  m.setEnabled(o.get("enabled").getAsBoolean());
               }

               if (o.has("key")) {
                  m.key = o.get("key").getAsInt();
               }

               if (m == Modules.CLICK_GUI && m.key < 0) {
                  m.key = m.defaultKey;
               }

               if (o.has("opacity")) {
                  m.opacity = Math.max(0.1F, Math.min(1.0F, o.get("opacity").getAsFloat()));
               }
            }
         }
      }

      if (root.has("panels")) {
         JsonObject panels = root.getAsJsonObject("panels");

         for (Module.Category c : Module.Category.values()) {
            if (panels.has(c.name())) {
               JsonObject ox = panels.getAsJsonObject(c.name());
               if (ox.has("x") && ox.has("y")) {
                  c.x = ox.get("x").getAsFloat();
                  c.y = ox.get("y").getAsFloat();
               }

               if (ox.has("collapsed")) {
                  c.collapsed = ox.get("collapsed").getAsBoolean();
               }
            }
         }
      }

      if (root.has("hud")) {
         JsonObject hud = root.getAsJsonObject("hud");

         for (HudOverlay.Element e : HudOverlay.ELEMENTS) {
            if (hud.has(e.id)) {
               JsonObject oxx = hud.getAsJsonObject(e.id);
               if (oxx.has("x")) {
                  e.ax = oxx.get("x").getAsFloat();
               }

               if (oxx.has("y")) {
                  e.ay = oxx.get("y").getAsFloat();
               }

               if (oxx.has("scale")) {
                  e.scale = Math.max(0.5F, Math.min(2.0F, oxx.get("scale").getAsFloat()));
               }

               e.link = oxx.has("link") ? oxx.get("link").getAsString() : null;
            }
         }
      }

      if (root.has("settings")) {
         JsonObject s = root.getAsJsonObject("settings");
         Settings.configVersion = 1;

         for (Field f : Settings.class.getFields()) {
            if (saved(f) && s.has(f.getName()) && (!shared || !Configs.PRIVATE.contains(f.getName()))) {
               try {
                  Class<?> t = f.getType();
                  JsonElement el = s.get(f.getName());
                  if (t == float.class) {
                     f.setFloat(null, el.getAsFloat());
                  } else if (t == int.class) {
                     f.setInt(null, el.getAsInt());
                  } else if (t == boolean.class) {
                     f.setBoolean(null, el.getAsBoolean());
                  } else if (t == String.class) {
                     f.set(null, el.getAsString());
                  }
               } catch (Exception var9) {
                  AnchurClient.LOGGER.warn("Ignoring bad setting {}", f.getName());
               }
            }
         }

         if (!s.has("configVersion") || s.get("configVersion").getAsInt() < 2) {
            Settings.spotifyAccent = false;
            Settings.configVersion = 2;
         }

         if (Settings.configVersion < 3) {
            Settings.panelColor = -15329251;
            Settings.pillColor = -15329251;
            Settings.panelOpacity = 0.9F;
            Settings.hudOpacity = 0.86F;
            Settings.hudPillShape = 1;
            Settings.uiFont = 1;
            Settings.configVersion = 3;
         }

         if (Settings.configVersion < 4) {
            Settings.frostUi = true;
            Settings.glassUi = false;
            Settings.hudOutline = false;
            Settings.configVersion = 4;
         }

         if (Settings.configVersion < 5) {
            Settings.panelColor = -14802389;
            Settings.pillColor = -14802389;
            Settings.panelOpacity = 0.9F;
            Settings.menuHints = false;
            Settings.menuBlur = false;
            Settings.dimBackground = false;
            Settings.uiFont = 0;
            Settings.configVersion = 5;
         }

         if (Settings.configVersion < 6) {
            Settings.panelColor = -15592681;
            Settings.pillColor = -15592681;
            Settings.panelOpacity = 0.9F;
            Settings.hudOpacity = 0.86F;
            Settings.hudStyle = 0;
            Settings.hudOutline = false;
            Settings.frostUi = true;
            Settings.moduleListStyle = 2;
            Settings.configVersion = 6;
         }

         if (Settings.configVersion < 7) {
            Settings.hudGlow = true;
            Settings.configVersion = 7;
         }

         if (Settings.configVersion < 8) {
            Settings.hudStyle = 8;
            Settings.hudGlow = false;
            Settings.hudOutline = false;
            Settings.hudScale = Math.min(1.6F, Math.max(Settings.hudScale, 1.15F));
            Settings.configVersion = 8;
         }

         if (Settings.configVersion < 9) {
            Settings.spotifyStyle = 0;
            Settings.configVersion = 9;
         }

         if (Settings.configVersion < 10) {
            Settings.hudStyle = 9;
            Settings.hudGlow = false;
            Settings.hudOutline = false;
            Settings.configVersion = 10;
         }

         if (Settings.configVersion < 11) {
            Settings.configVersion = 11;
         }

         if (Settings.configVersion < 12) {
            Settings.spotifyLyricsMode = Settings.spotifyLyrics ? 1 : 0;
            Settings.configVersion = 12;
         }

         if (Settings.configVersion < 13) {
            Settings.moduleListStyle = 3;
            Settings.spotifyConnectLyrics = false;
            Settings.configVersion = 13;
         }

         if (Settings.configVersion < 14) {
            Settings.panelOpacity = 0.4F;
            Settings.hudOpacity = 0.4F;
            Settings.configVersion = 14;
         }

         if (Settings.configVersion < 15) {
            Settings.menuBlurStrength = 1.0F;
            Settings.configVersion = 15;
         }

         if (Settings.configVersion < 16) {
            Settings.storageEspList = Settings.blockEspList;
            Settings.storageEspRange = Settings.blockEspRange;
            Settings.storageEspTracer = Settings.blockEspTracer;
            Settings.blockEspList = "@default";
            Settings.blockEspRange = 128;
            Settings.blockEspTracer = false;
            Settings.blockEspMode = 4;
            Settings.storageEspMode = 4;
            Settings.blockEspLine = 1.0F;
            Settings.configVersion = 16;
         }

         if (Settings.configVersion < 17) {
            Settings.moduleListStyle = 4;
            Settings.configVersion = 17;
         }

         if (Settings.configVersion < 18) {
            if (Settings.activityColor == -50373 && Settings.activityEspMode == 1) {
               Settings.activityColor = -14630848;
               Settings.activityEspMode = 5;
               if (Settings.activityLine == 1.5F) {
                  Settings.activityLine = 1.0F;
               }
            }

            Settings.configVersion = 18;
         }

         if (Settings.configVersion < 19) {
            if (Settings.autoCrystalPlaceDelay == 1 && Settings.autoCrystalBreakDelay == 1) {
               Settings.autoCrystalBreakDelay = 0;
               Settings.autoCrystalPlaceDelay = 0;
            }

            Settings.autoCrystalRange = Math.min(5.0F, Settings.autoCrystalRange);
            Settings.configVersion = 19;
         }

         if (Settings.configVersion < 20) {
            Settings.hudIcons = true;
            Settings.hudServer = true;
            Settings.hudPing = true;
            Settings.hudFps = true;
            Settings.hudPillShape = 0;
            if (Settings.hudRoundness < 8.0F) {
               Settings.hudRoundness = 10.0F;
            }

            boolean timeIn = HudOverlay.TIME.link != null;
            boolean userIn = HudOverlay.USER.link != null;
            HudOverlay.FPS.link = "name";
            HudOverlay.PING.link = "fps";
            HudOverlay.SERVER.link = "ping";
            HudOverlay.TIME.link = timeIn ? "server" : null;
            HudOverlay.USER.link = userIn ? (timeIn ? "time" : "server") : null;
            Settings.configVersion = 20;
         }
      }
   }

   private static boolean saved(Field f) {
      int mod = f.getModifiers();
      return Modifier.isStatic(mod) && !Modifier.isFinal(mod);
   }

   private ConfigManager() {
   }
}
