package dev.travelboy.handson_tfc.client;

import java.util.Optional;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import com.pockyl.diegesis.api.client.DiegesisParticles;
import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.event.SceneEvent;
import com.pockyl.diegesis.api.scene.Visual;
import com.pockyl.diegesis.api.state.StationState;
import net.dries007.tfc.util.data.KnappingType;

import dev.travelboy.handson_tfc.station.KnappingStation;

/**
 * The piece in front of the face: 25 small squares of the material, row by row as in TFC's screen. A click knocks a square off;
 * squares the server says are gone hide. The squares are drawn as the material's block: the raw rock of a loose rock, clay, fire
 * clay, leather as tanned brown, a horn as bone. Each square's place to click is a flat tile on its top, one grid step wide, flush
 * with its neighbours, so the square under the cursor is always the one struck. Held down and dragged, the click knocks off every
 * square the cursor crosses, as on TFC's screen.
 */
final class KnappingBehavior implements StationBehavior {
    private static final String CELL = "cell_";
    private static final int SQUARES = 25;
    private static final int SIDE = 5;
    /**
     * The grid as knapping.json lays it, on the tilted "board" node in the squares' top: the first square's centre from the grid's
     * centre, and the step, in scene pixels (the layout is drawn at SIZE of its first size, see knapping.json).
     */
    private static final float SIZE = 0.45F;
    private static final float FIRST = 4.4F * SIZE;
    private static final float STEP = 2.2F * SIZE;
    private static final String BOARD = "board";

    /** Squares knocked off, not yet confirmed gone by the server; and whether a drag across the grid is under way. */
    private int knocked;
    /** The piece the knocks belong to; a fresh one from the server starts with every square standing. */
    private int piece = -1;
    private boolean dragging;
    /** Where the drag was on the grid's top last frame, to knock every square between there and here; NaN before the first. */
    private float lastX = Float.NaN;
    private float lastZ = Float.NaN;
    /** The left button, as the game's screen saw it pressed and released (real clicks and scripted ones alike). */
    private static boolean buttonDown;
    /**
     * The taken piece in flight, drawn over the screen after it renders. Not a Diegesis overlay: an open overlay took the next click
     * for itself, so the first knock on the fresh slab after taking a piece did nothing.
     */
    private static TakenFlight flight;

    static void drawFlight(net.neoforged.neoforge.client.event.ScreenEvent.Render.Post event) {
        TakenFlight current = flight;
        if (current != null && !current.render(event.getGuiGraphics())) {
            flight = null;
        }
    }

    /** A taken piece comes onto the cursor where it was clicked; it is put away into the inventory from there. */
    private ItemStack carriedSeen = ItemStack.EMPTY;

    static void onMouse(net.neoforged.neoforge.client.event.ScreenEvent.MouseButtonPressed.Pre event) {
        if (event.getButton() == 0) {
            buttonDown = true;
        }
    }

    static void onMouse(net.neoforged.neoforge.client.event.ScreenEvent.MouseButtonReleased.Pre event) {
        if (event.getButton() == 0) {
            buttonDown = false;
        }
    }

    KnappingBehavior(StationView view) {
    }

    @Override
    public void onSceneReady(StationView view) {
        Visual look = Visual.ofBlock(materialOf(view.heldStack()).defaultBlockState());
        // Drawn over the world: the piece is held in front of the face, and the block the player looked at to open the station (the
        // station's own block, which clear view never fades) could otherwise cover part of it.
        for (int i = 0; i < SQUARES; i++) {
            view.node(CELL + i).ifPresent(node -> {
                node.setVisual(look);
                node.setOnTop(true);
            });
        }
        view.node("result").ifPresent(node -> node.setOnTop(true));
        refresh(view);
    }

    @Override
    public void onStateChanged(StationView view, StationState.Changes changes) {
        if (changes.data()) {
            refresh(view);
        }
    }

    private void refresh(StationView view) {
        CompoundTag data = view.state().data();
        int bits = data.contains(KnappingStation.PATTERN) ? data.getInt(KnappingStation.PATTERN) : (1 << SQUARES) - 1;
        int now = data.getInt(KnappingStation.PIECE);
        if (now != piece) {
            piece = now;
            knocked = 0;
        }
        knocked &= bits;
        for (int i = 0; i < SQUARES; i++) {
            boolean standing = ((bits >> i) & 1) == 1 && ((knocked >> i) & 1) == 0;
            view.node(CELL + i).ifPresent(node -> node.setVisible(standing));
        }
    }

