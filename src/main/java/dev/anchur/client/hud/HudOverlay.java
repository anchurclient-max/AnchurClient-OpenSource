package dev.anchur.client.hud;

import com.mojang.authlib.GameProfile;
import dev.anchur.client.AnchurClient;
import dev.anchur.client.config.ConfigManager;
import dev.anchur.client.config.Settings;
import dev.anchur.client.module.ChatMacros;
import dev.anchur.client.module.Module;
import dev.anchur.client.module.Modules;
import dev.anchur.client.module.Setting;
import dev.anchur.client.ui.Anim;
import dev.anchur.client.ui.ClickGui;
import dev.anchur.client.ui.Fonts;
import dev.anchur.client.ui.Gfx;
import dev.anchur.client.ui.Glass;
import dev.anchur.client.ui.Theme;
import dev.anchur.client.ui.AnchurScreen;
import imgui.ImDrawList;
import imgui.ImGui;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.time.LocalTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_408;
import net.minecraft.class_640;
import net.minecraft.class_642;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFW;

public final class HudOverlay {
   private static final int GOLD = -2842601;
   private static final String MC_VER = "1.21.11";
   private static final String MOD_VER = "v1.8.0";
   public static final HudOverlay.Element NAME = new HudOverlay.Element(
      "name", "Client name", Modules.HUD, () -> Modules.HUD.isEnabled(), HudOverlay::namePill, (sw, sh, w, h, m) -> chain(byId("name"), sh, m)
   );
   public static final HudOverlay.Element USER = pillElement(
      "user", "Name", Modules.HUD, () -> Modules.HUD.isEnabled() && Settings.hudUser, "\ue19f", mc -> new String[]{playerName(mc), ""}
   );
   public static final HudOverlay.Element TIME = pillElement("time", "Time", Modules.HUD, () -> Modules.HUD.isEnabled() && Settings.hudTime, "\ue087", mc -> {
      String t = timeText();
      int sp = t.indexOf(32);
      return sp < 0 ? new String[]{t, ""} : new String[]{t.substring(0, sp), t.substring(sp + 1)};
   });
   public static final HudOverlay.Element PING = pillElement(
      "ping", "Ping", Modules.HUD, () -> Modules.HUD.isEnabled() && Settings.hudPing, "\ue1ae", mc -> new String[]{String.valueOf(Stats.ping(mc)), "ms"}
   );
   public static final HudOverlay.Element FPS = pillElement(
      "fps", "FPS", Modules.HUD, () -> Modules.HUD.isEnabled() && Settings.hudFps, "\ue1bf", mc -> new String[]{fpsText(), "fps"}
   );
   public static final HudOverlay.Element XYZ = pillElement("xyz", "XYZ", Modules.HUD, () -> Modules.HUD.isEnabled() && Settings.hudXyz, "\ue111", mc -> {
      class_243 p = mc.field_1724.method_73189();
      return new String[]{String.format(Locale.ROOT, "%.1f %.1f %.1f", p.field_1352, p.field_1351, p.field_1350), "xyz"};
   });
   public static final HudOverlay.Element BPS = pillElement(
      "bps",
      "Speed",
      Modules.HUD,
      () -> Modules.HUD.isEnabled() && Settings.hudBps,
      "\ue1b0",
      mc -> new String[]{String.format(Locale.ROOT, "%.1f", Stats.bps()), "b/s"}
   );
   public static final HudOverlay.Element SERVER = pillElement(
      "server", "Server", Modules.HUD, () -> Modules.HUD.isEnabled() && Settings.hudServer, "\ue0e8", mc -> {
         class_642 sd = mc.method_1558();
         String ip = sd != null && sd.field_3761 != null && !sd.field_3761.isBlank() ? sd.field_3761 : (mc.method_1542() ? "Singleplayer" : "Server");
         if (byId("server").link != null) {
            return new String[]{ip, ""};
         } else {
            int n = realPlayerCount(mc);
            return new String[]{ip, n + " online"};
         }
      }
   );
   public static final HudOverlay.Element BIOME = pillElement(
      "biome", "Biome", Modules.HUD, () -> Modules.HUD.isEnabled() && Settings.hudBiome, "\ue2de", mc -> new String[]{biomeName(mc), ""}
   );
   public static final HudOverlay.Element MODULES = new HudOverlay.Element(
      "modules", "Module List", Modules.MODULE_LIST, () -> Modules.MODULE_LIST.isEnabled(), HudOverlay::moduleList, (sw, sh, w, h, m) -> {
         HudOverlay.Element r = HudOverlay.MINIMAP;
         float y = r.rw > 0.0F && r.ax < 0.0F ? r.ry + r.rh + m : m;
         return new float[]{sw - m - w, y};
      }
   );
   public static final HudOverlay.Element KEYS = new HudOverlay.Element(
      "keys",
      "Keystrokes",
      Modules.KEYSTROKES,
      () -> Modules.KEYSTROKES.isEnabled(),
      HudOverlay::keystrokes,
      (sw, sh, w, h, m) -> new float[]{m, sh / 2.0F - h / 2.0F}
   );
   public static final HudOverlay.Element ARMOR = new HudOverlay.Element(
      "armor", "Armor Status", Modules.ARMOR_STATUS, () -> Modules.ARMOR_STATUS.isEnabled(), HudOverlay::armor, (sw, sh, w, h, m) -> {
         float gui = class_310.method_1551().method_22683().method_4495();
         return new float[]{sw / 2.0F - w / 2.0F, sh - gui * 58.0F - h};
      }
   );
   public static final HudOverlay.Element SPOTIFY = new HudOverlay.Element(
      "spotify", "Spotify HUD", Modules.SPOTIFY, () -> Modules.SPOTIFY.isEnabled(), SpotifyHud::draw, (sw, sh, w, h, m) -> new float[]{sw - m - w, sh - m - h}
   );
   public static final HudOverlay.Element MINIMAP = new HudOverlay.Element(
      "minimap", "Radar", Modules.MINIMAP, () -> Modules.MINIMAP.isEnabled(), Minimap::draw, (sw, sh, w, h, m) -> new float[]{sw - m - w, m}
   );
   public static final HudOverlay.Element TOTEMS = new HudOverlay.Element(
      "totems",
      "Totem Counter",
      Modules.TOTEMS,
      () -> Modules.TOTEMS.isEnabled() && (!Settings.totemHideZero || HudOverlay.ghosts || totemCount(class_310.method_1551()) > 0),
      HudOverlay::totems,
      (sw, sh, w, h, m) -> {
         float gui = class_310.method_1551().method_22683().method_4495();
         return new float[]{sw / 2.0F + gui * 97.0F, sh - gui * 2.0F - h};
      }
   );
   public static final HudOverlay.Element NOTIFY = new HudOverlay.Element(
      "notifications",
      "Notifications",
      Modules.NOTIFICATIONS,
      () -> Modules.NOTIFICATIONS.isEnabled() && HudOverlay.ghosts,
      Notifications::placeholder,
      Notifications::defaultSpot
   );
   public static final HudOverlay.Element BINDS = new HudOverlay.Element(
      "keybinds", "Keybinds", Modules.KEYBINDS, () -> Modules.KEYBINDS.isEnabled(), HudOverlay::keybinds, (sw, sh, w, h, m) -> {
         HudOverlay.Element k = KEYS;
         return k.rw > 0.0F && k.ax < 0.0F ? new float[]{m, Math.min(sh - m - h, k.ry + k.rh + m)} : new float[]{m, sh / 2.0F - h / 2.0F};
      }
   );
   public static final HudOverlay.Element REGION = new HudOverlay.Element(
      "regionmap",
      "Region Map",
      Modules.REGION_MAP,
      () -> Modules.REGION_MAP.isEnabled(),
      HudExtras::regionMap,
      (sw, sh, w, h, m) -> new float[]{m, sh * 0.16F}
   );
   public static final HudOverlay.Element STAFF = new HudOverlay.Element(
      "stafflist",
      "Staff List",
      Modules.STAFF_LIST,
      () -> Modules.STAFF_LIST.isEnabled() && (Settings.staffShowEmpty || HudOverlay.ghosts || HudExtras.staffCount() > 0),
      HudExtras::staffList,
      (sw, sh, w, h, m) -> new float[]{sw - m - w, sh / 2.0F - h / 2.0F}
   );
   public static final HudOverlay.Element INVENTORY = new HudOverlay.Element(
      "inventory",
      "Inventory HUD",
      Modules.INVENTORY_HUD,
      () -> Modules.INVENTORY_HUD.isEnabled() && (!Settings.invHideEmpty || HudOverlay.ghosts || !HudExtras.inventoryEmpty(class_310.method_1551())),
      HudExtras::inventory,
      (sw, sh, w, h, m) -> new float[]{sw / 2.0F - w / 2.0F, m}
   );
   public static final HudOverlay.Element TARGET = new HudOverlay.Element(
      "target",
      "Target HUD",
      Modules.TARGET_HUD,
      () -> Modules.TARGET_HUD.isEnabled() && (HudExtras.hasTarget() || HudOverlay.ghosts),
      HudExtras::targetHud,
      (sw, sh, w, h, m) -> new float[]{sw / 2.0F - w / 2.0F, sh / 2.0F + sh * 0.06F}
   );
   private static final HudOverlay.Element[][] ROWS = new HudOverlay.Element[][]{{NAME, USER, SERVER, PING, FPS, TIME}, {XYZ, BPS}, {BIOME}};
   public static final List<HudOverlay.Element> ELEMENTS = List.of(
      NAME, USER, SERVER, PING, FPS, TIME, XYZ, BPS, BIOME, MINIMAP, MODULES, KEYS, BINDS, ARMOR, TOTEMS, SPOTIFY, REGION, STAFF, INVENTORY, TARGET, NOTIFY
   );
   private static final ArrayDeque<Long> LEFT_CLICKS;
   private static final ArrayDeque<Long> RIGHT_CLICKS;
   private static boolean lastL;
   private static boolean lastR;
   private static float time;
   private static float dt;
   private static HudOverlay.Element drag;
   private static HudOverlay.Element hover;
   private static float grabX;
   private static float grabY;
   private static float dragL;
   private static float dragT;
   private static float snapX;
   private static float snapY;
   private static float dirtyAt;
   private static float smoothFps;
   static boolean ghosts;
   private static boolean noBg;
   static float bgAlpha;
   private static HudOverlay.Element joinTo;
   private static Object sessionConn;
   private static long sessionStart;
   static boolean exactRadius;
   private static float fpsAt;
   private static int fpsShown;
   public static final String[] STYLES;
   public static final String[] SHAPES;
   private static final float PH = 30.0F;
   private static final float PAD = 11.0F;
   private static final float GAP = 5.0F;
   private static final float FS = 14.0F;
   private static final float VAL_FS = 13.0F;
   private static final float UNIT_FS = 11.5F;
   private static String modVersion;
   private static final Pattern PLAYER_NAME;
   private static int logoTex;
   private static int logoTintTex;
   private static final Map<String, String> KEY_NAMES;
   private static final class_1304[] SLOTS;
   private static final String[] SLOT_NAMES;

