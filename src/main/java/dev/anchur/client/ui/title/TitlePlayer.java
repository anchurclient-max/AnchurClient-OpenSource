package dev.anchur.client.ui.title;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.util.Random;
import java.util.function.Supplier;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_10799;
import net.minecraft.class_1109;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_364;
import net.minecraft.class_437;
import net.minecraft.class_5599;
import net.minecraft.class_5602;
import net.minecraft.class_591;
import net.minecraft.class_630;
import net.minecraft.class_7920;
import net.minecraft.class_8685;
import net.minecraft.class_9848;
import org.lwjgl.glfw.GLFW;

public final class TitlePlayer {
   private static final Random RNG = new Random();
   private static final class_2960 SHADOW = class_2960.method_60655("anchurclient", "title_shadow");
   private static final float CY = 7.75F;
   private static final float MODEL_BLOCKS = 2.03125F;
   private static class_5599 modelSet;
   private static class_591 wide;
   private static class_591 slim;
   private static Supplier<class_8685> skin;
   private static boolean shadowReady;
   private static boolean placed;
   private static float px;
   private static float py;
   private static float vx;
   private static float vy;
   private static float ang;
   private static float omega;
   private static float facing;
   private static float walkPhase;
   private static float restTime;
   private static float hurt;
   private static float landCooldown;
   private static float life;
   private static boolean held;
   private static boolean pressed;
   private static boolean walkingNow;
   private static boolean wasDown = true;
   private static float grabOx;
   private static float grabOy;
   private static float pressX;
   private static float pressY;
   private static float pressTime;
   private static float mouseVx;
   private static float mouseVy;
   private static float mouseAx;
   private static float mouseAy;
   private static float lastMx;
   private static float lastMy;
   private static long lastNanos;
   private static int frame;
   private static int lastW;
   private static int lastH;
   private static float offX;
   private static float offY;

   private TitlePlayer() {
   }

   public static int tintFor(class_591 model) {
      if (model != null && (model == wide || model == slim) && !(hurt <= 0.0F)) {
         float k = Math.min(1.0F, hurt / 0.35F);
         int gb = Math.round(255.0F - 150.0F * k);
         return class_9848.method_61324(255, 255, gb, gb);
      } else {
         return -1;
      }
   }

   public static boolean isOurs(class_591 model) {
      return model != null && (model == wide || model == slim);
   }

   static float height(int sh) {
      return Math.max(60.0F, Math.min(230.0F, sh * 0.44F));
   }

   static float groundY(int sh) {
      return sh * 0.86F;
   }

   static float homeX(int sw, int sh) {
      float right = TitleMenu.columnRight(sw);
      return (right + sw) / 2.0F;
   }

