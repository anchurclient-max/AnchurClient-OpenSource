package dev.anchur.client.render.knife;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import org.joml.Matrix4d;
import org.joml.Vector3d;

final class KnifeRig {
   private static final Set<String> HANDS = Set.of("righthand", "lefthand", "righthand_pos", "lefthand_pos", "thirdperson_hand");
   final List<KnifeRig.Bone> bones = new ArrayList<>();
   final double[] eye;
   final double textureWidth;
   final double textureHeight;
   double armWidth = 4.0;
   private final Map<String, KnifeRig.Bone> byName = new HashMap<>();
   private final Map<String, KnifeRig.Clip> clips = new HashMap<>();

   KnifeRig(String file) throws Exception {
      JsonObject geometry = read("geo/" + file + "_geo.json").getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
      JsonObject description = geometry.getAsJsonObject("description");
      this.textureWidth = num(description.get("texture_width"), 64.0);
      this.textureHeight = num(description.get("texture_height"), 64.0);
      JsonArray source = geometry.getAsJsonArray("bones");

      for (JsonElement el : source) {
         JsonObject raw = el.getAsJsonObject();
         KnifeRig.Bone bone = new KnifeRig.Bone();
         bone.name = raw.get("name").getAsString();
         bone.pivot = mirror(vec(raw.get("pivot"), 3));
         bone.rotation = vec(raw.get("rotation"), 3);
         JsonArray cubes = raw.has("cubes") ? raw.getAsJsonArray("cubes") : new JsonArray();
         if (bone.name.equals("righthand_pos") && !cubes.isEmpty()) {
            this.armWidth = vec(cubes.get(0).getAsJsonObject().get("size"), 3)[0];
         }

         if (!HANDS.contains(bone.name)) {
            for (JsonElement c : cubes) {
               cube(c.getAsJsonObject(), bone.quads);
            }
         }

         this.bones.add(bone);
         this.byName.put(bone.name, bone);
      }

      for (JsonElement el : source) {
         JsonObject rawx = el.getAsJsonObject();
         if (rawx.has("parent")) {
            this.byName.get(rawx.get("name").getAsString()).parent = this.byName.get(rawx.get("parent").getAsString());
         }
      }

      KnifeRig.Bone view = this.byName.get("idle_view");
      this.eye = view == null ? new double[]{-3.4563, 3.4656, -0.7687} : view.pivot;

      for (Entry<String, JsonElement> e : read("anim/" + file + ".json").getAsJsonObject("animations").entrySet()) {
         this.clips.put(e.getKey(), clip(e.getValue().getAsJsonObject()));
      }

      this.pose("static_idle", 0.0, 0.0, 0.0);
      this.separate();
   }

   private static JsonObject read(String path) throws Exception {
      JsonObject var2;
      try (InputStream in = KnifeRig.class.getResourceAsStream("/assets/anchurclient/knives/" + path)) {
         if (in == null) {
            throw new IllegalStateException("missing " + path);
         }

         var2 = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
      }

      return var2;
   }

   private static double num(JsonElement e, double def) {
      if (e != null && e.isJsonPrimitive()) {
         try {
            return e.getAsDouble();
         } catch (NumberFormatException var4) {
            return def;
         }
      } else {
         return def;
      }
   }

   private static double[] vec(JsonElement e, int n) {
      double[] v = new double[n];
      if (e != null && e.isJsonArray()) {
         for (int i = 0; i < n && i < e.getAsJsonArray().size(); i++) {
            v[i] = num(e.getAsJsonArray().get(i), 0.0);
         }
      }

      return v;
   }

   private static double[] value(JsonElement e) {
      if (e != null && e.isJsonPrimitive()) {
         double d = num(e, 0.0);
         return new double[]{d, d, d};
      } else {
         return vec(e, 3);
      }
   }

   private static double[] mirror(double[] p) {
      return new double[]{-p[0], p[1], p[2]};
   }

   private static Matrix4d euler(double[] r) {
      return new Matrix4d().rotateZ(Math.toRadians(r[2])).rotateY(Math.toRadians(-r[1])).rotateX(Math.toRadians(-r[0]));
   }

