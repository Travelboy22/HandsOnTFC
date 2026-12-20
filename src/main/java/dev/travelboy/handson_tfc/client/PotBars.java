package dev.travelboy.handson_tfc.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;

import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import net.dries007.tfc.common.blocks.TFCBlocks;

/**
 * While a pot's view is open, the crossbar it hangs from and its handle are left out of the block, so they do not hide what is
 * in the pot; they come back when the view closes. The pot's block model draws them from the pole across the top and the
 * hanger over the pot; those faces are dropped while the pot is in {@link #OPEN}.
 */
public final class PotBars {
    private static final Set<BlockPos> OPEN = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static final ModelProperty<Boolean> BARE = new ModelProperty<>();

    /**
     * The crossbar and the hanger, in block pixels, as TFC's pot model has them (axis x), and turned a quarter (axis z):
     * min x, y, z, max x, y, z.
     */
    private static final float[][] BARS = {
            {0, 12, 7.5F, 16, 13, 8.5F}, {7.5F, 11, 3, 8.5F, 14, 13},
            {7.5F, 12, 0, 8.5F, 13, 16}, {3, 11, 7.5F, 13, 14, 8.5F}};

    private PotBars() {
    }

    /** Wraps every look of TFC's pot so that it can leave the bars out. */
    static void wrap(ModelEvent.ModifyBakingResult event) {
        Map<net.minecraft.resources.ResourceLocation, BakedModel> models = event.getModels();
        for (Map.Entry<net.minecraft.resources.ResourceLocation, BakedModel> entry : models.entrySet()) {
            if (!(entry.getKey() instanceof ModelResourceLocation id)) {
                continue;
            }
            if ("tfc".equals(id.getNamespace()) && "pot".equals(id.getPath()) && !"inventory".equals(id.getVariant())) {
                entry.setValue(new Bare(entry.getValue()));
            }
        }
    }

    /** Leaves the bars out of the pot at this place while its view is open, and puts them back when it closes. */
    static final class Behavior implements StationBehavior {
        Behavior(StationView view) {
        }

        @Override
        public void onOpen(StationView view) {
            if (view.level().getBlockState(view.pos()).is(TFCBlocks.POT.get())) {
                OPEN.add(view.pos().immutable());
                redraw(view.pos());
            }
        }

        @Override
        public void onClose(StationView view) {
            if (OPEN.remove(view.pos())) {
                redraw(view.pos());
            }
        }
    }

    private static void redraw(BlockPos pos) {
        Minecraft.getInstance().levelRenderer.setBlocksDirty(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ());
    }

    private static final class Bare extends BakedModelWrapper<BakedModel> {
        Bare(BakedModel original) {
            super(original);
        }

        @Override
        public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
            ModelData own = super.getModelData(level, pos, state, data);
            return OPEN.contains(pos) ? own.derive().with(BARE, true).build() : own;
        }

        @Override
        public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random, ModelData data, RenderType type) {
            List<BakedQuad> quads = super.getQuads(state, side, random, data, type);
            if (!Boolean.TRUE.equals(data.get(BARE))) {
                return quads;
            }
            List<BakedQuad> kept = new ArrayList<>(quads.size());
            for (BakedQuad quad : quads) {
                if (!isBar(quad)) {
                    kept.add(quad);
                }
            }
            return kept;
        }
    }

    /** Whether the face lies wholly in the crossbar or the hanger (but not the tops of the poles the crossbar rests on). */
    private static boolean isBar(BakedQuad quad) {
        int[] vertices = quad.getVertices();
        int stride = vertices.length / 4;
        for (float[] box : BARS) {
            boolean inside = true;
            for (int v = 0; v < 4 && inside; v++) {
                float x = Float.intBitsToFloat(vertices[v * stride]) * 16.0F;
                float y = Float.intBitsToFloat(vertices[v * stride + 1]) * 16.0F;
                float z = Float.intBitsToFloat(vertices[v * stride + 2]) * 16.0F;
                inside = x >= box[0] - 0.01F && x <= box[3] + 0.01F && y >= box[1] - 0.01F && y <= box[4] + 0.01F
                        && z >= box[2] - 0.01F && z <= box[5] + 0.01F;
            }
            // A pole's top lies at the crossbar's underside, facing up; the crossbar's own underside faces down.
            if (inside && !(quad.getDirection() == Direction.UP && isFlatAt(vertices, stride, box[1]))) {
                return true;
            }
        }
        return false;
    }

    private static boolean isFlatAt(int[] vertices, int stride, float y) {
        for (int v = 0; v < 4; v++) {
            if (Math.abs(Float.intBitsToFloat(vertices[v * stride + 1]) * 16.0F - y) > 0.01F) {
                return false;
            }
        }
        return true;
    }
}
