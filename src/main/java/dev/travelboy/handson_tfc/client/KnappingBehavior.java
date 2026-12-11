package dev.travelboy.handson_tfc.client;

import java.util.Optional;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import com.pockyl.diegesis.api.client.DiegesisParticles;
import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.event.SceneEvent;
import com.pockyl.diegesis.api.scene.Visual;
import com.pockyl.diegesis.api.state.StationState;
import net.dries007.tfc.util.data.KnappingType;

import dev.travelboy.handson_tfc.station.KnappingStation;

/**
 * The piece in front of the face: 25 small squares of the material, row by row as in TFC's screen. A click knocks a square off;
 * squares the server says are gone hide. The squares are drawn as the material's block: the raw rock of a loose rock, clay, fire
 * clay, leather as tanned brown, a horn as bone.
 */
final class KnappingBehavior implements StationBehavior {
    private static final String CELL = "cell_";
    private static final int SQUARES = 25;

    KnappingBehavior(StationView view) {
    }

    @Override
    public void onSceneReady(StationView view) {
        Visual look = Visual.ofBlock(materialOf(view.heldStack()).defaultBlockState());
        for (int i = 0; i < SQUARES; i++) {
            view.node(CELL + i).ifPresent(node -> node.setVisual(look));
        }
        refresh(view);
    }

    @Override
    public void onStateChanged(StationView view, StationState.Changes changes) {
        if (changes.data()) {
            refresh(view);
        }
    }

    private void refresh(StationView view) {
        CompoundTag data = view.state().data();
        int bits = data.contains(KnappingStation.PATTERN) ? data.getInt(KnappingStation.PATTERN) : (1 << SQUARES) - 1;
        for (int i = 0; i < SQUARES; i++) {
            boolean standing = ((bits >> i) & 1) == 1;
            view.node(CELL + i).ifPresent(node -> node.setVisible(standing));
        }
    }

    @Override
    public void onEvent(StationView view, SceneEvent event) {
        if (event instanceof SceneEvent.Click click && click.button() == 0 && click.node().startsWith(CELL)) {
            int index;
            try {
                index = Integer.parseInt(click.node().substring(CELL.length()));
            } catch (NumberFormatException e) {
                return;
            }
            CompoundTag data = new CompoundTag();
            data.putInt(KnappingStation.INDEX, index);
            view.sendAction(KnappingStation.ACTION_KNOCK, data);
            view.node(click.node()).ifPresent(node -> node.setVisible(false));
            KnappingType type = KnappingType.get(view.heldStack());
            if (type != null) {
                view.playSound(type.clickSound().value(), click.node(), 0.8F, 1.0F);
                if (type.spawnsParticles()) {
                    view.spawnParticles(DiegesisParticles.DUST, click.node(), 4, 0xFF9A9A9A);
                }
            }
            view.playGesture("press");
        }
    }

    /** The block the squares are drawn as. */
    static Block materialOf(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String path = id.getPath();
        if (path.startsWith("rock/loose/") || path.startsWith("rock/mossy_loose/")) {
            String rock = path.substring(path.lastIndexOf('/') + 1);
            Optional<Block> raw = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "rock/raw/" + rock));
            if (raw.isPresent()) {
                return raw.get();
            }
        }
        if (stack.getItem() instanceof BlockItem blockItem) {
            return blockItem.getBlock();
        }
        if (path.contains("fire_clay")) {
            return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("tfc", "fire_clay_block")).orElse(Blocks.CLAY);
        }
        if (path.contains("clay")) {
            return Blocks.CLAY;
        }
        if (path.contains("leather") || path.contains("hide")) {
            return Blocks.BROWN_TERRACOTTA;
        }
        if (path.contains("insulation")) {
            return Blocks.HAY_BLOCK;
        }
        if (path.contains("horn")) {
            return Blocks.BONE_BLOCK;
        }
        return Blocks.STONE;
    }
}
