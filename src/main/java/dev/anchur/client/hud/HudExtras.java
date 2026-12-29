package dev.anchur.client.hud;

import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Modules;
import dev.anchur.client.protect.NameProtect;
import dev.anchur.client.ui.Anim;
import dev.anchur.client.ui.Fonts;
import dev.anchur.client.ui.Gfx;
import dev.anchur.client.ui.Sounds;
import dev.anchur.client.ui.Theme;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.class_1044;
import net.minecraft.class_10868;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1934;
import net.minecraft.class_2561;
import net.minecraft.class_268;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3966;
import net.minecraft.class_640;
import net.minecraft.class_742;
import org.lwjgl.opengl.GL11;

public final class HudExtras {
   private static final float PAD = 10.0F;
   private static final float HEAD = 29.0F;
   private static final Set<Integer> NEAREST = new HashSet<>();
   private static final int[] REGION_IDS = new int[]{
      82,
      100,
      101,
      102,
      103,
      104,
      105,
      106,
      91,
      83,
      44,
      75,
      42,
      41,
      40,
      39,
      38,
      92,
      84,
      45,
      14,
      13,
      12,
      11,
      10,
      37,
      93,
      85,
      46,
      74,
      3,
      2,
      1,
      25,
      36,
      94,
      86,
      47,
      72,
      71,
      5,
      4,
      24,
      35,
      95,
      87,
      51,
      17,
      9,
      8,
      7,
      23,
      34,
      96,
      88,
      54,
      18,
      61,
      62,
      21,
      22,
      33,
      97,
      89,
      26,
      27,
      28,
      29,
      30,
      59,
      32,
      98,
      90,
      107,
      108,
      109,
      110,
      111,
      112,
      113,
      99
   };
   private static final int[] REGION_TYPES = new int[]{
      5,
      3,
      3,
      3,
      2,
      2,
      2,
      2,
      2,
      5,
      3,
      3,
      3,
      2,
      2,
      2,
      2,
      2,
      5,
      3,
      3,
      3,
      2,
      2,
      2,
      2,
      2,
      5,
      5,
      5,
      3,
      2,
      2,
      2,
      2,
      2,
      4,
      4,
      4,
      4,
      2,
      2,
      2,
      2,
      2,
      4,
      1,
      1,
      0,
      0,
      0,
      0,
      0,
      2,
      4,
      1,
      1,
      0,
      0,
      0,
      0,
      0,
      0,
      0,
      1,
      0,
      0,
      0,
      0,
      0,
      0,
      0,
      0,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      0
   };
   public static final String[] REGION_NAMES = new String[]{"EU Central", "EU West", "NA East", "NA West", "Asia", "Oceania"};
   private static final int[] REGION_COLORS = new int[]{-6304157, -16734621, -11555350, -13668678, -671166, -227325};
   private static final double REGION_SIZE = 50000.0;
   private static final double MAP_OFFSET = 225000.0;
   private static final Pattern ROLE = Pattern.compile(
      "(?i)\\b(sr\\.?\\s*helper|srhelper|helper|sr\\.?\\s*mod|srmod|moderator|mod|sr\\.?\\s*admin|sradmin|administrator|admin|manager|developer|dev|owner|founder|staff)\\b"
   );
   private static final Pattern BRACKET_ROLE = Pattern.compile("(?i)\\[[^\\]]*?(helper|mod|admin|manager|dev|staff|owner)[^\\]]*?\\]");
   private static final String STARS = "★☆⭐✪✦✧✯✰✬✭";
   private static final Map<String, HudExtras.Staff> STAFF = new LinkedHashMap<>();
   private static final Map<String, String> SEEN_STAFF = new LinkedHashMap<>();
   private static final Map<String, Integer> STAFF_CHANGES = new HashMap<>();
   private static final int STAFF_QUIET_TICKS = 200;
   private static final int STAFF_HOLD = 6;
   private static Object staffLevel;
   private static int staffQuiet;
   private static Object staffConn;
   private static int staffTimer;
   private static class_1657 target;
   private static class_1657 shownTarget;
   private static long targetSeen;
   private static UUID hpFor;
   private static float hpShown;
   private static float hpGhost;
   private static long lastFrame;

