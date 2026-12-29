package dev.anchur.client.config;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dev.anchur.client.AnchurClient;
import dev.anchur.client.playerbypass.PlayerBypassModule;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;
import java.util.Set;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_310;

public final class Configs {
   public static final int SLOTS = 5;
   public static final String SERVER = "https://vice-configs.vice-cfg.workers.dev";
   public static final Set<String> PRIVATE = PlayerBypassModule.privateSettings(
      Set.of(
         "protectName",
         "protectOthersName",
         "skinProtectName",
         "autoTpaTarget",
         "chatMacro1",
         "chatMacro2",
         "chatMacro3",
         "chatMacro4",
         "lightFinderCaveSeed",
         "windowTitle",
         "windowTitleMode",
         "fakeMoney",
         "fakeShards",
         "fakeKills",
         "fakeDeaths",
         "fakePlaytime",
         "configServer"
      )
   );
   private static final Gson GSON = new Gson();
   private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("anchurclient-configs");
   private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8L)).build();
   private static final Configs.Slot[] SLOT_INFO = new Configs.Slot[5];
   private static boolean scanned;
   public static volatile String status = "";
   public static volatile boolean statusError;
   public static volatile boolean busy;
   public static volatile String lastCode = "";
   private static final String TEXT_PREFIX = "ANCHUR1:";

   public static Configs.Slot slot(int i) {
      if (!scanned) {
         scanned = true;

         for (int s = 0; s < 5; s++) {
            SLOT_INFO[s] = readInfo(s);
         }
      }

      return SLOT_INFO[i];
   }

   private static Path file(int i) {
      return DIR.resolve("slot" + (i + 1) + ".json");
   }

   private static Configs.Slot readInfo(int i) {
      try {
         if (!Files.exists(file(i))) {
            return null;
         } else {
            JsonObject o = (JsonObject)GSON.fromJson(Files.readString(file(i), StandardCharsets.UTF_8), JsonObject.class);
            if (o != null && o.has("config")) {
               String name = o.has("name") ? o.get("name").getAsString() : "Config " + (i + 1);
               return new Configs.Slot(name, o.has("saved") ? o.get("saved").getAsLong() : 0L);
            } else {
               return null;
            }
         }
      } catch (Exception var3) {
         return null;
      }
   }

   public static void save(int i, String name) {
      try {
         ConfigManager.save();
         JsonObject o = new JsonObject();
         String n = name != null && !name.isBlank() ? name.trim() : "Config " + (i + 1);
         if (n.length() > 24) {
            n = n.substring(0, 24);
         }

         o.addProperty("name", n);
         o.addProperty("saved", System.currentTimeMillis());
         o.add("config", ConfigManager.build());
         Files.createDirectories(DIR);
         Files.writeString(file(i), GSON.toJson(o), StandardCharsets.UTF_8);
         SLOT_INFO[i] = new Configs.Slot(n, System.currentTimeMillis());
         say("Saved to " + n, false);
      } catch (Exception var4) {
         AnchurClient.LOGGER.warn("Could not save config slot {}", i + 1, var4);
         say("Could not save that config", true);
      }
   }

   public static void load(int i) {
      try {
         JsonObject o = (JsonObject)GSON.fromJson(Files.readString(file(i), StandardCharsets.UTF_8), JsonObject.class);
         ConfigManager.apply(o.getAsJsonObject("config"), false);
         ConfigManager.save();
         say("Loaded " + slot(i).name(), false);
      } catch (Exception var2) {
         AnchurClient.LOGGER.warn("Could not load config slot {}", i + 1, var2);
         say("Could not load that config", true);
      }
   }

   public static void rename(int i, String name) {
      Configs.Slot s = slot(i);
      if (s != null && name != null && !name.isBlank()) {
         try {
            JsonObject o = (JsonObject)GSON.fromJson(Files.readString(file(i), StandardCharsets.UTF_8), JsonObject.class);
            String n = name.trim();
            if (n.length() > 24) {
               n = n.substring(0, 24);
            }

            o.addProperty("name", n);
            Files.writeString(file(i), GSON.toJson(o), StandardCharsets.UTF_8);
            SLOT_INFO[i] = new Configs.Slot(n, s.saved());
         } catch (Exception var5) {
            say("Could not rename that config", true);
         }
      }
   }

   public static void delete(int i) {
      try {
         if (Files.exists(file(i))) {
            Path bin = DIR.resolve("deleted");
            Files.createDirectories(bin);
            Files.move(file(i), bin.resolve("slot" + (i + 1) + "-" + System.currentTimeMillis() + ".json"));
         }

         SLOT_INFO[i] = null;
         say("Config removed", false);
      } catch (Exception var2) {
         say("Could not remove that config", true);
      }
   }

   public static String server() {
      String s = "https://vice-configs.vice-cfg.workers.dev";

      while (s.endsWith("/")) {
         s = s.substring(0, s.length() - 1);
      }

      return s;
   }

   public static void share(int i) {
      if (!busy) {
         String server = server();
         if (server.isEmpty()) {
            say("No config server set yet", true);
         } else {
            JsonObject config;
            try {
               if (i >= 0) {
                  JsonObject o = (JsonObject)GSON.fromJson(Files.readString(file(i), StandardCharsets.UTF_8), JsonObject.class);
                  config = o.getAsJsonObject("config").deepCopy();
               } else {
                  config = ConfigManager.build();
               }
            } catch (Exception var5) {
               say("Could not read that config", true);
               return;
            }

            if (config.has("settings")) {
               for (String k : PRIVATE) {
                  config.getAsJsonObject("settings").remove(k);
               }
            }

            String body = GSON.toJson(config);
            busy = true;
            say("Uploading...", false);
            HttpRequest req = HttpRequest.newBuilder(URI.create(server + "/c"))
               .timeout(Duration.ofSeconds(15L))
               .header("Content-Type", "application/json")
               .header("User-Agent", "AnchurClient")
               .POST(BodyPublishers.ofString(body, StandardCharsets.UTF_8))
               .build();
            HTTP.sendAsync(req, BodyHandlers.ofString()).whenComplete((res, err) -> {
               busy = false;
               if (err == null && res != null) {
                  try {
                     JsonObject o = (JsonObject)GSON.fromJson(res.body(), JsonObject.class);
                     if (res.statusCode() != 200 || o == null || !o.has("code")) {
                        say(o != null && o.has("error") ? o.get("error").getAsString() : "The server refused it (" + res.statusCode() + ")", true);
                        return;
                     }

                     String code = o.get("code").getAsString();
                     lastCode = code;
                     class_310.method_1551().execute(() -> class_310.method_1551().field_1774.method_1455(code));
                     say("Code " + code + " copied. Share it with anyone using Anchur", false);
                  } catch (Exception var4x) {
                     say("The server sent something odd back", true);
                  }
               } else {
                  say("Could not reach the config server", true);
               }
            });
         }
      }
   }

   public static void loadCode(String code, int intoSlot) {
      if (!busy) {
         String c = code == null ? "" : code.trim();
         if (!c.matches("\\d{5}")) {
            say("A code is 5 digits", true);
         } else {
            String server = server();
            if (server.isEmpty()) {
               say("No config server set yet", true);
            } else {
               busy = true;
               say("Getting " + c + "...", false);
               HttpRequest req = HttpRequest.newBuilder(URI.create(server + "/c/" + c))
                  .timeout(Duration.ofSeconds(15L))
                  .header("User-Agent", "AnchurClient")
                  .GET()
                  .build();
               HTTP.sendAsync(req, BodyHandlers.ofString()).whenComplete((res, err) -> {
                  busy = false;
                  if (err == null && res != null) {
                     if (res.statusCode() == 404) {
                        say("No config with that code", true);
                     } else if (res.statusCode() != 200) {
                        say("The server refused it (" + res.statusCode() + ")", true);
                     } else {
                        JsonObject config;
                        try {
                           config = (JsonObject)GSON.fromJson(res.body(), JsonObject.class);
                           if (config == null || !config.has("settings")) {
                              throw new IllegalStateException();
                           }
                        } catch (Exception var6) {
                           say("That code is not a Anchur config", true);
                           return;
                        }

                        class_310.method_1551().execute(() -> {
                           try {
                              if (config.has("settings")) {
                                 for (String k : PRIVATE) {
                                    config.getAsJsonObject("settings").remove(k);
                                 }
                              }

                              if (intoSlot >= 0) {
                                 JsonObject o = new JsonObject();
                                 o.addProperty("name", "Code " + c);
                                 o.addProperty("saved", System.currentTimeMillis());
                                 o.add("config", config);
                                 Files.createDirectories(DIR);
                                 Files.writeString(file(intoSlot), GSON.toJson(o), StandardCharsets.UTF_8);
                                 SLOT_INFO[intoSlot] = new Configs.Slot("Code " + c, System.currentTimeMillis());
                              }

                              ConfigManager.apply(config, true);
                              ConfigManager.save();
                              say("Loaded config " + c, false);
                           } catch (Exception var5) {
                              AnchurClient.LOGGER.warn("Could not load shared config {}", c, var5);
                              say("Could not load that config", true);
                           }
                        });
                     }
                  } else {
                     say("Could not reach the config server", true);
                  }
               });
            }
         }
      }
   }

   public static void copyText() {
      try {
         ConfigManager.save();
         JsonObject config = ConfigManager.build();
         if (config.has("settings")) {
            for (String k : PRIVATE) {
               config.getAsJsonObject("settings").remove(k);
            }
         }

         ByteArrayOutputStream bytes = new ByteArrayOutputStream();

         try (GZIPOutputStream gz = new GZIPOutputStream(bytes)) {
            gz.write(GSON.toJson(config).getBytes(StandardCharsets.UTF_8));
         }

         String var10 = "ANCHUR1:" + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes.toByteArray());
         class_310.method_1551().field_1774.method_1455(var10);
         say("Text code copied (" + var10.length() + " characters). Paste it in Anchur with Paste code", false);
      } catch (Exception var7) {
         AnchurClient.LOGGER.warn("Could not make a config text code", var7);
         say("Could not make a text code", true);
      }
   }

   public static void paste(String clip) {
      String t = clip == null ? "" : clip.replaceAll("\\s", "");
      if (t.isEmpty()) {
         say("Nothing on the clipboard", true);
      } else if (t.matches("\\d{5}")) {
         loadCode(t, freeSlot());
      } else {
         int at = t.indexOf("ANCHUR1:");
         if (at < 0) {
            say("That is not a Anchur config code", true);
         } else {
            JsonObject config;
            try {
               byte[] raw = Base64.getUrlDecoder().decode(t.substring(at + "ANCHUR1:".length()));
               GZIPInputStream gz = new GZIPInputStream(new ByteArrayInputStream(raw));

               byte[] json;
               try {
                  json = gz.readNBytes(4194304);
               } catch (Throwable var10) {
                  try {
                     gz.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
                  }

                  throw var10;
               }

               gz.close();
               config = (JsonObject)GSON.fromJson(new String(json, StandardCharsets.UTF_8), JsonObject.class);
               if (config == null || !config.has("settings")) {
                  throw new IllegalStateException();
               }
            } catch (Exception var12) {
               say("That code is broken or not a Anchur config", true);
               return;
            }

            try {
               for (String k : PRIVATE) {
                  config.getAsJsonObject("settings").remove(k);
               }

               int slot = freeSlot();
               if (slot >= 0) {
                  JsonObject o = new JsonObject();
                  o.addProperty("name", "Pasted config");
                  o.addProperty("saved", System.currentTimeMillis());
                  o.add("config", config);
                  Files.createDirectories(DIR);
                  Files.writeString(file(slot), GSON.toJson(o), StandardCharsets.UTF_8);
                  SLOT_INFO[slot] = new Configs.Slot("Pasted config", System.currentTimeMillis());
               }

               ConfigManager.apply(config, true);
               ConfigManager.save();
               say(slot >= 0 ? "Loaded the pasted config (also saved to a slot)" : "Loaded the pasted config", false);
            } catch (Exception var11) {
               AnchurClient.LOGGER.warn("Could not load a pasted config", var11);
               say("Could not load that config", true);
            }
         }
      }
   }

   public static int freeSlot() {
      for (int i = 0; i < 5; i++) {
         if (slot(i) == null) {
            return i;
         }
      }

      return -1;
   }

   private static void say(String s, boolean error) {
      status = s;
      statusError = error;
   }

   private Configs() {
   }

   public record Slot(String name, long saved) {
   }
}
