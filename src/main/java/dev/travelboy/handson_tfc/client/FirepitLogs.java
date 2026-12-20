package dev.travelboy.handson_tfc.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

import net.dries007.tfc.common.blockentities.AbstractFirepitBlockEntity;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

/**
 * The firepit's waiting logs: TFC's fuel slots 0 to 2 (the burning log is out of the slots, TFC takes it as it catches) lean on
 * the stones on the pit's east side (the player's left in the firepit's view, which always looks from the north), each drawn as
 * its own log, bark and rings of its wood, never alight; slot 3, where logs are put, the station shows floating. While the pit
 * burns, one log lies in the middle of the fire.
 * <p>
 * The logs are a queue: TFC moves them down a slot at a time and takes the front one to burn. Each firepit's queue is followed
 * here, so a log that moves down rolls along the pile to its new place, and the one taken tumbles off the pile into the fire.
 */
public final class FirepitLogs {
    /** Ticks a log takes to roll one place down the pile, and to tumble into the fire; and between two logs taken at once. */
    private static final float ROLL_TICKS = 10.0F;
    private static final float FALL_TICKS = 16.0F;
    private static final float FALL_APART = 10.0F;
    /**
     * The most a pile's clock moves on in one frame, in ticks. The game may stall for a moment as the firepit changes (its block is
     * redrawn); the movement then waits for it rather than jumping ahead.
     */
    private static final float MAX_STEP = 1.5F;
    /** Game ticks unseen after which a pile catches up without moving: changes nobody watched are not played late. */
    private static final float UNSEEN = 10.0F;
    /** The log's thickness, and its roll: a turn of the log for each 1.5 pixels it rolls (its radius). */
    private static final float THICK = 3.0F / 16.0F;
    private static final float ROLL_PER_PLACE = 4.0F / 1.5F;

    /** Each firepit's pile, as long as the firepit is there: a new firepit in the same place starts afresh. */
    private static final Map<AbstractFirepitBlockEntity<?>, Pile> PILES = new java.util.WeakHashMap<>();

    /** How far TFC's first log lies from the middle of the pit (its middle, turned 45 degrees about the block's middle), in blocks. */
    public static final float BURNING_OFF_X = 1.77F / 16.0F;
    public static final float BURNING_OFF_Z = 1.77F / 16.0F;

    /** One log on the pile: where it is going, where it started, and when. */
    private record Log(Item item, float from, float to, float start) {
        float at(float now) {
            float k = Math.min(1.0F, Math.max(0.0F, (now - start) / (ROLL_TICKS * Math.max(1.0F, Math.abs(from - to)))));
            k = k * k * (3.0F - 2.0F * k);
            return from + (to - from) * k;
        }
    }

    /** A log going into the fire, from the place on the pile it was at. */
    private record Falling(Item item, float from, float start) {
    }

    private static final class Pile {
        final List<Log> logs = new ArrayList<>();
        final List<Falling> falling = new ArrayList<>();
        /** The pile's own clock, in ticks, and the game time it last moved on from. */
        float clock;
        float last = Float.NaN;
        boolean wasUnseen;
        /** The burning log's ticks left as last seen, and when (the pile's clock) they last jumped up: TFC took a log to burn. */
        int lastBurn = -1;
        float tookAt = -1000.0F;

        float tick(float gameNow) {
            wasUnseen = Float.isNaN(last) || gameNow - last > UNSEEN;
            if (!Float.isNaN(last)) {
                clock += Math.max(0.0F, Math.min(MAX_STEP, gameNow - last));
            }
            last = gameNow;
            return clock;
        }
    }

    private FirepitLogs() {
    }

