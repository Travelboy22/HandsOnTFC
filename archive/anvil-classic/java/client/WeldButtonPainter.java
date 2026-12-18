package dev.travelboy.handson_tfc.client;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pockyl.diegesis.api.client.NodePainter;

/**
 * TFC's weld button as its anvil screen draws it: the 18 by 18 button (lit when a weld can be struck now, dark when not) and the
 * weld icon a pixel in. From TFC's own anvil sheet. Flat, facing up, u along +z and the sheet's top toward -x.
 */
final class WeldButtonPainter implements NodePainter {
    private static final float PIXEL = 0.18F;
    private static final float MIDDLE = 9.0F;

    private boolean ready;

    void show(boolean ready) {
        this.ready = ready;
    }

    @Override
    public void paint(PoseStack pose, MultiBufferSource buffers, int sceneLight) {
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(TfcButtonPainter.ownSheet()));
        PoseStack.Pose last = pose.last();
        // TFC: the button from (218, 0) when a weld can be struck, (218, 18) when not; then the icon from (236, 16) at +1, +1.
        quad(out, last, 0.0F, 0, 18, 218, ready ? 0 : 18);
        quad(out, last, 0.06F, 1, 16, 236, 16);
    }

    private static void quad(VertexConsumer out, PoseStack.Pose pose, float y, int at, int size, int u, int v) {
        float near = (at - MIDDLE) * PIXEL;
        float far = (at + size - MIDDLE) * PIXEL;
        float u0 = u / 256.0F;
        float u1 = (u + size) / 256.0F;
        float v0 = v / 256.0F;
        float v1 = (v + size) / 256.0F;
        vertex(out, pose, near, y, near, u0, v0);
        vertex(out, pose, near, y, far, u1, v0);
        vertex(out, pose, far, y, far, u1, v1);
        vertex(out, pose, far, y, near, u0, v1);
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v) {
        out.addVertex(pose, x, y, z).setColor(0xFFFFFFFF).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
