package dev.anchur.client.module;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public final class Setting {
   public static final String DEFAULT_LIST = "@default";
   public final Setting.Type type;
   public final String name;
   private final DoubleSupplier get;
   private final DoubleConsumer set;
   private final IntSupplier colorGet;
   private final IntConsumer colorSet;
   private final Runnable action;
   private Supplier<String> textGet;
   private Consumer<String> textSet;
   public static final int MAX_TEXT = 64;
   public final float min;
   public final float max;
   public final float step;
   public final String[] modes;
   public final String suffix;
   public float def = Float.NaN;
   public boolean infinite;
   public Setting.ListKind listKind;
   private Supplier<Map<String, Integer>> listDefaults;
   private String cacheRaw;
   private Map<String, Integer> cacheMap = Map.of();
   private BooleanSupplier visible;

   private Setting(
      Setting.Type type,
      String name,
      DoubleSupplier get,
      DoubleConsumer set,
      float min,
      float max,
      float step,
      String[] modes,
      String suffix,
      IntSupplier colorGet,
      IntConsumer colorSet,
      Runnable action
   ) {
      this.type = type;
      this.name = name;
      this.get = get;
      this.set = set;
      this.min = min;
      this.max = max;
      this.step = step;
      this.modes = modes;
      this.suffix = suffix;
      this.colorGet = colorGet;
      this.colorSet = colorSet;
      this.action = action;
   }

   public static Setting bool(String name, BooleanSupplier g, Consumer<Boolean> s) {
      return new Setting(Setting.Type.BOOL, name, () -> g.getAsBoolean() ? 1.0 : 0.0, v -> s.accept(v != 0.0), 0.0F, 1.0F, 1.0F, null, "", null, null, null);
   }

   public static Setting number(String name, float min, float max, float step, String suffix, DoubleSupplier g, DoubleConsumer s) {
      Setting st = new Setting(Setting.Type.NUMBER, name, g, s, min, max, step, null, suffix, null, null, null);
      st.def = (float)g.getAsDouble();
      return st;
   }

   public static Setting mode(String name, String[] modes, IntSupplier g, IntConsumer s) {
      return new Setting(Setting.Type.MODE, name, g::getAsInt, v -> s.accept((int)v), 0.0F, modes.length - 1, 1.0F, modes, "", null, null, null);
   }

   public static Setting color(String name, IntSupplier g, IntConsumer s) {
      return new Setting(Setting.Type.COLOR, name, () -> 0.0, v -> {}, 0.0F, 0.0F, 0.0F, null, "", g, s, null);
   }

   public static Setting action(String name, Runnable r) {
      return new Setting(Setting.Type.ACTION, name, () -> 0.0, v -> {}, 0.0F, 0.0F, 0.0F, null, "", null, null, r);
   }

   public static Setting text(String name, Supplier<String> g, Consumer<String> s) {
      Setting st = new Setting(Setting.Type.TEXT, name, () -> 0.0, v -> {}, 0.0F, 0.0F, 0.0F, null, "", null, null, null);
      st.textGet = g;
      st.textSet = s;
      return st;
   }

   public static Setting key(String name, IntSupplier g, IntConsumer s) {
      return new Setting(Setting.Type.KEY, name, g::getAsInt, v -> s.accept((int)v), -1.0F, 512.0F, 1.0F, null, "", null, null, null);
   }

   public static Setting list(String name, Setting.ListKind kind, Supplier<String> g, Consumer<String> s, Supplier<Map<String, Integer>> defaults) {
      Setting st = new Setting(Setting.Type.LIST, name, () -> 0.0, v -> {}, 0.0F, 0.0F, 0.0F, null, "", null, null, null);
      st.textGet = g;
      st.textSet = s;
      st.listKind = kind;
      st.listDefaults = defaults;
      return st;
   }

   public Setting visibleWhen(BooleanSupplier condition) {
      this.visible = condition;
      return this;
   }

   public boolean isVisible() {
      return this.visible == null || this.visible.getAsBoolean();
   }

   public Setting infinite() {
      this.infinite = true;
      return this;
   }

   public boolean isInfinite() {
      return this.infinite && this.value() >= this.max - this.step * 0.5F;
   }

   public String text() {
      String v = this.textGet.get();
      return v == null ? "" : v;
   }

   public void setText(String v) {
      this.textSet.accept(v.length() > 64 ? v.substring(0, 64) : v);
   }

   public boolean bool() {
      return this.get.getAsDouble() != 0.0;
   }

   public float value() {
      return (float)this.get.getAsDouble();
   }

   public int mode() {
      return Math.max(0, Math.min(this.modes.length - 1, (int)this.get.getAsDouble()));
   }

   public int color() {
      return this.colorGet.getAsInt() | 0xFF000000;
   }

   public int keyCode() {
      return (int)this.get.getAsDouble();
   }

   public void toggle() {
      this.set.accept(this.bool() ? 0.0 : 1.0);
   }

   public void setValue(float v) {
      v = Math.max(this.min, Math.min(this.max, v));
      if (this.step > 0.0F) {
         v = Math.round(v / this.step) * this.step;
      }

      v = Math.max(this.min, Math.min(this.max, v));
      this.set.accept(v);
   }

   public void reset() {
      if (this.type == Setting.Type.NUMBER && !Float.isNaN(this.def)) {
         this.setValue(this.def);
      }
   }

   public void setKey(int key) {
      this.set.accept(key);
   }

   public void cycle(int dir) {
      this.set.accept(Math.floorMod(this.mode() + dir, this.modes.length));
   }

   public void setColor(int rgb) {
      this.colorSet.accept(rgb | 0xFF000000);
   }

   public void run() {
      if (this.action != null) {
         this.action.run();
      }
   }

   public Map<String, Integer> selection() {
      String raw = this.textGet.get();
      if (raw == null) {
         raw = "";
      }

      if (!raw.equals(this.cacheRaw)) {
         this.cacheRaw = raw;
         this.cacheMap = Collections.unmodifiableMap(this.parse(raw));
      }

      return this.cacheMap;
   }

   public void setSelection(Map<String, Integer> m) {
      StringBuilder b = new StringBuilder();

      for (Entry<String, Integer> e : m.entrySet()) {
         if (b.length() > 0) {
            b.append(';');
         }

         b.append(e.getKey()).append('#').append(String.format(Locale.ROOT, "%06X", e.getValue() & 16777215));
      }

      this.textSet.accept(b.toString());
   }

   public void resetSelection() {
      this.textSet.accept("@default");
   }

   public Map<String, Integer> defaults() {
      return new LinkedHashMap<>(this.listDefaults.get());
   }

   private Map<String, Integer> parse(String raw) {
      if (raw.equals("@default")) {
         return this.defaults();
      } else {
         Map<String, Integer> out = new LinkedHashMap<>();

         for (String part : raw.split(";")) {
            part = part.trim();
            if (!part.isEmpty()) {
               int hash = part.indexOf(35);
               String id = hash >= 0 ? part.substring(0, hash) : part;
               int col = -1;
               if (hash >= 0) {
                  try {
                     col = 0xFF000000 | Integer.parseInt(part.substring(hash + 1), 16);
                  } catch (NumberFormatException var11) {
                  }
               }

               if (!id.contains(":")) {
                  id = "minecraft:" + id;
               }

               out.put(id, col);
            }
         }

         return out;
      }
   }

   public String suffixText() {
      return this.suffix.length() > 1 && Character.isLetter(this.suffix.charAt(0)) ? " " + this.suffix : this.suffix;
   }

   public String display() {
      return switch (this.type) {
         case BOOL -> this.bool() ? "On" : "Off";
         case NUMBER -> this.isInfinite()
            ? "Infinite"
            : (this.step >= 1.0F ? String.valueOf(Math.round(this.value())) : String.format(Locale.ROOT, "%.2f", this.value())) + this.suffixText();
         case MODE -> this.modes[this.mode()];
         case COLOR -> String.format(Locale.ROOT, "#%06X", this.color() & 16777215);
         case ACTION, KEY -> "";
         case TEXT -> this.text();
         case LIST -> this.selection().size() + " selected";
      };
   }

   public static enum ListKind {
      BLOCKS,
      MOBS,
      STORAGE;
   }

   public static enum Type {
      BOOL,
      NUMBER,
      MODE,
      COLOR,
      ACTION,
      TEXT,
      KEY,
      LIST;
   }
}
