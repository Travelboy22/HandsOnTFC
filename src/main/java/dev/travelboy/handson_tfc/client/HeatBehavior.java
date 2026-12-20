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
import net.dries007.tfc.common.capabilities.heat.Heat;
import net.dries007.tfc.util.Helpers;

import dev.travelboy.handson_tfc.station.MetalStations;

/**
 * Fire devices: the {@code heat} node tells TFC's heat by its colour name (as TFC's tooltips do), and the bellows handle pumps TFC's
 * bellows beside the device: a click on it is one push (it dips and comes back up), and so is pressing it and pulling it down two
 * pixels; lift it to push again.
 */
final class HeatBehavior implements StationBehavior {
    private static final String HEAT = "heat";
    private static final String HANDLE = "bellows_handle";
    private static final float PUSH = 2.0F;
    private static final String FUEL_HINT = "fuel_hint";
    /** TFC's thermometer, where a scene has one (the firepit's lies on the stones beside the fire). */
    private static final String HEAT_BAR = "heat_bar";
    /** How far from the middle of the bellows' top, toward the forge, its button lies, in pixels. */
    private static final float TOWARD_FORGE = 3.0F;

    private final HeatBarPainter heatBar = new HeatBarPainter(0.12F);

    private float startY = Float.NaN;
    private boolean pushed;
    /** Ticks left of a click's dip of the handle; 0 when it rests. */
    private int dip;
    /** Where the handle rests, from where the scene puts it: at the forge, on top of the real bellows beside it. */
    private float baseX;
    private float baseY;
    private float baseZ;
    /** Which way a push moves the button: down into the bellows' top, or into its front where it stands on its face. */
    private float pressX;
    private float pressY = -1.0F;
    private float pressZ;
    private float paperShiftX;
    private float paperShiftZ;

    HeatBehavior(StationView view) {
    }

    @Override
    public void onSceneReady(StationView view) {
        view.node(FUEL_HINT).ifPresent(node -> node.setPainter(new LogHintPainter()));
        heatBar.use(layoutFor(view.level().getBlockEntity(view.pos())));
        view.node(HEAT_BAR).ifPresent(node -> node.setPainter(heatBar));
        var block = view.level().getBlockState(view.pos());
        if (block.is(net.dries007.tfc.common.blocks.TFCBlocks.BLAST_FURNACE.get())) {
            placeAtFirebox(view);
        }
        if (view.level().getBlockState(view.pos()).is(net.dries007.tfc.common.blocks.TFCBlocks.CRUCIBLE.get())) {
            barClearOfBlocks(view);
        }
        if (view.level().getBlockState(view.pos()).is(net.dries007.tfc.common.blocks.TFCBlocks.CHARCOAL_FORGE.get())) {
            paperOnNeighbour(view, 0.0F, 0.0F);
            view.node(HANDLE).ifPresent(node -> {
                net.minecraft.core.BlockPos bellows = bellowsBeside(view);
                if (bellows == null) {
                    // No bellows blows into this forge: no button to push.
                    node.setVisible(false);
                    return;
                }
                // The scene puts the button on a bellows east of the forge; this moves it onto wherever the bellows stands.
                // On the bellows' top, toward its end at the forge.
                var at = node.definition().transform().pos();
                int dx = bellows.getX() - view.pos().getX();
                int dz = bellows.getZ() - view.pos().getZ();
                // TFC 3: the bellows stands one up beside the forge (the forge sunk in the floor). Its top is too near the camera:
                // the button stands on its front instead, the face over the forge, upright and facing it.
                boolean raised = bellows.getY() > view.pos().getY();
                if (raised) {
                    baseX = (dx == 0 ? 8 : 8 + dx * 8.0F) - at.x();
                    baseY = 24.0F - at.y();
                    baseZ = (dz == 0 ? 8 : 8 + dz * 8.0F) - at.z();
                    // Turned from lying flat (facing up) to standing on that face, facing the forge.
                    node.rotateTo(dz * -90.0F, 0.0F, dx * 90.0F, 0.0F);
                    pressX = dx;
                    pressY = 0.0F;
                    pressZ = dz;
                } else {
                    baseX = dx * 16 + 8 - dx * TOWARD_FORGE - at.x();
                    baseY = (bellows.getY() - view.pos().getY()) * 16 + 16.2F - at.y();
                    baseZ = dz * 16 + 8 - dz * TOWARD_FORGE - at.z();
                }
                node.moveTo(baseX, baseY, baseZ, 0.0F);
                // The thermometer lies between the forge and the button: the scene puts it on the forge's east edge.
                view.node(HEAT_BAR).ifPresent(bar -> {
                    var put = bar.definition().transform().pos();
                    // A raised bellows hangs over that edge: the thermometer goes to the forge's other edge.
                    int side = raised ? -1 : 1;
                    float barX = dx == 0 ? put.x() : 8 + side * dx * 8.9F;
                    float barZ = dz == 0 ? put.z() : 8 + side * dz * 8.9F;
                    bar.moveTo(barX - put.x(), 0.0F, barZ - put.z(), 0.0F);
                });
                if (raised) {
                    // The thermometer now stands where the paper lies (beside the forge on the far side): the paper moves out of its way.
                    paperShiftX = -dx * 2.5F;
                    paperShiftZ = -dz * 2.5F;
                    paperOnNeighbour(view, paperShiftX, paperShiftZ);
                }
            });
        }
    }

