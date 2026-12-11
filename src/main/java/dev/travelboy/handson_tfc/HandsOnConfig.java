package dev.travelboy.handson_tfc;

import java.util.LinkedHashMap;
import java.util.Map;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * One switch per TFC block: {@code config/handson_tfc-server.toml}, which a copy in a world's {@code serverconfig/} overrides.
 * NeoForge sends a server config to every client that joins, and {@link ConfigResync} sends it again when the file changes, so
 * the server decides for everyone: a block switched off there keeps TFC's own use and GUI on every client.
 */
public final class HandsOnConfig {
    public static final ModConfigSpec SPEC;
    private static final Map<String, ModConfigSpec.BooleanValue> SWITCHES = new LinkedHashMap<>();

    /** Every block that can be a station, and what its switch says. */
    private static final String[][] BLOCKS = {
            {"quern", "The quern: turn the handstone by its handle. Each full turn is one grind of TFC's quern recipe."},
            {"anvil", "Every anvil: strike the places on the anvil with the hammer, one per forging technique; plans in the book."},
            {"knapping", "Knapping (rock, clay, fire clay, leather, goat horn): the piece floats in front of you, click squares off."},
            {"barrel", "Upright barrels: drop the item in, set a bucket or jug on the bung, click the lid to seal or open."},
            {"firepit", "The firepit (and the stove): drop logs into the fire, put what cooks on it, take what is done."},
            {"grill", "The grill: drop logs under it, lay up to five things on the grate."},
            {"pot", "The pot (and the stove pot): drop logs under it, drop up to five ingredients in. Water and soup stay TFC's bucket and bowl uses."},
            {"charcoal_forge", "The charcoal forge: charcoal into the bed, pieces into the coals, pump the bellows beside it by its handle."},
            {"crucible", "The crucible: drop what melts into its mouth, set a mold on the pouring spot to fill it."},
            {"loom", "The loom: put the yarn or string on the beam, draw the shuttle across for each pass."},
            {"scraping", "The soaked hide on a log: with a knife in hand, draw it over the hide to scrape it."},
            {"large_vessel", "Large vessels: lay things in its mouth, click the lid to seal or open it."},
            {"powderkeg", "The powderkeg: lay the powder in, click the lid to seal or open it."},
            {"nest_box", "The nest box: take the eggs from the straw."},
            {"crate", "Crates: lay things in and take them out of the open crate."},
            {"sewing_table", "The sewing table: lay cloth square by square and stitch the corners with the needle; patterns in the book."},
            {"salad", "Salads: right click with a bowl, drop up to five foods into it, take the salad. Sneak for TFC's screen."},
            {"scribing_table", "The scribing table: lay the item and ink, type the new name, take the named item."},
            {"sluice", "The sluice: shovel soil onto its head by hand, a handful per click."},
            {"pan", "The gold pan: right click with a filled pan standing in water, then swirl it in circles."},
            {"blast_furnace", "The blast furnace: set the tuyere, pump the bellows beside it, see its heat and what is in it."},
            {"firebox", "The firebox: lay fuel on its grate, pump the bellows beside it."},
            {"log_pile", "Log piles: lay logs on the pile and take them off."},
            {"mold_table", "The mold table: set a mold on it and take what was cast."},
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
