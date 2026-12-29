package dev.anchur.client.module;

import dev.anchur.client.config.Settings;
import java.util.HashSet;
import java.util.Set;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.class_310;
import net.minecraft.class_634;
import org.lwjgl.glfw.GLFW;

public final class ChatMacros {
   public static final ChatMacros.Slot[] SLOTS = new ChatMacros.Slot[]{
      new ChatMacros.Slot(() -> Settings.chatMacro1, () -> Settings.chatMacroBind1),
      new ChatMacros.Slot(() -> Settings.chatMacro2, () -> Settings.chatMacroBind2),
      new ChatMacros.Slot(() -> Settings.chatMacro3, () -> Settings.chatMacroBind3),
      new ChatMacros.Slot(() -> Settings.chatMacro4, () -> Settings.chatMacroBind4)
   };
   private static final Set<Integer> DOWN = new HashSet<>();
   private static boolean previouslyInGame;

   public static void tick(class_310 mc) {
      if (!Modules.CHAT_MACROS.isEnabled()) {
         DOWN.clear();
         previouslyInGame = false;
      } else {
         long window = mc.method_22683().method_4490();
         class_634 connection = mc.method_1562();
         boolean inGame = mc.field_1724 != null
            && mc.field_1687 != null
            && connection != null
            && mc.field_1755 == null
            && GLFW.glfwGetWindowAttrib(window, 131073) == 1;
         Set<Integer> nextDown = new HashSet<>();

         for (int i = 0; i < SLOTS.length; i++) {
            int keyCode = SLOTS[i].key.getAsInt();
            if (keyCode >= 0) {
               boolean pressed = Binds.isDown(window, keyCode);
               if (pressed) {
                  nextDown.add(i);
               }

               if (inGame && previouslyInGame && pressed && !DOWN.contains(i)) {
                  String message = SLOTS[i].text.get().trim();
                  if (!message.isEmpty()) {
                     try {
                        if (message.startsWith("/")) {
                           connection.method_45730(message.substring(1));
                        } else {
                           connection.method_45729(message);
                        }
                     } catch (RuntimeException var11) {
                     }
                  }
               }
            }
         }

         DOWN.clear();
         DOWN.addAll(nextDown);
         previouslyInGame = inGame;
      }
   }

   private ChatMacros() {
   }

   public record Slot(Supplier<String> text, IntSupplier key) {
   }
}
