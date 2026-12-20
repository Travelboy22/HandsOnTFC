package dev.travelboy.handson_tfc.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.pockyl.diegesis.api.client.NodePainter;

/**
 * What a blast furnace holds, seen through the window in its front: its charge of ore, flux and charcoal standing against the
 * back of the window in layers, charcoal and ore by turns as a furnace is charged, the ore with its flux. The window fills from
 * the bottom as the furnace does, full when it holds as much as it can. While the furnace is hot the charge glows with its heat, breathing slowly.
 * Drawn in scene pixels from the middle of the window's floor, facing the camera.
 */
final class ChargePainter implements NodePainter {
    private static final float WIDTH = 6.0F;
    private static final float HEIGHT = 5.0F;
    private static final int COLUMNS = 4;
    private static final int ROWS = 3;
    /** How big each piece is drawn, in scene pixels. */
    private static final float PIECE = 1.7F;

    private int ore;
    private int flux;
    private int fuel;
    private int capacity;
    private ItemStack oreItem = ItemStack.EMPTY;
    private ItemStack fluxItem = ItemStack.EMPTY;
    private ItemStack fuelItem = new ItemStack(Items.CHARCOAL);
    private float temperature;
    private boolean lit;

    void show(int ore, int flux, int fuel, int capacity, ItemStack oreItem, ItemStack fluxItem, ItemStack fuelItem, float temperature,
            boolean lit) {
        this.ore = ore;
        this.flux = flux;
        this.fuel = fuel;
        this.capacity = capacity;
        this.oreItem = oreItem;
        this.fluxItem = fluxItem;
        this.fuelItem = fuelItem.isEmpty() ? new ItemStack(Items.CHARCOAL) : fuelItem;
        this.temperature = temperature;
        this.lit = lit;
    }

    @Override
    public void paint(PoseStack pose, MultiBufferSource buffers, int sceneLight) {
        List<ItemStack> pieces = pieces();
        if (pieces.isEmpty()) {
            return;
        }
        var level = Minecraft.getInstance().level;
        int light = lit ? LightTexture.FULL_BRIGHT : sceneLight;
        for (int i = 0; i < pieces.size(); i++) {
            int row = i / COLUMNS;
            int column = i % COLUMNS;
            // Each row a little off the one under it, and each piece turned its own way, so it reads as a heap, not a shelf.
            float x = -WIDTH / 2 + (column + 0.5F + (row % 2 == 0 ? -0.15F : 0.15F)) * WIDTH / COLUMNS;
            float y = (row + 0.5F) * HEIGHT / ROWS;
            pose.pushPose();
            pose.translate(x, y, -0.2F - 0.05F * (i % 3));
            pose.mulPose(Axis.ZP.rotationDegrees(((i * 47) % 90) - 45));
            pose.scale(PIECE, PIECE, PIECE);
            Minecraft.getInstance().getItemRenderer().renderStatic(pieces.get(i), ItemDisplayContext.FIXED, light,
                    OverlayTexture.NO_OVERLAY, pose, buffers, level, i);
            pose.popPose();
        }
        float rows = (float) Math.ceil(pieces.size() / (float) COLUMNS);
        glow(pose, buffers, Math.min(HEIGHT, rows * HEIGHT / ROWS));
    }

    /** The pieces to draw, bottom row first: as many as the furnace is full, charcoal and ore rows by turns, flux among the ore. */
    private List<ItemStack> pieces() {
        List<ItemStack> out = new ArrayList<>();
        int held = ore + fuel;
        if (held <= 0 || capacity <= 0) {
            return out;
        }
        int places = COLUMNS * ROWS;
        int count = Math.max(1, Math.min(places, Math.round(places * held / (2.0F * capacity))));
        int fuelPieces = Math.round(count * fuel / (float) held);
        int orePieces = count - fuelPieces;
        int fluxPieces = ore + flux <= 0 ? 0 : Math.round(orePieces * flux / (float) (ore + flux));
        List<ItemStack> charcoal = new ArrayList<>();
        for (int i = 0; i < fuelPieces; i++) {
            charcoal.add(fuelItem);
        }
        List<ItemStack> burden = new ArrayList<>();
        for (int i = 0; i < orePieces; i++) {
            boolean isFlux = fluxPieces > 0 && i % 2 == 1 && burden.stream().filter(s -> s == fluxItem).count() < fluxPieces;
            burden.add(isFlux && !fluxItem.isEmpty() ? fluxItem : oreItem.isEmpty() ? fluxItem : oreItem);
        }
        burden.removeIf(ItemStack::isEmpty);
        for (int row = 0; out.size() < count && (!charcoal.isEmpty() || !burden.isEmpty()); row++) {
            List<ItemStack> first = row % 2 == 0 ? charcoal : burden;
            List<ItemStack> other = row % 2 == 0 ? burden : charcoal;
            for (int column = 0; column < COLUMNS && out.size() < count; column++) {
                List<ItemStack> from = !first.isEmpty() ? first : other;
                if (from.isEmpty()) {
                    break;
                }
                out.add(from.remove(0));
            }
        }
        return out;
    }

    /** The heat in the charge: a red to yellow glow over it, stronger the hotter the furnace. */
    private void glow(PoseStack pose, MultiBufferSource buffers, float height) {
        float hot = Math.max(0.0F, Math.min(1.0F, (temperature - 450.0F) / 1000.0F));
        if (hot <= 0.0F) {
            return;
        }
        float seconds = (System.nanoTime() % 1_000_000_000_000L) / 1.0E9F;
        // A slow, soft breathing (about two seconds a breath, a small change), never a flicker: the player may be seizure-sensitive.
        float flicker = 0.94F + 0.06F * (float) Math.sin(seconds * 3.1F);
        int alpha = (int) (80 * hot * flicker);
        int r = 255;
        int g = (int) (70 + 120 * hot);
        int b = 30;
        VertexConsumer out = buffers.getBuffer(RenderType.lightning());
        PoseStack.Pose last = pose.last();
        float x = WIDTH / 2;
        float z = -0.6F;
        // Strongest at the bottom, where the fire is, fading upward; both windings, whichever way the render type culls.
        out.addVertex(last, -x, 0, z).setColor(r, g, b, alpha);
        out.addVertex(last, x, 0, z).setColor(r, g, b, alpha);
        out.addVertex(last, x, height, z).setColor(r, g, b, alpha / 4);
        out.addVertex(last, -x, height, z).setColor(r, g, b, alpha / 4);
        out.addVertex(last, -x, height, z).setColor(r, g, b, alpha / 4);
        out.addVertex(last, x, height, z).setColor(r, g, b, alpha / 4);
        out.addVertex(last, x, 0, z).setColor(r, g, b, alpha);
        out.addVertex(last, -x, 0, z).setColor(r, g, b, alpha);
    }
}
