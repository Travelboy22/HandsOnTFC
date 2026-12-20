package dev.travelboy.handson_tfc.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.lwjgl.glfw.GLFW;

import com.pockyl.diegesis.api.client.DiegesisParticles;
import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.scene.Visual;
import com.pockyl.diegesis.api.state.SlotRef;
import com.pockyl.diegesis.api.state.StationState;
import net.dries007.tfc.common.capabilities.forge.Forging;
import net.dries007.tfc.common.capabilities.forge.ForgingCapability;
import net.dries007.tfc.common.capabilities.heat.HeatCapability;
import net.dries007.tfc.common.recipes.AnvilRecipe;
import net.minecraftforge.client.event.ScreenEvent;

import dev.travelboy.handson_tfc.station.AnvilStation;

/**
 * The hammer anvil. The hot piece lies on the face; a glowing spot on it (HotSpotPainter) shows where the next blow goes and how
 * hard: a small pale glint for light, orange for medium, a large red glow for heavy. Over the piece the mouse becomes a hammer,
 * and the view leans a little after it. Hold the button to raise the hammer (an arc beside it fills through light, medium and
 * heavy), release to strike. Only the blow asked for counts (the right strength, on the glow); a wrong one does nothing and the
 * player strikes again. A right blow is scored on how near the glow's middle it lands and sent to the server, which applies TFC's
 * next forging step (AnvilLogic). The piece changes shape with every blow: what it was shrinks
 * away while what it becomes grows in. With two pieces and flux on the anvil, two blows weld them.
 */
final class AnvilBehavior implements StationBehavior {
    private static final String MAIN = AnvilStation.MAIN;
    private static final String SPOT = "spot";
    private static final String FROM = "piece_from";
    private static final String TO = "piece_to";
    private static final String HAMMER_HEAD = "hammer_blow";
    /** Where the piece and the second piece lie on the face; the slots for them float over the anvil. */
    private static final String MAIN_PLACE = "main_place";
    private static final String SECOND_PLACE = "second_place";
    /** The heat bar on the anvil's front (AnvilHeatPainter). */
    private static final String HEAT = "heat_bar";
    /** The places on the piece a blow may be asked for, from the piece's centre in scene pixels (x across, z along the face). */
    private static final float[][] SPOTS = {{0.0F, 0.0F}, {-0.9F, 0.6F}, {0.9F, -0.5F}, {-0.6F, -0.8F}, {0.7F, 0.8F}, {0.0F, -1.1F}, {0.0F, 1.0F}};
    /** Seconds the button is held: below the first, a light blow; below the second, medium; beyond, heavy. */
    private static final float MEDIUM_HOLD = 0.25F;
    private static final float HEAVY_HOLD = 0.6F;
    private static final float FULL_HOLD = 0.9F;
    /** Within this of the glow's middle a blow is spot on (full score); beyond ACCEPT it misses the glow and does not count. */
    private static final float ON_SPOT = 0.5F;
    private static final float ACCEPT = 1.2F;
    /** How long the word on a wrong blow stays by the hammer, in seconds. */
    private static final float MISS_SHOWN = 1.2F;
    /** The piece's size on the face, as the scene lays it. */
    private static final float PIECE_SCALE = 0.6F;
    /** How far the view leans toward the hammer, at most, in scene pixels. */
    private static final float LEAN = 1.2F;

    /** The station being hammered at, for the mouse and screen events (one at a time). */
    private static AnvilBehavior active;
    /** The anvil open at the moment, hammered at or not (for the tongs in the corner). */
    private static AnvilBehavior open;
    /** TFC Hot or Not's gear that keeps hot things from burning the hand (its tongs, mittens, potholders), read by name. */
    private static final net.minecraft.tags.TagKey<Item> INSULATING = net.minecraft.tags.TagKey.create(
            net.minecraft.core.registries.Registries.ITEM, new ResourceLocation("tfchotornot", "insulating"));

