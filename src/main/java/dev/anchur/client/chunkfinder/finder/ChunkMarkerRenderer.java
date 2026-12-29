package dev.anchur.client.chunkfinder.finder;

import java.util.List;

public final class ChunkMarkerRenderer {
   private static volatile List<ChunkAreaMerger.ChunkArea> chunkAreas = List.of();
   private static volatile List<ChunkAreaMerger.ChunkArea> chunkAreasV2 = List.of();
   private static volatile List<ChunkAreaMerger.ChunkArea> regionAreas = List.of();

   private ChunkMarkerRenderer() {
   }

   public static void setChunkAreas(List<ChunkAreaMerger.ChunkArea> areas, int color) {
      chunkAreas = areas == null ? List.of() : areas;
      ChunkFinderManager.susAreasShown(chunkAreas);
   }

   public static void setChunkAreasV2(List<ChunkAreaMerger.ChunkArea> areas) {
      chunkAreasV2 = areas == null ? List.of() : areas;
      ChunkFinderManager.susV2AreasShown(chunkAreasV2);
   }

   public static void setRegionOverlay(RegionBorderBuilder.BorderResult result, int fill, int outline) {
      regionAreas = result == null ? List.of() : result.areas();
   }

   public static void clearAreas() {
      chunkAreas = List.of();
      chunkAreasV2 = List.of();
      regionAreas = List.of();
   }

   public static List<ChunkAreaMerger.ChunkArea> chunkAreas() {
      return chunkAreas;
   }

   public static List<ChunkAreaMerger.ChunkArea> chunkAreasV2() {
      return chunkAreasV2;
   }

   public static List<ChunkAreaMerger.ChunkArea> regionAreas() {
      return regionAreas;
   }
}
