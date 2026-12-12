package dev.travelboy.handson_tfc.station;

import java.util.List;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.state.SlotRef;
import com.pockyl.diegesis.api.station.StationContext;
import com.pockyl.diegesis.api.station.StationLogic;
import com.pockyl.diegesis.api.station.StationType;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blockentities.AbstractFirepitBlockEntity;
import net.dries007.tfc.common.blockentities.FirepitBlockEntity;
import net.dries007.tfc.common.blockentities.GrillBlockEntity;
import net.dries007.tfc.common.blockentities.PotBlockEntity;
import net.dries007.tfc.common.blocks.TFCBlocks;

/**
 * The firepit and what goes over it. Logs are dropped into the fire (TFC's fuel slot, which TFC feeds down its fuel stack); what
 * cooks goes on the fire, on the grill's grate or into the pot. Lighting it, pouring water into the pot and ladling soup stay TFC's
 * own uses with a firestarter, a bucket or a bowl in hand; the heat, cooking and boiling are TFC's.
 */
public final class FireStations {
    public static final String FUEL = "fuel";
    public static final String INPUT = "input";
    public static final String OUTPUT = "output";

    public static final StationType FIREPIT = Device.build("firepit", Device.blocks(TFCBlocks.FIREPIT, TFCBlocks.STOVE), FirepitBlockEntity.class,
            List.of(Device.Group.of(FUEL, AbstractFirepitBlockEntity.SLOT_FUEL_INPUT, 1).taking(FireStations::isFuel),
                    Device.Group.of(INPUT, FirepitBlockEntity.SLOT_ITEM_INPUT, 1).taking(stack -> !isFuel(stack)),
                    Device.Group.output(OUTPUT, FirepitBlockEntity.SLOT_OUTPUT_1, 2)),
            // Seen always from the same side: the waiting logs lean on one side of the pit in the world, so the view keeps to it.
            null, FuelStaysInTheFire::new, StationType.Orientation.FIXED);

    public static final StationType GRILL = Device.build("grill", Device.blocks(TFCBlocks.GRILL), GrillBlockEntity.class,
            List.of(Device.Group.of(FUEL, AbstractFirepitBlockEntity.SLOT_FUEL_INPUT, 1).taking(FireStations::isFuel),
                    Device.Group.of(INPUT, GrillBlockEntity.SLOT_EXTRA_INPUT_START, 5).taking(stack -> !isFuel(stack))),
            null, FuelStaysInTheFire::new, StationType.Orientation.FIXED);

    public static final StationType POT = Device.build("pot", Device.blocks(TFCBlocks.POT, TFCBlocks.STOVE_POT), PotBlockEntity.class,
            List.of(Device.Group.of(FUEL, AbstractFirepitBlockEntity.SLOT_FUEL_INPUT, 1).taking(FireStations::isFuel),
                    Device.Group.of(INPUT, 4, 5).taking(stack -> !isFuel(stack))),
            // While it boils or holds soup, the pot is TFC's: nothing goes in until it is ladled out.
            (player, pos, state, be) -> !((PotBlockEntity) be).isBoiling() && ((PotBlockEntity) be).getOutput() == null,
            FuelStaysInTheFire::new, StationType.Orientation.FIXED);

    private FireStations() {
    }

    /** Firepit fuel: what TFC's fuel slots take (logs, peat, stick bundles). */
    static boolean isFuel(net.minecraft.world.item.ItemStack stack) {
        return stack.is(TFCTags.Items.FIREPIT_FUEL);
    }

    /**
     * Logs and other firepit fuel go into the fire, never onto it: TFC's pot and grill take any item, so without this a shift-click
     * of logs would fill the fuel slot and spill the rest into the soup.
     */
    private static final class FuelStaysInTheFire implements StationLogic {
        FuelStaysInTheFire(StationContext station) {
        }

        @Override
        public boolean mayPlace(StationContext station, Player player, SlotRef slot, ItemStack stack) {
            return !(INPUT.equals(slot.group()) && stack.is(TFCTags.Items.FIREPIT_FUEL));
        }
    }

    public static void register() {
        Diegesis.register(FIREPIT);
        Diegesis.register(GRILL);
        Diegesis.register(POT);
    }
}