    private final HotSpotPainter spotPainter = new HotSpotPainter();
    private final AnvilHeatPainter heatPainter = new AnvilHeatPainter();
    private StationView view;
    private String mode = "";
    private boolean cold;
    private int strength;
    private int spot;
    private float progress;
    private Vector3f spotAt = new Vector3f();
    private Vector3f faceCentre = new Vector3f();
    /** Where the spot and the hammer sit in the scene before they are moved (moveTo takes offsets from there). */
    private Vector3f spotBase = new Vector3f();
    private Vector3f hammerBase = new Vector3f();
    /** The scene point under the mouse on the face, or null off the piece. */
    private Vector3f aim;
    private long chargeStart = -1L;
    private float leanX;
    private float leanZ;
    private float blowTime = -1.0F;
    private boolean cursorHidden;
    /** What was wrong with the last blow (too_light, too_heavy, off_spot), shown by the hammer for a moment; null after a right one. */
    private String missWord;
    private long missAt;

    AnvilBehavior(StationView view) {
        this.view = view;
    }

    @Override
    public void onSceneReady(StationView view) {
        this.view = view;
        open = this;
        view.node(SPOT).ifPresent(node -> node.setPainter(spotPainter));
        view.node(HEAT).ifPresent(node -> node.setPainter(heatPainter));
        // Where the piece lies on the face (the slots themselves float over the anvil, facing the camera).
        view.node(MAIN_PLACE).ifPresent(node -> faceCentre = new Vector3f(node.scenePosition()));
        view.node(SPOT).ifPresent(node -> spotBase = new Vector3f(node.scenePosition()));
        view.node(HAMMER_HEAD).ifPresent(node -> hammerBase = new Vector3f(node.scenePosition()));
        // Where each item goes: TFC's faint slot pictures, from its screen (the slots at 22,76 22,20 138,76 and 22,38).
        // TFC 3's anvil screen lays its four slots in one row (AnvilContainer: second 13, main 31, hammer 129, flux 147, all at 68).
        hint(view, AnvilStation.MAIN, 31, 68);
        hint(view, AnvilStation.SECOND, 13, 68);
        hint(view, "hammer", 129, 68);
        hint(view, "flux", 147, 68);
        refresh(view);
    }

    private static void hint(StationView view, String slot, int u, int v) {
        view.node(slot + "_hint").ifPresent(node -> node.setPainter(new SlotHintPainter(u, v)));
    }

    @Override
    public void onStateChanged(StationView view, StationState.Changes changes) {
        refresh(view);
    }

    private int ticks;

    /** The piece cools without any change to the station: look again every half second. */
    @Override
    public void tick(StationView view) {
        if (++ticks % 10 == 0) {
            refresh(view);
        }
    }

