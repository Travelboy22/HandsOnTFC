package dev.travelboy.handson_tfc.station;

import java.util.List;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.station.StationType;
import net.dries007.tfc.common.blockentities.BlastFurnaceBlockEntity;
import net.dries007.tfc.common.blocks.TFCBlocks;

/**
 * The rest of TFC's fire and metal devices: the blast furnace (its tuyere and its bellows; ore, flux and fuel still go in at the
 * top as TFC has it). (The log pile and the mold table keep TFC's own handling; TFC 3 has no glass furnace firebox.)
 */
public final class FurnaceStations {
    public static final String TUYERE = "tuyere";
    public static final String FUEL = "fuel";

    /** The blast furnace's view draws the furnace itself, with a hole in its front where the tuyere goes in (see TuyereBehavior). */
    public static final StationType BLAST_FURNACE = Device.build("blast_furnace", Device.blocks(TFCBlocks.BLAST_FURNACE),
            BlastFurnaceBlockEntity.class,
            List.of(Device.Group.of(TUYERE, 0, 1).taking(stack -> net.dries007.tfc.util.Helpers.isItem(stack, net.dries007.tfc.common.TFCTags.Items.TUYERES))),
            null, MetalStations.BellowsLogic::new, StationType.Orientation.AUTO, true);


    private FurnaceStations() {
    }

    public static void register() {
        Diegesis.register(BLAST_FURNACE);
    }
}
