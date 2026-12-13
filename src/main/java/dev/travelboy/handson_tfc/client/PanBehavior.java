package dev.travelboy.handson_tfc.client;

import java.util.Optional;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;

import com.pockyl.diegesis.api.client.DiegesisParticles;
import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.event.SceneEvent;
import net.dries007.tfc.client.TFCSounds;
import org.joml.Vector3f;

import dev.travelboy.handson_tfc.station.WaterStations;

/**
 * Swirling the pan: hold the button on the water in the pan and go round, either way; the pan turns with the hand, water splashes, and the
 * degrees go to the server, which pans out the deposit after {@link WaterStations#SWIRLS} full rounds.
 */
final class PanBehavior implements StationBehavior {
    private static final String WATER = "water";
    private static final String PAN = "pan";
    private static final float MIDDLE = 8.0F;
    private static final float HEIGHT = 34.0F;

    private boolean swirling;
    private float last = Float.NaN;
    private float angle;
    private float unsent;
    private float sinceSound;

    PanBehavior(StationView view) {
    }

    @Override
    public void onEvent(StationView view, SceneEvent event) {
        if (event instanceof SceneEvent.Stroke stroke && WATER.equals(stroke.node())) {
            switch (stroke.phase()) {
                case START -> {
                    swirling = true;
                    last = Float.NaN;
                }
                case END -> swirling = false;
                default -> {
                }
            }
        }
    }

    @Override
    public void frame(StationView view, float deltaSeconds) {
        if (!swirling) {
            return;
        }
        Optional<Vector3f> at = view.cursorOn(HEIGHT);
        if (at.isEmpty()) {
            return;
        }
        float now = (float) Math.toDegrees(Mth.atan2(at.get().z() - MIDDLE, at.get().x() - MIDDLE));
        if (!Float.isNaN(last)) {
            // The pan turns the way the hand goes round, either way; every degree counts toward the washing.
            float turn = Mth.clamp(Mth.wrapDegrees(now - last), -40.0F, 40.0F);
            float step = Math.abs(turn);
            angle += turn;
            unsent += step;
            sinceSound += step;
            view.node(PAN).ifPresent(node -> node.rotateTo(0.0F, -angle, 0.0F, 0.0F));
            if (sinceSound >= 180.0F) {
                sinceSound = 0;
                view.playSound(TFCSounds.PANNING.get(), WATER, 0.6F, 1.0F);
                view.spawnParticles(DiegesisParticles.SPLASH, WATER, 3, 0xFF6F8FBF);
            }
        }
        last = now;
    }

    @Override
    public void tick(StationView view) {
        if (unsent >= 1.0F) {
            CompoundTag data = new CompoundTag();
            data.putFloat(WaterStations.DEGREES, Math.min(unsent, 60.0F));
            view.sendAction(WaterStations.ACTION_SWIRL, data);
            unsent = Math.max(0, unsent - 60.0F);
        }
    }
}
