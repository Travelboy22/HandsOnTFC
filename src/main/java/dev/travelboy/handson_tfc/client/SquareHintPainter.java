package dev.travelboy.handson_tfc.client;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pockyl.diegesis.api.client.NodePainter;

import dev.travelboy.handson_tfc.HandsOnTFC;

/** A white outline of a square, flat and facing up, marking an empty place where something goes; what lies under it shows through. */
final class SquareHintPainter implements NodePainter {
    private static final ResourceLocation TEXTURE = HandsOnTFC.id("textures/gui/slot_square.png");
    private final float half;

    SquareHintPainter(float size) {
        this.half = size / 2.0F;
    }

    @Override
    public void paint(PoseStack pose, MultiBufferSource buffers, int sceneLight) {
        VertexConsumer out = buffers.getBuffer(RenderType.entityTranslucent(TEXTURE));
        PoseStack.Pose last = pose.last();
        vertex(out, last, -half, -half, 0.0F, 1.0F);
        vertex(out, last, -half, half, 1.0F, 1.0F);
        vertex(out, last, half, half, 1.0F, 0.0F);
        vertex(out, last, half, -half, 0.0F, 0.0F);
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, float x, float z, float u, float v) {
        Vtx.at(out, pose, x, 0.0F, z).color(0xFFFFFFFF).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
    }
}
