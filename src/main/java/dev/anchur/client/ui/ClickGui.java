package dev.anchur.client.ui;

import dev.anchur.client.config.ConfigManager;
import dev.anchur.client.config.Configs;
import dev.anchur.client.config.Settings;
import dev.anchur.client.hud.HudOverlay;
import dev.anchur.client.hud.ItemIcons;
import dev.anchur.client.imgui.Backdrop;
import dev.anchur.client.module.Binds;
import dev.anchur.client.module.Lists;
import dev.anchur.client.module.Module;
import dev.anchur.client.module.Modules;
import dev.anchur.client.module.Setting;
import imgui.ImDrawList;
import imgui.ImGui;
import java.awt.Color;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import net.minecraft.class_1299;
import net.minecraft.class_2248;
import net.minecraft.class_310;
import org.lwjgl.glfw.GLFW;

public final class ClickGui {
   public static final String[] ANIMATIONS = new String[]{"Slide", "Scale", "Bounce", "Fade", "Drop", "Swing"};
   private static int ACC = -4610817;
   private static int ON_ACC = -15658733;
   private static int PANEL_BG = -15592681;
   private static int CARD_BG = -15066336;
   private static int CARD_HOVER = -14671576;
   private static int POP_BG = -15395302;
   private static int TXT = -1184014;
   private static int TXT_DIM = -9736840;
   private static int TXT_MID = -4933952;
   private static int TRACK_OFF = -14013389;
   private static int KNOB_OFF = -11907753;
   private static final float MENU_SCALE = 0.76F;
   private static final float PANEL_MAX_W = 880.0F;
   private static final float PANEL_MAX_H = 550.0F;
   private static float R = 18.0F;
   private static float CR = 10.0F;
   private static final float SIDE = 226.0F;
   private static final float HEAD = 60.0F;
   private static final float BAR_Y = 13.0F;
   private static final float BAR_H = 34.0F;
   private static final float ITEM = 32.0F;
   private static final float ITEM_PITCH = 36.0F;
   private static final float SEARCH_W = 270.0F;
   private static final float CARD = 58.0F;
   private static final float ROW_GAP = 8.0F;
   private static final float PAD_L = 16.0F;
   private static final float PAD_R = 22.0F;
   private static final float PAD_T = 2.0F;
   private static final float SROW = 34.0F;
   private static final float SLIDER = 46.0F;
   private static final float PICK = 96.0F;
   private static final float SX = 17.0F;
   private static final float SR = 18.0F;
   private static final Module.Category[] CATS = new Module.Category[]{
      Module.Category.COMBAT, Module.Category.DONUT, Module.Category.VISUALS, Module.Category.RENDER, Module.Category.MISC, Module.Category.CLIENT
   };
   private static final int NAV_CONFIG = CATS.length;
   private static final int NAV_GUI = CATS.length + 1;
   private static final int NAV_HUD = CATS.length + 2;
   private static Module solo;
   private static boolean hudEdit;
   private static float[] toolRect;
   private static int navDir = 1;
   private static long openedAt = System.nanoTime();
   private static String title = "";
   private static String oldTitle = "";
   private static long titleAt;
   private static boolean open;
   private static boolean closing;
   private static Module binding;
   private static Setting bindingSetting;
   private static Setting editing;
   private static Setting sliding;
   private static float slideX0;
   private static float slideW;
   private static float s = 1.0F;
   private static float vis;
   private static Module hoveredModule;
   private static String hint;
   private static Module.Category selected = Module.Category.COMBAT;
   private static Module expanded;
   private static float scroll;
   private static long cardsStart = System.nanoTime();
   private static String cardsKey = "";
   private static Object hoverNow;
   private static Object hoverLast;
   private static float[] panelRect;
   private static float[] searchRect;
   private static float[] contentRect;
   private static String codeText = "";
   private static String nameText = "";
   private static boolean codeFocus;
   private static int renaming = -1;
   private static String query = "";
   private static boolean queryFocus;
   private static boolean skipSlash;
   private static Setting dropdown;
   private static float dropX;
   private static float dropY;
   private static float dropW;
   private static float[] dropRect;
   private static Setting listOpen;
   private static float listAX;
   private static float listAY;
   private static float listLeftX;
   private static String search = "";
   private static boolean searchFocus;
   private static boolean onlySelected;
   private static float listScroll;
   private static String listColorId;
   private static float[] listRect;
   private static boolean listDrag;
   private static boolean listMoved;
   private static float listGrabX;
   private static float listGrabY;
   private static boolean moving;
   private static float moveX;
   private static float moveY;
   private static long lastTitleClick;
   private static boolean holdClicks;
   private static float frozenScale = -1.0F;
   private static final float EDGE = 14.0F;
   private static final DateTimeFormatter SAVED_AT = DateTimeFormatter.ofPattern("MMM d, HH:mm");
   private static final float DROP_ROW = 32.0F;
   private static Setting colorOpen;
   private static Object pickKey;
   private static ClickGui.ColorRef pickRef;
   private static int pickMode;
   private static float pickX0;
   private static float pickY0;
   private static float pickW;
   private static float pickH;
   private static final Map<Object, float[]> HSV = new HashMap<>();
   private static final float LW = 260.0F;
   private static final float LH = 400.0F;
   private static final float LROW = 24.0F;

   private static void palette() {
      R = Math.max(0.0F, Math.min(30.0F, Settings.menuRoundness));
      CR = R * 0.42F;
      ACC = Theme.primary | 0xFF000000;
      ON_ACC = Theme.on(ACC);
      int panel = Settings.panelColor | 0xFF000000;
      PANEL_BG = panel;
      CARD_BG = Gfx.lerpColor(panel, -1, 0.05F);
      CARD_HOVER = Gfx.lerpColor(panel, -1, 0.09F);
      POP_BG = Gfx.lerpColor(panel, -1, 0.03F);
      TRACK_OFF = Gfx.lerpColor(panel, -1, 0.12F);
      KNOB_OFF = Gfx.lerpColor(panel, -1, 0.3F);
      TXT = Theme.T1;
      TXT_MID = Theme.T2;
      TXT_DIM = Theme.T3;
   }

   public static void open() {
      if (!open) {
         Sounds.open();
      }

      open = true;
      closing = false;
      hudEdit = false;
      navDir = 1;
      openedAt = cardsStart = System.nanoTime();
      Modules.CLICK_GUI.setEnabled(true);
   }

   public static boolean isOpen() {
      return open;
   }

   public static void requestClose() {
      if (open) {
         open = false;
         closing = true;
         Sounds.close();
         clearTransient();
         Modules.CLICK_GUI.setEnabled(false);
         ConfigManager.save();
      }
   }

   public static void forceClosed() {
      open = false;
      closing = false;
      clearTransient();
      Modules.CLICK_GUI.setEnabled(false);
      ConfigManager.save();
   }

   public static void centre() {
      Settings.menuY = 0.0F;
      Settings.menuX = 0.0F;
      ConfigManager.save();
   }

   private static void clearTransient() {
      moving = false;
      binding = null;
      bindingSetting = null;
      editing = null;
      sliding = null;
      pickRef = null;
      pickKey = null;
      dropdown = null;
      dropRect = null;
      listOpen = null;
      listRect = null;
      searchFocus = false;
      queryFocus = false;
      listColorId = null;
      endConfigTyping();
   }

   private static void endConfigTyping() {
      if (renaming >= 0) {
         Configs.rename(renaming, nameText);
         renaming = -1;
      }

      codeFocus = false;
   }

   public static boolean closePopup() {
      if (hudEdit) {
         hudEdit = false;
         Sounds.tick();
         return true;
      } else if (dropdown != null) {
         dropdown = null;
         dropRect = null;
         return true;
      } else if (listOpen == null) {
         return false;
      } else {
         closeList();
         return true;
      }
   }

   public static boolean isBinding() {
      return binding != null || bindingSetting != null;
   }

   public static boolean isEditing() {
      return open && (editing != null || searchFocus || queryFocus || codeFocus || renaming >= 0);
   }

   public static void toggleSearch() {
      queryFocus = !queryFocus;
      skipSlash = true;
      if (queryFocus) {
         editing = null;
         searchFocus = false;
      }
   }

   public static void typeChar(String str) {
      if (skipSlash) {
         skipSlash = false;
         if (str.equals("/")) {
            return;
         }
      }

      if (codeFocus) {
         for (char ch : str.toCharArray()) {
            if (Character.isDigit(ch) && codeText.length() < 5) {
               codeText = codeText + ch;
            }
         }
      } else if (renaming >= 0) {
         if (nameText.length() < 24) {
            nameText = nameText + str;
         }
      } else if (queryFocus) {
         if (query.length() < 40) {
            query = query + str;
         }

         scroll = 0.0F;
      } else if (searchFocus) {
         if (search.length() < 40) {
            search = search + str;
         }

         listScroll = 0.0F;
      } else if (editing != null) {
         editing.setText(editing.text() + str);
      }
   }

   public static void paste() {
      String clip = class_310.method_1551().field_1774.method_1460();
      if (clip != null && !clip.isEmpty()) {
         if (codeFocus) {
            codeFocus = false;
            String t = clip.replaceAll("\\s", "");
            if (t.matches("\\d{5}")) {
               codeText = t;
            }

            Configs.paste(clip);
         } else {
            typeChar(clip.replace("\r", "").replace("\n", " "));
         }
      }
   }

   public static void typeKey(int key) {
      boolean done = key == 257 || key == 335 || key == 256 || key == 258;
      if (codeFocus) {
         if (key == 259 && !codeText.isEmpty()) {
            codeText = codeText.substring(0, codeText.length() - 1);
         } else if (key == 257 || key == 335) {
            codeFocus = false;
            Configs.loadCode(codeText, Configs.freeSlot());
         } else if (done) {
            codeFocus = false;
         }
      } else if (renaming >= 0) {
         if (key == 259 && !nameText.isEmpty()) {
            nameText = nameText.substring(0, nameText.length() - 1);
         } else if (key == 256) {
            renaming = -1;
         } else if (done) {
            endConfigTyping();
         }
      } else if (queryFocus) {
         if (key == 259 && !query.isEmpty()) {
            query = query.substring(0, query.length() - 1);
            scroll = 0.0F;
         } else if (key == 47) {
            queryFocus = false;
            skipSlash = true;
         } else if (done) {
            queryFocus = false;
            if (key == 256) {
               query = "";
            }
         }
      } else if (!searchFocus) {
         if (editing != null) {
            if (key == 259) {
               String v = editing.text();
               if (!v.isEmpty()) {
                  editing.setText(v.substring(0, v.length() - 1));
               }
            } else if (done) {
               editing = null;
               ConfigManager.save();
            }
         }
      } else {
         if (key == 259 && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            listScroll = 0.0F;
         } else if (done) {
            searchFocus = false;
         }
      }
   }

   public static void devExpand(Module m) {
      solo = null;
      selected = m.category;
      query = "";
      expanded = expanded == m ? null : m;
   }

   public static void devEdit(Setting st) {
      editing = st;
   }

   public static boolean devExpanded(Module m) {
      return expanded == m;
   }

   public static void devColor(Module m, String setting) {
      colorOpen = null;

      for (Setting st : m.settings) {
         if (st.name.equals(setting)) {
            colorOpen = st;
         }
      }
   }

   public static void devList(Module m, String setting, String query) {
      if (m == null) {
         closeList();
      } else {
         for (Setting st : m.settings) {
            if (st.name.equals(setting)) {
               openList(st, -1.0F, -1.0F, 0.0F);
            }
         }

         if (query != null) {
            search = query;
         }
      }
   }

   public static void finishMouseBind(int button) {
      holdClicks = true;
      finishBind(Binds.mouse(button));
   }

   public static void finishBind(int key) {
      boolean clear = key == 256 || key == 259 || key == 261;
      if (bindingSetting != null) {
         bindingSetting.setKey(clear ? -1 : key);
         bindingSetting = null;
         Sounds.tick();
         ConfigManager.save();
      } else if (binding != null) {
         if (binding != Modules.CLICK_GUI || key != Binds.mouse(0) && key != Binds.mouse(1)) {
            binding.key = clear ? (binding == Modules.CLICK_GUI ? binding.defaultKey : -1) : key;
            binding = null;
            Sounds.tick();
            ConfigManager.save();
         }
      }
   }

   public static float fontScaleHint() {
      if (sliding != null && frozenScale > 0.0F) {
         return frozenScale;
      } else {
         class_310 mc = class_310.method_1551();
         frozenScale = Math.max(0.5F, mc.method_22683().method_4506() / 1080.0F * 1.15F * Settings.uiScale);
         return frozenScale;
      }
   }

   public static boolean blocksMouse(float px, float py) {
      if (vis < 0.01F) {
         return false;
      } else {
         float ux = px / s;
         float uy = py / s;
         if (toolRect != null && inside(toolRect, ux, uy)) {
            return true;
         } else if (panelRect != null && inside(panelRect, ux, uy)) {
            return true;
         } else if (searchRect != null && inside(searchRect, ux, uy)) {
            return true;
         } else {
            return dropRect != null && dropdown != null && inside(dropRect, ux, uy) ? true : listRect != null && listOpen != null && inside(listRect, ux, uy);
         }
      }
   }

