package dev.anchur.client.combat;

import com.google.gson.JsonElement;
import dev.anchur.client.AnchurClient;
import dev.anchur.client.module.Module;
import dev.anchur.client.module.Setting;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.class_310;

public abstract class CombatModule extends Module {
   protected final class_310 mc = class_310.method_1551();
   final List<CombatModule.Value> values = new ArrayList<>();

   protected CombatModule(String id, String name, String description, String icon, String item) {
      super(id, name, description, Module.Category.COMBAT, icon, false);
      this.item(item);
   }

   public void onTick() {
   }

   public void onFrame() {
   }

   protected void onEnable() {
   }

   protected void onDisable() {
   }

   @Override
   public void setEnabled(boolean on) {
      boolean was = this.isEnabled();
      super.setEnabled(on);
      if (was != on) {
         try {
            if (on) {
               this.onEnable();
            } else {
               this.onDisable();
            }
         } catch (Exception var4) {
            AnchurClient.LOGGER.warn("{} failed to switch {}", new Object[]{this.name, on ? "on" : "off", var4});
         }
      }
   }

   protected CombatModule.Num num(String name, float def, float min, float max, float step, String suffix) {
      CombatModule.Num n = new CombatModule.Num(name, def, min, max);
      n.setting = Setting.number(name, min, max, step, suffix, () -> n.v, x -> n.v = (float)x);
      return this.reg(n);
   }

   protected CombatModule.Bool bool(String name, boolean def) {
      CombatModule.Bool b = new CombatModule.Bool(name, def);
      b.setting = Setting.bool(name, () -> b.v, x -> b.v = x);
      return this.reg(b);
   }

   protected CombatModule.Mode mode(String name, String def, String... modes) {
      CombatModule.Mode m = new CombatModule.Mode(name, def, modes);
      m.setting = Setting.mode(name, modes, () -> m.i, x -> m.i = x);
      return this.reg(m);
   }

   protected CombatModule.Col color(String name, int rgb) {
      CombatModule.Col c = new CombatModule.Col(name, rgb);
      c.setting = Setting.color(name, () -> c.rgb, x -> c.rgb = x & 16777215);
      return this.reg(c);
   }

   private <T extends CombatModule.Value> T reg(T v) {
      this.values.add(v);
      this.settings.add(v.setting);
      return v;
   }

   public static final class Bool extends CombatModule.Value {
      boolean v;

      Bool(String name, boolean v) {
         super(name);
         this.v = v;
      }

      public boolean get() {
         return this.v;
      }

      @Override
      Object save() {
         return this.v;
      }

      @Override
      void load(JsonElement e) {
         this.v = e.getAsBoolean();
      }
   }

   public static final class Col extends CombatModule.Value {
      int rgb;

      Col(String name, int rgb) {
         super(name);
         this.rgb = rgb & 16777215;
      }

      public int get() {
         return this.rgb;
      }

      @Override
      Object save() {
         return String.format("#%06X", this.rgb);
      }

      @Override
      void load(JsonElement e) {
         try {
            this.rgb = Integer.parseInt(e.getAsString().replace("#", ""), 16) & 16777215;
         } catch (Exception var3) {
         }
      }
   }

   public static final class Mode extends CombatModule.Value {
      final String[] modes;
      int i;

      Mode(String name, String def, String[] modes) {
         super(name);
         this.modes = modes;
         this.i = Math.max(0, Arrays.asList(modes).indexOf(def));
      }

      public String get() {
         return this.modes[this.i];
      }

      public boolean is(String m) {
         return this.modes[this.i].equals(m);
      }

      @Override
      Object save() {
         return this.modes[this.i];
      }

      @Override
      void load(JsonElement e) {
         int k = Arrays.asList(this.modes).indexOf(e.getAsString());
         if (k >= 0) {
            this.i = k;
         }
      }
   }

   public static final class Num extends CombatModule.Value {
      float v;
      final float min;
      final float max;

      Num(String name, float v, float min, float max) {
         super(name);
         this.v = v;
         this.min = min;
         this.max = max;
      }

      public float get() {
         return this.v;
      }

      @Override
      Object save() {
         return this.v;
      }

      @Override
      void load(JsonElement e) {
         this.v = Math.max(this.min, Math.min(this.max, e.getAsFloat()));
      }
   }

   public abstract static class Value {
      public final String name;
      Setting setting;

      Value(String name) {
         this.name = name;
      }

      public void visibleWhen(BooleanSupplier c) {
         this.setting.visibleWhen(c);
      }

      abstract Object save();

      abstract void load(JsonElement var1);
   }
}
