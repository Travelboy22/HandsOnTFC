package dev.travelboy.handson_tfc.client;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

/**
 * The querns this client is drawing as stations right now, and the ones just left. While one is worked, the station's own
 * handstone turns with the hand, so TFC's renderer leaves its still handstone out there. A quern not seen for a moment is TFC's
 * again, even if the station closed without a word. When the player steps away, TFC's stone takes over at the angle the hand left
 * it and eases back to its own, instead of jumping.
 */
public final class WorkedQuerns {
    /** The frame being drawn, counted by {@link #nextFrame}. A station stone not drawn this frame or the last has stopped. */
    private static long frame;
    /** How long the stone takes to settle back, at most. */
    private static final float SETTLE_SECONDS = 0.6F;
    private static final Map<BlockPos, Seen> SEEN = new HashMap<>();
    private static final Map<BlockPos, Settling> SETTLING = new HashMap<>();

    private WorkedQuerns() {
    }

    /** The station's stone was drawn this frame, at TFC's angle {@code degrees} (see QuernBehavior). */
    static void nextFrame() {
        frame++;
    }

    static void seen(BlockPos pos, float degrees) {
        SEEN.put(pos.immutable(), new Seen(degrees, frame));
        SETTLING.remove(pos);
    }

    /** The player stepped away with the stone turned {@code degrees} (the station's way: about Y, as TFC's own turn). */
    static void left(BlockPos pos, float degrees) {
        SEEN.remove(pos);
        SETTLING.put(pos.immutable(), new Settling((float) Math.toRadians(degrees), System.nanoTime()));
    }

    public static boolean isWorked(BlockPos pos) {
        Seen last = SEEN.get(pos);
        if (last == null) {
            return false;
        }
        if (frame - last.frame > 1) {
            // The station stopped drawing without a word (closing): TFC's stone takes over where it was last seen.
            left(pos, last.degrees);
            return false;
        }
        return true;
    }

    /** TFC's angle for the handstone (radians), eased from where the hand left it when the player has just stepped away. */
    public static float handstoneAngle(BlockPos pos, float tfcAngle) {
        Settling settling = SETTLING.get(pos);
        if (settling == null) {
            return tfcAngle;
        }
        if (Float.isNaN(settling.offset)) {
            // The shorter way back to TFC's angle.
            settling.offset = Mth.wrapDegrees((float) Math.toDegrees(settling.start - tfcAngle));
        }
        float seconds = (System.nanoTime() - settling.since) / 1.0E9F;
        float duration = SETTLE_SECONDS * Math.min(1.0F, Math.abs(settling.offset) / 180.0F + 0.25F);
        if (seconds >= duration) {
            SETTLING.remove(pos);
            return tfcAngle;
        }
        float t = seconds / duration;
        float ease = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
        return tfcAngle + (float) Math.toRadians(settling.offset * (1.0F - ease));
    }

    private record Seen(float degrees, long frame) {
    }

    private static final class Settling {
        final float start;
        final long since;
        /** Degrees from TFC's angle to the hand's, the short way; set at the first frame TFC draws. */
        float offset = Float.NaN;

        Settling(float start, long since) {
            this.start = start;
            this.since = since;
        }
    }
}