   public static void render(class_437 screen, class_332 g) {
      class_310 mc = class_310.method_1551();
      int sw = screen.field_22789;
      int sh = screen.field_22790;
      if (ensureModels(mc)) {
         float H = height(sh);
         float W = H * 0.45F;
         float k = H / 120.0F;
         float ground = groundY(sh);
         float home = homeX(sw, sh);
         if (!placed || sw != lastW || sh != lastH) {
            if (!placed || px > sw || py > sh) {
               px = home;
               py = ground - H / 2.0F;
               omega = 0.0F;
               ang = 0.0F;
               vy = 0.0F;
               vx = 0.0F;
            }

            placed = true;
            lastW = sw;
            lastH = sh;
         }

         long now = System.nanoTime();
         float gap = lastNanos == 0L ? 1.0F : (float)(now - lastNanos) / 1.0E9F;
         float dt = gap > 0.25F ? 0.0F : Math.min(0.05F, gap);
         lastNanos = now;
         life += dt;
         double mxd = mc.field_1729.method_68879(mc.method_22683());
         double myd = mc.field_1729.method_68883(mc.method_22683());
         float mx = (float)mxd;
         float my = (float)myd;
         if (dt > 0.0F) {
            float ivx = (mx - lastMx) / dt;
            float ivy = (my - lastMy) / dt;
            float a = 1.0F - (float)Math.exp(-dt * 25.0F);
            float nvx = mouseVx + (ivx - mouseVx) * a;
            float nvy = mouseVy + (ivy - mouseVy) * a;
            float b = 1.0F - (float)Math.exp(-dt * 12.0F);
            mouseAx = mouseAx + ((nvx - mouseVx) / dt - mouseAx) * b;
            mouseAy = mouseAy + ((nvy - mouseVy) / dt - mouseAy) * b;
            mouseVx = nvx;
            mouseVy = nvy;
         }

         lastMx = mx;
         lastMy = my;
         boolean down = GLFW.glfwGetMouseButton(mc.method_22683().method_4490(), 0) == 1 && mc.field_1755 == screen;
         if (down && !wasDown && hits(mx, my, W, H) && !overWidget(screen, mx, my)) {
            pressed = true;
            pressX = mx;
            pressY = my;
            pressTime = life;
         }

         if (pressed && down && !held) {
            float ddx = mx - pressX;
            float ddy = my - pressY;
            if (ddx * ddx + ddy * ddy > 16.0F || life - pressTime > 0.2F) {
               pickUp(mx, my);
            }
         }

         if (!down && wasDown && pressed) {
            if (held) {
               throwIt(k);
            } else {
               hit(mx, k);
            }

            pressed = false;
            held = false;
         }

         if (!down) {
            pressed = false;
         }

         wasDown = down;
         float step = 0.004166667F;
         float left = dt;

         while (left > 1.0E-6F) {
            float h = Math.min(step, left);
            left -= h;
            simulate(h, mx, my, sw, sh, W, H, k, ground, home);
         }

         if (hurt > 0.0F) {
            hurt = Math.max(0.0F, hurt - dt);
         }

         if (landCooldown > 0.0F) {
            landCooldown -= dt;
         }

         drawShadow(mc, g, W, H, ground);
         g.method_71048();
         class_8685 s = skin.get();
         class_591 model = s.comp_1629() == class_7920.field_41122 ? slim : wide;
         pose(model, mx, my, sw, H, dt);
         submit(g, model, s.comp_1626().comp_3627(), H);
      }
   }

   private static void pickUp(float mx, float my) {
      held = true;
      float dx = px - mx;
      float dy = py - my;
      float c = (float)Math.cos(-ang);
      float sn = (float)Math.sin(-ang);
      grabOx = dx * c - dy * sn;
      grabOy = dx * sn + dy * c;
      restTime = 0.0F;
      play((class_3414)class_3417.field_14581.comp_349(), 1.25F, 0.5F);
   }

   private static void throwIt(float k) {
      float c = (float)Math.cos(ang);
      float sn = (float)Math.sin(ang);
      float rx = grabOx * c - grabOy * sn;
      float ry = grabOx * sn + grabOy * c;
      vx = mouseVx - omega * ry;
      vy = mouseVy + omega * rx;
      float max = 2600.0F * k;
      float sp = (float)Math.sqrt(vx * vx + vy * vy);
      if (sp > max) {
         vx *= max / sp;
         vy *= max / sp;
      }

      omega = omega + vx / (90.0F * k) * 0.35F;
      omega = clamp(omega, -22.0F, 22.0F);
      if (sp > 600.0F * k) {
         play(class_3417.field_14706, 1.1F, 0.45F);
      }
   }

   private static void hit(float mx, float k) {
      float dir = px >= mx ? 1.0F : -1.0F;
      if (Math.abs(px - mx) < 1.0F) {
         dir = RNG.nextBoolean() ? 1.0F : -1.0F;
      }

      vx = vx * 0.3F + dir * (240.0F + RNG.nextFloat() * 90.0F) * k;
      vy = Math.min(vy, 0.0F) - (360.0F + RNG.nextFloat() * 80.0F) * k;
      omega = omega + dir * (4.5F + RNG.nextFloat() * 3.0F);
      hurt = 0.35F;
      restTime = 0.0F;
      play(class_3417.field_14840, 0.95F + RNG.nextFloat() * 0.1F, 0.6F);
      play(class_3417.field_15115, 0.9F + RNG.nextFloat() * 0.2F, 0.9F);
   }

