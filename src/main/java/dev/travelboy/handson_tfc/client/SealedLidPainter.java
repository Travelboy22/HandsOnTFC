package dev.travelboy.handson_tfc.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pockyl.diegesis.api.client.NodePainter;

import dev.travelboy.handson_tfc.station.BarrelStation;

/**
 * The lid of a large vessel or a powderkeg, lying on the ground: the very faces TFC's model of the sealed block draws for its lid,
 * so every glaze and every resource pack shows its own lid. A large vessel's lid is the top of its sealed model (its last two and a
 * half pixels: the lid and its knob); a powderkeg's is the sheet that closes it, a pixel thick, two pixels under its rim.
 */
final class SealedLidPainter implements NodePainter {
    private final List<BakedQuad> quads = new ArrayList<>();
    private float bottom;

    /** The lid of this block, sealed; {@code keg} picks the powderkeg's sheet over a vessel's top. */
    SealedLidPainter(BlockState block, boolean keg) {
        BlockState sealed = block;
        if (block.hasProperty(net.dries007.tfc.common.blocks.devices.SealableDeviceBlock.SEALED) && !BarrelStation.sealed(block)) {
            sealed = block.setValue(net.dries007.tfc.common.blocks.devices.SealableDeviceBlock.SEALED, true);
        }
        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(sealed);
        List<BakedQuad> all = new ArrayList<>();
        RandomSource random = RandomSource.create(42L);
        for (Direction side : Direction.values()) {
            all.addAll(model.getQuads(sealed, side, random));
        }
        all.addAll(model.getQuads(sealed, null, random));
        float top = 0.0F;
        for (BakedQuad quad : all) {
            top = Math.max(top, maxY(quad));
        }
        float from = keg ? 14.0F : top - 2.5F;
        float to = keg ? 15.0F : top;
        for (BakedQuad quad : all) {
            if (minY(quad) >= from - 0.01F && maxY(quad) <= to + 0.01F) {
                quads.add(quad);
            }
        }
        bottom = from;
    }

    /** How high the lid's underside lies on the sealed block, in pixels. */
    float bottom() {
        return bottom;
    }

    @Override
    public void paint(PoseStack pose, MultiBufferSource buffers, int sceneLight) {
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS));
        pose.pushPose();
        // From the block's own pixels to the node's, the lid's middle and underside at the node.
        pose.translate(-8.0F, -bottom, -8.0F);
        pose.scale(16.0F, 16.0F, 16.0F);
        for (BakedQuad quad : quads) {
            out.putBulkData(pose.last(), quad, 1.0F, 1.0F, 1.0F, 1.0F, sceneLight, OverlayTexture.NO_OVERLAY, false);
        }
        pose.popPose();
    }

    private static float minY(BakedQuad quad) {
        float y = Float.MAX_VALUE;
        int[] v = quad.getVertices();
        int stride = v.length / 4;
        for (int i = 0; i < 4; i++) {
            y = Math.min(y, Float.intBitsToFloat(v[i * stride + 1]) * 16.0F);
        }
        return y;
    }

    private static float maxY(BakedQuad quad) {
        float y = -Float.MAX_VALUE;
        int[] v = quad.getVertices();
        int stride = v.length / 4;
        for (int i = 0; i < 4; i++) {
            y = Math.max(y, Float.intBitsToFloat(v[i * stride + 1]) * 16.0F);
        }
        return y;
    }
}
