package dev.anchur.client.chunkfinder;

public class EntityColor {
   public int r;
   public int g;
   public int b;
   public int a;

   public EntityColor(int r, int g, int b) {
      this(r, g, b, 255);
   }

   public EntityColor(int r, int g, int b, int a) {
      this.r = r;
      this.g = g;
      this.b = b;
      this.a = a;
   }

   public int toArgb() {
      return (this.a & 0xFF) << 24 | (this.r & 0xFF) << 16 | (this.g & 0xFF) << 8 | this.b & 0xFF;
   }

   public static EntityColor fromArgb(int argb) {
      return new EntityColor(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, argb >>> 24);
   }
}