   private static String barLink(String id) {
      return switch (id) {
         case "fps" -> "name";
         case "ping" -> "fps";
         case "server" -> "ping";
         default -> null;
      };
   }

   public static void resetLayout() {
      for (HudOverlay.Element e : ELEMENTS) {
         e.reset();
      }

      ConfigManager.save();
   }

   private static HudOverlay.Element pillElement(String id, String name, Module module, BooleanSupplier shown, String icon, HudOverlay.Pill pill) {
      HudOverlay.Element[] self = new HudOverlay.Element[1];
      self[0] = new HudOverlay.Element(id, name, module, shown, (mc, e, edit) -> {
         String[] t = pill.text(mc);
         e.w = section(e, 0.0F, 0.0F, Settings.hudIcons ? icon : null, t[0], t[1]);
         e.h = 30.0F;
      }, (sw, sh, w, h, m) -> chain(self[0], sh, m));
      self[0].pill = true;
      return self[0];
   }

   static HudOverlay.Element byId(String id) {
      if (id == null) {
         return null;
      } else {
         for (HudOverlay.Element e : ELEMENTS) {
            if (e.id.equals(id)) {
               return e;
            }
         }

         return null;
      }
   }

   private static HudOverlay.Element leader(HudOverlay.Element e) {
      if (e.link == null) {
         return null;
      } else {
         HudOverlay.Element p = byId(e.link);

         for (int guard = 0; p != null && guard++ < 40; p = byId(p.link)) {
            if (p.rw > 0.0F && (p.shown.getAsBoolean() || p.link != null)) {
               return p;
            }
         }

         return null;
      }
   }

   private static HudOverlay.Element follower(HudOverlay.Element e) {
      for (HudOverlay.Element o : ELEMENTS) {
         if (e.id.equals(o.link)) {
            return o;
         }
      }

      return null;
   }

   private static HudOverlay.Element headOf(HudOverlay.Element e) {
      HudOverlay.Element h = e;
      int guard = 0;

      for (HudOverlay.Element l = leader(e); l != null && guard++ < 40; l = leader(l)) {
         h = l;
      }

      return h;
   }

   private static HudOverlay.Element rootOf(HudOverlay.Element e) {
      HudOverlay.Element r = e;
      int guard = 0;

      for (HudOverlay.Element p = byId(e.link); p != null && guard++ < 40; p = byId(p.link)) {
         r = p;
      }

      return r;
   }

   private static HudOverlay.Element tailOf(HudOverlay.Element e) {
      HudOverlay.Element t = e;
      int guard = 0;

      for (HudOverlay.Element f = follower(e); f != null && guard++ < 40; f = follower(f)) {
         t = f;
      }

      return t;
   }

   private static boolean hasShownFollower(HudOverlay.Element e) {
      int guard = 0;

      for (HudOverlay.Element f = follower(e); f != null && guard++ < 40; f = follower(f)) {
         if (f.shown.getAsBoolean() || f.rw > 0.0F) {
            return true;
         }
      }

      return false;
   }

   private static boolean behind(HudOverlay.Element o, HudOverlay.Element e) {
      int guard = 0;

      for (HudOverlay.Element c = o; c != null && guard++ < 40; c = byId(c.link)) {
         if (c == e) {
            return true;
         }
      }

      return false;
   }

   private static float barWidth(HudOverlay.Element head) {
      float w = head.w;
      int guard = 0;

      for (HudOverlay.Element f = follower(head); f != null && guard++ < 40; f = follower(f)) {
         w += f.w * Anim.clamp01(Anim.get("hud.v." + f.id, 0.0F));
      }

      return w;
   }

   private static List<HudOverlay.Element> drawOrder() {
      List<HudOverlay.Element> out = new ArrayList<>(ELEMENTS.size());
      Set<HudOverlay.Element> done = new HashSet<>();

      for (HudOverlay.Element e : ELEMENTS) {
         if (e.link != null && (!e.pill || byId(e.link) == null || !byId(e.link).pill)) {
            e.link = null;
         }

         if (e.link == null) {
            out.add(e);
            done.add(e);
         }
      }

      boolean progress = true;

      while (progress) {
         progress = false;

         for (HudOverlay.Element e : ELEMENTS) {
            if (!done.contains(e) && done.contains(byId(e.link))) {
               out.add(e);
               done.add(e);
               progress = true;
            }
         }
      }

      for (HudOverlay.Element ex : ELEMENTS) {
         if (!done.contains(ex)) {
            ex.link = null;
            out.add(ex);
         }
      }

      return out;
   }

   private static float[] chain(HudOverlay.Element e, float sh, float m) {
      float gap = 5.0F * (sh / 1000.0F * Settings.hudScale);
      float y = m;

      for (HudOverlay.Element[] row : ROWS) {
         float x = m;
         float rowH = 0.0F;
         boolean any = false;

         for (HudOverlay.Element o : row) {
            if (o == e) {
               return new float[]{x, y};
            }

            if (inChain(o)) {
               any = true;
               float bar = o.rw;
               int guard = 0;

               for (HudOverlay.Element f = follower(o); f != null && guard++ < 40; f = follower(f)) {
                  if (f.rw > 0.0F) {
                     bar += f.rw;
                  }
               }

               x += bar + gap;
               rowH = Math.max(rowH, o.rh);
            }
         }

         if (any) {
            y += rowH + gap;
         }
      }

      return new float[]{m, m};
   }

   private static boolean inChain(HudOverlay.Element o) {
      return o.ax < 0.0F && o.link == null && o.rw > 0.0F && o.shown.getAsBoolean();
   }

   public static boolean isDragging() {
      return drag != null;
   }

   public static boolean hovering() {
      return hover != null || drag != null;
   }

   public static void draw(ImDrawList list, float frameDt) {
      Gfx.glow = Settings.hudGlow ? Theme.primary : 0;

      try {
         drawHud(list, frameDt);
      } finally {
         Gfx.glow = 0;
      }
   }

