package dev.anchur.client.chunkfinder.finder;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.anchur.client.AnchurClient;
import dev.anchur.client.chunkfinder.BooleanSetting;
import dev.anchur.client.chunkfinder.Categories;
import dev.anchur.client.chunkfinder.ChunkLoadEvent;
import dev.anchur.client.chunkfinder.ColorSetting;
import dev.anchur.client.chunkfinder.EntityColor;
import dev.anchur.client.chunkfinder.IntSetting;
import dev.anchur.client.chunkfinder.Setting;
import dev.anchur.client.chunkfinder.WorldJoinEvent;
import dev.anchur.client.chunkfinder.WorldLeaveEvent;
import dev.anchur.client.chunkfinder.WorldRenderEvent;
import dev.anchur.client.config.Settings;
import dev.anchur.client.module.ChunkFinders;
import dev.anchur.client.module.Module;
import dev.anchur.client.module.Modules;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1923;
import net.minecraft.class_2818;
import net.minecraft.class_310;

public final class ChunkFinderManager {
   public static final SusChunkFinder SUS = new SusChunkFinder(Categories.MAIN);
   public static final SusChunkFinder SUS_V2 = new SusChunkFinder(Categories.MAIN, true);
   private static final SusChunkFinder[] ALL = new SusChunkFinder[]{SUS, SUS_V2};
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("anchurclient-finders.json");
   private static final Set<Long> ANNOUNCED = new HashSet<>();
   private static boolean inWorld;
   private static Object announcedWorld;
   private static final Set<Long> ANNOUNCED_V2 = new HashSet<>();
   private static final Map<ChunkAreaMerger.ChunkArea, Long> SHOWN_SINCE = new HashMap<>();
   private static final long STEADY_MS = 4000L;
   private static Object announcedWorldV2;
   private static Object lastWorldV2;

   private ChunkFinderManager() {
   }

   private static Module anchur(dev.anchur.client.chunkfinder.Module m) {
      return m == SUS_V2 ? Modules.SUS_CHUNK_V2 : Modules.SUS_CHUNK_FINDER;
   }

   public static void tick(class_310 mc) {
      boolean world = mc.field_1687 != null && mc.field_1724 != null;
      if (world != inWorld) {
         inWorld = world;

         for (SusChunkFinder m : ALL) {
            if (m.isActive()) {
               run(m, () -> {
                  if (world) {
                     m.onWorldJoin(new WorldJoinEvent());
                  } else {
                     m.onWorldLeave(new WorldLeaveEvent());
                  }
               });
            }
         }
      }

      Object level = world ? mc.field_1687 : null;
      if (level != lastWorldV2) {
         if (level != null && lastWorldV2 != null && SUS_V2.isActive()) {
            run(SUS_V2, () -> SUS_V2.onWorldJoin(new WorldJoinEvent()));
         }

         lastWorldV2 = level;
      }

      for (dev.anchur.client.chunkfinder.Module mx : ALL) {
         boolean want = anchur(mx).isEnabled();
         if (!want && mx.isActive()) {
            run(mx, () -> mx.setActive(false));
         } else if (want && !mx.isActive() && world) {
            run(mx, () -> mx.setActive(true));
         }
      }
   }

   public static void chunkLoaded(class_2818 chunk) {
      if (chunk != null) {
         ChunkLoadEvent e = new ChunkLoadEvent(chunk);

         for (SusChunkFinder m : ALL) {
            if (m.isActive()) {
               run(m, () -> m.onChunkLoad(e));
            }
         }
      }
   }

   public static void render() {
      ChunkMarkerRenderer.clearAreas();
      WorldRenderEvent e = new WorldRenderEvent();

      for (SusChunkFinder m : ALL) {
         if (m.isActive()) {
            run(m, () -> m.onWorldRender(e));
         }
      }
   }

   private static void run(dev.anchur.client.chunkfinder.Module m, Runnable r) {
      try {
         r.run();
      } catch (Throwable var5) {
         AnchurClient.LOGGER.error("{} crashed and was turned off", anchur(m).name, var5);

         try {
            m.setActive(false);
         } catch (Throwable var4) {
         }

         anchur(m).setEnabled(false);
      }
   }

   public static void message(dev.anchur.client.chunkfinder.Module from, String text) {
   }

