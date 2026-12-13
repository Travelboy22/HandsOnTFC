package dev.travelboy.handson_tfc.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pockyl.diegesis.api.client.NodePainter;

/**
 * The box at the top of TFC's crucible screen: what the melt is, and each metal in it with its share, scrolled with the wheel
 * when there are more lines than fit. Drawn from TFC's own crucible texture and in TFC's own words, standing in the node's x/y
 * plane and facing +z.
 */
final class CrucibleContentsPainter implements NodePainter {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("tfc", "textures/gui/crucible.png");
    private static final float SHEET = 256.0F;
    /** The box on TFC's screen, its scroll track and handle. */
    private static final int BOX_X = 6;
    private static final int BOX_Y = 7;
    private static final int BOX_W = 164;
    private static final int BOX_H = 72;
    private static final int HANDLE_X = 154;
    private static final int HANDLE_TOP = 11;
    private static final int HANDLE_TRAVEL = 49;
    /** Lines of metal that fit under the melt's name. */
    static final int ROWS = 5;
    private static final int TEXT = 0x404040;

    private final float pixel;
    private Component title = Component.empty();
    private final List<Component> lines = new ArrayList<>();
    private int scroll;

    CrucibleContentsPainter(float pixel) {
        this.pixel = pixel;
    }

    void show(Component title, List<Component> lines) {
        this.title = title;
        this.lines.clear();
        this.lines.addAll(lines);
        scroll = Math.max(0, Math.min(scroll, lines.size() - ROWS));
    }

    /** Scrolls by whole lines; false when there is nothing to scroll. */
    boolean scroll(int by) {
        int most = Math.max(0, lines.size() - ROWS);
        int next = Math.max(0, Math.min(most, scroll + by));
        boolean moved = next != scroll;
        scroll = next;
        return moved || most > 0;
    }

    /**
     * A point on the box, in the box's own frame in scene pixels (x right, y up, from the box's middle), as TFC's screen pixels.
     */
    float screenX(float boxX) {
        return BOX_X + BOX_W / 2.0F + boxX / pixel;
    }

    float screenY(float boxY) {
        return BOX_Y + BOX_H / 2.0F - boxY / pixel;
    }

    /** Whether a screen point is on the scroll track, where a press takes hold of the handle. */
    boolean onTrack(float x, float y) {
        return lines.size() > ROWS && x >= HANDLE_X - 2 && x <= HANDLE_X + 14 && y >= HANDLE_TOP - 2 && y <= HANDLE_TOP + HANDLE_TRAVEL + 17;
    }

    /** Puts the handle's middle at screen height y, as dragging it on TFC's screen does. */
    void dragTo(float y) {
        int most = Math.max(0, lines.size() - ROWS);
        if (most == 0) {
            return;
        }
        float along = (y - HANDLE_TOP - 7.5F) / HANDLE_TRAVEL;
        scroll = Math.max(0, Math.min(most, Math.round(along * most)));
    }

    @Override
    public void paint(PoseStack pose, MultiBufferSource buffers, int sceneLight) {
        int light = LightTexture.FULL_BRIGHT;
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        PoseStack.Pose last = pose.last();
        blit(out, last, light, 0, BOX_X, BOX_Y, BOX_X, BOX_Y, BOX_W, BOX_H);
        int most = Math.max(0, lines.size() - ROWS);
        int handle = most == 0 ? 0 : Math.round(HANDLE_TRAVEL * (float) scroll / most);
        blit(out, last, light, 1, HANDLE_X, HANDLE_TOP + handle, 176, 7, 12, 15);
        Font font = Minecraft.getInstance().font;
        pose.pushPose();
        // Screen pixels to scene pixels, y down as on the screen, from the box's middle; a hair in front of the box.
        float middleX = BOX_X + BOX_W / 2.0F;
        float middleY = BOX_Y + BOX_H / 2.0F;
        pose.translate(-middleX * pixel, middleY * pixel, 0.006F);
        pose.scale(pixel, -pixel, pixel);
        font.drawInBatch(title, 10, 11, TEXT, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, light);
        for (int i = 0; i < ROWS && scroll + i < lines.size(); i++) {
            font.drawInBatch(lines.get(scroll + i), 10, 24 + i * 10, TEXT, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0,
                    light);
        }
        pose.popPose();
    }

    private void blit(VertexConsumer out, PoseStack.Pose pose, int light, int layer, int x, int y, int u, int v, int width, int height) {
        float middleX = BOX_X + BOX_W / 2.0F;
        float middleY = BOX_Y + BOX_H / 2.0F;
        float left = (x - middleX) * pixel;
        float right = (x + width - middleX) * pixel;
        float top = (middleY - y) * pixel;
        float bottom = (middleY - y - height) * pixel;
        float z = layer * 0.002F;
        vertex(out, pose, left, bottom, z, u / SHEET, (v + height) / SHEET, light);
        vertex(out, pose, right, bottom, z, (u + width) / SHEET, (v + height) / SHEET, light);
        vertex(out, pose, right, top, z, (u + width) / SHEET, v / SHEET, light);
        vertex(out, pose, left, top, z, u / SHEET, v / SHEET, light);
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v, int light) {
        out.addVertex(pose, x, y, z).setColor(0xFFFFFFFF).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(pose, 0.0F, 0.0F, 1.0F);
    }
}
