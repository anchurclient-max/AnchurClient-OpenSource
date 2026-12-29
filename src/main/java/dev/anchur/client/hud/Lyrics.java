package dev.anchur.client.hud;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.anchur.client.AnchurClient;
import dev.anchur.client.ui.Fonts;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Lyrics {
   private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(6L)).build();
   private static final Pattern TAG = Pattern.compile("\\[(\\d+):(\\d+(?:\\.\\d+)?)]");
   private static volatile List<Lyrics.Line> lines = List.of();
   private static volatile Lyrics.State state = Lyrics.State.IDLE;
   private static volatile String plain = "";
   private static String key = "";
   private static long requestId;

   public static Lyrics.State state() {
      return state;
   }

   public static void tick(boolean wanted) {
      if (wanted && MediaInfo.has && !MediaInfo.title.isEmpty()) {
         double dur = MediaInfo.duration();
         String k = MediaInfo.title + "\u0000" + MediaInfo.artist;
         if (!k.equals(key)) {
            key = k;
            lines = List.of();
            plain = "";
            state = Lyrics.State.LOADING;
            long id = ++requestId;
            String title = MediaInfo.title;
            String artist = MediaInfo.artist;
            Fonts.prepare(title + artist);
            Thread t = new Thread(() -> fetch(id, title, artist, dur), "Anchur lyrics");
            t.setDaemon(true);
            t.start();
         }
      } else {
         if (!wanted) {
            key = "";
            state = Lyrics.State.IDLE;
            lines = List.of();
         }
      }
   }

   public static int current() {
      List<Lyrics.Line> l = lines;
      if (l.isEmpty()) {
         return -1;
      } else {
         double p = MediaInfo.position() + 0.25;
         int lo = 0;
         int hi = l.size() - 1;
         int ans = -1;

         while (lo <= hi) {
            int mid = lo + hi >>> 1;
            if (l.get(mid).time() <= p) {
               ans = mid;
               lo = mid + 1;
            } else {
               hi = mid - 1;
            }
         }

         return ans;
      }
   }

   public static Lyrics.Line line(int i) {
      List<Lyrics.Line> l = lines;
      return i >= 0 && i < l.size() ? l.get(i) : null;
   }

   public static String plain() {
      return plain;
   }

   private static void fetch(long id, String title, String artist, double dur) {
      try {
         JsonObject best = null;
         String q = "track_name=" + enc(title) + "&artist_name=" + enc(artist);
         if (dur > 0.0) {
            q = q + "&duration=" + Math.round(dur);
         }

         JsonElement exact = get("https://lrclib.net/api/get?" + q);
         if (exact != null && exact.isJsonObject()) {
            best = exact.getAsJsonObject();
         }

         if (best == null || !has(best, "syncedLyrics")) {
            JsonElement res = get("https://lrclib.net/api/search?track_name=" + enc(title) + "&artist_name=" + enc(artist));
            if (res != null && res.isJsonArray()) {
               JsonArray arr = res.getAsJsonArray();

               for (JsonElement e : arr) {
                  if (e.isJsonObject() && has(e.getAsJsonObject(), "syncedLyrics")) {
                     best = e.getAsJsonObject();
                     break;
                  }
               }

               if (best == null && !arr.isEmpty() && arr.get(0).isJsonObject()) {
                  best = arr.get(0).getAsJsonObject();
               }
            }
         }

         if (id != requestId) {
            return;
         }

         if (best == null) {
            state = Lyrics.State.NONE;
            return;
         }

         if (has(best, "syncedLyrics")) {
            List<Lyrics.Line> parsed = parse(best.get("syncedLyrics").getAsString());
            if (!parsed.isEmpty()) {
               for (Lyrics.Line l : parsed) {
                  Fonts.prepare(l.text());
               }

               lines = parsed;
               state = Lyrics.State.FOUND;
               return;
            }
         }

         if (has(best, "plainLyrics")) {
            String p = best.get("plainLyrics").getAsString().strip();
            int nl = p.indexOf(10);
            plain = nl > 0 ? p.substring(0, nl).strip() : p;
            Fonts.prepare(plain);
            state = plain.isEmpty() ? Lyrics.State.NONE : Lyrics.State.PLAIN;
            return;
         }

         state = Lyrics.State.NONE;
      } catch (Exception var13) {
         if (id == requestId) {
            state = Lyrics.State.ERROR;
         }

         AnchurClient.LOGGER.debug("Lyrics lookup failed: {}", var13.toString());
      }
   }

   private static JsonElement get(String url) throws Exception {
      HttpRequest req = HttpRequest.newBuilder(URI.create(url))
         .timeout(Duration.ofSeconds(8L))
         .header("User-Agent", "AnchurClient/1.0 (Minecraft mod)")
         .GET()
         .build();
      HttpResponse<String> r = HTTP.send(req, BodyHandlers.ofString(StandardCharsets.UTF_8));
      if (r.statusCode() == 404) {
         return null;
      } else if (r.statusCode() != 200) {
         throw new IllegalStateException("HTTP " + r.statusCode());
      } else {
         return JsonParser.parseString(r.body());
      }
   }

   private static boolean has(JsonObject o, String k) {
      return o.has(k) && !o.get(k).isJsonNull() && !o.get(k).getAsString().isBlank();
   }

   private static String enc(String s) {
      return URLEncoder.encode(s, StandardCharsets.UTF_8);
   }

   public static List<Lyrics.Line> parse(String lrc) {
      List<Lyrics.Line> out = new ArrayList<>();

      for (String raw : lrc.split("\\r?\\n")) {
         Matcher m = TAG.matcher(raw);
         List<Double> times = new ArrayList<>();

         int end;
         for (end = 0; m.find() && m.start() == end; end = m.end()) {
            times.add(Integer.parseInt(m.group(1)) * 60 + Double.parseDouble(m.group(2)));
         }

         if (!times.isEmpty()) {
            String text = raw.substring(end).strip();

            for (double t : times) {
               out.add(new Lyrics.Line(t, text.isEmpty() ? "..." : text));
            }
         }
      }

      out.sort((a, b) -> Double.compare(a.time(), b.time()));
      return out;
   }

   private Lyrics() {
   }

   public record Line(double time, String text) {
   }

   public static enum State {
      IDLE,
      LOADING,
      FOUND,
      PLAIN,
      NONE,
      ERROR;
   }
}
