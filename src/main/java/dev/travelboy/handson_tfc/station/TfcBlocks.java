package dev.travelboy.handson_tfc.station;

import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

/** Every registered block of a TFC block class (all woods, metals and rocks, also addons' that use TFC's classes). */
final class TfcBlocks {
    private TfcBlocks() {
    }

    static List<Block> ofClass(Class<?> type) {
        return BuiltInRegistries.BLOCK.stream().filter(type::isInstance).toList();
    }
}