   private static void simulate(float h, float mx, float my, int sw, int sh, float W, float H, float k, float ground, float home) {
      float G = 1700.0F * k;
      if (held) {
         float c = (float)Math.cos(ang);
         float sn = (float)Math.sin(ang);
         float rx = grabOx * c - grabOy * sn;
         float ry = grabOx * sn + grabOy * c;
         float ax = clamp(mouseAx, -9000.0F * k, 9000.0F * k);
         float ay = clamp(mouseAy, -9000.0F * k, 9000.0F * k);
         float inertia = rx * rx + ry * ry + H * 0.32F * (H * 0.32F);
         float alpha = (rx * (G - ay) + ry * ax) / inertia;
         omega += alpha * h;
         omega = omega * (float)Math.exp(-2.6F * h);
         ang = wrap(ang + omega * h);
         c = (float)Math.cos(ang);
         sn = (float)Math.sin(ang);
         px = mx + grabOx * c - grabOy * sn;
         py = my + grabOx * sn + grabOy * c;
         vy = 0.0F;
         vx = 0.0F;
         walkingNow = false;
      } else {
         float ca = Math.abs((float)Math.cos(ang));
         float sa = Math.abs((float)Math.sin(ang));
         float ex = ca * W / 2.0F + sa * H / 2.0F;
         float ey = sa * W / 2.0F + ca * H / 2.0F;
         boolean onGround = py + ey >= ground - 0.75F;
         float upright = wrap(ang);
         boolean standing = Math.abs(upright) < 0.06F;
         boolean walking = onGround && standing && restTime > 0.25F && Math.abs(px - home) > 2.5F && Math.abs(vy) < 1.0F;
         walkingNow = walking;
         if (walking) {
            float dir = Math.signum(home - px);
            float speed = 62.0F * k;
            px = px + dir * Math.min(speed * h, Math.abs(home - px));
            vx = 0.0F;
            walkPhase += h * speed / (6.5F * k);
            facing = approach(facing, dir > 0.0F ? -1.5708F : 1.5708F, h * 9.0F);
         } else {
            vy += G * h;
            vx = vx * (float)Math.exp(-0.15F * h);
            px = px + vx * h;
            py = py + vy * h;
            ang = wrap(ang + omega * h);
            if (!onGround) {
               walkPhase += h * 14.0F;
            }
         }

         ca = Math.abs((float)Math.cos(ang));
         sa = Math.abs((float)Math.sin(ang));
         ex = ca * W / 2.0F + sa * H / 2.0F;
         ey = sa * W / 2.0F + ca * H / 2.0F;
         if (py + ey > ground) {
            float impact = vy;
            py = ground - ey;
            if (vy > 0.0F) {
               vy = -vy * 0.36F;
               if (Math.abs(vy) < 90.0F * k) {
                  vy = 0.0F;
               }

               omega *= 0.7F;
               vx *= 0.8F;
            }

            if (landCooldown <= 0.0F) {
               if (impact > 700.0F * k) {
                  play(class_3417.field_14794, 1.0F, 0.8F);
                  hurt = Math.max(hurt, 0.25F);
                  landCooldown = 0.15F;
               } else if (impact > 300.0F * k) {
                  play(class_3417.field_14778, 1.0F, 0.6F);
                  landCooldown = 0.15F;
               }
            }
         }

         if (px - ex < 0.0F) {
            px = ex;
            if (vx < 0.0F) {
               vx = -vx * 0.5F;
            }

            omega = -omega * 0.6F;
         } else if (px + ex > sw) {
            px = sw - ex;
            if (vx > 0.0F) {
               vx = -vx * 0.5F;
            }

            omega = -omega * 0.6F;
         }

         if (py - ey < 0.0F) {
            py = ey;
            if (vy < 0.0F) {
               vy = -vy * 0.4F;
            }
         }

         onGround = py + ey >= ground - 0.75F;
         if (onGround && !walking) {
            vx = vx * (float)Math.exp(-6.5F * h);
            omega = omega * (float)Math.exp(-5.0F * h);
            float quarter = (float) (Math.PI / 2);
            float target = Math.round(ang / quarter) * quarter;
            if (restTime < 0.55F) {
               omega = omega + (target - ang) * 60.0F * h;
            }
         }

         boolean calm = onGround && Math.abs(vx) < 18.0F * k && Math.abs(omega) < 0.6F && Math.abs(vy) < 1.0F;
         restTime = calm ? restTime + h : 0.0F;
         if (onGround && restTime > 0.55F && ang != 0.0F) {
            omega = 0.0F;
            ang = wrap(ang + (0.0F - wrap(ang)) * Math.min(1.0F, 7.0F * h));
            if (Math.abs(wrap(ang)) < 0.02F) {
               ang = 0.0F;
            }
         }
      }
   }