    /**
     * The crucible's thermometer stands beside it. On TFC 3 the forge's bellows stands one up, level with a crucible on the forge,
     * and would hide it: then the thermometer stands on the crucible's other side.
     */
    private static void barClearOfBlocks(StationView view) {
        view.node(HEAT_BAR).ifPresent(bar -> {
            net.minecraft.core.BlockPos at = net.minecraft.core.BlockPos.containing(bar.worldPosition());
            if (at.equals(view.pos()) || view.level().getBlockState(at).getCollisionShape(view.level(), at).isEmpty()) {
                return;
            }
            float x = bar.definition().transform().pos().x();
            bar.moveTo((16 - x) - x, 0.0F, 0.0F, 0.0F);
        });
    }

    /**
     * The forge's sheet of paper (TFC's screen) lies beside it on the west, at the forge's height. A block standing there would hide
     * it: then it lies on that block's top instead.
     */
    private static void paperOnNeighbour(StationView view, float shiftX, float shiftZ) {
        view.node(TfcScreenBehavior.NODE).ifPresent(node -> {
            net.minecraft.core.BlockPos west = view.pos().west();
            var state = view.level().getBlockState(west);
            var shape = state.getCollisionShape(view.level(), west);
            if (shape.isEmpty()) {
                node.moveTo(shiftX, 0.0F, shiftZ, 0.0F);
                return;
            }
            float top = (float) shape.max(net.minecraft.core.Direction.Axis.Y) * 16.0F + 0.1F;
            float at = node.definition().transform().pos().y();
            node.moveTo(shiftX, Math.max(0.0F, top - at), shiftZ, 0.0F);
        });
    }

    /**
     * The firebox and the blast furnace, seen from the front with a kiln or chimney over them: the button stands on the front of the bellows beside it, the thermometer
     * on the seam between them. The scene puts them for a bellows east of the firebox; this mirrors them for one on the west.
     */
    private void placeAtFirebox(StationView view) {
        pressX = 0.0F;
        pressY = 0.0F;
        pressZ = 1.0F;
        net.minecraft.core.BlockPos bellows = bellowsBeside(view);
        if (bellows == null || bellows.getX() >= view.pos().getX()) {
            return;
        }
        view.node(HANDLE).ifPresent(node -> {
            float x = node.definition().transform().pos().x();
            baseX = (16 - x) - x;
            node.moveTo(baseX, baseY, baseZ, 0.0F);
        });
        view.node(HEAT_BAR).ifPresent(bar -> {
            float x = bar.definition().transform().pos().x();
            bar.moveTo((16 - x) - x, 0.0F, 0.0F, 0.0F);
        });
    }

    /** The TFC bellows blowing into the forge: beside it, on top of it, or beside it one up (a forge sunk in the floor). */
    private static net.minecraft.core.BlockPos bellowsBeside(StationView view) {
        for (net.minecraft.core.Direction side : net.minecraft.core.Direction.values()) {
            if (side == net.minecraft.core.Direction.DOWN) {
                continue;
            }
            net.minecraft.core.BlockPos next = view.pos().relative(side);
            if (view.level().getBlockEntity(next) instanceof net.dries007.tfc.common.blockentities.BellowsBlockEntity) {
                return next;
            }
            if (view.level().getBlockEntity(next.above()) instanceof net.dries007.tfc.common.blockentities.BellowsBlockEntity) {
                return next.above();
            }
        }
        return null;
    }

