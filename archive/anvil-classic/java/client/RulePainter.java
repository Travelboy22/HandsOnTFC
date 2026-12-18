package dev.travelboy.handson_tfc.client;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pockyl.diegesis.api.client.NodePainter;
import net.dries007.tfc.common.component.forge.ForgeRule;

/**
 * One of the plan's rules as TFC's anvil screen draws it: the rule's frame, whose marks say when the step must come (last, second
 * last, third last, not last, any), tinted green once met and orange until then, and the step's icon inside it. From TFC's own
 * anvil sheet, as the buttons. Flat, facing up, u along +z and the sheet's top toward -x.
 */
final class RulePainter implements NodePainter {
    /** Scene pixels per pixel of TFC's screen (the buttons' 16 are 3.2 here). */
    private static final float PIXEL = 0.2F;
    /** The frame is 20 by 22 at the rule's place, the icon 16 by 16 two pixels in. */
    private static final float MIDDLE_X = 10.0F;
    private static final float MIDDLE_Y = 11.0F;
    private static final int MET = 0xFF00993F;
    private static final int NOT_MET = 0xFFFF6600;

    private ForgeRule rule;
    private boolean met;

    void show(ForgeRule rule, boolean met) {
        this.rule = rule;
        this.met = met;
    }

    @Override
    public void paint(PoseStack pose, MultiBufferSource buffers, int sceneLight) {
        if (rule == null) {
            return;
        }
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(TfcButtonPainter.ownSheet()));
        PoseStack.Pose last = pose.last();
        // TFC: the icon at (61, 13) from (iconX, iconY - 16), then the frame at (59, 13) from (198, overlayY), tinted.
        quad(out, last, 0.0F, 2, 0, 16, 16, rule.iconX(), rule.iconY() - 16, 0xFFFFFFFF);
        quad(out, last, 0.06F, 0, 0, 20, 22, 198, rule.overlayY(), met ? MET : NOT_MET);
    }

    private static void quad(VertexConsumer out, PoseStack.Pose pose, float y, int x0, int y0, int width, int height, int u, int v,
            int color) {
        float near = (y0 - MIDDLE_Y) * PIXEL;
        float far = (y0 + height - MIDDLE_Y) * PIXEL;
        float left = (x0 - MIDDLE_X) * PIXEL;
        float right = (x0 + width - MIDDLE_X) * PIXEL;
        float u0 = u / 256.0F;
        float u1 = (u + width) / 256.0F;
        float v0 = v / 256.0F;
        float v1 = (v + height) / 256.0F;
        vertex(out, pose, near, y, left, u0, v0, color);
        vertex(out, pose, near, y, right, u1, v0, color);
        vertex(out, pose, far, y, right, u1, v1, color);
        vertex(out, pose, far, y, left, u0, v1, color);
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v, int color) {
        out.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
