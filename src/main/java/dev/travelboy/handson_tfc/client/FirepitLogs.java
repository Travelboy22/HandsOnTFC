package dev.travelboy.handson_tfc.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

/**
 * The firepit's waiting logs: TFC's fuel slots 1 to 3 (the logs after the burning one) lean on the stones on the pit's east side
 * (the player's left in the firepit's view, which always looks from the north), each drawn as its own log, bark and rings of
 * its wood, never alight. Slot 0, the burning log, lies in the fire as TFC draws it.
 */
public final class FirepitLogs {
    /** Where a waiting slot's log lies along the pit's side; the newest (slot 3) nearest the player, on the north. */
    private static final float[] ALONG = {0.0F, 10.5F / 16.0F, 6.5F / 16.0F, 2.5F / 16.0F};

    private FirepitLogs() {
    }

    /** The log block this fuel is, lying east to west; null for fuel that is not a block. */
    public static BlockState log(ItemStack fuel) {
        if (!(fuel.getItem() instanceof BlockItem item)) {
            return null;
        }
        BlockState state = item.getBlock().defaultBlockState();
        return state.hasProperty(RotatedPillarBlock.AXIS) ? state.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X) : state;
    }

    public static BakedModel model(BlockState log) {
        return Minecraft.getInstance().getBlockRenderer().getBlockModel(log);
    }

    /**
     * Draws the log as a piece 8 pixels long and 3 thick (the pose already leaned): its bark cut from the wood's own bark at the
     * block's pixel size, the same for every wood, and its two ends showing the wood's rings.
     */
    public static void draw(PoseStack pose, VertexConsumer out, BlockState log, int light) {
        BakedModel model = model(log);
        RandomSource random = RandomSource.create(42L);
        TextureAtlasSprite bark = sprite(model, log, Direction.NORTH, random);
        TextureAtlasSprite rings = sprite(model, log, Direction.EAST, random);
        PoseStack.Pose last = pose.last();
        float l = 0.5F;
        float t = 3.0F / 16.0F;
        // Bark: 8 by 3 pixels of the bark texture, not squeezed.
        float bu0 = bark.getU(0.0F);
        float bu1 = bark.getU(0.5F);
        float bv0 = bark.getV(0.0F);
        float bv1 = bark.getV(3.0F / 16.0F);
        quad(out, last, light, 0.80F, 0, 0, -1, bu0, bv0, bu1, bv1, l, t, 0, 0, t, 0, 0, 0, 0, l, 0, 0);
        quad(out, last, light, 0.80F, 0, 0, 1, bu0, bv0, bu1, bv1, 0, t, t, l, t, t, l, 0, t, 0, 0, t);
        quad(out, last, light, 1.00F, 0, 1, 0, bu0, bv0, bu1, bv1, 0, t, 0, l, t, 0, l, t, t, 0, t, t);
        quad(out, last, light, 0.50F, 0, -1, 0, bu0, bv0, bu1, bv1, 0, 0, t, l, 0, t, l, 0, 0, 0, 0, 0);
        // Ends: the wood's rings.
        float ru0 = rings.getU0();
        float ru1 = rings.getU1();
        float rv0 = rings.getV0();
        float rv1 = rings.getV1();
        quad(out, last, light, 0.65F, 1, 0, 0, ru0, rv0, ru1, rv1, l, t, t, l, t, 0, l, 0, 0, l, 0, t);
        quad(out, last, light, 0.65F, -1, 0, 0, ru0, rv0, ru1, rv1, 0, t, 0, 0, t, t, 0, 0, t, 0, 0, 0);
    }

    private static TextureAtlasSprite sprite(BakedModel model, BlockState log, Direction face, RandomSource random) {
        List<BakedQuad> quads = model.getQuads(log, face, random);
        return quads.isEmpty() ? model.getParticleIcon() : quads.getFirst().getSprite();
    }

    /** One face, corners top-left, top-right, bottom-right, bottom-left as seen from outside. */
    private static void quad(VertexConsumer out, PoseStack.Pose pose, int light, float shade, float nx, float ny, float nz,
            float u0, float v0, float u1, float v1, float... corners) {
        int c = (int) (shade * 255.0F);
        int color = 0xFF000000 | c << 16 | c << 8 | c;
        float[] us = {u0, u1, u1, u0};
        float[] vs = {v0, v0, v1, v1};
        // Counter-clockwise as seen from outside, as Minecraft draws a face's front.
        for (int k : new int[] {0, 3, 2, 1}) {
            out.addVertex(pose, corners[k * 3], corners[k * 3 + 1], corners[k * 3 + 2]).setColor(color).setUv(us[k], vs[k])
                    .setLight(light).setNormal(pose, nx, ny, nz);
        }
    }

    /**
     * Turns the pose (the pit's own corner, unturned) so the log drawn there (from 0 to 8 pixels along x), its low
     * end on the ground east of the pit and its high end resting on the stones.
     */
    public static void lean(PoseStack pose, int slot) {
        pose.translate(22.5F / 16.0F, 0.0F, ALONG[slot]);
        pose.mulPose(Axis.ZP.rotationDegrees(-22.5F));
        pose.translate(-0.5F, 0.0F, 0.0F);
    }
}
