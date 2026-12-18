package dev.travelboy.handson_tfc.client;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.core.BlockPos;

/**
 * The anvils whose piece this client's hammer anvil is drawing right now (changing shape blow by blow), so TFC's renderer leaves
 * that piece out. An anvil not marked this frame or the last is TFC's again, even if the station closed without a word.
 */
public final class WorkedAnvils {
    private static long frame;
    private static final Map<BlockPos, Long> SEEN = new HashMap<>();

    private WorkedAnvils() {
    }

    static void nextFrame() {
        frame++;
    }

    static void seen(BlockPos pos) {
        SEEN.put(pos.immutable(), frame);
    }

    public static boolean isWorked(BlockPos pos) {
        Long at = SEEN.get(pos);
        return at != null && frame - at <= 1;
    }
}
