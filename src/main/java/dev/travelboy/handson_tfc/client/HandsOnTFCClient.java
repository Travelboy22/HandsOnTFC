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
import dev.travelboy.handson_tfc.station.CraftStations;
import dev.travelboy.handson_tfc.station.FireStations;
import dev.travelboy.handson_tfc.station.FurnaceStations;
import dev.travelboy.handson_tfc.station.MetalStations;
import dev.travelboy.handson_tfc.station.KnappingStation;
import dev.travelboy.handson_tfc.station.QuernStation;
import dev.travelboy.handson_tfc.station.ScribingStation;
import dev.travelboy.handson_tfc.station.SewingStation;
import dev.travelboy.handson_tfc.station.StorageStations;
import dev.travelboy.handson_tfc.station.WaterStations;

/** Client setup: the looks and the hand of every station. */
public final class HandsOnTFCClient {
    private HandsOnTFCClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional.class, BarrelLids::register);
        modBus.addListener(net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult.class, PotBars::wrap);
        modBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(HandsOnTFCClient::registerBehaviors));
        NeoForge.EVENT_BUS.addListener(RenderFrameEvent.Pre.class, event -> WorkedQuerns.nextFrame());
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ScreenEvent.MouseButtonPressed.Pre.class, KnappingBehavior::onMouse);
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ScreenEvent.MouseButtonReleased.Pre.class, KnappingBehavior::onMouse);
        modBus.addListener(RegisterClientReloadListenersEvent.class,
                event -> event.registerReloadListener((ResourceManagerReloadListener) manager -> {
                    WorkBarPainter.forget();
                    TfcButtonPainter.forget();
                }));
    }

    private static void registerBehaviors() {
        for (var type : dev.travelboy.handson_tfc.station.TfcScreen.stations()) {
            DiegesisClient.addBehavior(type.id(), TfcScreenBehavior::new);
        }
        DiegesisClient.registerBehavior(QuernStation.ID, QuernBehavior::new);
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
        DiegesisClient.registerBehavior(CraftStations.LOOM.id(), CraftBehaviors.Loom::new);
        DiegesisClient.registerBehavior(CraftStations.SCRAPING.id(), CraftBehaviors.Scraping::new);
        DiegesisClient.registerBehavior(StorageStations.LARGE_VESSEL.id(), LidBehavior::new);
        DiegesisClient.registerBehavior(StorageStations.POWDERKEG.id(), PowderkegBehavior::new);
        DiegesisClient.registerBehavior(SewingStation.ID, SewingBehavior::new);
        DiegesisClient.addBook(SewingStation.ID, view -> new SewingBehavior.Book());
        DiegesisClient.registerBehavior(ScribingStation.ID, ScribingBehavior::new);
        DiegesisClient.registerBehavior(WaterStations.PAN_ID, PanBehavior::new);
    }
}
