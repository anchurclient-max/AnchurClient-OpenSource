package dev.anchur.client.chunkfinder;

public final class ColorSetting extends Setting<EntityColor> {
   private ColorSetting(ColorSetting.Builder b) {
      super(b.name, b.description, b.defaultValue == null ? new EntityColor(255, 255, 255) : b.defaultValue, b.visible);
   }

   public static final class Builder extends Setting.Builder<ColorSetting.Builder, EntityColor, ColorSetting> {
      public ColorSetting build() {
         return new ColorSetting(this);
      }
   }
}