   public static void backdrop() {
      float v = Anim.clamp01(Anim.get("gui.vis", 0.0F)) * (1.0F - 0.75F * Anim.clamp01(Anim.get("gui.hudedit", 0.0F)));
      if (!(v < 0.01F)) {
         float sw = ImGui.getIO().getDisplaySizeX();
         float sh = ImGui.getIO().getDisplaySizeY();
         Gfx.begin(ImGui.getBackgroundDrawList(), 0.0F, 0.0F, 1.0F);
         if (Settings.menuBlur) {
            Backdrop.requestMenu();
            int tex = Backdrop.texture();
            if (tex > 0) {
               Gfx.alpha = v;
               Gfx.image(tex, 0.0F, 0.0F, sw, sh, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, -1);
            }
         }

         if (Settings.dimBackground) {
            Gfx.alpha = v;
            Gfx.rect(0.0F, 0.0F, sw, sh, 0.0F, Gfx.black(0.3F));
         }

         Gfx.alpha = 1.0F;
      }
   }

   public static void draw(float dt) {
      class_310 mc = class_310.method_1551();
      boolean screenUp = mc.field_1755 instanceof AnchurScreen;
      vis = Anim.clamp01(Anim.spring("gui.vis", open && screenUp ? 1.0F : 0.0F, open ? 13.0F : 19.0F));
      if (closing && vis < 0.02F) {
         closing = false;
         if (mc.field_1755 instanceof AnchurScreen) {
            mc.method_1507(null);
         }
      }

      if (vis < 0.01F) {
         panelRect = null;
         searchRect = null;
         contentRect = null;
         listRect = null;
         dropRect = null;
         toolRect = null;
      } else {
         float sw = ImGui.getIO().getDisplaySizeX();
         float sh = ImGui.getIO().getDisplaySizeY();
         if (!(sw <= 0.0F) && !(sh <= 0.0F)) {
            s = fontScaleHint() * 0.76F;
            palette();
            ImDrawList dl = ImGui.getForegroundDrawList();
            Gfx.begin(dl, 0.0F, 0.0F, s);
            float mx = ImGui.getIO().getMousePosX() / s;
            float my = ImGui.getIO().getMousePosY() / s;
            if (holdClicks && !ImGui.isAnyMouseDown()) {
               holdClicks = false;
            }

            boolean input = open && !HudOverlay.isDragging() && !holdClicks;
            boolean clickL = input && ImGui.isMouseClicked(0);
            boolean clickR = input && ImGui.isMouseClicked(1);
            boolean downL = ImGui.isMouseDown(0);
            float uw = sw / s;
            float uh = sh / s;
            if (sliding != null) {
               if (!downL) {
                  sliding = null;
                  ConfigManager.save();
               } else {
                  sliding.setValue(sliding.min + (sliding.max - sliding.min) * Anim.clamp01((mx - slideX0) / slideW));
               }
            }

            if (pickRef != null) {
               if (downL && pickAlive()) {
                  applyPick(mx, my);
               } else {
                  pickRef = null;
                  pickKey = null;
                  ConfigManager.save();
               }
            }

            float ed = Anim.clamp01(Anim.spring("gui.hudedit", hudEdit ? 1.0F : 0.0F, 14.0F));
            float pw = Math.min(880.0F, Math.max(620.0F, uw * 0.82F));
            float ph = Math.min(550.0F, Math.max(400.0F, uh - 70.0F));
            float homeX = (uw - pw) / 2.0F;
            float homeY = Math.max(8.0F, (uh - ph) / 2.0F);
            if (moving && (!downL || hudEdit)) {
               moving = false;
               ConfigManager.save();
            }

            if (moving) {
               Settings.menuX = (Math.max(-pw / 2.0F, Math.min(uw - pw / 2.0F, mx - moveX)) - homeX) / uw;
               Settings.menuY = (Math.max(4.0F, Math.min(uh - 60.0F - 4.0F, my - moveY)) - homeY) / uh;
               Anim.set("gui.mx", Settings.menuX);
               Anim.set("gui.my", Settings.menuY);
            }

            float px = Math.max(-pw / 2.0F, Math.min(uw - pw / 2.0F, homeX + Anim.spring("gui.mx", Settings.menuX, 15.0F) * uw));
            float py = Math.max(4.0F, Math.min(uh - 60.0F - 4.0F, homeY + Anim.spring("gui.my", Settings.menuY, 15.0F) * uh));
            panelRect = hudEdit ? null : new float[]{px, py, pw, ph};
            searchRect = hudEdit ? null : new float[]{px + pw - 22.0F - 270.0F, py + 13.0F, 270.0F, 34.0F};
            boolean overList = listOpen != null && listRect != null && inside(listRect, mx, my);
            boolean overDrop = dropdown != null && dropRect != null && inside(dropRect, mx, my);
            boolean busy = sliding != null || pickRef != null || moving;
            boolean free = !overList && !overDrop && !busy;
            boolean eaten = false;
            if (dropdown != null && dropRect != null && (clickL || clickR) && !overDrop) {
               dropdown = null;
               dropRect = null;
               eaten = true;
            }

            boolean cl = clickL && free && !eaten;
            boolean cr = clickR && free && !eaten;
            boolean overTitle = !hudEdit && free && vis > 0.9F && inside(mx, my, px, py, pw, 54.0F) && !inside(searchRect, mx, my);
            if (overTitle && cl) {
               long t = System.nanoTime();
               if (t - lastTitleClick < 300000000L) {
                  centre();
                  lastTitleClick = 0L;
               } else {
                  lastTitleClick = t;
                  moving = true;
                  moveX = mx - px;
                  moveY = my - py;
               }
            }

            float grab = Anim.spring("gui.grab", moving ? 1.0F : (overTitle ? 0.55F : 0.0F), 18.0F);
            float ea = vis;
            float ox = 0.0F;
            float oy = 0.0F;
            float k = 1.0F;
            switch (Settings.guiAnimation) {
               case 1:
                  k = 0.8F + 0.2F * ea;
                  oy = (1.0F - ea) * 34.0F;
                  break;
               case 2:
                  k = 0.75F + 0.25F * Anim.easeOutBack(vis);
               case 3:
                  break;
               case 4:
                  oy = -(1.0F - Anim.easeOutBack(vis)) * 90.0F;
                  break;
               case 5:
                  ox = (1.0F - ea) * -90.0F;
                  break;
               default:
                  oy = (1.0F - ea) * 70.0F;
                  k = 0.95F + 0.05F * ea;
            }

            k *= 1.0F - 0.16F * ed;
            oy += ed * uh * 0.3F;
            float ccx = px + pw / 2.0F;
            float ccy = py + ph / 2.0F;
            hoveredModule = null;
            hint = null;
            hoverNow = null;
            if (ed < 0.995F) {
               Gfx.begin(dl, s * (ccx * (1.0F - k) + ox * k), s * (ccy * (1.0F - k) + oy * k), s * k);
               Gfx.alpha = vis * (1.0F - ed) * (1.0F - ed);
               window(px, py, pw, ph, mx, my, cl && !hudEdit, cr && !hudEdit, input && free && !eaten && !hudEdit);
               if (grab > 0.01F) {
                  Gfx.rect(
                     px + pw / 2.0F - 22.0F - 8.0F * grab,
                     py + 5.0F,
                     44.0F + 16.0F * grab,
                     3.0F,
                     1.5F,
                     Gfx.withAlpha(Gfx.lerpColor(TXT_MID, ACC, grab), 0.75F * grab)
                  );
               }
            }

            Gfx.begin(dl, 0.0F, 0.0F, s);
            hudTools(uw, uh, ed, mx, my, clickL && hudEdit);
            if (hoverNow != null && !Objects.equals(hoverNow, hoverLast) && vis > 0.9F) {
               Sounds.hover();
            }

            hoverLast = hoverNow;
            Gfx.begin(dl, 0.0F, 0.0F, s);
            Gfx.alpha = vis;
            dropdownPopup(mx, my, clickL && overDrop);
            if (listOpen != null && clickL && !overList && !busy && !inside(panelRect, mx, my)) {
               closeList();
            }

            if (hudEdit) {
               listOpen = null;
               listRect = null;
            }

            listPopup(mx, my, overList && !busy && clickL, uw, uh);
            if (!hudEdit) {
               footer(uw, uh);
            }

            Gfx.alpha = 1.0F;
         }
      }
   }

   private static void searchBar(float x, float y, float mx, float my, boolean clickL) {
      float w = 236.0F;
      float h = 34.0F;
      boolean over = inside(mx, my, x, y, 270.0F, h);
      float f = Anim.spring("gui.q", queryFocus ? 1.0F : 0.0F, 18.0F);
      float hv = Anim.to("gui.qh", over ? 1.0F : 0.0F, 14.0F);
      Gfx.rectGrad(x, y, w, h, CR, Gfx.black(0.2F + 0.1F * f), Gfx.black(0.1F + 0.1F * f), 1.0F, 0.0F);
      Gfx.feather(x, y, w, h, CR, Gfx.black(0.12F), 5.0F);
      if (f > 0.01F) {
         Gfx.rect(x + w / 2.0F - (w / 2.0F - CR) * f, y + h - 1.5F, (w - CR * 2.0F) * f, 1.5F, 0.75F, Gfx.withAlpha(ACC, 0.9F * f));
      }

      Gfx.icon("\ue151", 15.0F + 1.5F * Math.max(f, hv), x + 270.0F - 13.0F, y + h / 2.0F, Gfx.lerpColor(ACC, -1, 0.25F * hv));
      Gfx.pushClip(x + 8.0F, y, w - 16.0F, h);
      float tw = Gfx.textW(Fonts.medium, 14.0F, query);
      float tx = Math.min(x + 14.0F, x + w - 14.0F - tw);
      if (query.isEmpty()) {
         Gfx.textV(Fonts.medium, 14.0F, x + 14.0F + 6.0F * f, y + h / 2.0F, Gfx.withAlpha(TXT_MID, 1.0F - 0.6F * f), "Search");
      } else {
         Gfx.textV(Fonts.medium, 14.0F, tx, y + h / 2.0F, TXT, query);
      }

      if (queryFocus && System.currentTimeMillis() / 500L % 2L == 0L) {
         Gfx.rect(query.isEmpty() ? x + 14.0F : tx + tw + 1.0F, y + 9.0F, 1.3F, h - 18.0F, 0.5F, TXT);
      }

      Gfx.popClip();
      if (clickL) {
         if (over) {
            queryFocus = true;
            skipSlash = false;
            editing = null;
            searchFocus = false;
         } else {
            queryFocus = false;
         }
      }
   }

   private static void box(float x, float y, float w, float h, float r, float hover) {
      Gfx.rect(x, y, w, h, r, Gfx.white(0.035F + 0.02F * hover));
      Gfx.feather(x, y, w, h, r, Gfx.white(0.035F + 0.025F * hover), 5.0F);
   }

   private static void frost(float x, float y, float w, float h, float r) {
      int tint = Glass.tint();
      Backdrop.requestMenu();
      float a = Glass.seeThrough(Settings.panelOpacity);
      int c = Gfx.withAlpha(tint, Gfx.softGlass(x, y, w, h, r, 14.0F) ? a : Math.max(0.8F, a));
      Gfx.softFill(x, y, w, h, r, c, c, 14.0F);
   }

   private static float since(long t, float delay, float len) {
      return Settings.animations ? Anim.easeOutCubic(Anim.clamp01(((float)(System.nanoTime() - t) / 1.0E9F - delay) / len)) : 1.0F;
   }

   private static void window(float x, float y, float w, float h, float mx, float my, boolean clickL, boolean clickR, boolean live) {
      frost(x, y, w, h, R);
      Gfx.pushClip(x - 14.0F, y - 14.0F, 240.0F, h + 28.0F);
      Gfx.softFill(x, y, w, h, R, Gfx.black(0.1F), Gfx.black(0.1F), 14.0F);
      Gfx.popClip();
      Gfx.rectGrad(x + 226.0F, y + 10.0F, 1.0F, h / 2.0F - 10.0F, 0.0F, Gfx.white(0.0F), Gfx.white(0.09F), 0.0F, 1.0F);
      Gfx.rectGrad(x + 226.0F, y + h / 2.0F, 1.0F, h / 2.0F - 10.0F, 0.0F, Gfx.white(0.09F), Gfx.white(0.0F), 0.0F, 1.0F);
      boolean searching = !query.trim().isEmpty();
      String head = searching
         ? "Search"
         : (solo == Modules.CLICK_GUI ? "GUI" : (solo == Modules.HUD ? "HUD" : (selected == Module.Category.CONFIGS ? "Config" : selected.label)));
      if (!head.equals(title)) {
         oldTitle = title;
         title = head;
         titleAt = System.nanoTime();
      }

      float ga = Gfx.alpha;
      float he = since(titleAt, 0.0F, 0.34F);
      float hx = x + 226.0F + 16.0F + 4.0F;
      float hy = y + 13.0F + 17.0F;
      if (he < 0.99F && !oldTitle.isEmpty()) {
         Gfx.alpha = ga * (1.0F - he) * (1.0F - he);
         Gfx.textV(Fonts.bold, 17.0F, hx, hy - 14.0F * he * navDir, TXT, oldTitle);
      }

      Gfx.alpha = ga * he;
      Gfx.textV(Fonts.bold, 17.0F, hx, hy + 14.0F * (1.0F - he) * navDir, TXT, title);
      if (searching) {
         Gfx.textV(Fonts.medium, 12.0F, hx + Gfx.textW(Fonts.bold, 17.0F, title) + 10.0F, hy + 1.0F, TXT_MID, shown().size() + " found");
      }

      Gfx.alpha = ga;
      searchBar(x + w - 22.0F - 270.0F, y + 13.0F, mx, my, clickL);
      sidebar(x, y, h, mx, my, clickL, live);
      content(x, y, w, h, mx, my, clickL, clickR, live);
   }