   private static void drawHud(ImDrawList list, float frameDt) {
      dt = frameDt;
      time = time + dt;
      class_310 mc = class_310.method_1551();
      SpotifyHud.tick();
      Object conn = mc.method_1562();
      if (conn != sessionConn) {
         sessionConn = conn;
         sessionStart = System.currentTimeMillis();
      }

      if (mc.field_1724 != null && mc.field_1687 != null && !mc.field_1690.field_1842) {
         boolean chat = mc.field_1755 instanceof class_408;
         boolean menu = mc.field_1755 instanceof AnchurScreen;
         if (mc.field_1755 != null && !chat && !menu) {
            drag = null;
         }

         float sw = ImGui.getIO().getDisplaySizeX();
         float sh = ImGui.getIO().getDisplaySizeY();
         if (!(sw <= 0.0F) && !(sh <= 0.0F)) {
            Anim.dt = dt;
            trackClicks(mc);
            boolean editable = chat || menu;
            ghosts = editable;
            float handleA = Anim.to("hud.handles", editable ? 1.0F : 0.0F, 12.0F);
            float base = sh / 1000.0F * Settings.hudScale;
            float margin = 8.0F * base;
            float mx = ImGui.getIO().getMousePosX();
            float my = ImGui.getIO().getMousePosY();
            boolean free = editable && !ClickGui.blocksMouse(mx, my);
            hover = null;
            if (free && drag == null) {
               for (int i = ELEMENTS.size() - 1; i >= 0; i--) {
                  HudOverlay.Element e = ELEMENTS.get(i);
                  if (!(e.rw <= 0.0F) && mx >= e.rx - 4.0F && mx <= e.rx + e.rw + 4.0F && my >= e.ry - 4.0F && my <= e.ry + e.rh + 4.0F) {
                     hover = e;
                     break;
                  }
               }
            }

            if (free && drag == null && ImGui.isMouseClicked(0) && SpotifyHud.click(mx, my)) {
               hover = null;
            } else if (hover != null && ImGui.isMouseClicked(0)) {
               HudOverlay.Element h = headOf(hover);
               boolean pull = ImGui.getIO().getKeyShift() && hover != h;
               if (pull) {
                  unjoin(hover, sw, sh);
                  drag = hover;
               } else {
                  if (h.link != null) {
                     unjoin(h, sw, sh);
                  }

                  drag = h;
               }

               grabX = mx - drag.rx;
               grabY = my - drag.ry;
            } else if (hover != null && drag == null && ImGui.isMouseClicked(1) && hover.link != null) {
               unjoin(hover, sw, sh);
               ConfigManager.save();
            }

            if (hover != null && drag == null) {
               float wheel = ImGui.getIO().getMouseWheel();
               if (wheel != 0.0F) {
                  HudOverlay.Element target = rootOf(hover);
                  target.scale = Math.round(Math.max(0.5F, Math.min(2.0F, target.scale + wheel * 0.05F)) * 100.0F) / 100.0F;
                  dirtyAt = time;
               }
            }

            snapX = Float.NaN;
            snapY = Float.NaN;
            if (drag != null) {
               if (editable && ImGui.isMouseDown(0)) {
                  float wpx = drag.pill && hasShownFollower(drag) ? barWidth(drag) * base * drag.scale : drag.rw;
                  float hpx = drag.rh;
                  float L = mx - grabX;
                  float T = my - grabY;
                  L = snapH(drag, L, wpx, sw, margin);
                  T = snapV(drag, T, hpx, sh, margin);
                  joinTo = null;
                  if (drag.pill) {
                     for (HudOverlay.Element o : ELEMENTS) {
                        if (o != drag && o.pill && !(o.rw <= 0.0F) && !behind(o, drag) && !hasShownFollower(o)) {
                           float ox = o.rx + o.rw;
                           if (Math.abs(L - ox) < 16.0F && Math.abs(T - o.ry) < 12.0F) {
                              joinTo = o;
                              L = ox;
                              T = o.ry;
                              break;
                           }
                        }
                     }
                  }

                  L = Math.max(0.0F, Math.min(sw - wpx, L));
                  T = Math.max(0.0F, Math.min(sh - hpx, T));
                  dragL = L;
                  dragT = T;
                  setAnchor(drag, L, T, wpx, hpx, sw, sh);
               } else {
                  if (editable && joinTo != null && joinTo != drag) {
                     drag.link = tailOf(joinTo).id;
                  }

                  drag = null;
                  joinTo = null;
                  ConfigManager.save();
               }
            }

            if (dirtyAt >= 0.0F && time - dirtyAt > 0.6F) {
               dirtyAt = -1.0F;
               ConfigManager.save();
            }

            smoothFps = smoothFps + (mc.method_47599() - smoothFps) * Math.min(1.0F, dt * 4.0F);

            for (HudOverlay.Element e : drawOrder()) {
               boolean on = e.shown.getAsBoolean();
               float vis = Anim.clamp01(Anim.spring("hud.v." + e.id, on ? 1.0F : 0.0F, 15.0F));
               if (vis < 0.01F) {
                  e.rw = 0.0F;
                  e.px = Float.NaN;
               } else {
                  HudOverlay.Element lead = drag == e ? null : leader(e);
                  HudOverlay.Element root = drag == e ? e : rootOf(e);
                  float sc = base * root.scale;
                  boolean barFront = lead == null && e.pill && hasShownFollower(e);
                  if (lead != null) {
                     e.px = lead.rx + lead.rw;
                     e.py = lead.ry;
                  } else {
                     float wpx = (barFront ? barWidth(e) : e.w) * sc;
                     float hpx = e.h * sc;
                     float tl;
                     float tt;
                     if (drag == e) {
                        tl = dragL;
                        tt = dragT;
                     } else {
                        float[] p = position(root, sw, sh, wpx, hpx, margin);
                        tl = p[0];
                        tt = p[1];
                     }

                     if (Float.isNaN(e.px)) {
                        e.px = tl;
                        e.py = tt;
                     }

                     float k = Settings.animations ? 1.0F - (float)Math.exp(-dt * (drag == e ? 30.0F : 16.0F)) : 1.0F;
                     e.px = e.px + (tl - e.px) * k;
                     e.py = e.py + (tt - e.py) * k;
                  }

                  bgAlpha = e.module != null ? e.module.opacity : 1.0F;
                  float opacity = lead != null ? vis * vis : vis;
                  boolean joined = e.pill && (lead != null || barFront);
                  float dx = Math.round(e.px);
                  float dy = Math.round(e.py);
                  if (barFront) {
                     Gfx.begin(list, dx, dy, sc);
                     Gfx.alpha = opacity;
                     panel(e, 0.0F, 0.0F, barWidth(e), 30.0F, 15.0F);
                  }

                  float grow = joined ? 1.0F : 0.8F + 0.2F * vis;
                  Gfx.begin(list, dx + e.w * sc * (1.0F - grow) / 2.0F, dy + e.h * sc * (1.0F - grow) / 2.0F, sc * grow);
                  Gfx.alpha = opacity;
                  noBg = joined;
                  boolean cut = lead != null && vis < 0.995F;
                  if (cut) {
                     Gfx.pushClip(0.0F, -2.0F, e.w * vis, 34.0F);
                  }

                  e.drawer.draw(mc, e, editable);
                  if (cut) {
                     Gfx.popClip();
                  }

                  noBg = false;
                  if (lead != null) {
                     Gfx.rect(-0.5F, 8.4F, 1.0F, 13.2F, 0.5F, Gfx.withAlpha(Theme.T3, 0.55F));
                  }

                  e.rx = dx;
                  e.ry = dy;
                  e.rw = Math.max(0.01F, e.w * sc * (lead != null ? vis : 1.0F));
                  e.rh = e.h * sc;
                  if (handleA > 0.01F) {
                     handles(list, e, handleA);
                  }
               }
            }

            Notifications.draw(list, sw, sh, dt);
            if (drag != null) {
               Gfx.begin(list, 0.0F, 0.0F, 1.0F);
               int gc = Gfx.withAlpha(Theme.primary, 0.75F);
               if (!Float.isNaN(snapX)) {
                  Gfx.line(snapX, 0.0F, snapX, sh, gc, 1.0F);
               }

               if (!Float.isNaN(snapY)) {
                  Gfx.line(0.0F, snapY, sw, snapY, gc, 1.0F);
               }

               if (joinTo != null) {
                  float jx = joinTo.rx + joinTo.rw;
                  Gfx.rect(jx - 1.5F, joinTo.ry - 3.0F, 3.0F, joinTo.rh + 6.0F, 1.5F, Theme.primary);
                  String t = "Join";
                  float tw = Gfx.textW(Fonts.semibold, 11.0F, t) + 14.0F;
                  Gfx.rect(jx - tw / 2.0F, joinTo.ry - 24.0F, tw, 18.0F, 9.0F, Theme.PANEL);
                  Gfx.textCentered(Fonts.semibold, 11.0F, jx, joinTo.ry - 15.0F, Theme.primary, t);
               }
            }
         }
      } else {
         drag = null;
         joinTo = null;
      }
   }

   private static void unjoin(HudOverlay.Element e, float sw, float sh) {
      e.link = null;
      setAnchor(e, e.rx, e.ry, Math.max(1.0F, e.rw), Math.max(1.0F, e.rh), sw, sh);
   }

