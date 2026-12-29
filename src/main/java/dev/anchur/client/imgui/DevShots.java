package dev.anchur.client.imgui;

import dev.anchur.client.AnchurClient;
import dev.anchur.client.camera.CameraState;
import dev.anchur.client.chunkfinder.finder.ChunkMarkerRenderer;
import dev.anchur.client.config.Settings;
import dev.anchur.client.hud.HudOverlay;
import dev.anchur.client.hud.ItemIcons;
import dev.anchur.client.hud.Lyrics;
import dev.anchur.client.hud.Notifications;
import dev.anchur.client.module.Binds;
import dev.anchur.client.module.ChunkFinders;
import dev.anchur.client.module.Lists;
import dev.anchur.client.module.Modules;
import dev.anchur.client.module.Setting;
import dev.anchur.client.protect.SkinProtect;
import dev.anchur.client.render.ItemGlow;
import dev.anchur.client.render.WorldOverlay;
import dev.anchur.client.render.caves.GeodeFinder;
import dev.anchur.client.ui.ClickGui;
import dev.anchur.client.ui.Sounds;
import dev.anchur.client.ui.Theme;
import dev.anchur.client.ui.AnchurScreen;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import net.minecraft.class_1267;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1542;
import net.minecraft.class_1928;
import net.minecraft.class_1934;
import net.minecraft.class_1940;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_310;
import net.minecraft.class_408;
import net.minecraft.class_433;
import net.minecraft.class_442;
import net.minecraft.class_490;
import net.minecraft.class_5285;
import net.minecraft.class_5317;
import net.minecraft.class_5498;
import net.minecraft.class_7712;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;

final class DevShots {
   private static final String DIR = System.getProperty("anchurclient.devShots");
   private static float timer;
   private static float waitLog;
   private static final List<DevShots.Step> STEPS = new ArrayList<>();
   private static int phase;
   private static int step;
   private static boolean acted;