    /** Reads what to strike next from the station's data, and lays out the spot and the changing piece. */
    private void refresh(StationView view) {
        CompoundTag data = view.state().data();
        mode = data.getString(AnvilStation.MODE);
        ItemStack onFace = view.state().getItem(SlotRef.of(MAIN, 0));
        // A piece cooled below working heat is not hammered: no spot, no hammer, and it can be taken back to the forge.
        cold = AnvilStation.MODE_FORGE.equals(mode) && !onFace.isEmpty() && HeatCapability.get(onFace) != null
                && !HeatCapability.get(onFace).canWork();
        if (cold) {
            mode = "";
        }
        strength = data.getInt(AnvilStation.STRENGTH);
        spot = data.getInt(AnvilStation.SPOT);
        int done = data.getInt(AnvilStation.DONE);
        int left = data.getInt(AnvilStation.LEFT);
        progress = done + left == 0 ? 0.0F : (float) done / (done + left);

        for (String slot : new String[] {AnvilStation.MAIN, AnvilStation.SECOND, "hammer", "flux"}) {
            boolean empty = view.state().getItem(SlotRef.of(slot, 0)).isEmpty();
            view.node(slot + "_hint").ifPresent(node -> node.setVisible(empty));
        }

        ItemStack piece = view.state().getItem(SlotRef.of(MAIN, 0));
        Forging forging = piece.isEmpty() ? null : ForgingCapability.get(piece);
        AnvilRecipe recipe = dev.travelboy.handson_tfc.station.TfcForging.recipe(forging, view.level());
        // Once struck, the piece stays on the anvil until it is finished; before the first blow it may still be taken back.
        boolean struck = forging != null && dev.travelboy.handson_tfc.station.TfcForging.isWorked(forging);
        view.node(MAIN).ifPresent(node -> node.setEnabled(!(AnvilStation.MODE_FORGE.equals(mode) && struck)));
        view.node(MAIN).ifPresent(node -> node.setTooltip(piece.isEmpty()
                ? Component.translatable("handson_tfc.anvil.place_main")
                : cold
                ? Component.translatable("handson_tfc.anvil.too_cold")
                : recipe == null
                ? Component.translatable("handson_tfc.anvil.no_plan")
                : Component.translatable("handson_tfc.anvil.plan", recipe.getResultItem(view.level().registryAccess()).getHoverName())));

        // The spot: on the piece while forging, on the second piece while welding.
        Vector3fc base = faceCentre;
        if (AnvilStation.MODE_WELD.equals(mode)) {
            base = view.node(SECOND_PLACE).map(node -> (Vector3fc) new Vector3f(node.scenePosition())).orElse(faceCentre);
        }
        float[] offset = SPOTS[Math.floorMod(spot, SPOTS.length)];
        spotAt = new Vector3f(base.x() + offset[0], base.y(), base.z() + offset[1]);
        spotPainter.show(mode.isEmpty() ? 0 : strength);
        view.node(SPOT).ifPresent(node -> {
            node.setVisible(!mode.isEmpty());
            node.moveTo(spotAt.x() - spotBase.x(), spotAt.y() - faceCentre.y(), spotAt.z() - spotBase.z(), 0.08F);
        });

        // The piece changing shape: what it was shrinks away, what it becomes grows in.
        boolean forging_ = AnvilStation.MODE_FORGE.equals(mode) && recipe != null;
        Item fromItem = piece.isEmpty() ? Items.AIR : piece.getItem();
        Item toItem = recipe == null ? Items.AIR : recipe.getResultItem(view.level().registryAccess()).getItem();
        view.node(FROM).ifPresent(node -> {
            node.setVisible(forging_);
            if (forging_) {
                node.setVisual(pieceVisual(fromItem, hot(piece)));
                node.scaleTo(PIECE_SCALE * Math.max(0.0F, 1.0F - 0.85F * progress), 0.15F);
            }
        });
        view.node(TO).ifPresent(node -> {
            node.setVisible(forging_ && progress > 0.2F);
            if (forging_) {
                node.setVisual(pieceVisual(toItem, hot(piece)));
                node.scaleTo(PIECE_SCALE * Math.min(1.0F, Math.max(0.0F, (progress - 0.2F) / 0.8F)), 0.15F);
            }
        });
    }

    /** A piece lying flat on the face as TFC lays it (its fixed display), glowing while hot. */
    private static Visual pieceVisual(Item item, boolean hot) {
        Visual visual = Visual.ofItem(item).withItemDisplay(net.minecraft.world.item.ItemDisplayContext.FIXED).withAnchor(new Vector3f(8.0F, 8.0F, 8.0F));
        return hot ? visual.asEmissive() : visual;
    }

    private static boolean hot(ItemStack piece) {
        return !piece.isEmpty() && HeatCapability.get(piece) != null && HeatCapability.get(piece).getTemperature() > 400.0F;
    }