   static float[] position(HudOverlay.Element e, float sw, float sh, float wpx, float hpx, float m) {
      float L;
      float T;
      if (!(e.ax < 0.0F) && !(e.ay < 0.0F)) {
         L = e.ax > 0.5F ? e.ax * sw - wpx : e.ax * sw;
         T = e.ay > 0.5F ? e.ay * sh - hpx : e.ay * sh;
      } else {
         float[] p = e.placer.place(sw, sh, wpx, hpx, m);
         L = p[0];
         T = p[1];
      }

      L = Math.max(0.0F, Math.min(sw - wpx, L));
      T = Math.max(0.0F, Math.min(sh - hpx, T));
      return new float[]{L, T};
   }

   private static void setAnchor(HudOverlay.Element e, float L, float T, float wpx, float hpx, float sw, float sh) {
      e.ax = L + wpx / 2.0F > sw / 2.0F ? (L + wpx) / sw : L / sw;
      e.ay = T + hpx / 2.0F > sh / 2.0F ? (T + hpx) / sh : T / sh;
   }

   private static boolean rightSide(HudOverlay.Element e) {
      float sw = ImGui.getIO().getDisplaySizeX();
      return e.rw > 0.0F ? e.rx + e.rw / 2.0F > sw / 2.0F : e == MODULES;
   }

   private static float snapH(HudOverlay.Element e, float L, float w, float sw, float m) {
      float th = 7.0F;
      float best = Float.MAX_VALUE;
      float out = L;
      float[][] cands = new float[][]{{m, m}, {sw - m - w, sw - m}, {sw / 2.0F - w / 2.0F, sw / 2.0F}};

      for (float[] c : cands) {
         float d = Math.abs(L - c[0]);
         if (d < th && d < best) {
            best = d;
            out = c[0];
            snapX = c[1];
         }
      }

      for (HudOverlay.Element o : ELEMENTS) {
         if (o != e && !(o.rw <= 0.0F) && !behind(o, e)) {
            float[][] oc = new float[][]{{o.rx, o.rx}, {o.rx + o.rw - w, o.rx + o.rw}};

            for (float[] cx : oc) {
               float d = Math.abs(L - cx[0]);
               if (d < th && d < best) {
                  best = d;
                  out = cx[0];
                  snapX = cx[1];
               }
            }
         }
      }

      return out;
   }

   private static float snapV(HudOverlay.Element e, float T, float h, float sh, float m) {
      float th = 7.0F;
      float best = Float.MAX_VALUE;
      float out = T;
      float[][] cands = new float[][]{{m, m}, {sh - m - h, sh - m}, {sh / 2.0F - h / 2.0F, sh / 2.0F}};

      for (float[] c : cands) {
         float d = Math.abs(T - c[0]);
         if (d < th && d < best) {
            best = d;
            out = c[0];
            snapY = c[1];
         }
      }

      float gap = m * 0.5F;

      for (HudOverlay.Element o : ELEMENTS) {
         if (o != e && !(o.rw <= 0.0F) && !behind(o, e)) {
            float[][] oc = new float[][]{{o.ry, o.ry}, {o.ry + o.rh + gap, o.ry + o.rh + gap / 2.0F}, {o.ry - gap - h, o.ry - gap / 2.0F}};

            for (float[] cx : oc) {
               float d = Math.abs(T - cx[0]);
               if (d < th && d < best) {
                  best = d;
                  out = cx[0];
                  snapY = cx[1];
               }
            }
         }
      }

      return out;
   }

   private static void handles(ImDrawList list, HudOverlay.Element e, float a) {
      float hv = Anim.to("hud.h." + e.id, hover != e && drag != e ? 0.0F : 1.0F, 16.0F);
      if (!(hv < 0.01F)) {
         Gfx.begin(list, 0.0F, 0.0F, 1.0F);
         float pad = 4.0F;
         float x = e.rx - pad;
         float y = e.ry - pad;
         float w = e.rw + pad * 2.0F;
         float h = e.rh + pad * 2.0F;
         Gfx.stroke(x, y, w, h, 8.0F, Gfx.withAlpha(Theme.primary, 0.8F * hv * a), 1.2F);
         String label = e.link != null
            ? e.name + "   ·   right click or Shift-drag to split off"
            : (e.pill && drag == e ? e.name + "   ·   drop on the end of a pill to join" : e.name + "   " + Math.round(rootOf(e).scale * 100.0F) + "%");
         float fs = 12.0F;
         float lw = Gfx.textW(Fonts.semibold, fs, label) + 18.0F;
         float lh = 22.0F;
         float ly = y - lh - 6.0F;
         if (ly < 2.0F) {
            ly = y + h + 6.0F;
         }

         float lx = Math.max(2.0F, Math.min(ImGui.getIO().getDisplaySizeX() - lw - 2.0F, x));
         Gfx.alpha = hv * a;
         Gfx.rect(lx, ly, lw, lh, lh / 2.0F, Theme.PANEL);
         Gfx.textV(Fonts.semibold, fs, lx + 9.0F, ly + lh / 2.0F, Theme.T1, label);
         Gfx.alpha = 1.0F;
      }
   }

   public static int accent(HudOverlay.Element e) {
      return Theme.primary;
   }

   static void panel(HudOverlay.Element e, float x, float y, float w, float h, float r) {
      if (e.background && !noBg) {
         r = exactRadius ? r : (Settings.hudPillShape == 3 ? Math.min(w, h) / 2.0F : shape(r));
         r = Math.min(r, Settings.hudRoundness);
         float sa = Gfx.alpha;
         Gfx.alpha = sa * bgAlpha;
         int acc = Theme.primary;
         switch (Settings.hudStyle) {
            case 1:
               Gfx.shadow(x, y + 1.0F, w, h, r, 10.0F, 0.18F * Math.min(1.0F, (Theme.PILL >>> 24 & 0xFF) / 200.0F));
               Gfx.rect(x, y, w, h, r, Theme.PILL);
               break;
            case 2:
               base(x, y, w, h, r);
               Gfx.pushClip(x, y, 3.0F, h);
               Gfx.rect(x, y, w, h, r, acc);
               Gfx.popClip();
               break;
            case 3:
               base(x, y, w, h, r);
               Gfx.pushClip(x, y + h - 2.0F, w, 2.0F);
               Gfx.rect(x, y, w, h, r, acc);
               Gfx.popClip();
               break;
            case 4:
               base(x, y, w, h, r);
               Gfx.rectGrad(x, y, w, h, r, Gfx.withAlpha(acc, 0.38F), Gfx.withAlpha(acc, 0.04F), 1.0F, 0.0F);
               break;
            case 5:
               Gfx.rect(x, y, w, h, r, Gfx.withAlpha(Theme.PILL, 0.3F));
               Gfx.stroke(x, y, w, h, r, Gfx.withAlpha(acc, 0.9F), 1.2F);
               break;
            case 6:
               Gfx.feather(x, y, w, h, r, Gfx.withAlpha(acc, 0.35F), 7.0F);
               Gfx.rect(x, y, w, h, r, Gfx.withAlpha(-16053232, 0.92F));
               Gfx.stroke(x, y, w, h, r, Gfx.withAlpha(acc, 0.85F), 1.0F);
            case 7:
               break;
            case 8:
               Glass.fade(x, y, w, h, r, Theme.PILL, Math.max(0.15F, Math.min(1.0F, Settings.hudOpacity)) * 0.62F, 9.0F);
               break;
            case 9:
               Glass.menu(x, y, w, h, r, false);
               break;
            default:
               base(x, y, w, h, r);
         }

         int st = Settings.hudStyle;
         if (st == 0 || st == 1 || st == 8 || st == 9) {
            themeWash(x, y, w, h, r);
         }

         Gfx.alpha = sa;
         outline(x, y, w, h, r);
      }
   }

   static void themeWash(float x, float y, float w, float h, float r) {
      float k = Math.max(0.0F, Math.min(1.0F, Settings.hudTheme));
      if (!(k < 0.01F)) {
         int acc = Theme.primary;
         int c1 = Gfx.withAlpha(acc, 0.34F * k);
         int c2 = Gfx.withAlpha(acc, 0.1F * k);
         if (r > 1.0F && Settings.hudStyle == 9) {
            Gfx.softFill(x, y, w, h, r, c1, c2, 9.0F);
         } else {
            Gfx.rectGrad(x, y, w, h, r, c1, c2, 1.0F, 0.0F);
         }
      }
   }

   private static String fpsText() {
      if (fpsAt < 0.0F || time - fpsAt > 0.5F || time < fpsAt) {
         fpsAt = time;
         fpsShown = Math.round(smoothFps);
      }

      return String.valueOf(fpsShown);
   }

   static int unitColor() {
      return Gfx.lerpColor(Theme.T2, Theme.primary, 0.3F + 0.6F * Math.min(1.0F, Settings.hudTheme));
   }

