package dev.travelboy.handson_tfc.station;

import java.util.List;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.station.StationType;
import net.dries007.tfc.common.blockentities.BlastFurnaceBlockEntity;
import net.dries007.tfc.common.blockentities.FireboxBlockEntity;
import net.dries007.tfc.common.blockentities.LogPileBlockEntity;
import net.dries007.tfc.common.blockentities.MoldTableBlockEntity;
import net.dries007.tfc.common.blocks.TFCBlocks;

/**
 * The rest of TFC's fire and metal devices: the blast furnace (its tuyere and its bellows; ore, flux and fuel still go in at the
 * top as TFC has it), the firebox of the glass furnace, the log pile and the mold table.
 */
public final class FurnaceStations {
    public static final String TUYERE = "tuyere";
    public static final String FUEL = "fuel";
    public static final String LOGS = "logs";
    public static final String MOLD = "mold";
    public static final String OUTPUT = "output";

    public static final StationType BLAST_FURNACE = Device.build("blast_furnace", Device.blocks(TFCBlocks.BLAST_FURNACE),
            BlastFurnaceBlockEntity.class, List.of(Device.Group.of(TUYERE, 0, 1)), null, MetalStations.BellowsLogic::new);

    public static final StationType FIREBOX = Device.build("firebox", Device.blocks(TFCBlocks.FIREBOX),
            FireboxBlockEntity.class, List.of(Device.Group.of(FUEL, 0, FireboxBlockEntity.SLOTS)), null, MetalStations.BellowsLogic::new);

    public static final StationType LOG_PILE = Device.build("log_pile", Device.blocks(TFCBlocks.LOG_PILE),
            LogPileBlockEntity.class, List.of(Device.Group.of(LOGS, 0, LogPileBlockEntity.SLOTS)), null, null);

    public static final StationType MOLD_TABLE = Device.build("mold_table", Device.blocks(TFCBlocks.MOLD_TABLE),
            MoldTableBlockEntity.class, List.of(Device.Group.of(MOLD, MoldTableBlockEntity.MOLD_SLOT, 1),
                    Device.Group.output(OUTPUT, MoldTableBlockEntity.OUTPUT_SLOT, 1)), null, null);

    private FurnaceStations() {
    }

    public static void register() {
        Diegesis.register(BLAST_FURNACE);
        Diegesis.register(FIREBOX);
        Diegesis.register(LOG_PILE);
        Diegesis.register(MOLD_TABLE);
    }
}
