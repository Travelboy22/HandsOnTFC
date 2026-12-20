package dev.travelboy.handson_tfc.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pockyl.diegesis.api.client.NodePainter;
import net.dries007.tfc.common.capabilities.heat.Heat;

/**
 * How hot the piece on the anvil is: a bar on the anvil's front, turned to face the camera, filled from the left in TFC's colour
 * for the heat and emptying as the piece cools. Two lines cross it: where welding stops (Weld) and where working stops (Work); once
 * the fill falls left of a line, that can no longer be done; Weld is named over the bar and Work under it. The card lies in the
 * node's x/y plane facing +z.
 */
final class AnvilHeatPainter implements NodePainter {
    /** The bar's size in scene pixels. */
    private static final float WIDTH = 7.5F;
    private static final float HEIGHT = 0.9F;
    private static final float BORDER = 0.22F;
    private static final float TEXT_SCALE = 0.055F;
    private static final int WORK_COLOUR = 0xFFB050;
    private static final int WELD_COLOUR = 0xFFF4D8;

    private boolean shown;
    private float temperature;
    private float shownTemperature = -1.0F;
    private float work;
    private float weld;

    /** The piece's heat, and where it can be worked and welded; {@code shown} false hides the bar (no piece, or none that heats). */
    void show(boolean shown, float temperature, float work, float weld) {
        this.shown = shown;
        this.temperature = temperature;
        this.work = work;
        this.weld = weld;
        if (!shown) {
            shownTemperature = -1.0F;
        }
    }

    @Override
    public void paint(PoseStack pose, MultiBufferSource buffers, int sceneLight) {
        if (!shown) {
            return;
        }
        // Eases toward the heat, so the bar runs down smoothly between the item's updates.
        shownTemperature = shownTemperature < 0.0F ? temperature : shownTemperature + (temperature - shownTemperature) * 0.15F;
        float max = Math.max(Heat.maxVisibleTemperature(), weld * 1.1F);
        float left = -WIDTH / 2.0F;
        float fill = WIDTH * clamp(shownTemperature / max);
        float workX = left + WIDTH * clamp(work / max);
        float weldX = left + WIDTH * clamp(weld / max);

        VertexConsumer out = buffers.getBuffer(RenderType.debugQuads());
        Matrix4f m = pose.last().pose();
        // The frame, the empty track, the heat, then the two lines over it; each a hair nearer the camera than the last.
        rect(out, m, left - BORDER, -BORDER, left + WIDTH + BORDER, HEIGHT + BORDER, 0.00F, 0x000000, 190);
        rect(out, m, left, 0.0F, left + WIDTH, HEIGHT, 0.02F, 0x3A3A3A, 220);
        if (fill > 0.0F) {
            rect(out, m, left, 0.0F, left + fill, HEIGHT, 0.04F, heatColour(shownTemperature), 255);
        }
        if (weld > 0.0F) {
            rect(out, m, weldX - 0.09F, -BORDER - 0.2F, weldX + 0.09F, HEIGHT + BORDER + 0.2F, 0.06F, WELD_COLOUR, 255);
        }
        if (work > 0.0F) {
            rect(out, m, workX - 0.09F, -BORDER - 0.2F, workX + 0.09F, HEIGHT + BORDER + 0.2F, 0.06F, WORK_COLOUR, 255);
        }
        // The names of the lines: Weld over the bar, Work under it.
        Font font = Minecraft.getInstance().font;
        if (work > 0.0F) {
            label(pose, buffers, font, Component.translatable("handson_tfc.anvil.heat.work"), workX, WORK_COLOUR, false);
        }
        if (weld > 0.0F) {
            label(pose, buffers, font, Component.translatable("handson_tfc.anvil.heat.weld"), weldX, WELD_COLOUR, true);
        }
    }

    private static float clamp(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    /** TFC's own colour for the heat (the one its tooltips use), dimmed to a dull red while still below any glow. */
    private static int heatColour(float temperature) {
        Heat heat = Heat.getHeat(temperature);
        Integer colour = heat == null ? null : heat.getColor().getColor();
        return colour == null ? 0x7A2A1A : colour;
    }

    /** A line's name, over the bar ({@code above}) or under it, so the two never run into each other. */
    private static void label(PoseStack pose, MultiBufferSource buffers, Font font, Component text, float x, int colour, boolean above) {
        pose.pushPose();
        pose.translate(x, above ? HEIGHT + BORDER + 0.3F : -BORDER - 0.3F - font.lineHeight * TEXT_SCALE, 0.08F);
        pose.scale(TEXT_SCALE, -TEXT_SCALE, TEXT_SCALE);
        float width = font.width(text);
        font.drawInBatch(text, -width / 2.0F, -font.lineHeight, 0xFF000000 | colour, true, pose.last().pose(), buffers,
                Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        pose.popPose();
    }

    /** A flat rectangle in the card's plane at depth z, drawn both ways round so it shows whatever the culling. */
    private static void rect(VertexConsumer out, Matrix4f m, float x0, float y0, float x1, float y1, float z, int rgb, int alpha) {
        int r = rgb >> 16 & 0xFF;
        int g = rgb >> 8 & 0xFF;
        int b = rgb & 0xFF;
        Vtx.at(out, m, x0, y0, z).color(r, g, b, alpha).endVertex();
        Vtx.at(out, m, x1, y0, z).color(r, g, b, alpha).endVertex();
        Vtx.at(out, m, x1, y1, z).color(r, g, b, alpha).endVertex();
        Vtx.at(out, m, x0, y1, z).color(r, g, b, alpha).endVertex();
        Vtx.at(out, m, x0, y1, z).color(r, g, b, alpha).endVertex();
        Vtx.at(out, m, x1, y1, z).color(r, g, b, alpha).endVertex();
        Vtx.at(out, m, x1, y0, z).color(r, g, b, alpha).endVertex();
        Vtx.at(out, m, x0, y0, z).color(r, g, b, alpha).endVertex();
    }
}
