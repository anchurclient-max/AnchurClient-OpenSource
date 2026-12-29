package dev.anchur.client.playerbypass;

import dev.anchur.client.AnchurClient;
import dev.anchur.client.config.Settings;
import dev.anchur.client.playerbypass.core.ChunkOdds;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1132;
import net.minecraft.class_310;
import net.minecraft.class_642;

public final class PlayerMarks {
   private static final int MOST = 60;
   private static final int SAME = 8;
   private static final long WRITE_MS = 5000L;
   private static final List<PlayerMarks.Mark> MARKS = new ArrayList<>();
   private static final Map<Long, PlayerMarks.Mark> FINDS = new HashMap<>();
   private static boolean loaded;
   private static boolean dirty;
   private static long written;
   private static int ticks;

   private static Path file() {
      return FabricLoader.getInstance().getConfigDir().resolve("anchurclient-player-marks.txt");
   }

   static void tick(class_310 mc, PlayerBypass finder) {
      long now = System.currentTimeMillis();
      if (finder != null && mc.field_1687 != null && mc.field_1724 != null && ++ticks % 10 == 0 && Settings.pbKeep > 0) {
         load();
         String server = server(mc);
         String dimension = mc.field_1687.method_27983().method_29177().toString();

         for (PlayerBypass.Area area : finder.areas()) {
            ChunkOdds.Odds odds = finder.odds(area.number());
            if (odds != null) {
               record((long)finder.oddsEpoch() << 32 | area.number(), server, dimension, odds.bestX(), odds.bestZ(), odds.clear(), now);
            }
         }
      }

      if (dirty && now - written >= 5000L) {
         save(file(), now);
      }
   }

   public static List<PlayerMarks.Mark> here(class_310 mc) {
      if (mc.field_1687 != null && Settings.pbKeep > 0) {
         load();
         return here(server(mc), mc.field_1687.method_27983().method_29177().toString(), System.currentTimeMillis());
      } else {
         return List.of();
      }
   }

   static List<PlayerMarks.Mark> here(String server, String dimension, long now) {
      List<PlayerMarks.Mark> out = new ArrayList<>();

      for (PlayerMarks.Mark m : MARKS) {
         if (m.server.equals(server) && m.dimension.equals(dimension) && now - m.time < keep()) {
            out.add(m);
         }
      }

      return out;
   }

   static void record(long find, String server, String dimension, int x, int z, boolean sure, long now) {
      PlayerMarks.Mark before = FINDS.remove(find);
      if (before != null) {
         MARKS.remove(before);
      }

      for (PlayerMarks.Mark m : MARKS) {
         if (m.sure && !sure && same(m, server, dimension, x, z) && now - m.time < keep()) {
            return;
         }
      }

      MARKS.removeIf(mx -> same(mx, server, dimension, x, z) || now - mx.time >= keep());

      while (MARKS.size() >= 60) {
         MARKS.remove(0);
      }

      PlayerMarks.Mark mark = new PlayerMarks.Mark(server, dimension, x, z, sure, now);
      MARKS.add(mark);
      if (FINDS.size() > 200) {
         FINDS.clear();
      }

      FINDS.put(find, mark);
      dirty = true;
   }

   private static boolean same(PlayerMarks.Mark m, String server, String dimension, int x, int z) {
      return m.server.equals(server) && m.dimension.equals(dimension) && near(m, x, z);
   }

   public static boolean near(PlayerMarks.Mark m, int x, int z) {
      return Math.max(Math.abs(m.x - x), Math.abs(m.z - z)) <= 8;
   }

   public static void clear() {
      load();
      MARKS.clear();
      FINDS.clear();
      dirty = true;
   }

   private static long keep() {
      return Settings.pbKeep * 60000L;
   }

   private static String server(class_310 mc) {
      class_642 data = mc.method_1558();
      if (data != null && data.field_3761 != null) {
         return data.field_3761.toLowerCase(Locale.ROOT).replaceAll("\\s", "");
      } else {
         class_1132 own = mc.method_1576();
         return own == null ? "unknown" : "world:" + own.method_27728().method_150().replaceAll("\\s", "_");
      }
   }

   private static void load() {
      if (!loaded) {
         loaded = true;
         load(file());
      }
   }

   static void load(Path file) {
      MARKS.clear();

      try {
         if (!Files.exists(file)) {
            return;
         }

         for (String line : Files.readAllLines(file)) {
            String[] p = line.split(" ");
            if (p.length == 6 && MARKS.size() < 60) {
               try {
                  MARKS.add(new PlayerMarks.Mark(p[0], p[1], Integer.parseInt(p[2]), Integer.parseInt(p[3]), Boolean.parseBoolean(p[4]), Long.parseLong(p[5])));
               } catch (NumberFormatException var5) {
               }
            }
         }
      } catch (RuntimeException | IOException var6) {
         AnchurClient.LOGGER.warn("Player Finder could not read its marks", var6);
      }
   }

   static void save(Path file, long now) {
      dirty = false;
      written = now;
      StringBuilder out = new StringBuilder();

      for (PlayerMarks.Mark m : MARKS) {
         out.append(m.server)
            .append(' ')
            .append(m.dimension)
            .append(' ')
            .append(m.x)
            .append(' ')
            .append(m.z)
            .append(' ')
            .append(m.sure)
            .append(' ')
            .append(m.time)
            .append('\n');
      }

      try {
         Files.writeString(file, out.toString());
      } catch (IOException var6) {
         AnchurClient.LOGGER.warn("Player Finder could not save its marks", var6);
      }
   }

   private PlayerMarks() {
   }

   public record Mark(String server, String dimension, int x, int z, boolean sure, long time) {
   }
}
