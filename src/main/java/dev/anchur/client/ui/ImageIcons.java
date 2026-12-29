package dev.anchur.client.ui;

import dev.anchur.client.AnchurClient;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public final class ImageIcons {
   private static final Map<String, String> FILES = Map.ofEntries(
      Map.entry("\ue2b4", "sword.png"),
      Map.entry("\ue2b3", "sword.png"),
      Map.entry("\ue4bc", "donut.png"),
      Map.entry("\ue0ba", "eye.png"),
      Map.entry("\ue536", "cube.png"),
      Map.entry("\ue061", "cube.png"),
      Map.entry("\ue0ff", "grid.png"),
      Map.entry("\ue17f", "tags.png"),
      Map.entry("\ue106", "list.png"),
      Map.entry("\ue284", "list.png"),
      Map.entry("\ue19f", "user.png"),
      Map.entry("\ue461", "user.png"),
      Map.entry("\ue0c0", "file.png"),
      Map.entry("\ue154", "gear.png"),
      Map.entry("\ue412", "sparkles.png"),
      Map.entry("\ue151", "search.png"),
      Map.entry("\ue529", "layers.png"),
      Map.entry("\ue06d", "down.png"),
      Map.entry("\ue06f", "right.png"),
      Map.entry("\ue06e", "left.png"),
      Map.entry("\ue13c", "play.png"),
      Map.entry("\ue12e", "pause.png"),
      Map.entry("\ue160", "next.png"),
      Map.entry("\ue15f", "prev.png"),
      Map.entry("\ue087", "clock.png"),
      Map.entry("\ue1bf", "gauge.png"),
      Map.entry("\ue0e8", "globe.png"),
      Map.entry("\ue1ae", "signal.png"),
      Map.entry("\ue111", "pin.png"),
      Map.entry("\ue158", "shield.png"),
      Map.entry("\uf8f1", "check.png"),
      Map.entry("\uf8f2", "cross.png"),
      Map.entry("\uf8f3", "warning.png"),
      Map.entry("\uf8f4", "info.png")
   );
   private static final Map<String, Float> SIZE = Map.of(
      "down.png",
      1.0F,
      "left.png",
      1.0F,
      "right.png",
      1.0F,
      "eye.png",
      1.02F,
      "gauge.png",
      1.0F,
      "sparkles.png",
      1.0F,
      "sword.png",
      0.98F,
      "search.png",
      0.96F,
      "signal.png",
      0.84F
   );
   private static final Map<String, Integer> TEX = new HashMap<>();

   static float size(String icon) {
      return SIZE.getOrDefault(FILES.get(icon), 0.9F);
   }

   static int texture(String icon) {
      String file = FILES.get(icon);
      if (file == null) {
         return 0;
      } else {
         Integer t = TEX.get(icon);
         if (t != null) {
            return t;
         } else {
            int id = 0;

            try {
               id = load("/assets/anchurclient/icons/" + file);
            } catch (Throwable var5) {
               AnchurClient.LOGGER.warn("Anchur Client: icon {} could not load ({})", file, var5.toString());
            }

            TEX.put(icon, id);
            return id;
         }
      }
   }

   private static int load(String path) throws Exception {
      BufferedImage img;
      try (InputStream in = ImageIcons.class.getResourceAsStream(path)) {
         if (in == null) {
            throw new IllegalStateException("missing " + path);
         }

         img = ImageIO.read(in);
      }

      int w = img.getWidth();
      int h = img.getHeight();
      ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);

      for (int y = 0; y < h; y++) {
         for (int x = 0; x < w; x++) {
            int argb = img.getRGB(x, y);
            buf.put((byte)(argb >> 16)).put((byte)(argb >> 8)).put((byte)argb).put((byte)(argb >>> 24));
         }
      }

      buf.flip();
      int prevTex = GL11.glGetInteger(32873);
      int prevAlign = GL11.glGetInteger(3317);
      int prevRow = GL11.glGetInteger(3314);
      int prevSkipP = GL11.glGetInteger(3316);
      int prevSkipR = GL11.glGetInteger(3315);
      int tex = GL11.glGenTextures();

      try {
         GL11.glBindTexture(3553, tex);
         GL11.glPixelStorei(3317, 4);
         GL11.glPixelStorei(3314, 0);
         GL11.glPixelStorei(3316, 0);
         GL11.glPixelStorei(3315, 0);
         GL11.glTexParameteri(3553, 10241, 9987);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10242, 33071);
         GL11.glTexParameteri(3553, 10243, 33071);
         GL11.glTexImage2D(3553, 0, 32856, w, h, 0, 6408, 5121, buf);
         GL30.glGenerateMipmap(3553);
      } finally {
         GL11.glPixelStorei(3317, prevAlign);
         GL11.glPixelStorei(3314, prevRow);
         GL11.glPixelStorei(3316, prevSkipP);
         GL11.glPixelStorei(3315, prevSkipR);
         GL11.glBindTexture(3553, prevTex);
      }

      return tex;
   }

   private ImageIcons() {
   }
}