    @Override
    public void frame(StationView view, float partialTick) {
        // The heat bar runs down with the piece as it cools.
        ItemStack onFace = view.state().getItem(SlotRef.of(MAIN, 0));
        var heat = onFace.isEmpty() ? null : HeatCapability.get(onFace);
        boolean heats = heat != null && heat.getWorkingTemperature() > 0.0F;
        heatPainter.show(heats, heats ? heat.getTemperature() : 0.0F, heats ? heat.getWorkingTemperature() : 0.0F,
                heats ? heat.getWeldingTemperature() : 0.0F);
        boolean working = !mode.isEmpty();
        active = working ? this : (active == this ? null : active);
        if (AnvilStation.MODE_FORGE.equals(mode)) {
            WorkedAnvils.seen(view.pos());
            // A hot piece glows (an emissive visual, see pieceVisual); once cooled below working heat it is not hammered.
        }
        // Where the mouse is on the face, if over the piece.
        aim = null;
        if (working) {
            view.cursorOn(faceCentre.y()).ifPresent(point -> {
                if (Math.abs(point.x() - faceCentre.x()) <= 3.2F && point.z() >= faceCentre.z() - 3.5F && point.z() <= faceCentre.z() + 4.0F) {
                    aim = new Vector3f(point);
                }
            });
        }
        // The view leans gently after the hammer.
        float wantX = aim == null ? 0.0F : Math.max(-LEAN, Math.min(LEAN, (aim.x() - faceCentre.x()) * 0.35F));
        float wantZ = aim == null ? 0.0F : Math.max(-LEAN, Math.min(LEAN, (aim.z() - faceCentre.z()) * 0.35F));
        leanX += (wantX - leanX) * 0.08F;
        leanZ += (wantZ - leanZ) * 0.08F;
        view.moveCamera(leanX, 0.0F, leanZ);
        setCursorHidden(aim != null);
        if (blowTime >= 0.0F && view.age() - blowTime > 0.25F) {
            view.node(HAMMER_HEAD).ifPresent(hammer -> hammer.setVisible(false));
            blowTime = -1.0F;
        }
    }

    @Override
    public void onClose(StationView view) {
        setCursorHidden(false);
        chargeStart = -1L;
        if (active == this) {
            active = null;
        }
        if (open == this) {
            open = null;
        }
    }

    private void setCursorHidden(boolean hidden) {
        if (hidden != cursorHidden) {
            cursorHidden = hidden;
            GLFW.glfwSetInputMode(Minecraft.getInstance().getWindow().getWindow(), GLFW.GLFW_CURSOR,
                    hidden ? GLFW.GLFW_CURSOR_HIDDEN : GLFW.GLFW_CURSOR_NORMAL);
        }
    }

    /** Seconds the button has been held for the blow being raised. */
    private float held() {
        return chargeStart < 0 ? 0.0F : (System.nanoTime() - chargeStart) / 1.0E9F;
    }

    private static int strengthOf(float held) {
        return held < MEDIUM_HOLD ? 1 : held < HEAVY_HOLD ? 2 : 3;
    }

    /**
     * The blow comes down where the hammer is. Only the blow asked for counts: the right strength, landing on the glow. A wrong blow
     * does nothing to the piece and costs nothing (the hammer still falls, with a dull clank and a word on what was wrong); the
     * player strikes again. A right blow is sent with its score, how near the glow's middle it landed, which sets the bonus.
     */
    private void strike() {
        float held = held();
        chargeStart = -1L;
        if (aim == null || mode.isEmpty()) {
            return;
        }
        int struck = strengthOf(held);
        float distance = (float) Math.hypot(aim.x() - spotAt.x(), aim.z() - spotAt.z());
        String miss = struck < strength ? "too_light" : struck > strength ? "too_heavy" : distance > ACCEPT ? "off_spot" : null;

        // The hammer comes down on the place struck either way.
        Vector3f at = new Vector3f(aim);
        view.playGesture("hammer");
        ItemStack hammerStack = hammerItem();
        view.node(HAMMER_HEAD).ifPresent(hammer -> {
            // The hammer that falls is the player's own: the one on the anvil, else the one in hand.
            hammer.setVisual(Visual.ofItem(hammerStack.getItem()).withAnchor(new Vector3f(8.0F, 2.0F, 8.0F)));
            hammer.setVisible(true);
            hammer.moveTo(at.x() - hammerBase.x(), at.y() + 6.0F - hammerBase.y(), at.z() - hammerBase.z(), 0.0F);
            hammer.moveTo(at.x() - hammerBase.x(), at.y() + 0.5F - hammerBase.y(), at.z() - hammerBase.z(), 0.08F);
        });
        blowTime = view.age();
        if (miss != null) {
            missWord = miss;
            missAt = System.nanoTime();
            // A dull, low knock: the hammer met the metal, but not as asked.
            view.playSound(anvilHit(), MAIN, 0.35F + 0.15F * struck, 0.55F);
            return;
        }
        missWord = null;
        float score = distance <= ON_SPOT ? 1.0F : 1.0F - 0.6F * (distance - ON_SPOT) / (ACCEPT - ON_SPOT);
        CompoundTag data = new CompoundTag();
        data.putFloat(AnvilStation.SCORE, score);
        view.sendAction(AnvilStation.ACTION_BLOW, data);
        // TFC's own hammer-on-anvil ring: a light tap is soft and bright, a heavy blow loud and deep.
        float volume = struck == 1 ? 0.45F : struck == 2 ? 0.75F : 1.0F;
        float pitch = (struck == 1 ? 1.2F : struck == 2 ? 1.0F : 0.82F) + 0.08F * (view.level().random.nextFloat() - 0.5F);
        view.playSound(anvilHit(), MAIN, volume, pitch);
        view.spawnParticles(DiegesisParticles.SPARK, at, new Vector3f(0.0F, 0.6F, 0.0F), 0.6F, (int) ((6 + 4 * struck) * score), 0xFFFFC040);
    }