   private static float navY(int i, float h) {
      return i < CATS.length ? catTop(h) + i * 36.0F : h - 14.0F - (NAV_HUD + 1 - i) * 36.0F;
   }

   private static float catTop(float h) {
      float low = h - 14.0F - 108.0F;
      return Math.max(56.0F, Math.min(92.0F, low - 8.0F - (CATS.length - 1) * 36.0F - 32.0F));
   }

   private static int navSelected() {
      if (solo == Modules.CLICK_GUI) {
         return NAV_GUI;
      } else if (solo != null) {
         return NAV_HUD;
      } else {
         for (int i = 0; i < CATS.length; i++) {
            if (CATS[i] == selected) {
               return i;
            }
         }

         return NAV_CONFIG;
      }
   }

   private static void navTo(int i) {
      if (i == NAV_HUD) {
         clearTransient();
         hudEdit = true;
         Sounds.tick();
      } else {
         int from = navSelected();
         if (i != from || !query.isEmpty()) {
            navDir = i >= from ? 1 : -1;
            clearTransient();
            solo = i == NAV_GUI ? Modules.CLICK_GUI : null;
            if (i == NAV_CONFIG) {
               selected = Module.Category.CONFIGS;
            } else if (i < CATS.length) {
               selected = CATS[i];
            }

            expanded = solo;
            if (solo != null) {
               Anim.set("gui.ex." + solo.id, 1.0F);
            }

            colorOpen = null;
            scroll = 0.0F;
            query = "";
            Anim.set("gui.scroll", 0.0F);
            Sounds.tick();
         }
      }
   }

   private static void ticker(float x, float y) {
      boolean still = !Settings.menuTicker || !Settings.animations;
      float ga = Gfx.alpha;
      float cy = y + 13.0F + 17.0F;
      float bx = x + 6.0F;
      float bw = 214.0F;
      float fs = 17.0F;
      float logo = 27.0F;
      String name = "Anchur Client";
      String free = "";
      float nw = Gfx.textW(Fonts.bold, fs, name);
      float fw = Gfx.textW(Fonts.bold, fs, free);
      float step = logo + 9.0F + nw + 6.0F + fw + 30.0F;
      float secs = (float)((System.nanoTime() - openedAt) / 1.0E9 % (step / 34.0 * 1000.0));
      float off = Math.round(secs * 34.0F % step * Gfx.s) / Gfx.s;
      float show = since(openedAt, 0.25F, 0.6F);
      float edge = 34.0F;
      float breath = 0.5F + 0.5F * (float)Math.sin(secs * 1.7);
      int tex = HudOverlay.logoTint();
      int slices = 8;
      if (still) {
         Gfx.alpha = ga * show;
         tickerItem(x + 22.0F, cy, fs, logo, nw, breath, tex, name, free);
         Gfx.alpha = ga;
      } else {
         for (int i = -slices; i <= slices; i++) {
            float n = edge / slices;
            float a = i == 0 ? 1.0F : (slices - Math.abs(i) + 0.5F) / slices;
            float sx = i == 0 ? bx + edge : (i < 0 ? bx + edge + i * n : bx + bw - edge + (i - 1) * n);
            float ex = sx + (i == 0 ? bw - edge * 2.0F : n);
            Gfx.dl
               .pushClipRect(
                  Math.round(Gfx.ox + sx * Gfx.s), Gfx.oy + (cy - 24.0F) * Gfx.s, Math.round(Gfx.ox + ex * Gfx.s), Gfx.oy + (cy + 24.0F) * Gfx.s, true
               );
            Gfx.alpha = ga * show * a * a * (3.0F - 2.0F * a);

            for (float tx = bx - off; tx < bx + bw; tx += step) {
               if (!(tx + step < sx) && !(tx > sx + bw)) {
                  tickerItem(tx, cy, fs, logo, nw, breath, tex, name, free);
               }
            }

            Gfx.popClip();
         }

         Gfx.alpha = ga;
      }
   }

   private static void tickerItem(float tx, float cy, float fs, float logo, float nw, float breath, int tex, String name, String free) {
      float lx = tx + logo / 2.0F;
      Gfx.radial(lx, cy, 22.0F, Gfx.withAlpha(ACC, 0.2F + 0.14F * breath), Gfx.withAlpha(ACC, 0.0F));
      if (tex > 0) {
         Gfx.imageRotated(tex, lx, cy, logo, logo, 0.0F, Gfx.lerpColor(ACC, -1, 0.38F));
      } else {
         Gfx.textCentered(Fonts.bold, 20.0F, lx, cy, ACC, "A");
      }

      Gfx.textV(Fonts.bold, fs, tx + logo + 9.0F, cy, TXT, name);
      Gfx.textV(Fonts.bold, fs, tx + logo + 9.0F + nw + 6.0F, cy, Gfx.lerpColor(ACC, -1, 0.25F * breath), free);
   }

   private static void sidebar(float x, float y, float h, float mx, float my, boolean clickL, boolean live) {
      float ga = Gfx.alpha;
      float te = since(openedAt, 0.0F, 0.42F);
      Gfx.alpha = ga * te;
      if (catTop(h) > 78.0F) {
         Gfx.textV(Fonts.bold, 14.0F, x + 24.0F - 16.0F * (1.0F - te), y + catTop(h) - 17.0F, TXT_MID, "Categories");
      }

      Gfx.alpha = ga;
      ticker(x, y);
      float target = navY(navSelected(), h);
      float topNow = Anim.get("gui.navT", target);
      boolean down = target > topNow + 0.5F;
      boolean up = target < topNow - 0.5F;
      float t = Anim.spring("gui.navT", target, down ? 17.0F : 26.0F);
      float b = Anim.spring("gui.navB", target + 32.0F, up ? 17.0F : 26.0F);
      float selA = Anim.spring("gui.selA", query.isEmpty() ? 1.0F : 0.0F, 18.0F);
      float bx = x + 12.0F;
      float bw = 202.0F;
      float pr = Math.min(16.0F, CR * 0.85F);
      if (selA > 0.01F && b - t > 2.0F) {
         float in = (1.0F - selA) * 10.0F;
         float stretch = Math.min(5.0F, Math.max(0.0F, b - t - 32.0F) * 0.06F);
         float px = bx + in + stretch;
         float pw = bw - 2.0F * (in + stretch);
         Gfx.feather(px, y + t, pw, b - t, pr, Gfx.withAlpha(ACC, 0.3F * selA), 9.0F);
         Gfx.rectGrad(
            px,
            y + t,
            pw,
            b - t,
            pr,
            Gfx.withAlpha(Gfx.lerpColor(ACC, -16777216, 0.16F), 0.95F * selA),
            Gfx.withAlpha(Gfx.lerpColor(ACC, -1, 0.16F), 0.95F * selA),
            1.0F,
            0.0F
         );
      }

      for (int i = 0; i <= NAV_HUD; i++) {
         boolean low = i >= CATS.length;
         float iy = navY(i, h);
         float e = since(openedAt, 0.05F + i * 0.028F, 0.42F);
         float cover = Anim.clamp01((Math.min(b, iy + 32.0F) - Math.max(t, iy)) / 32.0F) * selA;
         boolean over = live && inside(mx, my, bx, y + iy, bw, 32.0F);
         float hv = Anim.spring("gui.navh." + i, over && cover < 0.5F ? 1.0F : 0.0F, 18.0F);
         if (over) {
            hoverNow = "nav" + i;
         }

         Gfx.alpha = ga * e;
         if (hv > 0.01F) {
            Gfx.rect(bx + 6.0F * (1.0F - hv), y + iy, bw - 12.0F * (1.0F - hv), 32.0F, pr, Gfx.white(0.05F * hv));
         }

         float cy = y + iy + 16.0F;
         float tx = x + 24.0F + 9.0F * cover + 3.0F * hv - 20.0F * (1.0F - e);
         String ic = low ? (i == NAV_CONFIG ? "\ue0c0" : (i == NAV_GUI ? "\ue154" : "\ue0ff")) : CATS[i].icon;
         String label = low ? (i == NAV_CONFIG ? "Config" : (i == NAV_GUI ? "GUI" : "HUD Editor")) : CATS[i].label;
         Gfx.icon(ic, 15.0F + hv, tx + 8.0F, cy, Gfx.lerpColor(low ? ACC : Gfx.lerpColor(TXT_MID, TXT, 0.5F + 0.5F * hv), ON_ACC, cover));
         Gfx.textV(Fonts.medium, 15.0F, tx + 26.0F, cy, Gfx.lerpColor(Gfx.lerpColor(Gfx.lerpColor(TXT_MID, TXT, 0.1F), TXT, hv), ON_ACC, cover), label);
         Gfx.alpha = ga;
         if (over && clickL) {
            navTo(i);
         }
      }
   }

   private static void hudTools(float uw, float uh, float ed, float mx, float my, boolean clickL) {
      if (ed < 0.01F) {
         toolRect = null;
      } else {
         String t = "Drag to move  ·  Scroll to resize";
         float h = 46.0F;
         float w = 18.0F + Gfx.textW(Fonts.medium, 13.5F, t) + 18.0F + 84.0F + 8.0F + 116.0F + 8.0F + 84.0F + 8.0F;
         float hotbar = class_310.method_1551().method_22683().method_4495() * 22.0F / s;
         float x = (uw - w) / 2.0F;
         float y = uh - hotbar - h - 14.0F + (1.0F - ed) * 90.0F;
         toolRect = hudEdit ? new float[]{x, y, w, h} : null;
         float k = 0.85F + 0.15F * ed;
         float box = s;
         Gfx.begin(Gfx.dl, s * (x + w / 2.0F) * (1.0F - k), s * (y + h / 2.0F) * (1.0F - k), s * k);
         Gfx.alpha = vis * ed;
         Glass.menu(x, y, w, h, Math.min(h / 2.0F, CR * 1.2F), false);
         Gfx.textV(Fonts.medium, 13.5F, x + 18.0F, y + h / 2.0F, TXT, t);
         float bx = x + w - 8.0F - 84.0F;
         if (textButton("ed.done", bx, y + 8.0F, 84.0F, 30.0F, "\ue06c", "Done", true, mx, my, clickL)) {
            hudEdit = false;
            ConfigManager.save();
            Sounds.tick();
         }

         bx -= 124.0F;
         if (textButton("ed.set", bx, y + 8.0F, 116.0F, 30.0F, "\ue154", "HUD settings", false, mx, my, clickL)) {
            hudEdit = false;
            solo = expanded = Modules.HUD;
            Anim.set("gui.ex." + solo.id, 1.0F);
            Anim.set("gui.scroll", 0.0F);
            query = "";
            scroll = 0.0F;
            Sounds.tick();
         }

         bx -= 92.0F;
         if (textButton("ed.reset", bx, y + 8.0F, 84.0F, 30.0F, "\ue148", "Reset", false, mx, my, clickL)) {
            HudOverlay.resetLayout();
            Sounds.tick();
         }

         Gfx.begin(Gfx.dl, 0.0F, 0.0F, box);
         Gfx.alpha = 1.0F;
      }
   }

   private static List<Module> shown() {
      List<Module> l = new ArrayList<>();
      String q = query.trim().toLowerCase(Locale.ROOT);
      if (q.isEmpty() && solo != null) {
         l.add(solo);
         return l;
      } else {
         if (q.isEmpty()) {
            l.addAll(Modules.in(selected));
         } else {
            for (Module.Category c : Module.Category.values()) {
               for (Module m : Modules.in(c)) {
                  if (m.name.toLowerCase(Locale.ROOT).contains(q)) {
                     l.add(m);
                  }
               }
            }
         }

         l.sort((a, b) -> a.name.compareToIgnoreCase(b.name));
         return l;
      }
   }

