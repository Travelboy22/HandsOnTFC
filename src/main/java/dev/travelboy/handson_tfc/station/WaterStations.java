package dev.travelboy.handson_tfc.station;

import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.state.StationSchema;
import com.pockyl.diegesis.api.station.StationContext;
import com.pockyl.diegesis.api.station.StationLogic;
import com.pockyl.diegesis.api.station.StationType;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blockentities.SluiceBlockEntity;
import net.dries007.tfc.common.blocks.devices.SluiceBlock;
import net.dries007.tfc.common.items.PanItem;
import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.util.Helpers;

import dev.travelboy.handson_tfc.HandsOnConfig;
import dev.travelboy.handson_tfc.HandsOnTFC;

/**
 * Washing for ore: the sluice, which soil is shovelled onto by hand (TFC's own soil slots, washed by TFC once water runs through),
 * and TFC's gold pan, swirled in circles in the water until TFC's panning gives what was in it.
 */
public final class WaterStations {
    public static final String SOIL = "soil";
    public static final ResourceLocation PAN_ID = HandsOnTFC.id("pan");
    /** Custom action at the pan: it went round by {@link #DEGREES}. */
    public static final String ACTION_SWIRL = "swirl";
    public static final String DEGREES = "degrees";
    /** Data at the pan: how far the washing has come, 0..1. */
    public static final String PROGRESS = "progress";
    /** How many full swirls wash a pan: TFC's 120 ticks of panning, a swirl about every one and a half seconds. */
    public static final int SWIRLS = 4;

    public static final StationType SLUICE = Device.build("sluice", () -> TfcBlocks.ofClass(SluiceBlock.class),
            SluiceBlockEntity.class, List.of(Device.Group.of(SOIL, 0, SluiceBlockEntity.MAX_SOIL)),
            (player, pos, state, be) -> state.getValue(SluiceBlock.UPPER), null);

    public static final StationType PAN = Diegesis.station(PAN_ID)
            .heldItem(TFCItems.FILLED_PAN)
            .openWhenHeld((player, hand, stack) -> HandsOnConfig.enabled("pan") && !player.isSecondaryUseActive()
                    && hand == InteractionHand.MAIN_HAND && inWater(player))
            .schema(StationSchema.builder().build())
            .logic(Pan::new)
            .build();

    private WaterStations() {
    }

    public static void register() {
        Diegesis.register(SLUICE);
        Diegesis.register(PAN);
    }

    /** TFC pans only where the player stands in water that never runs dry. */
    static boolean inWater(Player player) {
        return Helpers.isFluid(player.level().getFluidState(player.blockPosition()), TFCTags.Fluids.ANY_INFINITE_WATER);
    }

    private static final class Pan implements StationLogic {
        private float swirled;

        Pan(StationContext station) {
        }

        @Override
        public void onCustomAction(StationContext station, Player player, String action, CompoundTag data) {
            if (!ACTION_SWIRL.equals(action) || !inWater(player)) {
                return;
            }
            ItemStack pan = station.heldStack();
            if (!(pan.getItem() instanceof PanItem panItem)) {
                return;
            }
            swirled += Mth.clamp(data.getFloat(DEGREES), 0.0F, 60.0F);
            CompoundTag shared = station.state().data().copy();
            shared.putFloat(PROGRESS, Math.min(1.0F, swirled / (360.0F * SWIRLS)));
            station.state().setData(shared);
            if (swirled >= 360.0F * SWIRLS) {
                // TFC's own end of panning: the deposit's loot to the player, an empty pan back in the hand.
                ItemStack result = panItem.finishUsingItem(pan, station.level(), player);
                player.setItemInHand(station.heldHand().orElse(InteractionHand.MAIN_HAND), result);
                swirled = 0;
            }
        }
    }
}
