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

/** The faint log on the empty fuel place: TFC's oak log item picture in grey, see-through, flat, facing up. */
final class LogHintPainter implements NodePainter {
    private static final ResourceLocation TEXTURE = HandsOnTFC.id("textures/gui/log_hint.png");
    private static final float HALF = 2.2F;
    private static final int SEE_THROUGH = 0x9CFFFFFF;

    @Override
    public void paint(PoseStack pose, MultiBufferSource buffers, int sceneLight) {
        VertexConsumer out = buffers.getBuffer(RenderType.entityTranslucent(TEXTURE));
        PoseStack.Pose last = pose.last();
        // The picture's top toward +z (away from the player), its left toward +x (the player's left).
        vertex(out, last, HALF, HALF, 0.0F, 0.0F);
        vertex(out, last, HALF, -HALF, 0.0F, 1.0F);
        vertex(out, last, -HALF, -HALF, 1.0F, 1.0F);
        vertex(out, last, -HALF, HALF, 1.0F, 0.0F);
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, float x, float z, float u, float v) {
        Vtx.at(out, pose, x, 0.0F, z).color(SEE_THROUGH).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
    }
}
