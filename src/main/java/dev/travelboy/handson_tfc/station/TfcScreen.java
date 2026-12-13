package dev.travelboy.handson_tfc.station;

import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.station.StationContext;
import com.pockyl.diegesis.api.station.StationListener;
import com.pockyl.diegesis.api.station.StationType;
import net.dries007.tfc.common.blockentities.AnvilBlockEntity;

/**
 * The way back to TFC's own screen from a station: TFC opens its screens only on a plain use, which the station takes, and its sneak
 * uses do other things (sealing, taking the pot or the piece off). A small mark in the scene sends {@link #ACTION}; the player
 * steps out of the station and TFC's screen for the block opens, so add-ons that live in TFC's screens (a weld button) stay
 * reachable.
 */
public final class TfcScreen {
    public static final String ACTION = "tfc_screen";

    private TfcScreen() {
    }

    /** The stations whose block has a TFC screen (not the crate or the log pile: TFC gives them none in 1.21). */
    public static List<StationType> stations() {
        return List.of(AnvilStation.TYPE, AnvilStation.ROCK_TYPE, BarrelStation.TYPE, FireStations.FIREPIT, FireStations.GRILL, FireStations.POT,
                MetalStations.CHARCOAL_FORGE, MetalStations.CRUCIBLE, StorageStations.LARGE_VESSEL, StorageStations.POWDERKEG,
                StorageStations.NEST_BOX, FurnaceStations.BLAST_FURNACE, FurnaceStations.FIREBOX,
                SewingStation.TYPE, ScribingStation.TYPE);
    }

    public static void register() {
        StationListener listener = new StationListener() {
            @Override
            public void onCustomAction(StationContext station, Player player, String action, CompoundTag data) {
                if (ACTION.equals(action) && player instanceof ServerPlayer serverPlayer) {
                    open(station, serverPlayer);
                }
            }
        };
        for (StationType type : stations()) {
            Diegesis.addListener(type.id(), listener);
        }
    }

    private static void open(StationContext station, ServerPlayer player) {
        BlockEntity be = station.blockEntity();
        MenuProvider provider = be instanceof AnvilBlockEntity anvil ? anvil.anvilProvider()
                : be instanceof MenuProvider menu ? menu
                : station.blockState().getMenuProvider(station.level(), station.pos());
        if (provider == null) {
            return;
        }
        Diegesis.close(player);
        // Next tick, once the station has let the player go, as TFC's own use opens it.
        player.server.execute(() -> player.openMenu(provider, station.pos()));
    }
}
