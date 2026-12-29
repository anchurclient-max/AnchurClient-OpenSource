package dev.anchur.client.chunkfinder;

import dev.anchur.client.AnchurClient;
import dev.anchur.client.chunkfinder.finder.ChunkFinderManager;
import net.minecraft.class_2561;
import net.minecraft.class_310;

public class Module {
   public final Category category;
   public final String name;
   public String title;
   public final String description;
   public final SettingGroupList settings = new SettingGroupList();
   protected final class_310 mc = class_310.method_1551();
   private boolean active;

   public Module(Category category, String name, String description) {
      this.category = category;
      this.name = name;
      this.title = name;
      this.description = description;
   }

   public final boolean isActive() {
      return this.active;
   }

   public void setActive(boolean on) {
      if (on != this.active) {
         this.active = on;
         if (on) {
            try {
               this.onActivate();
            } catch (Throwable var3) {
               this.active = false;
               AnchurClient.LOGGER.error("Could not turn on {}", this.title, var3);
            }
         } else {
            this.onDeactivate();
         }
      }
   }

   public void toggle() {
      this.setActive(!this.active);
   }

   public void onActivate() {
   }

   public void onDeactivate() {
   }

   public void info(String message, Object... args) {
      String text = format(message, args);
      ChunkFinderManager.message(this, text);
   }

   public void warning(String message, Object... args) {
      this.info(message, args);
   }

   public void error(String message, Object... args) {
      this.info(message, args);
   }

   public void chat(String text) {
      if (this.mc.field_1724 != null) {
         this.mc.field_1724.method_7353(class_2561.method_43470("§d[Anchur] §f" + text), false);
      } else {
         AnchurClient.LOGGER.info(text);
      }
   }

   private static String format(String message, Object[] args) {
      try {
         return args != null && args.length != 0 ? String.format(message, args) : message;
      } catch (RuntimeException var3) {
         return message;
      }
   }
}
