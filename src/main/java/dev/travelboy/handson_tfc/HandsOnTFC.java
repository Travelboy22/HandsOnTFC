package dev.travelboy.handson_tfc;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

import dev.travelboy.handson_tfc.client.HandsOnTFCClient;
import dev.travelboy.handson_tfc.station.Stations;

/**
 * Hands-On TerraFirmaCraft: TFC's blocks worked with your hands in the world, on Pocky's Diegesis. A fork of Hands-On Fishing by
 * Pocky (MIT). Every recipe, timer and rule stays TFC's own; the stations only change how the player gives TFC its input.
 */
@Mod(HandsOnTFC.MOD_ID)
public final class HandsOnTFC {
    public static final String MOD_ID = "handson_tfc";

    public HandsOnTFC(IEventBus modBus, ModContainer container, Dist dist) {
        container.registerConfig(ModConfig.Type.SERVER, HandsOnConfig.SPEC);
        Stations.register();
        ConfigResync.register(modBus);
        if (dist.isClient()) {
            HandsOnTFCClient.init(modBus);
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