   private HudExtras() {
   }

   private static void header(float w, float h, String title, String icon, String right) {
      HudOverlay.darkBand(w, h, w, 29.0F, Settings.hudPillShape == 3 ? Math.min(Math.min(w, h) / 2.0F, Settings.hudRoundness) : HudOverlay.boxRadius10());
      Gfx.icon(icon, 13.5F, 16.0F, 14.5F, Theme.primary);
      HudText.draw("head." + title, Fonts.bold, 13.0F, 30.0F, 14.5F, Theme.T1, title);
      if (right != null) {
         HudText.right("headr." + title, Fonts.bold, 11.5F, w - 10.0F, 14.5F, HudOverlay.unitColor(), right);
      }
   }

   private static int skin(class_310 mc, class_2960 id) {
      try {
         class_1044 t = mc.method_1531().method_4619(id);
         if (t != null && t.method_68004() instanceof class_10868 gl && !gl.isClosed()) {
            int glId = gl.method_68427();
            if (NEAREST.add(glId)) {
               int prev = GL11.glGetInteger(32873);
               GL11.glBindTexture(3553, glId);
               GL11.glTexParameteri(3553, 10241, 9728);
               GL11.glTexParameteri(3553, 10240, 9728);
               GL11.glBindTexture(3553, prev);
            }

            return glId;
         }
      } catch (Exception var6) {
      }

      return 0;
   }

   private static void face(int tex, String name, float x, float y, float s, float r) {
      if (tex != 0) {
         Gfx.image(tex, x, y, s, s, 0.125F, 0.125F, 0.25F, 0.25F, r, -1);
         Gfx.image(tex, x, y, s, s, 0.625F, 0.125F, 0.75F, 0.25F, r, -1);
      } else {
         Gfx.rect(x, y, s, s, r, Gfx.withAlpha(Theme.primary, 0.35F));
         Gfx.textCentered(Fonts.semibold, s * 0.45F, x + s / 2.0F, y + s / 2.0F, Theme.T1, name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(Locale.ROOT));
      }
   }

   public static int regionCell(double x, double z) {
      int col = (int)Math.floor((x + 225000.0) / 50000.0);
      int row = (int)Math.floor((z + 225000.0) / 50000.0);
      return col >= 0 && col <= 8 && row >= 0 && row <= 8 ? row * 9 + col : -1;
   }

