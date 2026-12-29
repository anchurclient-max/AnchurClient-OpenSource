package dev.anchur.client.hud;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.anchur.client.AnchurClient;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.ProcessBuilder.Redirect;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public final class MediaInfo {
   public static String title = "";
   public static String artist = "";
   public static String album = "";
   public static String app = "";
   public static boolean playing;
   public static boolean has;
   public static int accent = -14829228;
   public static int artTex;
   private static double pos;
   private static double end;
   private static long sampleAt;
   private static volatile JsonObject incoming;
   private static volatile BufferedImage pendingArt;
   private static volatile boolean pendingArtClear;
   private static String artPath = "";
   private static Process proc;
   private static long lastStart;
   private static long lastWanted;
   private static Path dir;
   private static int cmdSeq;
   private static final boolean WINDOWS = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
   private static final String SCRIPT = "param([int]$ParentPid, [string]$Dir)\n$ErrorActionPreference = 'SilentlyContinue'\n[Console]::OutputEncoding = New-Object System.Text.UTF8Encoding($false)\nAdd-Type -AssemblyName System.Runtime.WindowsRuntime\n$ext = [System.WindowsRuntimeSystemExtensions].GetMethods()\n$asTaskGen = $ext | Where-Object { $_.Name -eq 'AsTask' -and $_.IsGenericMethod -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1' } | Select-Object -First 1\nfunction Await($op, [Type]$type) {\n  $t = $asTaskGen.MakeGenericMethod($type).Invoke($null, @($op))\n  if (-not $t.Wait(3000)) { return $null }\n  return $t.Result\n}\n$null = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager, Windows.Media.Control, ContentType = WindowsRuntime]\n$null = [Windows.Storage.Streams.IRandomAccessStreamWithContentType, Windows.Storage.Streams, ContentType = WindowsRuntime]\n$mgrType = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager]\n$mgr = Await ($mgrType::RequestAsync()) $mgrType\nif ($null -eq $mgr) { exit 1 }\n$asRead = [System.IO.WindowsRuntimeStreamExtensions].GetMethod('AsStreamForRead', [Type[]]@([Windows.Storage.Streams.IInputStream]))\n$artTries = 0\n$lastJson = ''\n$lastKey = ''\n$art = ''\n$artN = 0\n$tick = 0\nwhile ($true) {\n  if (-not (Get-Process -Id $ParentPid -ErrorAction SilentlyContinue)) { exit 0 }\n  $sessions = @($mgr.GetSessions())\n  $s = $sessions | Where-Object { $_.SourceAppUserModelId -match 'Spotify' } | Select-Object -First 1\n  $any = Test-Path (Join-Path $Dir 'any-source')\n  if ($null -eq $s -and $any) { $s = $mgr.GetCurrentSession() }\n  foreach ($f in @(Get-ChildItem -Path $Dir -Filter 'cmd-*.txt' | Sort-Object Name)) {\n    $c = (Get-Content $f.FullName -Raw).Trim()\n    Remove-Item $f.FullName -Force\n    if ($null -ne $s) {\n      if ($c -eq 'toggle') { $null = $s.TryTogglePlayPauseAsync() }\n      elseif ($c -eq 'next') { $null = $s.TrySkipNextAsync() }\n      elseif ($c -eq 'prev') { $null = $s.TrySkipPreviousAsync() }\n      elseif ($c -like 'seek:*') { $null = $s.TryChangePlaybackPositionAsync([long]([double]$c.Substring(5) * 10000000)) }\n    }\n    $tick = 0\n  }\n  $o = [ordered]@{ has = $false }\n  if ($null -ne $s) {\n    $p = Await ($s.TryGetMediaPropertiesAsync()) ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties])\n    $tl = $s.GetTimelineProperties()\n    $pb = $s.GetPlaybackInfo()\n    if ($null -ne $p -and $p.Title) {\n      $key = $p.Title + '|' + $p.Artist\n      if ($key -ne $lastKey) {\n        $art = ''\n        $artTries++\n        if ($null -ne $p.Thumbnail) {\n          $st = Await ($p.Thumbnail.OpenReadAsync()) ([Windows.Storage.Streams.IRandomAccessStreamWithContentType])\n          if ($null -ne $st) {\n            $in = $asRead.Invoke($null, @($st))\n            $ms = New-Object System.IO.MemoryStream\n            $in.CopyTo($ms)\n            $in.Close()\n            $bytes = $ms.ToArray()\n            if ($bytes.Length -gt 0) {\n              $artN++\n              $path = Join-Path $Dir ('art-' + ($artN % 4) + '.img')\n              [System.IO.File]::WriteAllBytes($path, $bytes)\n              $art = $path\n            }\n          }\n        }\n        # the cover often arrives a moment after the title: retry a few times\n        if ($art -ne '' -or $artTries -ge 6) { $lastKey = $key; $artTries = 0 }\n      }\n      $age = ([DateTimeOffset]::Now - $tl.LastUpdatedTime).TotalSeconds\n      if ($tl.LastUpdatedTime.Year -lt 2000) { $age = 0 }\n      $o = [ordered]@{\n        has = $true; title = [string]$p.Title; artist = [string]$p.Artist; album = [string]$p.AlbumTitle\n        app = [string]$s.SourceAppUserModelId; status = [int]$pb.PlaybackStatus\n        pos = [math]::Round($tl.Position.TotalSeconds, 2); end = [math]::Round($tl.EndTime.TotalSeconds, 2)\n        age = [math]::Round($age, 2); art = $art\n      }\n    }\n  }\n  $json = $o | ConvertTo-Json -Compress\n  # re-send at least every few seconds so the position stays honest\n  $cmp = $json -replace '\"pos\":[^,]*,', '' -replace '\"age\":[^,]*,', ''\n  if ($cmp -ne $lastJson -or $tick -ge 8) {\n    [Console]::Out.WriteLine($json)\n    [Console]::Out.Flush()\n    $lastJson = $cmp\n    $tick = 0\n  }\n  $tick++\n  Start-Sleep -Milliseconds 400\n}\n";

   public static void tick(boolean wanted) {
      long now = System.currentTimeMillis();
      if (wanted) {
         lastWanted = now;
      }

      if (WINDOWS) {
         if (wanted && (proc == null || !proc.isAlive()) && now - lastStart > 15000L) {
            start();
         }

         if (!wanted && proc != null && now - lastWanted > 8000L) {
            stop();
         }

         JsonObject o = incoming;
         if (o != null) {
            incoming = null;
            apply(o);
         }

         BufferedImage img = pendingArt;
         if (img != null) {
            pendingArt = null;
            upload(img);
         }

         if (pendingArtClear) {
            pendingArtClear = false;
            freeArt();
         }
      }
   }

   public static double position() {
      double p = pos;
      if (playing) {
         p += (System.nanoTime() - sampleAt) / 1.0E9;
      }

      return end > 0.0 ? Math.max(0.0, Math.min(end, p)) : Math.max(0.0, p);
   }

   public static double duration() {
      return end;
   }

   public static void command(String c) {
      if (WINDOWS) {
         if (proc == null || !proc.isAlive()) {
            start();
         }

         if (dir != null) {
            try {
               Files.writeString(dir.resolve("cmd-" + System.nanoTime() + "-" + cmdSeq++ + ".txt"), c);
            } catch (Exception var3) {
            }

            if (c.equals("toggle")) {
               pos = position();
               sampleAt = System.nanoTime();
               playing = !playing;
            }

            if (c.startsWith("seek:")) {
               try {
                  pos = Double.parseDouble(c.substring(5));
                  sampleAt = System.nanoTime();
               } catch (NumberFormatException var2) {
               }
            }
         }
      }
   }

   public static String time(double s) {
      int t = (int)Math.max(0.0, s);
      return t >= 3600 ? String.format(Locale.ROOT, "%d:%02d:%02d", t / 3600, t / 60 % 60, t % 60) : String.format(Locale.ROOT, "%d:%02d", t / 60, t % 60);
   }

   private static void apply(JsonObject o) {
      has = o.has("has") && o.get("has").getAsBoolean();
      if (!has) {
         app = "";
         album = "";
         artist = "";
         title = "";
         playing = false;
         end = 0.0;
         pos = 0.0;
      } else {
         title = str(o, "title");
         artist = str(o, "artist");
         album = str(o, "album");
         app = str(o, "app");
         playing = o.has("status") && o.get("status").getAsInt() == 4;
         end = num(o, "end");
         pos = num(o, "pos") + (playing ? Math.max(0.0, num(o, "age")) : 0.0);
         sampleAt = System.nanoTime();
         String art = str(o, "art");
         if (!art.equals(artPath)) {
            artPath = art;
            if (art.isEmpty()) {
               pendingArtClear = true;
            } else {
               loadArt(art);
            }
         }
      }
   }

   private static String str(JsonObject o, String k) {
      return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsString() : "";
   }

   private static double num(JsonObject o, String k) {
      try {
         return o.has(k) ? o.get(k).getAsDouble() : 0.0;
      } catch (Exception var3) {
         return 0.0;
      }
   }

   private static void loadArt(String path) {
      Thread t = new Thread(() -> {
         try {
            BufferedImage src = ImageIO.read(Path.of(path).toFile());
            if (src == null) {
               pendingArtClear = true;
               return;
            }

            int s = Math.min(src.getWidth(), src.getHeight());
            BufferedImage sq = new BufferedImage(160, 160, 2);
            Graphics2D g = sq.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            int ox = (src.getWidth() - s) / 2;
            int oy = (src.getHeight() - s) / 2;
            g.drawImage(src, 0, 0, 160, 160, ox, oy, ox + s, oy + s, null);
            g.dispose();
            pendingArt = sq;
         } catch (Exception var7) {
            pendingArtClear = true;
         }
      }, "Anchur media art");
      t.setDaemon(true);
      t.start();
   }

   private static void upload(BufferedImage img) {
      int w = img.getWidth();
      int h = img.getHeight();
      ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
      long r = 0L;
      long g = 0L;
      long b = 0L;
      long wsum = 0L;

      for (int y = 0; y < h; y++) {
         for (int x = 0; x < w; x++) {
            int p = img.getRGB(x, y);
            int pr = p >> 16 & 0xFF;
            int pg = p >> 8 & 0xFF;
            int pb = p & 0xFF;
            buf.put((byte)pr).put((byte)pg).put((byte)pb).put((byte)-1);
            int mx = Math.max(pr, Math.max(pg, pb));
            int mn = Math.min(pr, Math.min(pg, pb));
            int sat = mx - mn;
            int wgt = sat * sat / 64 + 1;
            if (mx < 40) {
               wgt = 1;
            }

            r += (long)pr * wgt;
            g += (long)pg * wgt;
            b += (long)pb * wgt;
            wsum += wgt;
         }
      }

      buf.flip();
      int ar = (int)(r / wsum);
      int ag = (int)(g / wsum);
      int ab = (int)(b / wsum);
      int mx = Math.max(ar, Math.max(ag, ab));
      if (mx < 150 && mx > 0) {
         float k = 150.0F / mx;
         ar = Math.min(255, (int)(ar * k));
         ag = Math.min(255, (int)(ag * k));
         ab = Math.min(255, (int)(ab * k));
      }

      accent = 0xFF000000 | ar << 16 | ag << 8 | ab;
      int prevTex = GL11.glGetInteger(32873);
      int prevAlign = GL11.glGetInteger(3317);
      int prevRow = GL11.glGetInteger(3314);
      int prevSkipP = GL11.glGetInteger(3316);
      int prevSkipR = GL11.glGetInteger(3315);

      try {
         if (artTex == 0) {
            artTex = GL11.glGenTextures();
         }

         GL11.glBindTexture(3553, artTex);
         GL11.glPixelStorei(3317, 4);
         GL11.glPixelStorei(3314, 0);
         GL11.glPixelStorei(3316, 0);
         GL11.glPixelStorei(3315, 0);
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10242, 33071);
         GL11.glTexParameteri(3553, 10243, 33071);
         GL11.glTexImage2D(3553, 0, 32856, w, h, 0, 6408, 5121, buf);
      } finally {
         GL11.glPixelStorei(3317, prevAlign);
         GL11.glPixelStorei(3314, prevRow);
         GL11.glPixelStorei(3316, prevSkipP);
         GL11.glPixelStorei(3315, prevSkipR);
         GL11.glBindTexture(3553, prevTex);
      }
   }

   private static void freeArt() {
      if (artTex != 0) {
         GL11.glDeleteTextures(artTex);
         artTex = 0;
      }

      accent = -14829228;
   }

   private static void start() {
      lastStart = System.currentTimeMillis();

      try {
         dir = FabricLoader.getInstance().getConfigDir().resolve("anchurclient").resolve("media");
         Files.createDirectories(dir);

         try (Stream<Path> s = Files.list(dir)) {
            s.filter(px -> px.getFileName().toString().startsWith("cmd-")).forEach(px -> {
               try {
                  Files.delete(px);
               } catch (Exception var2x) {
               }
            });
         }

         Path script = dir.resolve("media.ps1");
         Files.writeString(
            script,
            "param([int]$ParentPid, [string]$Dir)\n$ErrorActionPreference = 'SilentlyContinue'\n[Console]::OutputEncoding = New-Object System.Text.UTF8Encoding($false)\nAdd-Type -AssemblyName System.Runtime.WindowsRuntime\n$ext = [System.WindowsRuntimeSystemExtensions].GetMethods()\n$asTaskGen = $ext | Where-Object { $_.Name -eq 'AsTask' -and $_.IsGenericMethod -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1' } | Select-Object -First 1\nfunction Await($op, [Type]$type) {\n  $t = $asTaskGen.MakeGenericMethod($type).Invoke($null, @($op))\n  if (-not $t.Wait(3000)) { return $null }\n  return $t.Result\n}\n$null = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager, Windows.Media.Control, ContentType = WindowsRuntime]\n$null = [Windows.Storage.Streams.IRandomAccessStreamWithContentType, Windows.Storage.Streams, ContentType = WindowsRuntime]\n$mgrType = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager]\n$mgr = Await ($mgrType::RequestAsync()) $mgrType\nif ($null -eq $mgr) { exit 1 }\n$asRead = [System.IO.WindowsRuntimeStreamExtensions].GetMethod('AsStreamForRead', [Type[]]@([Windows.Storage.Streams.IInputStream]))\n$artTries = 0\n$lastJson = ''\n$lastKey = ''\n$art = ''\n$artN = 0\n$tick = 0\nwhile ($true) {\n  if (-not (Get-Process -Id $ParentPid -ErrorAction SilentlyContinue)) { exit 0 }\n  $sessions = @($mgr.GetSessions())\n  $s = $sessions | Where-Object { $_.SourceAppUserModelId -match 'Spotify' } | Select-Object -First 1\n  $any = Test-Path (Join-Path $Dir 'any-source')\n  if ($null -eq $s -and $any) { $s = $mgr.GetCurrentSession() }\n  foreach ($f in @(Get-ChildItem -Path $Dir -Filter 'cmd-*.txt' | Sort-Object Name)) {\n    $c = (Get-Content $f.FullName -Raw).Trim()\n    Remove-Item $f.FullName -Force\n    if ($null -ne $s) {\n      if ($c -eq 'toggle') { $null = $s.TryTogglePlayPauseAsync() }\n      elseif ($c -eq 'next') { $null = $s.TrySkipNextAsync() }\n      elseif ($c -eq 'prev') { $null = $s.TrySkipPreviousAsync() }\n      elseif ($c -like 'seek:*') { $null = $s.TryChangePlaybackPositionAsync([long]([double]$c.Substring(5) * 10000000)) }\n    }\n    $tick = 0\n  }\n  $o = [ordered]@{ has = $false }\n  if ($null -ne $s) {\n    $p = Await ($s.TryGetMediaPropertiesAsync()) ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties])\n    $tl = $s.GetTimelineProperties()\n    $pb = $s.GetPlaybackInfo()\n    if ($null -ne $p -and $p.Title) {\n      $key = $p.Title + '|' + $p.Artist\n      if ($key -ne $lastKey) {\n        $art = ''\n        $artTries++\n        if ($null -ne $p.Thumbnail) {\n          $st = Await ($p.Thumbnail.OpenReadAsync()) ([Windows.Storage.Streams.IRandomAccessStreamWithContentType])\n          if ($null -ne $st) {\n            $in = $asRead.Invoke($null, @($st))\n            $ms = New-Object System.IO.MemoryStream\n            $in.CopyTo($ms)\n            $in.Close()\n            $bytes = $ms.ToArray()\n            if ($bytes.Length -gt 0) {\n              $artN++\n              $path = Join-Path $Dir ('art-' + ($artN % 4) + '.img')\n              [System.IO.File]::WriteAllBytes($path, $bytes)\n              $art = $path\n            }\n          }\n        }\n        # the cover often arrives a moment after the title: retry a few times\n        if ($art -ne '' -or $artTries -ge 6) { $lastKey = $key; $artTries = 0 }\n      }\n      $age = ([DateTimeOffset]::Now - $tl.LastUpdatedTime).TotalSeconds\n      if ($tl.LastUpdatedTime.Year -lt 2000) { $age = 0 }\n      $o = [ordered]@{\n        has = $true; title = [string]$p.Title; artist = [string]$p.Artist; album = [string]$p.AlbumTitle\n        app = [string]$s.SourceAppUserModelId; status = [int]$pb.PlaybackStatus\n        pos = [math]::Round($tl.Position.TotalSeconds, 2); end = [math]::Round($tl.EndTime.TotalSeconds, 2)\n        age = [math]::Round($age, 2); art = $art\n      }\n    }\n  }\n  $json = $o | ConvertTo-Json -Compress\n  # re-send at least every few seconds so the position stays honest\n  $cmp = $json -replace '\"pos\":[^,]*,', '' -replace '\"age\":[^,]*,', ''\n  if ($cmp -ne $lastJson -or $tick -ge 8) {\n    [Console]::Out.WriteLine($json)\n    [Console]::Out.Flush()\n    $lastJson = $cmp\n    $tick = 0\n  }\n  $tick++\n  Start-Sleep -Milliseconds 400\n}\n",
            StandardCharsets.UTF_8
         );
         ProcessBuilder pb = new ProcessBuilder(
            "powershell.exe",
            "-NoProfile",
            "-NonInteractive",
            "-ExecutionPolicy",
            "Bypass",
            "-WindowStyle",
            "Hidden",
            "-File",
            script.toString(),
            String.valueOf(ProcessHandle.current().pid()),
            dir.toString()
         );
         pb.redirectErrorStream(false);
         pb.redirectError(Redirect.DISCARD);
         proc = pb.start();
         Process p = proc;
         Thread t = new Thread(() -> read(p), "Anchur media reader");
         t.setDaemon(true);
         t.start();
      } catch (Exception var6) {
         AnchurClient.LOGGER.warn("Media overlay helper failed to start: {}", var6.toString());
         proc = null;
      }
   }

   private static void read(Process p) {
      String line;
      try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
         while ((line = r.readLine()) != null) {
            line = line.replace("ï»¿", "").trim();
            if (line.startsWith("{")) {
               try {
                  incoming = JsonParser.parseString(line).getAsJsonObject();
               } catch (Exception var5) {
               }
            }
         }
      } catch (Exception var7) {
      }
   }

   private static void stop() {
      if (proc != null) {
         proc.destroy();
      }

      proc = null;
      has = false;
      playing = false;
   }

   public static void setAnySource(boolean any) {
      if (dir != null) {
         try {
            Path f = dir.resolve("any-source");
            if (any && !Files.exists(f)) {
               Files.writeString(f, "1");
            }

            if (!any) {
               Files.deleteIfExists(f);
            }
         } catch (Exception var2) {
         }
      }
   }

   private MediaInfo() {
   }
}
