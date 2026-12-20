package dev.travelboy.handson_tfc.station;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.state.SlotRules;
import com.pockyl.diegesis.api.state.StationSchema;
import com.pockyl.diegesis.api.station.StationType;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blockentities.AnvilBlockEntity;
import net.dries007.tfc.common.blocks.rock.RockAnvilBlock;
import net.dries007.tfc.util.Helpers;

import dev.travelboy.handson_tfc.HandsOnConfig;
import dev.travelboy.handson_tfc.HandsOnTFC;

/**
 * Every TFC anvil: {@link #TYPE} the metal ones, {@link #ROCK_TYPE} the stone ones (a plain block of rock, whose items TFC lays
 * higher, so it has a scene of its own). Both work alike: the hammer anvil. The hot piece lies on the face; a glowing spot on it
 * shows where to strike next and how hard (light, medium or heavy), and the player aims the hammer and strikes. Every blow is one
 * of TFC's own forging steps, worked out by {@link ForgePlanner} so the plan's rules are met, with TFC's heat and hammer wear; how
 * well the blows were aimed and judged decides TFC's forging bonus. Two pieces and flux weld in two blows. The plan is picked in
 * the book beside the anvil. The first, button anvil is kept in archive/anvil-classic.
 */
public final class AnvilStation {
    public static final ResourceLocation ID = HandsOnTFC.id("anvil");
    public static final ResourceLocation ROCK_ID = HandsOnTFC.id("rock_anvil");
    public static final String MAIN = "main";
    public static final String SECOND = "second";
    public static final String HAMMER = "hammer";
    public static final String FLUX = "flux";
    /** Custom actions: a blow, with how well it was struck ({@link #SCORE}, 0 to 1); a plan by {@link #RECIPE} id. */
    public static final String ACTION_BLOW = "blow";
    public static final String ACTION_PLAN = "plan";
    public static final String SCORE = "score";
    public static final String RECIPE = "recipe";
    /**
     * What the station shares for the next blow (station data): {@link #MODE} is "forge", "weld" or "" (nothing to hammer);
     * {@link #STRENGTH} the blow asked for (1 light, 2 medium, 3 heavy); {@link #SPOT} which place on the piece to strike;
     * {@link #DONE} and {@link #LEFT} the blows struck and still to come, for the piece's change of shape.
     */
    public static final String MODE = "mode";
    public static final String STRENGTH = "strength";
    public static final String SPOT = "spot";
    public static final String DONE = "done";
    public static final String LEFT = "left";
    public static final String MODE_FORGE = "forge";
    public static final String MODE_WELD = "weld";
    /** Effect for everyone around: a blow landed, with how well (0 to 100) as the node name. */
    public static final ResourceLocation EFFECT_BLOW = HandsOnTFC.id("anvil_blow");

    public static final StationType TYPE = build(ID, false);
    public static final StationType ROCK_TYPE = build(ROCK_ID, true);

    private static StationType build(ResourceLocation id, boolean rock) {
        return Diegesis.station(id)
                .blocks(() -> net.minecraft.core.registries.BuiltInRegistries.BLOCK.stream()
                        .filter(block -> block instanceof net.dries007.tfc.common.blocks.devices.AnvilBlock || block instanceof RockAnvilBlock).toList())
                .when(state -> state.getBlock() instanceof RockAnvilBlock == rock)
                // Shift-clicking fills the first group that takes the item, in this order. TFC lets a metal hammer lie in the work
                // slots too (it can be heated), so the hammer and flux places come first, or a shift-clicked hammer lands on the
                // work spot and TFC then asks for a hammer.
                .schema(StationSchema.builder()
                        // Each place takes what TFC lets it take, and the work places take no hammer: the client guesses where a
                        // shift-click lands from these rules, and with open rules it also drew the hammer on the work spot.
                        .slots(HAMMER, 1, SlotRules.DEFAULT.kept().accepts(stack -> Helpers.isItem(stack, TFCTags.Items.HAMMERS)))
                        .slots(FLUX, 1, SlotRules.DEFAULT.kept().accepts(stack -> Helpers.isItem(stack, TFCTags.Items.FLUX)))
                        .slots(MAIN, 1, SlotRules.DEFAULT.kept().accepts(AnvilStation::workPiece))
                        .slots(SECOND, 1, SlotRules.DEFAULT.kept().accepts(AnvilStation::workPiece))
                        .build())
                .logic(AnvilLogic::new)
                .openWhen(AnvilStation::opens)
                // A stone anvil has no facing, and TFC lays its items the same way whatever side it is used from: the view
                // must keep to that one side too, or the pieces land away from their places.
                .orientation(rock ? StationType.Orientation.FIXED : StationType.Orientation.AUTO)
                .build();
    }

    private AnvilStation() {
    }

    /** What may lie on the work places: anything but a hammer or flux, which have their own places. */
    static boolean workPiece(net.minecraft.world.item.ItemStack stack) {
        return !Helpers.isItem(stack, TFCTags.Items.HAMMERS) && !Helpers.isItem(stack, TFCTags.Items.FLUX);
    }

    /** True while a hammer anvil blow is applied (server thread only): TFC's "Perfectly Forged" waits for the blows' score. */
    private static boolean hammering;

    public static boolean isHammering() {
        return hammering;
    }

    static void setHammering(boolean on) {
        hammering = on;
    }

    /** How often TFC's grant was held back during a blow, and how often the hammering granted it (for the game tests). */
    private static int heldPerfectGrants;
    private static int perfectGrants;

    public static void holdPerfectGrant() {
        heldPerfectGrants++;
    }

    public static int heldPerfectGrants() {
        return heldPerfectGrants;
    }

    public static int perfectGrants() {
        return perfectGrants;
    }

    /** TFC's "Perfectly Forged", earned by the hammering. */
    static void grantPerfect(net.minecraft.server.level.ServerPlayer player) {
        perfectGrants++;
        net.dries007.tfc.util.advancements.TFCAdvancements.PERFECTLY_FORGED.trigger(player);
    }

    public static void register() {
        Diegesis.register(TYPE);
        Diegesis.register(ROCK_TYPE);
    }

    static boolean opens(Player player, BlockPos pos, BlockState state) {
        return HandsOnConfig.enabled("anvil")
                && Hands.mayOpen(player)
                && player.level().getBlockEntity(pos) instanceof AnvilBlockEntity;
    }
}