   private static void cube(JsonObject cube, List<KnifeRig.Quad> quads) {
      double[] o = vec(cube.get("origin"), 3);
      double[] size = vec(cube.get("size"), 3);
      double grow = num(cube.get("inflate"), 0.0);
      double x1 = -(o[0] + size[0]) - grow;
      double x2 = -o[0] + grow;
      double y1 = o[1] - grow;
      double y2 = o[1] + size[1] + grow;
      double z1 = o[2] - grow;
      double z2 = o[2] + size[2] + grow;
      Matrix4d m = new Matrix4d();
      if (cube.has("rotation")) {
         double[] p = mirror(vec(cube.get("pivot"), 3));
         m.translate(p[0], p[1], p[2]).mul(euler(vec(cube.get("rotation"), 3))).translate(-p[0], -p[1], -p[2]);
      }

      if (cube.has("uv") && cube.get("uv").isJsonObject()) {
         JsonObject f = cube.getAsJsonObject("uv");
         face(quads, m, f, "up", x2, y2, z2, x1, y2, z2, x1, y2, z1, x2, y2, z1);
         face(quads, m, f, "down", x2, y1, z1, x1, y1, z1, x1, y1, z2, x2, y1, z2);
         face(quads, m, f, "north", x2, y2, z1, x1, y2, z1, x1, y1, z1, x2, y1, z1);
         face(quads, m, f, "south", x1, y2, z2, x2, y2, z2, x2, y1, z2, x1, y1, z2);
         face(quads, m, f, "west", x1, y2, z1, x1, y2, z2, x1, y1, z2, x1, y1, z1);
         face(quads, m, f, "east", x2, y2, z2, x2, y2, z1, x2, y1, z1, x2, y1, z2);
      }
   }

   private static void face(List<KnifeRig.Quad> quads, Matrix4d m, JsonObject faces, String name, double... c) {
      if (faces.has(name)) {
         JsonObject f = faces.getAsJsonObject(name);
         double[] uv = vec(f.get("uv"), 2);
         double[] size = vec(f.get("uv_size"), 2);
         if (size[0] != 0.0 && size[1] != 0.0) {
            KnifeRig.Quad q = new KnifeRig.Quad();

            for (int i = 0; i < 4; i++) {
               Vector3d v = m.transformPosition(new Vector3d(c[i * 3], c[i * 3 + 1], c[i * 3 + 2]));
               q.p[i] = new double[]{v.x, v.y, v.z};
            }

            q.uv[0] = uv[0];
            q.uv[1] = uv[1];
            q.uv[2] = size[0];
            q.uv[3] = size[1];
            quads.add(q);
         }
      }
   }

   private static KnifeRig.Clip clip(JsonObject raw) {
      Map<String, Map<String, KnifeRig.Channel>> bones = new HashMap<>();
      double length = num(raw.get("animation_length"), 0.0);
      if (raw.has("bones")) {
         for (Entry<String, JsonElement> bone : raw.getAsJsonObject("bones").entrySet()) {
            Map<String, KnifeRig.Channel> channels = new HashMap<>();

            for (Entry<String, JsonElement> c : bone.getValue().getAsJsonObject().entrySet()) {
               KnifeRig.Channel ch = channel(c.getValue());
               if (ch != null) {
                  channels.put(c.getKey(), ch);
                  length = Math.max(length, ch.times[ch.times.length - 1]);
               }
            }

            bones.put(bone.getKey(), channels);
         }
      }

      return new KnifeRig.Clip(length, bones);
   }

   private static KnifeRig.Channel channel(JsonElement raw) {
      if (!raw.isJsonObject()) {
         double[] v = value(raw);
         return new KnifeRig.Channel(new double[]{0.0}, new double[][]{v}, new double[][]{v}, new boolean[1]);
      } else {
         List<Entry<String, JsonElement>> keys = new ArrayList<>(raw.getAsJsonObject().entrySet());
         if (keys.isEmpty()) {
            return null;
         } else {
            keys.sort(Comparator.comparingDouble(e -> Double.parseDouble(e.getKey())));
            int n = keys.size();
            KnifeRig.Channel c = new KnifeRig.Channel(new double[n], new double[n][], new double[n][], new boolean[n]);

            for (int i = 0; i < n; i++) {
               c.times[i] = Double.parseDouble(keys.get(i).getKey());
               JsonElement v = keys.get(i).getValue();
               if (v.isJsonObject()) {
                  JsonObject k = v.getAsJsonObject();
                  c.out[i] = value(k.has("post") ? k.get("post") : k.get("pre"));
                  c.in[i] = k.has("pre") ? value(k.get("pre")) : c.out[i];
                  c.curved[i] = k.has("lerp_mode") && k.get("lerp_mode").getAsString().equals("catmullrom");
               } else {
                  c.in[i] = c.out[i] = value(v);
               }
            }

            return c;
         }
      }
   }

