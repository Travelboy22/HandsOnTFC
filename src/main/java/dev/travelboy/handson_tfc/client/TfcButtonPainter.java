package dev.travelboy.handson_tfc.client;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pockyl.diegesis.api.client.NodePainter;

import dev.travelboy.handson_tfc.HandsOnTFC;

/**
 * One of TFC's anvil buttons lying flat: the button square and its icon, drawn as TFC's screen draws them (the square at the
 * button's place on the sheet, the 16 by 16 icon over it). They come from TFC's own anvil texture, the one in TFC's jar, so the
 * buttons stay readable under resource packs that lay that sheet out for another TFC version; the work bar follows the pack.
 * Faces up, u along +z and the sheet's top toward -x, 3.2 scene pixels across.
 */
final class TfcButtonPainter implements NodePainter {
    private static final ResourceLocation SHEET = ResourceLocation.fromNamespaceAndPath("tfc", "textures/gui/anvil.png");
    private static final ResourceLocation OWN = HandsOnTFC.id("tfc_anvil_own");
    private static final float HALF = 1.6F;
    private static boolean loaded;

    private int squareX;
    private int squareY;
    private int iconX;
    private int iconY;
    private int tint = 0xFFFFFFFF;

    TfcButtonPainter(int squareX, int squareY, int iconX, int iconY) {
        show(squareX, squareY, iconX, iconY, 0xFFFFFFFF);
    }

    void show(int squareX, int squareY, int iconX, int iconY, int tint) {
        this.squareX = squareX;
        this.squareY = squareY;
        this.iconX = iconX;
        this.iconY = iconY;
        this.tint = tint;
    }

    /** Forgets TFC's own sheet, after resource packs change. */
    static void forget() {
        loaded = false;
    }

    /** TFC's own anvil sheet, loaded on first use. */
    static ResourceLocation ownSheet() {
        if (!loaded) {
            load();
        }
        return OWN;
    }

    @Override
    public void paint(PoseStack pose, MultiBufferSource buffers, int sceneLight) {
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(ownSheet()));
        PoseStack.Pose last = pose.last();
        square(out, last, 0.0F, squareX, squareY, tint);
        square(out, last, 0.06F, iconX, iconY, 0xFFFFFFFF);
    }

    private static void square(VertexConsumer out, PoseStack.Pose pose, float y, int u, int v, int color) {
        float u0 = u / 256.0F;
        float u1 = (u + 16) / 256.0F;
        float v0 = v / 256.0F;
        float v1 = (v + 16) / 256.0F;
        vertex(out, pose, -HALF, y, -HALF, u0, v0, color);
        vertex(out, pose, -HALF, y, HALF, u1, v0, color);
        vertex(out, pose, HALF, y, HALF, u1, v1, color);
        vertex(out, pose, HALF, y, -HALF, u0, v1, color);
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v, int color) {
        out.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    /** TFC's anvil sheet as TFC itself ships it (the lowest of the resource stack), kept as a texture of its own. */
    private static void load() {
        loaded = true;
        List<Resource> stack = Minecraft.getInstance().getResourceManager().getResourceStack(SHEET);
        if (stack.isEmpty()) {
            return;
        }
        try (InputStream in = stack.getFirst().open()) {
            Minecraft.getInstance().getTextureManager().register(OWN, new DynamicTexture(NativeImage.read(in)));
        } catch (IOException e) {
            LogUtils.getLogger().warn("Could not read TFC's anvil texture: {}", e.toString());
        }
    }
}
