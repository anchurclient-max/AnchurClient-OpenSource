package dev.anchur.client.playerbypass;

import dev.anchur.client.AnchurClient;
import dev.anchur.client.module.AutoRtp;
import dev.anchur.client.playerbypass.core.ActivityClueTracker;
import dev.anchur.client.playerbypass.core.ChunkOdds;
import dev.anchur.client.playerbypass.core.GridOverlap;
import dev.anchur.client.playerbypass.core.PacketClues;
import dev.anchur.client.playerbypass.core.PinpointSolver;
import dev.anchur.client.playerbypass.core.ReturnSurvey;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import net.minecraft.class_1109;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1321;
import net.minecraft.class_1429;
import net.minecraft.class_1511;
import net.minecraft.class_1530;
import net.minecraft.class_1531;
import net.minecraft.class_1569;
import net.minecraft.class_163;
import net.minecraft.class_1657;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_1923;
import net.minecraft.class_1937;
import net.minecraft.class_2596;
import net.minecraft.class_2672;
import net.minecraft.class_2724;
import net.minecraft.class_2779;
import net.minecraft.class_2960;
import net.minecraft.class_3417;
import net.minecraft.class_465;
import net.minecraft.class_5321;
import net.minecraft.class_634;
import net.minecraft.class_8042;
import net.minecraft.class_8781;
import net.minecraft.class_8836;

public final class PlayerBypass extends PbSettings {
   private final Long2LongOpenHashMap k7a53021c5799896d = new Long2LongOpenHashMap();
   private final Long2LongOpenHashMap k5ab2d7dbc3fb5beb = new Long2LongOpenHashMap();
   private final Long2LongOpenHashMap kd3ff86b1246275f4 = new Long2LongOpenHashMap();
   private final IntOpenHashSet kde96c16c552adce0 = new IntOpenHashSet();
   private final ConcurrentLinkedQueue<long[]> k2e1a2da724de9a0e = new ConcurrentLinkedQueue<>();
   private final ActivityClueTracker kd4d05fbdfbda8002 = new ActivityClueTracker();
   private final ReturnSurvey k799c5152b5aa7c33 = new ReturnSurvey();
   private final PinpointSolver ka9f5a0695831ea13 = new PinpointSolver();
   private final ConcurrentLinkedQueue<class_2596<?>> k5379b6621e9c005c = new ConcurrentLinkedQueue<>();
   private final List<PlayerBypass.k998bfcea1778bc7d> k76b0bff137bf76f7 = new ArrayList<>();
   private final ArrayDeque<PlayerBypass.k998bfcea1778bc7d> k24740568b31da231 = new ArrayDeque<>();
   private final List<PlayerBypass.k296b4af0b9b4518a> ka59f238ce8dc1f23 = new ArrayList<>();
   private final List<PlayerBypass.k7b55bd818482a504> kef6c466f1c7bfb2f = new CopyOnWriteArrayList<>();
   private final IntOpenHashSet kb19345b7f5e89750 = new IntOpenHashSet();
   private final IntOpenHashSet k5cf8ab2a60d064e2 = new IntOpenHashSet();
   private final List<long[]> k9ab95f117409d14d = new ArrayList<>();
   private final List<PlayerBypass.kcc5f463d48c761a7> k14e8b961f94d7103 = new ArrayList<>();
   private final ArrayDeque<long[]> k692804517be089db = new ArrayDeque<>();
   private final LongOpenHashSet k735c84209b640e1c = new LongOpenHashSet();
   private long k6ab271fe39c29040 = Long.MIN_VALUE;
   private long k732a29c04a2cded2 = Long.MIN_VALUE;
   private long k67d27c8b449b247c = 0L;
   private long k891d4ebdb4e51458 = Long.MIN_VALUE;
   private long kff19685bbaf50d6a = 0L;
   private long ke7babde1346128bf = Long.MIN_VALUE;
   private long kb87f679268335bcd = Long.MIN_VALUE;
   private long k12745edc7911a26d = Long.MIN_VALUE;
   private double k9d85d3720c8ab890 = 3500.0;
   private boolean kefd3499b97103f75 = false;
   private long k4f4ecdc0acdbd8c0 = Long.MIN_VALUE;
   private long kaf7efd3ebc467976 = Long.MIN_VALUE;
   private long k06d1dfd9bff4a194 = Long.MIN_VALUE;
   private long k808aab220b1ebe70 = Long.MIN_VALUE;
   private int k83ada360a70ee704 = Integer.MIN_VALUE;
   private int kcab7781810164434 = Integer.MIN_VALUE;
   private class_5321<class_1937> k0bb19cfa57c4fd7f = null;
   private class_1937 k701204b69cd1e3b2 = null;
   private class_634 k87b1a9ed97ed7874 = null;
   private class_8781 k29ad93702a7d6a1c = null;
   private class_2960 k3c611b8c2bb3c4f2 = null;
   private boolean kce57636779142911 = false;
   private boolean k1cb89d1a8bf43c2b = false;
   private long k2060142a14f52ffa = 0L;
   private long kaf535f61ea3b2d61 = Long.MIN_VALUE;
   private String k63137d046806e60c = null;
   private long kde50ad962d39fe87 = 0L;
   private boolean k89c0686a174346e4 = false;
   private int k610266221b8526e2 = 0;
   private int k90938a2ff13b4793 = 0;
   private boolean k28cb26f18b57b12f = false;
   private long k36ac91aa766acd33 = Long.MIN_VALUE;
   private long kc79f75c3ea0cd707 = 0L;
   private boolean k1e7747944e7ed1c8 = false;
   private boolean k2ef3591b4a28f2c4 = false;
   private int k4b0739f6a702f759 = 0;
   private long k9b3ed325714cfcc9 = 0L;
   private double k1ee1e7144fd3a11d = Double.NaN;
   private double k0bf0ad2fcb3dfebc = Double.NaN;
   private final Map<Integer, ChunkOdds.Odds> odds = new HashMap<>();
   private final Map<Integer, long[]> oddsTold = new HashMap<>();
   private static final ExecutorService ODDS = Executors.newSingleThreadExecutor(r -> {
      Thread t = new Thread(r, "Anchur-PlayerOdds");
      t.setDaemon(true);
      t.setPriority(1);
      return t;
   });
   private Future<Map<Integer, ChunkOdds.Odds>> oddsJob;
   private int oddsEpoch;
   private int oddsJobEpoch;

   int oddsEpoch() {
      return this.oddsEpoch;
   }

   public ChunkOdds.Odds odds(int number) {
      return this.pinpoint.getValue() ? this.odds.get(number) : null;
   }

   private void forgetOdds() {
      this.odds.clear();
      this.oddsTold.clear();
      this.oddsEpoch++;
   }

   private void updateOdds(long now, List<PinpointSolver.SolverArea> finds, Set<Integer> numbers) {
      this.odds.keySet().retainAll(numbers);
      this.oddsTold.keySet().retainAll(numbers);
      if (this.oddsJob != null) {
         if (!this.oddsJob.isDone()) {
            return;
         }

         try {
            Map<Integer, ChunkOdds.Odds> done = this.oddsJob.get();
            if (this.oddsJobEpoch == this.oddsEpoch) {
               for (Entry<Integer, ChunkOdds.Odds> e : done.entrySet()) {
                  if (numbers.contains(e.getKey())) {
                     this.applyOdds(now, e.getKey(), e.getValue());
                  }
               }
            }
         } catch (InterruptedException var9) {
            Thread.currentThread().interrupt();
         } catch (ExecutionException var10) {
            AnchurClient.LOGGER.warn("Player Finder could not work out the odds", var10.getCause());
         }

         this.oddsJob = null;
      }

      List<PlayerBypass.OddsInput> work = new ArrayList<>();
      Set<Integer> once = new HashSet<>();

      for (PinpointSolver.SolverArea find : finds) {
         if (numbers.contains(find.number()) && once.add(find.number())) {
            work.add(this.oddsInput(now, find.number(), this.ka9f5a0695831ea13.marks(find)));
         }
      }

      if (!work.isEmpty()) {
         double rate = this.k9d85d3720c8ab890;
         this.oddsJobEpoch = this.oddsEpoch;
         this.oddsJob = ODDS.submit(() -> {
            Map<Integer, ChunkOdds.Odds> out = new HashMap<>();

            for (PlayerBypass.OddsInput in : work) {
               ChunkOdds.Odds o = ChunkOdds.solve(in.marks(), in.fresh(), in.clues(), rate);
               if (o != null) {
                  out.put(in.number(), o);
               }
            }

            return out;
         });
      }
   }

   private void applyOdds(long now, int number, ChunkOdds.Odds o) {
      this.odds.put(number, o);
      if (o.clear()) {
         long[] told = this.oddsTold.get(number);
         if (told == null || now - told[2] >= 15000L && Math.max(Math.abs(told[0] - o.bestX()), Math.abs(told[1] - o.bestZ())) >= 2L) {
            this.oddsTold.put(number, new long[]{o.bestX(), o.bestZ(), now});
            if (this.chat.getValue()) {
               this.chatLine(
                  "§d[Player Finder]§r Find "
                     + number
                     + ": most likely within the 3x3 chunks around "
                     + (o.bestX() * 16 + 8)
                     + ", "
                     + (o.bestZ() * 16 + 8)
                     + " ("
                     + o.percent()
                     + "%)"
                     + (o.moved() ? ", they moved after loading in." : ".")
               );
            }
         }
      }
   }