   private void separate() {
      List<KnifeRig.Face> faces = new ArrayList<>();

      for (KnifeRig.Bone b : this.bones) {
         for (KnifeRig.Quad q : b.quads) {
            double[][] at = new double[4][];

            for (int i = 0; i < 4; i++) {
               Vector3d v = b.matrix.transformPosition(new Vector3d(q.p[i][0], q.p[i][1], q.p[i][2]));
               at[i] = new double[]{v.x, v.y, v.z};
            }

            double[] n = normal(at);
            double[] own = normal(q.p);
            if (n != null && own != null) {
               double depth = dot(n, at[0]);
               double moved = depth + 0.003;
               List<KnifeRig.Face> under = new ArrayList<>();

               for (KnifeRig.Face o : faces) {
                  if (Math.abs(o.depth - depth) < 0.3 && dot(o.normal, n) > 0.9999 && overlap(o.at, at) && overlap(at, o.at)) {
                     under.add(o);
                  }
               }

               under.sort(Comparator.comparingDouble(KnifeRig.Face::depth));

               for (KnifeRig.Face ox : under) {
                  if (Math.abs(ox.depth - moved) < 0.0045) {
                     moved = ox.depth + 0.005;
                  }
               }

               faces.add(new KnifeRig.Face(at, n, moved));

               for (double[] p : q.p) {
                  for (int c = 0; c < 3; c++) {
                     p[c] += own[c] * (moved - depth);
                  }
               }
            }
         }
      }
   }

   private static double[] normal(double[][] p) {
      double[] a = new double[3];
      double[] b = new double[3];
      double[] n = new double[3];

      for (int c = 0; c < 3; c++) {
         a[c] = p[3][c] - p[0][c];
         b[c] = p[1][c] - p[0][c];
      }

      for (int c = 0; c < 3; c++) {
         n[c] = a[(c + 1) % 3] * b[(c + 2) % 3] - a[(c + 2) % 3] * b[(c + 1) % 3];
      }

      double length = Math.sqrt(dot(n, n));
      if (length < 1.0E-9) {
         return null;
      } else {
         for (int c = 0; c < 3; c++) {
            n[c] /= length;
         }

         return n;
      }
   }

   private static double dot(double[] a, double[] b) {
      return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
   }

   private static boolean overlap(double[][] a, double[][] b) {
      for (int edge = 1; edge <= 3; edge += 2) {
         double[] e = new double[3];

         for (int c = 0; c < 3; c++) {
            e[c] = a[edge][c] - a[0][c];
         }

         double length = Math.sqrt(dot(e, e));
         double start = dot(e, a[0]) / length;
         double lo = Double.MAX_VALUE;
         double hi = -Double.MAX_VALUE;

         for (double[] p : b) {
            double d = dot(e, p) / length - start;
            lo = Math.min(lo, d);
            hi = Math.max(hi, d);
         }

         if (hi < 0.01 || lo > length - 0.01) {
            return false;
         }
      }

      return true;
   }

   boolean has(String clip) {
      return this.clips.containsKey(clip);
   }

   double length(String clip) {
      KnifeRig.Clip c = this.clips.get(clip);
      return c == null ? 0.0 : c.length;
   }

   KnifeRig.Bone bone(String name) {
      return this.byName.get(name);
   }

   void pose(String name, double time, double idleTime, double idle) {
      KnifeRig.Clip clip = this.clips.get(name);
      KnifeRig.Clip rest = this.clips.get("static_idle");
      double restTime = rest != null && rest.length > 0.0 ? idleTime % rest.length : 0.0;

      for (KnifeRig.Bone b : this.bones) {
         b.posed = false;
      }

      for (KnifeRig.Bone b : this.bones) {
         this.pose(b, clip == null ? rest : clip, clip == null ? restTime : time, rest, restTime, clip == null ? 0.0 : idle);
      }
   }

