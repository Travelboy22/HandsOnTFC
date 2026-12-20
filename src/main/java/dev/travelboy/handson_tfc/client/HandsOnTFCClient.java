package dev.travelboy.handson_tfc.client;

import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;

import com.pockyl.diegesis.api.client.DiegesisClient;

import dev.travelboy.handson_tfc.station.AnvilStation;
import dev.travelboy.handson_tfc.station.BarrelStation;
import dev.travelboy.handson_tfc.station.FireStations;
import dev.travelboy.handson_tfc.station.FurnaceStations;
import dev.travelboy.handson_tfc.station.MetalStations;
import dev.travelboy.handson_tfc.station.KnappingStation;
import dev.travelboy.handson_tfc.station.QuernStation;
import dev.travelboy.handson_tfc.station.StorageStations;
import dev.travelboy.handson_tfc.station.WaterStations;

/** Client setup: the looks and the hand of every station. */
public final class HandsOnTFCClient {
    private HandsOnTFCClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, false, net.minecraftforge.client.event.ModelEvent.RegisterAdditional.class, BarrelLids::register);
        modBus.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, false, net.minecraftforge.client.event.ModelEvent.RegisterAdditional.class, TuyereBehavior::register);
        modBus.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, false, net.minecraftforge.client.event.ModelEvent.ModifyBakingResult.class, PotBars::wrap);
        modBus.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, false, FMLClientSetupEvent.class, event -> event.enqueueWork(HandsOnTFCClient::registerBehaviors));
        MinecraftForge.EVENT_BUS.addListener((TickEvent.RenderTickEvent event) -> {
            if (event.phase == TickEvent.Phase.START) {
                WorkedQuerns.nextFrame();
                WorkedAnvils.nextFrame();
            }
        });
        MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, false, net.minecraftforge.client.event.ScreenEvent.MouseButtonPressed.Pre.class, AnvilBehavior::onPress);
        MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, false, net.minecraftforge.client.event.ScreenEvent.MouseButtonReleased.Pre.class, AnvilBehavior::onRelease);
        MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, false, net.minecraftforge.client.event.ScreenEvent.Render.Post.class, AnvilBehavior::drawCursor);
        MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, false, net.minecraftforge.client.event.ScreenEvent.MouseButtonPressed.Pre.class, KnappingBehavior::onMouse);
        MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, false, net.minecraftforge.client.event.ScreenEvent.MouseButtonReleased.Pre.class, KnappingBehavior::onMouse);
        MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, false, net.minecraftforge.client.event.ScreenEvent.Render.Post.class, KnappingBehavior::drawFlight);
        modBus.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, false, RegisterClientReloadListenersEvent.class,
                event -> event.registerReloadListener((ResourceManagerReloadListener) manager -> {
                    TfcButtonPainter.forget();
                }));
    }

    private static void registerBehaviors() {
        for (var type : dev.travelboy.handson_tfc.station.TfcScreen.stations()) {
            DiegesisClient.addBehavior(type.id(), TfcScreenBehavior::new);
        }
        DiegesisClient.registerBehavior(QuernStation.ID, QuernBehavior::new);
        DiegesisClient.registerBehavior(dev.travelboy.handson_tfc.station.SaladStation.ID, SaladBehavior::new);
        for (var id : new net.minecraft.resources.ResourceLocation[] {AnvilStation.ID, AnvilStation.ROCK_ID}) {
            DiegesisClient.registerBehavior(id, AnvilBehavior::new);
            DiegesisClient.addBook(id, view -> new AnvilBook());
        }
        DiegesisClient.registerBehavior(KnappingStation.ID, KnappingBehavior::new);
        DiegesisClient.registerBehavior(BarrelStation.ID, BarrelBehavior::new);
        for (var type : new com.pockyl.diegesis.api.station.StationType[] {FireStations.FIREPIT, FireStations.GRILL, FireStations.POT,
                MetalStations.CHARCOAL_FORGE, MetalStations.CRUCIBLE, FurnaceStations.BLAST_FURNACE}) {
            DiegesisClient.registerBehavior(type.id(), HeatBehavior::new);
        }
        DiegesisClient.addBehavior(FireStations.POT.id(), PotBars.Behavior::new);
        DiegesisClient.addBehavior(MetalStations.CRUCIBLE.id(), CrucibleBehavior::new);
        DiegesisClient.addBehavior(FurnaceStations.BLAST_FURNACE.id(), TuyereBehavior::new);
        DiegesisClient.registerBehavior(StorageStations.LARGE_VESSEL.id(), HopLidBehavior::new);
        DiegesisClient.registerBehavior(StorageStations.POWDERKEG.id(), HopLidBehavior::new);
        DiegesisClient.registerBehavior(WaterStations.PAN_ID, PanBehavior::new);
    }
}
