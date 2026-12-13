package dev.travelboy.handson_tfc.client;

import java.util.List;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ModelEvent;

import com.pockyl.diegesis.api.scene.Visual;

import dev.travelboy.handson_tfc.HandsOnTFC;

/** The barrel lid as TFC draws it on a sealed barrel (its wood's sheet, 10 by 10 by 1), one model per TFC wood. */
final class BarrelLids {
    static final List<String> WOODS = List.of("acacia", "ash", "aspen", "birch", "blackwood", "chestnut", "douglas_fir", "hickory",
            "kapok", "mangrove", "maple", "oak", "palm", "pine", "rosewood", "sequoia", "spruce", "sycamore", "white_cedar", "willow");

    private BarrelLids() {
    }

    static ResourceLocation model(String wood) {
        return HandsOnTFC.id("block/barrel_lid/" + wood);
    }

    static void register(ModelEvent.RegisterAdditional event) {
        WOODS.forEach(wood -> event.register(ModelResourceLocation.standalone(model(wood))));
        // The forge's flat bellows button, also a model only a scene names.
        event.register(ModelResourceLocation.standalone(HandsOnTFC.id("block/bellows_button")));
        event.register(ModelResourceLocation.standalone(HandsOnTFC.id("block/powderkeg_lid")));
    }

    /** The lid for this barrel's wood (a TFC barrel is {@code tfc:wood/barrel/<wood>}); oak for any other barrel. */
    static Visual of(BlockState barrel) {
        String path = BuiltInRegistries.BLOCK.getKey(barrel.getBlock()).getPath();
        String wood = path.substring(path.lastIndexOf('/') + 1);
        return Visual.ofModel(model(WOODS.contains(wood) ? wood : "oak"));
    }
}
