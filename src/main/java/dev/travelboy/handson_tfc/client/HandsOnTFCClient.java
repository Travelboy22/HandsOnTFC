package dev.travelboy.handson_tfc.client;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

import com.pockyl.diegesis.api.client.DiegesisClient;

import dev.travelboy.handson_tfc.station.AnvilStation;
import dev.travelboy.handson_tfc.station.BarrelStation;
import dev.travelboy.handson_tfc.station.FireStations;
import dev.travelboy.handson_tfc.station.MetalStations;
import dev.travelboy.handson_tfc.station.KnappingStation;
import dev.travelboy.handson_tfc.station.QuernStation;

/** Client setup: the looks and the hand of every station. */
public final class HandsOnTFCClient {
    private HandsOnTFCClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(HandsOnTFCClient::registerBehaviors));
    }

    private static void registerBehaviors() {
        DiegesisClient.registerBehavior(QuernStation.ID, QuernBehavior::new);
        DiegesisClient.registerBehavior(AnvilStation.ID, AnvilBehavior::new);
        DiegesisClient.addBook(AnvilStation.ID, view -> new AnvilBook());
        DiegesisClient.registerBehavior(KnappingStation.ID, KnappingBehavior::new);
        DiegesisClient.registerBehavior(BarrelStation.ID, BarrelBehavior::new);
        for (var type : new com.pockyl.diegesis.api.station.StationType[] {FireStations.FIREPIT, FireStations.GRILL, FireStations.POT,
                MetalStations.CHARCOAL_FORGE, MetalStations.CRUCIBLE}) {
            DiegesisClient.registerBehavior(type.id(), HeatBehavior::new);
        }
    }
}
