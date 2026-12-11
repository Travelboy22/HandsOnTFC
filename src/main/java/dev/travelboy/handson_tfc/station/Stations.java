package dev.travelboy.handson_tfc.station;

/** Every station of the mod, registered the same on both sides during mod construction. */
public final class Stations {
    private Stations() {
    }

    public static void register() {
        QuernStation.register();
        AnvilStation.register();
        KnappingStation.register();
        BarrelStation.register();
        FireStations.register();
        MetalStations.register();
        CraftStations.register();
        StorageStations.register();
        SewingStation.register();
        SaladStation.register();
        ScribingStation.register();
        WaterStations.register();
        FurnaceStations.register();
        TfcScreen.register();
    }
}
