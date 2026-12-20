package dev.travelboy.handson_tfc.station;

import java.util.List;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.station.StationType;
import net.dries007.tfc.common.blockentities.BlastFurnaceBlockEntity;
import net.dries007.tfc.common.blockentities.FireboxBlockEntity;
import net.dries007.tfc.common.blockentities.MoldTableBlockEntity;
import net.dries007.tfc.common.blocks.TFCBlocks;

/**
 * The rest of TFC's fire and metal devices: the blast furnace (its tuyere and its bellows; ore, flux and fuel still go in at the
 * top as TFC has it), the firebox of the glass furnace and the mold table. (The log pile keeps TFC's own screen.)
 */
public final class FurnaceStations {
    public static final String TUYERE = "tuyere";
    public static final String FUEL = "fuel";
    public static final String MOLD = "mold";
    public static final String OUTPUT = "output";

    /** The blast furnace's view draws the furnace itself, with a hole in its front where the tuyere goes in (see TuyereBehavior). */
    public static final StationType BLAST_FURNACE = Device.build("blast_furnace", Device.blocks(TFCBlocks.BLAST_FURNACE),
            BlastFurnaceBlockEntity.class,
            List.of(Device.Group.of(TUYERE, 0, 1).taking(stack -> net.dries007.tfc.util.Helpers.isItem(stack, net.dries007.tfc.common.TFCTags.Items.BLAST_FURNACE_TUYERES))),
            null, MetalStations.BellowsLogic::new, StationType.Orientation.AUTO, true);

    public static final StationType FIREBOX = Device.build("firebox", Device.blocks(TFCBlocks.FIREBOX),
            FireboxBlockEntity.class, List.of(Device.Group.of(FUEL, 0, FireboxBlockEntity.SLOTS)), null, MetalStations.BellowsLogic::new);

    public static final StationType MOLD_TABLE = Device.build("mold_table", Device.blocks(TFCBlocks.MOLD_TABLE),
            MoldTableBlockEntity.class, List.of(Device.Group.of(MOLD, MoldTableBlockEntity.MOLD_SLOT, 1),
                    Device.Group.output(OUTPUT, MoldTableBlockEntity.OUTPUT_SLOT, 1)), null, null);

    private FurnaceStations() {
    }

    public static void register() {
        Diegesis.register(BLAST_FURNACE);
        Diegesis.register(FIREBOX);
        Diegesis.register(MOLD_TABLE);
    }
}