   private static void content(float x, float y, float w, float h, float mx, float my, boolean clickL, boolean clickR, boolean live) {
      float cx = x + 226.0F + 16.0F;
      float cw = w - 226.0F - 16.0F - 22.0F;
      float areaY = y + 60.0F;
      float areaH = h - 60.0F - 12.0F;
      contentRect = new float[]{x + 226.0F, areaY, w - 226.0F, areaH};
      boolean overArea = live && inside(mx, my, x + 226.0F, areaY, w - 226.0F, areaH);
      if (selected == Module.Category.CONFIGS && solo == null && query.trim().isEmpty()) {
         configsPage(cx, cw, areaY, areaH, x, w, mx, my, clickL, overArea);
      } else {
         List<Module> mods = shown();
         String key = query.trim().isEmpty() ? (solo != null ? solo.id : selected.name()) : "?search";
         if (!key.equals(cardsKey)) {
            cardsKey = key;
            cardsStart = System.nanoTime();
         }

         boolean first = (float)(cardsStart - openedAt) / 1.0E9F < 0.05F;
         float ga = Gfx.alpha;
         float[] heights = new float[mods.size()];
         float total = 2.0F;

         for (int i = 0; i < mods.size(); i++) {
            Module m = mods.get(i);
            float ex = Math.max(0.0F, Anim.spring("gui.ex." + m.id, expanded == m ? 1.0F : 0.0F, 17.0F));
            heights[i] = 58.0F + (ex > 0.001F ? ex * settingsHeight(m, cw) : 0.0F);
            total += heights[i] + 8.0F;
         }

         float view = areaH - 2.0F;
         float maxScroll = Math.max(0.0F, total - view);
         if (overArea && maxScroll > 0.0F) {
            float wheel = ImGui.getIO().getMouseWheel();
            if (wheel != 0.0F) {
               scroll -= wheel * 90.0F;
            }
         }

         scroll = Math.max(0.0F, Math.min(maxScroll, scroll));
         float sc = Math.max(0.0F, Math.min(maxScroll, Anim.spring("gui.scroll", scroll, 20.0F)));
         Gfx.pushClip(x + 226.0F + 1.0F, areaY, w - 226.0F - 2.0F, areaH);
         float by = areaY + 2.0F - sc;
         float ox0 = Gfx.ox;
         float oy0 = Gfx.oy;
         float s0 = Gfx.s;
         int vi = 0;

         for (int i = 0; i < mods.size(); i++) {
            float ch = heights[i];
            if (by + ch > areaY && by < areaY + areaH) {
               float e = since(cardsStart, (first ? 0.08F : 0.0F) + Math.min(vi, 12) * 0.032F, 0.46F);
               float dx = first ? (1.0F - e) * 46.0F : 0.0F;
               float dy = first ? 0.0F : (1.0F - e) * 44.0F * navDir;
               float seen = Math.min(by + ch, areaY + areaH) - Math.max(by, areaY);
               float edge = Anim.clamp01(seen / 52.199997F);
               Module m = mods.get(i);
               float press = Anim.spring("gui.pr." + m.id, 0.0F, 15.0F);
               float k = (0.93F + 0.07F * e) * (0.96F + 0.04F * edge) * (1.0F - 0.02F * press);
               float ax = cx + cw / 2.0F;
               float ay = by + ch / 2.0F;
               if (ch > 87.0F) {
                  ay = Math.max(areaY, Math.min(areaY + areaH, ay));
               }

               Gfx.begin(Gfx.dl, ox0 + s0 * (ax * (1.0F - k) + dx), oy0 + s0 * (ay * (1.0F - k) + dy), s0 * k);
               Gfx.alpha = ga * e * edge;
               if (e > 0.001F) {
                  card(m, cx, by, cw, ch, mx, my, clickL && e > 0.6F, clickR && e > 0.6F, overArea);
               }

               Gfx.begin(Gfx.dl, ox0, oy0, s0);
               Gfx.alpha = ga;
               vi++;
            }

            by += ch + 8.0F;
         }

         if (mods.isEmpty()) {
            Gfx.textCentered(
               Fonts.semibold, 16.0F, cx + cw / 2.0F, areaY + 60.0F, TXT_DIM, query.isEmpty() ? "Nothing here yet" : "No modules match \"" + query + "\""
            );
         }

         Gfx.popClip();
         if (maxScroll > 0.0F) {
            float track = areaH - 16.0F;
            float bh = Math.max(28.0F, track * view / total);
            Gfx.rect(x + w - 13.0F, areaY + 8.0F, 3.0F, track, 1.5F, Gfx.white(0.04F));
            Gfx.rect(x + w - 13.0F, areaY + 8.0F + (track - bh) * (sc / maxScroll), 3.0F, bh, 1.5F, Gfx.white(0.22F));
         }
      }
   }

   private static void configsPage(float cx, float cw, float areaY, float areaH, float x, float w, float mx, float my, boolean clickL, boolean overArea) {
      String key = "CONFIGS";
      if (!key.equals(cardsKey)) {
         cardsKey = key;
         cardsStart = System.nanoTime();
      }

      float since = (float)(System.nanoTime() - cardsStart) / 1.0E9F;
      float rowH = 58.0F;
      float total = 24.0F + 5.0F * (rowH + 8.0F) + 16.0F + 22.0F + 148.0F + 12.0F;
      float view = areaH - 2.0F;
      float maxScroll = Math.max(0.0F, total - view);
      if (overArea && maxScroll > 0.0F) {
         float wheel = ImGui.getIO().getMouseWheel();
         if (wheel != 0.0F) {
            scroll -= wheel * 70.0F;
         }
      }

      scroll = Math.max(0.0F, Math.min(maxScroll, scroll));
      float sc = Math.max(0.0F, Math.min(maxScroll, Anim.to("gui.scroll", scroll, 18.0F)));
      float ga = Gfx.alpha;
      boolean click = clickL && overArea;
      boolean clickedBox = false;
      Gfx.pushClip(x + 226.0F + 1.0F, areaY, w - 226.0F - 2.0F, areaH);
      float y = areaY + 2.0F - sc;
      Gfx.textV(Fonts.bold, 13.0F, cx + 2.0F, y + 9.0F, TXT_MID, "Your configs");
      y += 22.0F;

      for (int i = 0; i < 5; i++) {
         float e = Settings.animations ? Anim.easeOutCubic(Anim.clamp01((since - i * 0.03F) / 0.34F)) : 1.0F;
         Gfx.alpha = ga * e;
         float ry = y + (1.0F - e) * 40.0F * navDir;
         Configs.Slot slot = Configs.slot(i);
         boolean over = overArea && inside(mx, my, cx, ry, cw, rowH);
         if (over) {
            hoverNow = "cfg.row" + i;
         }

         float hv = Anim.to("gui.cfg.h" + i, over ? 1.0F : 0.0F, 16.0F);
         box(cx, ry, cw, rowH, CR, hv);
         float mid = ry + rowH / 2.0F;
         float bs = 30.0F;
         Gfx.rect(cx + 12.0F, mid - bs / 2.0F, bs, bs, Math.min(bs / 2.0F, CR * 0.8F), slot != null ? Gfx.withAlpha(ACC, 0.22F) : Gfx.white(0.05F));
         Gfx.textCentered(Fonts.bold, 13.0F, cx + 12.0F + bs / 2.0F, mid, slot != null ? ACC : TXT_MID, String.valueOf(i + 1));
         float tx = cx + 12.0F + bs + 12.0F;
         float bx = cx + cw - 12.0F;
         if (slot != null) {
            bx -= 32.0F;
            if (iconButton("cfg.del" + i, bx, mid - 15.0F, 30.0F, 30.0F, "\ue18e", mx, my, click)) {
               Configs.delete(i);
               Sounds.tick();
            }

            bx -= 90.0F;
            if (textButton("cfg.share" + i, bx, mid - 15.0F, 82.0F, 30.0F, "\ue19e", "Share", false, mx, my, click && !Configs.busy)) {
               Configs.share(i);
               Sounds.tick();
            }

            bx -= 90.0F;
            if (textButton("cfg.save" + i, bx, mid - 15.0F, 82.0F, 30.0F, "\ue14d", "Save", false, mx, my, click)) {
               Configs.save(i, slot.name());
               Sounds.tick();
            }

            bx -= 90.0F;
            if (textButton("cfg.load" + i, bx, mid - 15.0F, 82.0F, 30.0F, "\ue0b2", "Load", true, mx, my, click)) {
               Configs.load(i);
               Sounds.tick();
            }
         } else {
            bx -= 120.0F;
            if (textButton("cfg.new" + i, bx, mid - 15.0F, 120.0F, 30.0F, "\ue13d", "Save here", true, mx, my, click)) {
               Configs.save(i, null);
               Sounds.tick();
            }
         }

         float nameW = bx - 12.0F - tx;
         if (renaming == i) {
            float fy = mid - 14.0F;
            Gfx.rect(tx - 6.0F, fy, nameW, 28.0F, CR * 0.7F, Gfx.white(0.06F));
            Gfx.stroke(tx - 6.0F, fy, nameW, 28.0F, CR * 0.7F, Gfx.withAlpha(ACC, 0.7F), 1.0F);
            Gfx.textV(Fonts.bold, 14.0F, tx, mid, TXT, Gfx.ellipsize(Fonts.bold, 14.0F, nameText, nameW - 14.0F));
            if (System.currentTimeMillis() / 500L % 2L == 0L) {
               Gfx.rect(tx + Gfx.textW(Fonts.bold, 14.0F, nameText) + 1.0F, mid - 8.0F, 1.3F, 16.0F, 0.5F, TXT);
            }
         } else if (slot != null) {
            Gfx.textV(Fonts.bold, 14.5F, tx, mid - 8.0F, TXT, Gfx.ellipsize(Fonts.bold, 14.5F, slot.name(), nameW));
            String when = slot.saved() > 0L
               ? "Saved " + LocalDateTime.ofInstant(Instant.ofEpochMilli(slot.saved()), ZoneId.systemDefault()).format(SAVED_AT)
               : "Saved";
            Gfx.textV(Fonts.semibold, 11.0F, tx, mid + 9.0F, TXT_DIM, Gfx.ellipsize(Fonts.semibold, 11.0F, when + "  ·  click to rename", nameW));
            if (click && inside(mx, my, tx, ry, nameW, rowH)) {
               endConfigTyping();
               renaming = i;
               nameText = slot.name();
               queryFocus = false;
               editing = null;
               clickedBox = true;
            }
         } else {
            Gfx.textV(Fonts.bold, 14.5F, tx, mid - 8.0F, TXT_MID, "Empty slot");
            Gfx.textV(Fonts.semibold, 11.0F, tx, mid + 9.0F, Gfx.lerpColor(TXT_DIM, TXT_MID, 0.7F), "Saves everything you have set now");
         }

         Gfx.alpha = ga;
         y += rowH + 8.0F;
      }

      y += 16.0F;
      Gfx.textV(Fonts.bold, 13.0F, cx + 2.0F, y + 9.0F, TXT_MID, "Share with a code");
      y += 22.0F;
      float sh = 148.0F;
      box(cx, y, cw, sh, CR, 0.0F);
      float fx = cx + 14.0F;
      float fy = y + 14.0F;
      float fw = 150.0F;
      float fh = 34.0F;
      boolean overCode = overArea && inside(mx, my, fx, fy, fw, fh);
      Gfx.rect(fx, fy, fw, fh, CR * 0.8F, Gfx.white(codeFocus ? 0.07F : 0.045F));
      if (codeFocus) {
         Gfx.stroke(fx, fy, fw, fh, CR * 0.8F, Gfx.withAlpha(ACC, 0.7F), 1.0F);
      }

      for (int d = 0; d < 5; d++) {
         float dx = fx + 12.0F + d * 26;
         String ch = d < codeText.length() ? String.valueOf(codeText.charAt(d)) : "";
         Gfx.rect(dx, fy + fh - 9.0F, 18.0F, 2.0F, 1.0F, d == codeText.length() && codeFocus ? ACC : Gfx.white(0.18F));
         if (!ch.isEmpty()) {
            Gfx.textCentered(Fonts.bold, 16.0F, dx + 9.0F, fy + fh / 2.0F - 2.0F, TXT, ch);
         }
      }

      if (click && overCode) {
         endConfigTyping();
         codeFocus = true;
         queryFocus = false;
         editing = null;
         clickedBox = true;
      }

      float lbx = fx + fw + 10.0F;
      boolean ready = codeText.length() == 5 && !Configs.busy;
      if (textButton("cfg.code", lbx, fy + 2.0F, 120.0F, 30.0F, "\ue0b2", "Load code", ready, mx, my, click && ready)) {
         codeFocus = false;
         Configs.loadCode(codeText, Configs.freeSlot());
         Sounds.tick();
      }

      float rbx = cx + cw - 14.0F - 150.0F;
      if (textButton("cfg.sharenow", rbx, fy + 2.0F, 150.0F, 30.0F, "\ue19e", "Share current", false, mx, my, click && !Configs.busy)) {
         Configs.share(-1);
         Sounds.tick();
      }

      float r2 = fy + fh + 10.0F;
      if (textButton("cfg.paste", fx, r2, 130.0F, 30.0F, "\ue0b2", "Paste code", true, mx, my, click && !Configs.busy)) {
         endConfigTyping();
         Configs.paste(class_310.method_1551().field_1774.method_1460());
         Sounds.tick();
      }

      if (textButton("cfg.copytext", fx + 140.0F, r2, 160.0F, 30.0F, "\ue19e", "Copy text code", false, mx, my, click)) {
         Configs.copyText();
         Sounds.tick();
      }

      String status = Configs.status;
      String info = status.isEmpty() ? "Enter a 5-digit code, or paste one (Ctrl+V or Paste code)" : status;
      int infoCol = status.isEmpty() ? TXT_MID : (Configs.statusError ? -1030310 : TXT);
      Gfx.textV(Fonts.semibold, 12.5F, fx, y + sh - 26.0F, infoCol, Gfx.ellipsize(Fonts.semibold, 12.0F, info, cw - 28.0F - 110.0F));
      String last = Configs.lastCode;
      if (!last.isEmpty()) {
         Gfx.textRight(Fonts.semibold, 11.0F, cx + cw - 14.0F, y + sh - 42.0F, TXT_DIM, "Your code");
         Gfx.textRight(Fonts.bold, 18.0F, cx + cw - 14.0F, y + sh - 22.0F, ACC, last);
      }

      y += sh;
      Gfx.popClip();
      if (clickL && !clickedBox && (codeFocus || renaming >= 0)) {
         endConfigTyping();
      }

      if (maxScroll > 0.0F) {
         float track = areaH - 16.0F;
         float bh = Math.max(28.0F, track * view / total);
         Gfx.rect(x + w - 13.0F, areaY + 8.0F, 3.0F, track, 1.5F, Gfx.white(0.04F));
         Gfx.rect(x + w - 13.0F, areaY + 8.0F + (track - bh) * (sc / maxScroll), 3.0F, bh, 1.5F, Gfx.white(0.22F));
      }
   }

