package dev.anchur.client.chunkfinder;

import net.minecraft.class_2818;

public final class ChunkLoadEvent {
   private final class_2818 chunk;

   public ChunkLoadEvent(class_2818 chunk) {
      this.chunk = chunk;
   }

   public class_2818 getChunk() {
      return this.chunk;
   }
}
