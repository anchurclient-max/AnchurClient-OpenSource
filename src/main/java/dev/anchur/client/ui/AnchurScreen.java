package dev.anchur.client.ui;

import dev.anchur.client.imgui.AnchurImGui;
import dev.anchur.client.module.Binds;
import dev.anchur.client.module.Modules;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

public class AnchurScreen extends class_437 {
   public AnchurScreen() {
      super(class_2561.method_43470("Anchur Client"));
   }

   protected void method_25426() {
      ClickGui.open();
   }

   public boolean method_25421() {
      return false;
   }

   public boolean method_25422() {
      return false;
   }

   public void method_25420(class_332 g, int mouseX, int mouseY, float delta) {
   }

   public void method_25394(class_332 g, int mouseX, int mouseY, float delta) {
   }

   public boolean method_25404(class_11908 event) {
      int key = event.comp_4795();
      if (ClickGui.isBinding()) {
         ClickGui.finishBind(key);
         return true;
      } else if (ClickGui.isEditing()) {
         if (key == 86 && (event.comp_4797() & 2) != 0) {
            ClickGui.paste();
            return true;
         } else {
            ClickGui.typeKey(key);
            return true;
         }
      } else {
         boolean typing = AnchurImGui.wantsTextInput();
         if (key == 256 && !typing) {
            if (!ClickGui.closePopup()) {
               ClickGui.requestClose();
            }

            return true;
         } else if (!typing && key == 47) {
            ClickGui.toggleSearch();
            return true;
         } else if (!typing && key == Modules.CLICK_GUI.key) {
            if (ClickGui.isOpen()) {
               ClickGui.requestClose();
            } else {
               ClickGui.open();
            }

            return true;
         } else {
            return true;
         }
      }
   }

   public boolean method_25402(class_11909 event, boolean doubleClick) {
      int button = event.method_74245();
      if (ClickGui.isBinding()) {
         ClickGui.finishMouseBind(button);
         return true;
      } else {
         int menu = Modules.CLICK_GUI.key;
         if (button >= 2 && menu == Binds.mouse(button) && !AnchurImGui.wantsTextInput()) {
            if (ClickGui.isOpen()) {
               ClickGui.requestClose();
            } else {
               ClickGui.open();
            }

            return true;
         } else {
            return super.method_25402(event, doubleClick);
         }
      }
   }

   public boolean method_25400(class_11905 event) {
      if (ClickGui.isEditing() && event.method_74227()) {
         ClickGui.typeChar(event.method_74226());
         return true;
      } else {
         return super.method_25400(event);
      }
   }

   public void method_25419() {
      ClickGui.requestClose();
   }

   public void method_25432() {
      if (ClickGui.isOpen()) {
         ClickGui.forceClosed();
      }
   }
}