   private PlayerBypass.OddsInput oddsInput(long now, int number, List<PinpointSolver.Observation> marks) {
      long since = Long.MIN_VALUE;

      for (PlayerBypass.k7b55bd818482a504 find : this.kef6c466f1c7bfb2f) {
         if (find.k2fc84399a686a1dc == number) {
            since = Math.max(since, find.k463b26f9ba4ecfc3);
         }
      }

      int minX = Integer.MAX_VALUE;
      int maxX = Integer.MIN_VALUE;
      int minZ = Integer.MAX_VALUE;
      int maxZ = Integer.MIN_VALUE;

      for (PinpointSolver.Observation o : marks) {
         minX = Math.min(minX, o.cx());
         maxX = Math.max(maxX, o.cx());
         minZ = Math.min(minZ, o.cz());
         maxZ = Math.max(maxZ, o.cz());
      }

      LongArrayList fresh = new LongArrayList();
      ObjectIterator var22 = this.kd3ff86b1246275f4.long2LongEntrySet().iterator();

      while (var22.hasNext()) {
         it.unimi.dsi.fastutil.longs.Long2LongMap.Entry e = (it.unimi.dsi.fastutil.longs.Long2LongMap.Entry)var22.next();
         int cx = k437ccd063f2f3362(e.getLongKey());
         int cz = k445440e9f160f286(e.getLongKey());
         if (e.getLongValue() >= since && cx >= minX - 24 && cx <= maxX + 24 && cz >= minZ - 24 && cz <= maxZ + 24) {
            fresh.add(e.getLongKey());
         }
      }

      List<ChunkOdds.Clue> clues = new ArrayList<>();
      ActivityClueTracker.ClueReport last = null;
      if (this.packetClues.getValue() && this.mc.field_1724 != null) {
         for (ActivityClueTracker.ClueReport c : this.kd4d05fbdfbda8002
            .k25b4e108d144c38d(
               now,
               120000L,
               false,
               true,
               false,
               2,
               64,
               this.mc.field_1724.method_23317(),
               this.mc.field_1724.method_23318(),
               this.mc.field_1724.method_23321(),
               EnumSet.of(
                  ActivityClueTracker.ClueType.kd9da008c0a54988b,
                  ActivityClueTracker.ClueType.kc900a7085d38bcc8,
                  ActivityClueTracker.ClueType.k3f633adfda97a727,
                  ActivityClueTracker.ClueType.kc6328d88b815c91c
               )
            )) {
            String what = c.kc4ad7e5617176600();
            if (!what.startsWith("Door") && !what.startsWith("Brewing")) {
               int cx = (int)Math.floor(c.k8ffdb28280640539()) >> 4;
               int cz = (int)Math.floor(c.kb9618d1e571a3d77()) >> 4;
               if (cx >= minX - 10
                  && cx <= maxX + 10
                  && cz >= minZ - 10
                  && cz <= maxZ + 10
                  && (last == null || c.k8961264a93157732() > last.k8961264a93157732())) {
                  last = c;
               }
            }
         }
      }

      if (last != null) {
         clues.add(new ChunkOdds.Clue(last.k8ffdb28280640539() / 16.0, last.kb9618d1e571a3d77() / 16.0, 1.0 + (now - last.k8961264a93157732()) / 60000.0));
      }

      PlayerBypass.kcc5f463d48c761a7 player = null;

      for (PlayerBypass.kcc5f463d48c761a7 s : this.k14e8b961f94d7103) {
         if (now - s.kda725211ff5f7f5a <= 120000L
            && this.mc.method_1562() != null
            && this.mc.method_1562().method_2871(s.kb55b18d7f38c8aa0.method_5667()) != null) {
            int cx = (int)Math.floor(s.kcd57e36f5d27b38e) >> 4;
            int cz = (int)Math.floor(s.kbd681d9f2d31533b) >> 4;
            if (cx >= minX - 10 && cx <= maxX + 10 && cz >= minZ - 10 && cz <= maxZ + 10 && (player == null || s.kda725211ff5f7f5a > player.kda725211ff5f7f5a)) {
               player = s;
            }
         }
      }

      if (player != null) {
         clues.add(new ChunkOdds.Clue(player.kcd57e36f5d27b38e / 16.0, player.kbd681d9f2d31533b / 16.0, 0.7 + (now - player.kda725211ff5f7f5a) / 40000.0));
      }

      return new PlayerBypass.OddsInput(number, marks, fresh.toLongArray(), clues);
   }

   private ChunkOdds.Odds firstOdds(long now, PlayerBypass.k7b55bd818482a504 find) {
      List<PinpointSolver.Observation> marks = new ArrayList<>();

      for (PlayerBypass.k296b4af0b9b4518a m : find.kae2faefe09637cdb) {
         marks.add(new PinpointSolver.Observation(m.kcd30e112f589e2fc, m.k10024f268a08dbdb, m.k24bf9e512a3819de, m.kafa65abbd6a33090));
      }

      PlayerBypass.OddsInput in = this.oddsInput(now, find.k2fc84399a686a1dc, marks);
      return ChunkOdds.solve(in.marks(), in.fresh(), in.clues(), this.k9d85d3720c8ab890);
   }

   public PlayerBypass() {
      this.k7a53021c5799896d.defaultReturnValue(Long.MAX_VALUE);
      this.k5ab2d7dbc3fb5beb.defaultReturnValue(Long.MIN_VALUE);
      this.kd3ff86b1246275f4.defaultReturnValue(Long.MIN_VALUE);
   }

   public void onEnable() {
      this.k025aef885c27d22f(this.mc.field_1724 == null || this.mc.field_1724.field_6012 < 100);
   }

   public void onDisable() {
      this.shutdown();
   }

   public void onJoin() {
      this.k025aef885c27d22f(true);
   }

   public void onLeave() {
      this.shutdown();
   }

   private void shutdown() {
      this.ke1373a911fd67a58();
      this.k23976efc92f21408();
      this.k9c780734be0c983b();
      this.ka59f238ce8dc1f23.clear();
      this.kef6c466f1c7bfb2f.clear();
   }

   private void k9c780734be0c983b() {
      this.forgetOdds();
      this.k7a53021c5799896d.clear();
      this.k5ab2d7dbc3fb5beb.clear();
      this.kde96c16c552adce0.clear();
      this.k24740568b31da231.clear();
      this.k76b0bff137bf76f7.clear();
      this.kd3ff86b1246275f4.clear();
      this.k891d4ebdb4e51458 = Long.MIN_VALUE;
      this.k12745edc7911a26d = Long.MIN_VALUE;
      this.kaf7efd3ebc467976 = Long.MIN_VALUE;
      this.k808aab220b1ebe70 = Long.MIN_VALUE;
      this.kce57636779142911 = false;
      this.ke7babde1346128bf = Long.MIN_VALUE;
      this.k89c0686a174346e4 = false;
      this.k83ada360a70ee704 = Integer.MIN_VALUE;
      this.k0bb19cfa57c4fd7f = null;
      this.k1ee1e7144fd3a11d = Double.NaN;
      this.k0bf0ad2fcb3dfebc = Double.NaN;
      this.k1e7747944e7ed1c8 = false;
      this.k4b0739f6a702f759 = 0;
      this.k36ac91aa766acd33 = Long.MIN_VALUE;
      this.kd4d05fbdfbda8002.reset();
      this.k799c5152b5aa7c33.reset();
      this.ka9f5a0695831ea13.reset();
      this.k5379b6621e9c005c.clear();
      this.k28cb26f18b57b12f = true;
   }

   private void k025aef885c27d22f(boolean var1) {
      this.k9c780734be0c983b();
      this.ka59f238ce8dc1f23.clear();
      this.kef6c466f1c7bfb2f.clear();
      this.kb19345b7f5e89750.clear();
      this.k5cf8ab2a60d064e2.clear();
      this.k9ab95f117409d14d.clear();
      this.k90938a2ff13b4793 = 0;
      this.k692804517be089db.clear();
      this.k14e8b961f94d7103.clear();
      this.k63137d046806e60c = null;
      this.kb87f679268335bcd = Long.MIN_VALUE;
      this.k9d85d3720c8ab890 = 3500.0;
      this.kefd3499b97103f75 = false;
      this.k701204b69cd1e3b2 = this.mc.field_1687;
      this.k6ffcd0bd70b5a2f2();
      if (var1) {
         if (this.k6ab271fe39c29040 == Long.MIN_VALUE) {
            this.k9d8e89040c18c0a2();
         }

         this.k22b04a099bcbbac0("joined a server");
      } else {
         this.k735c84209b640e1c.clear();
         this.k6ab271fe39c29040 = Long.MIN_VALUE;
         this.k732a29c04a2cded2 = Long.MIN_VALUE;
         this.k89c0686a174346e4 = true;
         this.k36ac91aa766acd33 = System.currentTimeMillis();
      }

      if (!var1 && this.mc.field_1687 != null) {
         IntArrayList var2 = new IntArrayList();

         for (class_1297 var4 : this.mc.field_1687.method_18112()) {
            int var5 = var4.method_5628();
            this.kde96c16c552adce0.add(var5);
            if (k5b46fd6054a810ef(var4)) {
               var2.add(var5);
            }
         }

         long var6 = k25b4e108d144c38d(var2);
         if (var6 != Long.MIN_VALUE) {
            this.k891d4ebdb4e51458 = var6;
            this.kff19685bbaf50d6a = System.currentTimeMillis();
            this.kd764923aa9582940(this.kff19685bbaf50d6a);
         }
      }
   }

   private void k22b04a099bcbbac0(String var1) {
      this.kce57636779142911 = true;
      this.k2060142a14f52ffa = System.currentTimeMillis();
      this.kaf535f61ea3b2d61 = Long.MIN_VALUE;
   }

   public void onPacket(class_2596<?> var1) {
      this.kb8523c7fe2c3027a(var1);
   }

   private void kb8523c7fe2c3027a(class_2596<?> var1) {
      if (var1 instanceof class_8042 var2) {
         for (class_2596 var4 : var2.method_48324()) {
            this.kb8523c7fe2c3027a(var4);
         }
      } else if (var1 instanceof class_2779 var5) {
         if (var5.method_11924()) {
            this.kde50ad962d39fe87 = System.currentTimeMillis();
            this.k63137d046806e60c = "moved to another server (advancements reset)";
         }
      } else if (var1 instanceof class_2724) {
         this.kde50ad962d39fe87 = System.currentTimeMillis();
         this.k63137d046806e60c = "respawned";
      } else if (var1 instanceof class_2672 var6) {
         if (this.k2e1a2da724de9a0e.size() < 4096) {
            this.k2e1a2da724de9a0e.offer(new long[]{var6.method_11523(), var6.method_11524(), System.currentTimeMillis()});
         }
      } else if (this.packetClues.getValue() && PacketClues.kf7a3ff42fed72de1(var1) && this.k5379b6621e9c005c.size() < 512) {
         this.k5379b6621e9c005c.offer(var1);
      }
   }

