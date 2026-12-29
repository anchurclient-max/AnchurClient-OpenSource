package dev.anchur.client.mixin;

import net.minecraft.class_1661;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_1661.class})
public interface InventoryAccessor {
   @Accessor("field_7545")
   int getSelected();

   @Accessor("field_7545")
   void setSelected(int var1);
}
