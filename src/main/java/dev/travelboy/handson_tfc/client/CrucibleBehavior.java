package dev.travelboy.handson_tfc.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.Fluid;

import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.state.SlotRef;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import net.dries007.tfc.common.blockentities.CrucibleBlockEntity;
import net.dries007.tfc.util.FluidAlloy;
import net.dries007.tfc.util.tooltip.Tooltips;

import dev.travelboy.handson_tfc.station.MetalStations;

/**
 * The crucible: TFC's box of what is melted in it (the melt's name and each metal's share, scrolled with the wheel) standing above
 * it, and a white outline on each empty one of the nine places on its top.
 */
final class CrucibleBehavior implements StationBehavior {
    private static final String CONTENTS = "contents";
    private static final int PLACES = 9;

    private final CrucibleContentsPainter contents = new CrucibleContentsPainter(0.075F);

    CrucibleBehavior(StationView view) {
    }

    @Override
    public void onSceneReady(StationView view) {
        view.node(CONTENTS).ifPresent(node -> node.setPainter(contents));
        for (int i = 0; i < PLACES; i++) {
            view.node("input_" + i + "_hint").ifPresent(node -> node.setPainter(new SquareHintPainter(3.4F)));
        }
    }

    @Override
    public void tick(StationView view) {
        for (int i = 0; i < PLACES; i++) {
            boolean empty = view.state().getItem(SlotRef.of(MetalStations.INPUT, i)).isEmpty();
            view.node("input_" + i + "_hint").ifPresent(node -> node.setVisible(empty));
        }
        if (!(view.level().getBlockEntity(view.pos()) instanceof CrucibleBlockEntity crucible)) {
            return;
        }
        FluidAlloy alloy = crucible.getAlloy();
        var result = crucible.getAlloyResult();
        Component title = result.isEmpty() ? Component.empty() : result.getFluidType().getDescription().copy();
        List<Component> lines = new ArrayList<>();
        int total = alloy.getAmount();
        for (Object2DoubleMap.Entry<Fluid> entry : alloy.getContent().object2DoubleEntrySet()) {
            double amount = entry.getDoubleValue();
            // As TFC's screen: the metal's name, then its amount and share.
            float share = total == 0 ? 0.0F : Math.round(1000.0 * amount / total) / 10.0F;
            lines.add(Component.literal(entry.getKey().getFluidType().getDescription().getString() + ":")
                    .append(Component.translatable("tfc.tooltip.crucible_content_line", Tooltips.fluidUnits(amount),
                            String.format("%2.1f", share))));
        }
        contents.show(title, lines);
    }

    @Override
    public boolean onScroll(StationView view, String node, double delta) {
        return CONTENTS.equals(node) && contents.scroll(delta > 0 ? -1 : 1);
    }
}