    @Override
    public void tick(StationView view) {
        // The grey log shows on the fuel place while it is empty.
        boolean noFuel = view.state().getItem(com.pockyl.diegesis.api.state.SlotRef.of("fuel", 0)).isEmpty();
        view.node(FUEL_HINT).ifPresent(node -> node.setVisible(noFuel));
        if (dip > 0 && --dip == 0) {
            rest(view, 0.15F);
        }
        // The server's number, as TFC's screen has it; the block's copy on this side only until the first one comes.
        CompoundTag shared = view.state().data();
        float temperature = shared.contains(dev.travelboy.handson_tfc.station.Heats.HEAT)
                ? shared.getFloat(dev.travelboy.handson_tfc.station.Heats.HEAT)
                : temperatureOf(view.level().getBlockEntity(view.pos()));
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
            boolean known = shared.contains(dev.travelboy.handson_tfc.station.Heats.CAPACITY);
            text.append("\n").append(Component.translatable("handson_tfc.blast_furnace.contents",
                    known ? shared.getInt(dev.travelboy.handson_tfc.station.Heats.ORE) : furnace.getInputCount(),
                    known ? shared.getInt(dev.travelboy.handson_tfc.station.Heats.FUEL) : furnace.getFuelCount(),
                    known ? shared.getInt(dev.travelboy.handson_tfc.station.Heats.FLUX) : furnace.getCatalystCount(),
                    known ? shared.getInt(dev.travelboy.handson_tfc.station.Heats.CAPACITY) : furnace.getCapacity()));
        }
        view.node(HEAT).ifPresent(node -> node.setTooltip(text));
        view.node(HEAT_BAR).ifPresent(node -> node.setTooltip(text));
    }

    @Override
    public void onEvent(StationView view, SceneEvent event) {
        if (event instanceof SceneEvent.Click click && click.button() == 0 && HANDLE.equals(click.node())) {
            pump(view);
            // Pressed down a moment, then back up.
            view.node(HANDLE).ifPresent(node -> node.moveTo(baseX + pressX * 0.6F, baseY + pressY * 0.6F, baseZ + pressZ * 0.6F, 0.08F));
            dip = 4;
            return;
        }
        if (!(event instanceof SceneEvent.Stroke stroke) || !HANDLE.equals(stroke.node())) {
            return;
        }
        switch (stroke.phase()) {
            case START -> {
                startY = Float.isFinite(stroke.point().y()) ? stroke.point().y() : Float.NaN;
                pushed = false;
            }
            case MOVE -> {
                if (Float.isNaN(startY)) {
                    return;
                }
                float down = startY - stroke.point().y();
                if (!Float.isFinite(down)) {
                    // A pull off the handle's plane has no height: the handle stays where it is rather than vanishing.
                    return;
                }
                // moveTo is an offset from where the scene puts the handle.
                float by = Math.max(0, Math.min(down, 3.0F));
                view.node(HANDLE).ifPresent(node -> node.moveTo(baseX + pressX * by, baseY + pressY * by, baseZ + pressZ * by, 0.0F));
                if (!pushed && down >= PUSH) {
                    pushed = true;
                    pump(view);
                } else if (pushed && down < 0.5F) {
                    pushed = false;
                }
            }
            case END -> {
                startY = Float.NaN;
                rest(view, 0.2F);
            }
            default -> {
            }
        }
    }

    /** One push of TFC's bellows. */
    private static void pump(StationView view) {
        view.sendAction(MetalStations.ACTION_PUMP, new CompoundTag());
        view.spawnParticles(DiegesisParticles.SPARK, HEAT, 6, 0xFFFFA040);
        view.playGesture("press");
    }

    /** The handle back where the scene puts it. */
    private void rest(StationView view, float seconds) {
        view.node(HANDLE).ifPresent(node -> node.moveTo(baseX, baseY, baseZ, seconds));
    }

    /** The thermometer as the device's own TFC screen lays it out. */
    private static HeatBarPainter.Layout layoutFor(BlockEntity be) {
        if (be instanceof net.dries007.tfc.common.blockentities.GrillBlockEntity) {
            return HeatBarPainter.Layout.GRILL;
        }
        if (be instanceof net.dries007.tfc.common.blockentities.PotBlockEntity) {
            return HeatBarPainter.Layout.POT;
        }
        if (be instanceof CharcoalForgeBlockEntity) {
            return HeatBarPainter.Layout.FORGE;
        }
        if (be instanceof net.dries007.tfc.common.blockentities.BlastFurnaceBlockEntity
                || be instanceof CrucibleBlockEntity) {
            return HeatBarPainter.Layout.BLAST_FURNACE;
        }
        return HeatBarPainter.Layout.FIREPIT;
    }

    static float temperatureOf(BlockEntity be) {
        return dev.travelboy.handson_tfc.station.Heats.temperatureOf(be);
    }
}