   private void pose(KnifeRig.Bone b, KnifeRig.Clip clip, double time, KnifeRig.Clip rest, double restTime, double idle) {
      if (!b.posed) {
         b.posed = true;
         double[] r = blend(b, "rotation", clip, time, rest, restTime, idle, 0.0);
         double[] p = blend(b, "position", clip, time, rest, restTime, idle, 0.0);
         double[] s = blend(b, "scale", clip, time, rest, restTime, idle, 1.0);

         for (int i = 0; i < 3; i++) {
            r[i] += b.rotation[i];
         }

         Matrix4d m = new Matrix4d();
         if (b.parent != null) {
            this.pose(b.parent, clip, time, rest, restTime, idle);
            m.set(b.parent.matrix);
         }

         b.matrix = m.translate(-p[0], p[1], p[2])
            .translate(b.pivot[0], b.pivot[1], b.pivot[2])
            .mul(euler(r))
            .scale(s[0], s[1], s[2])
            .translate(-b.pivot[0], -b.pivot[1], -b.pivot[2]);
      }
   }

   private static double[] blend(
      KnifeRig.Bone b, String channel, KnifeRig.Clip clip, double time, KnifeRig.Clip rest, double restTime, double idle, double fallback
   ) {
      double[] a = sample(clip, b, channel, time, fallback);
      if (idle <= 0.0) {
         return a;
      } else {
         double[] r = sample(rest, b, channel, restTime, fallback);

         for (int i = 0; i < 3; i++) {
            double d = r[i] - a[i];
            if (channel.equals("rotation")) {
               d = Math.IEEEremainder(d, 360.0);
            }

            a[i] += d * idle;
         }

         return a;
      }
   }

   private static double[] sample(KnifeRig.Clip clip, KnifeRig.Bone b, String channel, double time, double fallback) {
      Map<String, KnifeRig.Channel> channels = clip == null ? null : clip.bones.get(b.name);
      KnifeRig.Channel c = channels == null ? null : channels.get(channel);
      return c == null ? new double[]{fallback, fallback, fallback} : (double[])c.at(time).clone();
   }

   static final class Bone {
      String name;
      KnifeRig.Bone parent;
      double[] pivot;
      double[] rotation;
      final List<KnifeRig.Quad> quads = new ArrayList<>();
      Matrix4d matrix = new Matrix4d();
      private boolean posed;
   }

   private record Channel(double[] times, double[][] in, double[][] out, boolean[] curved) {
      double[] at(double t) {
         int n = this.times.length;
         if (t <= this.times[0]) {
            return this.out[0];
         } else if (t >= this.times[n - 1]) {
            return this.in[n - 1];
         } else {
            int i = Arrays.binarySearch(this.times, t);
            if (i >= 0) {
               return this.out[i];
            } else {
               int b = -i - 1;
               int a = b - 1;
               double k = (t - this.times[a]) / (this.times[b] - this.times[a]);
               double[] v = new double[3];

               for (int c = 0; c < 3; c++) {
                  double p1 = this.out[a][c];
                  double p2 = this.in[b][c];
                  if (!this.curved[a] && !this.curved[b]) {
                     v[c] = p1 + (p2 - p1) * k;
                  } else {
                     double p0 = a > 0 ? this.out[a - 1][c] : p1;
                     double p3 = b < n - 1 ? this.in[b + 1][c] : p2;
                     v[c] = 0.5 * (2.0 * p1 + (p2 - p0) * k + (2.0 * p0 - 5.0 * p1 + 4.0 * p2 - p3) * k * k + (3.0 * p1 - p0 - 3.0 * p2 + p3) * k * k * k);
                  }
               }

               return v;
            }
         }
      }
   }

   private record Clip(double length, Map<String, Map<String, KnifeRig.Channel>> bones) {
   }

   private record Face(double[][] at, double[] normal, double depth) {
   }

   static final class Quad {
      final double[][] p = new double[4][];
      final double[] uv = new double[4];
   }
}
