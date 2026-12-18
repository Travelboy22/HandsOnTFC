package dev.travelboy.handson_tfc.client;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import com.mojang.blaze3d.platform.NativeImage;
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
    private static final int STRIP_BOTTOM = 116;
    /**
     * The rows over the bar where TFC draws the bottoms of its buttons, and where a resource pack may write the bar's numbers
     * (Perfected Anvil Helper puts 0 to 140 there). Shown only when the texture in use changes them from TFC's own.
     */
    private static final int LABEL_Y = 86;
    /** The strip's top: {@link #STRIP_Y}, or {@link #LABEL_Y} under a pack that writes over the bar; -1 until looked at. */
    private static int stripTop = -1;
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
        int top = stripTop();
        blit(out, last, light, 0, STRIP_X, top, STRIP_X, top, STRIP_WIDTH, STRIP_BOTTOM - top);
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
        float middleY = (STRIP_Y + STRIP_BOTTOM) / 2.0F;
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

    /** Forgets what the texture looked like, after resource packs change. */
    static void forget() {
        stripTop = -1;
    }

    private static int stripTop() {
        if (stripTop < 0) {
            stripTop = labelsOverBar() ? LABEL_Y : STRIP_Y;
        }
        return stripTop;
    }

    /** Whether the anvil texture in use differs from TFC's own in the rows over the bar. */
    private static boolean labelsOverBar() {
        List<Resource> stack = Minecraft.getInstance().getResourceManager().getResourceStack(TEXTURE);
        if (stack.size() < 2) {
            return false;
        }
        try (NativeImage own = read(stack.getFirst()); NativeImage used = read(stack.getLast())) {
            if (own.getWidth() != used.getWidth() || own.getHeight() != used.getHeight()) {
                return true;
            }
            int scale = own.getWidth() / 256;
            for (int y = LABEL_Y * scale; y < STRIP_Y * scale; y++) {
                for (int x = STRIP_X * scale; x < (STRIP_X + STRIP_WIDTH) * scale; x++) {
                    if (own.getPixelRGBA(x, y) != used.getPixelRGBA(x, y)) {
                        return true;
                    }
                }
            }
            return false;
        } catch (IOException e) {
            return false;
        }
    }

    private static NativeImage read(Resource resource) throws IOException {
        try (InputStream in = resource.open()) {
            return NativeImage.read(in);
        }
    }
}
