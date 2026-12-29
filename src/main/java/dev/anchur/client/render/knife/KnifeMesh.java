package dev.anchur.client.render.knife;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.joml.Matrix4f;
import org.joml.Vector3f;

final class KnifeMesh {
   final List<List<KnifeMesh.Cell>> cells = new ArrayList<>();
   private static final int RAYS = 40;
   private static final float REACH = 2.2F;

   KnifeMesh(KnifeRig rig, BufferedImage paint, KnifeMesh.Toner toner) {
      for (KnifeRig.Bone b : rig.bones) {
         List<KnifeMesh.Cell> out = new ArrayList<>();
         List<KnifeRig.Quad> quads = b.quads;
         Vector3f[] normals = new Vector3f[quads.size()];

         for (int i = 0; i < normals.length; i++) {
            normals[i] = normal(quads.get(i));
         }

         for (int i = 0; i < normals.length; i++) {
            if (normals[i] != null) {
               KnifeRig.Quad q = quads.get(i);
               Vector3f[] round = new Vector3f[4];

               for (int c = 0; c < 4; c++) {
                  round[c] = round(quads, normals, i, q.p[c]);
               }

               cut(rig, q, normals[i], round, paint, toner.metal(q), toner.along(q), out);
            }
         }

         this.cells.add(out);
      }
   }

   private static Vector3f normal(KnifeRig.Quad q) {
      Vector3f a = vec(q.p[3]).sub(vec(q.p[0]));
      Vector3f b = vec(q.p[1]).sub(vec(q.p[0]));
      Vector3f n = a.cross(b);
      return n.lengthSquared() < 1.0E-12F ? null : n.normalize();
   }

   private static Vector3f vec(double[] p) {
      return new Vector3f((float)p[0], (float)p[1], (float)p[2]);
   }

   private static Vector3f round(List<KnifeRig.Quad> quads, Vector3f[] normals, int own, double[] at) {
      Vector3f sum = new Vector3f(normals[own]);

      for (int i = 0; i < normals.length; i++) {
         if (i != own && normals[i] != null && !(normals[i].dot(normals[own]) < 0.62F)) {
            for (double[] p : quads.get(i).p) {
               double dx = p[0] - at[0];
               double dy = p[1] - at[1];
               double dz = p[2] - at[2];
               if (dx * dx + dy * dy + dz * dz < 0.0036) {
                  sum.add(normals[i]);
                  break;
               }
            }
         }
      }

      return sum.normalize();
   }

   private static void cut(
      KnifeRig rig, KnifeRig.Quad q, Vector3f flat, Vector3f[] round, BufferedImage paint, int metal, float[] along, List<KnifeMesh.Cell> out
   ) {
      float w = vec(q.p[0]).distance(vec(q.p[1]));
      float h = vec(q.p[0]).distance(vec(q.p[3]));
      int nx = Math.clamp((long)((int)Math.ceil(w / 0.9F)), 1, 10);
      int ny = Math.clamp((long)((int)Math.ceil(h / 0.9F)), 1, 10);

      for (int j = 0; j < ny; j++) {
         for (int i = 0; i < nx; i++) {
            KnifeMesh.Cell c = new KnifeMesh.Cell();

            for (int k = 0; k < 4; k++) {
               float s = (float)(i + (k != 1 && k != 2 ? 0 : 1)) / nx;
               float t = (float)(j + (k >= 2 ? 1 : 0)) / ny;
               float[] f = new float[]{(1.0F - s) * (1.0F - t), s * (1.0F - t), s * t, (1.0F - s) * t};
               Vector3f n = new Vector3f();

               for (int e = 0; e < 4; e++) {
                  for (int a = 0; a < 3; a++) {
                     c.p[k * 3 + a] = c.p[k * 3 + a] + (float)q.p[e][a] * f[e];
                  }

                  n.fma(f[e], round[e]);
                  c.along[k] = c.along[k] + along[e] * f[e];
               }

               n.normalize();
               c.n[k * 3] = n.x;
               c.n[k * 3 + 1] = n.y;
               c.n[k * 3 + 2] = n.z;
               c.uv[k * 2] = (float)((q.uv[0] + q.uv[2] * s) / rig.textureWidth);
               c.uv[k * 2 + 1] = (float)((q.uv[1] + q.uv[3] * t) / rig.textureHeight);
            }

            int clear = 0;

            for (int y = 0; y < 4; y++) {
               for (int x = 0; x < 4; x++) {
                  float s = (x + 0.5F) / 4.0F;
                  float t = (y + 0.5F) / 4.0F;
                  int px = Math.clamp((long)((int)((c.uv[0] + (c.uv[4] - c.uv[0]) * s) * paint.getWidth())), 0, paint.getWidth() - 1);
                  int py = Math.clamp((long)((int)((c.uv[1] + (c.uv[5] - c.uv[1]) * t) * paint.getHeight())), 0, paint.getHeight() - 1);
                  if (paint.getRGB(px, py) >>> 24 < 26) {
                     clear++;
                  }
               }
            }

            if (clear != 16) {
               c.solid = clear == 0;
               c.metal = metal;
               c.size = Math.max(w / nx, h / ny);
               c.area = w / nx * (h / ny) * (16 - clear) / 16.0F;
               c.flat[0] = flat.x;
               c.flat[1] = flat.y;
               c.flat[2] = flat.z;
               out.add(c);
            }
         }
      }
   }