   static void regionMap(class_310 mc, HudOverlay.Element e, boolean edit) {
      float cell = Math.max(10, Math.min(32, Settings.regionCell));
      float map = cell * 9.0F;
      float w = map + 20.0F;
      double px = mc.field_1724.method_23317();
      double pz = mc.field_1724.method_23321();
      int here = regionCell(px, pz);
      float legendH = Settings.regionLegend ? 49.0F : 0.0F;
      float infoH = Settings.regionInfo ? 36.0F : 0.0F;
      float my0 = 35.0F;
      float h = my0 + map + (infoH > 0.0F ? 8.0F + infoH : 0.0F) + (legendH > 0.0F ? 8.0F + legendH : 0.0F) + 10.0F;
      HudOverlay.panel(e, 0.0F, 0.0F, w, h, 10.0F);
      header(w, h, "Region Map", "\ue111", null);
      float mx0 = 10.0F;
      boolean grid = Settings.regionGrid;
      float inset = grid ? 0.75F : 0.0F;
      float cr = grid ? Math.min(3.0F, HudOverlay.shape(3.0F)) : 0.0F;
      Gfx.rect(mx0, my0, map, map, HudOverlay.shape(6.0F), Gfx.black(0.28F));
      float fs = Math.max(6.5F, Math.min(11.0F, cell * 0.42F));

      for (int i = 0; i < 81; i++) {
         int r = i / 9;
         int c = i % 9;
         float x = mx0 + c * cell;
         float y = my0 + r * cell;
         boolean me = i == here;
         int col = REGION_COLORS[REGION_TYPES[i]];
         Gfx.rect(x + inset, y + inset, cell - inset * 2.0F, cell - inset * 2.0F, cr, Gfx.withAlpha(col, me ? 0.9F : 0.42F));
         if (me) {
            Gfx.stroke(x + inset, y + inset, cell - inset * 2.0F, cell - inset * 2.0F, cr, Gfx.white(0.95F), 1.2F);
         }

         if (Settings.regionNumbers) {
            Gfx.textCentered(Fonts.semibold, fs, x + cell / 2.0F, y + cell / 2.0F, me ? -1 : Gfx.white(0.85F), String.valueOf(REGION_IDS[i]));
         }
      }

      float ax = (float)(mx0 + (px + 225000.0) / 50000.0 * cell);
      float ay = (float)(my0 + (pz + 225000.0) / 50000.0 * cell);
      ax = Math.max(mx0 + 3.0F, Math.min(mx0 + map - 3.0F, ax));
      ay = Math.max(my0 + 3.0F, Math.min(my0 + map - 3.0F, ay));
      double yaw = Math.toRadians(mc.field_1724.method_36454());
      float dx = (float)(-Math.sin(yaw));
      float dy = (float)Math.cos(yaw);
      float s = Math.max(5.0F, cell * 0.38F);
      Gfx.circle(ax, ay, s * 0.95F, Gfx.black(0.35F));
      arrow(ax, ay, dx, dy, s + 1.4F, -16777216);
      arrow(ax, ay, dx, dy, s, 0xFF000000 | Settings.regionMarker);
      float yx = my0 + map + 8.0F;
      if (infoH > 0.0F) {
         Gfx.rect(mx0, yx, map, infoH, HudOverlay.shape(7.0F), Gfx.white(0.05F));
         String sub = String.format(Locale.ROOT, "X %d   Z %d", (int)Math.floor(px), (int)Math.floor(pz));
         String title;
         int dot;
         if (here >= 0) {
            title = "Region " + REGION_IDS[here] + "  ·  " + REGION_NAMES[REGION_TYPES[here]];
            dot = REGION_COLORS[REGION_TYPES[here]];
         } else {
            title = "Outside the region map";
            dot = Theme.T3;
         }

         Gfx.circle(mx0 + 10.0F, yx + 12.0F, 3.5F, dot);
         Gfx.textV(Fonts.semibold, 12.0F, mx0 + 19.0F, yx + 12.0F, Theme.T1, Gfx.ellipsize(Fonts.semibold, 12.0F, title, map - 26.0F));
         Gfx.textV(Fonts.semibold, 10.5F, mx0 + 19.0F, yx + 25.0F, Theme.T3, sub);
         yx += infoH + 8.0F;
      }

      if (legendH > 0.0F) {
         float colW = map / 2.0F;

         for (int t = 0; t < REGION_NAMES.length; t++) {
            float lx = mx0 + t % 2 * colW;
            float ly = yx + 2.0F + t / 2 * 15 + 7.0F;
            Gfx.circle(lx + 5.0F, ly, 3.5F, REGION_COLORS[t]);
            boolean mine = here >= 0 && REGION_TYPES[here] == t;
            Gfx.textV(Fonts.semibold, 10.5F, lx + 13.0F, ly, mine ? Theme.T1 : Theme.T2, REGION_NAMES[t]);
         }
      }

      e.w = w;
      e.h = h;
   }

   private static void arrow(float cx, float cy, float dx, float dy, float s, int c) {
      float nx = -dy;
      float tipX = cx + dx * s;
      float tipY = cy + dy * s;
      float lX = cx - dx * s * 0.75F + nx * s * 0.72F;
      float lY = cy - dy * s * 0.75F + dx * s * 0.72F;
      float rX = cx - dx * s * 0.75F - nx * s * 0.72F;
      float rY = cy - dy * s * 0.75F - dx * s * 0.72F;
      float bX = cx - dx * s * 0.3F;
      float bY = cy - dy * s * 0.3F;
      Gfx.quad(tipX, tipY, lX, lY, bX, bY, rX, rY, c, c, c, c);
   }

