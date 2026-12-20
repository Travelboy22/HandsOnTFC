package dev.travelboy.handson_tfc.station;

import java.util.List;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.station.StationType;
import net.dries007.tfc.common.blockentities.BlastFurnaceBlockEntity;
import net.dries007.tfc.common.blockentities.FireboxBlockEntity;
import net.dries007.tfc.common.blocks.TFCBlocks;

/**
 * The rest of TFC's fire and metal devices: the blast furnace (its tuyere and its bellows; ore, flux and fuel still go in at the
 * top as TFC has it), and the firebox of the glass furnace. (The log pile and the mold table keep TFC's own handling.)
 */
public final class FurnaceStations {
    public static final String TUYERE = "tuyere";
    public static final String FUEL = "fuel";

    /** The blast furnace's view draws the furnace itself, with a hole in its front where the tuyere goes in (see TuyereBehavior). */
    public static final StationType BLAST_FURNACE = Device.build("blast_furnace", Device.blocks(TFCBlocks.BLAST_FURNACE),
            BlastFurnaceBlockEntity.class,
            List.of(Device.Group.of(TUYERE, 0, 1).taking(stack -> net.dries007.tfc.util.Helpers.isItem(stack, net.dries007.tfc.common.TFCTags.Items.BLAST_FURNACE_TUYERES))),
            null, MetalStations.BellowsLogic::new, StationType.Orientation.AUTO, true);

    public static final StationType FIREBOX = Device.build("firebox", Device.blocks(TFCBlocks.FIREBOX),
            FireboxBlockEntity.class, List.of(Device.Group.of(FUEL, 0, FireboxBlockEntity.SLOTS)), null, MetalStations.BellowsLogic::new);

    private FurnaceStations() {
    }

    public static void register() {
        Diegesis.register(BLAST_FURNACE);
        Diegesis.register(FIREBOX);
    }
}