   private static void base(float x, float y, float w, float h, float r) {
      if (Settings.frostUi) {
         Glass.frost(x, y, w, h, r, Settings.hudOpacity * 0.85F, false);
      } else if (Settings.glassUi) {
         Glass.chip(x, y, w, h, r);
      } else {
         Gfx.shadow(x, y + 1.0F, w, h, r, 10.0F, 0.18F);
         Gfx.rect(x, y, w, h, r, Theme.PILL);
      }
   }

   public static float shape(float r) {
      float s = switch (Settings.hudPillShape) {
         case 1 -> Math.min(r, 6.0F);
         case 2 -> 0.0F;
         default -> r;
         case 4 -> Math.min(r, 3.0F);
      };
      return Math.min(s, Settings.hudRoundness);
   }

   static void outline(float x, float y, float w, float h, float r) {
      if (Settings.hudOutline) {
         Gfx.stroke(x, y, w, h, r, Gfx.withAlpha(Settings.hudOutlineColor, 0.85F), 1.0F);
      }
   }

   private static String clean(String s) {
      s = s.trim();
      return s.endsWith(":") ? s.substring(0, s.length() - 1).trim() : s;
   }

   static float boxRadius(float h) {
      return Math.min(Settings.hudPillShape == 3 ? h / 2.0F : shape(h / 2.0F), Settings.hudRoundness);
   }

   static void darkBand(float w, float h, float bandW, float bandH, float r) {
      if (Settings.hudStyle != 7) {
         float m = Settings.hudStyle == 9 && r > 1.0F ? 9.0F : 0.5F;
         int dark = Gfx.withAlpha(-16777216, 0.26F * bgAlpha);
         Gfx.pushClip(-m, -m, bandW + m * 2.0F, bandH + m);
         Gfx.softFill(0.0F, 0.0F, w, h, r, dark, dark, m);
         Gfx.softFill(
            0.0F,
            0.0F,
            w,
            h,
            r,
            Gfx.withAlpha(Theme.primary, 0.3F * Settings.hudTheme * bgAlpha),
            Gfx.withAlpha(Theme.primary, 0.04F * Settings.hudTheme * bgAlpha),
            m
         );
         Gfx.popClip();
      }
   }

   private static float sectionW(String icon, String value, String unit) {
      return 22.0F + (icon != null ? 20 : 0) + Gfx.textW(Fonts.bold, 13.0F, value) + (unit.isEmpty() ? 0.0F : 4.0F + Gfx.textW(Fonts.semibold, 11.5F, unit));
   }

   private static float section(HudOverlay.Element e, float x, float y, String icon, String value, String unit) {
      float w = Anim.spring("hud.w." + e.id + "." + (e.pill ? "" : unit), sectionW(icon, value, unit), 20.0F);
      panel(e, x, y, w, 30.0F, 15.0F);
      float tx = x + 11.0F;
      float cy = y + 15.0F;
      if (icon != null) {
         Gfx.icon(icon, 12.5F, tx + 6.5F, cy, Theme.primary);
         tx += 20.0F;
      }

      String tid = "sec." + e.id + "." + (e.pill ? "" : unit);
      float vw = HudText.draw(tid, Fonts.bold, 13.0F, tx, cy, Theme.T1, value);
      if (!unit.isEmpty()) {
         HudText.draw(tid + ".u", Fonts.semibold, 11.5F, tx + vw + 4.0F, cy + 0.5F, unitColor(), unit);
      }

      return w;
   }

   static float pillRadius() {
      return shape(15.0F);
   }

   private static float pill(HudOverlay.Element e, float x, float y, String label, String value) {
      return section(e, x, y, null, value, clean(label));
   }

   static String playerName(class_310 mc) {
      return Modules.NAME_PROTECT.isEnabled() && Settings.protectName != null && !Settings.protectName.isBlank()
         ? Settings.protectName
         : mc.method_1548().method_1676();
   }

   static String timeText() {
      if (Settings.hudTimeMode == 2) {
         long s = Math.max(0L, (System.currentTimeMillis() - sessionStart) / 1000L);
         long h = s / 3600L;
         long m = s / 60L % 60L;
         long sec = s % 60L;
         return h > 0L ? String.format(Locale.ROOT, "%d:%02d:%02d", h, m, sec) : String.format(Locale.ROOT, "%02d:%02d", m, sec);
      } else {
         LocalTime now = LocalTime.now();
         if (Settings.hudTimeMode == 1) {
            int h = now.getHour() % 12;
            return String.format(Locale.ROOT, "%d:%02d %s", h == 0 ? 12 : h, now.getMinute(), now.getHour() < 12 ? "AM" : "PM");
         } else {
            return String.format(Locale.ROOT, "%02d:%02d", now.getHour(), now.getMinute());
         }
      }
   }

   private static float pillW(String label, String value) {
      return sectionW(null, value, clean(label));
   }

   static String modVersion() {
      if (modVersion == null) {
         modVersion = FabricLoader.getInstance()
            .getModContainer("anchurclient")
            .map(c -> "v" + c.getMetadata().getVersion().getFriendlyString())
            .orElse("v1.8.0");
      }

      return modVersion;
   }

   private static void namePill(class_310 mc, HudOverlay.Element e, boolean edit) {
      String name = "Anchur";
      String plus = "+";
      String version = Settings.hudVersion ? modVersion() : "";
      float nw = Gfx.textW(Fonts.bold, 13.0F, name);
      float pw = Gfx.textW(Fonts.bold, 13.0F, plus);
      float tile = 37.0F;
      float w = Anim.spring("hud.w.name", tile + nw + pw + (version.isEmpty() ? 0.0F : 5.0F + Gfx.textW(Fonts.semibold, 11.5F, version)) + 11.0F, 20.0F);
      panel(e, 0.0F, 0.0F, w, 30.0F, 15.0F);
      logoTexture();
      float angle = 0.0F;
      if (Settings.logoSpin) {
         float ph = time % 5.0F;
         if (ph < 0.9F) {
            angle = Anim.easeInOutCubic(ph / 0.9F) * (float) (Math.PI * 2);
         }
      }

      float lx = 21.0F;
      float cy = 15.0F;
      Gfx.radial(lx, cy, 15.0F, Gfx.withAlpha(Theme.primary, 0.3F), Gfx.withAlpha(Theme.primary, 0.0F));
      if (logoTintTex > 0) {
         Gfx.imageRotated(logoTintTex, lx, cy, 23.0F, 23.0F, angle, Gfx.lerpColor(Theme.primary, -1, 0.38F));
      } else {
         Gfx.textCentered(Fonts.bold, 18.0F, lx, cy, Theme.primary, "A");
      }

      HudText.draw("name", Fonts.bold, 13.0F, tile, cy, Theme.T1, name);
      Gfx.textV(Fonts.bold, 13.0F, tile + nw, cy, Theme.primary, plus);
      if (!version.isEmpty()) {
         Gfx.textV(Fonts.semibold, 11.5F, tile + nw + pw + 5.0F, cy + 0.5F, unitColor(), version);
      }

      e.w = w;
      e.h = 30.0F;
   }

   static int realPlayerCount(class_310 mc) {
      if (mc.method_1562() == null) {
         return 1;
      } else {
         int n = 0;

         for (class_640 p : mc.method_1562().method_45732()) {
            GameProfile prof = p.method_2966();
            String name = prof.name();
            if (name != null && PLAYER_NAME.matcher(name).matches() && (prof.id() == null || prof.id().version() != 2)) {
               class_2561 shown = p.method_2971();
               if (shown == null || !shown.getString().isBlank()) {
                  n++;
               }
            }
         }

         return Math.max(1, n);
      }
   }

   public static int logoTint() {
      logoTexture();
      return logoTintTex;
   }

   private static int logoTexture() {
      if (logoTex >= 0) {
         return logoTex;
      } else {
         logoTex = 0;
         logoTintTex = 0;

         try {
            int w;
            try (InputStream in = HudOverlay.class.getResourceAsStream("/assets/anchurclient/textures/logo.png")) {
               BufferedImage img = in == null ? null : ImageIO.read(in);
               if (img != null) {
                  w = img.getWidth();
                  int h = img.getHeight();
                  float maxLum = 0.001F;

                  for (int y = 0; y < h; y++) {
                     for (int x = 0; x < w; x++) {
                        int p = img.getRGB(x, y);
                        if (p >>> 24 >= 16) {
                           maxLum = Math.max(maxLum, lum(p));
                        }
                     }
                  }

                  ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
                  ByteBuffer tint = BufferUtils.createByteBuffer(w * h * 4);

                  for (int y = 0; y < h; y++) {
                     for (int xx = 0; xx < w; xx++) {
                        int p = img.getRGB(xx, y);
                        buf.put((byte)(p >> 16)).put((byte)(p >> 8)).put((byte)p).put((byte)(p >>> 24));
                        int v = Math.round(Math.min(1.0F, 0.58F + 0.5F * lum(p) / maxLum) * 255.0F);
                        tint.put((byte)v).put((byte)v).put((byte)v).put((byte)(p >>> 24));
                     }
                  }

                  buf.flip();
                  tint.flip();
                  logoTex = GlTex.upload(0, w, h, buf, false);
                  logoTintTex = GlTex.upload(0, w, h, tint, false);
                  return logoTex;
               }

               w = 0;
            }

            return w;
         } catch (Exception var13) {
            AnchurClient.LOGGER.warn("Could not load HUD logo: {}", var13.toString());
            return logoTex;
         }
      }
   }

