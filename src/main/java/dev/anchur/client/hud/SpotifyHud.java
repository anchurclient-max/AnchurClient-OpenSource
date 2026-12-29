package dev.anchur.client.hud;

import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Modules;
import dev.anchur.client.ui.Anim;
import dev.anchur.client.ui.Fonts;
import dev.anchur.client.ui.Gfx;
import dev.anchur.client.ui.Theme;
import imgui.ImGui;
import java.util.Locale;
import net.minecraft.class_310;

final class SpotifyHud {
   private static final float[][] HIT = new float[6][4];
   private static final String[] HIT_CMD = new String[6];
   private static int hits;
   private static long drawnAt;
   private static long onAt = -1L;
   private static boolean lastAny;
   private static boolean warned;
   private static String noLyricsFor = "";
   static final String[] LYRICS = new String[]{"Off", "HUD", "In the Air", "On Walls"};
   private static String curText = "";
   private static String prevText = "";
   private static long changeAt;

   static boolean lyricsOn() {
      return Settings.spotifyLyricsMode != 0;
   }

   static boolean hudLyrics() {
      return Settings.spotifyLyricsMode == 1;
   }

   static void tick() {
      boolean on = Modules.SPOTIFY.isEnabled();
      class_310 mc = class_310.method_1551();
      boolean inGame = on && mc.field_1724 != null && mc.field_1687 != null;
      MediaInfo.tick(on);
      Lyrics.tick(on && lyricsOn());
      if (Settings.spotifyAnySource != lastAny) {
         lastAny = Settings.spotifyAnySource;
         MediaInfo.setAnySource(lastAny);
      }

      long now = System.nanoTime();
      if (inGame) {
         if (onAt < 0L) {
            onAt = now;
         }

         if (!warned && !MediaInfo.has && now - onAt > 6000000000L) {
            warned = true;
            boolean win = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
            Notifications.alert(Modules.SPOTIFY, win ? "Spotify isn't playing anything" : "Spotify HUD needs Windows", 16753920);
         }

         if (lyricsOn() && Lyrics.state() == Lyrics.State.NONE && !MediaInfo.title.equals(noLyricsFor)) {
            noLyricsFor = MediaInfo.title;
            Notifications.alert(Modules.SPOTIFY, "No lyrics for this song", 16753920);
         }
      } else {
         onAt = -1L;
         warned = false;
      }
   }

