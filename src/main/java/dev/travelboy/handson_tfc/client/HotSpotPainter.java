package dev.travelboy.handson_tfc.client;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pockyl.diegesis.api.client.NodePainter;

/**
 * The glowing place on the hot piece where the hammer anvil asks for the next blow: a soft round glow lying flat on the piece,
 * with a brighter ring at its edge, gently pulsing. Its colour and size tell the blow: a small pale glint for a light blow, an
 * orange glow for a medium one, a large red one for a heavy one.
 */
final class HotSpotPainter implements NodePainter {
    private static final int SEGMENTS = 24;
    private static final int[] COLOURS = {0, 0xFFF2C8, 0xFF9A2E, 0xFF3A1E};
    private static final float[] RADII = {0.0F, 0.55F, 0.8F, 1.05F};

    /** The ring sits a hair above the glow it edges, so the two never share a plane and flicker. */
    private static final float RING_LIFT = 0.08F;
    private int strength;
    private long shownAt = System.nanoTime();

    /** Which blow to show: 1 light, 2 medium, 3 heavy; 0 hides it. */
    void show(int strength) {
        if (strength != this.strength) {
            this.strength = strength;
            shownAt = System.nanoTime();
        }
    }

    static int colourOf(int strength) {
        return COLOURS[Math.max(0, Math.min(3, strength))];
    }

    @Override
    public void paint(PoseStack pose, MultiBufferSource buffers, int sceneLight) {
        if (strength <= 0) {
            return;
        }
        float seconds = (System.nanoTime() - shownAt) / 1.0E9F;
        // Grows in over a fifth of a second, then breathes.
        float grow = Math.min(1.0F, seconds / 0.2F);
        // A slow, soft breathing (about two seconds a breath), never a flicker: the player may be seizure-sensitive.
        float pulse = 0.9F + 0.1F * (float) Math.sin(seconds * 3.1F);
        float radius = RADII[strength] * grow * (0.95F + 0.05F * pulse);
        int rgb = COLOURS[strength];
        VertexConsumer out = buffers.getBuffer(RenderType.lightning());
        PoseStack.Pose last = pose.last();
        // The glow: bright in the middle, fading to nothing at the edge.
        for (int i = 0; i < SEGMENTS; i++) {
            float a0 = (float) (Math.PI * 2 * i / SEGMENTS);
            float a1 = (float) (Math.PI * 2 * (i + 1) / SEGMENTS);
            quad(out, last, 0.0F, 0.0F, 0.0F, radius, a0, a1, rgb, (int) (170 * pulse), 0);
        }
        // The ring: a thin bright band at the edge, so the place reads clearly from above.
        for (int i = 0; i < SEGMENTS; i++) {
            float a0 = (float) (Math.PI * 2 * i / SEGMENTS);
            float a1 = (float) (Math.PI * 2 * (i + 1) / SEGMENTS);
            quad(out, last, RING_LIFT, radius * 0.86F, radius * 0.86F, radius, a0, a1, rgb, 210, 210);
        }
    }

    /** One slice of a ring between {@code inner} and {@code outer}, flat on the node's top, from angle a0 to a1. */
    private static void quad(VertexConsumer out, PoseStack.Pose pose, float y, float inner, float innerB, float outer, float a0, float a1,
            int rgb, int innerAlpha, int outerAlpha) {
        int r = rgb >> 16 & 0xFF;
        int g = rgb >> 8 & 0xFF;
        int b = rgb & 0xFF;
        float c0 = (float) Math.cos(a0);
        float s0 = (float) Math.sin(a0);
        float c1 = (float) Math.cos(a1);
        float s1 = (float) Math.sin(a1);
        // Both windings, so it shows whichever way the render type culls.
        Vtx.at(out, pose, inner * c0, y, inner * s0).color(r, g, b, innerAlpha).endVertex();
        Vtx.at(out, pose, outer * c0, y, outer * s0).color(r, g, b, outerAlpha).endVertex();
        Vtx.at(out, pose, outer * c1, y, outer * s1).color(r, g, b, outerAlpha).endVertex();
        Vtx.at(out, pose, innerB * c1, y, innerB * s1).color(r, g, b, innerAlpha).endVertex();
        Vtx.at(out, pose, innerB * c1, y, innerB * s1).color(r, g, b, innerAlpha).endVertex();
        Vtx.at(out, pose, outer * c1, y, outer * s1).color(r, g, b, outerAlpha).endVertex();
        Vtx.at(out, pose, outer * c0, y, outer * s0).color(r, g, b, outerAlpha).endVertex();
        Vtx.at(out, pose, inner * c0, y, inner * s0).color(r, g, b, innerAlpha).endVertex();
    }
}
