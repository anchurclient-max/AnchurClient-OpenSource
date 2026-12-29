package dev.anchur.client.ui;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.TreeSet;

public final class Icons {
   public static final String EYE = "\ue0ba";
   public static final String EYE_SLASH = "\ue0bb";
   public static final String CROSSHAIRS = "\ue0ac";
   public static final String CUBE = "\ue061";
   public static final String SUN = "\ue178";
   public static final String TAG = "\ue17f";
   public static final String CLOUD_SUN = "\ue216";
   public static final String MAGNIFY_PLUS = "\ue1b6";
   public static final String CHART = "\ue2a3";
   public static final String LIST = "\ue106";
   public static final String KEYBOARD = "\ue284";
   public static final String SHIELD = "\ue158";
   public static final String INFO = "\ue0f9";
   public static final String PERSON_RUN = "\ue3b9";
   public static final String HOUSE = "\ue0f5";
   public static final String GRID = "\ue0ff";
   public static final String PALETTE = "\ue1dd";
   public static final String DISPLAY = "\ue11d";
   public static final String GEAR = "\ue154";
   public static final String FOLDER = "\ue0d7";
   public static final String FOLDER_OPEN = "\ue247";
   public static final String USER = "\ue19f";
   public static final String POWER = "\ue140";
   public static final String SEARCH = "\ue151";
   public static final String VOLUME = "\ue1ab";
   public static final String VOLUME_MUTE = "\ue1ac";
   public static final String MINUS = "\ue11c";
   public static final String XMARK = "\ue1b2";
   public static final String BOLT = "\ue1b4";
   public static final String PLUS = "\ue13d";
   public static final String BRUSH = "\ue1d3";
   public static final String PLAY = "\ue13c";
   public static final String PAUSE = "\ue12e";
   public static final String PREV = "\ue15f";
   public static final String NEXT = "\ue160";
   public static final String SHUFFLE = "\ue15e";
   public static final String REPEAT = "\ue146";
   public static final String CROWN = "\ue1d6";
   public static final String DOWNLOAD = "\ue0b2";
   public static final String TRASH = "\ue18e";
   public static final String ARROW_RIGHT = "\ue049";
   public static final String CHEVRON_DOWN = "\ue06d";
   public static final String MUSIC = "\ue122";
   public static final String GEM = "\ue242";
   public static final String SIGNAL = "\ue25f";
   public static final String CHECK = "\ue06c";
   public static final String CLOCK = "\ue087";
   public static final String SERVER = "\ue153";
   public static final String HEART = "\ue0f2";
   public static final String WAND = "\ue357";
   public static final String STAR = "\ue176";
   public static final String SLIDERS = "\ue29a";
   public static final String CONTRAST = "\ue09d";
   public static final String ROTATE = "\ue149";
   public static final String FILE = "\ue0c0";
   public static final String FLOPPY = "\ue14d";
   public static final String UPLOAD = "\ue19e";
   public static final String KEY = "\ue0fd";
   public static final String WIFI = "\ue1ae";
   public static final String USERS = "\ue1a4";
   public static final String MEMORY = "\ue445";
   public static final String MICROCHIP = "\ue0a9";
   public static final String MOON = "\ue11e";
   public static final String ARROWS = "\ue121";
   public static final String LAYERS = "\ue529";
   public static final String DROPLET = "\ue0b4";
   public static final String EXPAND = "\ue112";
   public static final String ROTATE_LEFT = "\ue148";
   public static final String CHEVRON_RIGHT = "\ue06f";
   public static final String CHEVRON_LEFT = "\ue06e";
   public static final String APERTURE = "\ue040";
   public static final String FILM = "\ue0d0";
   public static final String FOCUS = "\ue29e";
   public static final String CLOUD_FOG = "\ue214";
   public static final String SUN_DIM = "\ue299";
   public static final String ECLIPSE = "\ue59d";
   public static final String CHEVRON_UP = "\ue070";
   public static final String SPARKLES = "\ue412";
   public static final String SHIRT = "\ue1ca";
   public static final String SMILE = "\ue164";
   public static final String GLOBE = "\ue0e8";
   public static final String PENCIL = "\ue1f9";
   public static final String CLAPPERBOARD = "\ue29b";
   public static final String CLOUD_RAIN = "\ue08e";
   public static final String SNOWFLAKE = "\ue165";
   public static final String LEAF = "\ue2de";
   public static final String WIND = "\ue1b0";
   public static final String COPY = "\ue09e";
   public static final String HAND = "\ue1d7";
   public static final String PARTY = "\ue343";
   public static final String SWORDS = "\ue2b4";
   public static final String SWORD = "\ue2b3";
   public static final String TARGET = "\ue180";
   public static final String WRENCH = "\ue1b1";
   public static final String BACK = "\ue0a7";
   public static final String SCAN_EYE = "\ue536";
   public static final String DOLLAR = "\ue47d";
   public static final String DONUT = "\ue4bc";
   public static final String TROPHY = "\ue373";
   public static final String FEATHER = "\ue0be";
   public static final String CLOUD = "\ue088";
   public static final String ORBIT = "\ue3e7";
   public static final String ROCKET = "\ue286";
   public static final String PAINTBRUSH = "\ue2e7";
   public static final String SWATCH = "\ue59f";
   public static final String REFRESH = "\ue145";
   public static final String BAN = "\ue051";
   public static final String SUNRISE = "\ue179";
   public static final String SUNSET = "\ue17a";
   public static final String WAVES = "\ue283";
   public static final String FLAME = "\ue0d2";
   public static final String POINTER = "\ue1c3";
   public static final String GLASSES = "\ue20d";
   public static final String PACKAGE = "\ue129";
   public static final String MAP_PIN = "\ue111";
   public static final String GAUGE = "\ue1bf";
   public static final String LIGHTBULB = "\ue1c2";
   public static final String CIRCLE_USER = "\ue461";
   public static final String PIPETTE = "\ue13b";
   public static final String FILE_INPUT = "\ue0c5";
   public static final String FILE_OUTPUT = "\ue0c8";
   public static final String IMAGE = "\ue0f6";
   public static final String DOT = "\ue44f";
   public static final String GHOST = "\ue0e5";
   public static final String CHECK_CIRCLE = "\uf8f1";
   public static final String CROSS_CIRCLE = "\uf8f2";
   public static final String WARNING = "\uf8f3";
   public static final String INFO_CIRCLE = "\uf8f4";

   public static short[] glyphRanges() {
      TreeSet<Integer> cps = new TreeSet<>();

      for (Field f : Icons.class.getDeclaredFields()) {
         if (f.getType() == String.class && Modifier.isStatic(f.getModifiers())) {
            try {
               String s = (String)f.get(null);
               cps.add(Integer.valueOf(s.charAt(0)));
            } catch (IllegalAccessException var6) {
            }
         }
      }

      short[] out = new short[cps.size() * 2 + 1];
      int i = 0;

      for (int cp : cps) {
         out[i++] = (short)cp;
         out[i++] = (short)cp;
      }

      out[i] = 0;
      return out;
   }

   private Icons() {
   }
}