   static void susAreasShown(List<ChunkAreaMerger.ChunkArea> areas) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1687 != announcedWorld) {
         ANNOUNCED.clear();
         announcedWorld = mc.field_1687;
      }

      for (ChunkAreaMerger.ChunkArea a : areas) {
         boolean known = false;

         for (long x = a.minimumX(); x < a.maximumXExclusive() && !known; x++) {
            for (long z = a.minimumZ(); z < a.maximumZExclusive() && !known; z++) {
               if (ANNOUNCED.contains(class_1923.method_8331((int)x, (int)z))) {
                  known = true;
               }
            }
         }

         for (long x = a.minimumX(); x < a.maximumXExclusive(); x++) {
            for (long zx = a.minimumZ(); zx < a.maximumZExclusive(); zx++) {
               ANNOUNCED.add(class_1923.method_8331((int)x, (int)zx));
            }
         }

         if (!known && Settings.susChunkNotify && mc.field_1724 != null) {
            ChunkFinders.chunkFound(Modules.SUS_CHUNK_FINDER, "X " + Math.round(a.centerBlockX()) + "   Z " + Math.round(a.centerBlockZ()));
         }
      }
   }

   static void susV2AreasShown(List<ChunkAreaMerger.ChunkArea> areas) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1687 != announcedWorldV2) {
         ANNOUNCED_V2.clear();
         SHOWN_SINCE.clear();
         announcedWorldV2 = mc.field_1687;
      }

      SHOWN_SINCE.keySet().retainAll(new HashSet<>(areas));
      long now = System.currentTimeMillis();

      for (ChunkAreaMerger.ChunkArea a : areas) {
         Long since = SHOWN_SINCE.putIfAbsent(a, now);
         if (since != null && now - since >= 4000L) {
            boolean known = false;

            for (long x = a.minimumX() - 2L; x < a.maximumXExclusive() + 2L && !known; x++) {
               for (long z = a.minimumZ() - 2L; z < a.maximumZExclusive() + 2L && !known; z++) {
                  if (ANNOUNCED_V2.contains(class_1923.method_8331((int)x, (int)z))) {
                     known = true;
                  }
               }
            }

            for (long x = a.minimumX(); x < a.maximumXExclusive(); x++) {
               for (long zx = a.minimumZ(); zx < a.maximumZExclusive(); zx++) {
                  ANNOUNCED_V2.add(class_1923.method_8331((int)x, (int)zx));
               }
            }

            if (!known && Settings.sus2Notify && mc.field_1724 != null) {
               ChunkFinders.chunkFound(Modules.SUS_CHUNK_V2, "X " + Math.round(a.centerBlockX()) + "   Z " + Math.round(a.centerBlockZ()));
            }
         }
      }
   }

   public static dev.anchur.client.module.Setting setting(dev.anchur.client.chunkfinder.Module m, String odinName, String label) {
      Setting<?> s = find(m, odinName);
      dev.anchur.client.module.Setting out;
      if (s instanceof BooleanSetting b) {
         out = dev.anchur.client.module.Setting.bool(label, b::getValue, v -> b.setValue(v));
      } else if (s instanceof IntSetting i) {
         out = dev.anchur.client.module.Setting.number(label, i.sliderMin, i.sliderMax, 1.0F, "", i::getValue, v -> i.setValue((int)Math.round(v)));
      } else {
         if (!(s instanceof ColorSetting c)) {
            throw new IllegalArgumentException("No setting " + odinName + " in " + m.title);
         }

         out = dev.anchur.client.module.Setting.color(label, () -> c.getValue().toArgb(), v -> {
            EntityColor old = c.getValue();
            c.setValue(new EntityColor(v >> 16 & 0xFF, v >> 8 & 0xFF, v & 0xFF, old.a));
         });
      }

      return out.visibleWhen(s::isVisible);
   }

   public static dev.anchur.client.module.Setting opacity(dev.anchur.client.chunkfinder.Module m, String odinName, String label) {
      ColorSetting c = (ColorSetting)find(m, odinName);
      return dev.anchur.client.module.Setting.number(label, 0.05F, 1.0F, 0.05F, "", () -> c.getValue().a / 255.0F, v -> {
         EntityColor old = c.getValue();
         c.setValue(new EntityColor(old.r, old.g, old.b, Math.round((float)v * 255.0F)));
      });
   }

   private static Setting<?> find(dev.anchur.client.chunkfinder.Module m, String odinName) {
      for (Setting<?> s : m.settings.all()) {
         if (s.name.equals(odinName)) {
            return s;
         }
      }

      throw new IllegalArgumentException("No setting " + odinName + " in " + m.title);
   }

   public static void save() {
      JsonObject root = new JsonObject();

      for (dev.anchur.client.chunkfinder.Module m : ALL) {
         JsonObject o = new JsonObject();

         for (Setting<?> s : m.settings.all()) {
            Object v = s.getValue();
            if (v instanceof Boolean b) {
               o.addProperty(s.name, b);
            } else if (v instanceof Integer i) {
               o.addProperty(s.name, i);
            } else if (v instanceof EntityColor c) {
               o.addProperty(s.name, String.format(Locale.ROOT, "#%08X", c.toArgb()));
            }
         }

         root.add(m.name, o);
      }

      try {
         Files.createDirectories(FILE.getParent());
         Files.writeString(FILE, GSON.toJson(root), StandardCharsets.UTF_8);
      } catch (Exception var12) {
         AnchurClient.LOGGER.warn("Could not save {}: {}", FILE, var12.toString());
      }
   }

   public static void load() {
      if (Files.exists(FILE)) {
         JsonObject root;
         try {
            root = (JsonObject)GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), JsonObject.class);
         } catch (Exception var14) {
            AnchurClient.LOGGER.warn("Could not read {}: {}", FILE, var14.toString());
            return;
         }

         if (root != null) {
            for (dev.anchur.client.chunkfinder.Module m : ALL) {
               JsonElement el = root.get(m.name);
               if (el != null && el.isJsonObject()) {
                  JsonObject o = el.getAsJsonObject();

                  for (Setting<?> s : m.settings.all()) {
                     JsonElement v = o.get(s.name);
                     if (v != null && v.isJsonPrimitive()) {
                        try {
                           if (s instanceof BooleanSetting b) {
                              b.setValue(v.getAsBoolean());
                           } else if (s instanceof IntSetting i) {
                              i.setValue(v.getAsInt());
                           } else if (s instanceof ColorSetting c) {
                              c.setValue(EntityColor.fromArgb((int)Long.parseLong(v.getAsString().replace("#", ""), 16)));
                           }
                        } catch (Exception var13) {
                           AnchurClient.LOGGER.warn("Ignoring bad setting {} {}: {}", new Object[]{m.title, s.name, var13.toString()});
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
