package dev.anchur.client.hud;

import java.nio.ByteBuffer;
import org.lwjgl.opengl.GL11;

final class GlTex {
   static int upload(int tex, int w, int h, ByteBuffer rgba, boolean nearest) {
      int prevTex = GL11.glGetInteger(32873);
      int prevAlign = GL11.glGetInteger(3317);
      int prevRow = GL11.glGetInteger(3314);
      int prevSkipP = GL11.glGetInteger(3316);
      int prevSkipR = GL11.glGetInteger(3315);

      try {
         if (tex == 0) {
            tex = GL11.glGenTextures();
         }

         GL11.glBindTexture(3553, tex);
         GL11.glPixelStorei(3317, 4);
         GL11.glPixelStorei(3314, 0);
         GL11.glPixelStorei(3316, 0);
         GL11.glPixelStorei(3315, 0);
         int f = nearest ? 9728 : 9729;
         GL11.glTexParameteri(3553, 10241, f);
         GL11.glTexParameteri(3553, 10240, f);
         GL11.glTexParameteri(3553, 10242, 33071);
         GL11.glTexParameteri(3553, 10243, 33071);
         GL11.glTexImage2D(3553, 0, 32856, w, h, 0, 6408, 5121, rgba);
      } finally {
         GL11.glPixelStorei(3317, prevAlign);
         GL11.glPixelStorei(3314, prevRow);
         GL11.glPixelStorei(3316, prevSkipP);
         GL11.glPixelStorei(3315, prevSkipR);
         GL11.glBindTexture(3553, prevTex);
      }

      return tex;
   }

   private GlTex() {
   }
}
