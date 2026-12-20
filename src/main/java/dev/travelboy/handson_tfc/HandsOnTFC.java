package dev.travelboy.handson_tfc;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

import dev.travelboy.handson_tfc.client.HandsOnTFCClient;
import dev.travelboy.handson_tfc.station.Stations;

/**
 * Hands-On TerraFirmaCraft: TFC's blocks worked with your hands in the world, on Pocky's Diegesis. A fork of Hands-On Fishing by
 * Pocky (MIT). Every recipe, timer and rule stays TFC's own; the stations only change how the player gives TFC its input.
 */
@Mod(HandsOnTFC.MOD_ID)
public final class HandsOnTFC {
    public static final String MOD_ID = "handson_tfc";

    public HandsOnTFC() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        Dist dist = FMLEnvironment.dist;
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, HandsOnConfig.SPEC);
        Stations.register();
        ConfigResync.register(modBus);
        if (dist.isClient()) {
            HandsOnTFCClient.init(modBus);
        }
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
