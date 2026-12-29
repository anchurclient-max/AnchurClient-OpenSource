package dev.anchur.client.chunkfinder;

public final class IntSetting extends Setting<Integer> {
   public final int min;
   public final int max;
   public final int sliderMin;
   public final int sliderMax;

   private IntSetting(IntSetting.Builder b) {
      super(b.name, b.description, b.defaultValue == null ? 0 : b.defaultValue, b.visible);
      this.min = b.min;
      this.max = b.max;
      this.sliderMin = Math.max(b.min, b.sliderMin);
      this.sliderMax = Math.min(b.max, b.sliderMax);
   }

   protected Integer clamp(Integer v) {
      return Math.max(this.min, Math.min(this.max, v));
   }

   public static final class Builder extends Setting.Builder<IntSetting.Builder, Integer, IntSetting> {
      int min = Integer.MIN_VALUE;
      int max = Integer.MAX_VALUE;
      int sliderMin = 0;
      int sliderMax = 10;

      public IntSetting.Builder min(int value) {
         this.min = value;
         return this;
      }

      public IntSetting.Builder max(int value) {
         this.max = value;
         return this;
      }

      public IntSetting.Builder range(int minValue, int maxValue) {
         this.min = minValue;
         this.max = maxValue;
         return this;
      }

      public IntSetting.Builder sliderMin(int value) {
         this.sliderMin = value;
         return this;
      }

      public IntSetting.Builder sliderMax(int value) {
         this.sliderMax = value;
         return this;
      }

      public IntSetting.Builder sliderRange(int minValue, int maxValue) {
         this.sliderMin = minValue;
         this.sliderMax = maxValue;
         return this;
      }

      public IntSetting build() {
         return new IntSetting(this);
      }
   }
}