    @Override
    public void onEvent(StationView view, SceneEvent event) {
        if (event instanceof SceneEvent.Click click && click.button() == 0 && click.node().startsWith(CELL)) {
            int index;
            try {
                index = Integer.parseInt(click.node().substring(CELL.length()));
            } catch (NumberFormatException e) {
                return;
            }
            dragging = true;
            lastX = Float.NaN;
            lastZ = Float.NaN;
            knock(view, index);
        }
    }

    @Override
    public void frame(StationView view, float partialTick) {
        keepOnTop(view);
        putAwayTaken(view);
        closeWhenUsedUp(view);
        if (!dragging) {
            return;
        }
        if (!buttonDown && !view.isPointerHeld()) {
            dragging = false;
            lastX = Float.NaN;
            lastZ = Float.NaN;
            return;
        }
        view.pointerOn(BOARD, 0.0F).ifPresent(point -> {
            // A quick drag crosses several squares between two frames: walk the way in steps under half a square, so each one
            // crossed is knocked (with its own sound), not only the one under the cursor now.
            float x = point.x();
            float z = point.z();
            int steps = 1;
            if (!Float.isNaN(lastX)) {
                float distance = (float) Math.sqrt((x - lastX) * (x - lastX) + (z - lastZ) * (z - lastZ));
                steps = Math.max(1, Math.min(50, (int) Math.ceil(distance / (STEP * 0.4F))));
            }
            for (int i = 1; i <= steps; i++) {
                float f = (float) i / steps;
                float px = Float.isNaN(lastX) ? x : lastX + (x - lastX) * f;
                float pz = Float.isNaN(lastZ) ? z : lastZ + (z - lastZ) * f;
                int index = cellAt(px, pz);
                if (index >= 0) {
                    knock(view, index);
                }
            }
            lastX = x;
            lastZ = z;
        });
    }

    /** When the station closes itself because the material ran out; 0 while there is a piece to work. */
    private long closeAt;

    /**
     * With nothing left in the hand for a fresh piece, the server clears the pattern after the last result is taken (KnappingLogic).
     * The view would stay open on nothing, so it closes as Escape does, once the taken piece has flown into the inventory.
     */
    private void closeWhenUsedUp(StationView view) {
        CompoundTag data = view.state().data();
        boolean usedUp = data.contains(KnappingStation.PATTERN) && data.getInt(KnappingStation.PATTERN) == 0
                && view.state().getOutput(KnappingStation.RESULT).isEmpty();
        if (!usedUp) {
            closeAt = 0L;
            return;
        }
        long now = System.currentTimeMillis();
        if (closeAt == 0L) {
            closeAt = now + 500L;
        }
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        boolean carrying = mc.player != null && !mc.player.containerMenu.getCarried().isEmpty();
        if (now >= closeAt && !carrying && mc.screen != null) {
            closeAt = 0L;
            mc.screen.onClose();
        }
    }

    /**
     * Drawn over the world every frame, not only once at the start: in a modpack (Sodium, Iris) the piece opened with the looked-at
     * block still over it until the first click, so the flag set when the scene was ready did not hold.
     */
    private static void keepOnTop(StationView view) {
        for (int i = 0; i < SQUARES; i++) {
            view.node(CELL + i).ifPresent(node -> node.setOnTop(true));
        }
        view.node("result").ifPresent(node -> node.setOnTop(true));
    }

    /**
     * The knapping station has no place to set anything down, so whatever comes onto the cursor (the piece just taken from the
     * result spot) flies into the inventory from where it was clicked, and the next knocks land on the fresh slab.
     */
    private void putAwayTaken(StationView view) {
        net.minecraft.client.player.LocalPlayer player = net.minecraft.client.Minecraft.getInstance().player;
        ItemStack carried = player == null ? ItemStack.EMPTY : player.containerMenu.getCarried();
        if (!carried.isEmpty() && carried != carriedSeen) {
            carriedSeen = carried;
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            double scale = (double) mc.getWindow().getGuiScaledWidth() / mc.getWindow().getScreenWidth();
            flight = new TakenFlight(carried.copy(), (float) (mc.mouseHandler.xpos() * scale), (float) (mc.mouseHandler.ypos() * scale));
            view.putAwayCarried();
        } else if (carried.isEmpty()) {
            carriedSeen = ItemStack.EMPTY;
        }
    }

    @Override
    public void onClose(StationView view) {
        dragging = false;
    }