   static void afterRender(float dt, int w, int h) {
      if (DIR != null) {
         class_310 mc = class_310.method_1551();
         timer += dt;
         switch (phase) {
            case 0:
               if (!(mc.field_1755 instanceof class_442) || timer < 2.0F) {
                  return;
               }

               phase = 1;
               timer = 0.0F;
               mc.execute(
                  () -> {
                     String id = "AnchurDev";
                     if (mc.method_1586().method_230(id)) {
                        mc.method_41735().method_57784(id, () -> mc.method_1507(new class_442()));
                     } else {
                        class_1940 ls = new class_1940(
                           id,
                           class_1934.field_9220,
                           false,
                           class_1267.field_5801,
                           true,
                           new class_1928(class_7712.field_40260.comp_1011()),
                           class_7712.field_40260
                        );
                        mc.method_41735().method_41895(id, ls, new class_5285(424242L, true, false), class_5317::method_41598, new class_442());
                     }
                  }
               );
               break;
            case 1:
               mc.field_1690.field_1837 = false;
               if (mc.field_1755 instanceof class_433) {
                  mc.method_1507(null);
               }

               if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1755 == null) {
                  if (timer < 8.0F) {
                     return;
                  }

                  build();
                  phase = 2;
                  step = 0;
                  timer = 0.0F;
                  acted = false;
                  break;
               }

               if ((waitLog += dt) > 5.0F) {
                  waitLog = 0.0F;
                  AnchurClient.LOGGER.info("DEV waiting, screen={}", mc.field_1755);
               }

               timer = 0.0F;
               return;
            case 2:
               if (step >= STEPS.size()) {
                  phase = 3;
                  return;
               }

               DevShots.Step s = STEPS.get(step);
               if (!acted) {
                  s.action().run();
                  acted = true;
                  timer = 0.0F;
                  return;
               }

               if (timer < s.delay()) {
                  return;
               }

               if (s.shot() != null) {
                  save(new File(DIR, s.shot() + ".png"));
               }

               step++;
               acted = false;
               timer = 0.0F;
         }
      }
   }

   private static void cmd(String c) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1724 != null) {
         mc.field_1724.field_3944.method_45730(c);
      }
   }

   private static void shut(class_310 mc) {
      if (mc.field_1755 != null) {
         mc.method_1507(null);
      }

      mc.field_1705.method_1743().method_1808(false);
      mc.method_1566().method_2000();
   }

   private static void buildQuick() {
      class_310 mc = class_310.method_1551();
      STEPS.add(new DevShots.Step(3.0F, () -> {
         Modules.HUD.setEnabled(true);
         cmd("weather clear");
         cmd("time set 1000");
         cmd("gamemode creative");
         shut(mc);
         if (mc.field_1724.method_31549().field_7478) {
            mc.field_1724.method_31549().field_7479 = true;
         }

         cmd("tp @s 8.5 120 8.5 -90 50");
      }, null));
      if (Boolean.getBoolean("anchurclient.devItemGlow")) {
         String[] items = new String[]{
            "dirt",
            "experience_bottle",
            "diamond_sword\",components:{\"minecraft:enchantments\":{\"minecraft:sharpness\":5}}",
            "enchanted_golden_apple",
            "diamond"
         };
         Runnable log = () -> {
            StringBuilder sb = new StringBuilder();

            for (class_1297 e : mc.field_1687.method_18112()) {
               if (e instanceof class_1542 it) {
                  sb.append(it.method_6983().method_7909()).append('=').append(Integer.toHexString(WorldOverlay.glowColor(e))).append(' ');
               }
            }

            AnchurClient.LOGGER
               .info(
                  "ITEMGLOW style={} colours={} filter={} :: {}", new Object[]{Settings.itemGlowStyle, Settings.itemGlowColorMode, Settings.itemGlowFilter, sb}
               );
         };
         STEPS.add(
            new DevShots.Step(
               2.0F,
               () -> {
                  shut(mc);
                  cmd("kill @e[type=item]");
                  cmd("fill 10 118 4 16 125 13 air");

                  for (int ix = 0; ix < items.length; ix++) {
                     cmd(
                        "summon item 13.5 120.6 "
                           + (6.5 + ix * 1.2)
                           + " {NoGravity:1b,Motion:[0.0d,0.0d,0.0d],PickupDelay:32767,Age:-32768,Item:{id:\"minecraft:"
                           + items[ix]
                           + (items[ix].contains("\"") ? "" : "\"")
                           + ",count:1}}"
                     );
                  }

                  mc.field_1724.method_36456(-90.0F);
                  mc.field_1724.field_5982 = -90.0F;
                  mc.field_1724.method_36457(8.0F);
                  mc.field_1724.field_6004 = 8.0F;
                  cmd("tp @s 9.5 120 8.9 -90 8");
                  Modules.ITEM_GLOW.setEnabled(false);
               },
               "i-0-off"
            )
         );

         for (int st = 0; st < ItemGlow.STYLES.length; st++) {
            int fs = st;
            STEPS.add(
               new DevShots.Step(
                  1.2F,
                  () -> {
                     Modules.ITEM_GLOW.setEnabled(true);
                     Settings.itemGlowStyle = fs;
                     Settings.itemGlowColorMode = 1;
                     Settings.itemGlowFilter = 0;
                     shut(mc);
                     cmd("kill @e[type=item]");

                     for (int ix = 0; ix < items.length; ix++) {
                        cmd(
                           "summon item 13.5 120.6 "
                              + (6.5 + ix * 1.2)
                              + " {NoGravity:1b,Motion:[0.0d,0.0d,0.0d],PickupDelay:32767,Age:-32768,Item:{id:\"minecraft:"
                              + items[ix]
                              + (items[ix].contains("\"") ? "" : "\"")
                              + ",count:1}}"
                        );
                     }

                     cmd("tp @s 9.5 120 8.9 -90 12");
                     if (fs == 0) {
                        log.run();
                     }
                  },
                  String.format("i-s%02d-%s", fs, ItemGlow.STYLES[fs].toLowerCase().replace(' ', '-'))
               )
            );
            if (fs == 4 || fs == 5) {
               STEPS.add(new DevShots.Step(0.5F, () -> {}, String.format("i-s%02d-b", fs)));
            }
         }

         STEPS.add(new DevShots.Step(1.2F, () -> {
            Settings.itemGlowStyle = 1;
            Settings.itemGlowColorMode = 2;
            log.run();
         }, "i-5-rainbow"));
         STEPS.add(new DevShots.Step(1.2F, () -> {
            Settings.itemGlowColorMode = 0;
            log.run();
         }, "i-6-custom"));
         STEPS.add(new DevShots.Step(1.2F, () -> {
            Settings.itemGlowColorMode = 1;
            Settings.itemGlowFilter = 1;
            log.run();
         }, "i-7-uncommon"));
         STEPS.add(new DevShots.Step(1.2F, () -> {
            Settings.itemGlowFilter = 2;
            log.run();
         }, "i-8-enchanted"));
         STEPS.add(new DevShots.Step(1.5F, () -> {
            shut(mc);
            Settings.itemGlowFilter = 0;
            cmd("fill 11 119 4 11 123 13 stone");
            log.run();
         }, "i-9-wall"));
         STEPS.add(new DevShots.Step(1.2F, () -> Settings.itemGlowHeld = 0, "i-9b-wall-heldoff"));
         STEPS.add(new DevShots.Step(1.5F, () -> {
            Modules.ITEM_GLOW.setEnabled(false);
            cmd("kill @e[type=item]");
            cmd("summon armor_stand 13.5 119.5 10.5 {Glowing:1b,NoGravity:1b}");
            cmd("summon item 13.5 120.6 7.5 {Glowing:1b,NoGravity:1b,PickupDelay:32767,Age:-32768,Item:{id:\"minecraft:diamond\",count:1}}");
         }, "i-9c-vanilla-wall"));
         STEPS.add(
            new DevShots.Step(
               1.5F,
               () -> {
                  cmd("kill @e[type=armor_stand]");
                  cmd("kill @e[type=item]");
                  Modules.ITEM_GLOW.setEnabled(true);
                  Settings.itemGlowStyle = 0;
                  cmd("summon item 13.5 120.6 7.5 {NoGravity:1b,Motion:[0.0d,0.0d,0.0d],PickupDelay:32767,Age:-32768,Item:{id:\"minecraft:diamond\",count:1}}");
                  cmd(
                     "summon item 13.5 120.6 10.5 {NoGravity:1b,Motion:[0.0d,0.0d,0.0d],PickupDelay:32767,Age:-32768,Item:{id:\"minecraft:totem_of_undying\",count:1}}"
                  );
               },
               "i-9d-ours-outline-wall"
            )
         );
         STEPS.add(new DevShots.Step(1.2F, () -> {
            Settings.itemGlowStyle = 1;
            log.run();
         }, "i-9e-ours-glow-wall"));
         STEPS.add(new DevShots.Step(0.3F, () -> Settings.itemGlowHeld = 2, null));
         STEPS.add(new DevShots.Step(1.5F, () -> {
            shut(mc);
            cmd("fill 10 118 4 16 125 13 air");
            cmd("kill @e[type=item]");
            cmd("item replace entity @s weapon.mainhand with diamond_sword[enchantments={sharpness:5}]");
            cmd("summon armor_stand 12.5 119.5 8.9 {ShowArms:1b,NoGravity:1b,Rotation:[90f,0f],equipment:{mainhand:{id:\"minecraft:golden_sword\",count:1}}}");
            Settings.itemGlowStyle = 1;
            Settings.itemGlowColorMode = 1;
            Settings.itemGlowHeld = 2;
         }, null));
         STEPS.add(
            new DevShots.Step(
               1.2F,
               () -> AnchurClient.LOGGER
                  .info("ITEMGLOW held deferred={} hand={}", ItemGlow.deferred, Integer.toHexString(ItemGlow.firstPerson(mc.field_1724.method_6047()))),
               "i-10-hand"
            )
         );
         STEPS.add(new DevShots.Step(1.2F, () -> Settings.itemGlowStyle = 0, "i-11-hand-outline"));
         STEPS.add(new DevShots.Step(1.2F, () -> {
            Settings.itemGlowStyle = 1;
            cmd("item replace entity @s weapon.offhand with air");
         }, "i-11b-sword-only"));
         STEPS.add(new DevShots.Step(1.2F, () -> {
            cmd("item replace entity @s weapon.offhand with totem_of_undying");
            cmd("item replace entity @s weapon.mainhand with air");
         }, "i-11c-totem-only"));
         STEPS.add(new DevShots.Step(0.3F, () -> cmd("item replace entity @s weapon.mainhand with diamond_sword[enchantments={sharpness:5}]"), null));
         STEPS.add(new DevShots.Step(1.2F, () -> {
            Settings.itemGlowStyle = 1;
            Settings.itemGlowHeld = 0;
         }, "i-12-held-off"));
         STEPS.add(new DevShots.Step(1.2F, () -> {
            Settings.itemGlowHeld = 2;
            mc.field_1690.method_31043(class_5498.field_26666);
         }, "i-13-third"));
         STEPS.add(new DevShots.Step(1.2F, () -> Settings.itemGlowHeld = 1, "i-14-third-yours"));
         STEPS.add(new DevShots.Step(0.5F, () -> {
            mc.field_1690.method_31043(class_5498.field_26664);
            Settings.itemGlowHeld = 2;
            cmd("kill @e[type=armor_stand]");
            cmd("item replace entity @s weapon.mainhand with totem_of_undying");
            cmd("kill @e[type=item]");
            cmd("fill 10 118 4 16 125 13 air");
            Modules.ITEM_GLOW.setEnabled(false);
            Settings.itemGlowStyle = 1;
            Settings.itemGlowColorMode = 1;
            AnchurClient.LOGGER.info("QUICK DONE");
         }, "zz-done"));
      } else if (Boolean.getBoolean("anchurclient.devAlerts")) {
         STEPS.add(new DevShots.Step(2.0F, () -> {
            shut(mc);
            Modules.WEATHER.setEnabled(true);
            Settings.weatherRain = true;
            Settings.weatherThunder = true;
            cmd("weather clear");
         }, null));
         STEPS.add(new DevShots.Step(2.0F, () -> {
            cmd("weather rain");
            int x = mc.field_1724.method_31477() + 3;
            int y = mc.field_1724.method_31478();
            int z = mc.field_1724.method_31479() + 3;
            cmd("setblock " + x + " " + y + " " + z + " diamond_ore");
         }, null));
         STEPS.add(new DevShots.Step(1.5F, () -> Modules.BLOCK_NOTIFY.setEnabled(true), null));
         STEPS.add(new DevShots.Step(2.5F, () -> {
            ChunkFinders.notify(mc, Modules.SUS_CHUNK_FINDER, "Grown amethyst at -12344, 56712");
            AnchurClient.LOGGER.info("ALERT TEST chat lines={}", mc.field_1705.method_1743().method_1809().size());
         }, null));
         STEPS.add(new DevShots.Step(0.6F, () -> shut(mc), "a-1-alerts"));
         STEPS.add(new DevShots.Step(0.5F, () -> {
            Modules.WEATHER.setEnabled(false);
            Modules.BLOCK_NOTIFY.setEnabled(false);
            cmd("weather clear");
            AnchurClient.LOGGER.info("QUICK DONE");
         }, "zz-done"));
      } else if (Boolean.getBoolean("anchurclient.devGeodes")) {
         Runnable look = () -> {
            shut(mc);
            mc.field_1724.method_36456(-45.0F);
            mc.field_1724.field_5982 = -45.0F;
            mc.field_1724.method_36457(35.0F);
            mc.field_1724.field_6004 = 35.0F;
         };
         STEPS.add(new DevShots.Step(3.0F, () -> {
            Modules.POTATO.setEnabled(false);
            Modules.CHUNK_FINDER.setEnabled(false);
            Modules.LIGHT_FINDER.setEnabled(false);
            cmd("gamemode spectator");
            cmd("tp @s 8.5 10 8.5 -45 35");
            Settings.lightFinderCaveSeed = String.valueOf(mc.method_1576().method_30002().method_8412());
            GeodeFinder.devMaxY = 30;
            Settings.susChunkPlateY = -20;
            Settings.susChunkHeight = 8;
            Modules.SUS_CHUNK_FINDER.setEnabled(true);
         }, null));
         int[][] spots = new int[][]{{8, 8}, {600, 40}, {-500, 520}, {1200, -900}, {-1500, -300}};
         int[] tot = new int[4];

         for (int si = 0; si < spots.length; si++) {
            int[] spot = spots[si];
            if (si > 0) {
               STEPS.add(new DevShots.Step(1.0F, () -> cmd("tp @s " + spot[0] + ".5 10 " + spot[1] + ".5 -45 35"), null));
            }

            STEPS.add(new DevShots.Step(si == 0 ? 40.0F : 30.0F, look, null));
            STEPS.add(
               new DevShots.Step(
                  0.5F,
                  () -> {
                     List<GeodeFinder.Geode> geodes = GeodeFinder.geodes(1000);
                     int pcx = mc.field_1724.method_31477() >> 4;
                     int pcz = mc.field_1724.method_31479() >> 4;
                     int r = 5;
                     List<class_2338> real = new ArrayList<>();
                     int loaded = 0;

                     for (int dx = -r; dx <= r; dx++) {
                        for (int dz = -r; dz <= r; dz++) {
                           class_2818 ch = mc.field_1687.method_2935().method_12126(pcx + dx, pcz + dz, false);
                           if (ch != null) {
                              loaded++;
                              class_2826[] secs = ch.method_12006();

                              for (int ix = 0; ix < secs.length; ix++) {
                                 class_2826 sec = secs[ix];
                                 if (sec != null && !sec.method_38292() && sec.method_19523(stx -> stx.method_27852(class_2246.field_27160))) {
                                    for (int y = 0; y < 16; y++) {
                                       for (int z = 0; z < 16; z++) {
                                          for (int x = 0; x < 16; x++) {
                                             if (sec.method_12254(x, y, z).method_27852(class_2246.field_27160)) {
                                                real.add(new class_2338((pcx + dx) * 16 + x, mc.field_1687.method_31607() + ix * 16 + y, (pcz + dz) * 16 + z));
                                             }
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }

                     int hit = 0;
                     int checked = 0;

                     for (GeodeFinder.Geode g : geodes) {
                        if (Math.abs((g.x() >> 4) - pcx) <= r - 1 && Math.abs((g.z() >> 4) - pcz) <= r - 1) {
                           checked++;

                           for (class_2338 b : real) {
                              if (b.method_10262(new class_2338(g.x(), g.y(), g.z())) <= 64.0) {
                                 hit++;
                                 break;
                              }
                           }
                        }
                     }

                     int missed = 0;
                     int realGroups = 0;
                     List<class_2338> seen = new ArrayList<>();

                     for (class_2338 bx : real) {
                        if (Math.abs((bx.method_10263() >> 4) - pcx) <= r - 2 && Math.abs((bx.method_10260() >> 4) - pcz) <= r - 2) {
                           boolean dup = false;

                           for (class_2338 s : seen) {
                              if (s.method_10262(bx) <= 144.0) {
                                 dup = true;
                                 break;
                              }
                           }

                           if (!dup) {
                              seen.add(bx);
                              realGroups++;
                              boolean found = false;

                              for (GeodeFinder.Geode gx : geodes) {
                                 if (bx.method_10262(new class_2338(gx.x(), gx.y(), gx.z())) <= 144.0) {
                                    found = true;
                                    break;
                                 }
                              }

                              if (!found) {
                                 missed++;
                                 AnchurClient.LOGGER.info("GEODE TEST missed real geode near {}", bx);
                              }
                           }
                        }
                     }

                     tot[0] += checked;
                     tot[1] += hit;
                     tot[2] += realGroups;
                     tot[3] += missed;
                     AnchurClient.LOGGER
                        .info(
                           "GEODE TEST at {} chunks={} loaded={} predicted={} checked={} confirmed={} realGeodes={} missed={}  TOTAL checked={} confirmed={} real={} missed={}",
                           new Object[]{
                              mc.field_1724.method_24515(),
                              GeodeFinder.doneChunks(),
                              loaded,
                              geodes.size(),
                              checked,
                              hit,
                              realGroups,
                              missed,
                              tot[0],
                              tot[1],
                              tot[2],
                              tot[3]
                           }
                        );
                  },
                  null
               )
            );
            if (si == 1) {
               STEPS.add(new DevShots.Step(0.05F, look, "g-1-geodes"));
            }
         }

         int[] tgt = new int[3];
         STEPS.add(new DevShots.Step(1.0F, () -> {
            List<GeodeFinder.Geode> gs = GeodeFinder.geodes(1000);
            if (!gs.isEmpty()) {
               GeodeFinder.Geode g = gs.get(0);
               tgt[0] = g.x();
               tgt[1] = g.y();
               tgt[2] = g.z();
               cmd("tp @s " + (g.x() + 0.5) + " " + (g.y() + 14) + " " + (g.z() + 0.5) + " 0 90");
            }
         }, null));
         Runnable down = () -> {
            shut(mc);
            mc.field_1724.method_36457(90.0F);
            mc.field_1724.field_6004 = 90.0F;
         };
         STEPS.add(new DevShots.Step(3.0F, down, null));
         STEPS.add(new DevShots.Step(0.05F, down, "g-2-geode-label"));
         STEPS.add(new DevShots.Step(0.5F, () -> {
            Modules.SUS_CHUNK_FINDER.setEnabled(false);
            GeodeFinder.devMaxY = 0;
            Settings.susChunkPlateY = 63;
            Settings.susChunkHeight = 16;
            AnchurClient.LOGGER.info("QUICK DONE");
         }, "zz-done"));
      } else if (Boolean.getBoolean("anchurclient.devPotato")) {
         STEPS.add(
            new DevShots.Step(
               3.0F,
               () -> {
                  Modules.POTATO.setEnabled(false);
                  Modules.CHUNK_FINDER.setEnabled(false);
                  Modules.SUS_CHUNK_FINDER.setEnabled(false);
                  Modules.LIGHT_FINDER.setEnabled(false);
                  Settings.potatoFlat = true;
                  Settings.potatoTwoTone = true;
                  Settings.potatoHidePlants = true;
                  Settings.potatoWater = 0.2F;
                  cmd("fill -4 190 -4 36 205 36 air");
                  cmd("fill -4 199 -4 36 199 36 grass_block");
                  cmd("fill 2 194 2 12 194 12 diamond_ore");
                  cmd("fill 2 195 2 12 199 12 water");

                  for (int ixxx = 0; ixxx < 5; ixxx++) {
                     cmd("setblock " + (3 + ixxx * 2) + " 195 4 kelp_plant");
                     cmd("setblock " + (3 + ixxx * 2) + " 196 4 kelp_plant");
                     cmd("setblock " + (3 + ixxx * 2) + " 197 4 kelp");
                  }

                  cmd("fill 3 195 8 11 195 8 seagrass");
                  cmd("fill 15 200 2 30 200 4 short_grass");
                  cmd("fill 15 200 5 30 200 5 fern");
                  String[] flowers = new String[]{"poppy", "dandelion", "blue_orchid", "allium", "cornflower", "oxeye_daisy", "oak_sapling", "red_mushroom"};

                  for (int ixx = 0; ixx < flowers.length; ixx++) {
                     cmd("setblock " + (15 + ixx * 2) + " 200 7 " + flowers[ixx]);
                  }

                  cmd("setblock 15 200 9 tall_grass[half=lower]");
                  cmd("setblock 15 201 9 tall_grass[half=upper]");
                  cmd("setblock 17 200 9 rose_bush[half=lower]");
                  cmd("setblock 17 201 9 rose_bush[half=upper]");
                  String[] blocks = new String[]{
                     "diamond_ore",
                     "coal_ore",
                     "iron_ore",
                     "gold_ore",
                     "redstone_ore",
                     "lapis_ore",
                     "emerald_ore",
                     "stone",
                     "cobblestone",
                     "dirt",
                     "oak_log",
                     "oak_planks",
                     "tnt",
                     "grass_block",
                     "sand",
                     "oak_leaves",
                     "glass",
                     "bricks"
                  };

                  for (int ix = 0; ix < blocks.length; ix++) {
                     cmd("setblock " + (ix * 2 - 2) + " 200 16 " + blocks[ix]);
                  }

                  cmd("item replace entity @s hotbar.0 with poppy");
                  cmd("item replace entity @s hotbar.1 with short_grass");
                  cmd("item replace entity @s hotbar.2 with kelp");
                  cmd("tp @s 15 206 -3 0 40");
                  cmd("kill @e[type=!player]");
                  mc.field_1724.method_31548().method_61496(3);
               },
               null
            )
         );
         Runnable aim = () -> {
            shut(mc);
            mc.field_1724.method_36456(0.0F);
            mc.field_1724.field_5982 = 0.0F;
            mc.field_1724.method_36457(40.0F);
            mc.field_1724.field_6004 = 40.0F;
         };
         STEPS.add(new DevShots.Step(2.0F, aim, null));
         STEPS.add(new DevShots.Step(0.05F, aim, "p-0-before"));
         STEPS.add(new DevShots.Step(0.3F, () -> Modules.POTATO.setEnabled(true), null));
         STEPS.add(new DevShots.Step(25.0F, aim, null));
         STEPS.add(new DevShots.Step(0.05F, aim, "p-1-potato"));
         STEPS.add(new DevShots.Step(0.3F, () -> Settings.potatoHidePlants = false, null));
         STEPS.add(new DevShots.Step(4.0F, aim, null));
         STEPS.add(new DevShots.Step(0.05F, aim, "p-2-plants-shown-rebuild-only"));
         STEPS.add(new DevShots.Step(0.3F, () -> {
            Settings.potatoHidePlants = true;
            Settings.potatoTwoTone = false;
         }, null));
         STEPS.add(new DevShots.Step(25.0F, aim, null));
         STEPS.add(new DevShots.Step(0.05F, aim, "p-3-one-colour"));
         STEPS.add(new DevShots.Step(0.3F, () -> {
            Settings.potatoTwoTone = true;
            Settings.potatoWater = 1.0F;
         }, null));
         STEPS.add(new DevShots.Step(25.0F, aim, null));
         STEPS.add(new DevShots.Step(0.05F, aim, "p-4-water-full"));
         STEPS.add(new DevShots.Step(0.3F, () -> {
            Settings.potatoWater = 0.2F;
            Modules.POTATO.setEnabled(false);
         }, null));
         STEPS.add(new DevShots.Step(25.0F, aim, null));
         STEPS.add(new DevShots.Step(0.05F, aim, "p-5-off-again"));
         STEPS.add(new DevShots.Step(0.5F, () -> AnchurClient.LOGGER.info("QUICK DONE"), "zz-done"));
      } else if (Boolean.getBoolean("anchurclient.devFreecam")) {
         double[] start = new double[3];

         for (int pass = 0; pass < 3; pass++) {
            boolean keep = pass < 2;
            boolean sneak = pass > 0;
            STEPS.add(new DevShots.Step(pass == 0 ? 5.0F : 1.5F, () -> {
               mc.field_1724.method_31549().field_7479 = false;
               cmd("fill 0 199 0 47 199 16 stone");
               cmd("fill 0 200 0 47 203 16 air");
               cmd("tp @s 2.5 200 8.5 -90 10");
               Settings.freecamKeepMovement = keep;
               mc.field_1690.field_1894.method_23481(true);
               mc.field_1690.field_1832.method_23481(sneak);
            }, null));
            STEPS.add(new DevShots.Step(0.4F, () -> Modules.FREECAM.setEnabled(true), null));
            STEPS.add(new DevShots.Step(0.3F, () -> {
               mc.field_1690.field_1894.method_23481(false);
               mc.field_1690.field_1832.method_23481(false);
               start[0] = mc.field_1724.method_23317();
               start[1] = mc.field_1724.method_23321();
            }, null));
            STEPS.add(new DevShots.Step(2.5F, () -> {}, "q-fc-" + pass + (keep ? "-keep" : "-stop") + (sneak ? "-sneak" : "-walk")));
            STEPS.add(
               new DevShots.Step(
                  0.2F,
                  () -> {
                     double moved = Math.hypot(mc.field_1724.method_23317() - start[0], mc.field_1724.method_23321() - start[1]);
                     AnchurClient.LOGGER
                        .info(
                           "FREECAM TEST keep={} input={} {} moved={} sneaking={} freecam={}",
                           new Object[]{
                              keep,
                              mc.field_1724.field_3913.field_54155,
                              mc.field_1724.field_3913.method_3128().field_1343
                                 + ","
                                 + mc.field_1724.field_3913.method_3128().field_1342
                                 + " held="
                                 + CameraState.heldMove.field_1343
                                 + ","
                                 + CameraState.heldMove.field_1342
                                 + " zza="
                                 + mc.field_1724.field_6250
                                 + " pos="
                                 + mc.field_1724.method_73189()
                                 + " onGround="
                                 + mc.field_1724.method_24828()
                                 + " flying="
                                 + mc.field_1724.method_31549().field_7479,
                              String.format("%.2f", moved),
                              mc.field_1724.method_5715(),
                              CameraState.freecam
                           }
                        );
                     Modules.FREECAM.setEnabled(false);
                  },
                  null
               )
            );
         }

         STEPS.add(new DevShots.Step(1.0F, () -> {
            Settings.freecamKeepMovement = false;
            AnchurClient.LOGGER.info("FREECAM TEST after-off sneaking={}", mc.field_1724.method_5715());
            AnchurClient.LOGGER.info("QUICK DONE");
         }, "zz-done"));
      } else {
         boolean skyOnly = Boolean.getBoolean("anchurclient.devSkyOnly");
         if (!skyOnly) {
            STEPS.add(new DevShots.Step(4.0F, () -> {
               mc.field_1724.method_36456(-90.0F);
               mc.field_1724.field_5982 = -90.0F;
               mc.field_1724.method_36457(50.0F);
               mc.field_1724.field_6004 = 50.0F;
               Modules.CHUNK_FINDER.setEnabled(true);
            }, null));
            STEPS.add(new DevShots.Step(0.5F, () -> {
               int[] n = new int[]{0};
               n[0] = ChunkMarkerRenderer.regionAreas().size();
               AnchurClient.LOGGER.info("CHUNK TEST found={} y={}", n[0], Settings.chunkFinderPlateY);
            }, "q-01-chunk-plates"));
            STEPS.add(new DevShots.Step(1.0F, () -> {
               Settings.chunkFinderPlateY = 100;
               Settings.chunkFinderColor = -12525313;
            }, "q-02-chunk-plates-y100-blue"));
            STEPS.add(new DevShots.Step(0.3F, () -> {
               Settings.chunkFinderPlateY = 63;
               Settings.chunkFinderColor = -11716;
            }, null));
            String[] cs = WorldOverlay.CHUNK_STYLES;

            for (int i = 0; i < cs.length; i++) {
               STEPS.add(new DevShots.Step(0.8F, () -> {
                  mc.field_1724.method_36456(-90.0F);
                  mc.field_1724.field_5982 = -90.0F;
                  mc.field_1724.method_36457(50.0F);
                  mc.field_1724.field_6004 = 50.0F;
               }, "q-02s-" + i + "-" + cs[i].toLowerCase().replace(' ', '-')));
            }

            STEPS.add(new DevShots.Step(0.8F, () -> {
               Settings.chunkFinderTracer = true;
               Settings.chunkFinderGrid = false;
               Settings.chunkFinderHeight = 40;
            }, "q-02t-box-tall-tracer-nogrid"));
            STEPS.add(new DevShots.Step(0.8F, () -> {
               Settings.chunkFinderTracer = false;
               Settings.chunkFinderPlateY = 110;
               Settings.chunkFinderHeight = 30;
            }, "q-02u-filled-camera-inside"));
            STEPS.add(new DevShots.Step(0.3F, () -> {
               Settings.chunkFinderPlateY = 63;
               Settings.chunkFinderColor = -11716;
               Settings.chunkFinderHeight = 16;
               Settings.chunkFinderGrid = true;
               Settings.chunkFinderTracer = false;
               Modules.CHUNK_FINDER.setEnabled(false);
            }, null));
            STEPS.add(new DevShots.Step(1.8F, () -> {
               mc.field_1724.method_36457(10.0F);
               mc.field_1724.field_6004 = 10.0F;
               Settings.hudPillShape = 2;
               mc.method_1507(new AnchurScreen());
               ClickGui.devExpand(Modules.CHUNK_FINDER);
            }, "q-03-menu-square"));
            STEPS.add(new DevShots.Step(1.0F, () -> Settings.hudPillShape = 1, "q-04-menu-less-round"));
            STEPS.add(new DevShots.Step(1.0F, () -> Settings.hudPillShape = 0, "q-05-menu-round"));
            STEPS.add(new DevShots.Step(1.0F, () -> {
               ClickGui.devExpand(Modules.CHUNK_FINDER);
               ClickGui.requestClose();
            }, null));
         }

         if (Boolean.getBoolean("anchurclient.devChunkOnly")) {
            STEPS.add(new DevShots.Step(0.5F, () -> AnchurClient.LOGGER.info("QUICK DONE"), "zz-done"));
         } else {
            STEPS.add(new DevShots.Step(0.5F, () -> AnchurClient.LOGGER.info("QUICK DONE"), "zz-done"));
         }
      }
   }

   private static void build() {
      class_310 mc = class_310.method_1551();
      if (Boolean.getBoolean("anchurclient.devQuick")) {
         buildQuick();
      } else {
         STEPS.add(new DevShots.Step(0.5F, () -> {
            Modules.HUD.setEnabled(true);
            Modules.ARMOR_STATUS.setEnabled(true);
            Modules.KEYSTROKES.setEnabled(true);
            Modules.MODULE_LIST.setEnabled(true);
            Modules.SPRINT.setEnabled(true);
            Modules.SWING.setEnabled(true);
            Settings.hudFps = true;
            cmd("weather clear");
            cmd("time set 1000");
            cmd("gamemode creative");
            cmd("item replace entity @s armor.head with diamond_helmet");
            cmd("item replace entity @s armor.chest with iron_chestplate");
            shut(mc);
            mc.field_1724.method_36456(-90.0F);
            mc.field_1724.method_36457(5.0F);
            mc.field_1724.field_5982 = -90.0F;
            mc.field_1724.field_6004 = 5.0F;
         }, null));
         STEPS.add(new DevShots.Step(3.0F, () -> {
            shut(mc);
            HudOverlay.resetLayout();
         }, null));
         STEPS.add(new DevShots.Step(4.0F, () -> shut(mc), "hud-01"));
         STEPS.add(new DevShots.Step(1.5F, () -> {
            HudOverlay.BPS.ax = 0.3F;
            HudOverlay.BPS.ay = 0.3F;
            HudOverlay.PING.ax = 0.7F;
            HudOverlay.PING.ay = 0.2F;
         }, "hud-02-moved"));
         STEPS.add(new DevShots.Step(0.3F, () -> HudOverlay.resetLayout(), null));
         STEPS.add(new DevShots.Step(3.0F, () -> {
            Modules.MINIMAP.setEnabled(true);
            Modules.TOTEMS.setEnabled(true);
            Settings.armorStyle = 0;
            Settings.armorHand = true;
            cmd("clear @s totem_of_undying");
            cmd("give @s totem_of_undying 3");
            cmd("item replace entity @s weapon.offhand with totem_of_undying");
            cmd("item replace entity @s weapon.mainhand with diamond_sword");
            cmd("item replace entity @s armor.legs with netherite_leggings");
            cmd("item replace entity @s armor.feet with golden_boots");
            shut(mc);
         }, "hud-03-new"));
         STEPS.add(new DevShots.Step(2.0F, () -> {
            mc.field_1724.method_36456(30.0F);
            mc.field_1724.field_5982 = 30.0F;
         }, "hud-04-turned"));
         STEPS.add(new DevShots.Step(2.0F, () -> {
            cmd("summon cow ~8 ~ ~3");
            cmd("summon pig ~-6 ~ ~10");
            cmd("summon sheep ~3 ~ ~-12");
            cmd("summon chicken ~-15 ~ ~-4");
            Settings.minimapStyle = 0;
            shut(mc);
         }, "hud-04b-world-dots"));
         STEPS.add(new DevShots.Step(1.5F, () -> {
            Settings.minimapStyle = 1;
            shut(mc);
         }, "hud-04c-radar"));
         STEPS.add(new DevShots.Step(0.2F, () -> Settings.minimapStyle = 0, null));
         STEPS.add(new DevShots.Step(2.0F, () -> {
            Settings.minimapRotate = false;
            Settings.minimapCoords = true;
            Settings.minimapRange = 3;
            Modules.MINIMAP.opacity = 0.45F;
            Modules.KEYSTROKES.opacity = 0.45F;
            Settings.armorVertical = true;
            cmd("clear @s totem_of_undying");
         }, "hud-05-variants"));
         STEPS.add(new DevShots.Step(1.5F, () -> {
            Settings.armorStyle = 1;
            Settings.armorVertical = false;
            Settings.keysSpace = false;
         }, "hud-06-pills"));
         STEPS.add(new DevShots.Step(1.5F, () -> {
            Settings.minimapRotate = true;
            Settings.minimapCoords = false;
            Settings.minimapRange = 1;
            Modules.MINIMAP.opacity = 1.0F;
            Modules.KEYSTROKES.opacity = 1.0F;
            Settings.armorStyle = 0;
            Settings.armorHand = false;
            Settings.keysSpace = true;
            mc.method_1507(new AnchurScreen());
            ClickGui.devExpand(Modules.MINIMAP);
            ClickGui.devExpand(Modules.TOTEMS);
         }, "hud-07-settings"));
         STEPS.add(new DevShots.Step(0.3F, () -> {
            ClickGui.devExpand(Modules.MINIMAP);
            ClickGui.devExpand(Modules.TOTEMS);
            shut(mc);
         }, null));
         STEPS.add(new DevShots.Step(6.0F, () -> cmd("execute in minecraft:the_nether run tp @s 0 70 0"), "hud-08-nether"));
         STEPS.add(new DevShots.Step(5.0F, () -> cmd("execute in minecraft:overworld run tp @s 0 100 0"), null));
         STEPS.add(new DevShots.Step(0.6F, () -> {
            shut(mc);
            Modules.MINIMAP.setEnabled(false);
            Modules.FULLBRIGHT.toggle();
            Modules.FREECAM.toggle();
            Modules.FREECAM.toggle();
         }, "x-01-notifications"));
         STEPS.add(new DevShots.Step(0.3F, () -> Modules.FULLBRIGHT.setEnabled(false), null));
         STEPS.add(new DevShots.Step(1.5F, () -> {
            shut(mc);
            mc.field_1724.method_36456(0.0F);
            mc.field_1724.field_5982 = 0.0F;
            mc.field_1724.method_36457(10.0F);
            mc.field_1724.field_6004 = 10.0F;
            Modules.FREELOOK.setEnabled(true);
         }, null));
         STEPS.add(new DevShots.Step(1.5F, () -> {
            CameraState.turn(1000.0, 0.0);
            AnchurClient.LOGGER.info("FREELOOK TEST player yaw={} camera yaw={}", mc.field_1724.method_36454(), CameraState.yaw);
         }, "x-02-freelook"));
         STEPS.add(new DevShots.Step(1.0F, () -> Modules.FREELOOK.setEnabled(false), null));
         STEPS.add(new DevShots.Step(0.5F, () -> Modules.FREECAM.setEnabled(true), null));
         STEPS.add(new DevShots.Step(1.2F, () -> mc.field_1690.field_1894.method_23481(true), null));
         STEPS.add(new DevShots.Step(0.5F, () -> {
            mc.field_1690.field_1894.method_23481(false);
            CameraState.turn(1200.0, 0.0);
            AnchurClient.LOGGER.info("FREECAM TEST player at {} moved={}", mc.field_1724.method_73189(), mc.field_1724.method_18798());
         }, "x-03-freecam"));
         STEPS.add(new DevShots.Step(0.5F, () -> {
            Modules.FREECAM.setEnabled(false);
            cmd("fill ~-2 ~-1 ~3 ~2 ~3 ~3 minecraft:stone");
         }, null));
         STEPS.add(new DevShots.Step(0.5F, () -> {
            mc.field_1724.method_36456(0.0F);
            mc.field_1724.field_5982 = 0.0F;
            mc.field_1724.method_36457(0.0F);
            mc.field_1724.field_6004 = 0.0F;
            Modules.FREECAM.setEnabled(true);
         }, null));
         STEPS.add(new DevShots.Step(2.5F, () -> mc.field_1690.field_1894.method_23481(true), null));
         STEPS.add(new DevShots.Step(0.5F, () -> {
            mc.field_1690.field_1894.method_23481(false);
            class_243 c = mc.field_1773.method_19418().method_71156();
            AnchurClient.LOGGER.info("FREECAM WALL TEST camera z offset={} (wall starts at +3)", c.field_1350 - mc.field_1724.method_23321());
         }, "x-04-freecam-wall"));
         STEPS.add(new DevShots.Step(0.5F, () -> {
            Modules.FREECAM.setEnabled(false);
            cmd("fill ~-2 ~-1 ~3 ~2 ~3 ~3 minecraft:air");
         }, null));
         STEPS.add(new DevShots.Step(1.5F, () -> {
            cmd("scoreboard objectives add vicetest dummy");
            cmd("scoreboard objectives setdisplay sidebar vicetest");
            cmd("scoreboard players set Money:$12.5K vicetest 5");
            cmd("scoreboard players set Shards:40 vicetest 4");
            cmd("scoreboard players set Kills:7 vicetest 3");
            cmd("scoreboard players set Deaths:2 vicetest 2");
            cmd("scoreboard players set Playtime:3h vicetest 1");
            shut(mc);
         }, "x-05-stats-real"));
         STEPS.add(new DevShots.Step(1.5F, () -> Modules.NAME_TAGS.setEnabled(true), null));
         STEPS.add(new DevShots.Step(0.3F, () -> Modules.NAME_TAGS.setEnabled(false), null));
         STEPS.add(new DevShots.Step(1.5F, () -> {
            Settings.fakeMoney = "999M";
            Settings.fakeShards = "5000";
            Settings.fakeKills = "1337";
            Settings.fakeDeaths = "0";
            Settings.fakePlaytime = "30d";
            Modules.FAKE_STATS.setEnabled(true);
         }, "x-06-stats-fake"));
         STEPS.add(new DevShots.Step(1.5F, () -> {
            mc.method_1507(new AnchurScreen());
            ClickGui.devExpand(Modules.FAKE_STATS);
            ClickGui.devExpand(Modules.FREECAM);
         }, null));
         STEPS.add(new DevShots.Step(1.5F, () -> {
            ClickGui.devEdit(Modules.FAKE_STATS.settings.get(0));
            ClickGui.typeKey(259);
            ClickGui.typeChar("B");
            AnchurClient.LOGGER.info("TEXT TEST expanded={} money={}", ClickGui.devExpanded(Modules.FAKE_STATS), Settings.fakeMoney);
         }, "x-07-settings"));
         STEPS.add(new DevShots.Step(0.3F, () -> ClickGui.devEdit(null), null));
         STEPS.add(new DevShots.Step(0.5F, () -> {
            ClickGui.devExpand(Modules.FAKE_STATS);
            ClickGui.devExpand(Modules.FREECAM);
            ClickGui.requestClose();
            Modules.FAKE_STATS.setEnabled(false);
            cmd("scoreboard objectives remove vicetest");
         }, null));
         STEPS.add(new DevShots.Step(2.0F, () -> {
            shut(mc);
            Settings.hudServer = true;
            Settings.hudBiome = true;
            Settings.hudBps = true;
            Modules.MINIMAP.setEnabled(true);
            Settings.minimapStyle = 1;
            Modules.MODULE_LIST.setEnabled(true);
            HudOverlay.resetLayout();
         }, "y-01-hud"));
         STEPS.add(new DevShots.Step(2.0F, () -> {
            Settings.glassUi = true;
            Modules.FULLBRIGHT.toggle();
         }, "y-02-glass"));
         STEPS.add(new DevShots.Step(0.5F, () -> {
            Settings.glassUi = false;
            Modules.FULLBRIGHT.setEnabled(false);
            Settings.minimapStyle = 0;
         }, null));
         STEPS.add(new DevShots.Step(1.2F, () -> {
            Settings.hudPillShape = 2;
            Settings.hudOutline = true;
            Notifications.playerDetected("Notch");
         }, "y-02b-square-outline"));
         STEPS.add(new DevShots.Step(3.5F, () -> {
            Modules.SPOTIFY.setEnabled(true);
            mc.method_1507(new class_408("", false));
         }, "y-02d-square-chat"));
         STEPS.add(new DevShots.Step(1.2F, () -> {
            shut(mc);
            HudOverlay.NOTIFY.ax = 0.3F;
            HudOverlay.NOTIFY.ay = 0.3F;
            Notifications.playerDetected("Jeb_");
            Notifications.playerDetected("Dinnerbone");
         }, "y-02e-moved-notify"));
         STEPS.add(new DevShots.Step(0.5F, () -> {
            Settings.hudPillShape = 1;
            Settings.hudOutline = false;
         }, "y-02c-less-round"));
         STEPS.add(new DevShots.Step(0.2F, () -> {
            Settings.hudPillShape = 0;
            Modules.SPOTIFY.setEnabled(false);
            HudOverlay.NOTIFY.reset();
         }, null));
         STEPS.add(new DevShots.Step(2.5F, () -> {
            Settings.fakeMoney = "日本語 한국어 中文 Привет";
            mc.method_1507(new AnchurScreen());
            ClickGui.devExpand(Modules.FAKE_STATS);
         }, "y-03-languages"));
         STEPS.add(new DevShots.Step(0.5F, () -> {
            ClickGui.devExpand(Modules.FAKE_STATS);
            ClickGui.requestClose();
            Settings.fakeMoney = "0";
         }, null));
         STEPS.add(new DevShots.Step(3.0F, () -> {
            Settings.protectName = "AnchurPlayer";
            Modules.NAME_PROTECT.setEnabled(true);
            Settings.skinProtectName = "jeb_";
            Modules.SKIN_PROTECT.setEnabled(true);
            cmd("say hello from " + mc.method_1548().method_1676());
            mc.field_1724.method_36456(0.0F);
            mc.field_1724.field_5982 = 0.0F;
            mc.field_1724.method_36457(20.0F);
            mc.field_1724.field_6004 = 20.0F;
            Modules.FREELOOK.setEnabled(true);
         }, null));
         STEPS.add(new DevShots.Step(3.0F, () -> {
            CameraState.turn(1200.0, 0.0);
            AnchurClient.LOGGER.info("PROTECT TEST skin={} status={}", SkinProtect.skin() != null, SkinProtect.status());
         }, "y-04-protect"));
         STEPS.add(new DevShots.Step(0.5F, () -> {
            Modules.FREELOOK.setEnabled(false);
            Modules.NAME_PROTECT.setEnabled(false);
            Modules.SKIN_PROTECT.setEnabled(false);
         }, null));
         STEPS.add(
            new DevShots.Step(
               0.2F,
               () -> {
                  List<Lyrics.Line> l = Lyrics.parse("[ar:x]\n[00:01.50]Hello\n[00:03.00][00:05.25]World\nno tag\n[01:02.00]");
                  AnchurClient.LOGGER
                     .info(
                        "LYRICS TEST size={} first={}@{} last={}@{}",
                        new Object[]{l.size(), l.get(0).text(), l.get(0).time(), l.get(l.size() - 1).text(), l.get(l.size() - 1).time()}
                     );
               },
               null
            )
         );
         STEPS.add(new DevShots.Step(2.0F, () -> cmd("time set 18000"), "night-01-off"));
         STEPS.add(new DevShots.Step(2.0F, () -> Modules.FULLBRIGHT.setEnabled(true), "night-02-fullbright"));
         STEPS.add(new DevShots.Step(0.5F, () -> {
            Modules.FULLBRIGHT.setEnabled(false);
            cmd("time set 1000");
         }, null));
         STEPS.add(new DevShots.Step(0.2F, () -> {
            Modules.SPOTIFY.setEnabled(true);
            Settings.spotifyStyle = 1;
         }, null));
         STEPS.add(new DevShots.Step(1.5F, () -> mc.method_1507(new AnchurScreen()), "gui-01"));
         STEPS.add(new DevShots.Step(1.5F, () -> {
            ClickGui.devExpand(Modules.HUD);
            ClickGui.devExpand(Modules.SPOTIFY);
         }, "gui-02-settings"));
         STEPS.add(new DevShots.Step(1.2F, () -> Settings.spotifyStyle = 0, "gui-03-spotify-card"));
         STEPS.add(new DevShots.Step(0.2F, () -> {
            Settings.spotifyStyle = 1;
            ClickGui.devExpand(Modules.HUD);
            ClickGui.devExpand(Modules.SPOTIFY);
         }, null));
         STEPS.add(new DevShots.Step(1.5F, () -> {
            ClickGui.devExpand(Modules.CLICK_GUI);
            ClickGui.devColor(Modules.CLICK_GUI, "Accent colour");
         }, "gui-04-picker"));
         STEPS.add(new DevShots.Step(1.5F, () -> {
            Settings.customAccent = -11870592;
            Settings.theme = Theme.CUSTOM;
            Settings.panelColor = -15722458;
         }, "gui-05-custom"));
         STEPS.add(new DevShots.Step(1.5F, () -> {
            ClickGui.devColor(Modules.CLICK_GUI, "");
            Settings.uiScale = 1.3F;
            Settings.animations = false;
         }, "gui-06-scale"));
         STEPS.add(new DevShots.Step(0.3F, () -> {
            Settings.uiScale = 1.0F;
            Settings.animations = true;
            Settings.theme = 0;
            Settings.customAccent = -4610817;
            Settings.panelColor = -16053489;
            ClickGui.devExpand(Modules.CLICK_GUI);
            ClickGui.requestClose();
         }, null));
         STEPS.add(
            new DevShots.Step(
               2.5F,
               () -> {
                  shut(mc);
                  HudOverlay.resetLayout();
                  Settings.hudIcons = true;
                  Settings.hudUser = true;
                  Settings.hudTime = true;
                  Settings.hudFps = true;
                  HudOverlay.USER.link = "name";
                  HudOverlay.SERVER.link = "user";
                  HudOverlay.TIME.link = "server";
                  Modules.KEYBINDS.setEnabled(true);
                  Modules.FREELOOK.key = 88;
                  Modules.FREECAM.key = 90;
                  Settings.chatMacro1 = "/rtp";
                  Settings.chatMacroBind1 = 82;
                  Modules.CHAT_MACROS.setEnabled(true);
                  Modules.MODULE_LIST.setEnabled(true);
                  Settings.moduleListStyle = 1;
                  mc.field_1724.method_36456(-90.0F);
                  mc.field_1724.field_5982 = -90.0F;
                  mc.field_1724.method_36457(25.0F);
                  mc.field_1724.field_6004 = 25.0F;
                  cmd("setblock ~4 ~ ~1 minecraft:chest");
                  cmd("setblock ~4 ~ ~-1 minecraft:barrel");
                  cmd("setblock ~5 ~1 ~ minecraft:spawner");
                  cmd("summon pig ~6 ~ ~2 {NoAI:1b}");
                  cmd("summon cow ~6 ~ ~-3 {NoAI:1b}");
                  Settings.mobEspList = "minecraft:pig#FF8FB1;minecraft:cow#4ADE80";
                  Modules.BLOCK_ESP.setEnabled(true);
                  Modules.MOB_ESP.setEnabled(true);
                  Modules.FULLBRIGHT.toggle();
                  AnchurClient.LOGGER
                     .info(
                        "LIST TEST blocks={} mobs={} chestIcon={} pigIcon={}",
                        new Object[]{
                           Lists.entries(Setting.ListKind.BLOCKS).size(),
                           Lists.entries(Setting.ListKind.MOBS).size(),
                           ItemIcons.forBlock(class_2246.field_10034),
                           ItemIcons.forEntity(class_1299.field_6093)
                        }
                     );
               },
               "z-01-hud-bar-esp"
            )
         );
         STEPS.add(new DevShots.Step(1.2F, () -> HudOverlay.TIME.link = null, "z-02-hud-split"));
         STEPS.add(new DevShots.Step(1.5F, () -> {
            HudOverlay.NAME.ax = 0.995F;
            HudOverlay.NAME.ay = 0.45F;
         }, "z-02a-bar-right"));
         STEPS.add(new DevShots.Step(0.3F, () -> {
            HudOverlay.NAME.ax = -1.0F;
            HudOverlay.NAME.ay = -1.0F;
         }, null));
         STEPS.add(new DevShots.Step(2.5F, () -> {
            Modules.FULLBRIGHT.setEnabled(false);
            cmd("tp @s 0.5 200 0.5 -90 20");
            cmd("fill -6 199 -6 8 199 6 minecraft:smooth_stone");
            cmd("fill -6 200 -6 8 204 6 minecraft:air");
            cmd("setblock 4 200 1 minecraft:chest");
            cmd("setblock 4 200 -1 minecraft:barrel");
            cmd("setblock 6 200 0 minecraft:spawner");
            cmd("summon cow 6 200 3 {NoAI:1b}");
         }, null));
         STEPS.add(new DevShots.Step(2.5F, () -> {
            mc.field_1724.method_36456(-90.0F);
            mc.field_1724.field_5982 = -90.0F;
            mc.field_1724.method_36457(20.0F);
            mc.field_1724.field_6004 = 20.0F;
            Settings.blockEspMode = 2;
            Settings.mobEspMode = 1;
            Settings.mobEspTracer = true;
            Modules.NAME_TAGS.setEnabled(true);
            Settings.nameTagsSelf = true;
            Settings.nameTagsDropped = true;
            Settings.nameTagsSpawners = true;
            Settings.nameTagsDistance = true;
            cmd("item replace entity @s weapon.offhand with totem_of_undying");
            cmd("summon item 3 200.5 -3 {Item:{id:\"minecraft:diamond\",count:3}}");
            mc.field_1690.method_31043(class_5498.field_26665);
         }, "z-02b-esp-fade-tags"));
         STEPS.add(new DevShots.Step(1.5F, () -> {
            Settings.blockEspMode = 1;
            Settings.mobEspMode = 2;
            AnchurClient.LOGGER.info("TAG TEST camera={} tags={}", mc.field_1690.method_31044(), WorldOverlay.lastTagCount);
         }, "z-02c-esp-filled-shape"));
         STEPS.add(new DevShots.Step(1.2F, () -> {
            Settings.mobEspMode = 3;
            Settings.blockEspMode = 3;
         }, "z-02c2-fade-shape"));
         STEPS.add(new DevShots.Step(1.2F, () -> Settings.mobEspMode = 4, "z-02c3-glow-shape"));
         STEPS.add(new DevShots.Step(1.2F, () -> Settings.mobEspMode = 5, "z-02c4-outline"));
         STEPS.add(new DevShots.Step(1.2F, () -> {
            mc.method_1507(new class_490(mc.field_1724));
            AnchurClient.LOGGER.info("INV TEST screen={}", mc.field_1755 == null ? "none" : mc.field_1755.getClass().getSimpleName());
         }, "z-02d-hud-in-inventory"));
         STEPS.add(new DevShots.Step(0.4F, () -> {
            AnchurClient.LOGGER.info("INV TEST after shot screen={}", mc.field_1755 == null ? "none" : mc.field_1755.getClass().getSimpleName());
            shut(mc);
            mc.field_1690.method_31043(class_5498.field_26664);
            Modules.NAME_TAGS.setEnabled(false);
            Settings.nameTagsSelf = false;
            Settings.nameTagsDropped = false;
            Settings.nameTagsSpawners = false;
            Settings.nameTagsDistance = false;
            Settings.blockEspMode = 2;
            Settings.mobEspMode = 0;
            Settings.mobEspTracer = false;
         }, null));
         STEPS.add(
            new DevShots.Step(
               1.5F,
               () -> {
                  cmd("fill 16 190 0 31 194 15 minecraft:air");

                  for (int i = 0; i < 4; i++) {
                     int x = 18 + i * 3;
                     cmd("setblock " + x + " 190 6 minecraft:budding_amethyst");
                     cmd("setblock " + x + " 191 6 minecraft:amethyst_cluster");
                     cmd("setblock " + x + " 190 7 minecraft:amethyst_cluster[facing=south]");
                  }

                  Settings.susChunkPlateY = 198;
                  Modules.SUS_CHUNK_FINDER.setEnabled(true);
                  AnchurClient.LOGGER
                     .info(
                        "BIND TEST mouse4={} mmb={} key={}",
                        new Object[]{ClickGui.keyName(Binds.mouse(3)), ClickGui.keyName(Binds.mouse(2)), ClickGui.keyName(283)}
                     );
                  Sounds.toggle(true);
               },
               null
            )
         );
         STEPS.add(new DevShots.Step(2.5F, () -> {
            mc.field_1724.method_36456(-90.0F);
            mc.field_1724.field_5982 = -90.0F;
            mc.field_1724.method_36457(25.0F);
            mc.field_1724.field_6004 = 25.0F;
            int[] n = new int[]{0};
            n[0] = ChunkMarkerRenderer.chunkAreas().size();
            AnchurClient.LOGGER.info("SUS TEST found={}", n[0]);
         }, "z-02e-sus-chunk-plate"));
         STEPS.add(new DevShots.Step(0.3F, () -> {
            Modules.SUS_CHUNK_FINDER.setEnabled(false);
            Settings.susChunkPlateY = 63;
            cmd("fill 16 190 0 31 194 15 minecraft:air");
         }, null));
         STEPS.add(new DevShots.Step(2.2F, () -> {
            shut(mc);
            Settings.guiAnimation = 2;
            Settings.menuBlur = true;
            Settings.menuBlurStrength = 3.0F;
            mc.method_1507(new AnchurScreen());
            ClickGui.devExpand(Modules.MOB_ESP);
            ClickGui.devList(Modules.MOB_ESP, "Mobs", "pig");
         }, "z-03-gui-mob-list"));
         STEPS.add(new DevShots.Step(1.2F, () -> ClickGui.devList(Modules.BLOCK_ESP, "Blocks", null), "z-04-gui-block-list"));
         STEPS.add(new DevShots.Step(0.5F, () -> {
            ClickGui.devList(null, null, null);
            ClickGui.devExpand(Modules.MOB_ESP);
            ClickGui.devExpand(Modules.CHAT_MACROS);
         }, null));
         STEPS.add(new DevShots.Step(1.2F, () -> {}, "z-05-gui-macros"));
         STEPS.add(new DevShots.Step(0.6F, () -> {
            ClickGui.devExpand(Modules.CHAT_MACROS);
            ClickGui.requestClose();
            Settings.guiAnimation = 0;
            Settings.menuBlur = false;
            Modules.SPOTIFY.setEnabled(true);
            Settings.spotifyStyle = 1;
            Settings.hudPillShape = 2;
         }, null));
         STEPS.add(new DevShots.Step(2.0F, () -> shut(mc), "z-06-spotify-square"));
         STEPS.add(new DevShots.Step(0.3F, () -> {
            Settings.hudPillShape = 0;
            Settings.hudIcons = false;
            Settings.moduleListStyle = 0;
            Modules.BLOCK_ESP.setEnabled(false);
            Modules.MOB_ESP.setEnabled(false);
            Modules.KEYBINDS.setEnabled(false);
            Modules.FULLBRIGHT.setEnabled(false);
            Modules.CHAT_MACROS.setEnabled(false);
            Modules.FREELOOK.key = -1;
            Modules.FREECAM.key = -1;
            HudOverlay.resetLayout();
         }, null));
         STEPS.add(new DevShots.Step(1.5F, () -> {
            Settings.hudFps = false;
            Modules.SPRINT.setEnabled(false);
            Modules.SWING.setEnabled(false);
            Modules.SPOTIFY.setEnabled(false);
            AnchurClient.LOGGER.info("DEVSHOTS DONE");
         }, "zz-done"));
      }
   }

   private static void save(File f) {
      try {
         int[] fw = new int[1];
         int[] fh = new int[1];
         GLFW.glfwGetFramebufferSize(class_310.method_1551().method_22683().method_4490(), fw, fh);
         int w = fw[0];
         int h = fh[0];
         ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
         GL11.glPixelStorei(3333, 1);
         GL11.glReadBuffer(1029);
         GL11.glReadPixels(0, 0, w, h, 6408, 5121, buf);
         BufferedImage img = new BufferedImage(w, h, 1);

         for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
               int i = ((h - 1 - y) * w + x) * 4;
               img.setRGB(x, y, (buf.get(i) & 255) << 16 | (buf.get(i + 1) & 255) << 8 | buf.get(i + 2) & 255);
            }
         }

         f.getParentFile().mkdirs();
         ImageIO.write(img, "png", f);
         AnchurClient.LOGGER.info("Saved dev screenshot {}", f);
      } catch (Exception var10) {
         AnchurClient.LOGGER.warn("dev screenshot failed", var10);
      }
   }

   private DevShots() {
   }

   private record Step(float delay, Runnable action, String shot) {
   }
}
