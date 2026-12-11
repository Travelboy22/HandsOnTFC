package dev.travelboy.handson_tfc;

import java.util.LinkedHashMap;
import java.util.Map;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * One switch per TFC block: {@code serverconfig/handson_tfc-server.toml} in the world folder (defaults from
 * {@code defaultconfigs/}). NeoForge sends a server config to every client that joins, so the server decides for everyone: a
 * block switched off there keeps TFC's own use and GUI on every client.
 */
public final class HandsOnConfig {
    public static final ModConfigSpec SPEC;
    private static final Map<String, ModConfigSpec.BooleanValue> SWITCHES = new LinkedHashMap<>();

    /** Every block that can be a station, and what its switch says. */
    private static final String[][] BLOCKS = {
            {"quern", "The quern: turn the handstone by its handle. Each full turn is one grind of TFC's quern recipe."},
            {"anvil", "Every anvil: strike the places on the anvil with the hammer, one per forging technique; plans in the book."},
    };

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment("Each switch makes that TFC block a hands-on station (true, the default) or keeps TFC's own GUI (false).",
                "Sneak + right click always opens TFC's own GUI.").push("stations");
        for (String[] block : BLOCKS) {
            SWITCHES.put(block[0], builder.comment(block[1]).define(block[0], true));
        }
        builder.pop();
        SPEC = builder.build();
    }

    private HandsOnConfig() {
    }

    /** Whether the block's station is on; before a world's config is loaded every station counts as off. */
    public static boolean enabled(String block) {
        ModConfigSpec.BooleanValue value = SWITCHES.get(block);
        if (value == null || !SPEC.isLoaded()) {
            return false;
        }
        return value.get();
    }
}