    /** TFC's anvil hit (tfc:block.anvil.hit), or vanilla's anvil if it is missing. */
    private static net.minecraft.sounds.SoundEvent anvilHit() {
        var sound = net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.get(new ResourceLocation("tfc", "block.anvil.hit"));
        return sound != null ? sound : SoundEvents.ANVIL_USE;
    }

    // ---------- the mouse, before Diegesis's screen sees it ----------

    static void onPress(ScreenEvent.MouseButtonPressed.Pre event) {
        AnvilBehavior anvil = active;
        if (anvil != null && event.getButton() == 0 && anvil.aim != null) {
            anvil.chargeStart = System.nanoTime();
            event.setCanceled(true);
        }
    }

    static void onRelease(ScreenEvent.MouseButtonReleased.Pre event) {
        AnvilBehavior anvil = active;
        if (anvil != null && event.getButton() == 0 && anvil.chargeStart >= 0) {
            anvil.strike();
            event.setCanceled(true);
        }
    }

    /** The hammer as the cursor over the piece, with the arc that fills while a blow is raised and the blow asked for. */
    static void drawCursor(ScreenEvent.Render.Post event) {
        AnvilBehavior opened = open;
        if (opened != null) {
            opened.drawTongs(event.getGuiGraphics());
        }
        AnvilBehavior anvil = active;
        if (anvil == null || anvil.aim == null) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        float x = event.getMouseX();
        float y = event.getMouseY();
        float held = anvil.held();
        int asked = anvil.strength;
        int cx = (int) x;
        int cy = (int) y;
        // Where the blow lands: an open cross, its middle left clear so the glowing spot under it shows.
        int tick = 0xE0FFFFFF;
        int shade = 0x90000000;
        for (int[] arm : new int[][] {{-6, 0, -3, 1}, {3, 0, 6, 1}, {0, -6, 1, -3}, {0, 3, 1, 6}}) {
            graphics.fill(cx + arm[0] - 1, cy + arm[1] - 1, cx + arm[2] + 1, cy + arm[3] + 1, shade);
        }
        for (int[] arm : new int[][] {{-6, 0, -3, 1}, {3, 0, 6, 1}, {0, -6, 1, -3}, {0, 3, 1, 6}}) {
            graphics.fill(cx + arm[0], cy + arm[1], cx + arm[2], cy + arm[3], tick);
        }
        // Everything else keeps off the spot: the hammer above and to the right, the blow asked for and the arc below and left.
        Component word = Component.translatable("handson_tfc.anvil.blow." + asked);
        int colour = 0xFF000000 | HotSpotPainter.colourOf(asked);
        graphics.drawCenteredString(Minecraft.getInstance().font, word, cx, cy + 12, colour);
        // A wrong blow: what was wrong, under the blow asked for, for a moment.
        if (anvil.missWord != null && (System.nanoTime() - anvil.missAt) / 1.0E9F < MISS_SHOWN) {
            graphics.drawCenteredString(Minecraft.getInstance().font, Component.translatable("handson_tfc.anvil.miss." + anvil.missWord),
                    cx, cy + 23, 0xFFFF6A5A);
        }
        // The hammer, tipped back while raised, turning about the point struck.
        float raise = Math.min(1.0F, held / FULL_HOLD);
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 400.0F);
        graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-35.0F * raise));
        graphics.pose().scale(1.5F, 1.5F, 1.0F);
        graphics.renderItem(anvil.hammerItem(), 5, -21);
        graphics.pose().popPose();
        // The arc: three bands, light, medium, heavy; the asked one outlined; filled as far as the blow is raised.
        int left = cx - 20;
        int bottom = (int) y + 10;
        int[] edges = {0, (int) (MEDIUM_HOLD / FULL_HOLD * 30), (int) (HEAVY_HOLD / FULL_HOLD * 30), 30};
        for (int band = 1; band <= 3; band++) {
            int top = bottom - edges[band];
            int low = bottom - edges[band - 1];
            int bandColour = 0xFF000000 | HotSpotPainter.colourOf(band);
            graphics.fill(left, top, left + 5, low, 0x55000000);
            if (band == asked) {
                graphics.renderOutline(left - 1, top - 1, 7, low - top + 2, bandColour);
            }
        }
        if (anvil.chargeStart >= 0) {
            int filled = (int) (Math.min(1.0F, held / FULL_HOLD) * 30);
            int bandNow = strengthOf(held);
            graphics.fill(left + 1, bottom - filled, left + 4, bottom, 0xFF000000 | HotSpotPainter.colourOf(bandNow));
        }
    }

    /**
     * The tongs (or mittens, or potholder: TFC Hot or Not's insulating gear) in the off hand, in the screen's bottom right corner with
     * how much wear they have left, so the player sees them run out before they break. The main hand counts if the off hand holds none.
     */
    private void drawTongs(GuiGraphics graphics) {
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        ItemStack tongs = insulating(player.getOffhandItem());
        if (tongs.isEmpty()) {
            tongs = insulating(player.getMainHandItem());
        }
        if (tongs.isEmpty()) {
            return;
        }
        var font = Minecraft.getInstance().font;
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        Component name = tongs.getHoverName();
        Component wear = tongs.isDamageableItem()
                ? Component.translatable("handson_tfc.anvil.tongs.wear", tongs.getMaxDamage() - tongs.getDamageValue(), tongs.getMaxDamage())
                : Component.empty();
        int textWidth = Math.max(font.width(name), font.width(wear));
        int right = width - 6;
        int bottom = height - 6;
        int left = right - 36 - textWidth;
        int top = bottom - 30;
        graphics.fill(left, top, right, bottom, 0x90000000);
        graphics.pose().pushPose();
        graphics.pose().translate(left + 3, top + 3, 0.0F);
        graphics.pose().scale(1.5F, 1.5F, 1.0F);
        graphics.renderItem(tongs, 0, 0);
        graphics.renderItemDecorations(font, tongs, 0, 0);
        graphics.pose().popPose();
        graphics.drawString(font, name, left + 32, top + 5, 0xFFFFFFFF);
        if (tongs.isDamageableItem()) {
            graphics.drawString(font, wear, left + 32, top + 16, 0xFF000000 | tongs.getBarColor());
        }
    }

    private static ItemStack insulating(ItemStack stack) {
        return !stack.isEmpty() && stack.is(INSULATING) ? stack : ItemStack.EMPTY;
    }

    /** The hammer to draw: the one on the anvil or in hand, else a wrought iron one. */
    private ItemStack hammerItem() {
        ItemStack onAnvil = view.state().getItem(SlotRef.of("hammer", 0));
        if (!onAnvil.isEmpty()) {
            return onAnvil;
        }
        ItemStack inHand = view.heldStack();
        return !inHand.isEmpty() ? inHand : new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                new ResourceLocation("tfc", "metal/hammer/wrought_iron")));
    }
}