   public void onTick() {
      if (this.mc.field_1687 != null && this.mc.field_1724 != null) {
         for (class_1297 var2 : this.mc.field_1687.method_18112()) {
            if (var2 != this.mc.field_1724 && !this.kde96c16c552adce0.contains(var2.method_5628())) {
               this.k5df9946b9135caab(var2);
            }
         }

         long var20 = System.currentTimeMillis();
         this.kb9d39598b76c76e4(var20);
         this.k610266221b8526e2++;
         this.ke32a74289693cffe(var20);
         this.kdaa445509a4292d3(var20);
         class_5321 var3 = this.mc.field_1687.method_27983();
         if (this.k0bb19cfa57c4fd7f != null && !this.k0bb19cfa57c4fd7f.equals(var3)) {
            this.k7a53021c5799896d.clear();
            this.k5ab2d7dbc3fb5beb.clear();
            this.kd3ff86b1246275f4.clear();
            this.k24740568b31da231.clear();
            this.k89c0686a174346e4 = true;
            this.k83ada360a70ee704 = Integer.MIN_VALUE;
         }

         this.k0bb19cfa57c4fd7f = var3;
         int var4 = this.mc.field_1724.method_31477() >> 4;
         int var5 = this.mc.field_1724.method_31479() >> 4;
         double var6 = this.mc.field_1724.method_23317();
         double var8 = this.mc.field_1724.method_23321();
         double var10 = Double.isNaN(this.k1ee1e7144fd3a11d) ? 0.0 : Math.hypot(var6 - this.k1ee1e7144fd3a11d, var8 - this.k0bf0ad2fcb3dfebc);
         if (this.k1e7747944e7ed1c8 && var10 >= 64.0 || var10 >= 256.0) {
            this.kdb4177d888071868(var20);
         }

         this.k1ee1e7144fd3a11d = var6;
         this.k0bf0ad2fcb3dfebc = var8;
         if (var4 != this.k83ada360a70ee704 || var5 != this.kcab7781810164434) {
            this.k83ada360a70ee704 = var4;
            this.kcab7781810164434 = var5;
            this.k669676139b96f42a(var4, var5, var20);
         }

         if (this.kce57636779142911) {
            if (this.kaf535f61ea3b2d61 != Long.MIN_VALUE && var20 - this.kaf535f61ea3b2d61 >= 3000L) {
               this.k25b4e108d144c38d(var20, false);
            } else if (this.kaf535f61ea3b2d61 == Long.MIN_VALUE && var20 - this.k2060142a14f52ffa >= 15000L) {
               this.kce57636779142911 = false;
               this.k36ac91aa766acd33 = var20;
            }
         }

         while (!this.k24740568b31da231.isEmpty() && var20 - this.k24740568b31da231.peek().ke74b01967e1aff98 >= 600L) {
            this.k25b4e108d144c38d(this.k24740568b31da231.poll(), var20);
         }

         if (this.k6f40822e2d2e8570(var20)) {
            this.k28cb26f18b57b12f = true;
         }

         if (this.k28cb26f18b57b12f) {
            this.k28cb26f18b57b12f = false;
            this.kcb5e7d9d0dcb002c(var20);
         }

         this.ka6e3785b8bcc0ab5(var20);
         if (!this.kef6c466f1c7bfb2f.isEmpty()) {
            this.k2c2842d95cec1305(var20);
            this.ke165a0635f018869();
         }

         if (this.returnSurvey.getValue() && this.k799c5152b5aa7c33.ke0f7b1fc05225b4d()) {
            ArrayList var12 = new ArrayList();

            for (class_1297 var14 : this.mc.field_1687.method_18112()) {
               if (var14 instanceof class_1308 var15
                  && !(var15 instanceof class_1321 var16 && var16.method_6181() && var16.method_35057() == this.mc.field_1724)) {
                  var12.add(new ReturnSurvey.EntitySample(var15.method_5667(), var15.method_23317(), var15.method_23318(), var15.method_23321()));
               }
            }

            this.k799c5152b5aa7c33.k25b4e108d144c38d(var20, this.mc.field_1724.method_23317(), this.mc.field_1724.method_23321(), var12);
         }

         if (this.pinpoint.getValue()) {
            ArrayList<PinpointSolver.SolverArea> var21 = new ArrayList<>();
            Set<Integer> numbers = new HashSet<>();

            for (PlayerBypass.k7b55bd818482a504 var24 : this.kef6c466f1c7bfb2f) {
               if (!var24.kae2faefe09637cdb.isEmpty()) {
                  int var25 = var24.kae2faefe09637cdb.get(0).kcd30e112f589e2fc;
                  int var26 = var24.k2fc84399a686a1dc > 0 ? var24.k2fc84399a686a1dc : 1;
                  if (var24.k2fc84399a686a1dc > 0) {
                     numbers.add(var26);
                  }

                  ArrayList var17 = new ArrayList(var24.kae2faefe09637cdb.size());

                  for (PlayerBypass.k296b4af0b9b4518a var19 : var24.kae2faefe09637cdb) {
                     var17.add(
                        new PinpointSolver.Observation(var19.kcd30e112f589e2fc, var19.k10024f268a08dbdb, var19.k24bf9e512a3819de, var19.kafa65abbd6a33090)
                     );
                  }

                  var21.add(
                     new PinpointSolver.SolverArea(
                        var25, var26, var24.k6e867434561fe237, var24.kb08b8ea22dfcf917, var24.k0415c7c439e8baae, var24.k386d0ff108e41020, var17
                     )
                  );
               }
            }

            this.ka9f5a0695831ea13.kc4b0e6f0d3b3168a(this.surveySimDist.getValue().intValue(), this.k9d85d3720c8ab890);
            this.ka9f5a0695831ea13
               .k25b4e108d144c38d(var20, this.mc.field_1724.method_23317(), this.mc.field_1724.method_23321(), this.mc.field_1724.method_36454(), var21);
            if (this.k610266221b8526e2 % 20 == 0) {
               this.updateOdds(var20, var21, numbers);
            }

            PinpointSolver.SolverStatus var23 = this.ka9f5a0695831ea13.k5bcd181253fb76e3();
            if (var23 != null && var23.k8da28a46f421335b() && this.k5cf8ab2a60d064e2.add(var23.k796cd59dd468d311())) {
               this.kdcb3f3df8ead1caf();
            }
         }

         this.k853755fce9f0ba04(var20);
      }
   }

   private void k853755fce9f0ba04(long var1) {
      if (this.autoTP.getValue() && !this.kce57636779142911) {
         String var3 = this.menuItem.getValue() == null ? "" : this.menuItem.getValue().trim().toLowerCase(Locale.ROOT);
         if (!var3.isEmpty() && this.k1e7747944e7ed1c8 && this.mc.field_1755 instanceof class_465<?> var4 && var1 - this.k9b3ed325714cfcc9 >= 500L) {
            class_1703 var18 = var4.method_17577();

            for (class_1735 var7 : var18.field_7761) {
               class_1799 var8 = var7.method_7677();
               if (!var8.method_7960()) {
                  String var9 = var8.method_7964().getString().toLowerCase(Locale.ROOT);
                  if (var9.contains(var3)) {
                     this.k9b3ed325714cfcc9 = var1;
                     this.mc.field_1761.method_2906(var18.field_7763, var7.field_7874, 0, class_1713.field_7790, this.mc.field_1724);
                     return;
                  }
               }
            }
         }

         if (this.k1e7747944e7ed1c8) {
            long var16 = (long)(this.tPTimeout.getValue() * 1000.0);
            if (var1 - this.kc79f75c3ea0cd707 < var16) {
               return;
            }

            this.k1e7747944e7ed1c8 = false;
         }

         int var17 = this.maxRTPs.getValue().intValue();
         if ((var17 <= 0 || this.k4b0739f6a702f759 < var17) && this.k36ac91aa766acd33 != Long.MIN_VALUE) {
            boolean var19 = !this.kef6c466f1c7bfb2f.isEmpty() || !this.k14e8b961f94d7103.isEmpty();
            if (!var19 && this.mc.field_1724 != null) {
               double var20 = this.mc.field_1724.method_23317();
               double var24 = this.mc.field_1724.method_23321();

               for (long[] var11 : this.k9ab95f117409d14d) {
                  double var12 = var11[0] - var20;
                  double var14 = var11[1] - var24;
                  if (var12 * var12 + var14 * var14 <= 4000000.0) {
                     var19 = true;
                     break;
                  }
               }
            }

            if (!var19 && this.packetClues.getValue() && this.mc.field_1724 != null) {
               long var21 = (long)(this.memory.getValue() * 60000.0);
               List var25 = this.kd4d05fbdfbda8002
                  .k25b4e108d144c38d(
                     var1,
                     var21,
                     false,
                     true,
                     false,
                     2,
                     16,
                     this.mc.field_1724.method_23317(),
                     this.mc.field_1724.method_23318(),
                     this.mc.field_1724.method_23321()
                  );
               if (!var25.isEmpty()) {
                  var19 = true;
               }
            }

            if (!var19) {
               long var22 = (long)(this.tPDelay.getValue() * 1000.0);
               if (var1 - this.k36ac91aa766acd33 >= var22 && var1 - this.kc79f75c3ea0cd707 >= 4000L) {
                  this.k1e7747944e7ed1c8 = true;
                  this.kc79f75c3ea0cd707 = var1;
                  this.k4b0739f6a702f759++;
                  String var26 = this.tPCommand.getValue();
                  if (var26 != null && !var26.isBlank() && this.mc.method_1562() != null) {
                     String var27 = var26.trim();
                     if (var27.startsWith("/")) {
                        this.mc.method_1562().method_45730(var27.substring(1));
                     } else {
                        this.mc.method_1562().method_45729(var27);
                     }
                  }
               }
            } else {
               boolean var23 = !this.k14e8b961f94d7103.isEmpty()
                  || this.kef6c466f1c7bfb2f
                     .stream()
                     .anyMatch(var1x -> !var1x.kae2faefe09637cdb.isEmpty() && this.kb19345b7f5e89750.contains(var1x.kae2faefe09637cdb.get(0).kcd30e112f589e2fc));
               if (var23) {
                  this.kabf495db07a04b13("activity detected");
               }
            }
         }
      }
   }

