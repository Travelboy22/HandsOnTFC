package dev.travelboy.handson_tfc.client;

import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.state.SlotRef;

import dev.travelboy.handson_tfc.station.SaladStation;

/** The salad bowl: a faint square on each empty place in the bowl, gone once something lies there. */
final class SaladBehavior implements StationBehavior {
    private static final int PLACES = 5;

    SaladBehavior(StationView view) {
    }

    @Override
    public void onSceneReady(StationView view) {
        for (int i = 0; i < PLACES; i++) {
            view.node("input_" + i + "_hint").ifPresent(node -> node.setPainter(new SquareHintPainter(2.8F)));
        }
    }

    @Override
    public void tick(StationView view) {
        for (int i = 0; i < PLACES; i++) {
            boolean empty = view.state().getItem(SlotRef.of(SaladStation.INPUT, i)).isEmpty();
            view.node("input_" + i + "_hint").ifPresent(node -> node.setVisible(empty));
        }
    }
}
