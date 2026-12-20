package dev.travelboy.handson_tfc.client;

import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;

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
        modBus.addListener(net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional.class, BarrelLids::register);
        modBus.addListener(net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional.class, TuyereBehavior::register);
        modBus.addListener(net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult.class, PotBars::wrap);
        modBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(HandsOnTFCClient::registerBehaviors));
        NeoForge.EVENT_BUS.addListener(RenderFrameEvent.Pre.class, event -> {
            WorkedQuerns.nextFrame();
            WorkedAnvils.nextFrame();
        });
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ScreenEvent.MouseButtonPressed.Pre.class, AnvilBehavior::onPress);
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ScreenEvent.MouseButtonReleased.Pre.class, AnvilBehavior::onRelease);
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ScreenEvent.Render.Post.class, AnvilBehavior::drawCursor);
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ScreenEvent.MouseButtonPressed.Pre.class, KnappingBehavior::onMouse);
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ScreenEvent.MouseButtonReleased.Pre.class, KnappingBehavior::onMouse);
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ScreenEvent.Render.Post.class, KnappingBehavior::drawFlight);
        modBus.addListener(RegisterClientReloadListenersEvent.class,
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
                MetalStations.CHARCOAL_FORGE, MetalStations.CRUCIBLE, FurnaceStations.BLAST_FURNACE, FurnaceStations.FIREBOX}) {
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
