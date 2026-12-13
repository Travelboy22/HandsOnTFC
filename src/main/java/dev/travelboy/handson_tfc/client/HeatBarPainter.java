package dev.travelboy.handson_tfc.client;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.pockyl.diegesis.api.client.NodePainter;
import net.dries007.tfc.common.component.heat.Heat;

/**
 * TFC's firepit thermometer, drawn the way TFC's firepit screen draws it: the panel with the coloured bar, then the marker at the
 * very pixel TFC puts it for the fire's heat. It draws from TFC's own firepit texture, so a resource pack's look shows here too.
 * The card lies in the node's x/y plane facing +z, turned half round in that plane so that, laid flat, the hot end is away from
 * the player.
 */
final class HeatBarPainter implements NodePainter {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("tfc", "textures/gui/fire_pit.png");
    private static final float SHEET = 256.0F;
    /** The thermometer's panel on TFC's screen. */
    private static final int PANEL_X = 29;
    private static final int PANEL_Y = 14;
    private static final int PANEL_WIDTH = 17;
    private static final int PANEL_HEIGHT = 74;
    /** How big one pixel of TFC's screen is here, in scene pixels. */
    private final float pixel;
    private float temperature;

    HeatBarPainter(float pixel) {
        this.pixel = pixel;
    }

    void show(float temperature) {
        this.temperature = temperature;
    }

    @Override
    public void paint(PoseStack pose, MultiBufferSource buffers, int sceneLight) {
        int light = LightTexture.FULL_BRIGHT;
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        pose.pushPose();
        pose.mulPose(Axis.ZP.rotationDegrees(180.0F));
        PoseStack.Pose last = pose.last();
        blit(out, last, light, 0, PANEL_X, PANEL_Y, PANEL_X, PANEL_Y, PANEL_WIDTH, PANEL_HEIGHT);
        // From here on, TFC's FirepitScreen.renderBg.
        int scaled = Heat.scaleTemperatureForGui(temperature);
        if (scaled > 0) {
            blit(out, last, light, 1, 30, 76 - Math.min(51, scaled), 176, 0, 15, 5);
        }
        pose.popPose();
    }

    /** One of TFC's blits, at screen pixel x, y (the panel's middle at the node), a layer above the panel per {@code layer}. */
    private void blit(VertexConsumer out, PoseStack.Pose pose, int light, int layer, int x, int y, int u, int v, int width, int height) {
        float middleX = PANEL_X + PANEL_WIDTH / 2.0F;
        float middleY = PANEL_Y + PANEL_HEIGHT / 2.0F;
        float left = (x - middleX) * pixel;
        float right = (x + width - middleX) * pixel;
        float top = (middleY - y) * pixel;
        float bottom = (middleY - y - height) * pixel;
        float z = layer * 0.002F;
        float u0 = u / SHEET;
        float u1 = (u + width) / SHEET;
        float v0 = v / SHEET;
        float v1 = (v + height) / SHEET;
        vertex(out, pose, left, bottom, z, u0, v1, light);
        vertex(out, pose, right, bottom, z, u1, v1, light);
        vertex(out, pose, right, top, z, u1, v0, light);
        vertex(out, pose, left, top, z, u0, v0, light);
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v, int light) {
        out.addVertex(pose, x, y, z).setColor(0xFFFFFFFF).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(pose, 0.0F, 0.0F, 1.0F);
    }
}
