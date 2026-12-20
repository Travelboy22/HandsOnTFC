package dev.travelboy.handson_tfc.station;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.state.SlotRef;
import com.pockyl.diegesis.api.state.SlotRules;
import com.pockyl.diegesis.api.state.StationSchema;
import com.pockyl.diegesis.api.station.StationContext;
import com.pockyl.diegesis.api.station.StationLogic;
import com.pockyl.diegesis.api.station.StationType;
import net.dries007.tfc.common.blockentities.BarrelBlockEntity;
import net.dries007.tfc.common.blocks.devices.BarrelBlock;
import net.dries007.tfc.common.blocks.devices.SealableDeviceBlock;

import dev.travelboy.handson_tfc.HandsOnConfig;
import dev.travelboy.handson_tfc.HandsOnTFC;

/**
 * An upright TFC barrel, open at the top. The item goes in through the top; a bucket or jug set on the bung is emptied into the
 * barrel (or filled from it) by TFC's own fluid handling, and comes back out beside it. A click on the lid seals or opens the
 * barrel through TFC's own seal, so TFC's barrel recipes and timers run as they always do. Nothing moves in or out while sealed.
 */
public final class BarrelStation {
    public static final ResourceLocation ID = HandsOnTFC.id("barrel");
    public static final String ITEM = "item";
    public static final String FLUID_IN = "fluid_in";
    public static final String FLUID_OUT = "fluid_out";
    public static final String ACTION_SEAL = "seal";

    public static final StationType TYPE = Diegesis.station(ID)
            .blocks(() -> java.util.List.copyOf(TfcBlocks.ofClass(BarrelBlock.class)))
            .schema(StationSchema.builder()
                    .slots(ITEM, 1, SlotRules.DEFAULT.kept())
                    .slots(FLUID_IN, 1, SlotRules.DEFAULT.kept())
                    .slots(FLUID_OUT, 1, SlotRules.DEFAULT.kept().accepts(stack -> false))
                    .build())
            .logic(Logic::new)
            .openWhen(BarrelStation::opens)
            .build();

    private BarrelStation() {
    }

    public static void register() {
        Diegesis.register(TYPE);
    }

    static boolean opens(Player player, BlockPos pos, BlockState state) {
        // A bucket, jug or other fluid container fills or empties the barrel by TFC's own right click, without the station.
        return HandsOnConfig.enabled("barrel")
                && Hands.mayOpen(player)
                && player.getMainHandItem().getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent() == false
                && state.getBlock() instanceof BarrelBlock
                && state.getValue(BarrelBlock.FACING) == Direction.UP
                && player.level().getBlockEntity(pos) instanceof BarrelBlockEntity;
    }

    public static boolean sealed(BlockState state) {
        return state.hasProperty(SealableDeviceBlock.SEALED) && state.getValue(SealableDeviceBlock.SEALED);
    }

    private static final class Logic implements StationLogic {
        Logic(StationContext station) {
            if (station.blockEntity() instanceof BarrelBlockEntity barrel) {
                station.state().bindSlots(ITEM, new HandlerSlots(dev.travelboy.handson_tfc.station.Inv.of(barrel), barrel, BarrelBlockEntity.SLOT_ITEM, 1, barrel::setAndUpdateSlots, false));
                station.state().bindSlots(FLUID_IN, new HandlerSlots(dev.travelboy.handson_tfc.station.Inv.of(barrel), barrel, BarrelBlockEntity.SLOT_FLUID_CONTAINER_IN, 1, barrel::setAndUpdateSlots, false));
                station.state().bindSlots(FLUID_OUT, new HandlerSlots(dev.travelboy.handson_tfc.station.Inv.of(barrel), barrel, BarrelBlockEntity.SLOT_FLUID_CONTAINER_OUT, 1, barrel::setAndUpdateSlots, true));
            }
        }

        @Override
        public boolean mayPlace(StationContext station, Player player, SlotRef slot, ItemStack stack) {
            return !sealed(station.level().getBlockState(station.pos()));
        }

        @Override
        public boolean mayTake(StationContext station, Player player, SlotRef slot) {
            return !sealed(station.level().getBlockState(station.pos()));
        }

        @Override
        public void onCustomAction(StationContext station, Player player, String action, CompoundTag data) {
            if (ACTION_SEAL.equals(action) && station.level().getBlockState(station.pos()).getBlock() instanceof BarrelBlock) {
                BarrelBlock.toggleSeal(station.level(), station.pos(), station.level().getBlockState(station.pos()));
                station.level().playSound(null, station.pos(), SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.0F, 0.85F);
            }
        }
    }
}
