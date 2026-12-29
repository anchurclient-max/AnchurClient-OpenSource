package dev.anchur.client.chunkfinder;

import dev.anchur.client.render.WorldOverlay;
import net.minecraft.class_243;

public final class WorldRenderEvent {
   public final WorldRenderEvent.Renderer renderer = new WorldRenderEvent.Renderer();

   public static final class Renderer {
      public void stableBox(double x0, double y0, double z0, double x1, double y1, double z1, EntityColor side, EntityColor line, BoxRenderMode mode) {
         int fill = mode == BoxRenderMode.Lines ? 0 : side.toArgb();
         int edge = mode == BoxRenderMode.Sides ? 0 : line.toArgb();
         WorldOverlay.colouredBox(x0, y0, z0, x1, y1, z1, fill, edge);
      }

      public void stableTracer(class_243 to, EntityColor color, float width) {
         WorldOverlay.tracer(to.field_1352, to.field_1351, to.field_1350, color.toArgb() & 16777215, width);
      }
   }
}
