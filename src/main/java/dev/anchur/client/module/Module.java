package dev.anchur.client.module;

import dev.anchur.client.hud.Notifications;
import java.util.ArrayList;
import java.util.List;

public class Module {
   public final String id;
   public final String name;
   public final String description;
   public final Module.Category category;
   public final String icon;
   public final boolean defaultEnabled;
   private boolean enabled;
   public int key = -1;
   public int defaultKey = -1;
   public String item;
   public final List<Setting> settings = new ArrayList<>();
   public float opacity = 1.0F;

   public Module(String id, String name, String description, Module.Category category, String icon, boolean enabled) {
      this.id = id;
      this.name = name;
      this.description = description;
      this.category = category;
      this.icon = icon;
      this.enabled = enabled;
      this.defaultEnabled = enabled;
   }

   public Module with(Setting... s) {
      this.settings.addAll(List.of(s));
      return this;
   }

   public Module item(String texture) {
      this.item = texture;
      return this;
   }

   public Module bind(int key) {
      this.key = key;
      this.defaultKey = key;
      return this;
   }

   public Module withOpacity() {
      this.settings.add(Setting.number("Opacity", 0.1F, 1.0F, 0.05F, "", () -> this.opacity, v -> this.opacity = (float)v));
      return this;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void setEnabled(boolean enabled) {
      this.enabled = enabled;
   }

   public void toggle() {
      this.setEnabled(!this.enabled);
      Notifications.toggled(this);
   }

   public static enum Category {
      COMBAT("Combat", "\ue2b4"),
      DONUT("Donut", "\ue4bc"),
      VISUALS("Visuals", "\ue0ba"),
      RENDER("Render", "\ue17f"),
      MISC("Misc", "\ue106"),
      CLIENT("Client", "\ue19f"),
      CONFIGS("Configs", "\ue0d7");

      public final String label;
      public final String icon;
      public float x = Float.NaN;
      public float y = Float.NaN;
      public boolean collapsed;

      private Category(String label, String icon) {
         this.label = label;
         this.icon = icon;
      }
   }
}