   private static float lum(int p) {
      return (0.2126F * (p >> 16 & 0xFF) + 0.7152F * (p >> 8 & 0xFF) + 0.0722F * (p & 0xFF)) / 255.0F;
   }

   static String biomeName(class_310 mc) {
      String id = mc.field_1687.method_23753(mc.field_1724.method_24515()).method_40230().map(k -> k.method_29177().method_12832()).orElse("unknown");
      String s = id.replace('_', ' ');
      return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
   }

   private static String suffix(Module m) {
      for (Setting st : m.settings) {
         if (st.type == Setting.Type.MODE && st.isVisible()) {
            return st.display();
         }
      }

      return "";
   }

   private static void gradientList(HudOverlay.Element e) {
      List<Module> mods = new ArrayList<>();

      for (Module m : Modules.ALL) {
         if (m != Modules.MODULE_LIST && m != Modules.CLICK_GUI && m != Modules.HUD && m != Modules.NOTIFICATIONS) {
            mods.add(m);
         }
      }

      float fs = 15.0F;
      float ih = 17.5F;
      Map<Module, String> suf = new HashMap<>();
      Map<Module, Float> wid = new HashMap<>();

      for (Module mx : mods) {
         String s = suffix(mx);
         suf.put(mx, s);
         wid.put(mx, Gfx.textW(Fonts.semibold, fs, mx.name) + (s.isEmpty() ? 0.0F : 5.0F + Gfx.textW(Fonts.semibold, fs, s)));
      }

      mods.sort(Comparator.comparingDouble(mx -> -wid.get(mx)));
      float maxW = 0.0F;

      for (Module mx : mods) {
         float a = Anim.get("ml." + mx.id, 0.0F);
         if (a > 0.01F) {
            maxW = Math.max(maxW, wid.get(mx));
         }
      }

      boolean placeholder = maxW < 1.0F && ghosts;
      if (placeholder) {
         maxW = Gfx.textW(Fonts.semibold, fs, "Module List");
      }

      float align = Anim.to("ml.align", rightSide(e) ? 1.0F : 0.0F, 12.0F);
      float y = 0.0F;
      int i = 0;

      for (Module mxx : mods) {
         float a = Anim.to("ml." + mxx.id, mxx.isEnabled() ? 1.0F : 0.0F, 9.0F);
         if (!(a <= 0.01F)) {
            float ea = Anim.easeOutCubic(a);
            float iw = wid.get(mxx);
            float x = (maxW - iw) * align + (1.0F - ea) * 30.0F * (align > 0.5F ? 1 : -1);
            float sa = Gfx.alpha;
            Gfx.alpha = sa * ea;
            float wave = (float)(0.5 + 0.5 * Math.sin(time * 2.2F - i * 0.55F));
            int c = Gfx.lerpColor(Theme.primary, Theme.secondary, wave);
            float cy = y + ih / 2.0F;
            Gfx.textV(Fonts.semibold, fs, x + 1.0F, cy + 1.0F, Gfx.black(0.45F), mxx.name);
            Gfx.textV(Fonts.semibold, fs, x, cy, c, mxx.name);
            String s = suf.get(mxx);
            if (!s.isEmpty()) {
               float sx = x + Gfx.textW(Fonts.semibold, fs, mxx.name) + 5.0F;
               Gfx.textV(Fonts.semibold, fs, sx + 1.0F, cy + 1.0F, Gfx.black(0.45F), s);
               Gfx.textV(Fonts.semibold, fs, sx, cy, Theme.T1, s);
            }

            Gfx.alpha = sa;
            y += ih * ea;
            i++;
         }
      }

      if (placeholder) {
         Gfx.textV(Fonts.semibold, fs, 0.0F, ih / 2.0F, Theme.T3, "Module List");
         y = ih;
      }

      e.w = Math.max(40.0F, maxW);
      e.h = Math.max(ih, y);
   }

   private static void moduleList(class_310 mc, HudOverlay.Element e, boolean edit) {
      if (Settings.moduleListStyle == 3) {
         gradientList(e);
      } else {
         List<Module> mods = new ArrayList<>();

         for (Module m : Modules.ALL) {
            if (m != Modules.MODULE_LIST && m != Modules.CLICK_GUI && m != Modules.HUD && m != Modules.NOTIFICATIONS) {
               mods.add(m);
            }
         }

         mods.sort(Comparator.comparingDouble(mx -> -Gfx.textW(Fonts.semibold, 14.0F, mx.name)));
         boolean classic = Settings.moduleListStyle == 1;
         boolean stacked = Settings.moduleListStyle == 2;
         boolean blocks = Settings.moduleListStyle == 4;
         float ih = classic ? 17.0F : (stacked ? 21.0F : (blocks ? 19.0F : 20.0F));
         float padX = classic ? 7.0F : (stacked ? 6.0F : (blocks ? 8.0F : 9.0F));
         float gap = !classic && !stacked && !blocks ? 3.0F : 0.0F;
         float prevEdge = Float.NaN;
         float lastX = 0.0F;
         float lastW = 0.0F;
         float lastY = 0.0F;
         int edgeC = Gfx.white(0.1F);
         int shown = 0;

         for (Module mx : mods) {
            if (Anim.get("ml." + mx.id, 0.0F) > 0.01F) {
               shown++;
            }
         }

         float maxW = 0.0F;

         for (Module mxx : mods) {
            float a = Anim.get("ml." + mxx.id, 0.0F);
            if (a > 0.01F) {
               maxW = Math.max(maxW, (Gfx.textW(Fonts.semibold, 14.0F, mxx.name) + padX * 2.0F) * Anim.easeOutCubic(a));
            }
         }

         boolean placeholder = maxW < 1.0F && ghosts;
         if (placeholder) {
            maxW = Gfx.textW(Fonts.semibold, 14.0F, "Module List") + padX * 2.0F;
         }

         float align = Anim.to("ml.align", rightSide(e) ? 1.0F : 0.0F, 12.0F);
         float y = 0.0F;
         int i = 0;

         for (Module mxxx : mods) {
            float a = Anim.to("ml." + mxxx.id, mxxx.isEnabled() ? 1.0F : 0.0F, 10.0F);
            if (!(a <= 0.01F)) {
               float ea = Anim.easeOutCubic(a);
               float iw = Gfx.textW(Fonts.semibold, 14.0F, mxxx.name) + padX * 2.0F;
               float slide = (1.0F - ea) * 24.0F * (align > 0.5F ? 1 : -1);
               float x = (maxW - iw) * align + slide;
               float sa = Gfx.alpha;
               Gfx.alpha = sa * ea;
               float wave = (float)(0.5 + 0.5 * Math.sin(time * 1.8F - i * 0.5F));
               int ac = Gfx.lerpColor(Theme.primary, Theme.secondary, wave);
               if (blocks) {
                  boolean r = align > 0.5F;
                  panel(e, x, y, iw, ih, 0.0F);
                  Gfx.rect(r ? x + iw - 2.5F : x, y, 2.5F, ih, 0.0F, ac);
                  float edge = r ? x : x + iw;
                  Gfx.line(edge, y, edge, y + ih, edgeC, 1.0F);
                  if (Float.isNaN(prevEdge)) {
                     Gfx.line(x, y, x + iw, y, edgeC, 1.0F);
                  } else {
                     Gfx.line(prevEdge, y, edge, y, edgeC, 1.0F);
                  }

                  prevEdge = edge;
                  lastX = x;
                  lastW = iw;
                  lastY = y + ih * ea;
                  HudText.draw("ml." + mxxx.id, Fonts.semibold, 14.0F, x + padX + (r ? -1 : 2), y + ih / 2.0F, Theme.T1, mxxx.name);
               } else if (classic) {
                  Gfx.rect(
                     x,
                     y,
                     iw,
                     ih,
                     0.0F,
                     Gfx.withAlpha(Gfx.lerpColor(Theme.PILL, Gfx.withAlpha(Theme.primary, (Theme.PILL >>> 24 & 0xFF) / 255.0F), 0.28F), bgAlpha)
                  );
                  Gfx.rect(align > 0.5F ? x + iw - 2.0F : x, y, 2.0F, ih, 0.0F, ac);
                  HudText.draw("ml." + mxxx.id, Fonts.semibold, 13.5F, x + padX + (align > 0.5F ? 0 : 2), y + ih / 2.0F, Theme.T1, mxxx.name);
               } else if (stacked) {
                  panel(e, x, y, iw, ih, 5.0F);
                  int tc = Gfx.lerpColor(Gfx.lerpColor(Theme.primary, Theme.secondary, wave * 0.4F), -855310, Math.min(1.0F, i / Math.max(1.0F, shown - 1.0F)));
                  Gfx.textV(Fonts.semibold, 15.0F, x + padX, y + ih / 2.0F, tc, mxxx.name);
               } else {
                  panel(e, x, y, iw, ih, ih / 2.0F);
                  Gfx.textV(Fonts.semibold, 14.0F, x + padX, y + ih / 2.0F, ac, mxxx.name);
               }

               Gfx.alpha = sa;
               y += (ih + gap) * ea;
               i++;
            }
         }

         if (blocks && !Float.isNaN(prevEdge)) {
            Gfx.line(lastX, lastY, lastX + lastW, lastY, edgeC, 1.0F);
         }

         if (placeholder) {
            panel(e, 0.0F, 0.0F, maxW, ih, ih / 2.0F);
            Gfx.textV(Fonts.semibold, 14.0F, padX, ih / 2.0F, Theme.T3, "Module List");
            y = ih;
         }

         e.w = Math.max(40.0F, maxW);
         e.h = Math.max(ih, y);
      }
   }

