package dev.travelboy.handson_tfc.station;

import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.state.SlotRef;
import com.pockyl.diegesis.api.station.StationContext;
import com.pockyl.diegesis.api.station.StationLogic;
import com.pockyl.diegesis.api.station.StationType;
import net.dries007.tfc.common.blockentities.CrateBlockEntity;
import net.dries007.tfc.common.blockentities.LargeVesselBlockEntity;
import net.dries007.tfc.common.blockentities.NestBoxBlockEntity;
import net.dries007.tfc.common.blockentities.PowderkegBlockEntity;
import net.dries007.tfc.common.blockentities.TFCBlockEntities;
import net.dries007.tfc.common.blocks.CrateBlock;
import net.dries007.tfc.common.blocks.LargeVesselBlock;
import net.dries007.tfc.common.blocks.devices.NestBoxBlock;
import net.dries007.tfc.common.blocks.devices.PowderkegBlock;

/**
 * TFC's storage: the large vessel and the powderkeg (lid off, lay things in, a click on the lid seals it with TFC's own seal and
 * preserving), the nest box (eggs taken from the straw) and the crate.
 */
public final class StorageStations {
    public static final String ITEMS = "items";
    public static final String ACTION_SEAL = "seal";

    public static final StationType LARGE_VESSEL = Device.build("large_vessel", () -> TfcBlocks.ofClass(LargeVesselBlock.class),
            LargeVesselBlockEntity.class, List.of(Device.Group.of(ITEMS, 0, LargeVesselBlockEntity.SLOTS)), null,
            context -> new Seal(state -> LargeVesselBlock.toggleSeal(context.level(), context.pos(), state, TFCBlockEntities.LARGE_VESSEL.get())));

    public static final StationType POWDERKEG = Device.build("powderkeg", () -> TfcBlocks.ofClass(PowderkegBlock.class),
            PowderkegBlockEntity.class, List.of(Device.Group.of(ITEMS, 0, PowderkegBlockEntity.SLOTS)),
            // A lit keg is TFC's alone.
            (player, pos, state, be) -> !state.getValue(PowderkegBlock.LIT),
            context -> new Seal(state -> PowderkegBlock.toggleSeal(context.level(), context.pos(), state)));

    public static final StationType NEST_BOX = Device.build("nest_box", () -> TfcBlocks.ofClass(NestBoxBlock.class),
            NestBoxBlockEntity.class, List.of(Device.Group.of(ITEMS, 0, NestBoxBlockEntity.SLOTS)), null, null, StationType.Orientation.FIXED);

    public static final StationType CRATE = Device.build("crate", () -> TfcBlocks.ofClass(CrateBlock.class),
            CrateBlockEntity.class, List.of(Device.Group.of(ITEMS, 0, CrateBlockEntity.SLOTS)), null, null);

    private StorageStations() {
    }

    public static void register() {
        Diegesis.register(LARGE_VESSEL);
        Diegesis.register(POWDERKEG);
        Diegesis.register(NEST_BOX);
        Diegesis.register(CRATE);
    }

    /** A sealed vessel keeps its contents: nothing in or out until the lid comes off. The lid's click is TFC's own seal. */
    private static final class Seal implements StationLogic {
        private final java.util.function.Consumer<BlockState> toggle;

        Seal(java.util.function.Consumer<BlockState> toggle) {
            this.toggle = toggle;
        }

        @Override
        public boolean mayPlace(StationContext station, Player player, SlotRef slot, ItemStack stack) {
            return !BarrelStation.sealed(station.level().getBlockState(station.pos()));
        }

        @Override
        public boolean mayTake(StationContext station, Player player, SlotRef slot) {
            return !BarrelStation.sealed(station.level().getBlockState(station.pos()));
        }

        @Override
        public void onCustomAction(StationContext station, Player player, String action, CompoundTag data) {
            if (ACTION_SEAL.equals(action)) {
                toggle.accept(station.level().getBlockState(station.pos()));
                station.level().playSound(null, station.pos(), SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.0F, 0.85F);
            }
        }
    }
}
