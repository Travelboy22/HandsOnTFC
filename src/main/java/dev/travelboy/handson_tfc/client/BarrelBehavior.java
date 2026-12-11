package dev.travelboy.handson_tfc.client;

import net.minecraft.network.chat.Component;

import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.event.SceneEvent;
import net.dries007.tfc.common.blockentities.BarrelBlockEntity;
import net.dries007.tfc.util.calendar.ICalendar;

import dev.travelboy.handson_tfc.station.BarrelStation;

/** The lid: a click seals or opens the barrel. Its tooltip says which, and what the sealed barrel is making and for how long. */
final class BarrelBehavior implements StationBehavior {
    private static final String LID = "lid";
    /** The closed vessel itself: clicked, it opens. Shown only while sealed. */
    private static final String OPENER = "opener";

    BarrelBehavior(StationView view) {
    }

    @Override
    public void onEvent(StationView view, SceneEvent event) {
        if (event instanceof SceneEvent.Click click && click.button() == 0 && (LID.equals(click.node()) || OPENER.equals(click.node()))) {
            view.sendAction(BarrelStation.ACTION_SEAL, new net.minecraft.nbt.CompoundTag());
            view.playGesture("press");
        }
    }

    @Override
    public void tick(StationView view) {
        boolean sealed = BarrelStation.sealed(view.level().getBlockState(view.pos()));
        Component text = Component.translatable(sealed ? "handson_tfc.barrel.open" : "handson_tfc.barrel.seal");
        if (sealed && view.level().getBlockEntity(view.pos()) instanceof BarrelBlockEntity barrel) {
            Component recipe = barrel.getRecipeTooltip();
            if (recipe != null) {
                long hours = Math.max(0, barrel.getRemainingTicks()) / ICalendar.CALENDAR_TICKS_IN_HOUR;
                text = text.copy().append("\n").append(recipe).append("\n")
                        .append(Component.translatable("handson_tfc.barrel.hours", hours));
            }
        }
        final Component tooltip = text;
        view.node(LID).ifPresent(node -> {
            node.setVisible(!sealed);
            node.setTooltip(tooltip);
        });
        // What lies inside is not seen through a closed lid.
        view.node("item").ifPresent(node -> node.setVisible(!sealed));
        view.node(OPENER).ifPresent(node -> {
            node.setVisible(sealed);
            node.setTooltip(tooltip);
        });
    }
}
