package dev.anchur.client.module;

import dev.anchur.client.chunkfinder.finder.ChunkFinderManager;
import dev.anchur.client.combat.Combat;
import dev.anchur.client.config.Settings;
import dev.anchur.client.hud.HudOverlay;
import dev.anchur.client.render.AspectRatio;
import dev.anchur.client.render.CustomSky;
import dev.anchur.client.render.ItemGlow;
import dev.anchur.client.render.JumpEffects;
import dev.anchur.client.render.SwingAnimation;
import dev.anchur.client.render.ViewModel;
import dev.anchur.client.render.WorldOverlay;
import dev.anchur.client.render.knife.Knife;
import dev.anchur.client.ui.ClickGui;
import dev.anchur.client.ui.Fonts;
import dev.anchur.client.ui.Theme;
import java.util.ArrayList;
import java.util.List;

public final class Modules {
   public static final List<Module> ALL = new ArrayList<>();
   public static final Module AUTO_INV_TOTEM = add(
      new Module(
            "autoinvtotem", "Auto Inv Totem", "After a totem pops, swaps one from your inventory into your offhand", Module.Category.COMBAT, "\ue0f2", false
         )
         .item("item/totem_of_undying")
         .with(Setting.number("Delay", 0.0F, 10.0F, 1.0F, "t", () -> Settings.autoInvTotemDelay, v -> Settings.autoInvTotemDelay = (int)((float)v)))
   );
   public static final Module HOVER_TOTEM = add(
      new Module("hovertotem", "Hover Totem", "Hover a totem in your inventory to equip it to your offhand", Module.Category.COMBAT, "\ue1d7", false)
         .item("item/armor_stand")
         .with(Setting.number("Delay", 0.0F, 10.0F, 1.0F, "t", () -> Settings.hoverTotemDelay, v -> Settings.hoverTotemDelay = (int)((float)v)))
   );
   public static final Module AUTO_CRYSTAL = add(
      new Module(
            "autocrystal",
            "Auto Crystal",
            "Hold use on obsidian or bedrock to place and break crystals exactly where you aim, with normal clicks only",
            Module.Category.COMBAT,
            "\ue242",
            false
         )
         .item("item/end_crystal")
         .with(
            Setting.number("Range", 2.0F, 5.0F, 0.1F, "", () -> Settings.autoCrystalRange, v -> Settings.autoCrystalRange = (float)v),
            Setting.number("Place delay", 0.0F, 10.0F, 1.0F, "t", () -> Settings.autoCrystalPlaceDelay, v -> Settings.autoCrystalPlaceDelay = (int)((float)v)),
            Setting.number("Break delay", 0.0F, 10.0F, 1.0F, "t", () -> Settings.autoCrystalBreakDelay, v -> Settings.autoCrystalBreakDelay = (int)((float)v)),
            Setting.bool("Auto switch", () -> Settings.autoCrystalAutoSwitch, v -> Settings.autoCrystalAutoSwitch = v)
         )
   );
   public static final Module CRYSTAL_OPTIMIZER = add(
      new Module(
            "crystaloptimizer",
            "Crystal Optimizer",
            "Crystals you hit disappear at once instead of after your ping, so you can place the next one straight away",
            Module.Category.COMBAT,
            "\ue242",
            true
         )
         .item("item/end_crystal")
         .with(
            Setting.bool("Instant break", () -> Settings.crystalOptInstant, v -> Settings.crystalOptInstant = v),
            Setting.bool("Fast place", () -> Settings.crystalOptFastPlace, v -> Settings.crystalOptFastPlace = v),
            Setting.number("Place delay", 1.0F, 4.0F, 1.0F, "t", () -> Settings.crystalOptPlaceDelay, v -> Settings.crystalOptPlaceDelay = Math.round((float)v))
               .visibleWhen(() -> Settings.crystalOptFastPlace),
            Setting.bool("No miss delay", () -> Settings.crystalOptNoMiss, v -> Settings.crystalOptNoMiss = v)
         )
   );
   public static final Module ANCHOR_MACRO = add(
      new Module("anchormacro", "Anchor Macro", "Hold use on a respawn anchor to charge and activate it", Module.Category.COMBAT, "\ue0d2", false)
         .item("block/respawn_anchor_side0")
         .with(
            Setting.number("Charges", 1.0F, 4.0F, 1.0F, "", () -> Settings.anchorMacroCharges, v -> Settings.anchorMacroCharges = (int)((float)v)),
            Setting.number("Delay", 0.0F, 10.0F, 1.0F, "t", () -> Settings.anchorMacroDelay, v -> Settings.anchorMacroDelay = (int)((float)v)),
            Setting.bool("Switch back", () -> Settings.anchorMacroSwitchBack, v -> Settings.anchorMacroSwitchBack = v)
         )
   );
   public static final Module SAFE_ANCHOR = add(
      new Module(
            "safeanchor",
            "Safe Anchor",
            "Like Anchor Macro but places a glowstone cover between the anchor and you first",
            Module.Category.COMBAT,
            "\ue158",
            false
         )
         .item("block/glowstone")
         .with(
            Setting.number("Charges", 1.0F, 4.0F, 1.0F, "", () -> Settings.safeAnchorCharges, v -> Settings.safeAnchorCharges = (int)((float)v)),
            Setting.number("Delay", 0.0F, 10.0F, 1.0F, "t", () -> Settings.safeAnchorDelay, v -> Settings.safeAnchorDelay = (int)((float)v))
         )
   );
   public static final Module FAKE_STATS = add(
      new Module("fakestats", "Fake Stats", "Changes the numbers on your own scoreboard (only on your screen)", Module.Category.DONUT, "\ue176", false)
         .item("item/emerald")
         .with(
            Setting.text("Money", () -> Settings.fakeMoney, v -> Settings.fakeMoney = v),
            Setting.text("Shards", () -> Settings.fakeShards, v -> Settings.fakeShards = v),
            Setting.text("Kills", () -> Settings.fakeKills, v -> Settings.fakeKills = v),
            Setting.text("Deaths", () -> Settings.fakeDeaths, v -> Settings.fakeDeaths = v),
            Setting.text("Playtime", () -> Settings.fakePlaytime, v -> Settings.fakePlaytime = v)
         )
   );
   public static final Module AUTO_TPA = add(
      new Module("autotpa", "Auto TPA", "Repeats /tpa or /tpahere until the player arrives beside you", Module.Category.DONUT, "\ue049", false)
         .item("item/ender_pearl")
         .with(
            Setting.text("Player", () -> Settings.autoTpaTarget, v -> Settings.autoTpaTarget = v),
            Setting.mode("Command", new String[]{"/tpa", "/tpahere"}, () -> Settings.autoTpaMode, v -> Settings.autoTpaMode = v),
            Setting.number("Delay", 1.0F, 30.0F, 1.0F, "s", () -> Settings.autoTpaDelay, v -> Settings.autoTpaDelay = (int)((float)v))
         )
   );
   public static final Module CHUNK_FINDER = add(
      new Module(
            "chunkfinder",
            "Chunk Finder",
            "Marks chunks with an underground base: player blocks, dug out rooms, and lamps and containers the server is hiding",
            Module.Category.DONUT,
            "\ue061",
            false
         )
         .item("block/barrel_side")
         .with(
            Setting.number("Proof needed", 4.0F, 40.0F, 1.0F, "", () -> Settings.underProof, v -> Settings.underProof = Math.round((float)v)),
            Setting.number("Below Y", -48.0F, 64.0F, 1.0F, "", () -> Settings.underBelowY, v -> Settings.underBelowY = Math.round((float)v)),
            Setting.bool("Player blocks", () -> Settings.underBlocks, v -> Settings.underBlocks = v),
            Setting.bool("Dug out rooms", () -> Settings.underRooms, v -> Settings.underRooms = v),
            Setting.bool("Hidden lamps", () -> Settings.underLight, v -> Settings.underLight = v),
            Setting.bool("Hidden containers", () -> Settings.underContainers, v -> Settings.underContainers = v),
            Setting.bool("Show rooms", () -> Settings.underShowRooms, v -> Settings.underShowRooms = v),
            Setting.number("Roundness", 0.0F, 8.0F, 0.5F, "blocks", () -> Settings.chunkRoundness, v -> Settings.chunkRoundness = (float)v),
            chunkEdge(),
            Setting.color("Colour", () -> Settings.chunkFinderColor, v -> Settings.chunkFinderColor = v),
            Setting.number("Y level", -64.0F, 320.0F, 1.0F, "", () -> Settings.chunkFinderPlateY, v -> Settings.chunkFinderPlateY = (int)((float)v)),
            Setting.number("Opacity", 0.05F, 1.0F, 0.05F, "", () -> Settings.chunkFinderOpacity, v -> Settings.chunkFinderOpacity = (float)v),
            Setting.bool("Grid", () -> Settings.chunkFinderGrid, v -> Settings.chunkFinderGrid = v),
            Setting.bool("Tracer", () -> Settings.chunkFinderTracer, v -> Settings.chunkFinderTracer = v),
            Setting.bool("Notify", () -> Settings.underNotify, v -> Settings.underNotify = v)
         )
   );
   public static final Module CHUNK_SCANNER = add(
      new Module(
            "chunkscanner",
            "Chunk Finder V2",
            "Finds patched shafts dug through ore blobs (Chunk Finder V2): straight runs of cobblestone, dirt or netherrack with ore on their sides",
            Module.Category.DONUT,
            "\ue536",
            false
         )
         .item("block/iron_ore")
         .with(
            Setting.number("Min length", 2.0F, 8.0F, 1.0F, "blocks", () -> Settings.scannerMinLength, v -> Settings.scannerMinLength = (int)((float)v)),
            Setting.number("Below Y", -56.0F, 64.0F, 1.0F, "", () -> Settings.scannerBelowY, v -> Settings.scannerBelowY = (int)Math.round(v)),
            Setting.bool("Open shafts too", () -> Settings.scannerOpenShafts, v -> Settings.scannerOpenShafts = v),
            Setting.bool("Show shafts", () -> Settings.scannerShowShafts, v -> Settings.scannerShowShafts = v),
            Setting.number("Roundness", 0.0F, 8.0F, 0.5F, "blocks", () -> Settings.chunkRoundness, v -> Settings.chunkRoundness = (float)v),
            chunkEdge(),
            Setting.color("Colour", () -> Settings.scannerColor, v -> Settings.scannerColor = v),
            Setting.number("Y level", -64.0F, 320.0F, 1.0F, "", () -> Settings.scannerPlateY, v -> Settings.scannerPlateY = (int)((float)v)),
            Setting.number("Opacity", 0.05F, 1.0F, 0.05F, "", () -> Settings.scannerOpacity, v -> Settings.scannerOpacity = (float)v),
            Setting.bool("Tracer", () -> Settings.scannerTracer, v -> Settings.scannerTracer = v),
            Setting.bool("Notify", () -> Settings.scannerNotify, v -> Settings.scannerNotify = v)
         )
   );
   public static final Module TUNNEL_BASE_FINDER = add(
      new Module(
            "tunnelbasefinder",
            "Tunnel Base Finder",
            "Digs a tunnel in the way you're facing, avoids lava and caves, and stops when it finds a base",
            Module.Category.DONUT,
            "\ue049",
            false
         )
         .item("item/diamond_pickaxe")
         .with(
            Setting.number("Max distance", 0.0F, 5000.0F, 50.0F, "blocks", () -> Settings.tunnelMaxDistance, v -> Settings.tunnelMaxDistance = (int)((float)v)),
            Setting.number("Base radius", 0.0F, 6.0F, 1.0F, "chunks", () -> Settings.tunnelBaseRadius, v -> Settings.tunnelBaseRadius = (int)((float)v)),
            Setting.number("Look ahead", 1.0F, 5.0F, 1.0F, "blocks", () -> Settings.tunnelLookahead, v -> Settings.tunnelLookahead = (int)((float)v)),
            Setting.bool("Stop at caves", () -> Settings.tunnelStopCaves, v -> Settings.tunnelStopCaves = v),
            Setting.bool("Auto tool", () -> Settings.tunnelAutoTool, v -> Settings.tunnelAutoTool = v),
            Setting.bool("Use other finders", () -> Settings.tunnelUseFinders, v -> Settings.tunnelUseFinders = v)
         )
   );
   public static final Module LIGHT_FINDER = add(
      new Module("lightfinder", "Light Finder", "Shows underground block light levels above the local sky light", Module.Category.DONUT, "\ue178", false)
         .item("block/torch")
         .with(
            Setting.number("Max Y", -64.0F, 16.0F, 1.0F, "", () -> Settings.lightFinderTopY, v -> Settings.lightFinderTopY = (int)Math.round(v)),
            Setting.number(
               "Chunk Radius", 1.0F, 12.0F, 1.0F, "", () -> Settings.lightFinderChunkRadius, v -> Settings.lightFinderChunkRadius = (int)Math.round(v)
            ),
            Setting.number("Alpha", 0.0F, 255.0F, 1.0F, "", () -> Settings.lightFinderAlpha, v -> Settings.lightFinderAlpha = (float)v),
            Setting.bool("Custom Color", () -> Settings.lightFinderCustomColor, v -> Settings.lightFinderCustomColor = v),
            Setting.color("Color", () -> Settings.lightFinderColor, v -> Settings.lightFinderColor = v).visibleWhen(() -> Settings.lightFinderCustomColor)
         )
   );
   public static final Module SUS_CHUNK_FINDER = add(
      new Module(
            "suschunkfinder",
            "Sus Chunk Finder",
            "Marks areas where things grew for a long time (amethyst, kelp, vines, bamboo, honey) or deepslate was placed sideways",
            Module.Category.DONUT,
            "\ue412",
            false
         )
         .item("block/amethyst_cluster")
         .with(
            ChunkFinderManager.setting(ChunkFinderManager.SUS, "amethyst", "Amethyst"),
            ChunkFinderManager.setting(ChunkFinderManager.SUS, "amethyst-sensitivity", "Amethyst level"),
            ChunkFinderManager.setting(ChunkFinderManager.SUS, "kelp", "Kelp"),
            ChunkFinderManager.setting(ChunkFinderManager.SUS, "kelp-sensitivity", "Kelp level"),
            ChunkFinderManager.setting(ChunkFinderManager.SUS, "cave-vines", "Cave vines"),
            ChunkFinderManager.setting(ChunkFinderManager.SUS, "cave-vines-sensitivity", "Cave vine level"),
            ChunkFinderManager.setting(ChunkFinderManager.SUS, "vines", "Vines"),
            ChunkFinderManager.setting(ChunkFinderManager.SUS, "vines-sensitivity", "Vine level"),
            ChunkFinderManager.setting(ChunkFinderManager.SUS, "bamboo", "Bamboo"),
            ChunkFinderManager.setting(ChunkFinderManager.SUS, "bamboo-sensitivity", "Bamboo level"),
            ChunkFinderManager.setting(ChunkFinderManager.SUS, "bee-nest", "Bee nests"),
            ChunkFinderManager.setting(ChunkFinderManager.SUS, "bee-nest-sensitivity", "Bee nest level"),
            ChunkFinderManager.setting(ChunkFinderManager.SUS, "rotated-deepslate", "Sideways deepslate"),
            ChunkFinderManager.setting(ChunkFinderManager.SUS, "rotated-deepslate-sensitivity", "Deepslate level"),
            Setting.number("Roundness", 0.0F, 8.0F, 0.5F, "blocks", () -> Settings.chunkRoundness, v -> Settings.chunkRoundness = (float)v),
            chunkEdge(),
            Setting.color("Colour", () -> Settings.susChunkColor, v -> Settings.susChunkColor = v),
            Setting.number("Y level", -64.0F, 320.0F, 1.0F, "", () -> Settings.susChunkPlateY, v -> Settings.susChunkPlateY = (int)((float)v)),
            Setting.number("Opacity", 0.05F, 1.0F, 0.05F, "", () -> Settings.susChunkOpacity, v -> Settings.susChunkOpacity = (float)v),
            Setting.bool("Grid", () -> Settings.susChunkGrid, v -> Settings.susChunkGrid = v),
            Setting.bool("Tracer", () -> Settings.susChunkTracer, v -> Settings.susChunkTracer = v),
            Setting.bool("Seed geodes", () -> Settings.susChunkSeedGeodes, v -> Settings.susChunkSeedGeodes = v),
            Setting.text("World seed", () -> Settings.lightFinderCaveSeed, v -> Settings.lightFinderCaveSeed = v)
               .visibleWhen(() -> Settings.susChunkSeedGeodes),
            Setting.bool("Chat alert", () -> Settings.susChunkNotify, v -> Settings.susChunkNotify = v)
         )
   );
   public static final Module SUS_CHUNK_V2 = add(
      new Module(
            "suschunkv2",
            "Sus Chunk V2",
            "Sus Chunk Finder with the pointless flags removed: only marks geodes that really grew, and growth that stands out from the area around it",
            Module.Category.DONUT,
            "\ue412",
            true
         )
         .item("block/amethyst_cluster")
         .with(
            sus2("amethyst", "Amethyst"),
            sus2("amethyst-sensitivity", "Amethyst level"),
            sus2("kelp", "Kelp"),
            sus2("kelp-sensitivity", "Kelp level"),
            sus2("cave-vines", "Cave vines"),
            sus2("cave-vines-sensitivity", "Cave vine level"),
            sus2("vines", "Vines"),
            sus2("vines-sensitivity", "Vine level"),
            sus2("bamboo", "Bamboo"),
            sus2("bamboo-sensitivity", "Bamboo level"),
            sus2("bee-nest", "Bee nests"),
            sus2("bee-nest-sensitivity", "Bee nest level"),
            sus2("rotated-deepslate", "Sideways deepslate"),
            sus2("rotated-deepslate-sensitivity", "Deepslate level"),
            Setting.number("Roundness", 0.0F, 8.0F, 0.5F, "blocks", () -> Settings.chunkRoundness, v -> Settings.chunkRoundness = (float)v),
            chunkEdge(),
            Setting.color("Colour", () -> Settings.sus2Color, v -> Settings.sus2Color = v),
            Setting.number("Y level", -64.0F, 320.0F, 1.0F, "", () -> Settings.sus2PlateY, v -> Settings.sus2PlateY = Math.round((float)v)),
            Setting.number("Opacity", 0.05F, 1.0F, 0.05F, "", () -> Settings.sus2Opacity, v -> Settings.sus2Opacity = (float)v),
            Setting.bool("Grid", () -> Settings.sus2Grid, v -> Settings.sus2Grid = v),
            Setting.bool("Tracer", () -> Settings.sus2Tracer, v -> Settings.sus2Tracer = v),
            Setting.text("World seed", () -> Settings.lightFinderCaveSeed, v -> Settings.lightFinderCaveSeed = v),
            Setting.bool("Notify", () -> Settings.sus2Notify, v -> Settings.sus2Notify = v)
         )
   );
   public static final Module FULLBRIGHT = add(
      new Module("fullbright", "Full Bright", "See everything at full brightness, in any light", Module.Category.VISUALS, "\ue178", false).item("block/torch")
   );
   public static final Module POTATO = add(
      new Module(
            "potatomode",
            "Potato Mode",
            "Every block one flat colour (two for grass, ores...), see-through water, no grass / ferns / flowers / kelp",
            Module.Category.VISUALS,
            "\ue1dd",
            false
         )
         .item("item/potato")
         .with(
            Setting.bool("Flat colours", () -> Settings.potatoFlat, v -> Settings.potatoFlat = v),
            Setting.bool("Two-tone blocks", () -> Settings.potatoTwoTone, v -> Settings.potatoTwoTone = v),
            Setting.bool("Hide plants", () -> Settings.potatoHidePlants, v -> Settings.potatoHidePlants = v),
            Setting.number("Water opacity", 0.0F, 1.0F, 0.05F, "", () -> Settings.potatoWater, v -> Settings.potatoWater = (float)v),
            Setting.bool("Remove fog", () -> Settings.potatoNoFog, v -> Settings.potatoNoFog = v)
         )
   );
   public static final Module CUSTOM_SKY = add(
      new Module("customsky", "Custom Sky", "Animated skies (only on your screen); far terrain fades into it", Module.Category.VISUALS, "\ue216", false)
         .item("item/light_blue_dye")
         .with(
            Setting.mode("Sky", CustomSky.STYLES, () -> Settings.skyStyle, v -> Settings.skyStyle = v),
            Setting.mode("Colours", CustomSky.COLOURS, () -> Settings.skyColorMode, v -> Settings.skyColorMode = v),
            Setting.color("Colour", () -> Settings.skyColor, v -> {
               Settings.skyColor = v;
               Settings.skyColorMode = 2;
            }),
            Setting.number("Opacity", 0.05F, 1.0F, 0.05F, "", () -> Settings.skyOpacity, v -> Settings.skyOpacity = (float)v),
            Setting.number("Brightness", 0.1F, 2.0F, 0.05F, "", () -> Settings.skyBrightness, v -> Settings.skyBrightness = (float)v),
            Setting.number("Speed", 0.0F, 4.0F, 0.1F, "x", () -> Settings.skySpeed, v -> Settings.skySpeed = (float)v),
            Setting.number("Stars", 0.0F, 3.0F, 0.1F, "", () -> Settings.skyStars, v -> Settings.skyStars = (float)v),
            Setting.number("Detail", 3.0F, 8.0F, 1.0F, "", () -> Settings.skyQuality, v -> Settings.skyQuality = (int)((float)v)),
            Setting.bool("Shooting stars", () -> Settings.skyShootingStars, v -> Settings.skyShootingStars = v),
            Setting.bool("Comets", () -> Settings.skyComets, v -> Settings.skyComets = v),
            Setting.bool("Spaceships", () -> Settings.skyShips, v -> Settings.skyShips = v),
            Setting.bool("Satellites", () -> Settings.skySatellites, v -> Settings.skySatellites = v),
            Setting.number("Horizon blend", 0.0F, 1.0F, 0.05F, "", () -> Settings.skyHorizonBlend, v -> Settings.skyHorizonBlend = (float)v),
            Setting.bool("Day / night", () -> Settings.skyDayNight, v -> Settings.skyDayNight = v),
            Setting.bool("Weather", () -> Settings.skyWeather, v -> Settings.skyWeather = v)
         )
   );
   public static final Module SWING = add(
      new Module("swingspeed", "Swing Speed", "Changes how fast your own arm swing animation plays (visual only)", Module.Category.VISUALS, "\ue1d7", false)
         .item("item/golden_sword")
         .with(Setting.number("Speed", 0.25F, 2.0F, 0.05F, "x", () -> Settings.swingSpeed, v -> Settings.swingSpeed = (float)v))
   );
   public static final Module SWING_ANIMATION = add(
      new Module(
            "swinganimation", "Swing Animation", "Custom first-person swing animations, faster or slower than normal", Module.Category.VISUALS, "\ue1d7", false
         )
         .item("item/diamond_sword")
         .with(
            Setting.mode("Animation", SwingAnimation.MODES, () -> Settings.swingAnimMode, v -> Settings.swingAnimMode = v),
            Setting.number("Speed", 25.0F, 300.0F, 5.0F, "%", () -> Settings.swingAnimSpeed, v -> Settings.swingAnimSpeed = (float)v),
            Setting.number("Strength", 25.0F, 200.0F, 5.0F, "%", () -> Settings.swingAnimStrength, v -> Settings.swingAnimStrength = (float)v)
               .visibleWhen(() -> Settings.swingAnimMode != 0)
         )
   );
   public static final Module NAME_TAGS = add(
      new Module(
            "nametags",
            "Name Tags",
            "Player tags with health and armour that turn into a card with their skin and a health bar up close",
            Module.Category.VISUALS,
            "\ue17f",
            false
         )
         .item("item/name_tag")
         .with(
            Setting.bool("Health", () -> Settings.nameTagsHealth, v -> Settings.nameTagsHealth = v),
            Setting.bool("Ping", () -> Settings.nameTagsPing, v -> Settings.nameTagsPing = v),
            Setting.bool("Armour + items", () -> Settings.nameTagsItems, v -> Settings.nameTagsItems = v),
            Setting.bool("Distance", () -> Settings.nameTagsDistance, v -> Settings.nameTagsDistance = v),
            Setting.bool("Close card", () -> Settings.nameTagsCloseCard, v -> Settings.nameTagsCloseCard = v),
            Setting.number("Card distance", 2.0F, 16.0F, 0.5F, "m", () -> Settings.nameTagsCardDistance, v -> Settings.nameTagsCardDistance = (float)v)
               .visibleWhen(() -> Settings.nameTagsCloseCard),
            Setting.bool("Through walls", () -> Settings.nameTagsThroughWalls, v -> Settings.nameTagsThroughWalls = v),
            Setting.bool("Show self", () -> Settings.nameTagsSelf, v -> Settings.nameTagsSelf = v),
            Setting.bool("Dropped items", () -> Settings.nameTagsDropped, v -> Settings.nameTagsDropped = v),
            Setting.bool("Spawners", () -> Settings.nameTagsSpawners, v -> Settings.nameTagsSpawners = v),
            Setting.number("Size", 0.5F, 2.0F, 0.05F, "x", () -> Settings.nameTagsScale, v -> Settings.nameTagsScale = (float)v),
            Setting.number("Range", 16.0F, 256.0F, 8.0F, "blocks", () -> Settings.nameTagsRange, v -> Settings.nameTagsRange = (int)((float)v)).infinite()
         )
   );
   public static final Module ITEM_GLOW = add(
      new Module(
            "itemglow",
            "Item Glow",
            "Dropped and held items glow in their rarity colour, a rainbow or your own colour (seen through walls)",
            Module.Category.VISUALS,
            "\ue412",
            false
         )
         .item("item/glow_ink_sac")
         .with(
            Setting.mode("Style", ItemGlow.STYLES, () -> Settings.itemGlowStyle, v -> Settings.itemGlowStyle = v),
            Setting.mode("Colours", ItemGlow.COLOURS, () -> Settings.itemGlowColorMode, v -> Settings.itemGlowColorMode = v),
            Setting.color("Colour", () -> Settings.itemGlowColor, v -> Settings.itemGlowColor = v),
            Setting.number("Rainbow speed", 0.1F, 4.0F, 0.1F, "x", () -> Settings.itemGlowRainbowSpeed, v -> Settings.itemGlowRainbowSpeed = (float)v),
            Setting.mode("Items", ItemGlow.FILTERS, () -> Settings.itemGlowFilter, v -> Settings.itemGlowFilter = v),
            Setting.mode("Held items", ItemGlow.HELD, () -> Settings.itemGlowHeld, v -> Settings.itemGlowHeld = v),
            Setting.number("Range", 16.0F, 256.0F, 8.0F, "blocks", () -> Settings.itemGlowRange, v -> Settings.itemGlowRange = (int)((float)v)).infinite()
         )
   );
   public static final Module ANTI_TRAP = add(
      new Module(
            "antitrap",
            "Anti Trap",
            "Hides chest minecarts and armour stands so they don't block your crosshair targeting",
            Module.Category.DONUT,
            "\ue051",
            false
         )
         .item("item/chest_minecart")
   );
   public static final Module ACTIVITY_ESP = add(
      new Module(
            "activityesp",
            "Activity ESP",
            "Highlights redstone that is on right now: powered wire, repeaters, comparators, observers, levers, buttons, plates, rails, lit lamps, extended pistons and triggered dispensers in farms",
            Module.Category.DONUT,
            "\ue1b4",
            false
         )
         .item("item/redstone")
         .with(
            Setting.color("Colour", () -> Settings.activityColor, v -> Settings.activityColor = v),
            Setting.mode("Style", WorldOverlay.BLOCK_STYLES, () -> Settings.activityEspMode, v -> Settings.activityEspMode = v),
            Setting.number("Alpha", 0.0F, 255.0F, 1.0F, "", () -> Settings.activityAlpha, v -> Settings.activityAlpha = (float)v),
            Setting.number("Line width", 0.5F, 4.0F, 0.5F, "", () -> Settings.activityLine, v -> Settings.activityLine = (float)v),
            Setting.bool("Tracers", () -> Settings.activityTracer, v -> Settings.activityTracer = v),
            Setting.number("Linger", 0.0F, 10.0F, 0.5F, "s", () -> Settings.activityLinger, v -> Settings.activityLinger = (float)v),
            Setting.bool("Lit furnaces", () -> Settings.activityFurnaces, v -> Settings.activityFurnaces = v),
            Setting.bool("Ignore trial chambers", () -> Settings.activityIgnoreTrial, v -> Settings.activityIgnoreTrial = v),
            Setting.bool("Recent only", () -> Settings.activityRecentOnly, v -> Settings.activityRecentOnly = v),
            Setting.number("Recent time", 5.0F, 120.0F, 5.0F, "s", () -> Settings.activityRecent, v -> Settings.activityRecent = (float)v)
               .visibleWhen(() -> Settings.activityRecentOnly),
            Setting.number("Range", 16.0F, 128.0F, 8.0F, "blocks", () -> Settings.activityRange, v -> Settings.activityRange = (int)((float)v)).infinite()
         )
   );
   public static final Module VIEW_MODEL = add(
      new Module(
            "viewmodel",
            "View Model",
            "Move, rotate and resize your hand and held items. Free move: open chat and drag the hand (right drag rotates, middle drag rolls, scroll resizes, Ctrl + scroll moves it nearer or further)",
            Module.Category.VISUALS,
            "\ue1d7",
            false
         )
         .with(
            Setting.bool("Free move", () -> Settings.vmFreeMove, v -> Settings.vmFreeMove = v),
            Setting.number("X", -1.0F, 1.0F, 0.01F, "", () -> Settings.vmX, v -> Settings.vmX = (float)v),
            Setting.number("Y", -1.0F, 1.0F, 0.01F, "", () -> Settings.vmY, v -> Settings.vmY = (float)v),
            Setting.number("Z", -1.0F, 1.0F, 0.01F, "", () -> Settings.vmZ, v -> Settings.vmZ = (float)v),
            Setting.number("Rotate X", -180.0F, 180.0F, 1.0F, "°", () -> Settings.vmRotX, v -> Settings.vmRotX = (float)v),
            Setting.number("Rotate Y", -180.0F, 180.0F, 1.0F, "°", () -> Settings.vmRotY, v -> Settings.vmRotY = (float)v),
            Setting.number("Rotate Z", -180.0F, 180.0F, 1.0F, "°", () -> Settings.vmRotZ, v -> Settings.vmRotZ = (float)v),
            Setting.number("Size", 0.2F, 2.5F, 0.05F, "x", () -> Settings.vmScale, v -> Settings.vmScale = (float)v),
            Setting.bool("Off hand too", () -> Settings.vmOffHand, v -> Settings.vmOffHand = v),
            Setting.action("Reset position", ViewModel::reset)
         )
   );
   public static final Module KNIFE = add(
      new Module(
            "knife",
            "Knife",
            "Turns your weapon into a knife with its own draw, slash and inspect animations (only on your screen)",
            Module.Category.VISUALS,
            "\ue2b3",
            false
         )
         .item("item/iron_sword")
         .with(
            Setting.mode("Knife", Knife.KNIVES, () -> Settings.knifeShape, v -> Settings.knifeShape = v),
            Setting.mode("Skin", Knife.SKINS, () -> Settings.knifeSkin, v -> Settings.knifeSkin = v),
            Setting.color("Blade colour", () -> Settings.knifeBlade, v -> Settings.knifeBlade = v)
               .visibleWhen(() -> Settings.knifeSkin == Knife.SKINS.length - 1),
            Setting.color("Tip colour", () -> Settings.knifeTip, v -> Settings.knifeTip = v).visibleWhen(() -> Settings.knifeSkin == Knife.SKINS.length - 1),
            Setting.color("Handle colour", () -> Settings.knifeHandle, v -> Settings.knifeHandle = v)
               .visibleWhen(() -> Settings.knifeSkin == Knife.SKINS.length - 1),
            Setting.number("Glow", 0.0F, 100.0F, 5.0F, "%", () -> Settings.knifeGlow, v -> Settings.knifeGlow = (float)v),
            Setting.mode("Glow colour", new String[]{"Skin", "Theme"}, () -> Settings.knifeGlowColor, v -> Settings.knifeGlowColor = v)
               .visibleWhen(() -> Settings.knifeGlow > 0.0F),
            Setting.mode("Replaces", Knife.REPLACES, () -> Settings.knifeReplaces, v -> Settings.knifeReplaces = v),
            Setting.key("Inspect key", () -> Settings.knifeInspectKey, v -> Settings.knifeInspectKey = v),
            Setting.number("Attack speed", 0.5F, 3.0F, 0.1F, "x", () -> Settings.knifeSpeed, v -> Settings.knifeSpeed = (float)v),
            Setting.number("Distance", -0.2F, 0.4F, 0.02F, "", () -> Settings.knifeDistance, v -> Settings.knifeDistance = (float)v),
            Setting.number("Sound volume", 0.0F, 100.0F, 5.0F, "%", () -> Settings.knifeVolume, v -> Settings.knifeVolume = (float)v),
            Setting.bool("Draw animation", () -> Settings.knifeDraw, v -> Settings.knifeDraw = v),
            Setting.bool("Third person", () -> Settings.knifeThirdPerson, v -> Settings.knifeThirdPerson = v)
         )
   );
   public static final Module JUMP_EFFECTS = add(
      new Module(
            "jumpeffects",
            "Jump Effects",
            "A glowing ring at your feet and a wave of light through the blocks around you when you jump or land",
            Module.Category.VISUALS,
            "\ue412",
            false
         )
         .item("item/rabbit_foot")
         .with(
            Setting.mode("Style", JumpEffects.STYLES, () -> Settings.jumpStyle, v -> Settings.jumpStyle = v),
            Setting.mode("When", JumpEffects.TRIGGERS, () -> Settings.jumpTrigger, v -> Settings.jumpTrigger = v),
            Setting.bool("Theme colour", () -> Settings.jumpTheme, v -> Settings.jumpTheme = v),
            Setting.color("Colour", () -> Settings.jumpColor, v -> {
               Settings.jumpColor = v;
               Settings.jumpTheme = false;
            }),
            Setting.number("Block radius", 2.0F, 14.0F, 1.0F, "blocks", () -> Settings.jumpRadius, v -> Settings.jumpRadius = (float)v)
               .visibleWhen(() -> Settings.jumpStyle != 1),
            Setting.number("Wave speed", 2.0F, 30.0F, 1.0F, "", () -> Settings.jumpSpeed, v -> Settings.jumpSpeed = (float)v)
               .visibleWhen(() -> Settings.jumpStyle != 1),
            Setting.number("Block brightness", 10.0F, 100.0F, 5.0F, "%", () -> Settings.jumpBrightness, v -> Settings.jumpBrightness = (float)v)
               .visibleWhen(() -> Settings.jumpStyle != 1),
            Setting.number("Ring size", 0.3F, 3.0F, 0.1F, "", () -> Settings.jumpSize, v -> Settings.jumpSize = (float)v)
               .visibleWhen(() -> Settings.jumpStyle != 2),
            Setting.number("Ring thickness", 1.0F, 8.0F, 0.5F, "", () -> Settings.jumpThickness, v -> Settings.jumpThickness = (float)v)
               .visibleWhen(() -> Settings.jumpStyle != 2),
            Setting.number("Ring time", 0.3F, 3.0F, 0.1F, "s", () -> Settings.jumpDuration, v -> Settings.jumpDuration = (float)v)
               .visibleWhen(() -> Settings.jumpStyle != 2)
         )
   );
   public static final Module ZOOM = add(
      new Module("zoom", "Zoom", "Zooms in while you hold the zoom key (C by default); scroll to zoom further", Module.Category.VISUALS, "\ue1b6", true)
         .item("item/spyglass")
         .with(
            Setting.key("Zoom key", () -> Settings.zoomKey, v -> Settings.zoomKey = v),
            Setting.bool("Hold", () -> Settings.zoomHold, v -> Settings.zoomHold = v),
            Setting.number("Zoom", 1.5F, 20.0F, 0.5F, "x", () -> Settings.zoomLevel, v -> Settings.zoomLevel = (float)v),
            Setting.bool("Smooth", () -> Settings.zoomSmooth, v -> Settings.zoomSmooth = v),
            Setting.bool("Scroll to zoom", () -> Settings.zoomScroll, v -> Settings.zoomScroll = v),
            Setting.bool("Slower mouse", () -> Settings.zoomSlowMouse, v -> Settings.zoomSlowMouse = v)
         )
   );
   public static final Module ASPECT_RATIO = add(
      new Module(
            "aspectratio", "Aspect Ratio", "Stretch the world like a stretched resolution (the HUD stays as it is)", Module.Category.VISUALS, "\ue112", false
         )
         .with(
            Setting.mode("Ratio", AspectRatio.RATIOS, () -> Settings.aspectRatioMode, v -> Settings.aspectRatioMode = v),
            Setting.number("Stretch", 0.5F, 3.0F, 0.01F, ":1", () -> Settings.aspectRatioCustom, v -> Settings.aspectRatioCustom = (float)v)
               .visibleWhen(() -> Settings.aspectRatioMode == 5),
            Setting.bool("Stretch hand", () -> Settings.aspectRatioHand, v -> Settings.aspectRatioHand = v)
         )
   );
   public static final Module FREELOOK = add(
      new Module(
            "freelook",
            "Freelook",
            "Look around in third person without turning your player (the camera goes through walls)",
            Module.Category.VISUALS,
            "\ue0ba",
            false
         )
         .item("item/ender_eye")
         .with(
            Setting.number("Sensitivity", 0.1F, 3.0F, 0.05F, "x", () -> Settings.freelookSensitivity, v -> Settings.freelookSensitivity = (float)v),
            Setting.bool("Smooth camera", () -> Settings.freelookSmooth, v -> Settings.freelookSmooth = v),
            Setting.bool("Smooth follow", () -> Settings.freelookFollow, v -> Settings.freelookFollow = v),
            Setting.bool("Scroll to zoom", () -> Settings.freelookZoom, v -> Settings.freelookZoom = v),
            Setting.number("Start distance", 1.0F, 50.0F, 0.5F, " blocks", () -> Settings.freelookStartDist, v -> Settings.freelookStartDist = (float)v)
               .visibleWhen(() -> Settings.freelookZoom),
            Setting.number("Max distance", 10.0F, 500.0F, 5.0F, " blocks", () -> Settings.freelookMaxDist, v -> Settings.freelookMaxDist = (float)v)
               .visibleWhen(() -> Settings.freelookZoom),
            Setting.number("Zoom speed", 0.25F, 5.0F, 0.25F, "x", () -> Settings.freelookZoomSpeed, v -> Settings.freelookZoomSpeed = (float)v)
               .visibleWhen(() -> Settings.freelookZoom),
            Setting.bool("Smooth zoom", () -> Settings.freelookSmoothZoom, v -> Settings.freelookSmoothZoom = v).visibleWhen(() -> Settings.freelookZoom)
         )
   );
   public static final Module FREECAM = add(
      new Module(
            "freecam",
            "Freecam",
            "Fly the camera away from your player and through walls (WASD, space, sneak; scroll changes speed)",
            Module.Category.VISUALS,
            "\ue0ac",
            false
         )
         .item("item/phantom_membrane")
         .with(
            Setting.number("Speed", 0.1F, 20.0F, 0.05F, "x", () -> Settings.freecamSpeed, v -> Settings.freecamSpeed = (float)v),
            Setting.bool("Smooth movement", () -> Settings.freecamSmooth, v -> Settings.freecamSmooth = v),
            Setting.bool("Keep movement", () -> Settings.freecamKeepMovement, v -> Settings.freecamKeepMovement = v),
            Setting.bool("Stick to cam", () -> Settings.freecamStickTracers, v -> Settings.freecamStickTracers = v)
         )
   );
   public static final Module SKIN_PROTECT = add(
      new Module("skinprotect", "Skin Protect", "On your screen you wear the skin of the username you type", Module.Category.VISUALS, "\ue158", false)
         .item("item/leather_chestplate")
         .with(
            Setting.text("Username", () -> Settings.skinProtectName, v -> Settings.skinProtectName = v),
            Setting.bool("Everyone else", () -> Settings.skinProtectOthers, v -> Settings.skinProtectOthers = v)
         )
   );
   public static final Module PLAYER_ESP = add(
      new Module("playeresp", "Player ESP", "Draws boxes and tracers around other players", Module.Category.RENDER, "\ue1a4", false)
         .item("item/spyglass")
         .with(
            Setting.mode("Style", WorldOverlay.ENTITY_STYLES, () -> Settings.playerEspMode, v -> Settings.playerEspMode = v),
            Setting.color("Colour", () -> Settings.playerEspColor, v -> Settings.playerEspColor = v),
            Setting.number("Fill opacity", 0.05F, 0.8F, 0.05F, "", () -> Settings.playerEspFill, v -> Settings.playerEspFill = (float)v),
            Setting.number("Line width", 0.5F, 4.0F, 0.25F, "", () -> Settings.playerEspLine, v -> Settings.playerEspLine = (float)v),
            Setting.bool("Tracer", () -> Settings.playerEspTracer, v -> Settings.playerEspTracer = v),
            Setting.bool("Self", () -> Settings.playerEspSelf, v -> Settings.playerEspSelf = v),
            Setting.number("Range", 16.0F, 256.0F, 8.0F, "blocks", () -> Settings.playerEspRange, v -> Settings.playerEspRange = (int)((float)v)).infinite()
         )
   );
   public static final Module MOB_ESP = add(
      new Module("mobesp", "Mob ESP", "Highlights the mobs you pick, each in its own colour (seen through walls)", Module.Category.RENDER, "\ue0e5", false)
         .item("item/rotten_flesh")
         .with(
            Setting.list("Mobs", Setting.ListKind.MOBS, () -> Settings.mobEspList, v -> Settings.mobEspList = v, Lists::defaultHostile),
            Setting.mode("Style", WorldOverlay.ENTITY_STYLES, () -> Settings.mobEspMode, v -> Settings.mobEspMode = v),
            Setting.number("Fill opacity", 0.05F, 0.8F, 0.05F, "", () -> Settings.mobEspFill, v -> Settings.mobEspFill = (float)v),
            Setting.bool("Tracer", () -> Settings.mobEspTracer, v -> Settings.mobEspTracer = v),
            Setting.number("Range", 16.0F, 256.0F, 8.0F, "blocks", () -> Settings.mobEspRange, v -> Settings.mobEspRange = (int)((float)v)).infinite()
         )
   );
   public static final Module BLOCK_ESP = add(
      new Module(
            "blockesp", "Block ESP", "Highlights the blocks you pick in their own colours. Choose blocks in settings", Module.Category.RENDER, "\ue061", false
         )
         .item("block/diamond_ore")
         .with(
            Setting.list("Blocks", Setting.ListKind.BLOCKS, () -> Settings.blockEspList, v -> Settings.blockEspList = v, Lists::defaultDiamonds),
            Setting.mode("Style", WorldOverlay.BLOCK_STYLES, () -> Settings.blockEspMode, v -> Settings.blockEspMode = v),
            Setting.number("Alpha", 0.0F, 255.0F, 1.0F, "", () -> Settings.blockEspAlpha, v -> Settings.blockEspAlpha = (float)v),
            Setting.bool("Fill", () -> Settings.blockEspFillOn, v -> Settings.blockEspFillOn = v),
            Setting.number("Line width", 0.5F, 4.0F, 0.5F, "", () -> Settings.blockEspLine, v -> Settings.blockEspLine = (float)v),
            Setting.bool("Tracers", () -> Settings.blockEspTracer, v -> Settings.blockEspTracer = v),
            Setting.number("Range", 16.0F, 128.0F, 8.0F, "blocks", () -> Settings.blockEspRange, v -> Settings.blockEspRange = (int)((float)v)).infinite()
         )
   );
   public static final Module STORAGE_ESP = add(
      new Module(
            "storageesp",
            "Storage ESP",
            "Highlights storage blocks and spawners you pick (chests, shulkers, barrels, hoppers...)",
            Module.Category.RENDER,
            "\ue129",
            false
         )
         .item("block/barrel_side")
         .with(
            Setting.list("Blocks", Setting.ListKind.STORAGE, () -> Settings.storageEspList, v -> Settings.storageEspList = v, Lists::defaultStorage),
            Setting.mode("Style", WorldOverlay.BLOCK_STYLES, () -> Settings.storageEspMode, v -> Settings.storageEspMode = v),
            Setting.number("Alpha", 0.0F, 255.0F, 1.0F, "", () -> Settings.storageEspAlpha, v -> Settings.storageEspAlpha = (float)v),
            Setting.bool("Fill", () -> Settings.storageEspFillOn, v -> Settings.storageEspFillOn = v),
            Setting.number("Line width", 0.5F, 4.0F, 0.5F, "", () -> Settings.storageEspLine, v -> Settings.storageEspLine = (float)v),
            Setting.bool("Tracers", () -> Settings.storageEspTracer, v -> Settings.storageEspTracer = v),
            Setting.number("Range", 16.0F, 128.0F, 8.0F, "blocks", () -> Settings.storageEspRange, v -> Settings.storageEspRange = (int)((float)v)).infinite()
         )
   );
   public static final Module MOTION_BLUR = add(
      new Module(
            "motionblur",
            "Motion Blur",
            "Smooth motion blur when you move or turn the camera. The HUD, menus and your hand stay sharp",
            Module.Category.RENDER,
            "\ue0ba",
            false
         )
         .item("item/feather")
         .with(
            Setting.number("Strength", 0.1F, 3.0F, 0.1F, "x", () -> Settings.motionBlurStrength, v -> Settings.motionBlurStrength = (float)v),
            Setting.number("Quality", 20.0F, 200.0F, 10.0F, "samples", () -> Settings.motionBlurSamples, v -> Settings.motionBlurSamples = (int)Math.round(v)),
            Setting.mode("Profile", new String[]{"Uniform", "Weighted"}, () -> Settings.motionBlurProfile, v -> Settings.motionBlurProfile = v),
            Setting.bool("Refresh rate scaling", () -> Settings.motionBlurRefreshScale, v -> Settings.motionBlurRefreshScale = v)
         )
   );
   public static final Module HOLE_ESP = add(
      new Module(
            "holeesp",
            "Hole ESP",
            "Highlights 1x1 and 3x1 holes: shafts with a solid floor and walls on every side, at least Min depth deep",
            Module.Category.RENDER,
            "\ue061",
            false
         )
         .item("block/cobblestone")
         .with(
            Setting.bool("1x1 holes", () -> Settings.holeSingles, v -> Settings.holeSingles = v),
            Setting.bool("3x1 holes", () -> Settings.holeTriples, v -> Settings.holeTriples = v),
            Setting.number("Min depth", 1.0F, 16.0F, 1.0F, "blocks", () -> Settings.holeMinDepth, v -> Settings.holeMinDepth = (int)Math.round(v)),
            Setting.color("1x1 colour", () -> Settings.holeSingleColor, v -> Settings.holeSingleColor = v).visibleWhen(() -> Settings.holeSingles),
            Setting.color("3x1 colour", () -> Settings.holeTripleColor, v -> Settings.holeTripleColor = v).visibleWhen(() -> Settings.holeTriples),
            Setting.mode("Style", WorldOverlay.BLOCK_STYLES, () -> Settings.holeEspMode, v -> Settings.holeEspMode = v),
            Setting.number("Alpha", 0.0F, 255.0F, 1.0F, "", () -> Settings.holeEspAlpha, v -> Settings.holeEspAlpha = (float)v),
            Setting.bool("Fill", () -> Settings.holeEspFillOn, v -> Settings.holeEspFillOn = v),
            Setting.number("Line width", 0.5F, 4.0F, 0.5F, "", () -> Settings.holeEspLine, v -> Settings.holeEspLine = (float)v),
            Setting.bool("Full height", () -> Settings.holeFullHeight, v -> Settings.holeFullHeight = v),
            Setting.bool("Tracers", () -> Settings.holeEspTracer, v -> Settings.holeEspTracer = v),
            Setting.number("Range", 16.0F, 128.0F, 8.0F, "blocks", () -> Settings.holeEspRange, v -> Settings.holeEspRange = (int)((float)v)).infinite()
         )
   );
   public static final Module ARMOR_STATUS = add(
      new Module("armorstatus", "Armor Status", "Your armor with durability bars", Module.Category.RENDER, "\ue158", false)
         .item("item/diamond_chestplate")
         .with(
            Setting.mode("Style", new String[]{"Icons", "Pills"}, () -> Settings.armorStyle, v -> Settings.armorStyle = v),
            Setting.bool("Vertical", () -> Settings.armorVertical, v -> Settings.armorVertical = v),
            Setting.bool("Held item", () -> Settings.armorHand, v -> Settings.armorHand = v)
         )
         .withOpacity()
   );
   public static final Module TOTEMS = add(
      new Module("totemcounter", "Totem Counter", "How many Totems of Undying you are carrying", Module.Category.RENDER, "\ue0f2", false)
         .item("item/totem_of_undying")
         .with(
            Setting.bool("Count offhand", () -> Settings.totemOffhand, v -> Settings.totemOffhand = v),
            Setting.bool("Hide at 0", () -> Settings.totemHideZero, v -> Settings.totemHideZero = v)
         )
         .withOpacity()
   );
   public static final Module MINIMAP = add(
      new Module("minimap", "Radar", "Round map or radar with a compass and player / mob dots", Module.Category.RENDER, "\ue0ac", false)
         .item("item/map")
         .with(
            Setting.bool("Rotate", () -> Settings.minimapRotate, v -> Settings.minimapRotate = v),
            Setting.mode("Range", new String[]{"48", "64", "96", "128"}, () -> Settings.minimapRange, v -> Settings.minimapRange = v),
            Setting.bool("Coordinates", () -> Settings.minimapCoords, v -> Settings.minimapCoords = v),
            Setting.mode("Background", new String[]{"World", "Colour"}, () -> Settings.minimapStyle, v -> Settings.minimapStyle = v),
            Setting.color("Radar colour", () -> Settings.minimapColor, v -> Settings.minimapColor = v),
            Setting.bool("Players", () -> Settings.minimapPlayers, v -> Settings.minimapPlayers = v),
            Setting.color("Player dots", () -> Settings.minimapPlayerColor, v -> Settings.minimapPlayerColor = v),
            Setting.bool("Mobs", () -> Settings.minimapMobs, v -> Settings.minimapMobs = v),
            Setting.color("Mob dots", () -> Settings.minimapMobColor, v -> Settings.minimapMobColor = v)
         )
         .withOpacity()
   );
   public static final Module KEYBINDS = add(
      new Module(
            "keybinds", "Keybinds", "Shows every module (and chat macro) that has a key bound, and whether it is on", Module.Category.RENDER, "\ue284", false
         )
         .item("block/lever")
   );
   public static final Module REGION_MAP = add(
      new Module(
            "regionmap",
            "Region Map",
            "DonutSMP region map: the 9x9 grid of 50,000-block regions, their numbers, which server region you are in and where you are",
            Module.Category.RENDER,
            "\ue111",
            false
         )
         .item("item/filled_map")
         .with(
            Setting.number("Cell size", 10.0F, 32.0F, 1.0F, "", () -> Settings.regionCell, v -> Settings.regionCell = (int)Math.round(v)),
            Setting.bool("Region numbers", () -> Settings.regionNumbers, v -> Settings.regionNumbers = v),
            Setting.bool("Grid", () -> Settings.regionGrid, v -> Settings.regionGrid = v),
            Setting.bool("Region and coordinates", () -> Settings.regionInfo, v -> Settings.regionInfo = v),
            Setting.bool("Legend", () -> Settings.regionLegend, v -> Settings.regionLegend = v),
            Setting.color("Marker colour", () -> Settings.regionMarker, v -> Settings.regionMarker = v)
         )
         .withOpacity()
   );
   public static final Module STAFF_LIST = add(
      new Module(
            "stafflist",
            "Staff List",
            "Staff that are online (staff stars and ranks like Helper, Mod or Admin in the tab list), with an alert when they join or leave",
            Module.Category.RENDER,
            "\ue158",
            false
         )
         .item("item/name_tag")
         .with(
            Setting.bool("Show when empty", () -> Settings.staffShowEmpty, v -> Settings.staffShowEmpty = v),
            Setting.bool("Heads", () -> Settings.staffHeads, v -> Settings.staffHeads = v),
            Setting.bool("Join / leave alerts", () -> Settings.staffAlerts, v -> Settings.staffAlerts = v),
            Setting.bool("Alert sound", () -> Settings.staffSound, v -> Settings.staffSound = v).visibleWhen(() -> Settings.staffAlerts)
         )
         .withOpacity()
   );
   public static final Module INVENTORY_HUD = add(
      new Module("inventoryhud", "Inventory HUD", "Your inventory on screen as item tiles, with counts and durability", Module.Category.RENDER, "\ue129", false)
         .item("item/bundle")
         .with(
            Setting.bool("Hotbar row", () -> Settings.invHotbar, v -> Settings.invHotbar = v),
            Setting.bool("Hide when empty", () -> Settings.invHideEmpty, v -> Settings.invHideEmpty = v)
         )
         .withOpacity()
   );
   public static final Module TARGET_HUD = add(
      new Module(
            "targethud",
            "Target HUD",
            "A card for the player you are fighting or looking at: head, name, health bar, distance and gear",
            Module.Category.RENDER,
            "\ue180",
            false
         )
         .item("item/iron_sword")
         .with(
            Setting.bool("Gear", () -> Settings.targetGear, v -> Settings.targetGear = v),
            Setting.bool("Distance", () -> Settings.targetDistance, v -> Settings.targetDistance = v),
            Setting.number("Stay for", 1.0F, 10.0F, 1.0F, "s", () -> Settings.targetLinger, v -> Settings.targetLinger = (int)Math.round(v))
         )
         .withOpacity()
   );
   public static final Module SPRINT = add(
      new Module("sprint", "Sprint", "Sprints automatically while you walk forward", Module.Category.MISC, "\ue3b9", false).item("item/sugar")
   );
   public static final Module WEATHER = add(
      new Module("weathernotifier", "Weather Notifier", "Notifies you when rain or thunder starts and stops", Module.Category.MISC, "\ue08e", false)
         .item("item/water_bucket")
         .with(
            Setting.bool("Rain", () -> Settings.weatherRain, v -> Settings.weatherRain = v),
            Setting.bool("Thunder", () -> Settings.weatherThunder, v -> Settings.weatherThunder = v)
         )
   );
   public static final Module PLAYER_DETECT = add(
      new Module("playerdetect", "Player Detect", "Alerts you when another player enters your detection range", Module.Category.MISC, "\ue1a4", false)
         .item("item/bell")
         .with(
            Setting.number("Range", 8.0F, 512.0F, 8.0F, "blocks", () -> Settings.detectRange, v -> Settings.detectRange = (int)((float)v)).infinite(),
            Setting.number("Re-alert delay", 5.0F, 300.0F, 5.0F, "s", () -> Settings.detectCooldown, v -> Settings.detectCooldown = (int)((float)v)),
            Setting.bool("Sound", () -> Settings.detectSound, v -> Settings.detectSound = v),
            Setting.bool("Staff sound", () -> Settings.detectStaffSound, v -> Settings.detectStaffSound = v)
         )
   );
   public static final Module AUTO_TOOL = add(
      new Module("autotool", "Auto Tool", "Automatically picks the best hotbar tool for the block you mine", Module.Category.MISC, "\ue357", false)
         .item("item/diamond_pickaxe")
         .with(Setting.bool("Switch back", () -> Settings.autoToolSwitchBack, v -> Settings.autoToolSwitchBack = v))
   );
   public static final Module FAST_PLACE = add(
      new Module("fastplace", "Fast Place", "Speeds up XP bottle and block placement by reducing the use delay", Module.Category.MISC, "\ue1b4", false)
         .item("item/experience_bottle")
         .with(
            Setting.bool("Only XP bottles", () -> Settings.fastPlaceOnlyXp, v -> Settings.fastPlaceOnlyXp = v),
            Setting.bool("Blocks", () -> Settings.fastPlaceBlocks, v -> Settings.fastPlaceBlocks = v),
            Setting.number("Delay (ticks)", 0.0F, 4.0F, 1.0F, "", () -> Settings.fastPlaceDelay, v -> Settings.fastPlaceDelay = (int)((float)v))
         )
   );
   public static final Module SEMI_INSTA_BREAK = add(
      new Module(
            "semiinstabreak", "Speed Mine", "Mines deepslate (or every block) much faster and waits less between blocks", Module.Category.MISC, "\ue1b4", false
         )
         .item("item/netherite_pickaxe")
         .with(
            Setting.number("Speed", 1.0F, 15.0F, 0.5F, "x", () -> Settings.semiBreakSpeed, v -> Settings.semiBreakSpeed = (float)v),
            Setting.number("Break delay", 0.0F, 5.0F, 1.0F, "ticks", () -> Settings.semiBreakDelay, v -> Settings.semiBreakDelay = Math.round((float)v)),
            Setting.mode("Blocks", SemiInstaBreak.BLOCKS, () -> Settings.semiBreakBlocks, v -> Settings.semiBreakBlocks = v),
            Setting.bool("Off looking down", () -> Settings.semiBreakLookDown, v -> Settings.semiBreakLookDown = v),
            Setting.number("Down angle", 10.0F, 90.0F, 5.0F, "deg", () -> Settings.semiBreakAngle, v -> Settings.semiBreakAngle = (float)v)
               .visibleWhen(() -> Settings.semiBreakLookDown),
            Setting.bool("Allow instant break", () -> Settings.semiBreakInstant, v -> Settings.semiBreakInstant = v)
         )
   );
   public static final Module BLOCK_NOTIFY = add(
      new Module(
            "blocknotify",
            "Block Notify",
            "Notifies you (in each block's colour) when picked blocks are found in loaded chunks",
            Module.Category.MISC,
            "\ue061",
            false
         )
         .item("item/diamond")
         .with(
            Setting.list("Blocks", Setting.ListKind.BLOCKS, () -> Settings.blockNotifyList, v -> Settings.blockNotifyList = v, Lists::defaultOres),
            Setting.number("Range", 16.0F, 128.0F, 8.0F, "blocks", () -> Settings.blockNotifyRange, v -> Settings.blockNotifyRange = (int)((float)v))
               .infinite(),
            Setting.number("Alert delay", 5.0F, 300.0F, 5.0F, "s", () -> Settings.blockNotifyDelay, v -> Settings.blockNotifyDelay = (int)((float)v)),
            Setting.bool("Sound", () -> Settings.blockNotifySound, v -> Settings.blockNotifySound = v)
         )
   );
   public static final Module HUD = add(
      new Module("hud", "HUD", "Info pills: logo, name, server, ping, FPS, time, coordinates, speed, biome", Module.Category.CLIENT, "\ue0ff", true)
         .item("item/painting")
         .with(
            Setting.bool("Logo spin", () -> Settings.logoSpin, v -> Settings.logoSpin = v),
            Setting.bool("Version", () -> Settings.hudVersion, v -> Settings.hudVersion = v),
            Setting.bool("Icons", () -> Settings.hudIcons, v -> Settings.hudIcons = v),
            Setting.bool("Name", () -> Settings.hudUser, v -> Settings.hudUser = v),
            Setting.bool("Time", () -> Settings.hudTime, v -> Settings.hudTime = v),
            Setting.mode("Time format", new String[]{"24 hour", "12 hour", "On server"}, () -> Settings.hudTimeMode, v -> Settings.hudTimeMode = v),
            Setting.bool("Ping", () -> Settings.hudPing, v -> Settings.hudPing = v),
            Setting.bool("FPS", () -> Settings.hudFps, v -> Settings.hudFps = v),
            Setting.bool("XYZ", () -> Settings.hudXyz, v -> Settings.hudXyz = v),
            Setting.bool("Speed", () -> Settings.hudBps, v -> Settings.hudBps = v),
            Setting.bool("Server", () -> Settings.hudServer, v -> Settings.hudServer = v),
            Setting.bool("Biome", () -> Settings.hudBiome, v -> Settings.hudBiome = v),
            Setting.bool("Module List", () -> byId("modulelist").isEnabled(), v -> byId("modulelist").setEnabled(v)),
            Setting.mode(
               "List style",
               new String[]{"Pills", "Classic", "Stacked", "Gradient", "Blocks"},
               () -> Settings.moduleListStyle,
               v -> Settings.moduleListStyle = v
            ),
            Setting.bool("Radar", () -> byId("minimap").isEnabled(), v -> byId("minimap").setEnabled(v)),
            Setting.bool("Radar rotates", () -> Settings.minimapRotate, v -> Settings.minimapRotate = v).visibleWhen(() -> byId("minimap").isEnabled()),
            Setting.mode("Radar range", new String[]{"48", "64", "96", "128"}, () -> Settings.minimapRange, v -> Settings.minimapRange = v)
               .visibleWhen(() -> byId("minimap").isEnabled()),
            Setting.bool("Radar coordinates", () -> Settings.minimapCoords, v -> Settings.minimapCoords = v).visibleWhen(() -> byId("minimap").isEnabled()),
            Setting.mode("Radar background", new String[]{"World", "Colour"}, () -> Settings.minimapStyle, v -> Settings.minimapStyle = v)
               .visibleWhen(() -> byId("minimap").isEnabled()),
            Setting.color("Radar colour", () -> Settings.minimapColor, v -> Settings.minimapColor = v).visibleWhen(() -> byId("minimap").isEnabled()),
            Setting.bool("Radar players", () -> Settings.minimapPlayers, v -> Settings.minimapPlayers = v).visibleWhen(() -> byId("minimap").isEnabled()),
            Setting.color("Player dots", () -> Settings.minimapPlayerColor, v -> Settings.minimapPlayerColor = v)
               .visibleWhen(() -> byId("minimap").isEnabled()),
            Setting.bool("Radar mobs", () -> Settings.minimapMobs, v -> Settings.minimapMobs = v).visibleWhen(() -> byId("minimap").isEnabled()),
            Setting.color("Mob dots", () -> Settings.minimapMobColor, v -> Settings.minimapMobColor = v).visibleWhen(() -> byId("minimap").isEnabled()),
            Setting.bool("Keystrokes", () -> byId("keystrokes").isEnabled(), v -> byId("keystrokes").setEnabled(v)),
            Setting.bool("Space bar", () -> Settings.keysSpace, v -> Settings.keysSpace = v).visibleWhen(() -> byId("keystrokes").isEnabled()),
            Setting.bool("Mouse buttons", () -> Settings.keysMouse, v -> Settings.keysMouse = v).visibleWhen(() -> byId("keystrokes").isEnabled()),
            Setting.bool("CPS", () -> Settings.keysCps, v -> Settings.keysCps = v).visibleWhen(() -> byId("keystrokes").isEnabled()),
            Setting.bool("Keybinds", () -> byId("keybinds").isEnabled(), v -> byId("keybinds").setEnabled(v)),
            Setting.bool("Keybind macros", () -> Settings.keybindsMacros, v -> Settings.keybindsMacros = v),
            Setting.bool("Notifications", () -> byId("notifications").isEnabled(), v -> byId("notifications").setEnabled(v)),
            Setting.number("Background opacity", 0.0F, 1.0F, 0.05F, "", () -> Settings.hudOpacity, v -> Settings.hudOpacity = (float)v),
            Setting.mode("Style", HudOverlay.STYLES, () -> Settings.hudStyle, v -> Settings.hudStyle = v),
            Setting.number("Theme colour", 0.0F, 1.0F, 0.05F, "", () -> Settings.hudTheme, v -> Settings.hudTheme = (float)v),
            Setting.bool("Text animation", () -> Settings.hudTextAnim, v -> Settings.hudTextAnim = v),
            Setting.bool("Glow", () -> Settings.hudGlow, v -> Settings.hudGlow = v),
            Setting.mode("Shape", HudOverlay.SHAPES, () -> Settings.hudPillShape, v -> Settings.hudPillShape = v),
            Setting.number("Roundness", 0.0F, 32.0F, 1.0F, "", () -> Settings.hudRoundness, v -> Settings.hudRoundness = (float)v),
            Setting.bool("Outline", () -> Settings.hudOutline, v -> Settings.hudOutline = v),
            Setting.color("Outline colour", () -> Settings.hudOutlineColor, v -> Settings.hudOutlineColor = v),
            Setting.number("HUD scale", 0.6F, 1.6F, 0.05F, "x", () -> Settings.hudScale, v -> Settings.hudScale = (float)v),
            Setting.action("Reset HUD layout", () -> HudOverlay.resetLayout())
         )
         .withOpacity()
   );
   public static final Module CLICK_GUI = add(
      new Module(
            "clickgui",
            "ClickGUI",
            "The menu: colours, size, sounds, blur and animations. Its bind opens the menu; turning it off closes it",
            Module.Category.CLIENT,
            "\ue1dd",
            false
         )
         .item("block/crafting_table_front")
         .bind(344)
         .with(
            Setting.mode("Accent", Theme.names(), () -> Settings.theme, v -> Settings.theme = v),
            Setting.mode("Font", Fonts.NAMES, () -> Settings.uiFont, v -> Settings.uiFont = v),
            Setting.color("Accent colour", () -> Settings.customAccent, v -> {
               Settings.customAccent = v;
               Settings.theme = Theme.CUSTOM;
            }),
            Setting.color("Panel colour", () -> Settings.panelColor, v -> Settings.panelColor = v),
            Setting.color("HUD colour", () -> Settings.pillColor, v -> Settings.pillColor = v),
            Setting.color("Text colour", () -> Settings.textColor, v -> Settings.textColor = v),
            Setting.number("Panel opacity", 0.0F, 1.0F, 0.05F, "", () -> Settings.panelOpacity, v -> Settings.panelOpacity = (float)v),
            Setting.text("Window title", () -> Settings.windowTitle, v -> Settings.windowTitle = v),
            Setting.mode("Title shows", new String[]{"Text only", "Text + world"}, () -> Settings.windowTitleMode, v -> Settings.windowTitleMode = v),
            Setting.bool("Creamy sounds", () -> Settings.creamySounds, v -> Settings.creamySounds = v),
            Setting.bool("Animations", () -> Settings.animations, v -> Settings.animations = v),
            Setting.mode("Open animation", ClickGui.ANIMATIONS, () -> Settings.guiAnimation, v -> Settings.guiAnimation = v),
            Setting.number("Roundness", 0.0F, 30.0F, 1.0F, "", () -> Settings.menuRoundness, v -> Settings.menuRoundness = (float)v),
            Setting.bool("Blur background", () -> Settings.menuBlur, v -> Settings.menuBlur = v),
            Setting.number("Blur (menu and HUD)", 0.0F, 5.0F, 0.25F, "", () -> Settings.menuBlurStrength, v -> Settings.menuBlurStrength = (float)v),
            Setting.bool("Dim background", () -> Settings.dimBackground, v -> Settings.dimBackground = v),
            Setting.bool("Frosted glass", () -> Settings.frostUi, v -> Settings.frostUi = v),
            Setting.bool("Moving logo", () -> Settings.menuTicker, v -> Settings.menuTicker = v),
            Setting.action("Centre the menu", ClickGui::centre),
            Setting.bool("Hint bar", () -> Settings.menuHints, v -> Settings.menuHints = v),
            Setting.bool("Liquid glass (GUI + HUD)", () -> Settings.glassUi, v -> Settings.glassUi = v),
            Setting.number("GUI scale", 0.7F, 1.4F, 0.05F, "x", () -> Settings.uiScale, v -> Settings.uiScale = (float)v),
            Setting.action("Reset colours", () -> {
               Settings.theme = 0;
               Settings.customAccent = -4610817;
               Settings.panelColor = -16053489;
               Settings.pillColor = -16053489;
               Settings.textColor = -1184014;
               Settings.panelOpacity = 0.95F;
               Settings.hudOpacity = 0.91F;
            })
         )
   );
   public static final Module CHAT_MACROS = add(
      new Module("chatmacros", "Chat Macros", "Send saved messages or commands with any key you bind", Module.Category.CLIENT, "\ue1f9", false)
         .item("item/writable_book")
         .with(
            Setting.text("Macro 1", () -> Settings.chatMacro1, v -> Settings.chatMacro1 = v),
            Setting.key("Key 1", () -> Settings.chatMacroBind1, v -> Settings.chatMacroBind1 = v),
            Setting.text("Macro 2", () -> Settings.chatMacro2, v -> Settings.chatMacro2 = v),
            Setting.key("Key 2", () -> Settings.chatMacroBind2, v -> Settings.chatMacroBind2 = v),
            Setting.text("Macro 3", () -> Settings.chatMacro3, v -> Settings.chatMacro3 = v),
            Setting.key("Key 3", () -> Settings.chatMacroBind3, v -> Settings.chatMacroBind3 = v),
            Setting.text("Macro 4", () -> Settings.chatMacro4, v -> Settings.chatMacro4 = v),
            Setting.key("Key 4", () -> Settings.chatMacroBind4, v -> Settings.chatMacroBind4 = v)
         )
   );
   public static final Module NAME_PROTECT = add(
      new Module(
            "nameprotect",
            "Name Protect",
            "Shows another name instead of yours on your screen (others keep real names in tab)",
            Module.Category.CLIENT,
            "\ue461",
            false
         )
         .item("item/name_tag")
         .with(
            Setting.text("Your name", () -> Settings.protectName, v -> Settings.protectName = v),
            Setting.bool("Everyone else", () -> Settings.protectOthers, v -> Settings.protectOthers = v),
            Setting.text("Others' name", () -> Settings.protectOthersName, v -> Settings.protectOthersName = v)
         )
   );
   public static final Module SPOTIFY = add(
      new Module(
            "spotifyhud",
            "Spotify HUD",
            "Now playing from Spotify with controls and synced lyrics on the HUD, in the air or on walls",
            Module.Category.CLIENT,
            "\ue122",
            false
         )
         .item("item/music_disc_cat")
         .with(
            Setting.bool("Album art", () -> Settings.spotifyArt, v -> Settings.spotifyArt = v),
            Setting.bool("Controls", () -> Settings.spotifyControls, v -> Settings.spotifyControls = v),
            Setting.bool("Album colour", () -> Settings.spotifyAccent, v -> Settings.spotifyAccent = v),
            Setting.mode("Lyrics", new String[]{"Off", "HUD", "In the Air", "On Walls"}, () -> Settings.spotifyLyricsMode, v -> Settings.spotifyLyricsMode = v),
            Setting.number("Lyrics size", 0.5F, 3.0F, 0.05F, "x", () -> Settings.spotifyLyricsSize, v -> Settings.spotifyLyricsSize = (float)v)
               .visibleWhen(() -> Settings.spotifyLyricsMode >= 2),
            Setting.bool("Connect lyrics", () -> Settings.spotifyConnectLyrics, v -> Settings.spotifyConnectLyrics = v)
               .visibleWhen(() -> Settings.spotifyLyricsMode == 1),
            Setting.bool("Any media app", () -> Settings.spotifyAnySource, v -> Settings.spotifyAnySource = v)
         )
         .withOpacity()
   );
   public static final Module KEYSTROKES = add(
      new Module("keystrokes", "Keystrokes", "Shows WASD, space and mouse clicks", Module.Category.CLIENT, "\ue284", false)
         .item("block/note_block")
         .with(
            Setting.bool("Space bar", () -> Settings.keysSpace, v -> Settings.keysSpace = v),
            Setting.bool("Mouse buttons", () -> Settings.keysMouse, v -> Settings.keysMouse = v),
            Setting.bool("CPS", () -> Settings.keysCps, v -> Settings.keysCps = v)
         )
         .withOpacity()
   );
   public static final Module MODULE_LIST = add(
      new Module("modulelist", "Module List", "Lists your enabled modules on screen", Module.Category.CLIENT, "\ue106", false).item("item/book").withOpacity()
   );
   public static final Module NOTIFICATIONS = add(
      new Module("notifications", "Notifications", "Shows a card when you turn a module on or off", Module.Category.CLIENT, "\ue412", true)
         .item("item/goat_horn")
         .withOpacity()
   );

   public static Setting chunkEdge() {
      return Setting.mode("Edge", new String[]{"Glow", "Fade out", "Line"}, () -> Settings.chunkFade ? 1 : (Settings.chunkGlow ? 0 : 2), v -> {
         Settings.chunkFade = v == 1;
         Settings.chunkGlow = v == 0;
      });
   }

   private static Setting sus2(String odinName, String label) {
      return ChunkFinderManager.setting(ChunkFinderManager.SUS_V2, odinName, label);
   }

   private static Module add(Module m) {
      ALL.add(m);
      return m;
   }

   public static Module byId(String id) {
      for (Module m : ALL) {
         if (m.id.equals(id)) {
            return m;
         }
      }

      return null;
   }

   public static List<Module> in(Module.Category c) {
      List<Module> out = new ArrayList<>();

      for (Module m : ALL) {
         if (m.category == c && m != MODULE_LIST && m != NOTIFICATIONS && m != KEYBINDS && m != MINIMAP && m != KEYSTROKES) {
            out.add(m);
         }
      }

      return out;
   }

   private Modules() {
   }

   static {
      for (Module m : Combat.ALL) {
         add(m);
      }
   }
}
