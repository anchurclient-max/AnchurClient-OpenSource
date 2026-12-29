package dev.anchur.client.render;

import dev.anchur.client.basefinder.BaseFinders;
import dev.anchur.client.basefinder.UndergroundFinder;
import dev.anchur.client.camera.CameraState;
import dev.anchur.client.chunkfinder.finder.ChunkAreaMerger;
import dev.anchur.client.chunkfinder.finder.ChunkFinderManager;
import dev.anchur.client.chunkfinder.finder.ChunkMarkerRenderer;
import dev.anchur.client.config.Settings;
import dev.anchur.client.hud.HudOverlay;
import dev.anchur.client.hud.ItemIcons;
import dev.anchur.client.hud.WorldLyrics;
import dev.anchur.client.module.Modules;
import dev.anchur.client.module.Setting;
import dev.anchur.client.render.caves.GeodeFinder;
import dev.anchur.client.ui.Anim;
import dev.anchur.client.ui.Fonts;
import dev.anchur.client.ui.Gfx;
import dev.anchur.client.ui.Glass;
import dev.anchur.client.ui.Theme;
import dev.anchur.client.ui.AnchurScreen;
import imgui.ImDrawList;
import imgui.ImGui;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.class_1044;
import net.minecraft.class_10868;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1923;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2586;
import net.minecraft.class_2636;
import net.minecraft.class_2818;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_408;
import net.minecraft.class_4184;
import net.minecraft.class_640;
import net.minecraft.class_742;
import net.minecraft.class_7923;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;