   private static boolean textButton(String id, float x, float y, float w, float h, String ic, String label, boolean main, float mx, float my, boolean click) {
      boolean over = inside(mx, my, x, y, w, h);
      float hv = Anim.to("gui." + id, over ? 1.0F : 0.0F, 18.0F);
      float r = Math.min(h / 2.0F, CR * 0.8F);
      if (main) {
         Gfx.rectGrad(x, y, w, h, r, Gfx.withAlpha(Gfx.lerpColor(ACC, -1, 0.1F + 0.1F * hv), 1.0F), ACC, 0.0F, 1.0F);
      } else {
         Gfx.rect(x, y, w, h, r, Gfx.white(0.06F + 0.05F * hv));
      }

      int col = main ? ON_ACC : Gfx.lerpColor(TXT_MID, TXT, hv);
      float tw = Gfx.textW(Fonts.semibold, 12.5F, label) + 18.0F;
      float sx = x + (w - tw) / 2.0F;
      Gfx.icon(ic, 11.5F, sx + 6.0F, y + h / 2.0F, col);
      Gfx.textV(Fonts.semibold, 12.5F, sx + 18.0F, y + h / 2.0F, col, label);
      if (over) {
         hoverNow = id;
      }

      return over && click;
   }

   private static boolean iconButton(String id, float x, float y, float w, float h, String ic, float mx, float my, boolean click) {
      boolean over = inside(mx, my, x, y, w, h);
      float hv = Anim.to("gui." + id, over ? 1.0F : 0.0F, 18.0F);
      Gfx.rect(x, y, w, h, Math.min(h / 2.0F, CR * 0.8F), Gfx.white(0.06F + 0.05F * hv));
      Gfx.icon(ic, 12.0F, x + w / 2.0F, y + h / 2.0F, Gfx.lerpColor(TXT_DIM, -1030310, hv));
      if (over) {
         hoverNow = id;
      }

      return over && click;
   }

   private static void card(Module m, float x, float y, float w, float h, float mx, float my, boolean clickL, boolean clickR, boolean live) {
      boolean page = m == solo;
      boolean overHead = live && inside(mx, my, x, y, w, 58.0F);
      float hv = Anim.spring("gui.h." + m.id, overHead ? 1.0F : 0.0F, 18.0F);
      float on = Anim.spring("gui.on." + m.id, m.isEnabled() ? 1.0F : 0.0F, 18.0F);
      float ex = Math.max(0.0F, Anim.get("gui.ex." + m.id, 0.0F));
      box(x, y, w, h, CR, Math.max(hv, ex * 0.5F));
      if (on > 0.01F) {
         Gfx.rectGrad(x, y, w, h, CR, Gfx.withAlpha(ACC, 0.1F * on), Gfx.withAlpha(ACC, 0.0F), 1.0F, 0.0F);
      }

      if (overHead) {
         hoverNow = m;
      }

      float cy = y + 29.0F;
      float tw = 34.0F;
      float th = 15.0F;
      float tx = x + w - 16.0F - tw;
      float ty = cy - th / 2.0F;
      float move = 4.0F * on * (1.0F - on);
      Gfx.rect(tx, ty, tw, th, th / 2.0F, Gfx.black(0.22F + 0.05F * hv));
      if (on > 0.01F) {
         Gfx.feather(tx, ty, tw, th, th / 2.0F, Gfx.withAlpha(ACC, 0.3F * on), 6.0F);
         Gfx.rectGrad(tx, ty, tw, th, th / 2.0F, Gfx.withAlpha(Gfx.lerpColor(ACC, -16777216, 0.12F), on), Gfx.withAlpha(ACC, on), 1.0F, 0.0F);
      }

      float kr = 5.6F;
      float kw = kr * 2.0F + 6.0F * move;
      Gfx.rect(tx + 2.0F + (tw - 4.0F - kw) * on, cy - kr, kw, kr * 2.0F, kr, -723722);
      boolean waiting = binding == m;
      String bind = waiting ? "press a key" : (m.key < 0 ? "none" : keyName(m.key).toLowerCase(Locale.ROOT));
      float bw = Anim.spring("gui.bw." + m.id, Math.max(46.0F, Gfx.textW(Fonts.medium, 13.0F, bind) + 20.0F), 22.0F);
      float bh = 24.0F;
      float bx = tx - 12.0F - bw;
      boolean overBind = overHead && inside(mx, my, bx, cy - bh / 2.0F, bw, bh);
      float bhv = Anim.spring("gui.bh." + m.id, !overBind && !waiting ? 0.0F : 1.0F, 18.0F);
      float pulse = waiting ? 0.65F + 0.35F * (float)Math.sin(System.nanoTime() / 1.6E8) : 1.0F;
      Gfx.rect(bx, cy - bh / 2.0F, bw, bh, Math.min(bh / 2.0F, CR * 0.6F), Gfx.white(0.03F + 0.05F * bhv));
      Gfx.pushClip(bx, cy - bh / 2.0F, bw, bh);
      Gfx.textCentered(
         Fonts.medium,
         13.0F,
         bx + bw / 2.0F,
         cy,
         waiting ? Gfx.withAlpha(ACC, pulse) : Gfx.lerpColor(m.key < 0 ? Gfx.lerpColor(TXT_DIM, TXT_MID, 0.45F) : TXT_MID, TXT, bhv),
         bind
      );
      Gfx.popClip();
      boolean hasSettings = false;

      for (Setting st : m.settings) {
         if (st.isVisible()) {
            hasSettings = true;
            break;
         }
      }

      float gs = hasSettings && !page ? Math.max(hv, Math.min(1.0F, ex)) : 0.0F;
      float gx = bx - 20.0F + 12.0F * (1.0F - gs);
      boolean overGear = overHead && gs > 0.3F && inside(mx, my, gx - 13.0F, cy - 13.0F, 26.0F, 26.0F);
      float gh = Anim.spring("gui.gh." + m.id, overGear ? 1.0F : 0.0F, 18.0F);
      if (gs > 0.01F) {
         float ga = Gfx.alpha;
         Gfx.alpha = ga * gs;
         if (gh > 0.01F) {
            Gfx.circle(gx, cy, 10.0F + 3.0F * gh, Gfx.white(0.07F * gh));
         }

         Gfx.icon("\ue154", 13.0F + gh, gx, cy, Gfx.lerpColor(Gfx.lerpColor(TXT_DIM, TXT, gh), ACC, Math.min(1.0F, ex)));
         Gfx.alpha = ga;
      }

      float textMax = Math.max(20.0F, bx - 38.0F - (x + 17.0F));
      Gfx.textV(
         Fonts.semibold,
         15.5F,
         x + 17.0F,
         y + 20.0F,
         Gfx.lerpColor(Gfx.lerpColor(TXT_MID, TXT, 0.35F), TXT, Math.max(on, hv * 0.6F)),
         Gfx.ellipsize(Fonts.semibold, 15.5F, m.name, textMax)
      );
      if (m.description != null && !m.description.isEmpty()) {
         Gfx.textV(
            Fonts.medium,
            12.0F,
            x + 17.0F,
            y + 39.0F,
            Gfx.lerpColor(Gfx.lerpColor(TXT_DIM, TXT_MID, 0.8F), Gfx.lerpColor(TXT_MID, TXT, 0.3F), Math.max(on, hv)),
            Gfx.ellipsize(Fonts.medium, 12.0F, m.description, textMax)
         );
      }

      if (overHead) {
         hoveredModule = m;
         hint = overBind
            ? (waiting ? "Press a key to bind " + m.name + "  ·  Esc or Delete to clear" : "Click to change " + m.name + "'s key  ·  Right click to clear")
            : (
               page
                  ? m.description
                  : (
                     overGear
                        ? (expanded == m ? "Close " + m.name + "'s settings" : "Open " + m.name + "'s settings")
                        : "Click to turn " + m.name + (m.isEnabled() ? " off" : " on") + (hasSettings ? "  ·  Right click for settings" : "")
                  )
            );
      }

      boolean overSwitch = overHead && inside(mx, my, tx - 4.0F, ty - 6.0F, tw + 8.0F, th + 12.0F);
      if (overBind) {
         if (clickL) {
            binding = waiting ? null : m;
            bindingSetting = null;
            Sounds.tick();
            return;
         }

         if (clickR) {
            m.key = m == Modules.CLICK_GUI ? m.defaultKey : -1;
            binding = null;
            Sounds.tick();
            ConfigManager.save();
            return;
         }
      }

      if (!overHead || page || !hasSettings || !clickR && (!clickL || !overGear)) {
         if (overHead && clickL && (!page || overSwitch)) {
            if (m == Modules.CLICK_GUI) {
               Sounds.toggle(false);
               requestClose();
            } else {
               m.toggle();
               Sounds.toggle(m.isEnabled());
               Anim.set("gui.pr." + m.id, 1.0F);
               ConfigManager.save();
            }
         }
      } else {
         expanded = expanded == m ? null : m;
         dropdown = null;
         colorOpen = null;
         Sounds.tick();
      }

      if (h > 59.0F) {
         Gfx.pushClip(x, y + 58.0F, w, h - 58.0F);
         float ga = Gfx.alpha;
         float ea = Math.min(1.0F, ex);
         Gfx.alpha = ga * ea * ea;
         Gfx.line(x + 17.0F, y + 58.0F, x + w - 18.0F, y + 58.0F, Gfx.white(0.07F), 1.0F);
         float sy = y + 58.0F + 6.0F - (1.0F - ea) * 26.0F;
         boolean rows = live && expanded == m && my > y + 58.0F && my < y + h;

         for (Setting stx : m.settings) {
            if (stx.isVisible()) {
               float rh = rowHeight(stx);
               float seen = contentRect == null ? rh : Math.min(sy + rh, contentRect[1] + contentRect[3]) - Math.max(sy, contentRect[1]);
               Gfx.alpha = ga * ea * ea * Anim.clamp01(seen / Math.min(rh, 46.0F));
               sy = settingRow(stx, x, sy, w, mx, my, clickL, clickR, rows);
            }
         }

         Gfx.alpha = ga;
         Gfx.popClip();
      }
   }

   private static float settingsHeight(Module m, float w) {
      float h = 6.0F;

      for (Setting st : m.settings) {
         if (st.isVisible()) {
            h += rowHeight(st);
         }
      }

      return h + 8.0F;
   }

   private static float rowHeight(Setting st) {
      return switch (st.type) {
         case NUMBER -> 46.0F;
         case COLOR -> 34.0F + 96.0F * Anim.get("gui.cp." + st.hashCode(), 0.0F);
         default -> 34.0F;
      };
   }

   private static String defaultText(Setting st) {
      return (st.step >= 1.0F ? String.valueOf(Math.round(st.def)) : String.format(Locale.ROOT, "%.2f", st.def)) + st.suffixText();
   }

