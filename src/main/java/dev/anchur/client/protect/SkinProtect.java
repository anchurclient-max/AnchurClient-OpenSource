package dev.anchur.client.protect;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.yggdrasil.ProfileResult;
import dev.anchur.client.AnchurClient;
import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Modules;
import dev.anchur.client.ui.ClickGui;
import java.util.Optional;
import net.minecraft.class_310;
import net.minecraft.class_8685;

public final class SkinProtect {
   private static volatile class_8685 skin;
   private static String loadedFor = "";
   private static volatile String status = "";

   public static class_8685 skin() {
      return Modules.SKIN_PROTECT.isEnabled() ? skin : null;
   }

   public static String status() {
      return status;
   }

   public static void tick(class_310 mc) {
      if (!Modules.SKIN_PROTECT.isEnabled()) {
         loadedFor = "";
         skin = null;
      } else if (!ClickGui.isEditing()) {
         String name = Settings.skinProtectName.trim();
         if (!name.equals(loadedFor)) {
            loadedFor = name;
            skin = null;
            if (name.length() < 3) {
               status = "Type a username";
            } else {
               status = "Loading " + name + "...";
               Thread t = new Thread(() -> load(mc, name), "Anchur skin");
               t.setDaemon(true);
               t.start();
            }
         }
      }
   }

   private static void load(class_310 mc, String name) {
      try {
         Optional<GameProfile> p = mc.method_73361().comp_4624().method_73289(name);
         if (p.isEmpty()) {
            if (name.equals(loadedFor)) {
               status = "No player called " + name;
            }

            return;
         }

         ProfileResult full = mc.method_73361().comp_837().fetchProfile(p.get().id(), false);
         GameProfile prof = full != null ? full.profile() : p.get();
         Optional<class_8685> s = (Optional<class_8685>)mc.method_1582().method_52863(prof).join();
         if (!name.equals(loadedFor)) {
            return;
         }

         if (s.isPresent()) {
            skin = s.get();
            status = "Using " + prof.name() + "'s skin";
         } else {
            status = "Couldn't load that skin";
         }
      } catch (Exception var6) {
         AnchurClient.LOGGER.warn("Skin Protect could not load {}: {}", name, var6.toString());
         if (name.equals(loadedFor)) {
            status = "Couldn't load that skin";
         }
      }
   }

   private SkinProtect() {
   }
}