   private void k5df9946b9135caab(class_1297 var1) {
      if (var1 != null && this.mc.field_1724 != null && var1 != this.mc.field_1724) {
         this.kb9d39598b76c76e4(System.currentTimeMillis());
         int var2 = var1.method_5628();
         if (this.kde96c16c552adce0.add(var2)) {
            if (this.kde96c16c552adce0.size() > 200000) {
               this.kde96c16c552adce0.clear();
            }

            if (!k5b46fd6054a810ef(var1)) {
               if (var1 instanceof class_1657 var3) {
                  this.k25b4e108d144c38d(var3, var2, System.currentTimeMillis());
               }
            } else {
               long var12 = System.currentTimeMillis();
               int var5 = (int)Math.floor(var1.method_23317()) >> 4;
               int var6 = (int)Math.floor(var1.method_23321()) >> 4;
               int var7 = Math.max(Math.abs(var5 - (this.mc.field_1724.method_31477() >> 4)), Math.abs(var6 - (this.mc.field_1724.method_31479() >> 4)));
               PlayerBypass.k998bfcea1778bc7d var8 = new PlayerBypass.k998bfcea1778bc7d(
                  var1,
                  var1.method_73183(),
                  var2,
                  class_1299.method_5890(var1.method_5864()).method_12832(),
                  var1.method_23317(),
                  var1.method_23318(),
                  var1.method_23321(),
                  var5,
                  var6,
                  var7,
                  var12,
                  var1 instanceof class_1569,
                  var1 instanceof class_1429
               );
               if (this.kce57636779142911) {
                  if (this.kaf535f61ea3b2d61 == Long.MIN_VALUE) {
                     this.kaf535f61ea3b2d61 = var12;
                  }

                  this.k76b0bff137bf76f7.add(var8);
               } else if (this.k891d4ebdb4e51458 == Long.MIN_VALUE) {
                  this.k891d4ebdb4e51458 = var2;
                  this.kff19685bbaf50d6a = var12;
                  this.kd764923aa9582940(var12);
                  this.kcb6b9f023338279c(var2);
               } else {
                  if (var2 > this.k891d4ebdb4e51458) {
                     double var9 = (var12 - this.kff19685bbaf50d6a) / 1000.0;
                     if (var2 - this.k891d4ebdb4e51458 > 30000.0 * var9 + 200000.0) {
                        boolean var11 = this.k12745edc7911a26d != Long.MIN_VALUE && Math.abs(var2 - this.k12745edc7911a26d) <= 300000L;
                        this.k12745edc7911a26d = var2;
                        if (!var11) {
                           return;
                        }

                        this.kaf7efd3ebc467976 = this.k808aab220b1ebe70 = Long.MIN_VALUE;
                     }

                     this.k891d4ebdb4e51458 = var2;
                     this.kff19685bbaf50d6a = var12;
                     this.kd764923aa9582940(var12);
                  }

                  this.k24740568b31da231.add(var8);
               }
            }
         }
      }
   }

   private void kb9d39598b76c76e4(long var1) {
      boolean var3 = this.k701204b69cd1e3b2 != null && this.mc.field_1687 != null && this.mc.field_1687 != this.k701204b69cd1e3b2;
      if (this.mc.field_1687 != null) {
         this.k701204b69cd1e3b2 = this.mc.field_1687;
      }

      if (this.k63137d046806e60c == null) {
         if (var3) {
            this.k25b4e108d144c38d(var1, "the world was replaced", true);
            this.k6ffcd0bd70b5a2f2();
         } else if (this.k610266221b8526e2 % 20 == 0 && this.kc77b89e6b456e717()) {
            this.k6ffcd0bd70b5a2f2();
         }
      } else {
         boolean var4 = var3 || this.kc77b89e6b456e717();
         if (var4 || var1 - this.kde50ad962d39fe87 >= 1500L) {
            String var5 = this.k63137d046806e60c;
            this.k63137d046806e60c = null;
            this.k25b4e108d144c38d(var1, var5, var4);
            this.k6ffcd0bd70b5a2f2();
         }
      }
   }

   private boolean kc77b89e6b456e717() {
      class_634 var1 = this.mc.method_1562();
      if (var1 != this.k87b1a9ed97ed7874) {
         return true;
      } else if (var1 == null) {
         return false;
      } else {
         class_163 var2 = var1.method_2869().method_53814();
         return this.k29ad93702a7d6a1c == null ? var2.method_715().iterator().hasNext() : var2.method_716(this.k3c611b8c2bb3c4f2) != this.k29ad93702a7d6a1c;
      }
   }

   private void k6ffcd0bd70b5a2f2() {
      this.k29ad93702a7d6a1c = null;
      this.k3c611b8c2bb3c4f2 = null;
      this.k87b1a9ed97ed7874 = this.mc.method_1562();
      if (this.k87b1a9ed97ed7874 != null) {
         Iterator var1 = this.k87b1a9ed97ed7874.method_2869().method_53814().method_715().iterator();
         if (var1.hasNext()) {
            class_8781 var2 = (class_8781)var1.next();
            this.k29ad93702a7d6a1c = var2;
            this.k3c611b8c2bb3c4f2 = var2.method_53649().comp_1919();
         }
      }
   }

   private void k25b4e108d144c38d(long var1, String var3, boolean var4) {
      if (this.kce57636779142911 && this.kaf535f61ea3b2d61 != Long.MIN_VALUE && var1 - this.kaf535f61ea3b2d61 >= 1500L) {
         this.k25b4e108d144c38d(var1, true);
      }

      if (!var4) {
         this.ka59f238ce8dc1f23.removeIf(var2 -> var1 - var2.kafa65abbd6a33090 < 3000L);
      }

      if (this.k891d4ebdb4e51458 != Long.MIN_VALUE) {
         this.k692804517be089db
            .addLast(
               new long[]{
                  this.ke7babde1346128bf == Long.MIN_VALUE ? this.k891d4ebdb4e51458 : Math.min(this.ke7babde1346128bf, this.k891d4ebdb4e51458),
                  this.k891d4ebdb4e51458,
                  this.kff19685bbaf50d6a
               }
            );

         while (this.k692804517be089db.size() > 4) {
            this.k692804517be089db.removeFirst();
         }
      }

      this.ke1373a911fd67a58();
      this.k9c780734be0c983b();
      this.k9d85d3720c8ab890 = 3500.0;
      this.kefd3499b97103f75 = false;
      this.k28cb26f18b57b12f = true;
      this.k22b04a099bcbbac0(var3);
   }

   private static boolean k25b4e108d144c38d(long[] var0, long var1, long var3) {
      return var3 - var0[2] > 300000L ? false : var1 >= var0[0] - 100000L && var1 <= var0[1] + 8000.0 * Math.max(0L, var3 - var0[2]) / 1000.0 + 200000.0;
   }

   private boolean k669676139b96f42a(long var1, long var3) {
      for (long[] var6 : this.k692804517be089db) {
         if (k25b4e108d144c38d(var6, var1, var3)) {
            return true;
         }
      }

      return false;
   }

   private void kdaa445509a4292d3(long var1) {
      class_2596 var3;
      if (this.packetClues.getValue() && this.mc.field_1687 != null && this.mc.field_1724 != null) {
         while ((var3 = this.k5379b6621e9c005c.poll()) != null) {
            PacketClues.PacketClue var4 = PacketClues.k25b4e108d144c38d(var3, this.mc.field_1687, this.mc.field_1724);
            if (var4 != null && var4.kf7f7172d66c8b70e() != ActivityClueTracker.ClueType.k2b27cb8b64fd4f97) {
               double var5 = var4.kf7a3ff42fed72de1() - this.mc.field_1724.method_23317();
               double var7 = var4.k9cce32cf63c58126() - this.mc.field_1724.method_23318();
               double var9 = var4.k4ebb98bebf91585e() - this.mc.field_1724.method_23321();
               if (!(var5 * var5 + var7 * var7 + var9 * var9 <= 20.25)) {
                  this.kd4d05fbdfbda8002
                     .k25b4e108d144c38d(
                        var1,
                        var4.kf7f7172d66c8b70e(),
                        var4.k00c2ef7d47089e2c(),
                        var4.kf7a3ff42fed72de1(),
                        var4.k9cce32cf63c58126(),
                        var4.k4ebb98bebf91585e(),
                        var4.k4dd3965dfd23c2d6()
                     );
               }
            }
         }
      } else {
         this.k5379b6621e9c005c.clear();
      }
   }

   private void ke32a74289693cffe(long var1) {
      while (true) {
         long[] var3 = this.k2e1a2da724de9a0e.poll();
         if (var3 == null) {
            return;
         }

         int var4 = (int)var3[0];
         int var5 = (int)var3[1];
         this.k25b4e108d144c38d(var4, var5, var1);
      }
   }

   private void k25b4e108d144c38d(int var1, int var2, long var3) {
      long var5 = kcb6b9f023338279c(var1, var2);
      long var7 = this.k7a53021c5799896d.get(var5);
      if (var7 != Long.MAX_VALUE) {
         long var9 = this.k5ab2d7dbc3fb5beb.get(var5);
         if (var9 == Long.MIN_VALUE) {
            return;
         }

         this.k5ab2d7dbc3fb5beb.remove(var5);
         if (var3 - var9 <= 300000L) {
            return;
         }
      }

      long var11;
      if (this.k89c0686a174346e4) {
         var11 = Long.MIN_VALUE;
      } else if (!this.kce57636779142911 && this.k891d4ebdb4e51458 != Long.MIN_VALUE) {
         var11 = this.k891d4ebdb4e51458;
      } else {
         var11 = -9223372036854775807L;
      }

      this.k7a53021c5799896d.put(var5, var11);
   }

   private void kdb4177d888071868(long var1) {
      this.k1e7747944e7ed1c8 = false;
      this.k36ac91aa766acd33 = Long.MIN_VALUE;
      this.k7a53021c5799896d.clear();
      this.k5ab2d7dbc3fb5beb.clear();
      this.k24740568b31da231.clear();
      this.k2e1a2da724de9a0e.clear();
      this.kde96c16c552adce0.clear();
      this.k891d4ebdb4e51458 = Long.MIN_VALUE;
      this.k83ada360a70ee704 = Integer.MIN_VALUE;
      this.k89c0686a174346e4 = false;
      this.kce57636779142911 = true;
      this.k2060142a14f52ffa = var1;
      this.kaf535f61ea3b2d61 = Long.MIN_VALUE;
      this.k76b0bff137bf76f7.clear();
      this.k1c4e4f22edcc5413();
   }

   private void k1c4e4f22edcc5413() {
      this.forgetOdds();
      this.ka59f238ce8dc1f23.clear();
      this.kef6c466f1c7bfb2f.clear();
      this.k14e8b961f94d7103.clear();
      this.k9ab95f117409d14d.clear();
      this.k5cf8ab2a60d064e2.clear();
      this.kb19345b7f5e89750.clear();
      this.kd4d05fbdfbda8002.reset();
      this.k799c5152b5aa7c33.reset();
      this.ka9f5a0695831ea13.reset();
      this.k5379b6621e9c005c.clear();
      this.k90938a2ff13b4793 = 0;
      if (this.k2ef3591b4a28f2c4) {
         this.k2ef3591b4a28f2c4 = false;
         this.autoTP.set(true);
         if (this.chat.getValue()) {
            this.chatLine("[Player Finder] Auto TP re-armed after teleport.");
         }
      }
   }

