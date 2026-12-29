package dev.anchur.client;

public final class Mobile {
   public static final boolean IS_MOBILE = detect();

   private static boolean detect() {
      String os = System.getProperty("os.name", "").toLowerCase();
      String vendor = System.getProperty("java.vendor", "").toLowerCase();
      String arch = System.getProperty("os.arch", "").toLowerCase();
      if (os.contains("android")) return true;
      if (vendor.contains("pojav")) return true;
      if (System.getProperty("pojav.launcher.version") != null) return true;
      if (System.getProperty("pojav.version") != null) return true;
      // PojavLauncher runs on Android; the JVM arch is usually aarch64 on phones.
      // Heuristic: mobile devices report a touch screen via this property.
      if (System.getProperty("java.awt.headless") != null && os.contains("linux") && arch.contains("aarch64")
            && !new java.io.File("/usr/bin").exists()) return true;
      return false;
   }

   private Mobile() {}
}
