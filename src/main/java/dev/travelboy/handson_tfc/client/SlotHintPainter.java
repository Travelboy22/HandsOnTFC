package dev.travelboy.handson_tfc.client;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pockyl.diegesis.api.client.NodePainter;

/**
 * The faint picture TFC's anvil screen shows in an empty slot (an ingot, the flux, the hammer), laid see-through on the place on
 * the anvil where that item goes. Drawn from TFC's own anvil sheet, the 16 by 16 square of the slot; flat, facing up, u along +z
 * and the sheet's top toward +x.
 */
final class SlotHintPainter implements NodePainter {
    private static final float HALF = 1.15F;
    private static final int SEE_THROUGH = 0x8CFFFFFF;

    private final int u;
    private final int v;

    SlotHintPainter(int u, int v) {
        this.u = u;
        this.v = v;
    }

    @Override
    public void paint(PoseStack pose, MultiBufferSource buffers, int sceneLight) {
        VertexConsumer out = buffers.getBuffer(RenderType.entityTranslucent(TfcButtonPainter.ownSheet()));
        PoseStack.Pose last = pose.last();
        float u0 = u / 256.0F;
        float u1 = (u + 16) / 256.0F;
        float v0 = v / 256.0F;
        float v1 = (v + 16) / 256.0F;
        vertex(out, last, -HALF, -HALF, u0, v1);
        vertex(out, last, -HALF, HALF, u1, v1);
        vertex(out, last, HALF, HALF, u1, v0);
        vertex(out, last, HALF, -HALF, u0, v0);
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, float x, float z, float u, float v) {
        Vtx.at(out, pose, x, 0.0F, z).color(SEE_THROUGH).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
    }
}