   static boolean click(float mx, float my) {
      if (System.nanoTime() - drawnAt <= 200000000L && Settings.spotifyControls) {
         for (int i = 0; i < hits; i++) {
            float[] r = HIT[i];
            if (mx >= r[0] && mx <= r[2] && my >= r[1] && my <= r[3]) {
               MediaInfo.command(HIT_CMD[i]);
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   static void draw(class_310 mc, HudOverlay.Element e, boolean edit) {
      hits = 0;
      drawnAt = System.nanoTime();
      float W = 320.0F;
      float H = 62.0F;
      float LH = 42.0F;
      boolean hudLyrics = hudLyrics();
      boolean joined = hudLyrics && Settings.spotifyConnectLyrics;
      boolean has = MediaInfo.has;
      if (!has && !HudOverlay.ghosts) {
         e.w = W;
         e.h = hudLyrics ? (joined ? H + LH : H + 5.0F + LH) : H;
      } else {
         String title = has ? MediaInfo.title : "Nothing playing";
         String artist = has ? MediaInfo.artist : "Play something in Spotify";
         boolean albumTint = Settings.spotifyAccent && MediaInfo.artTex != 0;
         int acc = albumTint ? Gfx.lerpColor(MediaInfo.accent | 0xFF000000, -1, 0.22F) : Theme.primary;
         boolean pointer = mc.field_1755 != null;
         float t = (float)(System.nanoTime() % 1000000000000L) / 1.0E9F;
         float totalH = joined ? H + LH : H;
         float pr = joined ? 22.0F : H / 2.0F;
         HudOverlay.exactRadius = true;
         HudOverlay.panel(e, 0.0F, 0.0F, W, totalH, pr);
         HudOverlay.exactRadius = false;
         float cx = 22.0F;
         if (Settings.spotifyArt) {
            float s = 46.0F;
            float ax = 8.0F;
            float ay = 8.0F;
            art(ax, ay, s, 12.0F, acc);
            cx = ax + s + 12.0F;
         }

         float right = 20.0F;
         float cw = W - cx - right;
         float mid = cx + cw / 2.0F;
         String line = artist.isEmpty() ? title : artist + "  " + title;
         float fs = 14.0F;
         float lw = Gfx.textW(Fonts.semibold, fs, line);
         float ty = 20.0F;
         if (lw <= cw) {
            float lx = mid - lw / 2.0F;
            if (!artist.isEmpty()) {
               Gfx.textV(Fonts.semibold, fs, lx, ty, Theme.T2, artist);
               Gfx.textV(Fonts.semibold, fs, lx + Gfx.textW(Fonts.semibold, fs, artist + "  "), ty, Theme.T1, title);
            } else {
               Gfx.textV(Fonts.semibold, fs, lx, ty, Theme.T1, title);
            }
         } else {
            marquee(Fonts.semibold, fs, cx, ty, cw, line, artist, t);
         }

         float cy = 41.0F;
         if (Settings.spotifyControls) {
            mediaButton("prev", mid - 34.0F, cy, 10.5F, false, acc, pointer);
            mediaButton("toggle", mid, cy, 11.5F, true, acc, pointer);
            mediaButton("next", mid + 34.0F, cy, 10.5F, false, acc, pointer);
         } else {
            double pos = MediaInfo.position();
            double dur = MediaInfo.duration();
            String tm = MediaInfo.time(pos) + (dur > 0.0 ? "  /  " + MediaInfo.time(dur) : "");
            Gfx.textCentered(Fonts.semibold, 11.5F, mid, cy, Theme.T2, tm);
         }

         double dur = MediaInfo.duration();
         float prog = dur > 0.0 ? (float)Math.max(0.0, Math.min(1.0, MediaInfo.position() / dur)) : 0.0F;
         float bw0 = W - right - cx;
         float by0 = H - 8.0F;
         Gfx.rect(cx, by0, bw0, 2.0F, 1.0F, Gfx.white(0.12F));
         if (prog > 0.001F) {
            Gfx.rect(cx, by0, Math.max(2.0F, bw0 * prog), 2.0F, 1.0F, acc);
         }

         float h = H;
         if (hudLyrics) {
            h = joined ? lyricsBox(e, W, H, LH, acc, true) : lyricsBox(e, W, H + 5.0F, LH, acc, false);
         }

         e.w = W;
         e.h = h;
      }
   }

   private static float lyricsBox(HudOverlay.Element e, float w, float y, float h, int acc, boolean joined) {
      if (joined) {
         Gfx.rect(16.0F, y, w - 32.0F, 1.0F, 0.5F, Gfx.white(0.07F));
      } else {
         HudOverlay.exactRadius = true;
         HudOverlay.panel(e, 0.0F, y, w, h, 16.0F);
         HudOverlay.exactRadius = false;
      }

      String next = "";
      String cur;
      switch (Lyrics.state()) {
         case LOADING:
            cur = "Finding lyrics...";
            break;
         case NONE:
            cur = "No lyrics for this song";
            break;
         case ERROR:
            cur = "Lyrics unavailable right now";
            break;
         case PLAIN:
            cur = Lyrics.plain();
            next = "These lyrics aren't synced";
            break;
         case FOUND:
            int idx = Lyrics.current();
            Lyrics.Line c = Lyrics.line(idx);
            Lyrics.Line n = Lyrics.line(idx + 1);
            cur = c != null ? c.text() : "...";
            next = n != null ? n.text() : "";
            break;
         default:
            cur = MediaInfo.has ? "Lyrics" : "Lyrics show here while a song plays";
      }

      float maxW = w - 28.0F;
      float fs = 12.5F;
      cur = Gfx.ellipsize(Fonts.semibold, fs, cur, maxW);
      long now = System.nanoTime();
      if (!cur.equals(curText)) {
         prevText = curText;
         curText = cur;
         changeAt = now;
      }

      float age = (float)(now - changeAt) / 1.0E9F;
      boolean live = Lyrics.state() == Lyrics.State.FOUND;
      int lineCol = live ? Gfx.lerpColor(acc, -1, 0.25F) : Theme.T1;
      float sa = Gfx.alpha;
      float cy = y + 15.0F;
      Gfx.pushClip(0.0F, y, w, h);
      if (age < 0.3F && !prevText.isEmpty()) {
         float k = Anim.easeOutCubic(age / 0.3F);
         Gfx.alpha = sa * (1.0F - k);
         Gfx.textCentered(Fonts.semibold, fs, w / 2.0F, cy - k * 9.0F, Gfx.withAlpha(Theme.T1, 0.8F), prevText);
      }

      float total = Gfx.textW(Fonts.semibold, fs, cur);
      float x = w / 2.0F - total / 2.0F;

      for (int i = 0; i < cur.length(); i++) {
         String ch = String.valueOf(cur.charAt(i));
         float chw = Gfx.textW(Fonts.semibold, fs, ch);
         float k = Math.max(0.0F, Math.min(1.0F, (age - 0.06F - i * 0.014F) / 0.32F));
         if (k > 0.001F && !ch.isBlank()) {
            float ek = Anim.easeOutCubic(k);
            Gfx.alpha = sa * ek;
            Gfx.textV(Fonts.semibold, fs, x, cy + (1.0F - ek) * 8.0F, Gfx.lerpColor(-1, lineCol, ek), ch);
         }

         x += chw;
      }

      if (!next.isEmpty()) {
         float k = Anim.easeOutCubic(Math.max(0.0F, Math.min(1.0F, (age - 0.2F) / 0.35F)));
         Gfx.alpha = sa * k;
         Gfx.textCentered(
            Fonts.medium, 11.0F, w / 2.0F, y + 29.0F + (1.0F - k) * 5.0F, Gfx.withAlpha(Theme.T2, 0.8F), Gfx.ellipsize(Fonts.medium, 11.0F, next, maxW)
         );
      }

      Gfx.alpha = sa;
      Gfx.popClip();
      return y + h;
   }

   private static void mediaButton(String cmd, float cx, float cy, float r, boolean main, int acc, boolean pointer) {
      boolean hov = pointer && over(cx - r - 3.0F, cy - r - 3.0F, r * 2.0F + 6.0F, r * 2.0F + 6.0F);
      float hv = Anim.to("sp.b." + cmd, hov ? 1.0F : 0.0F, 16.0F);
      boolean down = hov && ImGui.isMouseDown(0);
      float s = r * (1.0F + 0.12F * hv - (down ? 0.12F : 0.0F));
      if (hv > 0.01F) {
         Gfx.circle(cx, cy, r + 5.0F, Gfx.white(0.07F * hv));
      }

      String name;
      int c;
      if (main) {
         float p = Anim.to("sp.pp", MediaInfo.playing ? 1.0F : 0.0F, 12.0F);
         s *= 1.0F - 0.35F * (float)Math.sin(Math.PI * p);
         name = p > 0.5F ? "pause" : "play";
         c = Gfx.lerpColor(acc, -1, 0.15F * hv);
         if (name.equals("pause")) {
            s *= 0.8F;
         }
      } else {
         name = cmd;
         c = Gfx.lerpColor(Theme.T2, Theme.T1, hv);
         s *= 0.85F;
      }

      Gfx.icon(main ? (name.equals("pause") ? "\ue12e" : "\ue13c") : (cmd.equals("prev") ? "\ue15f" : "\ue160"), s * 1.75F, cx, cy, c);
      addHit(cmd, cx - r - 4.0F, cy - r - 4.0F, r * 2.0F + 8.0F, r * 2.0F + 8.0F);
   }

   private static void art(float x, float y, float s, float r, int acc) {
      r = Math.min(r, s / 2.0F);
      if (MediaInfo.artTex != 0) {
         Gfx.image(MediaInfo.artTex, x, y, s, s, 0.0F, 0.0F, 1.0F, 1.0F, r, -1);
         Gfx.stroke(x, y, s, s, r, Gfx.white(0.1F), 1.0F);
      } else {
         Gfx.rect(x, y, s, s, r, Gfx.withAlpha(acc, 0.2F));
         Gfx.icon("\ue122", s * 0.36F, x + s / 2.0F, y + s / 2.0F, acc);
      }
   }

   private static boolean over(float x, float y, float w, float h) {
      float mx = ImGui.getMousePosX();
      float my = ImGui.getMousePosY();
      return mx >= Gfx.X(x) && mx <= Gfx.X(x + w) && my >= Gfx.Y(y) && my <= Gfx.Y(y + h);
   }

   private static void addHit(String cmd, float x, float y, float w, float h) {
      if (hits < HIT.length) {
         HIT[hits][0] = Gfx.X(x);
         HIT[hits][1] = Gfx.Y(y);
         HIT[hits][2] = Gfx.X(x + w);
         HIT[hits][3] = Gfx.Y(y + h);
         HIT_CMD[hits++] = cmd;
      }
   }

   private static void marquee(Fonts.Family f, float size, float x, float cy, float maxW, String s, String grey, float t) {
      float w = Gfx.textW(f, size, s);
      float gap = 40.0F;
      float cycle = w + gap;
      float speed = 26.0F;
      float pause = 2.2F;
      float period = cycle / speed + pause;
      float ph = t % period;
      float off = ph < pause ? 0.0F : (ph - pause) * speed;
      Gfx.pushClip(x, cy - size, maxW, size * 2.0F);

      for (float bx : new float[]{x - off, x - off + cycle}) {
         if (!grey.isEmpty()) {
            Gfx.textV(f, size, bx, cy, Theme.T2, grey);
            Gfx.textV(f, size, bx + Gfx.textW(f, size, grey + "  "), cy, Theme.T1, s.substring(Math.min(s.length(), grey.length() + 2)));
         } else {
            Gfx.textV(f, size, bx, cy, Theme.T1, s);
         }
      }

      Gfx.popClip();
   }

   private SpotifyHud() {
   }
}
