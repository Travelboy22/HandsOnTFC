package dev.travelboy.handson_tfc.client;

import net.minecraft.nbt.CompoundTag;

import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.event.SceneEvent;

import dev.travelboy.handson_tfc.station.TfcScreen;

/** The mark that opens TFC's own screen for the block: a click on it, and the player steps out into TFC's screen. */
final class TfcScreenBehavior implements StationBehavior {
    static final String NODE = "tfc_screen";

    TfcScreenBehavior(StationView view) {
    }

    @Override
    public void onEvent(StationView view, SceneEvent event) {
        if (event instanceof SceneEvent.Click click && click.button() == 0 && NODE.equals(click.node())) {
            view.sendAction(TfcScreen.ACTION, new CompoundTag());
        }
    }
}