    /**
     * The taken piece flying from where it was clicked down to the item strip at the bottom of the screen, shrinking a little as it
     * goes, the way a picked-up item flies into the inventory. Gone once it has landed; it never takes a click.
     */
    private static final class TakenFlight {
        private static final float SECONDS = 0.45F;
        private final ItemStack stack;
        private final float fromX;
        private final float fromY;
        private final long start = System.nanoTime();

        TakenFlight(ItemStack stack, float fromX, float fromY) {
            this.stack = stack;
            this.fromX = fromX;
            this.fromY = fromY;
        }

        /** Draws the piece where it is now; false once it has landed. */
        boolean render(net.minecraft.client.gui.GuiGraphics graphics) {
            float t = (System.nanoTime() - start) / 1.0E9F / SECONDS;
            if (t >= 1.0F) {
                return false;
            }
            float ease = 1.0F - (1.0F - t) * (1.0F - t);
            float toX = graphics.guiWidth() / 2.0F;
            float toY = graphics.guiHeight() - 12.0F;
            float x = fromX + (toX - fromX) * ease;
            // A slight arc upward first, as a thrown item rises before it falls.
            float y = fromY + (toY - fromY) * ease - 18.0F * (float) Math.sin(Math.PI * t);
            float size = 2.4F - 1.4F * ease;
            graphics.pose().pushPose();
            graphics.pose().translate(x, y, 400.0F);
            graphics.pose().scale(size, size, 1.0F);
            graphics.renderItem(stack, -8, -8);
            graphics.pose().popPose();
            return true;
        }
    }

    /** The square whose tile holds this point of the grid's top, or -1 off the grid. */
    static int cellAt(float x, float z) {
        int column = Math.round((FIRST - x) / STEP);
        int row = Math.round((FIRST - z) / STEP);
        if (column < 0 || column >= SIDE || row < 0 || row >= SIDE) {
            return -1;
        }
        return column + SIDE * row;
    }

    private void knock(StationView view, int index) {
        if (index < 0 || index >= SQUARES || ((knocked >> index) & 1) == 1 || !standing(view, index)) {
            return;
        }
        knocked |= 1 << index;
        CompoundTag data = new CompoundTag();
        data.putInt(KnappingStation.INDEX, index);
        view.sendAction(KnappingStation.ACTION_KNOCK, data);
        String node = CELL + index;
        view.node(node).ifPresent(cell -> cell.setVisible(false));
        KnappingType type = typeOf(view);
        if (type != null) {
            view.playSound(type.clickSound().value(), node, 0.8F, 1.0F);
            if (type.spawnsParticles()) {
                view.spawnParticles(DiegesisParticles.DUST, node, 4, 0xFF9A9A9A);
            }
        }
        view.playGesture("press");
    }

    /**
     * The kind of knapping, for its sound and dust: the one the server names, as the held stack can be used up by TFC part way
     * through a piece (its last rocks or clay go on the first knocks), which left the rest of the knocks silent.
     */
    private static KnappingType typeOf(StationView view) {
        CompoundTag data = view.state().data();
        if (data.contains(KnappingStation.TYPE_ID)) {
            ResourceLocation id = ResourceLocation.tryParse(data.getString(KnappingStation.TYPE_ID));
            KnappingType named = id == null ? null : KnappingType.MANAGER.get(id);
            if (named != null) {
                return named;
            }
        }
        return KnappingType.get(view.heldStack());
    }

    private static boolean standing(StationView view, int index) {
        CompoundTag data = view.state().data();
        return !data.contains(KnappingStation.PATTERN) || ((data.getInt(KnappingStation.PATTERN) >> index) & 1) == 1;
    }

    /** The block the squares are drawn as. */
    static Block materialOf(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String path = id.getPath();
        if (path.startsWith("rock/loose/") || path.startsWith("rock/mossy_loose/")) {
            String rock = path.substring(path.lastIndexOf('/') + 1);
            Optional<Block> raw = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "rock/raw/" + rock));
            if (raw.isPresent()) {
                return raw.get();
            }
        }
        if (stack.getItem() instanceof BlockItem blockItem) {
            return blockItem.getBlock();
        }
        if (path.contains("fire_clay")) {
            return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("tfc", "fire_clay_block")).orElse(Blocks.CLAY);
        }
        if (path.contains("clay")) {
            return Blocks.CLAY;
        }
        if (path.contains("leather") || path.contains("hide")) {
            return Blocks.BROWN_TERRACOTTA;
        }
        if (path.contains("insulation")) {
            return Blocks.HAY_BLOCK;
        }
        if (path.contains("horn")) {
            return Blocks.BONE_BLOCK;
        }
        return Blocks.STONE;
    }
}