   public static int staffCount() {
      return STAFF.size();
   }

   public static String staffRole(class_310 mc, UUID id, String name) {
      HudExtras.Staff s = STAFF.get(name.toLowerCase(Locale.ROOT));
      if (s != null) {
         return s.role();
      } else {
         class_640 info = mc.method_1562() == null ? null : mc.method_1562().method_2871(id);
         return info == null ? null : role(info, name);
      }
   }

   private static String plain(class_2561 c) {
      return c == null ? "" : c.getString().replaceAll("(?i)§[0-9a-fk-or]", "").trim();
   }

   private static boolean hasStar(String s) {
      for (int i = 0; i < s.length(); i++) {
         if ("★☆⭐✪✦✧✯✰✬✭".indexOf(s.charAt(i)) >= 0) {
            return true;
         }
      }

      return false;
   }

   private static String role(class_640 info, String name) {
      if (name.equalsIgnoreCase("DrDonutt")) {
         return "Owner";
      } else {
         List<String> texts = new ArrayList<>();
         texts.add(plain(info.method_2971()).replace(name, " "));
         class_268 team = info.method_2955();
         if (team != null) {
            texts.add(plain(team.method_1144()));
            texts.add(plain(team.method_1136()));
            texts.add(team.method_1197());
         }

         for (String t : texts) {
            Matcher m = ROLE.matcher(t);
            if (m.find()) {
               return roleName(m.group(1));
            }

            Matcher b = BRACKET_ROLE.matcher(t);
            if (b.find()) {
               return roleName(b.group(1));
            }
         }

         for (String t : texts) {
            if (hasStar(t)) {
               return "Staff";
            }
         }

         return null;
      }
   }

   private static String roleName(String raw) {
      String r = raw.toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");

      return switch (r) {
         case "srhelper" -> "Sr. Helper";
         case "helper" -> "Helper";
         case "srmod" -> "Sr. Mod";
         case "mod", "moderator" -> "Mod";
         case "sradmin" -> "Sr. Admin";
         case "admin", "administrator" -> "Admin";
         case "manager" -> "Manager";
         case "dev", "developer" -> "Dev";
         case "owner", "founder" -> "Owner";
         default -> "Staff";
      };
   }