   private void k669676139b96f42a(int var1, int var2, long var3) {
      for (int var5 = -13; var5 <= 13; var5++) {
         for (int var6 = -13; var6 <= 13; var6++) {
            long var7 = kcb6b9f023338279c(var1 + var5, var2 + var6);
            long var9 = this.k7a53021c5799896d.get(var7);
            if (var9 != Long.MAX_VALUE) {
               long var11 = this.k5ab2d7dbc3fb5beb.get(var7);
               if (var11 == Long.MIN_VALUE) {
                  continue;
               }

               this.k5ab2d7dbc3fb5beb.remove(var7);
               if (var3 - var11 <= 300000L) {
                  continue;
               }
            }

            long var17;
            if (this.k89c0686a174346e4) {
               var17 = Long.MIN_VALUE;
            } else if (!this.kce57636779142911 && this.k891d4ebdb4e51458 != Long.MIN_VALUE) {
               var17 = this.k891d4ebdb4e51458;
            } else {
               var17 = -9223372036854775807L;
            }

            this.k7a53021c5799896d.put(var7, var17);
         }
      }

      this.k89c0686a174346e4 = false;
      ObjectIterator var13 = this.k7a53021c5799896d.long2LongEntrySet().fastIterator();

      while (var13.hasNext()) {
         it.unimi.dsi.fastutil.longs.Long2LongMap.Entry var14 = (it.unimi.dsi.fastutil.longs.Long2LongMap.Entry)var13.next();
         long var15 = var14.getLongKey();
         int var16 = Math.max(Math.abs(k437ccd063f2f3362(var15) - var1), Math.abs(k445440e9f160f286(var15) - var2));
         if (var16 > 15) {
            long var10 = this.k5ab2d7dbc3fb5beb.get(var15);
            if (var10 == Long.MIN_VALUE) {
               this.k5ab2d7dbc3fb5beb.put(var15, var3);
            } else if (var3 - var10 > 300000L) {
               var13.remove();
               this.k5ab2d7dbc3fb5beb.remove(var15);
            }
         }
      }
   }

   private void kcb6b9f023338279c(long var1) {
      ObjectIterator var3 = this.k7a53021c5799896d.long2LongEntrySet().iterator();

      while (var3.hasNext()) {
         it.unimi.dsi.fastutil.longs.Long2LongMap.Entry var4 = (it.unimi.dsi.fastutil.longs.Long2LongMap.Entry)var3.next();
         if (var4.getLongValue() == -9223372036854775807L) {
            var4.setValue(var1);
         }
      }
   }

   private void k25b4e108d144c38d(long var1, boolean var3) {
      this.kce57636779142911 = false;
      this.k36ac91aa766acd33 = var1;
      this.k1e7747944e7ed1c8 = false;
      if (!this.k76b0bff137bf76f7.isEmpty()) {
         class_1937 var4 = this.k76b0bff137bf76f7.get(this.k76b0bff137bf76f7.size() - 1).k71982c1e51dab53a;
         this.k76b0bff137bf76f7.removeIf(var2 -> var2.k71982c1e51dab53a != var4 || !var3 && var2.kb55b18d7f38c8aa0.method_31481());
         Iterator var5 = this.k692804517be089db.iterator();

         while (var5.hasNext()) {
            long[] var6 = (long[])var5.next();
            int var7 = 0;

            for (PlayerBypass.k998bfcea1778bc7d var9 : this.k76b0bff137bf76f7) {
               if (k25b4e108d144c38d(var6, var9.k3c6672c34ca5887c, var9.ke74b01967e1aff98)) {
                  var7++;
               }
            }

            if (var7 != 0) {
               if (var7 * 5 >= this.k76b0bff137bf76f7.size() * 3) {
                  var5.remove();
               } else {
                  this.k76b0bff137bf76f7.removeIf(var1x -> k25b4e108d144c38d(var6, var1x.k3c6672c34ca5887c, var1x.ke74b01967e1aff98));
               }
            }
         }

         IntArrayList var17 = new IntArrayList();

         for (PlayerBypass.k998bfcea1778bc7d var20 : this.k76b0bff137bf76f7) {
            var17.add(var20.k3c6672c34ca5887c);
         }

         long var19 = k25b4e108d144c38d(var17);
         if (var19 == Long.MIN_VALUE) {
            this.k76b0bff137bf76f7.clear();
            this.kcb6b9f023338279c(Long.MIN_VALUE);
         } else {
            long var21 = var19;

            for (int var11 = var17.size() - 1; var11 >= 0; var11--) {
               int var12 = var17.getInt(var11);
               if (var12 <= var19) {
                  if (var21 - var12 > 20000L) {
                     break;
                  }

                  var21 = var12;
               }
            }

            this.k891d4ebdb4e51458 = var19;
            this.kff19685bbaf50d6a = var1;
            this.ke7babde1346128bf = var21;
            this.kd764923aa9582940(var1);
            boolean var22 = this.k732a29c04a2cded2 != Long.MIN_VALUE
               && this.k6ab271fe39c29040 != Long.MIN_VALUE
               && var1 - this.k6ab271fe39c29040 <= 300000L
               && var19 >= this.k732a29c04a2cded2 - 50000L
               && var19 <= this.k732a29c04a2cded2 + 30000.0 * ((var1 - this.k67d27c8b449b247c) / 1000.0) + 200000.0;
            long var23 = var21;
            ObjectIterator var14 = this.k7a53021c5799896d.long2LongEntrySet().iterator();

            while (var14.hasNext()) {
               it.unimi.dsi.fastutil.longs.Long2LongMap.Entry var15 = (it.unimi.dsi.fastutil.longs.Long2LongMap.Entry)var14.next();
               if (var15.getLongValue() == -9223372036854775807L) {
                  var15.setValue(var22 && this.k735c84209b640e1c.contains(var15.getLongKey()) ? Long.MIN_VALUE : var23);
               }
            }

            this.k1cb89d1a8bf43c2b = true;

            for (PlayerBypass.k998bfcea1778bc7d var16 : this.k76b0bff137bf76f7) {
               if (var16.k3c6672c34ca5887c <= var19) {
                  this.k25b4e108d144c38d(var16, var1);
               }
            }

            this.k1cb89d1a8bf43c2b = false;
            this.kb87f679268335bcd = var1;
            this.k76b0bff137bf76f7.clear();
         }
      }
   }

   private void k25b4e108d144c38d(PlayerBypass.k998bfcea1778bc7d var1, long var2) {
      class_1297 var4 = var1.kb55b18d7f38c8aa0;
      if (!(var4 instanceof class_1321 var5 && var5.method_6181() && var5.method_35057() == this.mc.field_1724)) {
         if (!this.k1cb89d1a8bf43c2b) {
            if (var1.k71982c1e51dab53a != this.mc.field_1687) {
               return;
            }

            if (this.k669676139b96f42a(var1.k3c6672c34ca5887c, var1.ke74b01967e1aff98)) {
               return;
            }
         }

         long var6 = this.k7a53021c5799896d.get(kcb6b9f023338279c(var1.k15f9f93642f99441, var1.k11fb41ea0cf6462a));
         if (var6 != Long.MAX_VALUE && var6 != Long.MIN_VALUE && var6 != -9223372036854775807L) {
            int var8 = var1.kad84eed3014d8786 ? 5 : 2;
            long var9 = var6;

            for (int var11 = -var8; var11 <= var8; var11++) {
               for (int var12 = -var8; var12 <= var8; var12++) {
                  long var13 = this.k7a53021c5799896d.get(kcb6b9f023338279c(var1.k15f9f93642f99441 + var11, var1.k11fb41ea0cf6462a + var12));
                  if (var13 != Long.MAX_VALUE && var13 != Long.MIN_VALUE && var13 != -9223372036854775807L && var13 < var9) {
                     var9 = var13;
                  }
               }
            }

            long var16 = var9 - var1.k3c6672c34ca5887c;
            double var17 = var16 / this.k9d85d3720c8ab890;
            if (this.debugLogs.getValue()) {
               String var15 = var17 > 0.0 ? k76aadcefad62e259(var17) : "0s";
               this.chatLine(
                  "§7[PB Test] §f" + var4.method_5477().getString() + " §eage=" + var15 + " §8(diff=" + var16 + ", id=" + var1.k3c6672c34ca5887c + ")"
               );
            }

            if (this.pinpoint.getValue() && var16 > 0L && var17 >= 3.0 && (this.kefd3499b97103f75 || var16 >= 8000L)) {
               this.ka9f5a0695831ea13
                  .k25b4e108d144c38d(new PinpointSolver.Observation(var1.k3c6672c34ca5887c, var1.k15f9f93642f99441, var1.k11fb41ea0cf6462a, var2));
            }

            if (!(var17 >= this.minAge.getValue()) || !this.kefd3499b97103f75 && var16 < 25000L) {
               if (var1.k3c6672c34ca5887c >= var6
                  && var1.k12350058bc06280a
                  && var1.k27269d36dc0931a4 >= 5
                  && !(var4 instanceof class_1429 var18 && var18.method_6109())) {
                  this.kb87f679268335bcd = var2;
                  if (this.kd3ff86b1246275f4.size() >= 6000) {
                     this.kdd9e219e9e035cd9(var2);
                  }

                  this.kd3ff86b1246275f4.put(kcb6b9f023338279c(var1.k15f9f93642f99441, var1.k11fb41ea0cf6462a), var2);
                  if (!this.kef6c466f1c7bfb2f.isEmpty()) {
                     this.k28cb26f18b57b12f = true;
                  }
               } else if (var1.k3c6672c34ca5887c >= var6) {
                  this.kb87f679268335bcd = var2;
               }
            } else {
               if (this.ka59f238ce8dc1f23.size() >= 600) {
                  this.ka59f238ce8dc1f23.removeFirst();
               }

               this.ka59f238ce8dc1f23
                  .add(
                     new PlayerBypass.k296b4af0b9b4518a(
                        var1.k3c6672c34ca5887c,
                        var1.k36619581805d488c,
                        var1.k889432e521c84f48,
                        var1.k1892b5005c3807a9,
                        var1.k347e9d667d0d6dee,
                        var1.k15f9f93642f99441,
                        var1.k11fb41ea0cf6462a,
                        var16,
                        var17,
                        this.kefd3499b97103f75,
                        var2
                     )
                  );
               this.ka9f5a0695831ea13
                  .k25b4e108d144c38d(new PinpointSolver.Observation(var1.k3c6672c34ca5887c, var1.k15f9f93642f99441, var1.k11fb41ea0cf6462a, var2));
               this.k28cb26f18b57b12f = true;
            }
         }
      }
   }