   void shade(KnifeRig rig, List<Matrix4f> rest, boolean apart) {
      record Wall(Vector3f a, Vector3f b, Vector3f c, Vector3f d, Vector3f mid, float radius, int bone) {
      }

      List<Wall> walls = new ArrayList<>();

      for (int b = 0; b < rig.bones.size(); b++) {
         for (KnifeRig.Quad q : rig.bones.get(b).quads) {
            Vector3f[] v = new Vector3f[4];

            for (int c = 0; c < 4; c++) {
               v[c] = rest.get(b).transformPosition(vec(q.p[c]));
            }

            Vector3f mid = new Vector3f(v[0]).add(v[2]).mul(0.5F);
            walls.add(new Wall(v[0], v[1], v[2], v[3], mid, Math.max(mid.distance(v[0]), mid.distance(v[1])), b));
         }
      }

      Map<String, Float> known = new HashMap<>();
      Map<String, float[]> shared = new HashMap<>();

      for (int b = 0; b < this.cells.size(); b++) {
         Matrix4f m = rest.get(b);

         for (KnifeMesh.Cell cell : this.cells.get(b)) {
            for (int k = 0; k < 4; k++) {
               Vector3f n = m.transformDirection(new Vector3f(cell.n[k * 3], cell.n[k * 3 + 1], cell.n[k * 3 + 2])).normalize();
               float in = 0.08F;
               Vector3f at = new Vector3f();

               for (int e = 0; e < 4; e++) {
                  at.add(
                     cell.p[e * 3] * (e == k ? 1.0F - in + in / 4.0F : in / 4.0F),
                     cell.p[e * 3 + 1] * (e == k ? 1.0F - in + in / 4.0F : in / 4.0F),
                     cell.p[e * 3 + 2] * (e == k ? 1.0F - in + in / 4.0F : in / 4.0F)
                  );
               }

               m.transformPosition(at).fma(0.04F, n);
               String key = b
                  + ":"
                  + Math.round(at.x * 12.0F)
                  + ","
                  + Math.round(at.y * 12.0F)
                  + ","
                  + Math.round(at.z * 12.0F)
                  + ":"
                  + Math.round(n.x * 3.0F)
                  + ","
                  + Math.round(n.y * 3.0F)
                  + ","
                  + Math.round(n.z * 3.0F);
               Float got = known.get(key);
               if (got == null) {
                  List<Wall> near = new ArrayList<>();

                  for (Wall w : walls) {
                     if ((!apart || w.bone == b) && w.mid.distance(at) < 2.2F + w.radius) {
                        near.add(w);
                     }
                  }

                  Vector3f side = Math.abs(n.y) < 0.9F
                     ? new Vector3f(0.0F, 1.0F, 0.0F).cross(n).normalize()
                     : new Vector3f(1.0F, 0.0F, 0.0F).cross(n).normalize();
                  Vector3f up = new Vector3f(n).cross(side);
                  float taken = 0.0F;

                  for (int r = 0; r < 40; r++) {
                     double u = (r + 0.5) / 40.0;
                     double turn = r * 2.399963;
                     double out = Math.sqrt(u) * 0.97;
                     Vector3f d = new Vector3f(n)
                        .mul((float)Math.sqrt(1.0 - out * out))
                        .fma((float)(Math.cos(turn) * out), side)
                        .fma((float)(Math.sin(turn) * out), up);
                     float best = 2.2F;

                     for (Wall wx : near) {
                        best = Math.min(best, Math.min(hit(at, d, wx.a, wx.b, wx.c), hit(at, d, wx.a, wx.c, wx.d)));
                     }

                     taken += 1.0F - best / 2.2F;
                  }

                  known.put(key, got = (float)Math.pow(Math.max(0.0F, 1.0F - taken / 40.0F), 1.5));
               }

               float[] sum = shared.computeIfAbsent(corner(b, cell, k), i -> new float[2]);
               sum[0] += got;
               sum[1]++;
            }
         }
      }

      for (int b = 0; b < this.cells.size(); b++) {
         for (KnifeMesh.Cell cell : this.cells.get(b)) {
            for (int k = 0; k < 4; k++) {
               float[] sum = shared.get(corner(b, cell, k));
               cell.open[k] = sum[0] / sum[1];
            }
         }
      }
   }

