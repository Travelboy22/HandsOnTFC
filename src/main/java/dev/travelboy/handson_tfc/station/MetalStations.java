package dev.travelboy.handson_tfc.station;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.station.StationContext;
import com.pockyl.diegesis.api.station.StationLogic;
import com.pockyl.diegesis.api.station.StationType;
import net.dries007.tfc.common.blockentities.BellowsBlockEntity;
import net.dries007.tfc.common.blockentities.CharcoalForgeBlockEntity;
import net.dries007.tfc.common.blockentities.CrucibleBlockEntity;
import net.dries007.tfc.common.blocks.TFCBlocks;

/**
 * The charcoal forge (with its bellows) and the crucible. Both are windows on TFC's own slots: TFC heats, melts and alloys, and
 * fills a mold set on the crucible's pouring spot.
 */
public final class MetalStations {
    public static final String FUEL = "fuel";
    public static final String INPUT = "input";
    public static final String EXTRA = "extra";
    public static final String OUTPUT = "output";
    /** Custom action at the forge: one push of the bellows next to it. */
    public static final String ACTION_PUMP = "pump";

    public static final StationType CHARCOAL_FORGE = Device.build("charcoal_forge", Device.blocks(TFCBlocks.CHARCOAL_FORGE),
            CharcoalForgeBlockEntity.class,
            List.of(Device.Group.of(FUEL, CharcoalForgeBlockEntity.SLOT_FUEL_MIN, 5),
                    Device.Group.of(INPUT, CharcoalForgeBlockEntity.SLOT_INPUT_MIN, 5),
                    Device.Group.of(EXTRA, CharcoalForgeBlockEntity.SLOT_EXTRA_MIN, 4)),
            null, BellowsLogic::new, StationType.Orientation.FIXED);

    public static final StationType CRUCIBLE = Device.build("crucible", Device.blocks(TFCBlocks.CRUCIBLE), CrucibleBlockEntity.class,
            // The pour spot first: a shift-clicked mold or vessel goes where the melt fills it, not into the melt (TFC's input
            // takes molds too). Ingots and ore don't fit the pour spot, so they still drop into the crucible.
            List.of(Device.Group.of(OUTPUT, CrucibleBlockEntity.SLOT_OUTPUT, 1),
                    Device.Group.of(INPUT, CrucibleBlockEntity.SLOT_INPUT_START, 9)),
            null, null);

    private MetalStations() {
    }

    public static void register() {
        Diegesis.register(CHARCOAL_FORGE);
        Diegesis.register(CRUCIBLE);
    }

    /** The bellows that blow into the forge: TFC's bellows beside it, facing it, or on top of it. */
    static BellowsBlockEntity bellowsFor(StationContext station) {
        BlockPos forge = station.pos();
        for (Direction side : Direction.values()) {
            if (side == Direction.DOWN) {
                continue;
            }
            if (station.level().getBlockEntity(forge.relative(side)) instanceof BellowsBlockEntity bellows) {
                return bellows;
            }
            // TFC's bellows blow into the block in front of them, one below: a forge sunk in the floor.
            if (station.level().getBlockEntity(forge.relative(side).above()) instanceof BellowsBlockEntity bellows) {
                return bellows;
            }
        }
        return null;
    }

    static final class BellowsLogic implements StationLogic {
        BellowsLogic(StationContext station) {
        }

        @Override
        public void onCustomAction(StationContext station, Player player, String action, CompoundTag data) {
            if (ACTION_PUMP.equals(action)) {
                BellowsBlockEntity bellows = bellowsFor(station);
                if (bellows != null) {
                    // TFC's own push: its 20-tick wait, its air into whatever it faces, its sound and puff.
                    bellows.onRightClick();
                }
            }
        }
    }
}