   private static void keybinds(class_310 mc, HudOverlay.Element e, boolean edit) {
      List<HudOverlay.Bind> binds = new ArrayList<>();

      for (Module m : Modules.ALL) {
         float a = Anim.spring("kb.row." + m.id, m.key >= 0 ? 1.0F : 0.0F, 16.0F);
         if (m.key >= 0) {
            KEY_NAMES.put(m.id, ClickGui.keyName(m.key));
         }

         if (a > 0.01F) {
            binds.add(new HudOverlay.Bind(m.id, m.icon, m.name, KEY_NAMES.getOrDefault(m.id, ""), m.isEnabled(), a));
         }
      }

      if (Settings.keybindsMacros && Modules.CHAT_MACROS.isEnabled()) {
         for (ChatMacros.Slot slot : ChatMacros.SLOTS) {
            int k = slot.key().getAsInt();
            String t = slot.text().get().trim();
            if (k >= 0 && !t.isEmpty()) {
               binds.add(new HudOverlay.Bind("macro", "\ue1f9", Gfx.ellipsize(Fonts.semibold, 12.0F, t, 120.0F), ClickGui.keyName(k), false, 1.0F));
            }
         }
      }

      float headH = 30.0F;
      float rowH = 21.0F;
      float fs = 12.0F;
      float kfs = 10.5F;
      float pad = 11.0F;
      float want = 150.0F;
      float rows = 0.0F;

      for (HudOverlay.Bind b : binds) {
         want = Math.max(want, pad + 25.0F + Gfx.textW(Fonts.semibold, fs, b.name) + 18.0F + Gfx.textW(Fonts.bold, kfs, b.key) + 11.0F + pad);
         rows += b.a;
      }

      if (binds.isEmpty()) {
         rows = 1.0F;
      }

      float w = Anim.spring("kb.w", want, 18.0F);
      float h = headH + 6.0F + rows * rowH + 5.0F;
      panel(e, 0.0F, 0.0F, w, h, 10.0F);
      darkBand(w, h, w, headH, boxRadius10());
      Gfx.icon("\ue284", 14.0F, pad + 6.0F, headH / 2.0F, Theme.primary);
      HudText.draw("kb.title", Fonts.bold, 13.0F, pad + 25.0F, headH / 2.0F, Theme.T1, "KeyBinds");
      float y = headH + 6.0F;
      if (binds.isEmpty()) {
         Gfx.textV(Fonts.semibold, fs, pad, y + rowH / 2.0F, Theme.T2, "No keybinds yet");
      }

      float sa = Gfx.alpha;

      for (HudOverlay.Bind b : binds) {
         float cy = y + rowH * b.a / 2.0F;
         float sx = (1.0F - b.a) * -14.0F;
         float on = Anim.spring("kb.on." + b.id, b.on ? 1.0F : 0.0F, 16.0F);
         Gfx.alpha = sa * b.a * b.a;
         float ia = Gfx.alpha;
         float ok = Math.max(0.0F, Math.min(1.0F, on));
         if (ok > 0.01F) {
            Gfx.alpha = ia * ok;
            Gfx.icon("\uf8f1", 6.0F + 5.5F * ok, pad + 6.0F + sx, cy, Theme.primary);
         }

         if (ok < 0.99F) {
            Gfx.alpha = ia * (1.0F - ok);
            Gfx.icon("\uf8f2", 11.5F - 5.5F * ok, pad + 6.0F + sx, cy, Theme.T2);
         }

         Gfx.alpha = ia;
         Gfx.rect(pad + 17.0F + sx, cy - 5.0F, 1.0F, 10.0F, 0.5F, Gfx.withAlpha(Theme.T3, 0.6F));
         HudText.draw(
            "kb." + b.id + (b.id.equals("macro") ? b.name : ""),
            Fonts.semibold,
            fs,
            pad + 25.0F + sx,
            cy,
            Gfx.lerpColor(Gfx.lerpColor(Theme.T2, Theme.T1, 0.2F), Theme.T1, on),
            b.name
         );
         float kw = Math.max(15.0F, Gfx.textW(Fonts.bold, kfs, b.key) + 9.0F);
         float kx = w - pad - kw - sx;
         float kr = Math.min(4.0F, shape(4.0F));
         Gfx.rect(kx, cy - 7.5F, kw, 15.0F, kr, Gfx.lerpColor(Gfx.black(0.18F), Gfx.withAlpha(Theme.primary, 0.22F), on));
         Gfx.stroke(kx, cy - 7.5F, kw, 15.0F, kr, Gfx.lerpColor(Gfx.white(0.16F), Gfx.withAlpha(Theme.primary, 0.7F), on), 1.0F);
         Gfx.textCentered(Fonts.bold, kfs, kx + kw / 2.0F, cy, Gfx.lerpColor(Theme.T2, Theme.T1, on), b.key);
         y += rowH * b.a;
      }

      Gfx.alpha = sa;
      e.w = w;
      e.h = h;
   }

   static float boxRadius10() {
      return Math.min(shape(10.0F), Settings.hudRoundness);
   }

   private static void keystrokes(class_310 mc, HudOverlay.Element e, boolean edit) {
      float k = 32.0F;
      float g = 4.0F;
      boolean live = mc.field_1755 == null;
      float full = 3.0F * k + 2.0F * g;
      key(e, "W", k + g, 0.0F, k, k, "W", mc.field_1690.field_1894.method_1434() && live);
      float y = k + g;
      key(e, "A", 0.0F, y, k, k, "A", mc.field_1690.field_1913.method_1434() && live);
      key(e, "S", k + g, y, k, k, "S", mc.field_1690.field_1881.method_1434() && live);
      key(e, "D", 2.0F * (k + g), y, k, k, "D", mc.field_1690.field_1849.method_1434() && live);
      y += k + g;
      if (Settings.keysSpace) {
         key(e, "JUMP", 0.0F, y, full, 22.0F, "SPACE", mc.field_1690.field_1903.method_1434() && live);
         y += 22.0F + g;
      }

      if (Settings.keysMouse) {
         float mw = (full - g) / 2.0F;
         float mh = 22.0F;
         long win = mc.method_22683().method_4490();
         boolean l = live && GLFW.glfwGetMouseButton(win, 0) == 1;
         boolean r = live && GLFW.glfwGetMouseButton(win, 1) == 1;
         boolean cps = Settings.keysCps;
         key(e, "LMB", 0.0F, y, mw, mh, cps ? "LMB: " + LEFT_CLICKS.size() : "LMB", l);
         key(e, "RMB", mw + g, y, mw, mh, cps ? "RMB: " + RIGHT_CLICKS.size() : "RMB", r);
         y += mh + g;
      }

      e.w = full;
      e.h = y - g;
   }

   private static void key(HudOverlay.Element e, String id, float x, float y, float w, float h, String label, boolean down) {
      float a = Anim.to("ks." + id, down ? 1.0F : 0.0F, down ? 30.0F : 12.0F);
      float pop = 1.0F - 0.06F * a;
      float bw = w * pop;
      float bh = h * pop;
      float bx = x + (w - bw) / 2.0F;
      float by = y + (h - bh) / 2.0F;
      float r = shape(Math.min(8.0F, bh / 2.0F));
      int a1 = Theme.primary;
      panel(e, bx, by, bw, bh, r);
      if (a > 0.01F) {
         Gfx.rect(bx, by, bw, bh, r, Gfx.withAlpha(a1, a));
      }

      int tc = Gfx.lerpColor(Theme.T1, Theme.on(a1), a);
      float fs = label.length() <= 1 ? 13.5F : 11.5F;
      Gfx.textCentered(Fonts.semibold, fs, x + w / 2.0F, y + h / 2.0F, tc, label);
   }