    /** The log block this fuel is, lying east to west; null for fuel that is not a block. */
    public static BlockState log(ItemStack fuel) {
        if (!(fuel.getItem() instanceof BlockItem item)) {
            return null;
        }
        BlockState state = item.getBlock().defaultBlockState();
        return state.hasProperty(RotatedPillarBlock.AXIS) ? state.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X) : state;
    }

    /** The log in the fire while it burns: TFC's own first log, glowing. */
    public static BakedModel burning() {
        return Minecraft.getInstance().getModelManager().getModel(
                new net.minecraft.resources.ResourceLocation("tfc", "block/firepit_log_1_red"));
    }

    public static BakedModel model(BlockState log) {
        return Minecraft.getInstance().getBlockRenderer().getBlockModel(log);
    }

    /**
     * Draws the log as a piece 8 pixels long and 3 thick (the pose already leaned): its bark and its ring ends from the wood's own
     * textures, two texture pixels to each pixel of the log, the same for every wood.
     */
    public static void draw(PoseStack pose, VertexConsumer out, BlockState log, int light) {
        BakedModel model = model(log);
        RandomSource random = RandomSource.create(42L);
        TextureAtlasSprite bark = sprite(model, log, Direction.NORTH, random);
        TextureAtlasSprite rings = sprite(model, log, Direction.EAST, random);
        PoseStack.Pose last = pose.last();
        float l = 0.5F;
        float t = 3.0F / 16.0F;
        // Bark: 16 by 6 pixels of the bark texture, two to each pixel of the log both ways, the same for every wood.
        float bu0 = bark.getU(0.0F);
        float bu1 = bark.getU(1.0F);
        float bv0 = bark.getV(0.0F);
        float bv1 = bark.getV(6.0F / 16.0F);
        quad(out, last, light, 0.80F, 0, 0, -1, bu0, bv0, bu1, bv1, l, t, 0, 0, t, 0, 0, 0, 0, l, 0, 0);
        quad(out, last, light, 0.80F, 0, 0, 1, bu0, bv0, bu1, bv1, 0, t, t, l, t, t, l, 0, t, 0, 0, t);
        quad(out, last, light, 1.00F, 0, 1, 0, bu0, bv0, bu1, bv1, 0, t, 0, l, t, 0, l, t, t, 0, t, t);
        quad(out, last, light, 0.50F, 0, -1, 0, bu0, bv0, bu1, bv1, 0, 0, t, l, 0, t, l, 0, 0, 0, 0, 0);
        // Ends: the middle 6 by 6 of the wood's rings, two to a pixel as the bark.
        float ru0 = rings.getU(5.0F / 16.0F);
        float ru1 = rings.getU(11.0F / 16.0F);
        float rv0 = rings.getV(5.0F / 16.0F);
        float rv1 = rings.getV(11.0F / 16.0F);
        quad(out, last, light, 0.65F, 1, 0, 0, ru0, rv0, ru1, rv1, l, t, t, l, t, 0, l, 0, 0, l, 0, t);
        quad(out, last, light, 0.65F, -1, 0, 0, ru0, rv0, ru1, rv1, 0, t, 0, 0, t, t, 0, 0, t, 0, 0, 0);
    }

    private static TextureAtlasSprite sprite(BakedModel model, BlockState log, Direction face, RandomSource random) {
        List<BakedQuad> quads = model.getQuads(log, face, random);
        return quads.isEmpty() ? model.getParticleIcon() : quads.get(0).getSprite();
    }

    /** One face, corners top-left, top-right, bottom-right, bottom-left as seen from outside. */
    private static void quad(VertexConsumer out, PoseStack.Pose pose, int light, float shade, float nx, float ny, float nz,
            float u0, float v0, float u1, float v1, float... corners) {
        int c = (int) (shade * 255.0F);
        int color = 0xFF000000 | c << 16 | c << 8 | c;
        float[] us = {u0, u1, u1, u0};
        float[] vs = {v0, v0, v1, v1};
        // Counter-clockwise as seen from outside, as Minecraft draws a face's front.
        for (int k : new int[] {0, 3, 2, 1}) {
            Vtx.at(out, pose, corners[k * 3], corners[k * 3 + 1], corners[k * 3 + 2]).color(color).uv(us[k], vs[k])
                    .uv2(light).normal(pose.normal(), nx, ny, nz).endVertex();
        }
    }

    /** Along the pile, in blocks, of a place on it: 0 the front (next to burn), 2 the back, 3 behind it (the fuel place). */
    private static float along(float place) {
        return (2.5F + 4.0F * place) / 16.0F;
    }

    /**
     * Draws the firepit's waiting logs and the one going into the fire, the pose at the pit's own corner, unturned. Called each
     * frame the firepit is drawn; it follows the fuel slots and starts the rolls and falls as TFC moves the logs.
     */
    public static void drawPile(AbstractFirepitBlockEntity<?> fire, PoseStack pose, MultiBufferSource buffers, int light, float partialTick) {
        Level level = fire.getLevel();
        if (level == null) {
            return;
        }
        Pile pile = PILES.computeIfAbsent(fire, f -> new Pile());
        float now = pile.tick(level.getGameTime() + partialTick);
        follow(pile, fire, now);
        VertexConsumer out = buffers.getBuffer(RenderType.solid());
        int index = 0;
        for (Log log : pile.logs) {
            float place = log.at(now);
            if (log.to() <= 2.0F || place < 2.999F) {
                BlockState state = log(new ItemStack(log.item()));
                if (state != null) {
                    pose.pushPose();
                    pose.translate(22.5F / 16.0F, 0.0F, along(place));
                    pose.mulPose(Axis.ZP.rotationDegrees(-22.5F));
                    pose.translate(-0.5F, 0.0F, 0.0F);
                    // Rolled about its own length by how far it still has to go.
                    pose.translate(0.0F, THICK / 2.0F, THICK / 2.0F);
                    pose.mulPose(Axis.XP.rotation((place - log.to()) * ROLL_PER_PLACE));
                    pose.translate(0.0F, -THICK / 2.0F, -THICK / 2.0F);
                    draw(pose, out, state, light);
                    pose.popPose();
                }
            }
            index++;
        }
        pile.falling.removeIf(f -> now - f.start() > FALL_TICKS);
        for (Falling f : pile.falling) {
            BlockState state = log(new ItemStack(f.item()));
            if (state == null) {
                continue;
            }
            // A log taken with another waits on the pile for its turn.
            float k = Math.min(1.0F, Math.max(0.0F, (now - f.start()) / FALL_TICKS));
            float e = k * k * (3.0F - 2.0F * k);
            // From the front of the pile to the middle of the pit, in a low arc under where food sits over the fire.
            float x = lerp(e, 22.5F / 16.0F, 8.0F / 16.0F);
            float y = lerp(e, 0.0F, 0.5F / 16.0F) + (float) Math.sin(Math.PI * k) * (2.5F / 16.0F);
            float z = lerp(e, along(f.from()), 8.0F / 16.0F);
            pose.pushPose();
            pose.translate(x, y, z);
            pose.mulPose(Axis.YP.rotationDegrees(lerp(e, 0.0F, 45.0F)));
            pose.mulPose(Axis.ZP.rotationDegrees(lerp(e, -22.5F, 0.0F)));
            pose.translate(lerp(e, -0.5F, -0.25F), 0.0F, lerp(e, 0.0F, -THICK / 2.0F));
            pose.translate(0.0F, THICK / 2.0F, THICK / 2.0F);
            pose.mulPose(Axis.XP.rotation(e * 2.0F * ROLL_PER_PLACE));
            pose.translate(0.0F, -THICK / 2.0F, -THICK / 2.0F);
            draw(pose, out, state, light);
            pose.popPose();
        }
    }

    private static float lerp(float k, float a, float b) {
        return a + (b - a) * k;
    }

    /** Matches the fuel slots to the pile: logs taken from the front fall into the fire; the rest roll down to their slots. */
    private static void follow(Pile pile, AbstractFirepitBlockEntity<?> fire, float now) {
        // TFC takes a log to burn and moves the rest down in one tick, and the burning log's ticks jump up with it. Logs all of one
        // wood look the same after that as after the back one is taken out by hand; the jump tells the two apart.
        int burn = ((dev.travelboy.handson_tfc.mixin.FirepitBurnAccessor) fire).handson_tfc$burnTicks();
        // A real jump: the client counts the burning log down itself, and TFC's own count, sent now and then, may be a tick or two
        // above it; any fuel burns for far longer than REFUEL.
        if (pile.lastBurn >= 0 && burn > pile.lastBurn + REFUEL) {
            pile.tookAt = now;
        }
        pile.lastBurn = burn;
        List<Integer> slots = new ArrayList<>();
        List<Item> items = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            ItemStack stack = dev.travelboy.handson_tfc.station.Inv.of(fire).getStackInSlot(i);
            if (!stack.isEmpty()) {
                slots.add(i);
                items.add(stack.getItem());
            }
        }
        List<Log> old = pile.logs;
        boolean same = old.size() == items.size();
        for (int i = 0; same && i < items.size(); i++) {
            same = old.get(i).item() == items.get(i) && old.get(i).to() == slots.get(i);
        }
        if (same) {
            return;
        }
        // How many logs left the front: the fewest for which the logs still here are the old ones in the same order, none moving
        // up the pile; at least one if TFC just took a log to burn.
        boolean took = now - pile.tookAt <= TOOK_TICKS;
        int gone = took ? Math.min(Math.max(1, old.size() - items.size()), old.size()) : 0;
        for (; gone <= old.size(); gone++) {
            if (fits(old, items, slots, gone)) {
                break;
            }
        }
        gone = Math.min(gone, old.size());
        if (took) {
            // Spent: the next change is the player's or TFC's next log.
            pile.tookAt = -1000.0F;
        }
        // A change made while nobody was looking (or the first look at this pile) is shown as it is now, not played late.
        boolean watched = !pile.wasUnseen;
        // TFC taking a log means it burns, even if the lit firepit itself reaches this client a moment after the logs do.
        boolean lit = watched && (took || fire.getBlockState().getValue(net.dries007.tfc.common.blocks.devices.FirepitBlock.LIT));
        for (int i = 0; i < gone; i++) {
            if (lit) {
                pile.falling.add(new Falling(old.get(i).item(), old.get(i).at(now), now + i * FALL_APART));
            }
        }
        List<Log> next = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            float to = slots.get(i);
            if (gone + i < old.size()) {
                Log was = old.get(gone + i);
                float at = was.at(now);
                next.add(!watched || at == to ? new Log(items.get(i), to, to, now) : new Log(items.get(i), at, to, now));
            } else {
                next.add(new Log(items.get(i), to, to, now));
            }
        }
        pile.logs.clear();
        pile.logs.addAll(next);
    }

    /** How long after the burning log's ticks jump up a change to the logs counts as TFC's taking one, in the pile's ticks. */
    private static final float TOOK_TICKS = 5.0F;
    /** How far the burning log's ticks must jump up to be a new log taken, not the server's count catching the client's up. */
    private static final int REFUEL = 40;

    /** Whether the logs now are the old ones after the first {@code gone}, in order, each in the same slot or further down. */
    private static boolean fits(List<Log> old, List<Item> items, List<Integer> slots, int gone) {
        for (int i = 0; i < items.size() && gone + i < old.size(); i++) {
            Log was = old.get(gone + i);
            if (was.item() != items.get(i) || slots.get(i) > was.to()) {
                return false;
            }
        }
        return true;
    }

    /** The firepit's two places for what is done, on the ring's front stones, as the firepit's view has them: x, y, z in pixels. */
    private static final float[][] DONE = {{11.0F, 2.05F, 2.5F}, {5.0F, 2.05F, 1.5F}};
    private static final float DONE_SIZE = 3.5F / 16.0F;

    /** Ticks finished food takes to hop from the fire onto its stone. */
    private static final float HOP_TICKS = 10.0F;
    /**
     * Where the food cooks, standing at the front of the fire where it is seen (the view's input slot is here too), in pixels, and
     * its size: finished food hops from here onto its stone.
     */
    public static final float[] COOKING = {8.0F, 4.5F, 4.5F};
    private static final float COOKING_SIZE = 5.0F / 16.0F;
    private static final Map<AbstractFirepitBlockEntity<?>, Done> DONES = new java.util.WeakHashMap<>();

    /** What lies on each of the two stones, and since when (for the hop from the fire). */
    private static final class Done {
        final Item[] items = new Item[2];
        final float[] since = {-1000.0F, -1000.0F};
        float clock;
        float last = Float.NaN;
    }

    /**
     * Draws what is done lying on the ring's stones where the firepit's view has it, in the world and in the view alike (the view
     * only clicks them). The food cooking stands at the front of the fire; when it is done it hops from there onto its stone.
     */
    public static void drawDone(AbstractFirepitBlockEntity<?> fire, PoseStack pose, MultiBufferSource buffers, int light, int overlay,
            float partialTick) {
        Level level = fire.getLevel();
        Done done = DONES.computeIfAbsent(fire, f -> {
            Done fresh = new Done();
            for (int i = 0; i < 2; i++) {
                ItemStack stack = dev.travelboy.handson_tfc.station.Inv.of(fire).getStackInSlot(DONE_SLOTS[i]);
                fresh.items[i] = stack.isEmpty() ? null : stack.getItem();
            }
            return fresh;
        });
        // Its own clock, as the pile's: a stall waits instead of skipping the hop.
        float gameNow = level.getGameTime() + partialTick;
        boolean watched = !Float.isNaN(done.last) && gameNow - done.last <= UNSEEN;
        if (!Float.isNaN(done.last)) {
            done.clock += Math.max(0.0F, Math.min(MAX_STEP, gameNow - done.last));
        }
        done.last = gameNow;
        float now = done.clock;
        // The food cooking, standing at the front of the fire.
        ItemStack cooking = dev.travelboy.handson_tfc.station.Inv.of(fire).getStackInSlot(net.dries007.tfc.common.blockentities.FirepitBlockEntity.SLOT_ITEM_INPUT);
        if (!cooking.isEmpty()) {
            pose.pushPose();
            pose.translate(COOKING[0] / 16.0F, COOKING[1] / 16.0F, COOKING[2] / 16.0F);
            pose.scale(COOKING_SIZE, COOKING_SIZE, COOKING_SIZE);
            Minecraft.getInstance().getItemRenderer().renderStatic(cooking, net.minecraft.world.item.ItemDisplayContext.FIXED, light, overlay,
                    pose, buffers, level, (int) fire.getBlockPos().asLong() + 2);
            pose.popPose();
        }
        for (int i = 0; i < 2; i++) {
            ItemStack stack = dev.travelboy.handson_tfc.station.Inv.of(fire).getStackInSlot(DONE_SLOTS[i]);
            Item item = stack.isEmpty() ? null : stack.getItem();
            if (item != done.items[i]) {
                if (item != null) {
                    // Food that finished while nobody looked is simply there.
                    done.since[i] = watched ? now : -1000.0F;
                }
                done.items[i] = item;
            }
            if (stack.isEmpty()) {
                continue;
            }
            float k = Math.min(1.0F, Math.max(0.0F, (now - done.since[i]) / HOP_TICKS));
            float e = k * k * (3.0F - 2.0F * k);
            float x = lerp(e, COOKING[0], DONE[i][0]);
            float y = lerp(e, COOKING[1], DONE[i][1]) + (float) Math.sin(Math.PI * k) * 2.5F;
            float z = lerp(e, COOKING[2], DONE[i][2]);
            pose.pushPose();
            pose.translate(x / 16.0F, y / 16.0F, z / 16.0F);
            // From standing at the front of the fire, where it cooked, to lying flat on the stone.
            pose.mulPose(Axis.XP.rotationDegrees(90.0F * e));
            float size = lerp(e, COOKING_SIZE, DONE_SIZE);
            pose.scale(size, size, size);
            Minecraft.getInstance().getItemRenderer().renderStatic(stack, net.minecraft.world.item.ItemDisplayContext.FIXED, light, overlay,
                    pose, buffers, level, (int) fire.getBlockPos().asLong() + i);
            pose.popPose();
        }
    }

    private static final int[] DONE_SLOTS = {net.dries007.tfc.common.blockentities.FirepitBlockEntity.SLOT_OUTPUT_1,
            net.dries007.tfc.common.blockentities.FirepitBlockEntity.SLOT_OUTPUT_2};
}