   public static void tick(class_310 mc) {
      updateTarget(mc);
      if (Modules.STAFF_LIST.isEnabled() && mc.method_1562() != null && mc.field_1724 != null && mc.field_1687 != null) {
         if (staffConn != mc.method_1562() || staffLevel != mc.field_1687) {
            if (staffConn != mc.method_1562()) {
               STAFF.clear();
            }

            staffConn = mc.method_1562();
            staffLevel = mc.field_1687;
            STAFF_CHANGES.clear();
            staffTimer = 0;
            staffQuiet = 200;
         }

         if (staffQuiet > 0) {
            staffQuiet--;
         }

         if (staffTimer++ % 10 == 0) {
            List<HudExtras.Staff> found = new ArrayList<>();

            for (class_640 info : mc.method_1562().method_2880()) {
               String name = info.method_2966().name();
               if (name != null && !name.isEmpty()) {
                  String role = role(info, name);
                  if (role != null) {
                     class_2960 skin = null;

                     try {
                        skin = info.method_52810().comp_1626().comp_3627();
                     } catch (Exception var8) {
                     }

                     found.add(new HudExtras.Staff(name, info.method_2966().id(), role, info.method_2958() == class_1934.field_9219, skin));
                  }
               }
            }

            found.sort((a, b) -> a.spectator() != b.spectator() ? (a.spectator() ? 1 : -1) : a.name().compareToIgnoreCase(b.name()));
            Map<String, HudExtras.Staff> now = new LinkedHashMap<>();

            for (HudExtras.Staff s : found) {
               now.put(s.name().toLowerCase(Locale.ROOT), s);
            }

            if (staffQuiet <= 0 && Settings.staffAlerts) {
               STAFF_CHANGES.keySet().removeIf(k -> now.containsKey(k) == SEEN_STAFF.containsKey(k));

               for (Entry<String, HudExtras.Staff> e : now.entrySet()) {
                  if (!SEEN_STAFF.containsKey(e.getKey()) && STAFF_CHANGES.merge(e.getKey(), 1, Integer::sum) >= 6) {
                     HudExtras.Staff s = e.getValue();
                     SEEN_STAFF.put(e.getKey(), s.name());
                     Notifications.found(Modules.STAFF_LIST, "Staff online", s.name() + "  ·  " + s.role(), 15746906);
                     if (Settings.staffSound) {
                        Sounds.chunkFound();
                     }
                  }
               }

               for (String old : new ArrayList<>(SEEN_STAFF.keySet())) {
                  if (!now.containsKey(old) && STAFF_CHANGES.merge(old, 1, Integer::sum) >= 6) {
                     Notifications.alert(Modules.STAFF_LIST, SEEN_STAFF.remove(old) + " left or vanished", 4906624);
                  }
               }
            } else {
               SEEN_STAFF.clear();
               now.forEach((k, sx) -> SEEN_STAFF.put(k, sx.name()));
               STAFF_CHANGES.clear();
            }

            STAFF.clear();

            for (HudExtras.Staff s : found) {
               STAFF.put(s.name().toLowerCase(Locale.ROOT), s);
            }
         }
      } else {
         STAFF.clear();
         SEEN_STAFF.clear();
         STAFF_CHANGES.clear();
         staffConn = null;
         staffLevel = null;
      }
   }

   static void staffList(class_310 mc, HudOverlay.Element e, boolean edit) {
      NameProtect.paused = true;

      try {
         staffListBody(mc, e);
      } finally {
         NameProtect.paused = false;
      }
   }

   private static void staffListBody(class_310 mc, HudOverlay.Element e) {
      List<HudExtras.Staff> list = new ArrayList<>(STAFF.values());
      float rowH = 19.0F;
      float head = 13.0F;
      float fs = 12.0F;
      float sfs = 11.0F;
      float pad = 10.0F;
      float top = 32.0F;
      boolean heads = Settings.staffHeads;
      String count = String.valueOf(list.size());
      float want = 140.0F;

      for (HudExtras.Staff s : list) {
         want = Math.max(
            want, pad * 2.0F + (heads ? head + 7.0F : 0.0F) + Gfx.textW(Fonts.semibold, fs, s.name()) + 14.0F + Gfx.textW(Fonts.semibold, sfs, status(s))
         );
      }

      float w = Anim.spring("staff.w", want, 18.0F);
      float h = top + Anim.spring("staff.rows", Math.max(1, list.size()), 18.0F) * rowH + 6.0F;
      HudOverlay.panel(e, 0.0F, 0.0F, w, h, 10.0F);
      header(w, h, "Staff", "\ue19f", count);
      if (list.isEmpty()) {
         Gfx.textV(Fonts.semibold, fs, pad, top + 2.0F + rowH / 2.0F, Theme.T2, "No staff online");
      }

      for (int i = 0; i < list.size(); i++) {
         HudExtras.Staff s = list.get(i);
         float a = Anim.to("staff.row." + s.name(), 1.0F, 10.0F, 0.0F);
         float cy = top + 2.5F + i * rowH + rowH / 2.0F;
         float x = pad - (1.0F - a) * 8.0F;
         float saved = Gfx.alpha;
         Gfx.alpha = saved * a;
         if (heads) {
            face(s.skin() != null ? skin(mc, s.skin()) : 0, s.name(), x, cy - head / 2.0F, head, Math.min(3.0F, HudOverlay.shape(3.0F)));
            x += head + 7.0F;
         }

         HudText.draw("staff." + s.name(), Fonts.semibold, fs, x, cy, s.spectator() ? Theme.T2 : Theme.T1, s.name());
         Gfx.textRight(Fonts.semibold, sfs, w - pad, cy, s.spectator() ? Theme.T3 : Theme.primary, status(s));
         Gfx.alpha = saved;
      }

      e.w = w;
      e.h = h;
   }

