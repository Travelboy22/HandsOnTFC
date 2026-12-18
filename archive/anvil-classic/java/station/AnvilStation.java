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

import dev.travelboy.handson_tfc.HandsOnConfig;
import dev.travelboy.handson_tfc.HandsOnTFC;

/**
 * Every TFC anvil: {@link #TYPE} the metal ones, {@link #ROCK_TYPE} the stone ones (a plain block of rock, whose items TFC lays
 * higher, so it has a scene of its own). Both work alike. The piece lies on the face and the hammer comes down where the player clicks: each place on
 * the anvil is one of TFC's eight forging techniques, and each blow is TFC's own {@code work} with its rules, heat and wear. Two
 * pieces and flux weld with a blow on the second piece; the plan is picked in the book beside the anvil.
 */
public final class AnvilStation {
    public static final ResourceLocation ID = HandsOnTFC.id("anvil");
    public static final ResourceLocation ROCK_ID = HandsOnTFC.id("rock_anvil");
    public static final String MAIN = "main";
    public static final String SECOND = "second";
    public static final String HAMMER = "hammer";
    public static final String FLUX = "flux";
    /** Custom actions: a blow of technique {@link #STEP} (a {@code ForgeStep} name), a weld, a plan by {@link #RECIPE} id. */
    public static final String ACTION_STRIKE = "strike";
    public static final String ACTION_WELD = "weld";
    public static final String ACTION_PLAN = "plan";
    public static final String STEP = "step";
    public static final String RECIPE = "recipe";
    /** Effect for everyone around: a blow landed on node {@code node}. */
    public static final ResourceLocation EFFECT_BLOW = HandsOnTFC.id("anvil_blow");

    public static final StationType TYPE = build(ID, false);
    public static final StationType ROCK_TYPE = build(ROCK_ID, true);

    private static StationType build(ResourceLocation id, boolean rock) {
        return Diegesis.station(id)
                .tag(TFCTags.Blocks.ANVILS)
                .when(state -> state.getBlock() instanceof RockAnvilBlock == rock)
                // Shift-clicking fills the first group that takes the item, in this order. TFC lets a metal hammer lie in the work
                // slots too (it can be heated), so the hammer and flux places come first, or a shift-clicked hammer lands on the
                // work spot and TFC then asks for a hammer.
                .schema(StationSchema.builder()
                        .slots(HAMMER, 1, SlotRules.DEFAULT.kept())
                        .slots(FLUX, 1, SlotRules.DEFAULT.kept())
                        .slots(MAIN, 1, SlotRules.DEFAULT.kept())
                        .slots(SECOND, 1, SlotRules.DEFAULT.kept())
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
