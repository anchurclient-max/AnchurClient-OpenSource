package dev.anchur.client.imgui;

import dev.anchur.client.AnchurClient;
import dev.anchur.client.Mobile;
import dev.anchur.client.camera.CameraState;
import dev.anchur.client.combat.Combat;
import dev.anchur.client.config.Settings;
import dev.anchur.client.hud.HudOverlay;
import dev.anchur.client.render.WorldOverlay;
import dev.anchur.client.ui.ClickGui;
import dev.anchur.client.ui.Fonts;
import dev.anchur.client.ui.Theme;
import dev.anchur.client.ui.title.TitleMenu;
import imgui.ImDrawData;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.gl3.ImGuiImplGl3;
import imgui.glfw.ImGuiImplGlfw;
import net.minecraft.class_310;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public final class AnchurImGui {
   private static final ImGuiImplGlfw GLFW = new ImGuiImplGlfw() {
      protected int translateUntranslatedKey(int key, int scancode) {
         return key == -1 ? key : super.translateUntranslatedKey(key, scancode);
      }
   };
   private static final ImGuiImplGl3 GL3 = new ImGuiImplGl3();
   private static boolean initialized;
   private static boolean failed;
   private static float builtFontScale = -1.0F;

   public static void renderFrame() {
      if (Mobile.IS_MOBILE) {
         return;
      }
      if (!failed) {
         class_310 mc = class_310.method_1551();
         if (mc != null && mc.method_22683() != null) {
            try {
               if (!initialized) {
                  init(mc.method_22683().method_4490());
               }

               float wanted = ClickGui.fontScaleHint();
               if (builtFontScale < 0.0F || Math.abs(wanted - builtFontScale) / builtFontScale > 0.08F || Fonts.needsRebuild() || Fonts.fontChanged()) {
                  if (builtFontScale > 0.0F && Math.abs(wanted - builtFontScale) / builtFontScale <= 0.08F) {
                     wanted = builtFontScale;
                  }

                  Fonts.build(wanted);
                  GL3.destroyFontsTexture();
                  GL3.createFontsTexture();
                  builtFontScale = wanted;
               }

               if (Settings.glassUi || Settings.frostUi || Settings.menuBlur) {
                  Backdrop.capture(mc.method_22683().method_4489(), mc.method_22683().method_4506());
               }

               GLFW.newFrame();
               GL3.newFrame();
               ImGui.newFrame();
               float dt = Math.min(ImGui.getIO().getDeltaTime(), 0.1F);
               CameraState.frameScroll(mc, ImGui.getIO().getMouseWheel());
               Theme.update(dt);
               Combat.frame();
               WorldOverlay.draw(ImGui.getBackgroundDrawList());
               ClickGui.backdrop();
               HudOverlay.draw(ImGui.getBackgroundDrawList(), dt);
               TitleMenu.drawImGui();
               ClickGui.draw(dt);
               ImGui.render();
               ImDrawData data = ImGui.getDrawData();
               if (data.getCmdListsCount() > 0) {
                  int prevDraw = GL11.glGetInteger(36006);
                  int prevRead = GL11.glGetInteger(36010);
                  GL30.glBindFramebuffer(36160, 0);
                  GL3.renderDrawData(data);
                  GL30.glBindFramebuffer(36009, prevDraw);
                  GL30.glBindFramebuffer(36008, prevRead);
               }

               int prevDraw = GL11.glGetInteger(36006);
               int prevRead = GL11.glGetInteger(36010);
               GL30.glBindFramebuffer(36160, 0);
               DevShots.afterRender(dt, mc.method_22683().method_4489(), mc.method_22683().method_4506());
               GL30.glBindFramebuffer(36009, prevDraw);
               GL30.glBindFramebuffer(36008, prevRead);
            } catch (Throwable var6) {
               failed = true;
               AnchurClient.LOGGER.error("Anchur Client ImGui renderer crashed and was disabled", var6);
            }
         }
      }
   }

   private static void init(long window) {
      ImGui.createContext();
      ImGuiIO io = ImGui.getIO();
      io.setIniFilename(null);
      io.addConfigFlags(32);
      ImGui.getStyle().setAntiAliasedFill(true);
      ImGui.getStyle().setAntiAliasedLines(true);
      ImGui.getStyle().setWindowPadding(0.0F, 0.0F);
      ImGui.getStyle().setWindowBorderSize(0.0F);
      GLFW.init(window, true);
      GL3.init("#version 150");
      Theme.snap();
      initialized = true;
      AnchurClient.LOGGER.info("Anchur Client: Dear ImGui initialised");
   }

   public static boolean wantsTextInput() {
      return initialized && ImGui.getIO().getWantTextInput();
   }

   private AnchurImGui() {
   }
}
