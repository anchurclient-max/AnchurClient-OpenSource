package dev.anchur.client.render.caves;

public final class Grid {
   public static final byte UNKNOWN = 0;
   public static final byte ROCK = 1;
   public static final byte AIR = 2;
   public static final byte WATER = 3;
   public static final byte LAVA = 4;
   public final int minX;
   public final int minY;
   public final int minZ;
   public final int sizeX;
   public final int sizeY;
   public final int sizeZ;
   private final byte[] cells;

   public Grid(int minX, int minY, int minZ, int sizeX, int sizeY, int sizeZ) {
      this.minX = minX;
      this.minY = minY;
      this.minZ = minZ;
      this.sizeX = sizeX;
      this.sizeY = sizeY;
      this.sizeZ = sizeZ;
      this.cells = new byte[sizeX * sizeY * sizeZ];
   }

   public boolean inside(int x, int y, int z) {
      return x >= this.minX && y >= this.minY && z >= this.minZ && x < this.minX + this.sizeX && y < this.minY + this.sizeY && z < this.minZ + this.sizeZ;
   }

   public int index(int x, int y, int z) {
      return ((y - this.minY) * this.sizeZ + (z - this.minZ)) * this.sizeX + (x - this.minX);
   }

   public byte get(int x, int y, int z) {
      return this.inside(x, y, z) ? this.cells[this.index(x, y, z)] : 0;
   }

   public void set(int x, int y, int z, byte type) {
      this.cells[this.index(x, y, z)] = type;
   }

   public boolean open(int x, int y, int z) {
      return this.get(x, y, z) >= 2;
   }
}