   private static String status(HudExtras.Staff s) {
      return s.spectator() ? "Spectator" : "Active";
   }

   public static boolean inventoryEmpty(class_310 mc) {
      if (mc.field_1724 == null) {
         return true;
      } else {
         for (int i = 9; i < 36; i++) {
            if (!mc.field_1724.method_31548().method_5438(i).method_7960()) {
               return false;
            }
         }

         if (Settings.invHotbar) {
            for (int ix = 0; ix < 9; ix++) {
               if (!mc.field_1724.method_31548().method_5438(ix).method_7960()) {
                  return false;
               }
            }
         }

         return true;
      }
   }

   static void inventory(class_310 mc, HudOverlay.Element e, boolean edit) {
      float t = 22.0F;
      float g = 3.0F;
      float gridW = 9.0F * t + 8.0F * g;
      float w = gridW + 20.0F;
      int used = 0;

      for (int i = 9; i < 36; i++) {
         if (!mc.field_1724.method_31548().method_5438(i).method_7960()) {
            used++;
         }
      }

      float h = 35.0F + 3.0F * t + 2.0F * g + (Settings.invHotbar ? 7.0F + t : 0.0F) + 10.0F;
      HudOverlay.panel(e, 0.0F, 0.0F, w, h, 10.0F);
      header(w, h, "Inventory", "\ue129", used + "/27");
      float y0 = 35.0F;

      for (int ix = 9; ix < 36; ix++) {
         int k = ix - 9;
         slot(mc.field_1724.method_31548().method_5438(ix), 10.0F + k % 9 * (t + g), y0 + k / 9 * (t + g), t, false);
      }

      if (Settings.invHotbar) {
         float hy = y0 + 3.0F * (t + g) - g + 7.0F;
         Gfx.line(10.0F, hy - 3.5F, 10.0F + gridW, hy - 3.5F, Gfx.white(0.08F), 1.0F);
         int sel = mc.field_1724.method_31548().method_67532();

         for (int ix = 0; ix < 9; ix++) {
            slot(mc.field_1724.method_31548().method_5438(ix), 10.0F + ix * (t + g), hy, t, ix == sel);
         }
      }

      e.w = w;
      e.h = h;
   }

   private static void slot(class_1799 st, float x, float y, float t, boolean selected) {
      float r = Math.min(5.0F, HudOverlay.shape(5.0F));
      Gfx.rect(x, y, t, t, r, selected ? Gfx.withAlpha(Theme.primary, 0.25F) : Gfx.white(0.06F));
      if (selected) {
         Gfx.stroke(x, y, t, t, r, Gfx.withAlpha(Theme.primary, 0.9F), 1.0F);
      }

      if (!st.method_7960()) {
         float is = t - 6.0F;
         int tex = ItemIcons.forStack(st);
         if (tex != 0) {
            Gfx.image(tex, x + 3.0F, y + 3.0F, is, is, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, -1);
         } else {
            String n = st.method_7964().getString();
            Gfx.textCentered(Fonts.semibold, 11.0F, x + t / 2.0F, y + t / 2.0F, Theme.T1, n.isEmpty() ? "?" : n.substring(0, 1));
         }

         if (st.method_7947() > 1) {
            String c = String.valueOf(st.method_7947());
            Gfx.textRight(Fonts.semibold, 10.0F, x + t - 1.0F, y + t - 4.0F, -1073741824, c);
            Gfx.textRight(Fonts.semibold, 10.0F, x + t - 2.0F, y + t - 5.0F, -1, c);
         }

         if (st.method_7986()) {
            float pct = 1.0F - (float)st.method_7919() / Math.max(1, st.method_7936());
            Gfx.rect(x + 3.0F, y + t - 3.0F, t - 6.0F, 1.8F, 0.9F, Gfx.black(0.5F));
            Gfx.rect(x + 3.0F, y + t - 3.0F, Math.max(1.8F, (t - 6.0F) * pct), 1.8F, 0.9F, durability(pct));
         }
      }
   }

