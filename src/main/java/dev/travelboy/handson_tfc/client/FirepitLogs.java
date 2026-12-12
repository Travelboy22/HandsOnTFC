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
 * The firepit's waiting logs: TFC's fuel slots 0 to 2 (the burning log is out of the slots, TFC takes it as it catches) lean on the stones on the pit's east side
 * (the player's left in the firepit's view, which always looks from the north), each drawn as its own log, bark and rings of
 * its wood, never alight. While the pit burns, one log lies in the fire.
 */
public final class FirepitLogs {
    /** Where a waiting slot's log lies along the pit's side: the next to burn (slot 0) nearest the player (north). */
    private static final float[] ALONG = {2.5F / 16.0F, 6.5F / 16.0F, 10.5F / 16.0F};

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

    /** The log in the fire while it burns: TFC's own first log, glowing. */
    public static BakedModel burning() {
        return Minecraft.getInstance().getModelManager().getModel(net.minecraft.client.resources.model.ModelResourceLocation.standalone(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("tfc", "block/firepit_log_1_red")));
    }

    public static BakedModel model(BlockState log) {
        return Minecraft.getInstance().getBlockRenderer().getBlockModel(log);
    }

    /**
     * Draws the log as a piece 8 pixels long and 3 thick (the pose already leaned): its bark and its ring ends from the wood's own
     * textures, two texture pixels to each pixel of the log, the same for every wood.
     */
    public static void draw(PoseStack pose, VertexConsumer out, BlockState log, int light) {
        BakedModel model = model(log);
        RandomSource random = RandomSource.create(42L);
        TextureAtlasSprite bark = sprite(model, log, Direction.NORTH, random);
        TextureAtlasSprite rings = sprite(model, log, Direction.EAST, random);
        PoseStack.Pose last = pose.last();
        float l = 0.5F;
        float t = 3.0F / 16.0F;
        // Bark: 16 by 6 pixels of the bark texture, two to each pixel of the log both ways, the same for every wood.
        float bu0 = bark.getU(0.0F);
        float bu1 = bark.getU(1.0F);
        float bv0 = bark.getV(0.0F);
        float bv1 = bark.getV(6.0F / 16.0F);
        quad(out, last, light, 0.80F, 0, 0, -1, bu0, bv0, bu1, bv1, l, t, 0, 0, t, 0, 0, 0, 0, l, 0, 0);
        quad(out, last, light, 0.80F, 0, 0, 1, bu0, bv0, bu1, bv1, 0, t, t, l, t, t, l, 0, t, 0, 0, t);
        quad(out, last, light, 1.00F, 0, 1, 0, bu0, bv0, bu1, bv1, 0, t, 0, l, t, 0, l, t, t, 0, t, t);
        quad(out, last, light, 0.50F, 0, -1, 0, bu0, bv0, bu1, bv1, 0, 0, t, l, 0, t, l, 0, 0, 0, 0, 0);
        // Ends: the middle 6 by 6 of the wood's rings, two to a pixel as the bark.
        float ru0 = rings.getU(5.0F / 16.0F);
        float ru1 = rings.getU(11.0F / 16.0F);
        float rv0 = rings.getV(5.0F / 16.0F);
        float rv1 = rings.getV(11.0F / 16.0F);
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
