package dev.travelboy.handson_tfc.station;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.state.StationSchema;
import com.pockyl.diegesis.api.station.StationType;
import net.dries007.tfc.util.data.KnappingType;

import dev.travelboy.handson_tfc.HandsOnConfig;
import dev.travelboy.handson_tfc.HandsOnTFC;

/**
 * Knapping, held: right click with rock, clay, fire clay, leather or a goat horn and the piece comes up in front of you as TFC's
 * 5 by 5 grid. Each click knocks off (or pinches, or cuts) one square. Behind it runs TFC's own knapping container, so the patterns,
 * the recipes and what is used up are TFC's.
 */
public final class KnappingStation {
    public static final ResourceLocation ID = HandsOnTFC.id("knapping");
    /** The items TFC's knapping types take (TFC's own tags), for the library to know which held items to watch. */
    public static final TagKey<Item> INPUTS = TagKey.create(Registries.ITEM, HandsOnTFC.id("knapping_inputs"));
    public static final String RESULT = "result";
    /** Custom action: square {@link #INDEX} (0..24, row by row) is knocked off. */
    public static final String ACTION_KNOCK = "knock";
    public static final String INDEX = "index";
    /** Data: the squares still standing, one bit each; and the knapping type's id, for the look. */
    public static final String PATTERN = "pattern";
    public static final String TYPE_ID = "type";
    /** Counts the pieces knapped at this opening: a new number means a fresh piece, whose squares all stand again. */
    public static final String PIECE = "piece";
    public static final ResourceLocation EFFECT_KNOCK = HandsOnTFC.id("knock");

    public static final StationType TYPE = Diegesis.station(ID)
            .heldTag(INPUTS)
            .whenHeld(stack -> KnappingType.get(stack) != null)
            .openWhenHeld((player, hand, stack) -> HandsOnConfig.enabled("knapping") && !player.isSecondaryUseActive()
                    && hand == net.minecraft.world.InteractionHand.MAIN_HAND
                    && KnappingType.get(stack) != null && KnappingType.get(stack).matches(stack))
            .schema(StationSchema.builder().output(RESULT).build())
            .logic(KnappingLogic::new)
            .build();

    private KnappingStation() {
    }

    public static void register() {
        Diegesis.register(TYPE);
    }
}
