package dev.travelboy.handson_tfc.client;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pockyl.diegesis.api.client.NodePainter;
import net.dries007.tfc.config.TFCConfig;

/**
 * TFC's work bar, drawn the way TFC's anvil screen draws it: the strip of the screen around the bar, then the work arrow and the
 * target marks at the very pixels TFC puts them (one pixel of the sheet per point of work). It draws from TFC's own anvil
 * texture, so a resource pack that changes that texture (ticks or numbers on the bar) shows here as on the screen.
 * The card stands in the node's x/y plane, facing +z; the scene turns it to the player.
 */
final class WorkBarPainter implements NodePainter {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("tfc", "textures/gui/anvil.png");
    private static final float SHEET = 256.0F;
    /** The strip of TFC's screen shown: the bar with room above and below it for what a resource pack draws there. */
    private static final int STRIP_X = 4;
    private static final int STRIP_Y = 93;
    private static final int STRIP_WIDTH = 168;
    private static final int STRIP_HEIGHT = 23;
    /** How big one pixel of TFC's screen is here, in scene pixels. */
    private final float pixel;

    private boolean planned;
    private int work;
    private int target;

    WorkBarPainter(float pixel) {
        this.pixel = pixel;
    }

    /** The piece's work and the plan's target, as TFC keeps them; {@code planned} is false while no plan is picked. */
    void show(boolean planned, int work, int target) {
        this.planned = planned;
        this.work = work;
        this.target = target;
    }

    @Override
    public void paint(PoseStack pose, MultiBufferSource buffers, int sceneLight) {
        // Lit as the screen is, whatever the light where the anvil stands.
        int light = LightTexture.FULL_BRIGHT;
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        PoseStack.Pose last = pose.last();
        blit(out, last, light, 0, STRIP_X, STRIP_Y, STRIP_X, STRIP_Y, STRIP_WIDTH, STRIP_HEIGHT);
        if (!planned) {
            return;
        }
        // From here on, TFC's AnvilScreen.renderBg, call for call.
        blit(out, last, light, 1, 11 + work, 104, 176, 0, 5, 5);
        int range = TFCConfig.SERVER.anvilAcceptableWorkRange.get();
        if (range < 2) {
            blit(out, last, light, 1, 11 + target, 98, 181, 0, 5, 5);
            return;
        }
        int low = Math.max(0, target - range);
        int high = Math.min(145, target + range);
        blit(out, last, light, 1, 11 + low, 96, 176, 7, 5, 7);
        blit(out, last, light, 1, 11 + high, 96, 186, 7, 5, 7);
        for (int i = low + 2; i < high - 1; i++) {
            blit(out, last, light, 1, 15 + i, 94, 192, 5, 1, 5);
        }
        if (range > 2) {
            blit(out, last, light, 2, 13 + (high + low) / 2, 94, 181, 5, 5, 5);
        }
    }

    /** One of TFC's blits, at screen pixel x, y (the strip's middle at the node), a layer above the strip per {@code layer}. */
    private void blit(VertexConsumer out, PoseStack.Pose pose, int light, int layer, int x, int y, int u, int v, int width, int height) {
        float middleX = STRIP_X + STRIP_WIDTH / 2.0F;
        float middleY = STRIP_Y + STRIP_HEIGHT / 2.0F;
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
