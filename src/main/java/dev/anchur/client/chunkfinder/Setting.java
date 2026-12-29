package dev.anchur.client.chunkfinder;

public abstract class Setting<T> {
   public final String name;
   public final String description;
   protected final T defaultValue;
   private final VisibilityCondition visible;
   private T value;

   protected Setting(String name, String description, T defaultValue, VisibilityCondition visible) {
      this.name = name;
      this.description = description == null ? "" : description;
      this.defaultValue = defaultValue;
      this.visible = visible;
      this.value = defaultValue;
   }

   public T getValue() {
      return this.value;
   }

   public T getDefaultValue() {
      return this.defaultValue;
   }

   public boolean setValue(T newValue) {
      if (newValue == null) {
         return false;
      } else {
         this.value = this.clamp(newValue);
         return true;
      }
   }

   public boolean isVisible() {
      return this.visible == null || this.visible.isVisible();
   }

   protected T clamp(T v) {
      return v;
   }

   public abstract static class Builder<B extends Setting.Builder<B, V, S>, V, S extends Setting<V>> {
      protected String name = "";
      protected String description = "";
      protected V defaultValue;
      protected VisibilityCondition visible;

      public B name(String name) {
         this.name = name;
         return (B)this;
      }

      public B description(String description) {
         this.description = description;
         return (B)this;
      }

      public B defaultValue(V value) {
         this.defaultValue = value;
         return (B)this;
      }

      public B visibleWhen(VisibilityCondition condition) {
         this.visible = condition;
         return (B)this;
      }

      public abstract S build();
   }
}
