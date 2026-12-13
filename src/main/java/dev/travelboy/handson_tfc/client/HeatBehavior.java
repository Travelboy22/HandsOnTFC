package dev.travelboy.handson_tfc.client;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.pockyl.diegesis.api.client.DiegesisParticles;
import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.event.SceneEvent;
import net.dries007.tfc.common.blockentities.AbstractFirepitBlockEntity;
import net.dries007.tfc.common.blockentities.CharcoalForgeBlockEntity;
import net.dries007.tfc.common.blockentities.CrucibleBlockEntity;
import net.dries007.tfc.common.component.heat.Heat;
import net.dries007.tfc.util.Helpers;

import dev.travelboy.handson_tfc.station.MetalStations;

/**
 * Fire devices: the {@code heat} node tells TFC's heat by its colour name (as TFC's tooltips do), and at the forge the bellows
 * handle is pumped: pressed down on it and pulled down two pixels is one push of TFC's bellows; lift it to push again.
 */
final class HeatBehavior implements StationBehavior {
    private static final String HEAT = "heat";
    private static final String HANDLE = "bellows_handle";
    private static final float PUSH = 2.0F;
    private static final String FUEL_HINT = "fuel_hint";
    /** TFC's thermometer, where a scene has one (the firepit's lies on the stones beside the fire). */
    private static final String HEAT_BAR = "heat_bar";

    private final HeatBarPainter heatBar = new HeatBarPainter(0.12F);

    private float startY = Float.NaN;
    private boolean pushed;

    HeatBehavior(StationView view) {
    }

    @Override
    public void onSceneReady(StationView view) {
        view.node(FUEL_HINT).ifPresent(node -> node.setPainter(new LogHintPainter()));
        view.node(HEAT_BAR).ifPresent(node -> node.setPainter(heatBar));
    }

    @Override
    public void tick(StationView view) {
        // The grey log shows on the fuel place while it is empty.
        boolean noFuel = view.state().getItem(com.pockyl.diegesis.api.state.SlotRef.of("fuel", 0)).isEmpty();
        view.node(FUEL_HINT).ifPresent(node -> node.setVisible(noFuel));
        float temperature = temperatureOf(view.level().getBlockEntity(view.pos()));
        if (temperature < 0) {
            return;
        }
        heatBar.show(temperature);
        MutableComponent text = Component.translatable("handson_tfc.heat");
        if (temperature < 1.0F) {
            text.append(Component.translatable("handson_tfc.heat.cold"));
        } else {
            Heat heat = Heat.getHeat(temperature);
            text.append(heat == null ? Component.translatable("handson_tfc.heat.cold") : Helpers.translateEnum(heat).withStyle(heat.getColor()));
        }
        if (view.level().getBlockEntity(view.pos()) instanceof net.dries007.tfc.common.blockentities.BlastFurnaceBlockEntity furnace) {
            // What TFC's blast furnace screen shows: how much ore, fuel and flux is in it, out of its capacity.
            text.append("\n").append(Component.translatable("handson_tfc.blast_furnace.contents", furnace.getInputCount(),
                    furnace.getFuelCount(), furnace.getCatalystCount(), furnace.getCapacity()));
        }
        view.node(HEAT).ifPresent(node -> node.setTooltip(text));
        view.node(HEAT_BAR).ifPresent(node -> node.setTooltip(text));
    }

    @Override
    public void onEvent(StationView view, SceneEvent event) {
        if (!(event instanceof SceneEvent.Stroke stroke) || !HANDLE.equals(stroke.node())) {
            return;
        }
        switch (stroke.phase()) {
            case START -> {
                startY = stroke.point().y();
                pushed = false;
            }
            case MOVE -> {
                if (Float.isNaN(startY)) {
                    return;
                }
                float down = startY - stroke.point().y();
                view.node(HANDLE).ifPresent(node -> node.moveTo(node.definition().transform().pos().x(),
                        node.definition().transform().pos().y() - Math.max(0, Math.min(down, 3.0F)),
                        node.definition().transform().pos().z(), 0.0F));
                if (!pushed && down >= PUSH) {
                    pushed = true;
                    view.sendAction(MetalStations.ACTION_PUMP, new CompoundTag());
                    view.spawnParticles(DiegesisParticles.SPARK, HEAT, 6, 0xFFFFA040);
                    view.playGesture("press");
                } else if (pushed && down < 0.5F) {
                    pushed = false;
                }
            }
            case END -> {
                startY = Float.NaN;
                view.node(HANDLE).ifPresent(node -> node.moveTo(node.definition().transform().pos().x(),
                        node.definition().transform().pos().y(), node.definition().transform().pos().z(), 0.2F));
            }
            default -> {
            }
        }
    }

    static float temperatureOf(BlockEntity be) {
        if (be instanceof AbstractFirepitBlockEntity<?> fire) {
            return fire.getTemperature();
        }
        if (be instanceof CharcoalForgeBlockEntity forge) {
            return forge.getTemperature();
        }
        if (be instanceof net.dries007.tfc.common.blockentities.BlastFurnaceBlockEntity furnace) {
            return furnace.getTemperature();
        }
        if (be instanceof net.dries007.tfc.common.blockentities.FireboxBlockEntity firebox) {
            return firebox.getTemperature();
        }
        if (be instanceof CrucibleBlockEntity crucible) {
            return crucible.getTemperature();
        }
        return -1.0F;
    }
}
