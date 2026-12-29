package dev.anchur.client.module;

import org.lwjgl.glfw.GLFW;

public final class Binds {
   public static final int MOUSE = 1000;

   public static int mouse(int button) {
      return 1000 + button;
   }

   public static boolean isMouse(int code) {
      return code >= 1000 && code <= 1007;
   }

   public static boolean isDown(long window, int code) {
      if (code < 0) {
         return false;
      } else if (isMouse(code)) {
         return GLFW.glfwGetMouseButton(window, code - 1000) == 1;
      } else {
         return code > 348 ? false : GLFW.glfwGetKey(window, code) == 1;
      }
   }

   private Binds() {
   }
}
