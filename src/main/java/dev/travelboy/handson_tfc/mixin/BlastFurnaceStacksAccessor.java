package dev.travelboy.handson_tfc.mixin;

import java.util.List;

import net.dries007.tfc.common.blockentities.BlastFurnaceBlockEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * What a blast furnace is charged with: TFC keeps the ore, flux and fuel thrown in at the chimney in its own lists, and its
 * screen shows only how many. The blast furnace's view shows the charge itself through a window in its front.
 */
@Mixin(value = BlastFurnaceBlockEntity.class, remap = false)
public interface BlastFurnaceStacksAccessor {
    @Accessor("inputStacks")
    List<ItemStack> handson_tfc$inputStacks();

    @Accessor("catalystStacks")
    List<ItemStack> handson_tfc$catalystStacks();

    @Accessor("fuelStacks")
    List<ItemStack> handson_tfc$fuelStacks();
}
