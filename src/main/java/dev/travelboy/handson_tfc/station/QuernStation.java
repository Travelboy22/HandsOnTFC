package dev.travelboy.handson_tfc.station;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.state.SlotRules;
import com.pockyl.diegesis.api.state.StationSchema;
import com.pockyl.diegesis.api.station.StationType;
import net.dries007.tfc.common.blockentities.QuernBlockEntity;
import net.dries007.tfc.common.blocks.TFCBlocks;

import dev.travelboy.handson_tfc.HandsOnConfig;
import dev.travelboy.handson_tfc.HandsOnTFC;

/**
 * The quern: put what is ground on the stone, take the handstone's handle and turn it. Every full turn is one grind of TFC's own
 * quern recipe, with TFC's own wear on the handstone. A quern driven by an axle keeps working by itself and opens no station.
 */
public final class QuernStation {
    public static final ResourceLocation ID = HandsOnTFC.id("quern");
    public static final String INPUT = "input";
    public static final String OUTPUT = "output";
    /** Custom action: the handle went round by {@link #DEGREES} since the last one. */
    public static final String ACTION_TURN = "turn";
    public static final String DEGREES = "degrees";
    /** Data: the handstone's angle in degrees, for everyone who watches. */
    public static final String ANGLE = "angle";

    public static final StationType TYPE = Diegesis.station(ID)
            .block(TFCBlocks.QUERN)
            .schema(StationSchema.builder()
                    .slots(INPUT, 1, SlotRules.DEFAULT.kept())
                    .slots(OUTPUT, 1, SlotRules.DEFAULT.kept().accepts(stack -> false))
                    .build())
            .logic(QuernLogic::new)
            .openWhen(QuernStation::opens)
            .hidesBlock()
            // The view comes from the player's side, so stepping in and out does not swing the camera round the quern. The
            // station's stone takes over from TFC's at TFC's angle and hands it back at its own (QuernBehavior).
            .orientation(StationType.Orientation.PLAYER)
            .build();

    private QuernStation() {
    }

    public static void register() {
        Diegesis.register(TYPE);
    }

    /** Sneaking keeps TFC's own use; a quern without a handstone, or one an axle turns, is not worked by hand. */
    static boolean opens(Player player, BlockPos pos, BlockState state) {
        return HandsOnConfig.enabled("quern")
                && Hands.mayOpen(player)
                && player.level().getBlockEntity(pos) instanceof QuernBlockEntity quern
                && quern.hasHandstone()
                && !quern.isConnectedToNetwork();
    }
}