public final class WorldOverlay {
   public static final String[] ENTITY_STYLES = new String[]{"Box", "Filled box", "Filled", "Fade", "Glow", "Outline"};
   public static final String[] BLOCK_STYLES = new String[]{"Box", "Filled", "Fade", "Glow", "Solid", "Shaded"};
   public static final String[] CHUNK_STYLES = new String[]{"Plate", "Glow plate", "Box", "Filled", "Fade", "Glow", "Rounded"};
   private static final Matrix4f VP = new Matrix4f();
   private static double camX;
   private static double camY;
   private static double camZ;
   private static float partial;
   private static boolean ready;
   private static float W;
   private static float H;
   private static float uvX;
   private static float uvY;
   private static ImDrawList dl;
   private static final float NEAR = 0.05F;
   private static final int[][] FACES = new int[][]{{0, 3, 2, 1}, {4, 5, 6, 7}, {0, 1, 5, 4}, {3, 7, 6, 2}, {0, 4, 7, 3}, {1, 2, 6, 5}};
   private static final int[][] EDGES = new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 0}, {4, 5}, {5, 6}, {6, 7}, {7, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
   private static final int[][][] SOLID_FACE = new int[][][]{{FACES[0]}, {FACES[1]}, {FACES[2]}, {FACES[3]}, {FACES[4]}, {FACES[5]}};
   private static final int[][][] LIGHT_QUADS = new int[][][]{
      {{0, 0, 0}, {1, 0, 0}, {1, 0, 1}, {0, 0, 1}},
      {{0, 1, 0}, {0, 1, 1}, {1, 1, 1}, {1, 1, 0}},
      {{0, 0, 0}, {0, 1, 0}, {1, 1, 0}, {1, 0, 0}},
      {{0, 0, 1}, {1, 0, 1}, {1, 1, 1}, {0, 1, 1}},
      {{0, 0, 0}, {0, 0, 1}, {0, 1, 1}, {0, 1, 0}},
      {{1, 0, 0}, {1, 1, 0}, {1, 1, 1}, {1, 0, 1}}
   };
   private static final Vector4f TMP = new Vector4f();
   private static final int LIGHT_BUDGET = 60000;
   private static final int[][] PLATE_FACE = new int[][]{{0, 1, 2, 3}};
   private static final int[][] PLATE_EDGES = new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 0}};
   private static final float TRACER_NEAR = 0.1F;
   public static int lastTagCount;
   private static final Map<UUID, float[]> TAG_HP = new HashMap<>();
   private static final Set<Integer> NEAREST_SKINS = new HashSet<>();
   private static final Set<UUID> TAG_SEEN = new HashSet<>();
   private static long tagLast;
   private static float tagDt;
   private static final List<class_2338> spawners = new ArrayList<>();
   private static int spawnerTicks;

   public static void capture(class_4184 camera, Matrix4f view, Matrix4f projection, float pt) {
      VP.set(projection).mul(view);
      class_243 p = camera.method_71156();
      camX = p.field_1352;
      camY = p.field_1351;
      camZ = p.field_1350;
      partial = pt;
      ready = true;
   }

   public static void draw(ImDrawList list) {
      class_310 mc = class_310.method_1551();
      if (ready && mc.field_1687 != null && mc.field_1724 != null && !mc.field_1690.field_1842) {
         if (mc.field_1755 == null || mc.field_1755 instanceof class_408 || mc.field_1755 instanceof AnchurScreen) {
            W = ImGui.getIO().getDisplaySizeX();
            H = ImGui.getIO().getDisplaySizeY();
            if (!(W <= 0.0F) && !(H <= 0.0F)) {
               dl = list;
               uvX = ImGui.getFontTexUvWhitePixelX();
               uvY = ImGui.getFontTexUvWhitePixelY();
               if (Modules.BLOCK_ESP.isEnabled()) {
                  espBoxes(
                     BlockEsp.BLOCKS, Settings.blockEspMode, Settings.blockEspAlpha, Settings.blockEspFillOn, Settings.blockEspLine, Settings.blockEspTracer
                  );
               }

               if (Modules.STORAGE_ESP.isEnabled()) {
                  espBoxes(
                     BlockEsp.STORAGE,
                     Settings.storageEspMode,
                     Settings.storageEspAlpha,
                     Settings.storageEspFillOn,
                     Settings.storageEspLine,
                     Settings.storageEspTracer
                  );
               }

               if (Modules.HOLE_ESP.isEnabled()) {
                  HoleEsp.render();
               }

               if (Modules.ACTIVITY_ESP.isEnabled()) {
                  ActivityEsp.render();
               }

               if (Modules.LIGHT_FINDER.isEnabled()) {
                  lightFaces();
               }

               ChunkFinderManager.render();
               if (Modules.SUS_CHUNK_FINDER.isEnabled()) {
                  Set<Long> keys = new HashSet<>();

                  for (ChunkAreaMerger.ChunkArea a : ChunkMarkerRenderer.chunkAreas()) {
                     int ax0 = (int)Math.floor(a.minBlockX() / 16.0);
                     int az0 = (int)Math.floor(a.minBlockZ() / 16.0);
                     int ax1 = (int)Math.floor(a.maxBlockX() / 16.0);
                     int az1 = (int)Math.floor(a.maxBlockZ() / 16.0);

                     for (int cx = ax0; cx < ax1 && keys.size() < 4096; cx++) {
                        for (int cz = az0; cz < az1; cz++) {
                           keys.add(class_1923.method_8331(cx, cz));
                        }
                     }
                  }

                  roundedChunks(
                     keys,
                     Settings.susChunkPlateY,
                     Settings.susChunkHeight,
                     Settings.susChunkColor,
                     Settings.susChunkOpacity,
                     Settings.susChunkGrid,
                     Settings.susChunkTracer
                  );
                  if (Settings.susChunkSeedGeodes) {
                     geodes();
                  }
               }

               if (Modules.SUS_CHUNK_V2.isEnabled()) {
                  susChunkV2();
               }

               baseFinders(mc);
               if (Modules.CHUNK_FINDER.isEnabled()) {
                  roundedChunks(
                     UndergroundFinder.marks(),
                     Settings.chunkFinderPlateY,
                     1,
                     Settings.chunkFinderColor,
                     Settings.chunkFinderOpacity,
                     Settings.chunkFinderGrid,
                     Settings.chunkFinderTracer
                  );

                  for (int[] r : UndergroundFinder.rooms()) {
                     box(r[0], r[1], r[2], r[3], r[4], r[5], Settings.chunkFinderColor, 0, Settings.chunkFinderOpacity, 2.0F);
                  }
               }

               PlayerBypassEsp.render();
               entities(mc);
               if (Modules.NAME_TAGS.isEnabled()) {
                  nameTags(mc);
               }

               try {
                  WorldLyrics.draw(dl);
               } catch (RuntimeException var11) {
                  WorldLyrics.clear();
               }
            }
         }
      }
   }

   private static void baseFinders(class_310 mc) {
      if (Modules.CHUNK_SCANNER.isEnabled()) {
         Set<Long> scanSet = new HashSet<>();
         int pcx = mc.field_1724.method_24515().method_10263() >> 4;
         int pcz = mc.field_1724.method_24515().method_10260() >> 4;
         int reach = Math.max(2, Math.min(12, mc.field_1690.method_38521())) + 1;

         for (Entry<Long, BaseFinders.Entry> me : BaseFinders.chunks().entrySet()) {
            long key = me.getKey();
            int cx = class_1923.method_8325(key);
            int cz = class_1923.method_8332(key);
            if (Math.max(Math.abs(cx - pcx), Math.abs(cz - pcz)) <= reach) {
               BaseFinders.Entry e = me.getValue();
               BaseFinders.Report r = e.report();
               if (r != null && BaseFinders.scannerFlag(r)) {
                  scanSet.add(key);
                  if (Settings.scannerShowShafts) {
                     for (int[] b : r.shafts()) {
                        box(b[0], b[1], b[2], b[3], b[4], b[5], Settings.scannerColor, 0, Settings.scannerOpacity, 2.0F);
                     }
                  }
               }
            }
         }

         roundedChunks(scanSet, Settings.scannerPlateY, Settings.scannerHeight, Settings.scannerColor, Settings.scannerOpacity, false, Settings.scannerTracer);
      }
   }

   private static void susChunkV2() {
      List<ChunkAreaMerger.ChunkArea> areas = ChunkMarkerRenderer.chunkAreasV2();
      Set<Long> keys = new HashSet<>();

      for (ChunkAreaMerger.ChunkArea a : areas) {
         for (long cx = a.minimumX(); cx < a.maximumXExclusive() && keys.size() < 4096; cx++) {
            for (long cz = a.minimumZ(); cz < a.maximumZExclusive(); cz++) {
               keys.add(class_1923.method_8331((int)cx, (int)cz));
            }
         }
      }

      roundedChunks(keys, Settings.sus2PlateY, Settings.sus2Height, Settings.sus2Color, Settings.sus2Opacity, Settings.sus2Grid, Settings.sus2Tracer);
   }

   private static void entities(class_310 mc) {
      boolean players = Modules.PLAYER_ESP.isEnabled();
      boolean mobs = Modules.MOB_ESP.isEnabled();
      if (players || mobs) {
         Map<String, Integer> sel = mobs ? mobSelection() : Map.of();
         double pr = Settings.rangeSq(Settings.playerEspRange, 256);
         double mr = Settings.rangeSq(Settings.mobEspRange, 256);

         record T(class_1297 e, int color, boolean player, double d) {
         }

         List<T> list = new ArrayList<>();

         for (class_1297 e : mc.field_1687.method_18112()) {
            boolean self = e == mc.field_1724;
            if ((!self || players && showSelf(mc)) && e.method_5805() && !e.method_31481()) {
               double d = e.method_5858(mc.field_1724);
               if (e instanceof class_1657 p) {
                  if (players && !p.method_7325() && !(d > pr)) {
                     list.add(new T(e, Settings.playerEspColor, true, d));
                  }
               } else if (mobs && e instanceof class_1309 && d <= mr) {
                  Integer c = sel.get(class_7923.field_41177.method_10221(e.method_5864()).toString());
                  if (c != null) {
                     list.add(new T(e, c, false, d));
                  }
               }
            }
         }

         list.sort(Comparator.comparingDouble(tx -> -tx.d));

         for (T t : list) {
            class_238 b = lerpBox(t.e);
            int style = t.player ? Settings.playerEspMode : Settings.mobEspMode;
            float fill = t.player ? Settings.playerEspFill : Settings.mobEspFill;
            if (style == 0) {
               box(b.field_1323, b.field_1322, b.field_1321, b.field_1320, b.field_1325, b.field_1324, t.color, 0, fill, Settings.playerEspLine);
            } else if (style == 1) {
               filledBoxWithEdges(b.field_1323, b.field_1322, b.field_1321, b.field_1320, b.field_1325, b.field_1324, t.color, fill, Settings.playerEspLine);
            }

            if (t.e != mc.field_1724 && (t.player ? Settings.playerEspTracer : Settings.mobEspTracer)) {
               class_243 c = b.method_1005();
               tracer(c.field_1352, c.field_1351, c.field_1350, t.color, 1.2F);
            }
         }
      }
   }

   private static boolean showSelf(class_310 mc) {
      return Settings.playerEspSelf && (CameraState.freecam || !mc.field_1690.method_31044().method_31034());
   }

   private static Map<String, Integer> mobSelection() {
      for (Setting st : Modules.MOB_ESP.settings) {
         if (st.type == Setting.Type.LIST) {
            return st.selection();
         }
      }

      return Map.of();
   }

   public static int glowColor(class_1297 e) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1724 != null && e.method_5805() && (e != mc.field_1724 || showSelf(mc))) {
         if (e instanceof class_1542 item) {
            return itemGlow(mc, item);
         } else if (e instanceof class_1657 p) {
            return Modules.PLAYER_ESP.isEnabled()
                  && Settings.playerEspMode >= 2
                  && !p.method_7325()
                  && e.method_5858(mc.field_1724) <= Settings.rangeSq(Settings.playerEspRange, 256)
               ? encode(Settings.playerEspColor, Settings.playerEspMode)
               : 0;
         } else {
            if (e instanceof class_1309
               && Modules.MOB_ESP.isEnabled()
               && Settings.mobEspMode >= 2
               && e.method_5858(mc.field_1724) <= Settings.rangeSq(Settings.mobEspRange, 256)) {
               Integer c = mobSelection().get(class_7923.field_41177.method_10221(e.method_5864()).toString());
               if (c != null) {
                  return encode(c, Settings.mobEspMode);
               }
            }

            return 0;
         }
      } else {
         return 0;
      }
   }

   private static int itemGlow(class_310 mc, class_1542 item) {
      return Modules.ITEM_GLOW.isEnabled() && !(item.method_5858(mc.field_1724) > Settings.rangeSq(Settings.itemGlowRange, 256))
         ? ItemGlow.color(item.method_6983(), item.method_5628())
         : 0;
   }

   public static int encode(int rgb, int style) {
      int r = rgb >> 16 & 0xFF;
      int g = rgb >> 8 & 0xFF;
      int b = rgb & 0xFF;
      if (style >= 2 && style <= 4) {
         r = r & -4 | 2;
         g = g & -4 | 1;
         b = b & -4 | style - 1;
      } else if ((r & 3) == 2 && (g & 3) == 1) {
         r &= -4;
      }

      return 0xFF000000 | r << 16 | g << 8 | b;
   }

   public static float[] screenOf(double x, double y, double z) {
      Vector4f v = clip(x, y, z);
      if (v.w < 0.15F) {
         return null;
      } else {
         float sx = px(v);
         float sy = py(v);
         return !(sx < -W) && !(sx > W * 2.0F) && !(sy < -H) && !(sy > H * 2.0F) ? new float[]{sx, sy, v.w} : null;
      }
   }

   private static Vector4f clip(double x, double y, double z) {
      return VP.transform(new Vector4f((float)(x - camX), (float)(y - camY), (float)(z - camZ), 1.0F));
   }

   private static float px(Vector4f v) {
      return (v.x / v.w * 0.5F + 0.5F) * W;
   }

   private static float py(Vector4f v) {
      return (0.5F - v.y / v.w * 0.5F) * H;
   }

   private static Vector4f toNear(Vector4f out, Vector4f in) {
      return new Vector4f(out).lerp(in, (0.05F - out.w) / (in.w - out.w));
   }

   private static int abgr(int argb, float a) {
      int al = Math.round(Math.max(0.0F, Math.min(1.0F, a)) * 255.0F);
      return al << 24 | (argb & 0xFF) << 16 | argb & 0xFF00 | argb >> 16 & 0xFF;
   }

   private static class_238 lerpBox(class_1297 e) {
      double x = e.field_6014 + (e.method_23317() - e.field_6014) * partial;
      double y = e.field_6036 + (e.method_23318() - e.field_6036) * partial;
      double z = e.field_5969 + (e.method_23321() - e.field_5969) * partial;
      return e.method_5829().method_989(x - e.method_23317(), y - e.method_23318(), z - e.method_23321());
   }

   private static void espBoxes(BlockEsp esp, int style, float alpha, boolean fillOn, float line, boolean tracers) {
      float a = fillOn ? Math.max(0.0F, Math.min(1.0F, alpha / 255.0F)) : 0.0F;
      esp.forEach((x0, y0, z0, x1, y1, z1, c) -> {
         if (style == 4) {
            solidBox(x0, y0, z0, x1, y1, z1, c, a);
         } else {
            box(x0, y0, z0, x1, y1, z1, c, style, a, line);
         }

         if (tracers) {
            tracer((x0 + x1) / 2.0, (y0 + y1) / 2.0, (z0 + z1) / 2.0, c, line);
         }
      });
   }

   static void solidBox(double x0, double y0, double z0, double x1, double y1, double z1, int rgb, float alpha) {
      if (!(alpha <= 0.001F)) {
         if (!(camX > x0) || !(camX < x1) || !(camY > y0) || !(camY < y1) || !(camZ > z0) || !(camZ < z1)) {
             Vector4f[] c = new Vector4f[]{
               clip(x0, y0, z0), clip(x1, y0, z0), clip(x1, y1, z0), clip(x0, y1, z0), clip(x0, y0, z1), clip(x1, y0, z1), clip(x1, y1, z1), clip(x0, y1, z1)
            };
            if (!offscreen(c)) {
               int col = abgr(rgb, alpha);

               for (int i = 0; i < FACES.length; i++) {
                  boolean facing = switch (i) {
                     case 0 -> z0 - camZ > 0.0;
                     case 1 -> z1 - camZ < 0.0;
                     case 2 -> y0 - camY > 0.0;
                     case 3 -> y1 - camY < 0.0;
                     case 4 -> x0 - camX > 0.0;
                     default -> x1 - camX < 0.0;
                  };
                  if (facing) {
                     fillFaces(c, SOLID_FACE[i], col, col);
                  }
               }
            }
         }
      }
   }

   static void filledBoxWithEdges(double x0, double y0, double z0, double x1, double y1, double z1, int rgb, float fill, float line) {
      box(x0, y0, z0, x1, y1, z1, rgb, 1, fill, line);
      box(x0, y0, z0, x1, y1, z1, rgb, 0, fill, line);
   }

   static void box(double x0, double y0, double z0, double x1, double y1, double z1, int rgb, int style, float fill, float line) {
      if (!(camX > x0 - 0.1) || !(camX < x1 + 0.1) || !(camY > y0 - 0.1) || !(camY < y1 + 0.1) || !(camZ > z0 - 0.1) || !(camZ < z1 + 0.1)) {
         Vector4f[] c = new Vector4f[]{
            clip(x0, y0, z0), clip(x1, y0, z0), clip(x1, y1, z0), clip(x0, y1, z0), clip(x0, y0, z1), clip(x1, y0, z1), clip(x1, y1, z1), clip(x0, y1, z1)
         };
         if (!offscreen(c)) {
            switch (style) {
               case 1:
                  faces(c, rgb, fill, false);
                  break;
               case 2:
                  faces(c, rgb, Math.min(1.0F, fill * 1.8F), true);
                  edges(c, abgr(rgb, 0.95F), line);
                  break;
               case 3:
                  faces(c, rgb, fill * 0.45F, true);
                  edges(c, abgr(rgb, 0.08F), line * 8.0F);
                  edges(c, abgr(rgb, 0.16F), line * 4.5F);
                  edges(c, abgr(rgb, 0.35F), line * 2.2F);
                  edges(c, abgr(brighten(rgb), 1.0F), line);
                  break;
               case 4:
               default:
                  edges(c, abgr(rgb, 1.0F), line);
                  break;
               case 5:
                  faces(c, rgb, fill, false);
                  edges(c, abgr(rgb, 0.9F), Math.max(0.5F, line * 0.7F));
            }
         }
      }
   }

   public static void colouredBox(double x0, double y0, double z0, double x1, double y1, double z1, int fillArgb, int lineArgb) {
      if (dl != null) {
         boolean inside = camX > x0 - 0.1 && camX < x1 + 0.1 && camY > y0 - 0.1 && camY < y1 + 0.1 && camZ > z0 - 0.1 && camZ < z1 + 0.1;
         Vector4f[] c = new Vector4f[]{
            clip(x0, y0, z0), clip(x1, y0, z0), clip(x1, y1, z0), clip(x0, y1, z0), clip(x0, y0, z1), clip(x1, y0, z1), clip(x1, y1, z1), clip(x0, y1, z1)
         };
         if (!offscreen(c)) {
            if (!inside && fillArgb >>> 24 != 0) {
               faces(c, fillArgb & 16777215, (fillArgb >>> 24) / 255.0F, false);
            }

            if (lineArgb >>> 24 != 0) {
               edges(c, abgr(lineArgb, (lineArgb >>> 24) / 255.0F), 1.5F);
            }
         }
      }
   }

   private static int brighten(int rgb) {
      return Gfx.lerpColor(rgb | 0xFF000000, -1, 0.35F);
   }

   private static boolean offscreen(Vector4f[] c) {
      boolean anyFront = false;
      boolean left = true;
      boolean right = true;
      boolean up = true;
      boolean down = true;

      for (Vector4f v : c) {
         if (v.w < 0.05F) {
            down = false;
            up = false;
            right = false;
            left = false;
         } else {
            anyFront = true;
            float x = px(v);
            float y = py(v);
            if (x >= 0.0F) {
               left = false;
            }

            if (x <= W) {
               right = false;
            }

            if (y >= 0.0F) {
               up = false;
            }

            if (y <= H) {
               down = false;
            }
         }
      }

      return !anyFront || left || right || up || down;
   }

   private static void edges(Vector4f[] c, int col, float th) {
      for (int[] e : EDGES) {
         Vector4f a = c[e[0]];
         Vector4f b = c[e[1]];
         if (!(a.w < 0.05F) || !(b.w < 0.05F)) {
            if (a.w < 0.05F) {
               a = toNear(a, b);
            } else if (b.w < 0.05F) {
               b = toNear(b, a);
            }

            dl.addLine(px(a), py(a), px(b), py(b), col, th);
         }
      }
   }

   private static void lightFaces() {
      float alpha = Settings.lightFinderAlpha;
      if (!(alpha <= 0.0F)) {
         int tint = (Settings.lightFinderCustomColor ? Settings.lightFinderColor : Theme.primary) | 0xFF000000;
         int dark = Gfx.lerpColor(tint, -16777216, 0.78F);
         int bright = Gfx.lerpColor(tint, -1, 0.12F);
         int[] colours = new int[16];

         for (int l = 1; l <= 15; l++) {
            colours[l] = abgr(Gfx.lerpColor(dark, bright, l / 15.0F), Math.min(255.0F, alpha) / 255.0F);
         }

         float[] sx = new float[4];
         float[] sy = new float[4];
         List<LightFinder.ChunkFaces> all = new ArrayList<>();

         for (LightFinder.ChunkFaces ch : LightFinder.chunks()) {
            all.add(ch);
         }

         all.sort(Comparator.comparingDouble(chx -> sq(chx.originX() + 8 - camX) + sq(chx.originZ() + 8 - camZ)));
         List<LightFinder.ChunkFaces> shown = new ArrayList<>();
         int budget = 60000;

         for (LightFinder.ChunkFaces ch : all) {
            if (budget <= 0) {
               break;
            }

            double top = ch.highY();
            double bot = ch.lowY();
            Vector4f[] box = new Vector4f[]{
               clip(ch.originX(), bot, ch.originZ()),
               clip(ch.originX() + 16, bot, ch.originZ()),
               clip(ch.originX() + 16, top, ch.originZ()),
               clip(ch.originX(), top, ch.originZ()),
               clip(ch.originX(), bot, ch.originZ() + 16),
               clip(ch.originX() + 16, bot, ch.originZ() + 16),
               clip(ch.originX() + 16, top, ch.originZ() + 16),
               clip(ch.originX(), top, ch.originZ() + 16)
            };
            if (!offscreen(box)) {
               budget -= ch.faces().length;
               shown.add(ch);
            }
         }

         for (int level = 1; level <= 15; level++) {
            int col = colours[level];

            for (LightFinder.ChunkFaces ch : shown) {
               int[] faces = ch.faces();
               int k = ch.levelStart()[level];

               for (int end = ch.levelStart()[level + 1]; k < end; k++) {
                  int p = faces[k];
                  int bx = ch.originX() + LightFinder.faceX(p);
                  int by = ch.minY() + LightFinder.faceY(p);
                  int bz = ch.originZ() + LightFinder.faceZ(p);
                  int[][] q = LIGHT_QUADS[LightFinder.faceDir(p)];
                  boolean allFront = true;
                  boolean anyFront = false;

                  for (int i = 0; i < 4; i++) {
                     TMP.set((float)(bx + q[i][0] - camX), (float)(by + q[i][1] - camY), (float)(bz + q[i][2] - camZ), 1.0F);
                     VP.transform(TMP);
                     if (TMP.w < 0.05F) {
                        allFront = false;
                     } else {
                        anyFront = true;
                        sx[i] = px(TMP);
                        sy[i] = py(TMP);
                     }
                  }

                  if (anyFront) {
                     if (allFront) {
                        dl.primReserve(6, 4);
                        int base = dl.getVtxCurrentIdx();

                        for (int ix = 0; ix < 4; ix++) {
                           dl.primWriteVtx(sx[ix], sy[ix], uvX, uvY, col);
                        }

                        dl.primWriteIdx(base);
                        dl.primWriteIdx(base + 1);
                        dl.primWriteIdx(base + 2);
                        dl.primWriteIdx(base);
                        dl.primWriteIdx(base + 2);
                        dl.primWriteIdx(base + 3);
                     } else {
                        Vector4f[] c = new Vector4f[4];

                        for (int ix = 0; ix < 4; ix++) {
                           c[ix] = clip(bx + q[ix][0], by + q[ix][1], bz + q[ix][2]);
                        }

                        fillFaces(c, PLATE_FACE, col, col);
                     }
                  }
               }
            }
         }
      }
   }

   private static void geodes() {
      List<GeodeFinder.Geode> list = new ArrayList<>(GeodeFinder.geodes(GeodeFinder.devMaxY));
      Set<Long> marked = new HashSet<>();

      for (GeodeFinder.Geode g : list) {
         long key = class_1923.method_8331(g.x() >> 4, g.z() >> 4);
         if (marked.add(key)) {
         }
      }

      roundedChunks(
         marked,
         Settings.susChunkPlateY,
         Settings.susChunkHeight,
         Settings.susChunkColor,
         Settings.susChunkOpacity,
         Settings.susChunkGrid,
         Settings.susChunkTracer
      );
   }

   private static double sq(double v) {
      return v * v;
   }

   static void plate(double x0, double z0, double x1, double z1, double y, int rgb, float alpha, boolean outline, boolean grid) {
      Vector4f[] c = new Vector4f[]{clip(x0, y, z0), clip(x1, y, z0), clip(x1, y, z1), clip(x0, y, z1)};
      if (!offscreen(c)) {
         facesOf(c, PLATE_FACE, rgb, alpha, false);
         if (grid) {
            plateGrid(x0, z0, x1, z1, y, abgr(rgb, Math.min(1.0F, alpha + 0.25F)));
         }

         if (outline) {
            int col = abgr(rgb, Math.min(1.0F, alpha + 0.45F));

            for (int[] e : PLATE_EDGES) {
               segment(c[e[0]], c[e[1]], col, 1.5F);
            }
         }
      }
   }

   private static void chunkMark(long key, int style, int y, int height, int rgb, float alpha, boolean outline, boolean grid, boolean tracer) {
      int x0 = class_1923.method_8325(key) << 4;
      int z0 = class_1923.method_8332(key) << 4;
      areaMark(x0, z0, x0 + 16, z0 + 16, style, y, height, rgb, alpha, outline, grid, tracer);
   }

   static void areaMark(
      double x0, double z0, double x1, double z1, int style, int y, int height, int rgb, float alpha, boolean outline, boolean grid, boolean tracer
   ) {
      int y1 = y + Math.max(1, height);
      switch (style) {
         case 1:
            plate(x0, z0, x1, z1, y, rgb, alpha, false, grid);
            Vector4f[] c = new Vector4f[]{clip(x0, y, z0), clip(x1, y, z0), clip(x1, y, z1), clip(x0, y, z1)};
            if (!offscreen(c)) {
               for (int[] e : PLATE_EDGES) {
                  segment(c[e[0]], c[e[1]], abgr(rgb, 0.08F), 12.0F);
               }

               for (int[] e : PLATE_EDGES) {
                  segment(c[e[0]], c[e[1]], abgr(rgb, 0.18F), 6.0F);
               }

               for (int[] e : PLATE_EDGES) {
                  segment(c[e[0]], c[e[1]], abgr(rgb, 0.4F), 3.0F);
               }

               for (int[] e : PLATE_EDGES) {
                  segment(c[e[0]], c[e[1]], abgr(brighten(rgb), 1.0F), 1.5F);
               }
            }
            break;
         case 2:
         case 3:
         case 4:
         case 5:
            int boxStyle = style - 2;
            boolean inside = camX > x0 - 0.1 && camX < x1 + 0.1 && camY > y - 0.1 && camY < y1 + 0.1 && camZ > z0 - 0.1 && camZ < z1 + 0.1;
            if (inside) {
               Vector4f[] corners = new Vector4f[]{
                  clip(x0, y, z0), clip(x1, y, z0), clip(x1, y1, z0), clip(x0, y1, z0), clip(x0, y, z1), clip(x1, y, z1), clip(x1, y1, z1), clip(x0, y1, z1)
               };
               edges(corners, abgr(rgb, 1.0F), 1.5F);
            } else {
               box(x0, y, z0, x1, y1, z1, rgb, boxStyle, alpha, 1.5F);
               if (boxStyle == 1 && outline) {
                  box(x0, y, z0, x1, y1, z1, rgb, 0, alpha, 1.5F);
               }
            }

            if (grid) {
               plateGrid(x0, z0, x1, z1, y, abgr(rgb, Math.min(1.0F, alpha + 0.25F)));
            }
            break;
         case 6:
            roundedMark(x0, z0, x1, z1, y, height, rgb, alpha, grid);
            break;
         default:
            plate(x0, z0, x1, z1, y, rgb, alpha, outline, grid);
      }

      if (tracer) {
         tracer((x0 + x1) / 2.0, style >= 2 && style <= 5 ? (y + y1) / 2.0 : y, (z0 + z1) / 2.0, rgb, 1.2F);
      }
   }

   private static void roundedMark(double x0, double z0, double x1, double z1, int y, int height, int rgb, float alpha, boolean grid) {
      double r = Math.min((double)Settings.chunkRoundness, Math.min(x1 - x0, z1 - z0) / 2.0);
      double[][] corners = new double[][]{{x1 - r, z1 - r, 0.0}, {x0 + r, z1 - r, 90.0}, {x0 + r, z0 + r, 180.0}, {x1 - r, z0 + r, 270.0}};
      int seg = 8;
      int n = corners.length * (seg + 1);
      double[] rx = new double[n];
      double[] rz = new double[n];
      int k = 0;

      for (double[] c : corners) {
         for (int i = 0; i <= seg; k++) {
            double a = Math.toRadians(c[2] + 90.0 * i / seg);
            rx[k] = c[0] + Math.cos(a) * r;
            rz[k] = c[1] + Math.sin(a) * r;
            i++;
         }
      }

      Vector4f[] pts = new Vector4f[n];

      for (int i = 0; i < n; i++) {
         pts[i] = clip(rx[i], y, rz[i]);
      }

      if (!offscreen(pts)) {
         fillPoly(pts, abgr(rgb, Math.min(1.0F, alpha + 0.15F)), abgr(rgb, alpha * 0.45F));
         if (grid) {
            plateGrid(x0, z0, x1, z1, y, abgr(rgb, Math.min(1.0F, alpha + 0.2F)));
         }

         int rim = abgr(brighten(rgb), 1.0F);

         for (int i = 0; i < n; i++) {
            rimLine(pts[i], pts[(i + 1) % n], rgb, rim);
         }
      }
   }

   static void roundedChunks(Set<Long> keys, int y, int height, int rgb, float alpha, boolean grid, boolean tracer) {
      roundedChunks(keys, y, rgb, alpha, grid, tracer);
      if (Settings.chunkGlow && !Settings.chunkFade && !keys.isEmpty()) {
         Glow.chunks(keys, y, rgb);
      }
   }

   static void roundedChunks(Set<Long> keys, int y, int rgb, float alpha, boolean grid, boolean tracer) {
      if (!keys.isEmpty()) {
         double r = Math.max(0.0F, Math.min(8.0F, Settings.chunkRoundness));
         int seg = 8;
         int fill = abgr(rgb, Math.min(1.0F, alpha * 0.85F + 0.05F));
         int rim = abgr(brighten(rgb), 1.0F);
         if (Settings.chunkFade) {
            Glow.fade(keys, y, rgb, Math.min(1.0F, alpha * 0.85F + 0.05F));
         }

         for (long key : keys) {
            int cx = class_1923.method_8325(key);
            int cz = class_1923.method_8332(key);
            double x0 = cx * 16.0;
            double z0 = cz * 16.0;
            double x1 = x0 + 16.0;
            double z1 = z0 + 16.0;
            boolean e = keys.contains(class_1923.method_8331(cx + 1, cz));
            boolean w = keys.contains(class_1923.method_8331(cx - 1, cz));
            boolean s = keys.contains(class_1923.method_8331(cx, cz + 1));
            boolean n = keys.contains(class_1923.method_8331(cx, cz - 1));
            double[][] corner = new double[][]{
               {x1, z1, x1 - r, z1 - r, 0.0}, {x0, z1, x0 + r, z1 - r, 90.0}, {x0, z0, x0 + r, z0 + r, 180.0}, {x1, z0, x1 - r, z0 + r, 270.0}
            };
            boolean[] round = new boolean[]{!e && !s, !w && !s, !w && !n, !e && !n};
            boolean[] sideOpen = new boolean[]{!s, !w, !n, !e};
            List<double[]> ring = new ArrayList<>(40);
            List<Boolean> open = new ArrayList<>(40);

            for (int c = 0; c < 4; c++) {
               if (!round[c]) {
                  ring.add(new double[]{corner[c][0], corner[c][1]});
                  open.add(sideOpen[c]);
               } else {
                  for (int i = 0; i <= seg; i++) {
                     double a = Math.toRadians(corner[c][4] + 90.0 * i / seg);
                     ring.add(new double[]{corner[c][2] + Math.cos(a) * r, corner[c][3] + Math.sin(a) * r});
                     open.add(i < seg || sideOpen[c]);
                  }
               }
            }

            int m = ring.size();
            Vector4f[] pts = new Vector4f[m];

            for (int i = 0; i < m; i++) {
               pts[i] = clip(ring.get(i)[0], y, ring.get(i)[1]);
            }

            if (!offscreen(pts)) {
               fillPoly(pts, fill, fill);
               if (grid) {
                  plateGrid(x0, z0, x1, z1, y, abgr(rgb, Math.min(1.0F, alpha + 0.2F)));
               }

               for (int i = 0; i < m; i++) {
                  if (open.get(i) && !Settings.chunkFade) {
                     int j = (i + 1) % m;
                     Vector4f a = pts[i];
                     Vector4f b = pts[j];
                     segment(a, b, rim, 1.6F);
                  }
               }

               if (tracer) {
                  tracer(x0 + 8.0, y, z0 + 8.0, rgb, 1.2F);
               }
            }
         }
      }
   }

   private static void rimLine(Vector4f a, Vector4f b, int rgb, int rim) {
      if (Settings.chunkGlow) {
         segment(a, b, abgr(rgb, 0.1F), 7.0F);
         segment(a, b, abgr(rgb, 0.22F), 4.0F);
         segment(a, b, abgr(brighten(rgb), 0.55F), 2.5F);
      }

      segment(a, b, rim, Settings.chunkGlow ? 1.6F : 1.5F);
   }

   private static void plateGrid(double x0, double z0, double x1, double z1, double y, int col) {
      for (double gx = x0 + 4.0; gx < x1 - 0.01; gx += 4.0) {
         segment(clip(gx, y, z0), clip(gx, y, z1), col, 1.0F);
      }

      for (double gz = z0 + 4.0; gz < z1 - 0.01; gz += 4.0) {
         segment(clip(x0, y, gz), clip(x1, y, gz), col, 1.0F);
      }
   }

   private static void segment(Vector4f a, Vector4f b, int col, float th) {
      if (!(a.w < 0.05F) || !(b.w < 0.05F)) {
         if (a.w < 0.05F) {
            a = toNear(a, b);
         } else if (b.w < 0.05F) {
            b = toNear(b, a);
         }

         dl.addLine(px(a), py(a), px(b), py(b), col, th);
      }
   }

   private static void faces(Vector4f[] c, int rgb, float alpha, boolean fade) {
      facesOf(c, FACES, rgb, alpha, fade);
   }

   private static void facesOf(Vector4f[] c, int[][] faces, int rgb, float alpha, boolean fade) {
      int edge = abgr(rgb, alpha);
      fillFaces(c, faces, edge, fade ? abgr(rgb, 0.0F) : edge);
   }

   private static void fillFaces(Vector4f[] c, int[][] faces, int edge, int mid) {
      for (int[] f : faces) {
         List<Vector4f> poly = new ArrayList<>(6);

         for (int i = 0; i < 4; i++) {
            Vector4f a = c[f[i]];
            Vector4f b = c[f[(i + 1) % 4]];
            boolean ai = a.w >= 0.05F;
            boolean bi = b.w >= 0.05F;
            if (ai) {
               poly.add(a);
            }

            if (ai != bi) {
               poly.add(new Vector4f(a).lerp(b, (0.05F - a.w) / (b.w - a.w)));
            }
         }

         int n = poly.size();
         if (n >= 3) {
            float[] xs = new float[n];
            float[] ys = new float[n];
            float cx = 0.0F;
            float cy = 0.0F;

            for (int i = 0; i < n; i++) {
               xs[i] = px(poly.get(i));
               ys[i] = py(poly.get(i));
               cx += xs[i];
               cy += ys[i];
            }

            cx /= n;
            cy /= n;
            dl.primReserve(n * 3, n + 1);
            int base = dl.getVtxCurrentIdx();
            dl.primWriteVtx(cx, cy, uvX, uvY, mid);

            for (int i = 0; i < n; i++) {
               dl.primWriteVtx(xs[i], ys[i], uvX, uvY, edge);
            }

            for (int i = 0; i < n; i++) {
               dl.primWriteIdx(base);
               dl.primWriteIdx(base + 1 + i);
               dl.primWriteIdx(base + 1 + (i + 1) % n);
            }
         }
      }
   }

   public static void tracer(double x, double y, double z, int rgb, float th) {
      if (dl != null) {
         Vector4f b = clip(x, y, z);
         class_310 mc = class_310.method_1551();
         Vector4f a;
         if (CameraState.freecam && Settings.freecamStickTracers && mc.field_1724 != null) {
            class_243 eye = mc.field_1724.method_5836(partial);
            a = clip(eye.field_1352, eye.field_1351, eye.field_1350);
         } else {
            a = new Vector4f(0.0F, 0.0F, 0.0F, 1.0F);
         }

         if (!(a.w < 0.1F) || !(b.w < 0.1F)) {
            if (a.w < 0.1F) {
               a = new Vector4f(a).lerp(b, (0.1F - a.w) / (b.w - a.w));
            } else if (b.w < 0.1F) {
               b = new Vector4f(b).lerp(a, (0.1F - b.w) / (a.w - b.w));
            }

            float x0 = px(a);
            float y0 = py(a);
            float x1 = px(b);
            float y1 = py(b);
            float m = 64.0F;
            float lo = 0.0F;
            float hi = 1.0F;
            float dx = x1 - x0;
            float dy = y1 - y0;
            float[] pp = new float[]{-dx, dx, -dy, dy};
            float[] qq = new float[]{x0 + m, W + m - x0, y0 + m, H + m - y0};

            for (int i = 0; i < 4; i++) {
               if (Math.abs(pp[i]) < 1.0E-6F) {
                  if (qq[i] < 0.0F) {
                     return;
                  }
               } else {
                  float t = qq[i] / pp[i];
                  if (pp[i] < 0.0F) {
                     if (t > hi) {
                        return;
                     }

                     if (t > lo) {
                        lo = t;
                     }
                  } else {
                     if (t < lo) {
                        return;
                     }

                     if (t < hi) {
                        hi = t;
                     }
                  }
               }
            }

            if (Float.isFinite(x0 + y0 + x1 + y1)) {
               dl.addLine(x0 + dx * lo, y0 + dy * lo, x0 + dx * hi, y0 + dy * hi, abgr(rgb, 0.85F), th);
            }
         }
      }
   }

   public static double camX() {
      return camX;
   }

   public static double camY() {
      return camY;
   }

   public static double camZ() {
      return camZ;
   }

   public static float partialTick() {
      return partial;
   }

   public static float screenW() {
      return W;
   }

   public static float screenH() {
      return H;
   }

   public static ImDrawList list() {
      return dl;
   }

   public static int col(int argb, float a) {
      return abgr(argb, (argb >>> 24) / 255.0F * a);
   }

   public static float[] screen(double x, double y, double z) {
      Vector4f v = clip(x, y, z);
      return v.w < 0.05F ? null : new float[]{px(v), py(v), v.w};
   }

   public static float depth(double x, double y, double z) {
      return clip(x, y, z).w;
   }

   public static void line(double x0, double y0, double z0, double x1, double y1, double z1, int argb, float th) {
      if (dl != null && argb >>> 24 != 0) {
         segment(clip(x0, y0, z0), clip(x1, y1, z1), col(argb, 1.0F), th);
      }
   }

   public static void poly(double[] xyz, int edgeArgb, int midArgb) {
      if (dl != null && xyz.length >= 9) {
         int n = xyz.length / 3;
         Vector4f[] c = new Vector4f[n];

         for (int i = 0; i < n; i++) {
            c[i] = clip(xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2]);
         }

         fillPoly(c, col(edgeArgb, 1.0F), col(midArgb, 1.0F));
      }
   }

   public static void poly(double[] xyz, int[] argb, int midArgb) {
      if (dl != null && xyz.length >= 9) {
         int n = xyz.length / 3;
         Vector4f[] c = new Vector4f[n];
         float cx = 0.0F;
         float cy = 0.0F;

         for (int i = 0; i < n; i++) {
            c[i] = clip(xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2]);
            if (c[i].w < 0.05F) {
               poly(xyz, midArgb, midArgb);
               return;
            }

            cx += px(c[i]) / n;
            cy += py(c[i]) / n;
         }

         if (!offscreen(c)) {
            dl.primReserve(n * 3, n + 1);
            int base = dl.getVtxCurrentIdx();
            dl.primWriteVtx(cx, cy, uvX, uvY, col(midArgb, 1.0F));

            for (int i = 0; i < n; i++) {
               dl.primWriteVtx(px(c[i]), py(c[i]), uvX, uvY, col(argb[i], 1.0F));
            }

            for (int i = 0; i < n; i++) {
               dl.primWriteIdx(base);
               dl.primWriteIdx(base + 1 + i);
               dl.primWriteIdx(base + 1 + (i + 1) % n);
            }
         }
      }
   }

   static void strip(double[][] lines, int[] argb) {
      if (dl != null) {
         int m = lines.length;
         int n = lines[0].length / 3;
         Vector4f[][] c = new Vector4f[m][n];
         Vector4f[] ends = new Vector4f[n * 2];
         int[] color = new int[m];
         boolean front = true;

         for (int k = 0; k < m; k++) {
            color[k] = col(argb[k], 1.0F);

            for (int i = 0; i < n; i++) {
               c[k][i] = clip(lines[k][i * 3], lines[k][i * 3 + 1], lines[k][i * 3 + 2]);
               front &= c[k][i].w >= 0.05F;
               if (k == 0) {
                  ends[i] = c[k][i];
               }

               if (k == m - 1) {
                  ends[n + i] = c[k][i];
               }
            }
         }

         if (!offscreen(ends)) {
            if (!front) {
               for (int k = 0; k + 1 < m; k++) {
                  for (int i = 0; i < n; i++) {
                     int j = (i + 1) % n;
                     cutQuad(new Vector4f[]{c[k][i], c[k][j], c[k + 1][j], c[k + 1][i]}, new int[]{color[k], color[k], color[k + 1], color[k + 1]});
                  }
               }
            } else {
               dl.primReserve((m - 1) * n * 6, m * n);
               int base = dl.getVtxCurrentIdx();

               for (int k = 0; k < m; k++) {
                  for (int i = 0; i < n; i++) {
                     dl.primWriteVtx(px(c[k][i]), py(c[k][i]), uvX, uvY, color[k]);
                  }
               }

               for (int k = 0; k + 1 < m; k++) {
                  for (int i = 0; i < n; i++) {
                     int j = (i + 1) % n;
                     int a = base + k * n + i;
                     int b = base + k * n + j;
                     dl.primWriteIdx(a);
                     dl.primWriteIdx(b);
                     dl.primWriteIdx(b + n);
                     dl.primWriteIdx(a);
                     dl.primWriteIdx(b + n);
                     dl.primWriteIdx(a + n);
                  }
               }
            }
         }
      }
   }

   private static void cutQuad(Vector4f[] c, int[] color) {
      float[] xs = new float[8];
      float[] ys = new float[8];
      int[] cs = new int[8];
      int n = 0;

      for (int i = 0; i < 4; i++) {
         Vector4f a = c[i];
         Vector4f b = c[(i + 1) % 4];
         boolean ai = a.w >= 0.05F;
         boolean bi = b.w >= 0.05F;
         if (ai) {
            xs[n] = px(a);
            ys[n] = py(a);
            cs[n++] = color[i];
         }

         if (ai != bi) {
            float t = (0.05F - a.w) / (b.w - a.w);
            Vector4f v = new Vector4f(a).lerp(b, t);
            xs[n] = px(v);
            ys[n] = py(v);
            int p = color[i];
            int q = color[(i + 1) % 4];
            int mix = 0;

            for (int s = 0; s < 32; s += 8) {
               mix |= Math.round((p >>> s & 0xFF) + ((q >>> s & 0xFF) - (p >>> s & 0xFF)) * t) << s;
            }

            cs[n++] = mix;
         }
      }

      if (n >= 3) {
         dl.primReserve((n - 2) * 3, n);
         int base = dl.getVtxCurrentIdx();

         for (int i = 0; i < n; i++) {
            dl.primWriteVtx(xs[i], ys[i], uvX, uvY, cs[i]);
         }

         for (int i = 2; i < n; i++) {
            dl.primWriteIdx(base);
            dl.primWriteIdx(base + i - 1);
            dl.primWriteIdx(base + i);
         }
      }
   }

   private static void fillPoly(Vector4f[] c, int edge, int mid) {
      List<Vector4f> poly = new ArrayList<>(c.length + 2);

      for (int i = 0; i < c.length; i++) {
         Vector4f a = c[i];
         Vector4f b = c[(i + 1) % c.length];
         boolean ai = a.w >= 0.05F;
         boolean bi = b.w >= 0.05F;
         if (ai) {
            poly.add(a);
         }

         if (ai != bi) {
            poly.add(new Vector4f(a).lerp(b, (0.05F - a.w) / (b.w - a.w)));
         }
      }

      int n = poly.size();
      if (n >= 3) {
         float[] xs = new float[n];
         float[] ys = new float[n];
         float cx = 0.0F;
         float cy = 0.0F;

         for (int i = 0; i < n; i++) {
            xs[i] = px(poly.get(i));
            ys[i] = py(poly.get(i));
            cx += xs[i];
            cy += ys[i];
         }

         cx /= n;
         cy /= n;
         dl.primReserve(n * 3, n + 1);
         int base = dl.getVtxCurrentIdx();
         dl.primWriteVtx(cx, cy, uvX, uvY, mid);

         for (int i = 0; i < n; i++) {
            dl.primWriteVtx(xs[i], ys[i], uvX, uvY, edge);
         }

         for (int i = 0; i < n; i++) {
            dl.primWriteIdx(base);
            dl.primWriteIdx(base + 1 + i);
            dl.primWriteIdx(base + 1 + (i + 1) % n);
         }
      }
   }

   public static void dot(double x, double y, double z, float size, int argb) {
      if (dl != null && argb >>> 24 != 0) {
         Vector4f v = clip(x, y, z);
         if (!(v.w < 0.05F)) {
            float r = Math.max(0.6F, Math.min(40.0F, size / Math.max(0.3F, v.w) * (H / 600.0F)));
            dl.addCircleFilled(px(v), py(v), r, col(argb, 1.0F), r > 6.0F ? 20 : 10);
         }
      }
   }

   public static void glowDot(double x, double y, double z, float size, int argb) {
      if (dl != null && argb >>> 24 != 0) {
         Vector4f v = clip(x, y, z);
         if (!(v.w < 0.05F)) {
            float r = Math.max(0.6F, Math.min(40.0F, size / Math.max(0.3F, v.w) * (H / 600.0F)));
            float sx = px(v);
            float sy = py(v);
            dl.addCircleFilled(sx, sy, r * 3.2F, col(argb, 0.1F), 20);
            dl.addCircleFilled(sx, sy, r * 2.0F, col(argb, 0.22F), 18);
            dl.addCircleFilled(sx, sy, r, col(argb, 1.0F), 14);
            dl.addCircleFilled(sx, sy, r * 0.45F, col(Gfx.lerpColor(argb | 0xFF000000, -1, 0.6F), (argb >>> 24) / 255.0F), 10);
         }
      }
   }

   public static void box(double x0, double y0, double z0, double x1, double y1, double z1, int faceArgb, int lineArgb, float th) {
      if (dl != null) {
         Vector4f[] c = new Vector4f[]{
            clip(x0, y0, z0), clip(x1, y0, z0), clip(x1, y1, z0), clip(x0, y1, z0), clip(x0, y0, z1), clip(x1, y0, z1), clip(x1, y1, z1), clip(x0, y1, z1)
         };
         if (!offscreen(c)) {
            boolean inside = camX > x0 && camX < x1 && camY > y0 && camY < y1 && camZ > z0 && camZ < z1;
            if (!inside && faceArgb >>> 24 != 0) {
               int f = col(faceArgb, 1.0F);
               fillFaces(c, FACES, f, f);
            }

            if (lineArgb >>> 24 != 0) {
               edges(c, col(lineArgb, 1.0F), th);
            }
         }
      }
   }

   private static void nameTags(class_310 mc) {
      long now = System.nanoTime();
      tagDt = tagLast == 0L ? 0.0F : Math.min(0.1F, (float)(now - tagLast) / 1.0E9F);
      tagLast = now;
      TAG_SEEN.clear();
      List<WorldOverlay.Tag> tags = new ArrayList<>();
      double range = Settings.rangeSq(Settings.nameTagsRange, 256);
      boolean showSelf = Settings.nameTagsSelf && (CameraState.freecam || !mc.field_1690.method_31044().method_31034());

      for (class_1657 p : mc.field_1687.method_18456()) {
         if ((p != mc.field_1724 || showSelf) && !p.method_7325() && p.method_5805()) {
            double d = p.method_5858(mc.field_1724);
            if ((p == mc.field_1724 || !(d > range)) && (p == mc.field_1724 || Settings.nameTagsThroughWalls || mc.field_1724.method_6057(p))) {
               tags.add(new WorldOverlay.Tag(d, () -> playerTag(mc, p, Math.sqrt(d))));
            }
         }
      }

      if (Settings.nameTagsDropped) {
         double ir = Math.min(range, 2304.0);

         for (class_1297 e : mc.field_1687.method_18112()) {
            if (e instanceof class_1542 it && e.method_5805()) {
               double d = e.method_5858(mc.field_1724);
               if (!(d > ir)) {
                  tags.add(new WorldOverlay.Tag(d, () -> itemTag(it, Math.sqrt(d))));
               }
            }
         }
      }

      if (Settings.nameTagsSpawners) {
         for (class_2338 pos : spawners) {
            double d = pos.method_10268(mc.field_1724.method_23317(), mc.field_1724.method_23318(), mc.field_1724.method_23321());
            if (!(d > range) && mc.field_1687.method_8321(pos) instanceof class_2636 be) {
               tags.add(new WorldOverlay.Tag(d, () -> spawnerTag(mc, pos, be, Math.sqrt(d))));
            }
         }
      }

      tags.sort(Comparator.comparingDouble(tx -> -tx.d));

      for (WorldOverlay.Tag t : tags) {
         t.draw.run();
      }

      TAG_HP.keySet().retainAll(TAG_SEEN);
      lastTagCount = tags.size();
   }

   private static float tagScale(double dist) {
      float k = (float)Math.max(0.7, Math.min(1.15, 1.2 - dist / 90.0));
      return H / 1000.0F * Settings.nameTagsScale * k;
   }

   private static float[] anchor(double x, double y, double z) {
      Vector4f v = clip(x, y, z);
      if (v.w < 0.05F) {
         return null;
      } else {
         float sx = px(v);
         float sy = py(v);
         return !(sx < -300.0F) && !(sx > W + 300.0F) && !(sy < -300.0F) && !(sy > H + 300.0F) ? new float[]{sx, sy} : null;
      }
   }

   private static String shownName(class_310 mc, class_1657 p) {
      if (Modules.NAME_PROTECT.isEnabled()) {
         if (p == mc.field_1724 && !Settings.protectName.isBlank()) {
            return Settings.protectName;
         }

         if (p != mc.field_1724 && Settings.protectOthers && !Settings.protectOthersName.isBlank()) {
            return Settings.protectOthersName;
         }
      }

      return p.method_5477().getString();
   }

   private static void playerTag(class_310 mc, class_1657 p, double dist) {
      double x = p.field_6014 + (p.method_23317() - p.field_6014) * partial;
      double y = p.field_6036 + (p.method_23318() - p.field_6036) * partial + p.method_17682() + 0.35;
      double z = p.field_5969 + (p.method_23321() - p.field_5969) * partial;
      float[] a = anchor(x, y, z);
      if (a != null) {
         TAG_SEEN.add(p.method_5667());
         float card = Settings.nameTagsCloseCard
            ? Anim.easeInOutCubic(Anim.to("nt.c." + p.method_5667(), dist < Settings.nameTagsCardDistance ? 1.0F : 0.0F, 7.0F))
            : 0.0F;
         float k = H / 1000.0F * Settings.nameTagsScale * (float)Math.max(0.55, Math.min(1.25, 7.0 / Math.max(0.5, dist)));
         float hp = p.method_6032() + p.method_6067();
         float max = Math.max(1.0F, p.method_6063());
         float[] h = TAG_HP.computeIfAbsent(p.method_5667(), u -> new float[]{hp, hp});
         h[0] += (hp - h[0]) * Math.min(1.0F, tagDt * 12.0F);
         if (h[0] >= h[1]) {
            h[1] = h[0];
         } else {
            h[1] += (h[0] - h[1]) * Math.min(1.0F, tagDt * 2.6F);
         }

         if (card < 0.999F) {
            Gfx.begin(dl, a[0], a[1], k * (1.0F - 0.08F * card));
            Gfx.alpha = 1.0F - card;
            tagPill(mc, p, dist, hp, max);
         }

         if (card > 0.001F) {
            Gfx.begin(dl, a[0], a[1], k * (0.92F + 0.08F * card));
            Gfx.alpha = card;
            tagCard(mc, p, hp, max, h);
         }

         Gfx.alpha = 1.0F;
      }
   }

   private static int healthColor(float f) {
      return f > 0.6F
         ? Gfx.lerpColor(-1649813, -11870592, (f - 0.6F) / 0.4F)
         : (f > 0.3F ? Gfx.lerpColor(-1006754, -1649813, (f - 0.3F) / 0.3F) : Gfx.lerpColor(-1030310, -1006754, Math.max(0.0F, f) / 0.3F));
   }

   private static void tagPill(class_310 mc, class_1657 p, double dist, float hp, float max) {
      String name = shownName(mc, p);
      String hs = String.format(Locale.ROOT, "%.1f", hp);
      String ping = "";
      if (Settings.nameTagsPing && mc.method_1562() != null) {
         class_640 info = mc.method_1562().method_2871(p.method_5667());
         if (info != null) {
            ping = info.method_2959() + "ms";
         }
      }

      String distText = Settings.nameTagsDistance && p != mc.field_1724 ? Math.round(dist) + "m" : "";
      float fs = 12.5F;
      float h = 20.0F;
      float pad = 8.0F;
      float gap = 6.0F;
      float nw = Gfx.textW(Fonts.semibold, fs, name);
      float hw = Settings.nameTagsHealth ? Gfx.textW(Fonts.semibold, fs, hs) : 0.0F;
      float pw = ping.isEmpty() ? 0.0F : Gfx.textW(Fonts.medium, 11.0F, ping);
      float dw = distText.isEmpty() ? 0.0F : Gfx.textW(Fonts.medium, 11.0F, distText);
      float w = pad * 2.0F + nw + (hw > 0.0F ? gap + hw : 0.0F) + (pw > 0.0F ? gap + pw : 0.0F) + (dw > 0.0F ? gap + dw : 0.0F);
      float x0 = -w / 2.0F;
      float y0 = -h;
      Glass.menu(x0, y0, w, h, HudOverlay.shape(h / 2.0F), false);
      float cx = x0 + pad;
      float cy = y0 + h / 2.0F;
      Gfx.textV(Fonts.semibold, fs, cx, cy, p == mc.field_1724 ? Theme.primary : Theme.T1, name);
      cx += nw;
      if (hw > 0.0F) {
         cx += gap;
         Gfx.textV(Fonts.semibold, fs, cx, cy, healthColor(hp / max), hs);
         cx += hw;
      }

      if (pw > 0.0F) {
         cx += gap;
         Gfx.textV(Fonts.medium, 11.0F, cx, cy, Theme.T2, ping);
         cx += pw;
      }

      if (dw > 0.0F) {
         cx += gap;
         Gfx.textV(Fonts.medium, 11.0F, cx, cy, Theme.T3, distText);
      }

      if (Settings.nameTagsItems) {
         armorRow(p, 0.0F, y0 - 4.0F);
      }
   }

   private static void armorRow(class_1657 p, float cx, float bottom) {
      class_1799[] stacks = new class_1799[]{
         p.method_6047(),
         p.method_6118(class_1304.field_6169),
         p.method_6118(class_1304.field_6174),
         p.method_6118(class_1304.field_6172),
         p.method_6118(class_1304.field_6166),
         p.method_6079()
      };
      List<class_1799> shown = new ArrayList<>();

      for (class_1799 st : stacks) {
         if (!st.method_7960()) {
            shown.add(st);
         }
      }

      if (!shown.isEmpty()) {
         float is = 15.0F;
         float gap = 4.0F;
         float w = shown.size() * is + (shown.size() - 1) * gap;
         float x = cx - w / 2.0F;
         float y = bottom - is - 4.0F;

         for (class_1799 stx : shown) {
            int tex = ItemIcons.forStack(stx);
            if (tex != 0) {
               Gfx.image(tex, x, y, is, is, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, -1);
            } else {
               Gfx.rect(x + 3.0F, y + 3.0F, is - 6.0F, is - 6.0F, 2.0F, Gfx.white(0.3F));
            }

            if (stx.method_7963()) {
               float f = 1.0F - (float)stx.method_7919() / Math.max(1, stx.method_7936());
               Gfx.rect(x + 1.0F, y + is + 1.5F, is - 2.0F, 1.8F, 0.9F, Gfx.black(0.45F));
               Gfx.rect(x + 1.0F, y + is + 1.5F, (is - 2.0F) * f, 1.8F, 0.9F, healthColor(f));
            }

            if (stx.method_7947() > 1) {
               String c = String.valueOf(stx.method_7947());
               float cw = Gfx.textW(Fonts.semibold, 9.0F, c);
               Gfx.textV(Fonts.semibold, 9.0F, x - cw - 1.0F, y + is - 3.0F, Gfx.black(0.6F), c);
               Gfx.textV(Fonts.semibold, 9.0F, x - cw - 1.6F, y + is - 3.6F, Theme.T1, c);
            }

            x += is + gap;
         }
      }
   }

   private static void tagCard(class_310 mc, class_1657 p, float hp, float max, float[] h) {
      float W0 = 184.0F;
      float H0 = 56.0F;
      float pad = 9.0F;
      float head = 38.0F;
      float x0 = -W0 / 2.0F;
      float y0 = -H0;
      float r = HudOverlay.shape(15.0F);
      int acc = Theme.primary;
      Glass.menu(x0, y0, W0, H0, r, false);
      Gfx.rectGrad(x0, y0, W0 * 0.6F, H0, r, Gfx.withAlpha(acc, 0.08F), Gfx.withAlpha(acc, 0.0F), 1.0F, 0.0F);
      drawHead(mc, p, x0 + pad, y0 + (H0 - head) / 2.0F, head, HudOverlay.shape(11.0F));
      float nx = x0 + pad + head + 10.0F;
      float right = x0 + W0 - pad;
      String hps = Math.round(hp) + "hp";
      float hw = Gfx.textW(Fonts.semibold, 12.0F, hps);
      Gfx.textV(Fonts.semibold, 12.0F, right - hw, y0 + 15.0F, healthColor(hp / max), hps);
      String name = Gfx.ellipsize(Fonts.semibold, 13.5F, shownName(mc, p), right - hw - 8.0F - nx);
      Gfx.textV(Fonts.semibold, 13.5F, nx, y0 + 15.0F, p == mc.field_1724 ? acc : Theme.T1, name);
      float bw = right - nx;
      float by = y0 + 27.0F;
      float bh = 4.5F;
      float f = Math.max(0.0F, Math.min(1.0F, h[0] / max));
      float g = Math.max(0.0F, Math.min(1.0F, h[1] / max));
      Gfx.rect(nx, by, bw, bh, bh / 2.0F, Gfx.white(0.1F));
      if (g > f + 0.002F) {
         Gfx.rect(nx, by, bw * g, bh, bh / 2.0F, Gfx.white(0.38F));
      }

      if (f > 0.005F) {
         Gfx.rectGrad(nx, by, Math.max(bh, bw * f), bh, bh / 2.0F, acc, Theme.secondary, 1.0F, 0.0F);
      }

      float is = 13.0F;
      float ix = nx;
      float iy = y0 + 36.5F;
      class_1799[] stacks = new class_1799[]{
         p.method_6047(),
         p.method_6079(),
         p.method_6118(class_1304.field_6169),
         p.method_6118(class_1304.field_6174),
         p.method_6118(class_1304.field_6172),
         p.method_6118(class_1304.field_6166)
      };

      for (class_1799 st : stacks) {
         if (!st.method_7960() && !(ix + is > right)) {
            int tex = ItemIcons.forStack(st);
            if (tex != 0) {
               Gfx.image(tex, ix, iy, is, is, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, -1);
            }

            ix += is + 4.0F;
         }
      }

      if (ix == nx) {
         Gfx.textV(Fonts.medium, 11.0F, nx, iy + is / 2.0F, Theme.T3, "No items");
      }
   }

   private static void drawHead(class_310 mc, class_1657 p, float x, float y, float s, float r) {
      int tex = skinTexture(mc, p);
      if (tex != 0) {
         Gfx.image(tex, x, y, s, s, 0.125F, 0.125F, 0.25F, 0.25F, r, -1);
         Gfx.image(tex, x, y, s, s, 0.625F, 0.125F, 0.75F, 0.25F, r, -1);
      } else {
         Gfx.rect(x, y, s, s, r, Gfx.withAlpha(Theme.primary, 0.35F));
         String n = shownName(mc, p);
         Gfx.textCentered(Fonts.semibold, 16.0F, x + s / 2.0F, y + s / 2.0F, Theme.T1, n.isEmpty() ? "?" : n.substring(0, 1).toUpperCase(Locale.ROOT));
      }
   }

   private static int skinTexture(class_310 mc, class_1657 p) {
      if (p instanceof class_742 acp) {
         try {
            class_2960 id = acp.method_52814().comp_1626().comp_3627();
            class_1044 t = mc.method_1531().method_4619(id);
            if (t != null && t.method_68004() instanceof class_10868 gl && !gl.isClosed()) {
               int glId = gl.method_68427();
               if (NEAREST_SKINS.add(glId)) {
                  int prev = GL11.glGetInteger(32873);
                  GL11.glBindTexture(3553, glId);
                  GL11.glTexParameteri(3553, 10241, 9728);
                  GL11.glTexParameteri(3553, 10240, 9728);
                  GL11.glBindTexture(3553, prev);
               }

               return glId;
            }
         } catch (Exception var8) {
         }

         return 0;
      } else {
         return 0;
      }
   }

   private static void itemIcon(class_1799 st, float x, float y, float s) {
      int tex = ItemIcons.forStack(st);
      if (tex != 0) {
         Gfx.image(tex, x, y, s, s, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, -1);
      } else {
         Gfx.rect(x, y, s, s, 4.0F, Theme.PILL);
         String n = st.method_7964().getString();
         Gfx.textCentered(Fonts.bold, 10.0F, x + s / 2.0F, y + s / 2.0F, Theme.T1, n.isEmpty() ? "?" : n.substring(0, 1));
      }

      if (st.method_7947() > 1) {
         String c = String.valueOf(st.method_7947());
         Gfx.textRight(Fonts.bold, 9.5F, x + s + 1.0F, y + s - 2.0F, -16777216, c);
         Gfx.textRight(Fonts.bold, 9.5F, x + s, y + s - 3.0F, -1, c);
      }

      if (st.method_7963()) {
         float pct = 1.0F - (float)st.method_7919() / Math.max(1, st.method_7936());
         int col = pct > 0.5F ? Gfx.lerpColor(-11713, -11870592, (pct - 0.5F) * 2.0F) : Gfx.lerpColor(-1030310, -11713, pct * 2.0F);
         Gfx.rect(x + 1.0F, y + s + 1.0F, s - 2.0F, 2.2F, 1.1F, Gfx.black(0.6F));
         Gfx.rect(x + 1.0F, y + s + 1.0F, Math.max(2.0F, (s - 2.0F) * pct), 2.2F, 1.1F, col);
      }
   }

   private static void smallTag(float[] a, double dist, class_1799 icon, int iconTex, String text, int color) {
      Gfx.begin(dl, a[0], a[1], tagScale(dist) * 0.85F);
      float fs = 11.5F;
      float h = 19.0F;
      float pad = 7.0F;
      float is = 13.0F;
      boolean hasIcon = icon != null || iconTex != 0;
      float w = pad * 2.0F + (hasIcon ? is + 5.0F : 0.0F) + Gfx.textW(Fonts.semibold, fs, text);
      float x0 = -w / 2.0F;
      float y0 = -h;
      float r = HudOverlay.shape(7.0F);
      Gfx.rect(x0, y0, w, h, r, Theme.PILL);
      float cx = x0 + pad;
      if (icon != null) {
         int tex = ItemIcons.forStack(icon);
         if (tex != 0) {
            Gfx.image(tex, cx, y0 + (h - is) / 2.0F, is, is, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, -1);
         }
      } else if (iconTex != 0) {
         Gfx.image(iconTex, cx, y0 + (h - is) / 2.0F, is, is, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, -1);
      }

      if (hasIcon) {
         cx += is + 5.0F;
      }

      Gfx.textV(Fonts.semibold, fs, cx, y0 + h / 2.0F, color, text);
      Gfx.alpha = 1.0F;
   }

   private static void itemTag(class_1542 it, double dist) {
      double x = it.field_6014 + (it.method_23317() - it.field_6014) * partial;
      double y = it.field_6036 + (it.method_23318() - it.field_6036) * partial + 0.75;
      double z = it.field_5969 + (it.method_23321() - it.field_5969) * partial;
      float[] a = anchor(x, y, z);
      if (a != null) {
         class_1799 st = it.method_6983();
         String t = st.method_7964().getString() + (st.method_7947() > 1 ? " x" + st.method_7947() : "");
         smallTag(a, dist, st, 0, t, Theme.T1);
      }
   }

   private static void spawnerTag(class_310 mc, class_2338 pos, class_2636 be, double dist) {
      float[] a = anchor(pos.method_10263() + 0.5, pos.method_10264() + 1.35, pos.method_10260() + 0.5);
      if (a != null) {
         class_1297 shown = be.method_11390().method_8283(mc.field_1687, pos);
         String t = shown != null ? shown.method_5864().method_5897().getString() + " Spawner" : "Empty Spawner";
         int tex = shown != null ? ItemIcons.forEntity(shown.method_5864()) : 0;
         smallTag(a, dist, null, tex, t, -30080);
      }
   }

   public static void tick(class_310 mc) {
      if (mc.field_1687 != null && mc.field_1724 != null && Modules.NAME_TAGS.isEnabled() && Settings.nameTagsSpawners) {
         if (spawnerTicks++ % 20 == 0) {
            spawners.clear();
            int cx = mc.field_1724.method_31477() >> 4;
            int cz = mc.field_1724.method_31479() >> 4;
            int r = Math.min(8, mc.field_1690.method_38521());

            for (int x = cx - r; x <= cx + r; x++) {
               for (int z = cz - r; z <= cz + r; z++) {
                  class_2818 chunk = mc.field_1687.method_2935().method_12126(x, z, false);
                  if (chunk != null) {
                     for (Entry<class_2338, class_2586> e : chunk.method_12214().entrySet()) {
                        if (e.getValue() instanceof class_2636) {
                           spawners.add(e.getKey());
                        }
                     }
                  }
               }
            }
         }
      } else {
         spawners.clear();
      }
   }

   private WorldOverlay() {
   }

   private record Tag(double d, Runnable draw) {
   }
}