   private static int durability(float pct) {
      return pct > 0.5F ? Gfx.lerpColor(-11713, -11870592, (pct - 0.5F) * 2.0F) : Gfx.lerpColor(-1030310, -11713, pct * 2.0F);
   }

   public static boolean hasTarget() {
      return target != null;
   }

   private static void updateTarget(class_310 mc) {
      if (Modules.TARGET_HUD.isEnabled() && mc.field_1724 != null && mc.field_1687 != null) {
         long now = System.currentTimeMillis();
         class_1657 look = null;
         if (mc.field_1765 instanceof class_3966 eh && eh.method_17782() instanceof class_1657 p && p != mc.field_1724 && p.method_5805()) {
            look = p;
         }

         if (look == null
            && mc.field_1724.method_6052() instanceof class_1657 p
            && p != mc.field_1724
            && p.method_5805()
            && !p.method_31481()
            && mc.field_1724.field_6012 - mc.field_1724.method_6083() < 40
            && p.method_5739(mc.field_1724) < 16.0F) {
            look = p;
         }

         if (look != null) {
            shownTarget = look;
            target = look;
            targetSeen = now;
         } else if (target != null
            && (
               now - targetSeen > Math.max(1, Settings.targetLinger) * 1000L
                  || !target.method_5805()
                  || target.method_31481()
                  || target.method_73183() != mc.field_1687
            )) {
            target = null;
         }
      } else {
         shownTarget = null;
         target = null;
      }
   }

