package dev.anchur.client.render.knife;

import dev.anchur.client.AnchurClient;
import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Binds;
import dev.anchur.client.module.Modules;
import dev.anchur.client.render.ItemGlow;
import dev.anchur.client.render.JumpEffects;
import dev.anchur.client.ui.Gfx;
import dev.anchur.client.ui.Theme;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.imageio.ImageIO;
import net.minecraft.class_1007;
import net.minecraft.class_1109;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_1268;
import net.minecraft.class_1306;
import net.minecraft.class_1664;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3489;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4608;
import net.minecraft.class_4618;
import net.minecraft.class_742;
import net.minecraft.class_7833;
import net.minecraft.class_7920;
import net.minecraft.class_9334;
import net.minecraft.class_11659.class_11660;
import net.minecraft.class_4587.class_4665;
import org.joml.Matrix4d;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public final class Knife {
   private static final List<Knife.Shape> SHAPES = List.of(
      new Knife.Shape("Butterfly", "butterfly", 0.0, Map.of("Steel", "butterfly_uv", "Emerald", "buemerald_uv", "Snowfall", "busnowfall_uv")),
      new Knife.Shape("Karambit", "karambit", 0.5, Map.of("Steel", "karambit_uv", "Obsidian", "karobsidian_uv")),
      new Knife.Shape(
         "M9 Bayonet",
         "m9",
         0.6,
         Map.of("Steel", "m9_uv", "Emerald", "m9emerald_uv", "Sapphire", "m9sapphire_uv", "Amethyst", "m9amethyst_uv", "Ruby", "m9auto_uv")
      ),
      new Knife.Shape("Bayonet", "bayonet", 0.6, Map.of("Steel", "bayonet_uv", "Ruby", "bayoauto_uv")),
      new Knife.Shape("Talon", "talon", 0.5, Map.of("Fade", "talon_uv")),
      new Knife.Shape("Stiletto", "stiletto", 0.5, Map.of("Steel", "stiletto_uv", "Sapphire", "stilettosapphire_uv", "Gold", "stilettott_uv")),
      new Knife.Shape("Skeleton", "skeleton", 0.5, Map.of("Steel", "skeleton_uv")),
      new Knife.Shape("Tactical", "tactical", 0.55, Map.of("Steel", "tactical_uv")),
      new Knife.Shape("Daggers", "push", 0.0, Map.of("Steel", "push_uv")),
      new Knife.Shape("Classic", "css", 0.6, Map.of("Steel", "css_uv"))
   );
   private static final List<Knife.Skin> LOOKS = List.of(
      new Knife.Skin("Steel", 3816775, 13225690, 16777215),
      new Knife.Skin("Chrome", 14212840, 9213576, 15265528, 16777215),
      new Knife.Skin("Emerald", 2372652, 424506, 2084970, 11075531),
      new Knife.Skin("Snowfall", 3950166, 9418992, 14543871, 16777215),
      new Knife.Skin("Obsidian", 1842210, 2763316, 5921388),
      new Knife.Skin("Sapphire", 3158846, 666879, 1993727, 4571903),
      new Knife.Skin("Ruby", 3813426, 10223648, 16715832, 16734826),
      new Knife.Skin("Amethyst", 3551294, 5903584, 10108159, 14458111),
      new Knife.Skin("Gold", 4864546, 14256656, 16762938, 16772008),
      new Knife.Skin("Fade", 3816002, 3126527, 9059583, 16732062, 16762954),
      new Knife.Skin("Doppler", 2893860, 2756696, 14688650, 3426559, 1706826, 14688650),
      new Knife.Skin("Lava", 3418664, 4852224, 16726528, 16764960),
      new Knife.Skin("Theme", 3816775),
      new Knife.Skin("Rainbow", 3421758),
      new Knife.Skin("Custom", 0)
   );
   public static final String[] KNIVES = SHAPES.stream().map(Knife.Shape::name).toArray(String[]::new);
   public static final String[] SKINS = LOOKS.stream().map(Knife.Skin::name).toArray(String[]::new);
   public static final String[] REPLACES = new String[]{"Swords", "Weapons", "Everything"};
   private static final Map<Knife.Shape, Knife.Model> LOADED = new ConcurrentHashMap<>();
   private static final Map<Knife.Shape, Boolean> ASKED = new ConcurrentHashMap<>();
   private static final ExecutorService LOADER = Executors.newSingleThreadExecutor(r -> {
      Thread t = new Thread(r, "Anchur-Knives");
      t.setDaemon(true);
      return t;
   });
   private static final Map<String, class_2960> TEXTURES = new ConcurrentHashMap<>();
   private static String clip = "";
   private static double clipStart;
   private static double lastSeen;
   private static double inspectUntil;
   private static int combo;
   private static int slot = -1;
   private static float lastSwing;
   private static Knife.Model shown;
   private static int shownSkin = -1;
   private static class_1799 held = class_1799.field_8037;
   private static boolean inspectDown;
   private static final KnifeGlow GLOW = new KnifeGlow();
   private static final Vector3f[] SETTLING = new Vector3f[]{new Vector3f(), new Vector3f()};
   private static final double[] SETTLED_AT = new double[2];
   private static final List<Knife.Cue> CUES = new ArrayList<>();
   private static final Map<String, String> SOUNDS = Map.ofEntries(
      Map.entry("butterfly|draw", "0:bknife_draw02"),
      Map.entry("push|draw", "0:knife_push_draw"),
      Map.entry("stiletto|draw", "0:stilletto_draw_01"),
      Map.entry("butterfly|inspect", "0:bknife_look02_a 0.31:bknife_look02_ab 3.54:bknife_look02_b"),
      Map.entry("butterfly|inspect_1", "0:bknife_look01_a 0.18:bknife_look01_ab 2.91:bknife_look01_b"),
      Map.entry("butterfly|inspect_2", "0:bknife_look03_ab 3.18:bknife_look02_b"),
      Map.entry("push|inspect", "0:knife_push_lookat_start 2.84:knife_push_lookat_end"),
      Map.entry("stiletto|inspect", "1.3:stilletto_flip_01 1.72:stilletto_flip_02 2.42:stilletto_flip_03 2.94:stilletto_flip_04"),
      Map.entry("push|melee_3", "0:knife_push_attack1_heavy_01")
   );

   private static int pixel(BufferedImage img, double u, double v) {
      int w = img.getWidth();
      int h = img.getHeight();
      return img.getRGB(Math.clamp((long)((int)(u * w)), 0, w - 1), Math.clamp((long)((int)(v * h)), 0, h - 1));
   }

   private static double lum(BufferedImage img, double u, double v) {
      int c = pixel(img, u, v);
      return ((c >> 16 & 0xFF) * 0.3 + (c >> 8 & 0xFF) * 0.6 + (c & 0xFF) * 0.1) / 255.0;
   }

   private static BufferedImage picture(String name) throws Exception {
      BufferedImage var2;
      try (InputStream in = Knife.class.getResourceAsStream("/assets/anchurclient/textures/knives/" + name + ".png")) {
         if (in == null) {
            throw new IllegalStateException("missing " + name);
         }

         var2 = ImageIO.read(in);
      }

      return var2;
   }

   private static Matrix4f floats(Matrix4d m) {
      return new Matrix4f(m);
   }

   private static Knife.Model model() {
      Knife.Shape s = SHAPES.get(Math.clamp((long)Settings.knifeShape, 0, SHAPES.size() - 1));
      Knife.Model m = LOADED.get(s);
      if (m == null && ASKED.putIfAbsent(s, true) == null) {
         LOADER.execute(() -> {
            try {
               Knife.Model made = new Knife.Model(s);
               LOADED.put(s, made);
               made.shade();
            } catch (Throwable var2) {
               AnchurClient.LOGGER.warn("Anchur Client: the {} knife could not load ({})", s.name, var2.toString());
            }
         });
      }

      return m;
   }

   private static class_2960 texture(String name) {
      return TEXTURES.computeIfAbsent(name, n -> class_2960.method_60655("anchurclient", "textures/knives/" + n + ".png"));
   }

   private static int bladeColor(Knife.Skin k, double along) {
      String var3 = k.name;

      return 0xFF000000 | switch (var3) {
         case "Theme" -> Gfx.lerpColor(Theme.primary | 0xFF000000, -1, (float)along * 0.35F);
         case "Rainbow" -> Color.HSBtoRGB((float)(along * 0.5 - time() * 0.12), 0.75F, 1.0F);
         case "Custom" -> Gfx.lerpColor(Settings.knifeBlade | 0xFF000000, Settings.knifeTip | 0xFF000000, (float)along);
         default -> {
            double at = Math.clamp(along, 0.0, 1.0) * (k.blade.length - 1);
            int i = Math.min((int)at, k.blade.length - 2);
            yield Gfx.lerpColor(0xFF000000 | k.blade[i], 0xFF000000 | k.blade[i + 1], (float)(at - i));
         }
      };
   }

   private static double time() {
      return System.nanoTime() / 1.0E9 % 1000000.0;
   }

   public static void tick(class_310 mc) {
      if (!Modules.KNIFE.isEnabled()) {
         inspectDown = false;
      } else {
         model();
         boolean down = Settings.knifeInspectKey >= 0
            && mc.field_1755 == null
            && mc.field_1724 != null
            && Binds.isDown(mc.method_22683().method_4490(), Settings.knifeInspectKey);
         if (down && !inspectDown) {
            inspect();
         }

         inspectDown = down;
      }
   }

   public static void inspect() {
      inspectUntil = time() + 1.5;
   }

   public static boolean replaces(class_1799 stack) {
      if (!Modules.KNIFE.isEnabled()) {
         return false;
      } else {
         return switch (Settings.knifeReplaces) {
            case 0 -> stack.method_31573(class_3489.field_42611);
            case 1 -> stack.method_31573(class_3489.field_42611)
               || stack.method_31573(class_3489.field_42612)
               || stack.method_31573(class_3489.field_63257)
               || stack.method_31574(class_1802.field_8547)
               || stack.method_31574(class_1802.field_49814);
            default -> !stack.method_57826(class_9334.field_49646);
         };
      }
   }

   public static boolean firstPerson(
      class_742 player, class_1268 hand, float swing, class_1799 stack, float equip, class_4587 pose, class_11659 nodes, int light
   ) {
      if (hand == class_1268.field_5808 && replaces(stack) && !player.method_6115() && !player.method_31550() && !player.method_6123()) {
         Knife.Model model = model();
         if (model == null) {
            return false;
         } else {
            KnifeRig rig = model.rig;
            double now = time();
            int slotNow = player.method_31548().method_67532();
            if (model == shown
               && Settings.knifeSkin == shownSkin
               && slotNow == slot
               && class_1799.method_7984(held, stack)
               && !(now - lastSeen > 0.5)
               && !(now < lastSeen)) {
               if (!(swing > 0.0F) || !(lastSwing <= 0.0F) && !(swing < lastSwing - 0.01F)) {
                  if (now < inspectUntil && !clip.startsWith("melee")) {
                     inspectUntil = 0.0;
                     List<String> looks = new ArrayList<>(List.of("inspect"));

                     for (int i = 1; i <= 2; i++) {
                        if (rig.has("inspect_" + i)) {
                           looks.add("inspect_" + i);
                        }
                     }

                     play(looks.get((int)(Math.random() * looks.size())), now);
                  }
               } else {
                  combo = combo % 3 + 1;
                  play(rig.has("melee_" + combo) ? "melee_" + combo : "melee_1", now);
               }
            } else {
               play(Settings.knifeDraw ? "draw" : "", now);
               shown = model;
               shownSkin = Settings.knifeSkin;
               slot = slotNow;
               held = stack.method_7972();
            }

            lastSeen = now;
            lastSwing = swing;
            double t = (now - clipStart) * (clip.startsWith("melee") ? Settings.knifeSpeed : 1.0F);
            double length = rig.length(clip);
            if (t >= length) {
               clip = "";
            }

            rig.pose(clip, t, now, Math.clamp((t - length + 0.22) / 0.22, 0.0, 1.0));
            pose.method_22903();
            if (player.method_6068() == class_1306.field_6182) {
               pose.method_22905(-1.0F, 1.0F, 1.0F);
            }

            if (!Settings.knifeDraw) {
               pose.method_46416(0.0F, equip * -0.6F, 0.0F);
            }

            pose.method_46416(0.0F, 0.0F, -Settings.knifeDistance);
            pose.method_22905(0.0625F, 0.0625F, 0.0625F);
            pose.method_46416((float)(-rig.eye[0]), (float)(-rig.eye[1]), (float)(-rig.eye[2]));
            draw(model, pose, nodes, light, ItemGlow.firstPerson(stack), false);
            if (!player.method_5767()) {
               arm(player, rig, true, pose, nodes, light);
               if (player.method_6079().method_7960()) {
                  arm(player, rig, false, pose, nodes, light);
               }
            }

            pose.method_22909();
            return true;
         }
      } else {
         return false;
      }
   }

   private static void play(String name, double now) {
      clip = name;
      clipStart = now;
      sound(name);
   }

   public static boolean thirdPerson(class_1799 stack, boolean left, class_4587 pose, class_11659 nodes, int light) {
      if (Settings.knifeThirdPerson && replaces(stack)) {
         Knife.Model model = model();
         if (model == null) {
            return false;
         } else {
            for (int i = 0; i < model.rest.size(); i++) {
               model.rig.bones.get(i).matrix = new Matrix4d((Matrix4fc)model.rest.get(i));
            }

            pose.method_22903();
            pose.method_46416(left ? 0.0625F : -0.0625F, -0.125F, 0.625F);
            pose.method_22907(class_7833.field_40716.rotationDegrees(-180.0F));
            pose.method_22907(class_7833.field_40714.rotationDegrees(90.0F));
            if (left) {
               pose.method_22905(-1.0F, 1.0F, 1.0F);
            }

            pose.method_22905(0.0625F, 0.0625F, 0.0625F);
            pose.method_34425(model.inHand);
            draw(model, pose, nodes, light, ItemGlow.held(stack, true, 0.0, 7), true);
            pose.method_22909();
            return true;
         }
      } else {
         return false;
      }
   }

   private static void draw(Knife.Model model, class_4587 pose, class_11659 nodes, int light, int outline, boolean one) {
      Knife.Skin skin = LOOKS.get(Math.clamp((long)Settings.knifeSkin, 0, LOOKS.size() - 1));
      String paint = skin.name.equals("Chrome") ? model.shape.file + "_chrome_uv" : model.shape.paints.get(skin.name);
      boolean coloured = paint == null;
      class_2960 tex = texture(coloured ? model.shape.file + "_plain" : paint);
      List<Integer> bones = new ArrayList<>();
      List<Matrix4f> at = new ArrayList<>();

      for (int i = 0; i < model.rig.bones.size(); i++) {
         if (!model.mesh.cells.get(i).isEmpty() && (!one || !Knife.Model.left(model.rig.bones.get(i)))) {
            bones.add(i);
            at.add(floats(model.rig.bones.get(i).matrix));
         }
      }

      int[] ramp = new int[33];

      for (int ix = 0; ix < ramp.length; ix++) {
         ramp[ix] = bladeColor(skin, ix / 32.0);
      }

      int handle = 0xFF000000 | (skin.name.equals("Custom") ? Settings.knifeHandle : skin.handle);
      float glow = Math.max(0.25F, Math.max(light >> 4 & 15, light >> 20 & 15) / 15.0F);
      List<List<KnifeMesh.Cell>> cells = model.mesh.cells;
      nodes.method_73483(pose, class_12249.method_75994(tex), (p, vc) -> {
         Vector3f v = new Vector3f();
         Vector3f n = new Vector3f();
         Matrix4f m = new Matrix4f();

         for (int ix = 0; ix < at.size(); ix++) {
            p.method_23761().mul((Matrix4fc)at.get(ix), m);

            for (KnifeMesh.Cell q : cells.get(bones.get(ix))) {
               for (int c = 3; c >= 0; c--) {
                  corner(m, q, c, v, n);
                  int color = coloured ? tint(q, c, ramp, handle) : -1;
                  float shade = q.open[c] * (q.metal == 2 ? 0.8F + 0.2F * mirror(v, n) : 0.58F + 0.42F * mirror(v, n));
                  vertex(vc, v, 0xFF000000 | Gfx.lerpColor(-16777216, color, 0.12F + 0.88F * shade), q.uv[c * 2], q.uv[c * 2 + 1], light, n);
               }
            }
         }
      });
      class_11660 shape = (p, unused) -> {
         if (!(p.method_23761().getScale(new Vector3f()).x > 0.2F)) {
            class_4618 source = class_310.method_1551().method_22940().method_23003();
            source.method_23286(outline);
            class_4588 vc = source.method_73477(class_12249.method_76018(tex));
            Vector3f v = new Vector3f();
            Vector3f n = new Vector3f();
            Matrix4f m = new Matrix4f();

            for (int ix = 0; ix < at.size(); ix++) {
               p.method_23761().mul((Matrix4fc)at.get(ix), m);

               for (KnifeMesh.Cell q : cells.get(bones.get(ix))) {
                  for (int c = 3; c >= 0; c--) {
                     corner(m, q, c, v, n);
                     vertex(vc, v, -1, q.uv[c * 2], q.uv[c * 2 + 1], light, n);
                  }
               }
            }
         }
      };
      if (outline != 0) {
         if (one) {
            nodes.method_73483(pose, class_12249.method_75994(tex), shape);
         } else {
            class_4665 now = pose.method_23760().method_56822();
            ItemGlow.HAND.add(() -> shape.render(now, null));
         }
      }

      nodes.method_73529(1)
         .method_73483(
            pose,
            JumpEffects.shaderPack() ? class_12249.method_76003() : class_12249.method_76023(),
            (p, vc) -> {
               Vector3f v = new Vector3f();
               Vector3f n = new Vector3f();
               Matrix4f m = new Matrix4f();
               float[] a = new float[4];
               float[] xyz = new float[12];

               for (int ix = 0; ix < at.size(); ix++) {
                  p.method_23761().mul((Matrix4fc)at.get(ix), m);

                  for (KnifeMesh.Cell q : cells.get(bones.get(ix))) {
                     if (q.solid) {
                        m.transformDirection(q.flat[0], q.flat[1], q.flat[2], n);
                        m.transformPosition(q.p[0], q.p[1], q.p[2], v);
                        if (!(n.dot(v) >= 0.0F)) {
                           float most = 0.0F;

                           for (int c = 0; c < 4; c++) {
                              corner(m, q, c, v, n);
                              a[c] = shine(q.metal, v, n) * q.open[c] * glow;
                              most = Math.max(most, a[c]);
                              xyz[c * 3] = v.x * 0.9985F;
                              xyz[c * 3 + 1] = v.y * 0.9985F;
                              xyz[c * 3 + 2] = v.z * 0.9985F;
                           }

                           if (!(most < 0.01F)) {
                              for (int c = 3; c >= 0; c--) {
                                 int hot = Gfx.lerpColor(tint(q, c, ramp, handle), -1, 0.72F);
                                 vc.method_22912(xyz[c * 3], xyz[c * 3 + 1], xyz[c * 3 + 2])
                                    .method_39415(Math.round(Math.min(1.0F, a[c]) * 255.0F) << 24 | hot & 16777215);
                              }
                           }
                        }
                     }
                  }
               }
            }
         );
      if (!(Settings.knifeGlow <= 0.0F)) {
         nodes.method_73529(1)
            .method_73483(
               pose,
               JumpEffects.shaderPack() ? class_12249.method_76003() : class_12249.method_76023(),
               (p, vc) -> {
                  float unit = p.method_23761().getScale(new Vector3f()).x;
                  if (!(unit > 0.2F)) {
                     Vector3f v = new Vector3f();
                     Matrix4f m = new Matrix4f();
                     GLOW.clear();

                     for (int ix = 0; ix < at.size(); ix++) {
                        p.method_23761().mul((Matrix4fc)at.get(ix), m);

                        for (KnifeMesh.Cell q : cells.get(bones.get(ix))) {
                           int n = Math.max(1, (int)Math.ceil(q.size / 0.6F));
                           float shine = q.area / (n * n) * (q.metal == 2 ? 0.45F : 1.0F);
                           int rgb = lit(Settings.knifeGlowColor == 1 ? Theme.primary : tint(q, 0, ramp, Gfx.lerpColor(handle, ramp[8], 0.65F)));

                           for (int j = 0; j < n * n; j++) {
                              float s = (j % n + 0.5F) / n;
                              float t = (j / n + 0.5F) / n;
                              float w0 = (1.0F - s) * (1.0F - t);
                              float w1 = s * (1.0F - t);
                              float w2 = s * t;
                              float w3 = (1.0F - s) * t;
                              m.transformPosition(
                                 q.p[0] * w0 + q.p[3] * w1 + q.p[6] * w2 + q.p[9] * w3,
                                 q.p[1] * w0 + q.p[4] * w1 + q.p[7] * w2 + q.p[10] * w3,
                                 q.p[2] * w0 + q.p[5] * w1 + q.p[8] * w2 + q.p[11] * w3,
                                 v
                              );
                              GLOW.add(v.x, v.y, v.z, shine, rgb);
                           }
                        }
                     }

                     GLOW.draw(vc, unit, Settings.knifeGlow / 100.0F * (0.94F + 0.06F * (float)Math.sin(time() * 2.4)));
                  }
               }
            );
      }
   }

   private static int lit(int rgb) {
      int r = rgb >> 16 & 0xFF;
      int g = rgb >> 8 & 0xFF;
      int b = rgb & 0xFF;
      int most = Math.max(r, Math.max(g, b));
      if (most >= 200) {
         return rgb;
      } else {
         float k = 200.0F / Math.max(1, most);
         float white = most < 90 ? (90 - most) / 90.0F * 0.4F : 0.0F;
         return Gfx.lerpColor(0xFF000000 | Math.min(255, (int)(r * k)) << 16 | Math.min(255, (int)(g * k)) << 8 | Math.min(255, (int)(b * k)), -1, white);
      }
   }

   private static void corner(Matrix4f m, KnifeMesh.Cell q, int c, Vector3f v, Vector3f n) {
      m.transformPosition(q.p[c * 3], q.p[c * 3 + 1], q.p[c * 3 + 2], v);
      m.transformDirection(q.n[c * 3], q.n[c * 3 + 1], q.n[c * 3 + 2], n).normalize();
   }

   private static int tint(KnifeMesh.Cell q, int c, int[] ramp, int handle) {
      if (q.metal == 2) {
         return handle;
      } else {
         int color = ramp[Math.round(q.along[c] * 32.0F)];
         return q.metal == 1 ? Gfx.lerpColor(color, -1, 0.6F) : color;
      }
   }

   private static float mirror(Vector3f v, Vector3f n) {
      float d = 2.0F * v.dot(n) / (n.lengthSquared() * v.length());
      float y = v.y / v.length() - n.y * d;
      float t = Math.clamp((y + 0.15F) / 0.8F, 0.0F, 1.0F);
      float band = (y - 0.28F) / 0.16F;
      return Math.min(1.0F, 0.16F * Math.max(0.0F, -y) + 0.62F * t * t * (3.0F - 2.0F * t) + 0.55F / (1.0F + band * band * (1.0F + band * band * 0.9F)));
   }

   private static float shine(int metal, Vector3f v, Vector3f n) {
      float len = v.length();
      float face = -v.dot(n) / len;
      float d = -2.0F * face;
      float rx = v.x / len - n.x * d;
      float ry = v.y / len - n.y * d;
      float rz = v.z / len - n.z * d;
      float sun = Math.max(0.0F, rx * 0.42F + ry * 0.8F + rz * 0.43F);
      float sun2 = Math.max(0.0F, rx * -0.55F + ry * 0.62F + rz * -0.56F);
      sun *= sun;
      sun *= sun;
      sun *= sun;
      sun2 *= sun2;
      sun2 *= sun2;
      sun2 *= sun2;
      float glint = sun * sun * sun + 0.6F * sun2 * sun2;
      float rim = 1.0F - Math.clamp(face, 0.0F, 1.0F);
      rim = rim * rim * rim;
      float m = mirror(v, n);
      return metal == 2 ? 0.1F * m * m + 0.3F * glint + 0.16F * rim : (metal == 1 ? 0.42F : 0.32F) * m * m + 0.75F * glint + 0.26F * rim;
   }

   private static void vertex(class_4588 vc, Vector3f v, int color, float u, float w, int light, Vector3f n) {
      vc.method_23919(v.x, v.y, v.z, color, u, w, class_4608.field_21444, light, n.x, n.y, n.z);
   }

   private static void arm(class_742 player, KnifeRig rig, boolean right, class_4587 pose, class_11659 nodes, int light) {
      KnifeRig.Bone bone = rig.bone(right ? "righthand_pos" : "lefthand_pos");
      if (bone != null) {
         class_1007<class_742> renderer = class_310.method_1551().method_1561().method_74405(player);
         class_2960 skin = player.method_52814().comp_1626().comp_3627();
         pose.method_22903();
         Matrix4f at = floats(bone.matrix);
         pose.method_34425(at);
         Vector3f off = settled(rig, at, right);
         pose.method_46416(off.x, off.y + 8.0F, off.z);
         pose.method_22905(16.0F, 16.0F, 16.0F);
         float wide = player.method_52814().comp_1629() == class_7920.field_41122 ? 3.0F : 4.0F;
         float inner = right ? -0.25F : 0.25F;
         if (wide > rig.armWidth) {
            pose.method_46416(inner, 0.0F, 0.0F);
            pose.method_22905((float)rig.armWidth / wide, 1.0F, 1.0F);
            pose.method_46416(-inner, 0.0F, 0.0F);
         }

         pose.method_49278(class_7833.field_40718.rotation(right ? -0.1F : 0.1F), right ? -0.3125F : 0.3125F, 0.125F, 0.0F);
         if (right) {
            renderer.method_4220(pose, nodes, light, skin, player.method_74091(class_1664.field_7570));
         } else {
            renderer.method_4221(pose, nodes, light, skin, player.method_74091(class_1664.field_7568));
         }

         pose.method_22909();
      }
   }

   private static Vector3f settled(KnifeRig rig, Matrix4f arm, boolean right) {
      int side = right ? 1 : 0;
      double now = time();
      double dt = now - SETTLED_AT[side];
      SETTLED_AT[side] = now;
      return SETTLING[side].lerp(clearance(rig, arm, right), !(dt > 0.25) && !(dt < 0.0) ? (float)(1.0 - Math.exp(-22.0 * dt)) : 1.0F);
   }

   private static Vector3f clearance(KnifeRig rig, Matrix4f arm, boolean right) {
      float w = (float)rig.armWidth;
      float x0 = right ? -4.0F - w : 4.0F;
      float x1 = x0 + w;
      float middle = (x0 + x1) / 2.0F;
      Matrix4f toArm = arm.invert(new Matrix4f());
      List<Vector3f> near = new ArrayList<>();
      Vector3f p = new Vector3f();

      for (KnifeRig.Bone b : rig.bones) {
         if (!b.quads.isEmpty()) {
            Matrix4f m = toArm.mul(floats(b.matrix), new Matrix4f());

            for (KnifeRig.Quad q : b.quads) {
               m.transformPosition((float)q.p[0][0], (float)q.p[0][1], (float)q.p[0][2], p);
               if (!(Math.abs(p.x - middle) > 14.0F) && !(p.y < -4.0F) && !(p.y > 32.0F) && !(Math.abs(p.z) > 13.0F)) {
                  for (int i = 0; i < 9; i++) {
                     double u = i % 3 / 2.0;
                     double v = i / 3 / 2.0;

                     for (int c = 0; c < 3; c++) {
                        p.setComponent(c, (float)(q.p[0][c] + (q.p[1][c] - q.p[0][c]) * u + (q.p[3][c] - q.p[0][c]) * v));
                     }

                     m.transformPosition(p);
                     if (Math.abs(p.x - middle) < 6.0F && p.y > 5.0F && p.y < 23.0F && Math.abs(p.z) < 5.0F) {
                        near.add(new Vector3f(p));
                     }
                  }
               }
            }
         }
      }

      Vector3f off = new Vector3f();

      for (int pass = 0; pass < 3; pass++) {
         Vector3f lo = new Vector3f(99.0F);
         Vector3f hi = new Vector3f(-99.0F);
         float left = 99.0F;
         float far = -99.0F;

         for (Vector3f n : near) {
            n.sub(off, p);
            if (!(p.y <= 8.0F) && !(p.y >= 20.0F) && !(Math.abs(p.z) >= 2.0F)) {
               if (Math.abs(p.x - middle) < w / 2.0F + 1.5F) {
                  left = Math.min(left, p.x);
                  far = Math.max(far, p.x);
               }

               if (p.x > x0 && p.x < x1) {
                  lo.min(p);
                  hi.max(p);
               }
            }
         }

         if (lo.x > hi.x) {
            break;
         }

         if (lo.z < -1.6F && hi.z > 1.6F) {
            float room = 0.25F;
            if (far - left > w - room * 2.0F) {
               off.x += (left + far) / 2.0F - middle;
            } else if (far > x1 - room) {
               off.x += far - x1 + room;
            } else if (left < x0 + room) {
               off.x += left - x0 - room;
            }
            break;
         }

         float[] cost = new float[]{2.0F - lo.z, hi.z + 2.0F, x1 - lo.x, hi.x - x0, 20.0F - lo.y};
         int best = 0;

         for (int i = 1; i < cost.length; i++) {
            if (cost[i] < cost[best]) {
               best = i;
            }
         }

         if (cost[best] > 2.4F) {
            break;
         }

         float move = cost[best] + 0.03F;
         switch (best) {
            case 0:
               off.z -= move;
               break;
            case 1:
               off.z += move;
               break;
            case 2:
               off.x -= move;
               break;
            case 3:
               off.x += move;
               break;
            default:
               off.y -= move;
         }
      }

      return off.length() > 3.2F ? off.normalize(3.2F) : off;
   }

   private static void sound(String name) {
      CUES.clear();
      if (!name.isEmpty() && !(Settings.knifeVolume <= 0.0F)) {
         String s = SOUNDS.get(SHAPES.get(Math.clamp((long)Settings.knifeShape, 0, SHAPES.size() - 1)).file + "|" + name);
         if (s == null) {
            s = name.equals("draw") ? "0:knife_deploy1" : (name.equals("melee_2") ? "0:knife_slash2" : (name.startsWith("melee") ? "0:knife_slash1" : null));
         }

         if (s != null) {
            double now = time();

            for (String part : s.split(" ")) {
               int c = part.indexOf(58);
               CUES.add(new Knife.Cue(part.substring(c + 1), now + Double.parseDouble(part.substring(0, c))));
            }

            CUES.sort(Comparator.comparingDouble(Knife.Cue::at));
         }
      }
   }

   public static void frame() {
      if (!CUES.isEmpty()) {
         class_310 mc = class_310.method_1551();
         if (mc.field_1724 != null && replaces(mc.field_1724.method_6047())) {
            double now = time();

            while (!CUES.isEmpty() && CUES.getFirst().at <= now) {
               class_2960 id = class_2960.method_60655("anchurclient", "knife." + CUES.removeFirst().name);
               mc.method_1483().method_4873(class_1109.method_4757(class_3414.method_47908(id), 1.0F, Settings.knifeVolume / 100.0F));
            }
         } else {
            CUES.clear();
         }
      }
   }

   private Knife() {
   }

   private record Cue(String name, double at) {
   }

   private static enum Metal {
      BLADE,
      EDGE,
      HANDLE;
   }

   private static final class Model {
      final Knife.Shape shape;
      final KnifeRig rig;
      final Map<KnifeRig.Quad, Knife.Tone> tones = new IdentityHashMap<>();
      final KnifeMesh mesh;
      private final List<Matrix4f> rest = new ArrayList<>();
      final Matrix4f inHand;

      Model(Knife.Shape shape) throws Exception {
         this.shape = shape;
         this.rig = new KnifeRig(shape.file);
         boolean butterfly = shape.file.equals("butterfly");
         BufferedImage paint = Knife.picture(butterfly ? "buemerald_uv" : shape.file + "_uv");
         this.rig.pose("", 0.0, 0.0, 0.0);
         if (shape.blade > 0.0) {
            Vector3f grip = Knife.floats(this.rig.bone("righthand_pos").matrix).transformPosition(new Vector3f(-6.0F, 19.0F, 0.0F));
            Vector3f end = new Vector3f();
            float best = -1.0F;

            for (KnifeRig.Bone b : this.rig.bones) {
               if (b.parent == null || !left(b)) {
                  Matrix4f m = Knife.floats(b.matrix);

                  for (KnifeRig.Quad q : b.quads) {
                     for (double[] p : q.p) {
                        Vector3f v = m.transformPosition(new Vector3f((float)p[0], (float)p[1], (float)p[2]));
                        float d = v.distanceSquared(grip);
                        if (d > best) {
                           best = d;
                           end.set(v);
                        }
                     }
                  }
               }
            }

            this.tone(end, new Vector3f(grip).sub(end).normalize(), paint);
         } else {
            for (KnifeRig.Bone bx : this.rig.bones) {
               this.tone(bx, paint, butterfly);
            }
         }

         for (KnifeRig.Bone bx : this.rig.bones) {
            this.rest.add(Knife.floats(bx.matrix));
         }

         Matrix4f hand = Knife.floats(this.rig.bone("righthand_pos").matrix);
         Vector3f off = Knife.clearance(this.rig, hand, true);
         this.inHand = new Matrix4f().translate(5.0F - off.x, -10.0F - off.y, -off.z).mul(hand.invert(new Matrix4f()));
         this.mesh = new KnifeMesh(this.rig, Knife.picture(shape.file + "_uv"), new KnifeMesh.Toner() {
            @Override
            public int metal(KnifeRig.Quad q) {
               return Model.this.tones.get(q).metal.ordinal();
            }

            @Override
            public float[] along(KnifeRig.Quad q) {
               return Model.this.tones.get(q).along;
            }
         });
      }

      void shade() {
         this.mesh.shade(this.rig, this.rest, this.shape.blade == 0.0);
      }

      private static boolean left(KnifeRig.Bone b) {
         for (KnifeRig.Bone p = b; p != null; p = p.parent) {
            if (p.name.equals("knife_and_left")) {
               return true;
            }
         }

         return false;
      }

      private void tone(Vector3f end, Vector3f back, BufferedImage paint) {
         Map<KnifeRig.Quad, float[]> away = new IdentityHashMap<>();
         float length = 0.0F;

         for (KnifeRig.Bone b : this.rig.bones) {
            Matrix4f m = Knife.floats(b.matrix);

            for (KnifeRig.Quad q : b.quads) {
               float[] d = new float[4];

               for (int c = 0; c < 4; c++) {
                  d[c] = m.transformPosition(new Vector3f((float)q.p[c][0], (float)q.p[c][1], (float)q.p[c][2])).sub(end).dot(back);
                  length = Math.max(length, d[c]);
               }

               away.put(q, d);
            }
         }

         float root = (float)(length * this.shape.blade);
         away.forEach(
            (qx, dx) -> {
               float[] along = new float[4];

               for (int cx = 0; cx < 4; cx++) {
                  along[cx] = Math.clamp(1.0F - dx[cx] / root, 0.0F, 1.0F);
               }

               boolean blade = (dx[0] + dx[1] + dx[2] + dx[3]) / 4.0F < root;
               this.tones
                  .put(
                     qx,
                     new Knife.Tone(
                        !blade ? Knife.Metal.HANDLE : (Knife.lum(paint, this.middle(qx, 0), this.middle(qx, 1)) > 0.8 ? Knife.Metal.EDGE : Knife.Metal.BLADE),
                        along
                     )
                  );
            }
         );
      }

      private double middle(KnifeRig.Quad q, int c) {
         return (q.uv[c] + q.uv[c + 2] / 2.0) / (c == 0 ? this.rig.textureWidth : this.rig.textureHeight);
      }

      private void tone(KnifeRig.Bone b, BufferedImage paint, boolean butterfly) {
         double[] low = new double[]{1.0E9, 1.0E9, 1.0E9};
         double[] high = new double[]{-1.0E9, -1.0E9, -1.0E9};

         for (KnifeRig.Quad q : b.quads) {
            for (double[] p : q.p) {
               for (int c = 0; c < 3; c++) {
                  low[c] = Math.min(low[c], p[c]);
                  high[c] = Math.max(high[c], p[c]);
               }
            }
         }

         int l = 0;

         for (int c = 1; c < 3; c++) {
            if (high[c] - low[c] > high[l] - low[l]) {
               l = c;
            }
         }

         double from = low[l];
         double size = Math.max(1.0E-6, high[l] - from);
         boolean back = Math.abs(b.pivot[l] - from) > Math.abs(b.pivot[l] - high[l]);

         for (KnifeRig.Quad q : b.quads) {
            float[] along = new float[4];

            for (int cx = 0; cx < 4; cx++) {
               float t = (float)Math.clamp((q.p[cx][l] - from) / size, 0.0, 1.0);
               along[cx] = back ? 1.0F - t : t;
            }

            double u = this.middle(q, 0);
            double v = this.middle(q, 1);
            double light = Knife.lum(paint, u, v);
            Knife.Metal metal;
            if (butterfly) {
               int px = Knife.pixel(paint, u, v);
               int r = px >> 16 & 0xFF;
               int g = px >> 8 & 0xFF;
               metal = g > r + 20 ? Knife.Metal.BLADE : (r > 120 ? Knife.Metal.EDGE : Knife.Metal.HANDLE);
            } else {
               metal = light > 0.8 ? Knife.Metal.EDGE : (light > 0.4 ? Knife.Metal.BLADE : Knife.Metal.HANDLE);
            }

            this.tones.put(q, new Knife.Tone(metal, along));
         }
      }
   }

   private record Shape(String name, String file, double blade, Map<String, String> paints) {
   }

   private record Skin(String name, int handle, int... blade) {
   }

   private record Tone(Knife.Metal metal, float[] along) {
   }
}
