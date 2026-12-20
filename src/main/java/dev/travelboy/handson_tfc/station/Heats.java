package dev.travelboy.handson_tfc.station;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.pockyl.diegesis.api.station.StationContext;
import net.dries007.tfc.common.blockentities.AbstractFirepitBlockEntity;
import net.dries007.tfc.common.blockentities.BlastFurnaceBlockEntity;
import net.dries007.tfc.common.blockentities.CharcoalForgeBlockEntity;
import net.dries007.tfc.common.blockentities.CrucibleBlockEntity;
import net.dries007.tfc.common.blockentities.FireboxBlockEntity;

/**
 * The heat of TFC's fire devices, as the server has it. TFC's own screens get it from the server every tick; the copy of the block
 * on the player's side is only brought up to date now and then. So the server writes it into the station's shared data, and the
 * thermometer reads it from there: the same number TFC's screen shows.
 */
public final class Heats {
    public static final String HEAT = "heat";
    public static final String ORE = "ore";
    public static final String FUEL = "fuel";
    public static final String FLUX = "flux";
    public static final String CAPACITY = "capacity";
    /** Which ore, flux and fuel a blast furnace holds (the first of each), by item id: its view shows them through its window. */
    public static final String ORE_ITEM = "ore_item";
    public static final String FLUX_ITEM = "flux_item";
    public static final String FUEL_ITEM = "fuel_item";

    private Heats() {
    }

    /** The device's temperature, or -1 for a block that has none. */
    public static float temperatureOf(BlockEntity be) {
        if (be instanceof AbstractFirepitBlockEntity<?> fire) {
            return fire.getTemperature();
        }
        if (be instanceof CharcoalForgeBlockEntity forge) {
            return forge.getTemperature();
        }
        if (be instanceof BlastFurnaceBlockEntity furnace) {
            return furnace.getTemperature();
        }
        if (be instanceof FireboxBlockEntity firebox) {
            return firebox.getTemperature();
        }
        if (be instanceof CrucibleBlockEntity crucible) {
            return crucible.getTemperature();
        }
        return -1.0F;
    }

    /** On the server: shares the device's heat (and what a blast furnace holds) with the players at the station. */
    static void share(StationContext station) {
        if (station.isClientSide()) {
            return;
        }
        BlockEntity be = station.level().getBlockEntity(station.pos());
        float temperature = temperatureOf(be);
        if (temperature < 0) {
            return;
        }
        CompoundTag data = station.state().data().copy();
        data.putFloat(HEAT, temperature);
        if (be instanceof BlastFurnaceBlockEntity furnace) {
            data.putInt(ORE, furnace.getInputCount());
            data.putInt(FUEL, furnace.getFuelCount());
            data.putInt(FLUX, furnace.getCatalystCount());
            data.putInt(CAPACITY, furnace.getCapacity());
            var stacks = (dev.travelboy.handson_tfc.mixin.BlastFurnaceStacksAccessor) furnace;
            data.putString(ORE_ITEM, firstOf(stacks.handson_tfc$inputStacks()));
            data.putString(FLUX_ITEM, firstOf(stacks.handson_tfc$catalystStacks()));
            data.putString(FUEL_ITEM, firstOf(stacks.handson_tfc$fuelStacks()));
        }
        station.state().setData(data);
    }

    /** The id of the first thing in a list, or empty. */
    private static String firstOf(java.util.List<net.minecraft.world.item.ItemStack> stacks) {
        for (net.minecraft.world.item.ItemStack stack : stacks) {
            if (!stack.isEmpty()) {
                return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
            }
        }
        return "";
    }
}
