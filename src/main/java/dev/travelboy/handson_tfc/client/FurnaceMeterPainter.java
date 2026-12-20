package dev.travelboy.handson_tfc.client;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pockyl.diegesis.api.client.NodePainter;

/**
 * One of the two meters of TFC's blast furnace screen, the ore meter or the fuel meter, drawn from TFC's own screen sheet exactly
 * as its screen draws them (BlastFurnaceScreen.renderCapacityLimitedFillMeter): a 10 by 66 meter whose outline rises with the
 * chimney (the furnace's capacity out of the most a full chimney holds) and whose fill rises with what is in it; the ore fill is
 * the lit one while the furnace burns. A resource pack's look shows here too. Drawn in the node's x/y plane facing +z, its middle at
 * the node, one screen pixel to {@code pixel} scene pixels.
 */
final class FurnaceMeterPainter implements NodePainter {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("tfc", "textures/gui/blast_furnace.png");
    private static final float SHEET = 256.0F;
    private static final int WIDTH = 10;
    private static final int HEIGHT = 66;

    private final boolean fuel;
    private final float pixel;
    private int count;
    private int capacity;
    private int max = 1;
    private boolean lit;

    FurnaceMeterPainter(boolean fuel, float pixel) {
        this.fuel = fuel;
        this.pixel = pixel;
    }

    void show(int count, int capacity, int max, boolean lit) {
        this.count = count;
        this.capacity = capacity;
        this.max = Math.max(1, max);
        this.lit = lit;
    }

    @Override
    public void paint(PoseStack pose, MultiBufferSource buffers, int sceneLight) {
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        PoseStack.Pose last = pose.last();
        int light = LightTexture.FULL_BRIGHT;
        int fillU = fuel ? 206 : lit ? 216 : 226;
        // From here, TFC's renderCapacityLimitedFillMeter, with the meter's top left at 0, 0.
        if (capacity == 0) {
            blit(out, last, light, 0, 0, 0, 246, 0, WIDTH, HEIGHT);
        } else if (count == 0) {
            int room = 64 * capacity / max;
            blit(out, last, light, 0, 0, 64 - room, 236, 0, WIDTH, 1 + room);
        } else {
            int room = 64 * capacity / max;
            int filled = 64 * count / max;
            blit(out, last, light, 0, 0, 64 - room, 236, 0, WIDTH, 1 + room - filled);
            blit(out, last, light, 1, 0, 65 - filled, fillU, 1, WIDTH, filled);
        }
    }

    /** One of TFC's blits, at meter pixel x, y (the meter's middle at the node), a layer above the last per {@code layer}. */
    private void blit(VertexConsumer out, PoseStack.Pose pose, int light, int layer, int x, int y, int u, int v, int width, int height) {
        if (height <= 0) {
            return;
        }
        float left = (x - WIDTH / 2.0F) * pixel;
        float right = (x + width - WIDTH / 2.0F) * pixel;
        float top = (HEIGHT / 2.0F - y) * pixel;
        float bottom = (HEIGHT / 2.0F - y - height) * pixel;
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
