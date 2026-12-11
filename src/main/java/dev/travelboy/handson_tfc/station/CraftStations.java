package dev.travelboy.handson_tfc.station;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.station.StationContext;
import com.pockyl.diegesis.api.station.StationLogic;
import com.pockyl.diegesis.api.station.StationType;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blockentities.LoomBlockEntity;
import net.dries007.tfc.common.blockentities.ScrapingBlockEntity;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.devices.ScrapingBlock;
import net.dries007.tfc.common.blocks.wood.TFCLoomBlock;
import net.dries007.tfc.util.Helpers;

/** The loom and the scraped hide: two of TFC's in-world crafts, worked with strokes of the hand. */
public final class CraftStations {
    public static final String RECIPE = "recipe";
    public static final String OUTPUT = "output";
    /** Custom action at the loom: the shuttle went across once. */
    public static final String ACTION_WEAVE = "weave";
    /** Custom action at the hide: the knife scraped at {@link #X}, {@link #Z} (0..1 across the block). */
    public static final String ACTION_SCRAPE = "scrape";
    public static final String X = "x";
    public static final String Z = "z";

    /** TFC's loom of every wood: the yarn or string goes on the beam, the shuttle is passed by a stroke across. */
    public static final StationType LOOM = Device.build("loom", () -> TfcBlocks.ofClass(TFCLoomBlock.class), LoomBlockEntity.class,
            List.of(Device.Group.of(RECIPE, 0, 1), Device.Group.output(OUTPUT, 1, 1)),
            null, Weave::new);

    /** The hide on a log: the knife is drawn over it, each of TFC's sixteen patches scraped where it passes. */
    public static final StationType SCRAPING = Diegesis.station(HandsOnTFCIds.SCRAPING)
            .block(TFCBlocks.SCRAPING)
            .logic(Scrape::new)
            .orientation(StationType.Orientation.FIXED)
            .openWhen(CraftStations::scrapingOpens)
            .build();

    private CraftStations() {
    }

    public static void register() {
        Diegesis.register(LOOM);
        Diegesis.register(SCRAPING);
    }

    static boolean scrapingOpens(Player player, BlockPos pos, BlockState state) {
        return dev.travelboy.handson_tfc.HandsOnConfig.enabled("scraping")
                && !player.isSecondaryUseActive()
                && !state.getValue(ScrapingBlock.WAXED)
                && Helpers.isItem(player.getMainHandItem(), TFCTags.Items.TOOLS_KNIFE)
                && player.level().getBlockEntity(pos) instanceof ScrapingBlockEntity;
    }

    /**
     * One pass of the shuttle is TFC's own push of the loom (its once-a-second pace, its sound, its progress). TFC pushes only for an
     * empty hand, so the hand is emptied for the moment of the push and given back straight after.
     */
    private static final class Weave implements StationLogic {
        Weave(StationContext station) {
        }

        @Override
        public void onCustomAction(StationContext station, Player player, String action, CompoundTag data) {
            if (ACTION_WEAVE.equals(action) && station.blockEntity() instanceof LoomBlockEntity loom
                    && loom.getInventory().getStackInSlot(1).isEmpty()) {
                ItemStack held = player.getMainHandItem();
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                try {
                    loom.onRightClick(player);
                } finally {
                    player.setItemInHand(InteractionHand.MAIN_HAND, held);
                }
            }
        }
    }

    /** A stroke of the knife over a patch: TFC's own scraping of that patch, with TFC's wear on the knife. */
    private static final class Scrape implements StationLogic {
        Scrape(StationContext station) {
        }

        @Override
        public void onCustomAction(StationContext station, Player player, String action, CompoundTag data) {
            if (!ACTION_SCRAPE.equals(action) || !(station.blockEntity() instanceof ScrapingBlockEntity scraping)) {
                return;
            }
            ItemStack knife = player.getMainHandItem();
            if (!Helpers.isItem(knife, TFCTags.Items.TOOLS_KNIFE)) {
                return;
            }
            float x = Mth.clamp(data.getFloat(X), 0.0F, 0.999F);
            float z = Mth.clamp(data.getFloat(Z), 0.0F, 0.999F);
            if (scraping.onClicked(x, z)) {
                Helpers.damageItem(knife, player, InteractionHand.MAIN_HAND);
                if (station.level() instanceof ServerLevel level) {
                    BlockPos pos = station.pos();
                    level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.BROWN_WOOL.defaultBlockState()),
                            pos.getX() + x, pos.getY() + 0.1D, pos.getZ() + z, 3, 0.05D, 0.02D, 0.05D, 0.0D);
                }
            }
        }
    }
}