   private boolean k6f40822e2d2e8570(long var1) {
      long var3 = this.memory.getValue().longValue() * 60000L;
      boolean var5 = this.ka59f238ce8dc1f23.removeIf(var4 -> var1 - var4.kafa65abbd6a33090 > var3);
      if (this.k610266221b8526e2 % 20 == 0
         && this.kd3ff86b1246275f4.long2LongEntrySet().removeIf(var4 -> var1 - var4.getLongValue() > var3)
         && !this.kef6c466f1c7bfb2f.isEmpty()) {
         var5 = true;
      }

      return var5;
   }

   private void kdd9e219e9e035cd9(long var1) {
      long var3 = this.memory.getValue().longValue() * 60000L;
      this.kd3ff86b1246275f4.long2LongEntrySet().removeIf(var4 -> var1 - var4.getLongValue() > var3);
      if (this.kd3ff86b1246275f4.size() >= 4500) {
         long[] var5 = this.kd3ff86b1246275f4.values().toLongArray();
         Arrays.sort(var5);
         long var6 = var5[var5.length / 2];
         this.kd3ff86b1246275f4.long2LongEntrySet().removeIf(var2 -> var2.getLongValue() < var6);
         if (!this.kef6c466f1c7bfb2f.isEmpty()) {
            this.k28cb26f18b57b12f = true;
         }
      }
   }

   private void kcb5e7d9d0dcb002c(long var1) {
      this.kef6c466f1c7bfb2f.clear();
      byte var3 = 20;

      for (PlayerBypass.k296b4af0b9b4518a var5 : this.ka59f238ce8dc1f23) {
         PlayerBypass.k7b55bd818482a504 var6 = null;

         for (PlayerBypass.k7b55bd818482a504 var8 : this.kef6c466f1c7bfb2f) {
            if (Math.max(var8.k984879329fe7c76c, var5.k10024f268a08dbdb) - Math.min(var8.k7711452be5ac920b, var5.k10024f268a08dbdb) <= 20
               && Math.max(var8.k110b13c3a3a2275b, var5.k24bf9e512a3819de) - Math.min(var8.k440052d650f9e3e5, var5.k24bf9e512a3819de) <= 20) {
               var6 = var8;
               break;
            }
         }

         if (var6 == null) {
            var6 = new PlayerBypass.k7b55bd818482a504();
            var6.k7711452be5ac920b = var6.k984879329fe7c76c = var5.k10024f268a08dbdb;
            var6.k440052d650f9e3e5 = var6.k110b13c3a3a2275b = var5.k24bf9e512a3819de;
            this.kef6c466f1c7bfb2f.add(var6);
         }

         var6.kae2faefe09637cdb.add(var5);
         var6.k7711452be5ac920b = Math.min(var6.k7711452be5ac920b, var5.k10024f268a08dbdb);
         var6.k984879329fe7c76c = Math.max(var6.k984879329fe7c76c, var5.k10024f268a08dbdb);
         var6.k440052d650f9e3e5 = Math.min(var6.k440052d650f9e3e5, var5.k24bf9e512a3819de);
         var6.k110b13c3a3a2275b = Math.max(var6.k110b13c3a3a2275b, var5.k24bf9e512a3819de);
         var6.k06b5022ac97a36bb = Math.min(var6.k06b5022ac97a36bb, var5.kafa65abbd6a33090);
         var6.k386d0ff108e41020 = Math.max(var6.k386d0ff108e41020, var5.kafa65abbd6a33090);
         var6.k3bb58b35149d17ab = Math.max(var6.k3bb58b35149d17ab, var5.k508efeda7449984c);
         var6.kd927d980e4b26622 = var6.kd927d980e4b26622 | var5.kd927d980e4b26622;
         if (var5.kd927d980e4b26622) {
            long var11 = var5.kafa65abbd6a33090 - Math.round(var5.k508efeda7449984c * 1000.0);
            var6.k463b26f9ba4ecfc3 = var6.k463b26f9ba4ecfc3 == Long.MIN_VALUE ? var11 : Math.min(var6.k463b26f9ba4ecfc3, var11);
         }
      }

      for (PlayerBypass.k7b55bd818482a504 var10 : this.kef6c466f1c7bfb2f) {
         this.k25b4e108d144c38d(var10, var1);
      }
   }

   private void k25b4e108d144c38d(PlayerBypass.k7b55bd818482a504 var1, long var2) {
      int var4 = var1.k984879329fe7c76c - 10;
      int var5 = var1.k7711452be5ac920b + 10;
      int var6 = var1.k110b13c3a3a2275b - 10;
      int var7 = var1.k440052d650f9e3e5 + 10;
      int var8 = var5 - var4 + 1;
      int var9 = var7 - var6 + 1;
      int var10 = 0;
      int var11 = Math.max(1, this.kd3ff86b1246275f4.size());
      int[] var12 = new int[var11];
      int[] var13 = new int[var11];
      int[] var14 = new int[var11];
      ObjectIterator var15 = this.kd3ff86b1246275f4.long2LongEntrySet().iterator();

      while (var15.hasNext()) {
         it.unimi.dsi.fastutil.longs.Long2LongMap.Entry var16 = (it.unimi.dsi.fastutil.longs.Long2LongMap.Entry)var15.next();
         long var17 = var16.getLongValue();
         if (var17 >= var1.k463b26f9ba4ecfc3) {
            int var19 = k437ccd063f2f3362(var16.getLongKey());
            int var20 = k445440e9f160f286(var16.getLongKey());
            if (GridOverlap.k25b4e108d144c38d(var4, var6, var8, var9, var19, var20, 8)) {
               var12[var10] = var19;
               var13[var10] = var20;
               var14[var10] = var2 - var17 <= 300000L ? 2 : 1;
               var10++;
            }
         }
      }

      int[] var40 = GridOverlap.k25b4e108d144c38d(var4, var6, var8, var9, var12, var13, var14, var10, 8);
      int var41 = Integer.MAX_VALUE;

      for (int var21 : var40) {
         var41 = Math.min(var41, var21);
      }

      var1.kf5bd553d8af2419d = var10;
      var1.k249274942a8636cb.clear();
      double var42 = 0.0;
      double var45 = 0.0;

      for (int var22 = 0; var22 < var9; var22++) {
         for (int var23 = 0; var23 < var8; var23++) {
            if (var40[var23 + var22 * var8] == var41) {
               var1.k249274942a8636cb.add(kcb6b9f023338279c(var4 + var23, var6 + var22));
               var42 += var4 + var23 + 0.5;
               var45 += var6 + var22 + 0.5;
            }
         }
      }

      int var46 = var1.k249274942a8636cb.size();
      var1.k60fa336a4f2aebb3 = var46;
      double var47 = var42 / var46;
      double var25 = var45 / var46;
      int var27 = (int)Math.floor(var47);
      int var28 = (int)Math.floor(var25);
      if (var27 < var4 || var27 > var5 || var28 < var6 || var28 > var7 || var40[var27 - var4 + (var28 - var6) * var8] != var41) {
         double var29 = Double.MAX_VALUE;

         for (int var31 = 0; var31 < var46; var31++) {
            long var32 = var1.k249274942a8636cb.getLong(var31);
            double var34 = k437ccd063f2f3362(var32) + 0.5 - var47;
            double var36 = k445440e9f160f286(var32) + 0.5 - var25;
            double var38 = var34 * var34 + var36 * var36;
            if (var38 < var29) {
               var29 = var38;
               var27 = k437ccd063f2f3362(var32);
               var28 = k445440e9f160f286(var32);
            }
         }

         var47 = var27 + 0.5;
         var25 = var28 + 0.5;
      }

      var1.k5d68fded4987b41e = var27;
      var1.k1f4ee685f23cd317 = var28;
      var1.k6e867434561fe237 = var47 * 16.0;
      var1.kb08b8ea22dfcf917 = var25 * 16.0;
      int var48 = 0;

      for (int var30 = 0; var30 < var46; var30++) {
         long var49 = var1.k249274942a8636cb.getLong(var30);
         var48 = Math.max(var48, (int)Math.ceil(Math.max(Math.abs(k437ccd063f2f3362(var49) + 0.5 - var47), Math.abs(k445440e9f160f286(var49) + 0.5 - var25))));
      }

      var1.k0415c7c439e8baae = Math.max(2, var48);
   }

