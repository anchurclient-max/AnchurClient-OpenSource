package dev.anchur.client.mixin.fx;

import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_310.class})
public interface CombatMinecraftInvoker {
   @Invoker("method_1536")
   boolean anchur$startAttack();

   @Invoker("method_1583")
   void anchur$startUseItem();
}