   private static String corner(int bone, KnifeMesh.Cell c, int k) {
      return bone
         + ":"
         + Math.round(c.p[k * 3] * 14.0F)
         + ","
         + Math.round(c.p[k * 3 + 1] * 14.0F)
         + ","
         + Math.round(c.p[k * 3 + 2] * 14.0F)
         + ":"
         + Math.round(c.n[k * 3] * 2.0F)
         + ","
         + Math.round(c.n[k * 3 + 1] * 2.0F)
         + ","
         + Math.round(c.n[k * 3 + 2] * 2.0F);
   }

   private static float hit(Vector3f o, Vector3f d, Vector3f a, Vector3f b, Vector3f c) {
      float e1x = b.x - a.x;
      float e1y = b.y - a.y;
      float e1z = b.z - a.z;
      float e2x = c.x - a.x;
      float e2y = c.y - a.y;
      float e2z = c.z - a.z;
      float px = d.y * e2z - d.z * e2y;
      float py = d.z * e2x - d.x * e2z;
      float pz = d.x * e2y - d.y * e2x;
      float det = e1x * px + e1y * py + e1z * pz;
      if (Math.abs(det) < 1.0E-9F) {
         return Float.MAX_VALUE;
      } else {
         float inv = 1.0F / det;
         float tx = o.x - a.x;
         float ty = o.y - a.y;
         float tz = o.z - a.z;
         float u = (tx * px + ty * py + tz * pz) * inv;
         if (!(u < 0.0F) && !(u > 1.0F)) {
            float qx = ty * e1z - tz * e1y;
            float qy = tz * e1x - tx * e1z;
            float qz = tx * e1y - ty * e1x;
            float v = (d.x * qx + d.y * qy + d.z * qz) * inv;
            if (!(v < 0.0F) && !(u + v > 1.0F)) {
               float t = (e2x * qx + e2y * qy + e2z * qz) * inv;
               return t > 0.01F ? t : Float.MAX_VALUE;
            } else {
               return Float.MAX_VALUE;
            }
         } else {
            return Float.MAX_VALUE;
         }
      }
   }

   static final class Cell {
      final float[] p = new float[12];
      final float[] n = new float[12];
      final float[] uv = new float[8];
      final float[] along = new float[4];
      final float[] flat = new float[3];
      final float[] open = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
      int metal;
      boolean solid;
      float size;
      float area;
   }

   interface Toner {
      int metal(KnifeRig.Quad var1);

      float[] along(KnifeRig.Quad var1);
   }
}