   private static void pose(class_591 m, float mx, float my, int sw, float H, float dt) {
      m.method_63514();
      float t = life;
      boolean flying = held || Math.abs(wrap(ang)) > 0.06F || Math.abs(vy) > 1.0F || Math.abs(vx) > 30.0F;
      boolean standing = !flying && Math.abs(wrap(ang)) < 0.06F;
      boolean walking = standing && walkingNow;
      if (flying) {
         float f = held ? 9.0F : 16.0F;
         m.field_3401.field_3654 = -2.7F + (float)Math.sin(t * f) * 0.35F;
         m.field_27433.field_3654 = -2.7F + (float)Math.sin(t * f + 1.7F) * 0.35F;
         m.field_3401.field_3674 = 0.35F + (float)Math.sin(t * f * 1.3F) * 0.3F;
         m.field_27433.field_3674 = -0.35F - (float)Math.sin(t * f * 1.3F + 0.8F) * 0.3F;
         float legs = held ? (float)Math.sin(t * 5.0F) * 0.35F - omega * 0.04F : (float)Math.sin(t * 13.0F) * 0.7F;
         m.field_3392.field_3654 = legs;
         m.field_3397.field_3654 = -legs;
         m.field_3392.field_3674 = 0.08F;
         m.field_3397.field_3674 = -0.08F;
         m.field_3398.field_3654 = held ? 0.25F : (float)Math.sin(t * 9.0F) * 0.2F;
      } else if (walking) {
         float c = (float)Math.cos(walkPhase);
         m.field_3401.field_3654 = -c * 0.9F;
         m.field_27433.field_3654 = c * 0.9F;
         m.field_3392.field_3654 = c * 1.1F;
         m.field_3397.field_3654 = -c * 1.1F;
      } else {
         float ticks = t * 20.0F;
         m.field_3401.field_3674 = (float)Math.cos(ticks * 0.09F) * 0.05F + 0.05F;
         m.field_27433.field_3674 = -((float)Math.cos(ticks * 0.09F) * 0.05F + 0.05F);
         m.field_3401.field_3654 = (float)Math.sin(ticks * 0.067F) * 0.05F;
         m.field_27433.field_3654 = -((float)Math.sin(ticks * 0.067F)) * 0.05F;
         if (standing) {
            float lx = clamp((mx - px) / (sw * 0.35F), -1.0F, 1.0F);
            float ly = clamp((my - (py - H * 0.38F)) / (H * 1.2F), -1.0F, 1.0F);
            m.field_3398.field_3675 = -lx * 0.9F;
            m.field_3398.field_3654 = ly * 0.55F;
            facing = approach(facing, -lx * 0.35F, dt * 3.0F);
         }
      }

      if (hurt > 0.0F) {
         float shake = hurt / 0.35F;
         m.field_3398.field_3674 = m.field_3398.field_3674 + (float)Math.sin(t * 60.0F) * 0.12F * shake;
      }

      class_630 root = m.method_63512();
      root.field_3675 = facing;
      root.field_3674 = ang;
      float sn = (float)Math.sin(ang);
      float cs = (float)Math.cos(ang);
      root.field_3657 = offX + 7.75F * sn;
      root.field_3656 = offY + 7.75F - 7.75F * cs;
   }

   private static void submit(class_332 g, class_591 model, class_2960 texture, float H) {
      float scale = H / 2.03125F;
      int size = (int)Math.ceil(scale * 2.45F) + 6;
      int x0 = Math.round(px - size / 2.0F);
      int y0 = Math.round(py - size / 2.0F);
      float ox = x0 + size / 2.0F;
      float oy = y0 + size;
      offX = (px - ox) * 16.0F / scale;
      offY = ((py - oy) / scale + 1.601F) * 16.0F - 7.75F;
      class_630 root = model.method_63512();
      float sn = (float)Math.sin(ang);
      float cs = (float)Math.cos(ang);
      root.field_3657 = offX + 7.75F * sn;
      root.field_3656 = offY + 7.75F - 7.75F * cs;
      float jitter = (frame++ & 1) == 0 ? 0.0F : 0.001F;
      g.method_70854(model, texture, scale, jitter, 0.0F, -1.0625F, x0, y0, x0 + size, y0 + size);
   }

