package dev.travelboy.handson_tfc.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.Fluid;

import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.event.SceneEvent;
import com.pockyl.diegesis.api.state.SlotRef;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import net.dries007.tfc.common.blockentities.CrucibleBlockEntity;
import net.dries007.tfc.util.AlloyView;
import net.dries007.tfc.util.Metal;
import net.dries007.tfc.util.Tooltips;

import dev.travelboy.handson_tfc.station.MetalStations;

/**
 * The crucible: TFC's box of what is melted in it (the melt's name and each metal's share, scrolled with the wheel) standing above
 * it, and a white outline on each empty one of the nine places on its top. The box's scroll handle can be dragged too.
 */
final class CrucibleBehavior implements StationBehavior {
    private static final String CONTENTS = "contents";
    private static final int PLACES = 9;

    /** Where crucible.json stands the box: its middle, and its up direction (turned -55 about x, then 180 about y). */
    private static final float BOX_X = 8.0F;
    private static final float BOX_Y = 19.0F;
    private static final float BOX_Z = 20.0F;
    private static final float UP_Y = (float) Math.cos(Math.toRadians(55));
    private static final float UP_Z = (float) Math.sin(Math.toRadians(55));

    /**
     * Under a blast furnace the view's camera sits up in the furnace, whose underside hides the top of the screen: there the box
     * comes forward and down to just behind the top's back row, where it is all in sight.
     */
    private static final float UNDER_DOWN = -0.2F;
    private static final float UNDER_FORWARD = -2.5F;

    private final CrucibleContentsPainter contents = new CrucibleContentsPainter(0.1F);
    private boolean dragging;
    /** How far the box is moved from where crucible.json stands it. */
    private float movedY;
    private float movedZ;

    CrucibleBehavior(StationView view) {
    }

    @Override
    public void onSceneReady(StationView view) {
        view.node(CONTENTS).ifPresent(node -> node.setPainter(contents));
        if (!view.level().getBlockState(view.pos().above()).isAir()) {
            movedY = UNDER_DOWN;
            movedZ = UNDER_FORWARD;
            view.node(CONTENTS).ifPresent(node -> node.moveTo(0.0F, movedY, movedZ, 0.0F));
        }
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
        AlloyView alloy = crucible.getAlloy();
        Metal result = alloy.getAmount() <= 0 ? null : alloy.getResult(view.level());
        Component title = result == null ? Component.empty() : Component.translatable(result.getTranslationKey());
        List<Component> lines = new ArrayList<>();
        int total = alloy.getAmount();
        for (Object2DoubleMap.Entry<Metal> entry : alloy.getMetals().object2DoubleEntrySet()) {
            double amount = entry.getDoubleValue();
            // As TFC's screen: the metal's name, then its amount and share.
            float share = total == 0 ? 0.0F : Math.round(1000.0 * amount / total) / 10.0F;
            lines.add(Component.translatable(entry.getKey().getTranslationKey()).append(":")
                    .append(Component.translatable("tfc.tooltip.crucible_content_line", Tooltips.fluidUnits(amount),
                            String.format("%2.1f", share))));
        }
        contents.show(title, lines);
    }

    @Override
    public void onEvent(StationView view, SceneEvent event) {
        if (!(event instanceof SceneEvent.Stroke stroke) || !CONTENTS.equals(stroke.node())) {
            return;
        }
        var point = stroke.point();
        if (!Float.isFinite(point.x()) || !Float.isFinite(point.y()) || !Float.isFinite(point.z())) {
            return;
        }
        // The point in the box's own frame: its x runs toward scene -x (turned 180), its y along the box's up.
        float x = contents.screenX(BOX_X - point.x());
        float y = contents.screenY((point.y() - BOX_Y - movedY) * UP_Y + (point.z() - BOX_Z - movedZ) * UP_Z);
        switch (stroke.phase()) {
            case START -> {
                dragging = contents.onTrack(x, y);
                if (dragging) {
                    contents.dragTo(y);
                }
            }
            case MOVE -> {
                if (dragging) {
                    contents.dragTo(y);
                }
            }
            default -> dragging = false;
        }
    }

    @Override
    public boolean onScroll(StationView view, String node, double delta) {
        return CONTENTS.equals(node) && contents.scroll(delta > 0 ? -1 : 1);
    }
}