   private static float settingRow(Setting st, float x, float y, float w, float mx, float my, boolean clickL, boolean clickR, boolean live) {
      float h = st.type == Setting.Type.NUMBER ? 46.0F : 34.0F;
      boolean over = live && mx >= x && mx <= x + w && my >= y && my < y + h;
      float hv = Anim.to("gui.sh." + st.hashCode(), over ? 1.0F : 0.0F, 16.0F);
      int lc = Gfx.lerpColor(TXT_DIM, TXT, Math.max(0.68F, hv));
      float right = x + w - 18.0F;
      float fs = 15.0F;
      switch (st.type) {
         case NUMBER:
            Gfx.textV(Fonts.semibold, fs, x + 17.0F, y + 13.0F, lc, st.name);
            Gfx.textRight(Fonts.semibold, fs, right, y + 13.0F, TXT, st.display());
            float bxx = x + 17.0F;
            float bwx = right - bxx;
            float byx = y + 32.0F;
            float p = Anim.clamp01((st.value() - st.min) / Math.max(1.0E-6F, st.max - st.min));
            float pa = sliding == st ? p : Anim.to("gui.sl." + st.hashCode(), p, 20.0F);
            if (sliding == st) {
               Anim.set("gui.sl." + st.hashCode(), p);
            }

            Gfx.rect(bxx, byx - 2.0F, bwx, 4.0F, 2.0F, TRACK_OFF);
            Gfx.rect(bxx, byx - 2.0F, Math.max(4.0F, bwx * pa), 4.0F, 2.0F, ACC);
            float kr = 5.5F + 1.2F * Math.max(hv, sliding == st ? 1.0F : 0.0F);
            Gfx.circle(bxx + bwx * pa, byx, kr, -1);
            if (over && !Float.isNaN(st.def)) {
               hint = "Drag to change  ·  Right click to reset to " + defaultText(st);
            }

            if (over && clickL) {
               sliding = st;
               slideX0 = bxx;
               slideW = bwx;
               st.setValue(st.min + (st.max - st.min) * Anim.clamp01((mx - bxx) / bwx));
            }

            if (over && clickR && !Float.isNaN(st.def)) {
               st.reset();
               Sounds.tick();
               ConfigManager.save();
            }
            break;
         case COLOR:
            boolean openNow = colorOpen == st;
            float cp = Anim.to("gui.cp." + st.hashCode(), openNow ? 1.0F : 0.0F, 14.0F);
            Gfx.textV(Fonts.semibold, fs, x + 17.0F, y + h / 2.0F, lc, st.name);
            int c = st.color();
            float sz = 16.0F;
            float sxp = right - sz;
            float syp = y + (h - sz) / 2.0F;
            Gfx.rect(sxp, syp, sz, sz, 5.0F, c);
            Gfx.stroke(sxp, syp, sz, sz, 5.0F, Gfx.lerpColor(Gfx.white(0.2F), ACC, Math.max(cp, hv)), 1.0F);
            if (over && clickL) {
               colorOpen = openNow ? null : st;
            }

            if (cp > 0.01F) {
               picker(st, settingRef(st), x + 17.0F, y + h, w - 17.0F - 18.0F, cp, mx, my, clickL, live, st.display());
            }

            return y + h + 96.0F * cp;
         case BOOL:
            Gfx.textV(Fonts.semibold, fs, x + 17.0F, y + h / 2.0F, lc, st.name);
            float t = Anim.spring("gui.sw." + st.hashCode(), st.bool() ? 1.0F : 0.0F, 20.0F);
            float tw = 28.0F;
            float th = 16.0F;
            float txx = right - tw;
            float ty = y + (h - th) / 2.0F;
            Gfx.rect(txx, ty, tw, th, th / 2.0F, Gfx.lerpColor(TRACK_OFF, ACC, t));
            float kd = th - 5.0F;
            float kw = kd + 20.0F * t * (1.0F - t);
            Gfx.rect(txx + 2.5F + (tw - 5.0F - kw) * t, ty + 2.5F, kw, kd, kd / 2.0F, Gfx.lerpColor(Gfx.lerpColor(KNOB_OFF, -1, 0.5F), -723722, t));
            if (over && clickL) {
               st.toggle();
               Sounds.toggle(st.bool());
               ConfigManager.save();
            }
            break;
         case MODE:
            Gfx.textV(Fonts.semibold, fs, x + 17.0F, y + h / 2.0F, lc, st.name);
            String vxx = st.display().toUpperCase(Locale.ROOT);
            boolean isOpenx = dropdown == st;
            float vwx = Gfx.textW(Fonts.semibold, fs, vxx);
            Gfx.icon("\ue06d", 11.0F, right - 5.0F, y + h / 2.0F, isOpenx ? ACC : Gfx.lerpColor(TXT_DIM, TXT, hv));
            Gfx.textRight(Fonts.semibold, fs, right - 16.0F, y + h / 2.0F, TXT, vxx);
            if (over) {
               hint = "Click to pick  ·  Right click for the previous one";
            }

            if (over && clickL) {
               if (isOpenx) {
                  dropdown = null;
               } else {
                  dropdown = st;
                  float ww = 0.0F;

                  for (String o : st.modes) {
                     ww = Math.max(ww, Gfx.textW(Fonts.semibold, 16.0F, o.toUpperCase(Locale.ROOT)));
                  }

                  dropW = Math.max(134.0F, ww + 36.0F);
                  dropX = right - 16.0F - vwx - 6.0F;
                  dropY = y + h - 2.0F;
                  Anim.set("gui.drop", 0.0F);
               }

               Sounds.tick();
            }

            if (over && clickR) {
               st.cycle(-1);
               Sounds.tick();
               ConfigManager.save();
            }
            break;
         case TEXT:
            boolean ed = editing == st;
            if (ed && clickL && !over) {
               editing = null;
               ConfigManager.save();
               ed = false;
            }

            Gfx.textV(Fonts.semibold, fs, x + 17.0F, y + h / 2.0F, lc, st.name);
            float fw = Math.min(180.0F, w * 0.42F);
            float fh = h - 8.0F;
            float fx = right - fw;
            float fy = y + 4.0F;
            float ea = Anim.to("gui.tx." + st.hashCode(), ed ? 1.0F : 0.0F, 16.0F);
            Gfx.rect(
               fx,
               fy,
               fw,
               fh,
               7.0F,
               Gfx.lerpColor(
                  Gfx.withAlpha(Gfx.lerpColor(PANEL_BG, -16777216, 0.2F), 0.9F),
                  Gfx.withAlpha(Gfx.lerpColor(PANEL_BG, -16777216, 0.3F), 0.95F),
                  Math.max(ea, hv * 0.5F)
               )
            );
            Gfx.stroke(fx, fy, fw, fh, 7.0F, Gfx.lerpColor(Gfx.white(0.06F), ACC, ea), 1.0F);
            String vx = st.text();
            Gfx.pushClip(fx + 4.0F, fy, fw - 8.0F, fh);
            float vw = Gfx.textW(Fonts.semibold, 14.0F, vx);
            float tx = Math.min(fx + 8.0F, fx + fw - 10.0F - vw);
            Gfx.textV(Fonts.semibold, 14.0F, tx, y + h / 2.0F, TXT, vx);
            if (ed && System.currentTimeMillis() / 500L % 2L == 0L) {
               Gfx.rect(tx + vw + 1.0F, fy + 5.0F, 1.3F, fh - 10.0F, 0.5F, TXT);
            }

            Gfx.popClip();
            if (over && clickL) {
               editing = st;
               queryFocus = false;
            }
            break;
         case ACTION:
            float bx = x + 17.0F;
            float bw = right - bx;
            float bh = h - 8.0F;
            float by = y + 4.0F;
            Gfx.rect(bx, by, bw, bh, 8.0F, Gfx.lerpColor(TRACK_OFF, ACC, hv));
            Gfx.textCentered(Fonts.semibold, fs, bx + bw / 2.0F, y + h / 2.0F, Gfx.lerpColor(TXT_MID, ON_ACC, hv), st.name);
            if (over && clickL) {
               st.run();
               Sounds.tick();
               ConfigManager.save();
            }
            break;
         case KEY:
            Gfx.textV(Fonts.semibold, fs, x + 17.0F, y + h / 2.0F, lc, st.name);
            boolean waiting = bindingSetting == st;
            String v = "[" + (waiting ? "..." : (st.keyCode() < 0 ? "NONE" : keyName(st.keyCode()).toUpperCase(Locale.ROOT))) + "]";
            float pulse = waiting ? 0.55F + 0.45F * (float)Math.sin(System.nanoTime() / 1.6E8) : 1.0F;
            Gfx.textRight(Fonts.semibold, fs, right, y + h / 2.0F, Gfx.withAlpha(waiting ? ACC : TXT, pulse), v);
            if (over) {
               hint = waiting ? "Press any key  ·  Esc or Delete to clear" : "Click, then press any key  ·  Right click to clear";
            }

            if (over && clickL) {
               bindingSetting = waiting ? null : st;
               binding = null;
            }

            if (over && clickR) {
               st.setKey(-1);
               bindingSetting = null;
               Sounds.tick();
               ConfigManager.save();
            }
            break;
         case LIST:
            Gfx.textV(Fonts.semibold, fs, x + 17.0F, y + h / 2.0F, lc, st.name);
            boolean isOpen = listOpen == st;
            Gfx.icon("\ue06f", 11.0F, right - 4.0F, y + h / 2.0F, isOpen ? ACC : Gfx.lerpColor(TXT_DIM, TXT, hv));
            Gfx.textRight(Fonts.semibold, 14.5F, right - 16.0F, y + h / 2.0F, TXT, st.display());
            if (over) {
               hint = "Click to pick "
                  + (st.listKind == Setting.ListKind.MOBS ? "mobs" : (st.listKind == Setting.ListKind.STORAGE ? "storage blocks" : "blocks"))
                  + " and their colours";
            }

            if (over && clickL) {
               if (isOpen) {
                  closeList();
               } else {
                  openList(st, x + w + 12.0F, y, x);
               }

               Sounds.tick();
            }
      }

      return y + h;
   }

   private static void dropdownPopup(float mx, float my, boolean clickL) {
      Setting st = dropdown;
      if (st != null && expanded != null && expanded.settings.contains(st) && st.isVisible()) {
         float pa = Anim.spring("gui.drop", 1.0F, 24.0F);
         int n = st.modes.length;
         float DROP_ROW = Math.min(32.0F, (ImGui.getIO().getDisplaySizeY() / s - 18.0F) / (n + 1));
         float h = DROP_ROW * (n + 1) + 6.0F;
         float x = dropX;
         float y = dropY;
         float uh = ImGui.getIO().getDisplaySizeY() / s;
         if (y + h > uh - 6.0F) {
            y = Math.max(6.0F, uh - 6.0F - h);
         }

         dropRect = new float[]{x, y, dropW, h};
         float sa = Gfx.alpha;
         Gfx.alpha = sa * pa;
         float yy = y - (1.0F - pa) * 14.0F;
         Gfx.shadow(x, yy, dropW, h, 6.0F, 16.0F, 0.35F);
         Gfx.rect(x, yy, dropW, h, 6.0F, Gfx.withAlpha(POP_BG, 0.97F));
         float ry = yy + 3.0F;
         Gfx.textV(Fonts.semibold, 16.0F, x + 7.0F, ry + DROP_ROW / 2.0F, TXT, st.display().toUpperCase(Locale.ROOT));
         Gfx.rect(x + 1.0F, ry + DROP_ROW - 2.0F, dropW - 2.0F, 2.0F, 1.0F, ACC);
         ry += DROP_ROW;

         for (int i = 0; i < n; i++) {
            boolean over = inside(mx, my, x, ry, dropW, DROP_ROW);
            float hv = Anim.to("gui.dd." + st.hashCode() + "." + i, over ? 1.0F : 0.0F, 18.0F);
            if (hv > 0.01F) {
               Gfx.rect(x + 3.0F, ry + 1.0F, dropW - 6.0F, DROP_ROW - 2.0F, 4.0F, Gfx.white(0.06F * hv));
            }

            boolean cur = st.mode() == i;
            Gfx.textV(Fonts.semibold, 16.0F, x + 7.0F, ry + DROP_ROW / 2.0F, cur ? ACC : Gfx.lerpColor(TXT_MID, TXT, hv), st.modes[i].toUpperCase(Locale.ROOT));
            if (over && clickL) {
               st.cycle(i - st.mode());
               dropdown = null;
               Sounds.tick();
               ConfigManager.save();
            }

            ry += DROP_ROW;
         }

         Gfx.alpha = sa;
      } else {
         dropdown = null;
         dropRect = null;
      }
   }

   private static ClickGui.ColorRef settingRef(Setting st) {
      return new ClickGui.ColorRef() {
         @Override
         public int get() {
            return st.color();
         }

         @Override
         public void set(int rgb) {
            st.setColor(rgb);
         }
      };
   }

   private static float[] hsvOf(Object key, int color) {
      int rgb = color & 16777215;
      float[] v = HSV.get(key);
      if (v == null || (int)v[3] != rgb) {
         float[] hsb = Color.RGBtoHSB(rgb >> 16 & 0xFF, rgb >> 8 & 0xFF, rgb & 0xFF, null);
         float hue = v != null && hsb[1] < 0.001F ? v[0] : hsb[0];
         v = new float[]{hue, hsb[1], hsb[2], rgb};
         HSV.put(key, v);
      }

      return v;
   }

   private static boolean pickAlive() {
      return pickKey instanceof Setting st ? colorOpen == st : listOpen != null && listColorId != null && listKey(listColorId).equals(pickKey);
   }

   private static void applyPick(float mx, float my) {
      float[] v = hsvOf(pickKey, pickRef.get());
      if (pickMode == 1) {
         v[1] = Anim.clamp01((mx - pickX0) / pickW);
         v[2] = 1.0F - Anim.clamp01((my - pickY0) / pickH);
      } else {
         v[0] = Anim.clamp01((mx - pickX0) / pickW) * 0.9999F;
      }

      int rgb = Color.HSBtoRGB(v[0], v[1], v[2]) & 16777215;
      v[3] = rgb;
      pickRef.set(rgb);
   }