   static void targetHud(class_310 mc, HudOverlay.Element e, boolean edit) {
      class_1657 p = (class_1657)(target != null ? target : (shownTarget != null ? shownTarget : mc.field_1724));
      long nowNs = System.nanoTime();
      float dt = lastFrame == 0L ? 0.016F : Math.min(0.1F, (float)(nowNs - lastFrame) / 1.0E9F);
      lastFrame = nowNs;
      boolean gear = Settings.targetGear;
      boolean dist = Settings.targetDistance;
      float H = gear ? 60.0F : 44.0F;
      float pad = 7.0F;
      float head = H - pad * 2.0F;
      float W = Anim.spring("target.w", gear ? (dist ? 232 : 204) : 190.0F, 18.0F);
      HudOverlay.panel(e, 0.0F, 0.0F, W, H, 12.0F);
      int tex = p instanceof class_742 acp ? skinOf(mc, acp) : 0;
      float fr = Math.min(9.0F, HudOverlay.shape(9.0F));
      float hurt = Anim.spring("target.hurt", p.field_6235 > 0 ? p.field_6235 / 10.0F : 0.0F, 26.0F);
      float fs = head * (1.0F - 0.1F * hurt);
      float fx = pad + (head - fs) / 2.0F;
      float fy = (H - fs) / 2.0F;
      face(tex, p.method_5477().getString(), fx, fy, fs, fr);
      if (hurt > 0.01F) {
         Gfx.rect(fx, fy, fs, fs, fr, Gfx.withAlpha(-1030310, 0.4F * Math.min(1.0F, hurt)));
      }

      float nx = pad + head + 11.0F;
      float right = W - pad - 4.0F;
      float hp = p.method_6032() + p.method_6067();
      float max = Math.max(1.0F, p.method_6063());
      if (!p.method_5667().equals(hpFor)) {
         hpFor = p.method_5667();
         hpGhost = hp;
         hpShown = hp;
      }

      hpShown = hpShown + (hp - hpShown) * Math.min(1.0F, dt * 12.0F);
      if (hpShown >= hpGhost) {
         hpGhost = hpShown;
      } else {
         hpGhost = hpGhost + (hpShown - hpGhost) * Math.min(1.0F, dt * 2.6F);
      }

      float top = gear ? 15.0F : 15.0F;
      float low = Math.max(0.0F, Math.min(1.0F, (0.45F - hp / max) / 0.2F));
      String num = String.valueOf(Math.round(hpShown));
      String unit = "hp";
      float uw = Gfx.textW(Fonts.semibold, 11.0F, unit);
      float nw = Gfx.textW(Fonts.bold, 13.0F, num);
      Gfx.textRight(Fonts.semibold, 11.0F, right, top + 0.5F, HudOverlay.unitColor(), unit);
      HudText.right("target.hp", Fonts.bold, 13.0F, right - uw - 3.0F, top, Gfx.lerpColor(Theme.T1, -1030310, low), num);
      HudText.draw(
         "target.name", Fonts.bold, 13.0F, nx, top, Theme.T1, Gfx.ellipsize(Fonts.bold, 13.0F, p.method_5477().getString(), right - uw - nw - 12.0F - nx)
      );
      float bw = right - nx;
      float by = top + 11.0F;
      float bh = 3.5F;
      float f = Math.max(0.0F, Math.min(1.0F, hpShown / max));
      float g = Math.max(0.0F, Math.min(1.0F, hpGhost / max));
      Gfx.rect(nx, by, bw, bh, bh / 2.0F, Gfx.white(0.12F));
      if (g > f + 0.002F) {
         Gfx.rect(nx, by, bw * g, bh, bh / 2.0F, Gfx.white(0.45F));
      }

      if (f > 0.005F) {
         Gfx.rectGrad(
            nx,
            by,
            Math.max(bh, bw * f),
            bh,
            bh / 2.0F,
            Gfx.lerpColor(Theme.primary, -1030310, low),
            Gfx.lerpColor(Gfx.lerpColor(Theme.primary, -1, 0.35F), -30058, low),
            1.0F,
            0.0F
         );
      }

      float iy = by + bh + 7.0F;
      if (dist) {
         String d = String.format(Locale.ROOT, "%.1fm", p == mc.field_1724 ? 0.0F : p.method_5739(mc.field_1724));
         if (gear) {
            Gfx.textRight(Fonts.semibold, 10.5F, right, iy + 7.5F, HudOverlay.unitColor(), d);
         } else {
            Gfx.textRight(Fonts.semibold, 9.5F, right, by + 10.0F, HudOverlay.unitColor(), d);
         }
      }

      if (gear) {
         float is = 15.0F;
         float ix = nx;
         class_1799[] stacks = new class_1799[]{
            p.method_6047(),
            p.method_6079(),
            p.method_6118(class_1304.field_6169),
            p.method_6118(class_1304.field_6174),
            p.method_6118(class_1304.field_6172),
            p.method_6118(class_1304.field_6166)
         };

         for (class_1799 st : stacks) {
            int it = st.method_7960() ? 0 : ItemIcons.forStack(st);
            if (it != 0) {
               Gfx.image(it, ix, iy, is, is, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, -1);
            } else if (st.method_7960()) {
               Gfx.icon("\ue1b2", 10.0F, ix + is / 2.0F, iy + is / 2.0F, Gfx.withAlpha(Theme.T3, 0.8F));
            } else {
               Gfx.rect(ix + 4.0F, iy + 4.0F, is - 8.0F, is - 8.0F, 2.0F, Gfx.white(0.3F));
            }

            ix += is + 6.0F;
         }
      }

      e.w = W;
      e.h = H;
   }

   private static int skinOf(class_310 mc, class_742 p) {
      try {
         return skin(mc, p.method_52814().comp_1626().comp_3627());
      } catch (Exception var3) {
         return 0;
      }
   }

   record Staff(String name, UUID id, String role, boolean spectator, class_2960 skin) {
   }
}
