package dev.travelboy.handson_tfc.client;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.event.SceneEvent;

import dev.travelboy.handson_tfc.station.BarrelStation;
import dev.travelboy.handson_tfc.station.StorageStations;

/** The lid of a large vessel or powderkeg: a click seals or opens it; its tooltip says which. */
final class LidBehavior implements StationBehavior {
    private static final String LID = "lid";
    /** The closed vessel itself: clicked, it opens. Shown only while sealed. */
    private static final String OPENER = "opener";

    LidBehavior(StationView view) {
    }

    @Override
    public void onSceneReady(StationView view) {
        // The lid as TFC draws it on this very block, sealed: the vessel's glaze, the keg's sheet.
        var block = view.level().getBlockState(view.pos());
        boolean keg = block.getBlock() instanceof net.dries007.tfc.common.blocks.devices.PowderkegBlock;
        view.node(LID).ifPresent(node -> node.setPainter(new SealedLidPainter(block, keg)));
    }

    @Override
    public void onEvent(StationView view, SceneEvent event) {
        if (event instanceof SceneEvent.Click click && click.button() == 0 && (LID.equals(click.node()) || OPENER.equals(click.node()))) {
            view.sendAction(StorageStations.ACTION_SEAL, new CompoundTag());
            view.playGesture("press");
        }
    }

    @Override
    public void tick(StationView view) {
        boolean sealed = BarrelStation.sealed(view.level().getBlockState(view.pos()));
        Component tooltip = Component.translatable(sealed ? "handson_tfc.lid.open" : "handson_tfc.lid.seal");
        view.node(LID).ifPresent(node -> {
            node.setVisible(!sealed);
            node.setTooltip(tooltip);
        });
        // What lies inside is not seen through a closed lid.
        for (int i = 0; i < 36; i++) {
            view.node("items_" + i).ifPresent(node -> node.setVisible(!sealed));
        }
        view.node(OPENER).ifPresent(node -> {
            node.setVisible(sealed);
            node.setTooltip(tooltip);
        });
    }
}
