package dev.travelboy.handson_tfc.client;

import net.minecraft.network.chat.Component;

import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.event.SceneEvent;

import dev.travelboy.handson_tfc.station.BarrelStation;

/**
 * The lid of a powderkeg or a large vessel, as the barrel's: propped tilted just off the top, a click swings it down onto the block
 * and seals it; a click on the sealed block lifts it back off. The keg's is its own sheet lid, 12 by 12 by 1; the vessel's is the
 * lid of TFC's model of that very vessel sealed ({@link SealedLidPainter}), so each glaze shows its own. The scene puts the lid at
 * the middle of the block's foot; where it lies on the block and where it rests are worked out here, per block.
 */
final class HopLidBehavior implements StationBehavior {
    private static final String LID = "lid";
    /** The closed vessel itself: clicked, it opens. Shown only while sealed. */
    private static final String OPENER = "opener";
    /** The lid at rest is tipped up on one side by this much, set ajar; on the barrel it lies flat. */
    private static final float TILT = 22.0F;
    /**
     * Where the lid rests, from where it lies on the block: aside and up, clear of what lies in the mouth, in scene pixels. The keg's
     * wide lid goes further aside than a vessel's small one.
     */
    private float restX = 10.0F;
    private float restUp = 5.0F;
    private float restZ = 1.5F;
    /** How long the lid takes to go on or come off, in seconds, and the same in ticks. */
    private static final float SWING = 0.35F;
    private static final int SWING_TICKS = 7;

    /** Ticks until the seal is sent, once the lid is swinging down; -1 when it is not. */
    private int closing = -1;
    /** The barrel's sealed state last tick, to see it open. */
    private Boolean wasSealed;

    /** How high the lid lies on this block (the scene's lid is at the block's foot), in pixels. */
    private float onY;

    HopLidBehavior(StationView view) {
    }

    @Override
    public void onSceneReady(StationView view) {
        boolean sealed = BarrelStation.sealed(view.level().getBlockState(view.pos()));
        var block = view.level().getBlockState(view.pos());
        view.node(LID).ifPresent(node -> {
            if (block.getBlock() instanceof net.dries007.tfc.common.blocks.devices.PowderkegBlock) {
                node.setVisual(com.pockyl.diegesis.api.scene.Visual.ofModel(dev.travelboy.handson_tfc.HandsOnTFC.id("block/powderkeg_lid")));
                // In the keg's top, where TFC's sealed keg has its sheet (a hair above, not to flicker with it).
                onY = 14.02F;
                restX = 10.0F;
                restUp = 8.0F;
                restZ = 5.0F;
            } else {
                SealedLidPainter painter = new SealedLidPainter(block, false);
                node.setPainter(painter);
                onY = painter.bottom() + 0.02F;
            }
            place(node, sealed);
        });
        wasSealed = sealed;
    }

    /** The lid at once on the block, flat, or at rest beside its top, leaning back. */
    private void place(com.pockyl.diegesis.api.client.NodeView node, boolean on) {
        if (on) {
            node.moveTo(0.0F, onY, 0.0F, 0.0F);
            node.rotateTo(0.0F, 0.0F, 0.0F, 0.0F);
        } else {
            node.moveTo(restX, onY + restUp, restZ, 0.0F);
            node.rotateTo(0.0F, 0.0F, TILT, 0.0F);
        }
    }

    @Override
    public void onEvent(StationView view, SceneEvent event) {
        if (!(event instanceof SceneEvent.Click click) || click.button() != 0 || closing >= 0) {
            return;
        }
        boolean sealed = BarrelStation.sealed(view.level().getBlockState(view.pos()));
        if (LID.equals(click.node()) && !sealed) {
            // Swung down onto the barrel first; the seal goes when it lands.
            view.node(LID).ifPresent(node -> {
                node.hopTo(0.0F, onY, 0.0F, 1.5F, SWING);
                node.rotateTo(0.0F, 0.0F, 0.0F, SWING);
            });
            closing = SWING_TICKS;
            view.playGesture("press");
        } else if (LID.equals(click.node()) || OPENER.equals(click.node())) {
            view.sendAction(dev.travelboy.handson_tfc.station.StorageStations.ACTION_SEAL, new net.minecraft.nbt.CompoundTag());
            view.playGesture("press");
        }
    }

    @Override
    public void tick(StationView view) {
        if (closing > 0) {
            closing--;
        } else if (closing == 0) {
            closing = -1;
            view.sendAction(dev.travelboy.handson_tfc.station.StorageStations.ACTION_SEAL, new net.minecraft.nbt.CompoundTag());
        }
        boolean sealed = BarrelStation.sealed(view.level().getBlockState(view.pos()));
        if (wasSealed != null && wasSealed && !sealed) {
            // Opened: the lid starts on the barrel, flat, and lifts back to where it rests.
            view.node(LID).ifPresent(node -> {
                place(node, true);
                node.hopTo(restX, onY + restUp, restZ, 1.5F, SWING);
                node.rotateTo(0.0F, 0.0F, TILT, SWING);
            });
        } else if (wasSealed != null && !wasSealed && sealed && closing < 0) {
            // Sealed some other way (by TFC's screen, say): the lid is on.
            view.node(LID).ifPresent(node -> place(node, true));
        }
        wasSealed = sealed;
        final Component tooltip = Component.translatable(sealed ? "handson_tfc.lid.open" : "handson_tfc.lid.seal");
        // The lid stays drawn while sealed, lying on the keg: the keg's own model is not redrawn while it is worked.
        view.node(LID).ifPresent(node -> {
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
