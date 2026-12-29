package dev.anchur.client.hud;

import dev.anchur.client.AnchurClient;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import javax.imageio.ImageIO;
import net.minecraft.class_1299;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_2248;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_7923;
import org.lwjgl.BufferUtils;

public final class ItemIcons {
   private static final Map<class_1792, Integer> TEX = new HashMap<>();
   private static final Map<String, Integer> PATHS = new HashMap<>();
   private static final Map<Object, Integer> OBJ = new HashMap<>();

   public static int texture(class_1792 item) {
      Integer t = TEX.get(item);
      if (t != null) {
         return t;
      } else {
         class_2960 key = class_7923.field_41178.method_10221(item);
         int tex = path(key.method_12836() + ":item/" + key.method_12832());
         TEX.put(item, tex);
         return tex;
      }
   }

   public static int forStack(class_1799 st) {
      class_1792 item = st.method_7909();
      Integer t = OBJ.get(item);
      if (t != null) {
         return t;
      } else {
         int tex = texture(item);
         if (tex == 0 && item instanceof class_1747 bi) {
            tex = forBlock(bi.method_7711());
         }

         if (tex == 0) {
            class_2960 key = class_7923.field_41178.method_10221(item);

            for (String c : new String[]{"_standby", "_00", "_pulling_0"}) {
               tex = probe(key.method_12836() + ":item/" + key.method_12832() + c);
               if (tex != 0) {
                  break;
               }
            }
         }

         OBJ.put(item, tex);
         return tex;
      }
   }

   public static int path(String texture) {
      if (texture == null) {
         return 0;
      } else {
         Integer t = PATHS.get(texture);
         if (t != null) {
            return t;
         } else {
            int tex = load(texture);
            PATHS.put(texture, tex);
            return tex;
         }
      }
   }

   public static int forBlock(class_2248 b) {
      Integer t = OBJ.get(b);
      if (t != null) {
         return t;
      } else {
         class_2960 key = class_7923.field_41175.method_10221(b);
         String ns = key.method_12836();
         String p = key.method_12832();
         int tex = 0;

         for (String c : new String[]{
            "item/" + p,
            "block/" + p,
            "block/" + p + "_side",
            "block/" + p + "_front",
            "block/" + p + "_top",
            "block/" + p + "_side0",
            "block/" + p.replace("_wall", "")
         }) {
            tex = probe(ns + ":" + c);
            if (tex != 0) {
               break;
            }
         }

         OBJ.put(b, tex);
         return tex;
      }
   }

   public static int forEntity(class_1299<?> type) {
      Integer t = OBJ.get(type);
      if (t != null) {
         return t;
      } else {
         class_2960 key = class_7923.field_41177.method_10221(type);
         int tex = probe(key.method_12836() + ":item/" + key.method_12832() + "_spawn_egg");
         OBJ.put(type, tex);
         return tex;
      }
   }

   private static int probe(String texture) {
      Integer t = PATHS.get(texture);
      if (t != null) {
         return t;
      } else {
         int tex = load(texture);
         PATHS.put(texture, tex);
         return tex;
      }
   }

   private static int load(String texture) {
      try {
         String ns = "minecraft";
         String p = texture;
         int colon = texture.indexOf(58);
         if (colon >= 0) {
            ns = texture.substring(0, colon);
            p = texture.substring(colon + 1);
         }

         class_2960 path = class_2960.method_60655(ns, "textures/" + p + ".png");
         Optional<class_3298> res = class_310.method_1551().method_1478().method_14486(path);
         if (res.isEmpty()) {
            return 0;
         } else {
            BufferedImage img;
            try (InputStream in = res.get().method_14482()) {
               img = ImageIO.read(in);
            }

            if (img == null) {
               return 0;
            } else {
               int w = img.getWidth();
               int h = Math.min(img.getHeight(), w);
               ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);

               for (int y = 0; y < h; y++) {
                  for (int x = 0; x < w; x++) {
                     int px = img.getRGB(x, y);
                     buf.put((byte)(px >> 16)).put((byte)(px >> 8)).put((byte)px).put((byte)(px >>> 24));
                  }
               }

               buf.flip();
               return GlTex.upload(0, w, h, buf, true);
            }
         }
      } catch (Exception var15) {
         AnchurClient.LOGGER.debug("No icon {}: {}", texture, var15.toString());
         return 0;
      }
   }

   private ItemIcons() {
   }
}
