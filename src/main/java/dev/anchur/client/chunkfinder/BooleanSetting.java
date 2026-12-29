package dev.anchur.client.chunkfinder;

public final class BooleanSetting extends Setting<Boolean> {
   private BooleanSetting(BooleanSetting.Builder b) {
      super(b.name, b.description, b.defaultValue == null ? Boolean.FALSE : b.defaultValue, b.visible);
   }

   public static final class Builder extends Setting.Builder<BooleanSetting.Builder, Boolean, BooleanSetting> {
      public BooleanSetting build() {
         return new BooleanSetting(this);
      }
   }
}
