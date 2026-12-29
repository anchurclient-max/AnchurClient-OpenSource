package dev.anchur.client.protect;

import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Modules;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import net.minecraft.class_310;
import net.minecraft.class_640;

public final class NameProtect {
   public static boolean inTab;
   public static final ThreadLocal<Integer> RAW = ThreadLocal.withInitial(() -> 0);
   private static List<String> others = List.of();
   private static long lastRefresh;
   public static boolean paused;
   private static final HashMap<String, String> SCREEN = new HashMap<>();
   private static long screenReset;
   private static int screenKey;

   public static String apply(String s) {
      if (s != null && !s.isEmpty() && Modules.NAME_PROTECT.isEnabled() && RAW.get() <= 0) {
         class_310 mc = class_310.method_1551();
         if (mc.method_1548() == null) {
            return s;
         } else {
            String me = mc.method_1548().method_1676();
            String out = s;
            String mine = Settings.protectName.isBlank() ? "You" : Settings.protectName;
            if (me != null && me.length() >= 2 && s.contains(me)) {
               out = s.replace(me, mine);
            }

            if (Settings.protectOthers && !inTab) {
               refresh(mc, me);
               String other = Settings.protectOthersName.isBlank() ? "Player" : Settings.protectOthersName;

               for (String n : others) {
                  if (out.contains(n)) {
                     out = out.replace(n, other);
                  }
               }
            }

            return out;
         }
      } else {
         return s;
      }
   }

   public static String screen(String s) {
      if (s != null && !s.isEmpty() && !paused && Modules.NAME_PROTECT.isEnabled()) {
         long now = System.currentTimeMillis();
         int key = Objects.hash(Settings.protectName, Settings.protectOthers, Settings.protectOthersName, inTab);
         if (now - screenReset > 1000L || key != screenKey || SCREEN.size() > 4096) {
            SCREEN.clear();
            screenReset = now;
            screenKey = key;
         }

         String out = SCREEN.get(s);
         if (out == null) {
            out = apply(s);
            SCREEN.put(s, out);
         }

         return out;
      } else {
         return s;
      }
   }

   private static void refresh(class_310 mc, String me) {
      long now = System.currentTimeMillis();
      if (now - lastRefresh >= 1000L) {
         lastRefresh = now;
         if (mc.method_1562() == null) {
            others = List.of();
         } else {
            List<String> l = new ArrayList<>();

            for (class_640 p : mc.method_1562().method_2880()) {
               String n = p.method_2966().name();
               if (n != null && n.length() >= 3 && !n.equals(me)) {
                  l.add(n);
               }
            }

            l.sort(Comparator.comparingInt(String::length).reversed());
            others = l;
         }
      }
   }

   private NameProtect() {
   }
}
