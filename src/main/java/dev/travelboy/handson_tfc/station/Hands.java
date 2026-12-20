package dev.travelboy.handson_tfc.station;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.Tags;

import net.dries007.tfc.common.TFCTags;

/** Rules for the hand that every block station shares. */
public final class Hands {
    private Hands() {
    }

    /**
     * Whether the hand may open a station at all. A prospector's pick never does: its use on any block belongs to TFC (and to packs
     * that script it, as TerraFormaRoma's column survey does).
     */
    public static boolean mayOpen(Player player) {
        return !player.isSecondaryUseActive() && !(player.getMainHandItem().getItem() instanceof net.dries007.tfc.common.items.PropickItem);
    }

    /**
     * A tool, whose use on a device is TFC's own: anything that wears (a firestarter, flint and steel, a knife), anything tagged a tool,
     * a torch, a fire charge, or a fluid container (a bucket or a jug fills and empties devices by TFC's own use). A device station
     * never opens for one, even where a slot would take it: a pot takes any ingredient.
     */
    /** A bucket, jug or other fluid container: TFC fills and empties devices with one. */
    public static boolean isFluidContainer(ItemStack stack) {
        return stack.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent();
    }

    public static boolean isTool(ItemStack stack) {
        return stack.isDamageableItem() || stack.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent() || stack.is(Tags.Items.TOOLS) || stack.is(Items.FIRE_CHARGE)
                || BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().equals("torch");
    }
}
