package dev.anchur.client.ui;

import dev.anchur.client.config.Settings;
import java.util.HashMap;
import java.util.Map;

public final class Anim {
   private static final Map<String, float[]> VALUES = new HashMap<>();
   public static float dt = 0.016F;

   public static float to(String id, float target, float speed) {
      float[] v = VALUES.get(id);
      if (v == null) {
         v = new float[]{target};
         VALUES.put(id, v);
         return target;
      } else if (!Settings.animations) {
         v[0] = target;
         return target;
      } else {
         float k = 1.0F - (float)Math.exp(-dt * speed * Settings.animationSpeed);
         v[0] += (target - v[0]) * k;
         if (Math.abs(target - v[0]) < 5.0E-4F) {
            v[0] = target;
         }

         return v[0];
      }
   }

   public static float to(String id, float target, float speed, float initial) {
      if (!VALUES.containsKey(id)) {
         VALUES.put(id, new float[]{Settings.animations ? initial : target});
      }

      return to(id, target, speed);
   }

   public static float spring(String id, float target, float speed) {
      float[] v = VALUES.get(id);
      if (v == null || v.length < 2) {
         v = new float[]{v == null ? target : v[0], 0.0F};
         VALUES.put(id, v);
      }

      if (!Settings.animations) {
         v[0] = target;
         v[1] = 0.0F;
         return target;
      } else {
         float w = speed * Settings.animationSpeed;
         float e = (float)Math.exp(-w * dt);
         float d = v[0] - target;
         float t = (v[1] + w * d) * dt;
         v[0] = target + (d + t) * e;
         v[1] = (v[1] - w * t) * e;
         if (Math.abs(target - v[0]) < 5.0E-4F && Math.abs(v[1]) < 0.005F) {
            v[0] = target;
            v[1] = 0.0F;
         }

         return v[0];
      }
   }

   public static void set(String id, float value) {
      float[] v = VALUES.get(id);
      if (v == null) {
         VALUES.put(id, new float[]{value});
      } else {
         v[0] = value;
         if (v.length > 1) {
            v[1] = 0.0F;
         }
      }
   }

   public static float get(String id, float def) {
      float[] v = VALUES.get(id);
      return v == null ? def : v[0];
   }

   public static float clamp01(float t) {
      return t < 0.0F ? 0.0F : (t > 1.0F ? 1.0F : t);
   }

   public static float easeOutCubic(float t) {
      t = clamp01(t);
      float f = 1.0F - t;
      return 1.0F - f * f * f;
   }

   public static float easeInOutCubic(float t) {
      t = clamp01(t);
      return t < 0.5F ? 4.0F * t * t * t : 1.0F - (float)Math.pow(-2.0F * t + 2.0F, 3.0) / 2.0F;
   }

   public static float easeOutBack(float t) {
      t = clamp01(t);
      float c1 = 1.40158F;
      float c3 = c1 + 1.0F;
      return 1.0F + c3 * (float)Math.pow(t - 1.0F, 3.0) + c1 * (float)Math.pow(t - 1.0F, 2.0);
   }

   public static float easeOutExpo(float t) {
      t = clamp01(t);
      return t >= 1.0F ? 1.0F : 1.0F - (float)Math.pow(2.0, -10.0F * t);
   }

   private Anim() {
   }
}