   private static void picker(
      Object key, ClickGui.ColorRef ref, float px, float y, float pw, float cp, float mx, float my, boolean clickL, boolean live, String valueText
   ) {
      float sa = Gfx.alpha;
      Gfx.alpha = sa * cp;
      int color = ref.get() | 0xFF000000;
      float[] v = hsvOf(key, color);
      float sqY = y + 4.0F;
      float sqH = 62.0F;
      float hueY = sqY + sqH + 8.0F;
      float hueH = 9.0F;
      int pure = Color.HSBtoRGB(v[0], 1.0F, 1.0F) | 0xFF000000;
      Gfx.dl.addRectFilledMultiColor(Gfx.X(px), Gfx.Y(sqY), Gfx.X(px + pw), Gfx.Y(sqY + sqH), Gfx.im(-1), Gfx.im(pure), Gfx.im(pure), Gfx.im(-1));
      Gfx.dl.addRectFilledMultiColor(Gfx.X(px), Gfx.Y(sqY), Gfx.X(px + pw), Gfx.Y(sqY + sqH), Gfx.im(0), Gfx.im(0), Gfx.im(-16777216), Gfx.im(-16777216));
      Gfx.stroke(px, sqY, pw, sqH, 3.0F, Gfx.white(0.12F), 1.0F);
      float kx = px + v[1] * pw;
      float ky = sqY + (1.0F - v[2]) * sqH;
      Gfx.circle(kx, ky, 4.5F, -1);
      Gfx.circle(kx, ky, 3.0F, color);
      int[] hues = new int[]{-65536, -256, -16711936, -16711681, -16776961, -65281, -65536};
      float seg = pw / 6.0F;

      for (int i = 0; i < 6; i++) {
         Gfx.dl
            .addRectFilledMultiColor(
               Gfx.X(px + i * seg),
               Gfx.Y(hueY),
               Gfx.X(px + (i + 1) * seg + (i < 5 ? 0.5F : 0.0F)),
               Gfx.Y(hueY + hueH),
               Gfx.im(hues[i]),
               Gfx.im(hues[i + 1]),
               Gfx.im(hues[i + 1]),
               Gfx.im(hues[i])
            );
      }

      Gfx.stroke(px, hueY, pw, hueH, 2.0F, Gfx.white(0.12F), 1.0F);
      float hx = px + v[0] * pw;
      Gfx.rect(hx - 2.0F, hueY - 2.0F, 4.0F, hueH + 4.0F, 2.0F, -1);
      Gfx.textV(Fonts.semibold, 12.0F, px, hueY + hueH + 9.0F, TXT_DIM, "Drag to pick");
      Gfx.textRight(Fonts.semibold, 12.0F, px + pw, hueY + hueH + 9.0F, TXT, valueText);
      Gfx.alpha = sa;
      if (live && cp > 0.9F && clickL && pickRef == null) {
         if (mx >= px && mx <= px + pw && my >= sqY && my <= sqY + sqH) {
            pickKey = key;
            pickRef = ref;
            pickMode = 1;
            pickX0 = px;
            pickY0 = sqY;
            pickW = pw;
            pickH = sqH;
         } else if (mx >= px && mx <= px + pw && my >= hueY - 3.0F && my <= hueY + hueH + 3.0F) {
            pickKey = key;
            pickRef = ref;
            pickMode = 2;
            pickX0 = px;
            pickY0 = hueY;
            pickW = pw;
            pickH = hueH;
         }

         if (pickRef != null) {
            applyPick(mx, my);
         }
      }
   }

   private static void openList(Setting st, float ax, float ay, float leftX) {
      listOpen = st;
      listAX = ax;
      listAY = ay;
      listLeftX = leftX;
      search = "";
      searchFocus = false;
      onlySelected = false;
      listScroll = 0.0F;
      listColorId = null;
      listDrag = false;
      listMoved = false;
      Anim.set("gui.list", 0.0F);
   }

   private static void closeList() {
      listOpen = null;
      listRect = null;
      searchFocus = false;
      listColorId = null;
      if (pickKey instanceof String) {
         pickKey = null;
         pickRef = null;
      }
   }

   private static String listKey(String id) {
      return "list:" + System.identityHashCode(listOpen) + ":" + id;
   }

   private static ClickGui.ColorRef listRef(Setting st, String id) {
      return new ClickGui.ColorRef() {
         @Override
         public int get() {
            return st.selection().getOrDefault(id, -1);
         }

         @Override
         public void set(int rgb) {
            Map<String, Integer> m = new LinkedHashMap<>(st.selection());
            if (m.containsKey(id)) {
               m.put(id, rgb | 0xFF000000);
               st.setSelection(m);
            }
         }
      };
   }