   private static void trackClicks(class_310 mc) {
      long now = System.currentTimeMillis();
      long win = mc.method_22683().method_4490();
      boolean l = GLFW.glfwGetMouseButton(win, 0) == 1;
      boolean r = GLFW.glfwGetMouseButton(win, 1) == 1;
      if (mc.field_1755 == null) {
         if (l && !lastL) {
            LEFT_CLICKS.add(now);
         }

         if (r && !lastR) {
            RIGHT_CLICKS.add(now);
         }
      }

      lastL = l;
      lastR = r;

      while (!LEFT_CLICKS.isEmpty() && now - LEFT_CLICKS.peekFirst() > 1000L) {
         LEFT_CLICKS.pollFirst();
      }

      while (!RIGHT_CLICKS.isEmpty() && now - RIGHT_CLICKS.peekFirst() > 1000L) {
         RIGHT_CLICKS.pollFirst();
      }
   }

   private static void armor(class_310 mc, HudOverlay.Element e, boolean edit) {
      if (Settings.armorStyle == 0) {
         armorIcons(mc, e);
      } else {
         float x = 0.0F;

         for (int i = 0; i < SLOTS.length; i++) {
            class_1799 st = mc.field_1724.method_6118(SLOTS[i]);
            if (!st.method_7960()) {
               float pct = st.method_7963() ? 1.0F - (float)st.method_7919() / Math.max(1, st.method_7936()) : 1.0F;
               x += pill(e, x, 0.0F, SLOT_NAMES[i], Math.round(pct * 100.0F) + "%") + 5.0F;
            }
         }

         if (x == 0.0F) {
            if (ghosts) {
               x = pill(e, 0.0F, 0.0F, "Armor:", "none") + 5.0F;
            } else {
               x = pillW("Armor:", "none") + 5.0F;
            }
         }

         e.w = x - 5.0F;
         e.h = 30.0F;
      }
   }

   private static int durabilityColor(float pct) {
      return pct > 0.5F ? Gfx.lerpColor(-11713, -11870592, (pct - 0.5F) * 2.0F) : Gfx.lerpColor(-1030310, -11713, pct * 2.0F);
   }

   private static void armorIcons(class_310 mc, HudOverlay.Element e) {
      List<class_1799> items = new ArrayList<>();

      for (class_1304 s : SLOTS) {
         class_1799 st = mc.field_1724.method_6118(s);
         if (!st.method_7960()) {
            items.add(st);
         }
      }

      if (Settings.armorHand) {
         class_1799 held = mc.field_1724.method_6047();
         if (!held.method_7960() && held.method_7963()) {
            items.add(held);
         }
      }

      float t = 30.0F;
      float g = 4.0F;
      float bar = 3.0F;
      float bh = t + 3.0F + bar;
      boolean vert = Settings.armorVertical;
      if (items.isEmpty()) {
         float w = pillW("Armor:", "none");
         if (ghosts) {
            pill(e, 0.0F, 0.0F, "Armor:", "none");
         }

         e.w = w;
         e.h = 30.0F;
      } else {
         float x = 0.0F;
         float y = 0.0F;

         for (class_1799 st : items) {
            panel(e, x, y, t, t, 7.0F);
            int tex = ItemIcons.texture(st.method_7909());
            if (tex != 0) {
               Gfx.image(tex, x + 4.0F, y + 4.0F, t - 8.0F, t - 8.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, -1);
            } else {
               String n = st.method_7964().getString();
               Gfx.textCentered(Fonts.bold, 12.0F, x + t / 2.0F, y + t / 2.0F, Theme.T1, n.isEmpty() ? "?" : n.substring(0, 1));
            }

            if (st.method_7947() > 1) {
               Gfx.textRight(Fonts.bold, 9.5F, x + t - 3.0F, y + t - 6.0F, Theme.T1, String.valueOf(st.method_7947()));
            }

            if (st.method_7963()) {
               float pct = 1.0F - (float)st.method_7919() / Math.max(1, st.method_7936());
               float by = y + t + 3.0F;
               Gfx.rect(x + 2.0F, by, t - 4.0F, bar, bar / 2.0F, Gfx.black(0.45F));
               Gfx.rect(x + 2.0F, by, Math.max(bar, (t - 4.0F) * pct), bar, bar / 2.0F, durabilityColor(pct));
            }

            if (vert) {
               y += bh + g;
            } else {
               x += t + g;
            }
         }

         e.w = vert ? t : x - g;
         e.h = vert ? y - g : bh;
      }
   }

   static int totemCount(class_310 mc) {
      if (mc.field_1724 == null) {
         return 0;
      } else {
         int n = 0;

         for (class_1799 st : mc.field_1724.method_31548().method_67533()) {
            if (st.method_31574(class_1802.field_8288)) {
               n += st.method_7947();
            }
         }

         if (Settings.totemOffhand && mc.field_1724.method_6079().method_31574(class_1802.field_8288)) {
            n += mc.field_1724.method_6079().method_7947();
         }

         return n;
      }
   }

   private static void totems(class_310 mc, HudOverlay.Element e, boolean edit) {
      int n = totemCount(mc);
      String s = String.valueOf(n);
      float h = 28.0F;
      float ic = 18.0F;
      float fs = 14.0F;
      float w = 7.0F + ic + 6.0F + Gfx.textW(Fonts.bold, fs, s) + 11.0F;
      panel(e, 0.0F, 0.0F, w, h, h / 2.0F);
      int tex = ItemIcons.texture(class_1802.field_8288);
      if (tex != 0) {
         Gfx.image(tex, 7.0F, (h - ic) / 2.0F, ic, ic, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, n > 0 ? -1 : -2130706433);
      } else {
         Gfx.icon("\ue0f2", 14.0F, 7.0F + ic / 2.0F, h / 2.0F, Theme.primary);
      }

      HudText.draw("totems", Fonts.bold, fs, 7.0F + ic + 6.0F, h / 2.0F, n > 0 ? Theme.T1 : -1030310, s);
      e.w = w;
      e.h = h;
   }

   private HudOverlay() {
   }

   static {
      NAME.pill = true;

      for (HudOverlay.Element e : ELEMENTS) {
         e.link = barLink(e.id);
      }

      LEFT_CLICKS = new ArrayDeque<>();
      RIGHT_CLICKS = new ArrayDeque<>();
      snapX = Float.NaN;
      snapY = Float.NaN;
      dirtyAt = -1.0F;
      smoothFps = 60.0F;
      bgAlpha = 1.0F;
      sessionStart = System.currentTimeMillis();
      fpsAt = -1.0F;
      STYLES = new String[]{"Frosted", "Solid", "Accent bar", "Underline", "Gradient", "Outline", "Neon", "Clear", "Fade", "Menu"};
      SHAPES = new String[]{"Round", "Less round", "Square", "Pill", "Soft"};
      PLAYER_NAME = Pattern.compile("[.*]?[A-Za-z0-9_]{3,16}");
      logoTex = -1;
      logoTintTex = -1;
      KEY_NAMES = new HashMap<>();
      SLOTS = new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166};
      SLOT_NAMES = new String[]{"Helmet:", "Chest:", "Legs:", "Boots:"};
   }

   private record Bind(String id, String icon, String name, String key, boolean on, float a) {
   }

   interface Drawer {
      void draw(class_310 var1, HudOverlay.Element var2, boolean var3);
   }

   public static final class Element {
      public final String id;
      public final String name;
      final Module module;
      final BooleanSupplier shown;
      final HudOverlay.Drawer drawer;
      final HudOverlay.Placer placer;
      public float ax = -1.0F;
      public float ay = -1.0F;
      public float scale = 1.0F;
      public boolean background = true;
      public String link;
      boolean pill;
      float w = 120.0F;
      float h = 24.0F;
      float px = Float.NaN;
      float py = Float.NaN;
      float rx;
      float ry;
      float rw;
      float rh;

      Element(String id, String name, Module module, BooleanSupplier shown, HudOverlay.Drawer d, HudOverlay.Placer p) {
         this.id = id;
         this.name = name;
         this.module = module;
         this.shown = shown;
         this.drawer = d;
         this.placer = p;
      }

      public void reset() {
         this.ax = -1.0F;
         this.ay = -1.0F;
         this.scale = 1.0F;
         this.link = HudOverlay.barLink(this.id);
      }
   }

   interface Pill {
      String[] text(class_310 var1);
   }

   interface Placer {
      float[] place(float var1, float var2, float var3, float var4, float var5);
   }
}
