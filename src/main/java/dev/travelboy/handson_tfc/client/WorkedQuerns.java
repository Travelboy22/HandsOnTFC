package dev.travelboy.handson_tfc.client;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.core.BlockPos;

/**
 * The querns this client is drawing as stations right now. While one is worked, the station's own handstone turns with the hand,
 * so TFC's renderer leaves its still handstone out there. A quern not seen for a moment is TFC's again, even if the station
 * closed without a word.
 */
public final class WorkedQuerns {
    private static final long FRESH_NANOS = 250_000_000L;
    private static final Map<BlockPos, Long> SEEN = new HashMap<>();

    private WorkedQuerns() {
    }

    static void seen(BlockPos pos) {
        SEEN.put(pos.immutable(), System.nanoTime());
    }

    static void forget(BlockPos pos) {
        SEEN.remove(pos);
    }

    public static boolean isWorked(BlockPos pos) {
        Long last = SEEN.get(pos);
        if (last == null) {
            return false;
        }
        if (System.nanoTime() - last > FRESH_NANOS) {
            SEEN.remove(pos);
            return false;
        }
        return true;
    }
}
