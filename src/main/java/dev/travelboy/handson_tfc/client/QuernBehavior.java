package dev.travelboy.handson_tfc.client;

import java.util.Optional;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.event.SceneEvent;
import com.pockyl.diegesis.api.state.StationState;
import net.dries007.tfc.common.blockentities.QuernBlockEntity;
import org.joml.Vector3f;

import dev.travelboy.handson_tfc.station.QuernStation;

/**
 * The hand at the quern: while the button is held on the handle, the handstone follows the cursor round its middle. Only the
 * forward way grinds (the way TFC's stone turns); the degrees go to the server a few times a second.
 */
final class QuernBehavior implements StationBehavior {
    /** The stone's middle and its top, scene pixels. */
    private static final float MIDDLE = 8.0F;
    private static final float TOP = 14.0F;
    private static final String STONE = "stone";
    private static final String HANDLE = "handle";
    /**
     * The wooden peg on TFC's handstone, off the stone's middle in scene pixels: model 3,3 about 8,8, drawn at scale 1.25 and
     * halved by the item's fixed display.
     */
    private static final float PEG = -3.125F;
    private static final String HANDSTONE = "handstone";
    /** A hand cannot turn more than this in one frame; a jump of the cursor is not a turn. */
    private static final float MOST_PER_FRAME = 40.0F;

    private boolean turning;
    private float lastCursor = Float.NaN;
    private float angle;
    private float unsent;
    /** Whether the station's stone stands in for TFC's this frame. */
    private boolean showing;
    /** Set when the scene is ready: the station's stone starts where TFC's stands. */
    private boolean started;

    QuernBehavior(StationView view) {
    }

    @Override
    public void onSceneReady(StationView view) {
        view.node(HANDSTONE).ifPresent(node -> node.setVisible(false));
    }

    @Override
    public void onClose(StationView view) {
        handBack(view);
    }

    /**
     * The scene turns with the side the player works from, TFC's stone with the world. The scene's turn is measured where the
     * scene puts its +x in the world, as a turn about +Y (degrees). The station's stone turns about +Y by the scene's turn less
     * its own angle, TFC's by less TFC's angle, so TFC's angle is the station's less the scene's turn.
     */
    private static float sceneTurn(StationView view) {
        Vec3 middle = view.toWorld(MIDDLE, 0.0F, MIDDLE);
        Vec3 east = view.toWorld(MIDDLE + 8.0F, 0.0F, MIDDLE).subtract(middle);
        return (float) Math.toDegrees(Math.atan2(-east.z, east.x));
    }

    private static float tfcAngle(StationView view, float stationAngle) {
        return stationAngle - sceneTurn(view);
    }

    private void handBack(StationView view) {
        if (showing) {
            showing = false;
            WorkedQuerns.left(view.pos(), tfcAngle(view, angle));
        }
    }

    @Override
    public void onEvent(StationView view, SceneEvent event) {
        if (event instanceof SceneEvent.Stroke stroke && HANDLE.equals(stroke.node())) {
            switch (stroke.phase()) {
                case START -> {
                    turning = true;
                    lastCursor = Float.NaN;
                }
                case END -> turning = false;
                default -> {
                }
            }
        }
    }

    @Override
    public void frame(StationView view, float deltaSeconds) {
        if (!started) {
            started = true;
            if (view.level().getBlockEntity(view.pos()) instanceof QuernBlockEntity quern) {
                angle = Mth.positiveModulo((float) Math.toDegrees(quern.getRotationAngle(0.0F)) + sceneTurn(view), 360.0F);
            }
        }
        if (turning) {
            Optional<Vector3f> cursor = view.cursorOn(TOP);
            if (cursor.isPresent()) {
                float now = (float) Math.toDegrees(Mth.atan2(cursor.get().z() - MIDDLE, cursor.get().x() - MIDDLE));
                if (!Float.isNaN(lastCursor)) {
                    float step = Mth.wrapDegrees(now - lastCursor);
                    // The stone turns one way: counter-clockwise seen from above, as TFC turns it.
                    if (step > 0.0F) {
                        step = Math.min(step, MOST_PER_FRAME);
                        angle = (angle + step) % 360.0F;
                        unsent += step;
                    }
                }
                lastCursor = now;
            }
        }
        view.node(STONE).ifPresent(node -> node.rotateTo(0.0F, -angle, 0.0F, 0.0F));
        // The peg is what the hand takes: its zone goes round with the stone. moveTo is an offset from where the scene sets the
        // zone, which is the peg at rest, so the zone moves by where the turn puts the peg less where it started.
        view.node(STONE).ifPresent(stone -> {
            Vector3f rest = new Vector3f(MIDDLE + PEG, 0.0F, MIDDLE + PEG);
            Vector3f now = stone.sceneMatrix().transformPosition(new Vector3f(PEG, 0.0F, PEG));
            view.node(HANDLE).ifPresent(node -> node.moveTo(now.x() - rest.x(), 0.0F, now.z() - rest.z(), 0.0F));
        });
        // The scene's handstone stands in for TFC's only while the block is hidden for working it, and only over a real one.
        // Otherwise TFC draws the quern itself, and an empty quern would show a handstone that is not there.
        // Exactly one of the two stones is drawn each frame: TFC leaves its own out just while the station's shows, and takes over
        // at the station's angle when it stops, easing back to its own.
        QuernBlockEntity quern = view.level().getBlockEntity(view.pos()) instanceof QuernBlockEntity found ? found : null;
        boolean show = quern != null && quern.hasHandstone() && view.isBlockHidden();
        view.node(HANDSTONE).ifPresent(node -> node.setVisible(show));
        if (show) {
            WorkedQuerns.seen(view.pos(), tfcAngle(view, angle));
            showing = true;
        } else {
            handBack(view);
        }
    }

    @Override
    public void tick(StationView view) {
        if (unsent >= 1.0F) {
            CompoundTag data = new CompoundTag();
            data.putFloat(QuernStation.DEGREES, Math.min(unsent, 60.0F));
            view.sendAction(QuernStation.ACTION_TURN, data);
            unsent = Math.max(0.0F, unsent - 60.0F);
        }
    }

    @Override
    public void onStateChanged(StationView view, StationState.Changes changes) {
        // Someone else turning it: follow the server's angle.
        if (!view.isFocused() && changes.data()) {
            angle = view.state().data().getFloat(QuernStation.ANGLE);
        }
    }
}
