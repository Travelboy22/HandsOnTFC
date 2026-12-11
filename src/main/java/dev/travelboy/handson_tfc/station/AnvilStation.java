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

import dev.travelboy.handson_tfc.HandsOnConfig;
import dev.travelboy.handson_tfc.HandsOnTFC;

/**
 * Every TFC anvil, stone or metal. The piece lies on the face and the hammer comes down where the player clicks: each place on
 * the anvil is one of TFC's eight forging techniques, and each blow is TFC's own {@code work} with its rules, heat and wear. Two
 * pieces and flux weld with a blow on the second piece; the plan is picked in the book beside the anvil.
 */
public final class AnvilStation {
    public static final ResourceLocation ID = HandsOnTFC.id("anvil");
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

    public static final StationType TYPE = Diegesis.station(ID)
            .tag(TFCTags.Blocks.ANVILS)
            .schema(StationSchema.builder()
                    .slots(MAIN, 1, SlotRules.DEFAULT.kept())
                    .slots(SECOND, 1, SlotRules.DEFAULT.kept())
                    .slots(HAMMER, 1, SlotRules.DEFAULT.kept())
                    .slots(FLUX, 1, SlotRules.DEFAULT.kept())
                    .build())
            .logic(AnvilLogic::new)
            .openWhen(AnvilStation::opens)
            .build();

    private AnvilStation() {
    }

    public static void register() {
        Diegesis.register(TYPE);
    }

    static boolean opens(Player player, BlockPos pos, BlockState state) {
        return HandsOnConfig.enabled("anvil")
                && !player.isSecondaryUseActive()
                && player.level().getBlockEntity(pos) instanceof AnvilBlockEntity;
    }
}