   private void k2c2842d95cec1305(long var1) {
      for (PlayerBypass.k7b55bd818482a504 var4 : this.kef6c466f1c7bfb2f) {
         if (!var4.kae2faefe09637cdb.isEmpty()) {
            int var5 = var4.kae2faefe09637cdb.get(0).kcd30e112f589e2fc;
            if (this.kb19345b7f5e89750.contains(var5)) {
               this.k669676139b96f42a(var4, var1);
            } else if ((var4.kae2faefe09637cdb.size() >= this.minSigns.getValue().intValue() || !(var4.k3bb58b35149d17ab < 120.0))
               && var1 - var4.k06b5022ac97a36bb >= 500L
               && (var4.k06b5022ac97a36bb <= this.kb87f679268335bcd || var1 - var4.k06b5022ac97a36bb >= 20000L)) {
               this.kb19345b7f5e89750.add(var5);
               int var6 = (int)Math.round(var4.k6e867434561fe237);
               int var7 = (int)Math.round(var4.kb08b8ea22dfcf917);
               if (this.returnSurvey.getValue()
                  && (
                     this.k799c5152b5aa7c33.kc0e0c2b73791361a() == ReturnSurvey.Phase.k2568cf1ce132c448
                        || this.k799c5152b5aa7c33.kc0e0c2b73791361a() == ReturnSurvey.Phase.k2fdc1d6f37688da3
                  )) {
                  ArrayList var8 = new ArrayList(var4.k249274942a8636cb.size());

                  for (int var9 = 0; var9 < var4.k249274942a8636cb.size(); var9++) {
                     long var10 = var4.k249274942a8636cb.getLong(var9);
                     var8.add(new ReturnSurvey.Cell(k437ccd063f2f3362(var10), k445440e9f160f286(var10)));
                  }

                  this.k799c5152b5aa7c33
                     .k25b4e108d144c38d(
                        var1,
                        var4.k6e867434561fe237,
                        var4.kb08b8ea22dfcf917,
                        var8,
                        new ReturnSurvey.SurveyConfig(this.surveySimDist.getValue().intValue(), 48, (long)(this.surveyAway.getValue() * 1000.0), 3.0)
                     );
               }

               if (this.ke6deea22ac6e338b(var6, var7, var1) != null) {
                  this.k669676139b96f42a(var4, var1);
               } else {
                  var4.k2fc84399a686a1dc = ++this.k90938a2ff13b4793;
                  this.k9ab95f117409d14d.add(new long[]{var6, var7, var1, var4.k60fa336a4f2aebb3, var4.k0415c7c439e8baae, var1, var4.k2fc84399a686a1dc});
                  ChunkOdds.Odds first = this.firstOdds(var1, var4);
                  int atX = var6;
                  int atZ = var7;
                  if (first != null) {
                     this.odds.put(var4.k2fc84399a686a1dc, first);
                     atX = first.bestX() * 16 + 8;
                     atZ = first.bestZ() * 16 + 8;
                  }

                  String var12 = "Find "
                     + var4.k2fc84399a686a1dc
                     + ": player in this area, around "
                     + atX
                     + ", "
                     + atZ
                     + "."
                     + (var4.kd927d980e4b26622 ? " Here for at least " + k76aadcefad62e259(var4.k3bb58b35149d17ab) + "." : "")
                     + " The marked 3x3 chunks are the best guess. Fly to the green line to make it surer, it turns bright when it is.";
                  if (this.chat.getValue()) {
                     this.chatLine("§d[Player Finder]§r " + var12);
                  }

                  if (this.popUp.getValue()) {
                     this.alert("Player Activity Detected", "around " + atX + ", " + atZ);
                  }

                  this.kdcb3f3df8ead1caf();
                  this.kabf495db07a04b13("find #" + var4.k2fc84399a686a1dc);
                  AutoRtp.found(atX, atZ);
               }
            }
         }
      }
   }

   private void k669676139b96f42a(PlayerBypass.k7b55bd818482a504 var1, long var2) {
      int var4 = (int)Math.round(var1.k6e867434561fe237);
      int var5 = (int)Math.round(var1.kb08b8ea22dfcf917);
      long[] var6 = this.ke6deea22ac6e338b(var4, var5, var2);
      if (var6 != null) {
         var6[2] = var2;
         var1.k2fc84399a686a1dc = (int)var6[6];
         long var7 = var6[4];
         boolean var9 = var1.k60fa336a4f2aebb3 * 2L <= var6[3] || var1.k0415c7c439e8baae <= var7 - (var7 <= 3L ? 1 : 2);
         if (var9 && var2 - var6[5] >= 8000L) {
            var6[0] = var4;
            var6[1] = var5;
            var6[3] = var1.k60fa336a4f2aebb3;
            var6[4] = var1.k0415c7c439e8baae;
            var6[5] = var2;
         }
      }
   }

   private long[] ke6deea22ac6e338b(int var1, int var2, long var3) {
      long var5 = this.memory.getValue().longValue() * 60000L;
      this.k9ab95f117409d14d.removeIf(var4 -> var3 - var4[2] > var5);

      for (long[] var8 : this.k9ab95f117409d14d) {
         if (Math.abs(var8[0] - var1) <= 96L && Math.abs(var8[1] - var2) <= 96L) {
            return var8;
         }
      }

      return null;
   }

   private void kdcb3f3df8ead1caf() {
      if (this.sound.getValue() && this.mc.method_1483() != null) {
         this.mc.method_1483().method_4873(class_1109.method_4757(class_3417.field_14627, 1.0F, 1.0F));
      }
   }

   private void kabf495db07a04b13(String var1) {
      if (this.stopOnFind.getValue() && this.autoTP.getValue()) {
         this.autoTP.set(false);
         this.k2ef3591b4a28f2c4 = true;
         this.k1e7747944e7ed1c8 = false;
         if (this.chat.getValue()) {
            this.chatLine("§d[Player Finder]§r Auto TP stopped (" + var1 + ").");
         }
      }
   }

   private void k25b4e108d144c38d(class_1657 var1, int var2, long var3) {
      PlayerBypass.kcc5f463d48c761a7 var5 = null;

      for (PlayerBypass.kcc5f463d48c761a7 var7 : this.k14e8b961f94d7103) {
         if (var7.k7543b47f2d8e7e29 == var2) {
            var5 = var7;
            break;
         }
      }

      if (var5 == null) {
         if (this.k14e8b961f94d7103.size() >= 64) {
            this.k14e8b961f94d7103.remove(0);
         }

         var5 = new PlayerBypass.kcc5f463d48c761a7(var2, var1.method_5477().getString());
         var5.k77cf1ca386bccf75 = var3;
         this.k14e8b961f94d7103.add(var5);
         this.kdcb3f3df8ead1caf();
         this.kabf495db07a04b13("player sighted: " + var5.kc55430f6305ceaba);
      }

      var5.kb55b18d7f38c8aa0 = var1;
      var5.k4aacae030a725ba6 = false;
      var5.kcd57e36f5d27b38e = var1.method_23317();
      var5.kd454f1f11b2760b5 = var1.method_23318();
      var5.kbd681d9f2d31533b = var1.method_23321();
      var5.kda725211ff5f7f5a = var3;
   }

   private void ka6e3785b8bcc0ab5(long var1) {
      long var3 = this.memory.getValue().longValue() * 60000L;
      Iterator var5 = this.k14e8b961f94d7103.iterator();

      while (var5.hasNext()) {
         PlayerBypass.kcc5f463d48c761a7 var6 = (PlayerBypass.kcc5f463d48c761a7)var5.next();
         if (var6.k4aacae030a725ba6) {
            if (var1 - var6.kda725211ff5f7f5a > var3) {
               var5.remove();
            }
         } else if (!var6.kb55b18d7f38c8aa0.method_31481() && var6.kb55b18d7f38c8aa0.method_73183() == this.mc.field_1687) {
            var6.kcd57e36f5d27b38e = var6.kb55b18d7f38c8aa0.method_23317();
            var6.kd454f1f11b2760b5 = var6.kb55b18d7f38c8aa0.method_23318();
            var6.kbd681d9f2d31533b = var6.kb55b18d7f38c8aa0.method_23321();
            var6.kda725211ff5f7f5a = var1;
         } else {
            var6.k4aacae030a725ba6 = true;
         }
      }
   }

   private void ke165a0635f018869() {
      for (PlayerBypass.kcc5f463d48c761a7 var2 : this.k14e8b961f94d7103) {
         if (!var2.kbc8cb114f83e429b) {
            int var3 = (int)Math.floor(var2.kcd57e36f5d27b38e) >> 4;
            int var4 = (int)Math.floor(var2.kbd681d9f2d31533b) >> 4;

            for (PlayerBypass.k7b55bd818482a504 var6 : this.kef6c466f1c7bfb2f) {
               if (this.kb19345b7f5e89750.contains(var6.kae2faefe09637cdb.get(0).kcd30e112f589e2fc)
                  && var3 >= var6.k7711452be5ac920b - 10
                  && var3 <= var6.k984879329fe7c76c + 10
                  && var4 >= var6.k440052d650f9e3e5 - 10
                  && var4 <= var6.k110b13c3a3a2275b + 10) {
                  var2.kbc8cb114f83e429b = true;
                  String var7 = "A player showed up in that area: "
                     + var2.kc55430f6305ceaba
                     + " at "
                     + (int)Math.floor(var2.kcd57e36f5d27b38e)
                     + ", "
                     + (int)Math.floor(var2.kd454f1f11b2760b5)
                     + ", "
                     + (int)Math.floor(var2.kbd681d9f2d31533b)
                     + (var2.k4aacae030a725ba6 ? " (out of view again)." : ".");
                  if (this.chat.getValue()) {
                     this.chatLine("§d[Player Finder]§r " + var7);
                  }
                  break;
               }
            }
         }
      }
   }

   private void kd764923aa9582940(long var1) {
      if (this.kaf7efd3ebc467976 == Long.MIN_VALUE) {
         this.k4f4ecdc0acdbd8c0 = this.k06d1dfd9bff4a194 = this.k891d4ebdb4e51458;
         this.kaf7efd3ebc467976 = this.k808aab220b1ebe70 = var1;
      } else {
         if (var1 - this.kaf7efd3ebc467976 >= 45000L) {
            double var3 = (this.k891d4ebdb4e51458 - this.k4f4ecdc0acdbd8c0) / ((var1 - this.kaf7efd3ebc467976) / 1000.0);
            if (var3 >= 150.0 && var3 <= 12000.0) {
               this.k9d85d3720c8ab890 = var3;
               this.kefd3499b97103f75 = true;
            }
         }

         if (var1 - this.k808aab220b1ebe70 >= 90000L) {
            if (var1 - this.kaf7efd3ebc467976 >= 180000L) {
               this.k4f4ecdc0acdbd8c0 = this.k06d1dfd9bff4a194;
               this.kaf7efd3ebc467976 = this.k808aab220b1ebe70;
            }

            this.k06d1dfd9bff4a194 = this.k891d4ebdb4e51458;
            this.k808aab220b1ebe70 = var1;
         }
      }
   }

   private void ke1373a911fd67a58() {
      if (!this.k7a53021c5799896d.isEmpty() && this.k891d4ebdb4e51458 != Long.MIN_VALUE) {
         this.k735c84209b640e1c.clear();
         ObjectIterator var1 = this.k7a53021c5799896d.long2LongEntrySet().iterator();

         while (var1.hasNext()) {
            long var2 = ((it.unimi.dsi.fastutil.longs.Long2LongMap.Entry)var1.next()).getLongKey();
            if (this.k5ab2d7dbc3fb5beb.get(var2) == Long.MIN_VALUE) {
               this.k735c84209b640e1c.add(var2);
            }
         }

         this.k6ab271fe39c29040 = System.currentTimeMillis();
         this.k732a29c04a2cded2 = this.k891d4ebdb4e51458;
         this.k67d27c8b449b247c = this.kff19685bbaf50d6a;
      }
   }

