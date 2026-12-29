package dev.anchur.client.combat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import dev.anchur.client.AnchurClient;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_310;

public final class Combat {
   public static final Aimbot AIMBOT = new Aimbot();
   public static final AutoArmor AUTO_ARMOR = new AutoArmor();
   public static final AutoClicker AUTO_CLICKER = new AutoClicker();
   public static final CrystalAura CRYSTAL_AURA = new CrystalAura();
   public static final CrystalView CRYSTAL_VIEW = new CrystalView();
   public static final Hitbox HITBOX = new Hitbox();
   public static final HoleAnchor HOLE_ANCHOR = new HoleAnchor();
   public static final HoleFiller HOLE_FILLER = new HoleFiller();
   public static final KillAura KILL_AURA = new KillAura();
   public static final NoMissCooldown NO_MISS_COOLDOWN = new NoMissCooldown();
   public static final Offhand OFFHAND = new Offhand();
   public static final Surround SURROUND = new Surround();
   public static final TriggerBot TRIGGER_BOT = new TriggerBot();
   public static final Velocity VELOCITY = new Velocity();
   public static final List<CombatModule> ALL = List.of(
      AIMBOT,
      AUTO_ARMOR,
      AUTO_CLICKER,
      CRYSTAL_AURA,
      CRYSTAL_VIEW,
      HITBOX,
      HOLE_ANCHOR,
      HOLE_FILLER,
      KILL_AURA,
      NO_MISS_COOLDOWN,
      OFFHAND,
      SURROUND,
      TRIGGER_BOT,
      VELOCITY
   );
   private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("anchurclient-combat.json");
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

   private static boolean inWorld(class_310 mc) {
      return mc.field_1724 != null && mc.field_1687 != null && mc.field_1761 != null;
   }

   public static void tick(class_310 mc) {
      if (inWorld(mc)) {
         for (CombatModule m : ALL) {
            if (m.isEnabled()) {
               try {
                  m.onTick();
               } catch (Exception var4) {
                  fail(m, var4);
               }
            }
         }
      }
   }

   public static void frame() {
      class_310 mc = class_310.method_1551();
      if (inWorld(mc)) {
         for (CombatModule m : ALL) {
            if (m.isEnabled()) {
               try {
                  m.onFrame();
               } catch (Exception var4) {
                  fail(m, var4);
               }
            }
         }
      }
   }

   private static void fail(CombatModule m, Exception e) {
      AnchurClient.LOGGER.warn("{} crashed and was switched off", m.name, e);
      m.setEnabled(false);
   }

   public static void save() {
      JsonObject root = new JsonObject();

      for (CombatModule m : ALL) {
         JsonObject o = new JsonObject();

         for (CombatModule.Value v : m.values) {
            Object val = v.save();
            if (val instanceof Number n) {
               o.addProperty(v.name, n);
            } else if (val instanceof Boolean b) {
               o.addProperty(v.name, b);
            } else {
               o.addProperty(v.name, String.valueOf(val));
            }
         }

         root.add(m.id, o);
      }

      try {
         Files.createDirectories(FILE.getParent());
         Files.writeString(FILE, GSON.toJson(root), StandardCharsets.UTF_8);
      } catch (Exception var9) {
         AnchurClient.LOGGER.warn("Could not save combat settings", var9);
      }
   }

   public static void load() {
      if (Files.exists(FILE)) {
         try {
            JsonObject root = (JsonObject)GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), JsonObject.class);
            if (root == null) {
               return;
            }

            for (CombatModule m : ALL) {
               if (root.has(m.id)) {
                  JsonObject o = root.getAsJsonObject(m.id);

                  for (CombatModule.Value v : m.values) {
                     if (o.has(v.name)) {
                        try {
                           v.load(o.get(v.name));
                        } catch (Exception var7) {
                        }
                     }
                  }
               }
            }
         } catch (Exception var8) {
            AnchurClient.LOGGER.warn("Could not load combat settings", var8);
         }
      }
   }

   private Combat() {
   }
}