   private static void drawShadow(class_310 mc, class_332 g, float W, float H, float ground) {
      if (!shadowReady) {
         makeShadow(mc);
      }

      float ca = Math.abs((float)Math.cos(ang));
      float sa = Math.abs((float)Math.sin(ang));
      float ey = sa * W / 2.0F + ca * H / 2.0F;
      float ex = ca * W / 2.0F + sa * H / 2.0F;
      float above = Math.max(0.0F, ground - (py + ey));
      float fade = Math.max(0.0F, 1.0F - above / (H * 1.1F));
      if (!(fade <= 0.01F)) {
         float sw2 = (ex * 2.0F + W * 0.5F) * (0.6F + 0.4F * fade);
         float shh = Math.max(4.0F, H * 0.07F);
         int x = Math.round(px - sw2 / 2.0F);
         int y = Math.round(ground - shh / 2.0F);
         int alpha = Math.round(150.0F * fade);
         g.method_25293(
            class_10799.field_56883, SHADOW, x, y, 0.0F, 0.0F, Math.round(sw2), Math.round(shh), 64, 32, 64, 32, class_9848.method_61324(alpha, 255, 255, 255)
         );
      }
   }

   private static void makeShadow(class_310 mc) {
      class_1043 t = new class_1043(() -> "vice title shadow", 64, 32, false) {
         {
            this.field_63613 = RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR);
         }
      };
      class_1011 img = t.method_4525();
      if (img != null) {
         for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 64; x++) {
               float dx = (x + 0.5F - 32.0F) / 32.0F;
               float dy = (y + 0.5F - 16.0F) / 16.0F;
               float d = (float)Math.sqrt(dx * dx + dy * dy);
               float a = Math.max(0.0F, 1.0F - d);
               a = a * a * (3.0F - 2.0F * a);
               img.method_61941(x, y, class_9848.method_61324(Math.round(a * 255.0F), 0, 0, 0));
            }
         }

         t.method_4524();
      }

      mc.method_1531().method_4616(SHADOW, t);
      shadowReady = true;
   }

   private static boolean ensureModels(class_310 mc) {
      class_5599 set = mc.method_31974();
      if (set == null) {
         return false;
      } else {
         if (set != modelSet || wide == null) {
            try {
               wide = new class_591(set.method_32072(class_5602.field_27577), false);
               slim = new class_591(set.method_32072(class_5602.field_27581), true);
               modelSet = set;
            } catch (Throwable var3) {
               return false;
            }
         }

         if (skin == null) {
            skin = mc.method_1582().method_73544(mc.method_53462(), false);
         }

         return true;
      }
   }

   private static boolean hits(float mx, float my, float W, float H) {
      float dx = mx - px;
      float dy = my - py;
      float c = (float)Math.cos(-ang);
      float s = (float)Math.sin(-ang);
      float lx = dx * c - dy * s;
      float ly = dx * s + dy * c;
      return Math.abs(lx) <= W / 2.0F + 3.0F && Math.abs(ly) <= H / 2.0F + 3.0F;
   }

   private static boolean overWidget(class_437 screen, float mx, float my) {
      for (class_364 l : screen.method_25396()) {
         if (l.method_25405(mx, my)) {
            return true;
         }
      }

      return false;
   }

   private static void play(class_3414 e, float pitch, float volume) {
      class_310.method_1551().method_1483().method_4873(class_1109.method_4757(e, pitch, volume));
   }

   private static float wrap(float a) {
      float twoPi = (float) (Math.PI * 2);
      a %= twoPi;
      if (a > Math.PI) {
         a -= twoPi;
      }

      if (a < -Math.PI) {
         a += twoPi;
      }

      return a;
   }

   private static float approach(float a, float b, float rate) {
      return a + (b - a) * Math.min(1.0F, rate);
   }

   private static float clamp(float v, float lo, float hi) {
      return v < lo ? lo : (v > hi ? hi : v);
   }
}