   private void k23976efc92f21408() {
      if (this.k6ab271fe39c29040 != Long.MIN_VALUE && this.k732a29c04a2cded2 != Long.MIN_VALUE) {
         try {
            File var1 = new File(this.mc.field_1697, "vice-player-bypass-held.txt");
            StringBuilder var2 = new StringBuilder();
            var2.append(this.k6ab271fe39c29040).append(' ').append(this.k732a29c04a2cded2).append(' ').append(this.k67d27c8b449b247c).append('\n');
            LongIterator var3 = this.k735c84209b640e1c.iterator();

            while (var3.hasNext()) {
               var2.append(var3.nextLong()).append(' ');
            }

            Files.writeString(var1.toPath(), var2.toString());
         } catch (Throwable var4) {
         }
      }
   }

   private void k9d8e89040c18c0a2() {
      try {
         File var1 = new File(this.mc.field_1697, "vice-player-bypass-held.txt");
         if (!var1.exists()) {
            return;
         }

         String[] var2 = Files.readString(var1.toPath()).split("\n", 2);
         String[] var3 = var2[0].trim().split(" ");
         long var4 = Long.parseLong(var3[0]);
         if (System.currentTimeMillis() - var4 > 300000L) {
            return;
         }

         this.k735c84209b640e1c.clear();
         if (var2.length > 1) {
            for (String var9 : var2[1].trim().split(" ")) {
               if (!var9.isEmpty()) {
                  this.k735c84209b640e1c.add(Long.parseLong(var9));
               }
            }
         }

         this.k6ab271fe39c29040 = var4;
         this.k732a29c04a2cded2 = Long.parseLong(var3[1]);
         this.k67d27c8b449b247c = Long.parseLong(var3[2]);
      } catch (Throwable var10) {
      }
   }

   private static boolean k5b46fd6054a810ef(class_1297 var0) {
      int var1 = var0.method_5628();
      if (var1 > 0 && var1 < 1500000000) {
         return !(var0 instanceof class_1657) && !(var0 instanceof class_1531)
            ? var0 instanceof class_1309 || var0 instanceof class_1530 || var0 instanceof class_8836 || var0 instanceof class_1511
            : false;
      } else {
         return false;
      }
   }

   private static long k25b4e108d144c38d(IntArrayList var0) {
      if (var0.isEmpty()) {
         return Long.MIN_VALUE;
      } else {
         var0.sort(null);
         int var1 = var0.size() - 1;

         while (var1 >= 2 && var0.getInt(var1) - var0.getInt(var1 - 1) > 2000000) {
            var1--;
         }

         return var0.getInt(var1);
      }
   }

   private static String kc491d3e277ff05d4(int var0) {
      return var0 + (var0 == 1 ? " chunk" : " chunks");
   }

   private static String k76aadcefad62e259(double var0) {
      if (var0 < 90.0) {
         return Math.round(var0) + " s";
      } else {
         return var0 < 5400.0 ? Math.round(var0 / 60.0) + " min" : String.format(Locale.ROOT, "%.1f h", var0 / 3600.0);
      }
   }

   private static long kcb6b9f023338279c(int var0, int var1) {
      return var0 & 4294967295L | (var1 & 4294967295L) << 32;
   }

   private static int k437ccd063f2f3362(long var0) {
      return (int)(var0 & 4294967295L);
   }

   private static int k445440e9f160f286(long var0) {
      return (int)(var0 >>> 32);
   }

   public List<PlayerBypass.Area> areas() {
      ArrayList var1 = new ArrayList();

      for (PlayerBypass.k7b55bd818482a504 var3 : this.kef6c466f1c7bfb2f) {
         if (!var3.kae2faefe09637cdb.isEmpty() && this.kb19345b7f5e89750.contains(var3.kae2faefe09637cdb.get(0).kcd30e112f589e2fc)) {
            long[] var4 = new long[var3.k249274942a8636cb.size()];

            for (int var5 = 0; var5 < var4.length; var5++) {
               long var6 = var3.k249274942a8636cb.getLong(var5);
               var4[var5] = class_1923.method_8331(k437ccd063f2f3362(var6), k445440e9f160f286(var6));
            }

            var1.add(
               new PlayerBypass.Area(
                  var3.k2fc84399a686a1dc,
                  var3.k6e867434561fe237,
                  var3.kb08b8ea22dfcf917,
                  var3.k0415c7c439e8baae,
                  var4,
                  var3.k3bb58b35149d17ab,
                  var3.kd927d980e4b26622
               )
            );
         }
      }

      return var1;
   }

   public boolean scanning() {
      return this.kce57636779142911;
   }

   public PinpointSolver.SolverStatus pinpointStatus() {
      return this.pinpoint.getValue() ? this.ka9f5a0695831ea13.k5bcd181253fb76e3() : null;
   }

   public String surveyText() {
      return this.returnSurvey.getValue() && this.k799c5152b5aa7c33.ke0f7b1fc05225b4d() ? this.k799c5152b5aa7c33.k7751dc85bb4423e7() : null;
   }

   public void onEntityLoad(class_1297 var1) {
      this.k5df9946b9135caab(var1);
   }

   public record Area(int number, double x, double z, int withinChunks, long[] chunks, double seconds, boolean timed) {
   }

   private record OddsInput(int number, List<PinpointSolver.Observation> marks, long[] fresh, List<ChunkOdds.Clue> clues) {
   }

   private record k296b4af0b9b4518a(
      int kcd30e112f589e2fc,
      String k0becc7e61b14e2ff,
      double ke08cdecafb28b8fb,
      double ka4068dc2b9fddc18,
      double kc621cc6a2679047f,
      int k10024f268a08dbdb,
      int k24bf9e512a3819de,
      long k7fcba903c90cafcd,
      double k508efeda7449984c,
      boolean kd927d980e4b26622,
      long kafa65abbd6a33090
   ) {
      public int k9ce1b31acbf097ce() {
         return this.kcd30e112f589e2fc;
      }

      public String ka0bb110cadd01e66() {
         return this.k0becc7e61b14e2ff;
      }

      public double kf7a3ff42fed72de1() {
         return this.ke08cdecafb28b8fb;
      }

      public double k9cce32cf63c58126() {
         return this.ka4068dc2b9fddc18;
      }

      public double k4ebb98bebf91585e() {
         return this.kc621cc6a2679047f;
      }

      public int kb05e9df0c98e29ca() {
         return this.k10024f268a08dbdb;
      }

      public int k51f4c742ba9154b9() {
         return this.k24bf9e512a3819de;
      }

      public long k04ccc0e6d21e1469() {
         return this.k7fcba903c90cafcd;
      }

      public double k23217c5e95c42ea2() {
         return this.k508efeda7449984c;
      }

      public boolean k7a8cf3d6df3b3494() {
         return this.kd927d980e4b26622;
      }

      public long k2059be17d092c910() {
         return this.kafa65abbd6a33090;
      }
   }

   private static final class k7b55bd818482a504 {
      final List<PlayerBypass.k296b4af0b9b4518a> kae2faefe09637cdb = new ArrayList<>();
      final LongArrayList k249274942a8636cb = new LongArrayList();
      int k2fc84399a686a1dc = 0;
      int k7711452be5ac920b;
      int k984879329fe7c76c;
      int k440052d650f9e3e5;
      int k110b13c3a3a2275b;
      long k06b5022ac97a36bb = Long.MAX_VALUE;
      long k386d0ff108e41020 = 0L;
      double k3bb58b35149d17ab = 0.0;
      boolean kd927d980e4b26622 = false;
      double k6e867434561fe237 = 0.0;
      double kb08b8ea22dfcf917 = 0.0;
      int k5d68fded4987b41e = 0;
      int k1f4ee685f23cd317 = 0;
      int k0415c7c439e8baae = 2;
      int kf5bd553d8af2419d = 0;
      int k60fa336a4f2aebb3 = 0;
      long k463b26f9ba4ecfc3 = Long.MIN_VALUE;
   }

   private record k998bfcea1778bc7d(
      class_1297 kb55b18d7f38c8aa0,
      class_1937 k71982c1e51dab53a,
      int k3c6672c34ca5887c,
      String k36619581805d488c,
      double k889432e521c84f48,
      double k1892b5005c3807a9,
      double k347e9d667d0d6dee,
      int k15f9f93642f99441,
      int k11fb41ea0cf6462a,
      int k27269d36dc0931a4,
      long ke74b01967e1aff98,
      boolean kad84eed3014d8786,
      boolean k12350058bc06280a
   ) {
      public class_1297 k8595e53ddf4b0221() {
         return this.kb55b18d7f38c8aa0;
      }

      public class_1937 k8afb4a57aadf00a9() {
         return this.k71982c1e51dab53a;
      }

      public int k9ce1b31acbf097ce() {
         return this.k3c6672c34ca5887c;
      }

      public String ka0bb110cadd01e66() {
         return this.k36619581805d488c;
      }

      public double kf7a3ff42fed72de1() {
         return this.k889432e521c84f48;
      }

      public double k9cce32cf63c58126() {
         return this.k1892b5005c3807a9;
      }

      public double k4ebb98bebf91585e() {
         return this.k347e9d667d0d6dee;
      }

      public int kb05e9df0c98e29ca() {
         return this.k15f9f93642f99441;
      }

      public int k51f4c742ba9154b9() {
         return this.k11fb41ea0cf6462a;
      }

      public int k9c2a74bd4b847563() {
         return this.k27269d36dc0931a4;
      }

      public long k2059be17d092c910() {
         return this.ke74b01967e1aff98;
      }

      public boolean k7b88327a36583373() {
         return this.kad84eed3014d8786;
      }

      public boolean k0b3a9961ca858696() {
         return this.k12350058bc06280a;
      }
   }

   private static final class kcc5f463d48c761a7 {
      final int k7543b47f2d8e7e29;
      final String kc55430f6305ceaba;
      class_1297 kb55b18d7f38c8aa0;
      double kcd57e36f5d27b38e;
      double kd454f1f11b2760b5;
      double kbd681d9f2d31533b;
      long k77cf1ca386bccf75;
      long kda725211ff5f7f5a;
      boolean k4aacae030a725ba6 = false;
      boolean kbc8cb114f83e429b = false;

      kcc5f463d48c761a7(int var1, String var2) {
         this.k7543b47f2d8e7e29 = var1;
         this.kc55430f6305ceaba = var2;
      }
   }
}
