package dev.anchur.client.mixin;

import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_310.class})
public interface MinecraftAccessor {
   @Accessor("field_1752")
   int getRightClickDelay();

   @Accessor("field_1752")
   void setRightClickDelay(int var1);

   @Accessor("field_1771")
   int getMissTime();

   @Accessor("field_1771")
   void setMissTime(int var1);
}
