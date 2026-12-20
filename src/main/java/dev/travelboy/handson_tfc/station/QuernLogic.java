package dev.travelboy.handson_tfc.station;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import com.pockyl.diegesis.api.station.StationContext;
import com.pockyl.diegesis.api.station.StationLogic;
import net.dries007.tfc.common.blockentities.QuernBlockEntity;

import dev.travelboy.handson_tfc.mixin.QuernBlockEntityAccessor;

/**
 * The server's side of the quern. The handle's turning comes in as degrees; at every full turn TFC starts its own grind, and the
 * grind is brought to its end on TFC's next tick: TFC makes the output, wears the handstone and plays its sounds.
 */
final class QuernLogic implements StationLogic {
    /** The most one action may turn the handle: a client cannot grind faster than a hand turns. */
    private static final float MOST_PER_ACTION = 60.0F;
    private static final float FULL_TURN = 360.0F;

    private float turned;
    private float angle;

    QuernLogic(StationContext station) {
        if (station.blockEntity() instanceof QuernBlockEntity quern) {
            station.state().bindSlots(QuernStation.INPUT,
                    new HandlerSlots(dev.travelboy.handson_tfc.station.Inv.of(quern), quern, QuernBlockEntity.SLOT_INPUT, 1, quern::setAndUpdateSlots, false));
            station.state().bindSlots(QuernStation.OUTPUT,
                    new HandlerSlots(dev.travelboy.handson_tfc.station.Inv.of(quern), quern, QuernBlockEntity.SLOT_OUTPUT, 1, quern::setAndUpdateSlots, true));
        }
    }

    @Override
    public void onCustomAction(StationContext station, Player player, String action, CompoundTag data) {
        if (!QuernStation.ACTION_TURN.equals(action) || !(station.blockEntity() instanceof QuernBlockEntity quern)) {
            return;
        }
        float degrees = Mth.clamp(data.getFloat(QuernStation.DEGREES), 0.0F, MOST_PER_ACTION);
        if (!(degrees > 0.0F) || !quern.hasHandstone()) {
            return;
        }
        angle = (angle + degrees) % FULL_TURN;
        CompoundTag shared = station.state().data().copy();
        shared.putFloat(QuernStation.ANGLE, angle);
        station.state().setData(shared);

        ItemStack input = dev.travelboy.handson_tfc.station.Inv.of(quern).getStackInSlot(QuernBlockEntity.SLOT_INPUT);
        if (input.isEmpty()) {
            turned = 0.0F;
            return;
        }
        if (station.level() instanceof ServerLevel level && level.random.nextInt(3) == 0) {
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, input), station.pos().getX() + 0.5D,
                    station.pos().getY() + 0.875D, station.pos().getZ() + 0.5D, 1, 0.2D, 0.1D, 0.2D, 0.1D);
        }
        turned = Math.min(turned + degrees, 2 * FULL_TURN);
        // TFC finishes the last grind on its next tick; the turning meanwhile counts toward the next one.
        if (turned >= FULL_TURN && !quern.isGrinding()) {
            turned -= FULL_TURN;
            if (quern.startGrinding()) {
                // TFC's own grind, finished on its next tick instead of after 90 ticks: the hand did the turning.
                ((QuernBlockEntityAccessor) quern).handson_tfc$setRecipeTimer(1.0F);
            } else {
                turned = 0.0F;
            }
        }
    }
}