   private static void listPopup(float mx, float my, boolean clickL, float uw, float uh) {
      Setting st = listOpen;
      if (st == null) {
         listRect = null;
      } else {
         float pa = Anim.spring("gui.list", 1.0F, 18.0F);
         if (listDrag) {
            if (!ImGui.isMouseDown(0)) {
               listDrag = false;
            } else {
               listAX = mx - listGrabX;
               listAY = my - listGrabY;
               listMoved = true;
            }
         }

         float px;
         float py;
         if (listMoved) {
            px = listAX;
            py = listAY;
         } else {
            px = listAX < 0.0F ? (uw - 260.0F) / 2.0F : listAX;
            if (listAX >= 0.0F && px + 260.0F > uw - 6.0F) {
               px = listLeftX - 12.0F - 260.0F;
            }

            py = listAY < 0.0F ? (uh - 400.0F) / 2.0F : listAY - 12.0F;
         }

         px = Math.max(6.0F, Math.min(uw - 260.0F - 6.0F, px));
         py = Math.max(6.0F, Math.min(uh - 400.0F - 6.0F, py));
         if (listMoved) {
            listAX = px;
            listAY = py;
         }

         listRect = new float[]{px, py, 260.0F, 400.0F};
         if (clickL && !listDrag && inside(mx, my, px, py, 230.0F, 32.0F)) {
            listDrag = true;
            listGrabX = mx - px;
            listGrabY = my - py;
         }

         py += (1.0F - pa) * 34.0F;
         float sa = vis * pa;
         Gfx.alpha = sa;
         float pr = Math.max(8.0F, R * 0.8F);
         int tint = Glass.tint();
         int body = Gfx.withAlpha(Gfx.lerpColor(tint, PANEL_BG, 0.35F), 0.97F);
         Gfx.softFill(px, py, 260.0F, 400.0F, pr, body, body, 14.0F);
         Gfx.rectGrad(px, py, 260.0F, 60.0F, pr, Gfx.withAlpha(ACC, 0.1F), Gfx.withAlpha(ACC, 0.0F), 0.0F, 1.0F);
         Map<String, Integer> sel = st.selection();
         boolean blocks = st.listKind != Setting.ListKind.MOBS;
         Gfx.textV(Fonts.bold, 15.0F, px + 16.0F, py + 21.0F, TXT, st.name);
         float cw = Gfx.textW(Fonts.semibold, 11.0F, sel.size() + " selected") + 14.0F;
         float chx = px + 16.0F + Gfx.textW(Fonts.bold, 15.0F, st.name) + 8.0F;
         Gfx.rect(chx, py + 13.0F, cw, 16.0F, 8.0F, Gfx.withAlpha(ACC, 0.16F));
         Gfx.textCentered(Fonts.semibold, 11.0F, chx + cw / 2.0F, py + 21.0F, Gfx.lerpColor(ACC, -1, 0.35F), sel.size() + " selected");
         float cxX = px + 260.0F - 20.0F;
         float cxY = py + 21.0F;
         boolean overX = Math.hypot(mx - cxX, my - cxY) < 11.0;
         float xh = Anim.to("gui.list.x", overX ? 1.0F : 0.0F, 16.0F);
         if (xh > 0.01F) {
            Gfx.circle(cxX, cxY, 11.0F, Gfx.white(0.07F * xh));
         }

         Gfx.icon("\ue1b2", 12.0F, cxX, cxY, Gfx.lerpColor(TXT_DIM, TXT, xh));
         if (overX) {
            hoverNow = "list.x";
         }

         if (overX && clickL) {
            closeList();
            Sounds.tick();
            Gfx.alpha = 1.0F;
         } else {
            float sx = px + 12.0F;
            float sy = py + 38.0F;
            float sW = 236.0F;
            float sH = 28.0F;
            boolean overS = inside(mx, my, sx, sy, sW, sH);
            float sf = Anim.to("gui.list.sf", searchFocus ? 1.0F : 0.0F, 14.0F);
            box(sx, sy, sW, sH, sH / 2.0F, overS ? 1.0F : 0.0F);
            if (sf > 0.01F) {
               Gfx.feather(sx, sy, sW, sH, sH / 2.0F, Gfx.withAlpha(ACC, 0.22F * sf), 6.0F);
            }

            Gfx.icon("\ue151", 11.0F, sx + 13.0F, sy + sH / 2.0F, Gfx.lerpColor(TXT_DIM, ACC, sf));
            Gfx.pushClip(sx + 22.0F, sy, sW - 28.0F, sH);
            if (search.isEmpty() && !searchFocus) {
               Gfx.textV(Fonts.semibold, 12.5F, sx + 24.0F, sy + sH / 2.0F, TXT_DIM, blocks ? "Search blocks..." : "Search mobs...");
            } else {
               float tw = Gfx.textW(Fonts.semibold, 12.5F, search);
               float tx = Math.min(sx + 24.0F, sx + sW - 8.0F - tw);
               Gfx.textV(Fonts.semibold, 12.5F, tx, sy + sH / 2.0F, TXT, search);
               if (searchFocus && System.currentTimeMillis() / 500L % 2L == 0L) {
                  Gfx.rect(tx + tw + 1.0F, sy + 6.0F, 1.2F, sH - 12.0F, 0.5F, TXT);
               }
            }

            Gfx.popClip();
            if (clickL) {
               searchFocus = overS;
               if (overS) {
                  queryFocus = false;
               }
            }

            float tby = py + 72.0F;
            float tabH = 24.0F;
            float tabW = 116.0F;
            box(px + 12.0F, tby, 236.0F, tabH, tabH / 2.0F, 0.0F);
            float slide = Anim.to("gui.list.tab", onlySelected ? 1.0F : 0.0F, 18.0F);
            float pillX = px + 14.0F + slide * tabW;
            Gfx.feather(pillX, tby + 2.0F, tabW - 2.0F, tabH - 4.0F, (tabH - 4.0F) / 2.0F, Gfx.withAlpha(ACC, 0.3F), 6.0F);
            Gfx.rectGrad(pillX, tby + 2.0F, tabW - 2.0F, tabH - 4.0F, (tabH - 4.0F) / 2.0F, Gfx.lerpColor(ACC, -1, 0.12F), ACC, 0.0F, 1.0F);

            for (int i = 0; i < 2; i++) {
               float txx = px + 14.0F + i * tabW;
               boolean ov = inside(mx, my, txx, tby, tabW, tabH);
               float on = i == 1 ? slide : 1.0F - slide;
               float th = Anim.to("gui.list.tab" + i, ov ? 1.0F : 0.0F, 16.0F);
               Gfx.textCentered(
                  Fonts.semibold,
                  12.0F,
                  txx + tabW / 2.0F,
                  tby + tabH / 2.0F,
                  Gfx.lerpColor(Gfx.lerpColor(TXT_MID, TXT, th), ON_ACC, on),
                  i == 0 ? "All" : "Selected (" + sel.size() + ")"
               );
               if (ov) {
                  hoverNow = "list.tab" + i;
               }

               if (ov && clickL && onlySelected != (i == 1)) {
                  onlySelected = i == 1;
                  listScroll = 0.0F;
                  Sounds.tick();
               }
            }

            List<Lists.Entry> all = Lists.entries(st.listKind);
            String q = search.trim().toLowerCase(Locale.ROOT);
            List<Lists.Entry> shown = new ArrayList<>();

            for (Lists.Entry en : all) {
               if ((!onlySelected || sel.containsKey(en.id())) && (q.isEmpty() || en.lower().contains(q))) {
                  shown.add(en);
               }
            }

            if (listColorId != null && !sel.containsKey(listColorId)) {
               listColorId = null;
            }

            float cpa = Anim.to("gui.listcp", listColorId != null ? 1.0F : 0.0F, 16.0F);
            float footerH = 34.0F;
            float pickArea = 120.0F * cpa;
            float ly = py + 104.0F;
            float lh = 296.0F - footerH - pickArea - 6.0F;
            float total = shown.size() * 24.0F;
            float maxScroll = Math.max(0.0F, total - lh);
            boolean overL = inside(mx, my, px, ly, 260.0F, lh);
            if (overL) {
               float wheel = ImGui.getIO().getMouseWheel();
               if (wheel != 0.0F) {
                  listScroll -= wheel * 24.0F * 3.0F;
               }
            }

            listScroll = Math.max(0.0F, Math.min(maxScroll, listScroll));
            Gfx.pushClip(px + 4.0F, ly, 252.0F, lh);
            int first = (int)(listScroll / 24.0F);
            int last = Math.min(shown.size(), first + (int)(lh / 24.0F) + 2);

            for (int i = first; i < last; i++) {
               Lists.Entry enx = shown.get(i);
               float ry = ly + i * 24.0F - listScroll;
               boolean selNow = sel.containsKey(enx.id());
               boolean ovx = overL && my >= ry && my < ry + 24.0F;
               float rh = Anim.to("gui.list.r." + enx.id(), ovx ? 1.0F : 0.0F, 18.0F);
               float rs = Anim.to("gui.list.s." + enx.id(), selNow ? 1.0F : 0.0F, 16.0F);
               if (rs > 0.01F) {
                  Gfx.rectGrad(px + 6.0F, ry + 1.0F, 248.0F, 22.0F, 7.0F, Gfx.withAlpha(ACC, 0.13F * rs), Gfx.withAlpha(ACC, 0.02F * rs), 1.0F, 0.0F);
               }

               if (rh > 0.01F) {
                  Gfx.rect(px + 6.0F, ry + 1.0F, 248.0F, 22.0F, 7.0F, Gfx.white(0.05F * rh));
               }

               if (ovx) {
                  hoverNow = "list.r." + enx.id();
               }

               int tex = blocks ? ItemIcons.forBlock((class_2248)enx.obj()) : ItemIcons.forEntity((class_1299<?>)enx.obj());
               if (tex != 0) {
                  Gfx.image(tex, px + 13.0F, ry + 4.0F, 16.0F, 16.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, -1);
               } else {
                  Gfx.icon(blocks ? "\ue061" : "\ue0e5", 11.0F, px + 21.0F, ry + 12.0F, TXT_DIM);
               }

               Gfx.textV(
                  Fonts.semibold,
                  13.0F,
                  px + 36.0F + 2.0F * rh,
                  ry + 12.0F,
                  Gfx.lerpColor(Gfx.lerpColor(TXT_MID, TXT, rh), TXT, rs),
                  Gfx.ellipsize(Fonts.semibold, 13.0F, enx.name(), 168.0F)
               );
               float cbx = px + 260.0F - 28.0F;
               float cby = ry + 5.0F;
               Gfx.rect(cbx, cby, 14.0F, 14.0F, 5.0F, Gfx.white(0.08F + 0.05F * rh));
               if (rs > 0.01F) {
                  float k = 0.6F + 0.4F * Anim.easeOutCubic(rs);
                  float cs = 14.0F * k;
                  Gfx.alpha = sa * rs;
                  Gfx.feather(cbx + 7.0F - cs / 2.0F, cby + 7.0F - cs / 2.0F, cs, cs, 5.0F * k, Gfx.withAlpha(ACC, 0.3F), 4.0F);
                  Gfx.rectGrad(cbx + 7.0F - cs / 2.0F, cby + 7.0F - cs / 2.0F, cs, cs, 5.0F * k, Gfx.lerpColor(ACC, -1, 0.15F), ACC, 0.0F, 1.0F);
                  Gfx.icon("\ue06c", 9.0F * k, cbx + 7.0F, cby + 7.0F, ON_ACC);
                  Gfx.alpha = sa;
               }

               boolean overSw = false;
               if (selNow) {
                  float swx = cbx - 22.0F;
                  boolean editingThis = enx.id().equals(listColorId);
                  overSw = ovx && mx >= swx - 3.0F && mx <= swx + 17.0F;
                  int sw = sel.get(enx.id()) | 0xFF000000;
                  if (editingThis || overSw) {
                     Gfx.feather(swx, cby, 14.0F, 14.0F, 7.0F, Gfx.withAlpha(editingThis ? ACC : sw, 0.45F), 5.0F);
                  }

                  Gfx.circle(swx + 7.0F, cby + 7.0F, 7.0F, sw);
                  if (editingThis) {
                     Gfx.stroke(swx - 1.5F, cby - 1.5F, 17.0F, 17.0F, 8.5F, ACC, 1.2F);
                  }
               }

               if (ovx) {
                  hint = selNow ? "Click to remove  ·  Click the colour square to change its colour" : "Click to add " + enx.name();
               }

               if (ovx && clickL) {
                  if (overSw) {
                     listColorId = enx.id().equals(listColorId) ? null : enx.id();
                     Sounds.tick();
                  } else {
                     Map<String, Integer> m = new LinkedHashMap<>(sel);
                     if (selNow) {
                        m.remove(enx.id());
                        if (enx.id().equals(listColorId)) {
                           listColorId = null;
                        }
                     } else {
                        m.put(enx.id(), Lists.defaultColor(st.listKind, enx.obj()));
                     }

                     st.setSelection(m);
                     sel = st.selection();
                     Sounds.toggle(!selNow);
                     ConfigManager.save();
                  }
               }
            }

            if (shown.isEmpty()) {
               Gfx.textCentered(Fonts.semibold, 13.0F, px + 130.0F, ly + 20.0F, TXT_DIM, onlySelected ? "Nothing selected yet" : "No matches");
            }

            Gfx.popClip();
            if (maxScroll > 0.0F) {
               float bh = Math.max(20.0F, lh * lh / total);
               float by = ly + (lh - bh) * (listScroll / maxScroll);
               Gfx.rect(px + 260.0F - 7.0F, by, 3.0F, bh, 1.5F, Gfx.white(overL ? 0.22F : 0.12F));
            }

            Gfx.rectGrad(
               px + 4.0F,
               ly,
               252.0F,
               10.0F,
               0.0F,
               Gfx.withAlpha(Gfx.lerpColor(tint, PANEL_BG, 0.35F), 0.9F),
               Gfx.withAlpha(Gfx.lerpColor(tint, PANEL_BG, 0.35F), 0.0F),
               0.0F,
               1.0F
            );
            Gfx.rectGrad(
               px + 4.0F,
               ly + lh - 10.0F,
               252.0F,
               10.0F,
               0.0F,
               Gfx.withAlpha(Gfx.lerpColor(tint, PANEL_BG, 0.35F), 0.0F),
               Gfx.withAlpha(Gfx.lerpColor(tint, PANEL_BG, 0.35F), 0.9F),
               0.0F,
               1.0F
            );
            if (cpa > 0.01F && listColorId != null) {
               String id = listColorId;
               float yy = ly + lh + 6.0F;
               String name = id;

               for (Lists.Entry enxx : all) {
                  if (enxx.id().equals(id)) {
                     name = enxx.name();
                     break;
                  }
               }

               Gfx.alpha = sa * cpa;
               Gfx.textV(Fonts.semibold, 12.5F, px + 14.0F, yy + 8.0F, TXT, Gfx.ellipsize(Fonts.semibold, 12.5F, "Colour: " + name, 232.0F));
               Gfx.alpha = sa;
               ClickGui.ColorRef ref = listRef(st, id);
               picker(listKey(id), ref, px + 14.0F, yy + 14.0F, 232.0F, cpa, mx, my, clickL, true, String.format(Locale.ROOT, "#%06X", ref.get() & 16777215));
            }

            float fy = py + 400.0F - footerH + 3.0F;
            String[] labels = new String[]{"Add shown", "Clear all", "Default"};
            float bw = 74.666664F;
            float bH = 26.0F;

            for (int i = 0; i < 3; i++) {
               float bx = px + 12.0F + i * (bw + 6.0F);
               boolean ovxx = inside(mx, my, bx, fy, bw, bH);
               float bh = Anim.to("gui.list.b" + i, ovxx ? 1.0F : 0.0F, 16.0F);
               box(bx, fy, bw, bH, bH / 2.0F, bh);
               if (bh > 0.01F) {
                  Gfx.alpha = sa * bh;
                  Gfx.feather(bx, fy, bw, bH, bH / 2.0F, Gfx.withAlpha(ACC, 0.28F), 6.0F);
                  Gfx.rectGrad(bx, fy, bw, bH, bH / 2.0F, Gfx.lerpColor(ACC, -1, 0.12F), ACC, 0.0F, 1.0F);
                  Gfx.alpha = sa;
               }

               if (ovxx) {
                  hoverNow = "list.b" + i;
               }

               Gfx.textCentered(Fonts.semibold, 12.0F, bx + bw / 2.0F, fy + bH / 2.0F, Gfx.lerpColor(TXT_MID, ON_ACC, bh), labels[i]);
               if (ovxx) {
                  hint = i == 0
                     ? "Adds everything in the list above (up to 300, search first to narrow it)"
                     : (i == 1 ? "Removes everything" : "Back to the default selection");
               }

               if (ovxx && clickL) {
                  if (i == 0) {
                     Map<String, Integer> m = new LinkedHashMap<>(sel);
                     int added = 0;

                     for (Lists.Entry enxxx : shown) {
                        if (added >= 300) {
                           break;
                        }

                        if (m.putIfAbsent(enxxx.id(), Lists.defaultColor(st.listKind, enxxx.obj())) == null) {
                           added++;
                        }
                     }

                     st.setSelection(m);
                  } else if (i == 1) {
                     st.setSelection(new LinkedHashMap<>());
                     listColorId = null;
                  } else {
                     st.resetSelection();
                     listColorId = null;
                  }

                  Sounds.tick();
                  ConfigManager.save();
               }
            }

            Gfx.alpha = 1.0F;
         }
      }
   }

   private static void footer(float uw, float uh) {
      if (binding != null || bindingSetting != null || Settings.menuHints) {
         Gfx.alpha = vis;
         String t = binding != null
            ? "Press a key to bind " + binding.name + "  ·  Esc or Delete to clear"
            : (
               bindingSetting != null
                  ? "Press any key  ·  Esc or Delete to clear"
                  : (
                     hint != null
                        ? hint
                        : (hoveredModule != null ? hoveredModule.description : "Click a module to turn it on or off  ·  Right click for its settings")
                  )
            );
         float fs = 13.0F;
         float w = Gfx.textW(Fonts.semibold, fs, t) + 34.0F;
         float h = 30.0F;
         float hotbar = class_310.method_1551().method_22683().method_4495() * 22.0F / s;
         float x = (uw - w) / 2.0F;
         float y = uh - hotbar - h - 10.0F;
         if (binding != null
            || bindingSetting != null
            || dropdown == null
               && (
                  panelRect == null
                     || !(x < panelRect[0] + panelRect[2])
                     || !(x + w > panelRect[0])
                     || !(y < panelRect[1] + panelRect[3])
                     || !(y + h > panelRect[1])
               )) {
            Glass.menu(x, y, w, h, CR, false);
            Gfx.textCentered(Fonts.semibold, fs, uw / 2.0F, y + h / 2.0F, hoveredModule == null && hint == null ? TXT_MID : TXT, t);
            Gfx.alpha = 1.0F;
         }
      }
   }

   private static boolean inside(float[] r, float x, float y) {
      return r != null && x >= r[0] && x <= r[0] + r[2] && y >= r[1] && y <= r[1] + r[3];
   }

   private static boolean inside(float mx, float my, float x, float y, float w, float h) {
      return mx >= x && mx <= x + w && my >= y && my <= y + h;
   }

   public static String keyName(int key) {
      if (key < 0) {
         return "None";
      } else if (Binds.isMouse(key)) {
         int b = key - 1000;

         return switch (b) {
            case 0 -> "LMB";
            case 1 -> "RMB";
            case 2 -> "MMB";
            default -> "Mouse " + (b + 1);
         };
      } else {
         if (key >= 32 && key <= 162 && GLFW.glfwGetKeyScancode(key) > 0) {
            String n = GLFW.glfwGetKeyName(key, 0);
            if (n != null && !n.isBlank()) {
               return n.toUpperCase(Locale.ROOT);
            }
         }

         if (key >= 290 && key <= 314) {
            return "F" + (key - 290 + 1);
         } else if (key >= 320 && key <= 329) {
            return "Num " + (key - 320);
         } else {
            return switch (key) {
               case 32 -> "Space";
               case 96 -> "`";
               case 161 -> "World 1";
               case 162 -> "World 2";
               case 256 -> "Esc";
               case 257 -> "Enter";
               case 258 -> "Tab";
               case 259 -> "Backspace";
               case 260 -> "Insert";
               case 261 -> "Delete";
               case 262 -> "Right";
               case 263 -> "Left";
               case 264 -> "Down";
               case 265 -> "Up";
               case 266 -> "PgUp";
               case 267 -> "PgDn";
               case 268 -> "Home";
               case 269 -> "End";
               case 280 -> "Caps";
               case 281 -> "ScrLk";
               case 282 -> "NumLk";
               case 283 -> "PrtSc";
               case 284 -> "Pause";
               case 330 -> "Num .";
               case 331 -> "Num /";
               case 332 -> "Num *";
               case 333 -> "Num -";
               case 334 -> "Num +";
               case 335 -> "Num Enter";
               case 336 -> "Num =";
               case 340 -> "LShift";
               case 341 -> "LCtrl";
               case 342 -> "LAlt";
               case 343 -> "LWin";
               case 344 -> "RShift";
               case 345 -> "RCtrl";
               case 346 -> "RAlt";
               case 347 -> "RWin";
               case 348 -> "Menu";
               default -> "Key " + key;
            };
         }
      }
   }

   private ClickGui() {
   }

   interface ColorRef {
      int get();

      void set(int var1);
   }
}
