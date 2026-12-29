package dev.anchur.client.combat;

import dev.anchur.client.camera.CameraState;
import dev.anchur.client.mixin.fx.CombatMinecraftInvoker;
import net.minecraft.class_239.class_240;

public class AutoClicker extends CombatModule {
   public final CombatModule.Bool left = this.bool("Left click", true);
   public final CombatModule.Num minCps = this.num("Min CPS", 10.0F, 1.0F, 20.0F, 1.0F, "");
   public final CombatModule.Num maxCps = this.num("Max CPS", 13.0F, 1.0F, 20.0F, 1.0F, "");
   public final CombatModule.Bool breakBlocks = this.bool("Break blocks", true);
   public final CombatModule.Bool right = this.bool("Right click", false);
   public final CombatModule.Num rightCps = this.num("Right CPS", 12.0F, 1.0F, 20.0F, 1.0F, "");
   private long nextLeft;
   private long nextRight;

   public AutoClicker() {
      super("autoclicker", "Auto Clicker", "Clicks for you while you hold the mouse button", "\ue1b4", "item/stone_button");
      this.minCps.visibleWhen(this.left::get);
      this.maxCps.visibleWhen(this.left::get);
      this.breakBlocks.visibleWhen(this.left::get);
      this.rightCps.visibleWhen(this.right::get);
   }

   @Override
   public void onFrame() {
      if (!CameraState.freecam && this.mc.field_1724.method_5805() && this.mc.field_1755 == null) {
         long now = System.currentTimeMillis();
         CombatMinecraftInvoker inv = (CombatMinecraftInvoker)this.mc;
         if (this.left.get() && this.mc.field_1690.field_1886.method_1434()) {
            boolean onBlock = this.mc.field_1765 != null && this.mc.field_1765.method_17783() == class_240.field_1332;
            if ((!this.breakBlocks.get() || !onBlock) && !this.mc.field_1724.method_6115() && now >= this.nextLeft) {
               inv.anchur$startAttack();
               this.nextLeft = now + Targets.clickDelay(this.minCps.get(), this.maxCps.get());
            }
         } else {
            this.nextLeft = Math.max(this.nextLeft, now + 40L);
         }

         if (this.right.get() && this.mc.field_1690.field_1904.method_1434() && now >= this.nextRight) {
            inv.anchur$startUseItem();
            this.nextRight = now + Targets.clickDelay(this.rightCps.get() * 0.85F, this.rightCps.get() * 1.15F);
         }
      }
   }
}
