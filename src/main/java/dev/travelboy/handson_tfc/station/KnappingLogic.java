package dev.travelboy.handson_tfc.station;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import com.pockyl.diegesis.api.station.StationContext;
import com.pockyl.diegesis.api.station.StationLogic;
import net.dries007.tfc.common.container.KnappingContainer;
import net.dries007.tfc.util.data.KnappingPattern;
import net.dries007.tfc.util.data.KnappingType;

/**
 * The server's side of knapping. TFC's own {@link KnappingContainer} is made for the held stack (never opened as a screen) and
 * every knock is its button press: it uses up the input as TFC does and finds the recipe. Taking the result is TFC's take, which
 * starts a fresh piece; leaving hands an untaken result back, as closing TFC's screen does.
 */
final class KnappingLogic implements StationLogic {
    private static final int SQUARES = KnappingPattern.MAX_WIDTH * KnappingPattern.MAX_HEIGHT;

    private KnappingContainer container;
    private KnappingType type;
    private int pieces;

    KnappingLogic(StationContext station) {
    }

    private KnappingContainer container(StationContext station, Player player) {
        if (container == null && !station.isClientSide()) {
            ItemStack stack = station.heldStack();
            type = KnappingType.get(stack);
            if (type == null) {
                return null;
            }
            InteractionHand hand = station.heldHand().orElse(InteractionHand.MAIN_HAND);
            int slot = hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : -1;
            container = KnappingContainer.create(stack, type, hand, slot, player.getInventory(), -1);
            pieces++;
            share(station);
        }
        return container;
    }

    @Override
    public void onOpen(StationContext station, Player player) {
        if (!station.isClientSide()) {
            container(station, player);
        }
    }

    @Override
    public void onCustomAction(StationContext station, Player player, String action, CompoundTag data) {
        if (!KnappingStation.ACTION_KNOCK.equals(action)) {
            return;
        }
        KnappingContainer knapping = container(station, player);
        int index = data.getInt(KnappingStation.INDEX);
        if (knapping == null || index < 0 || index >= SQUARES || !knapping.getPattern().get(index)) {
            return;
        }
        if (knapping.requiresReset()) {
            knapping.setRequiresReset(false);
        }
        knapping.onButtonPress(index, null);
        station.effect(KnappingStation.EFFECT_KNOCK, "cell_" + index);
        share(station);
        updateOutputs(station);
    }

    @Override
    public void updateOutputs(StationContext station) {
        station.state().setOutput(KnappingStation.RESULT,
                container == null ? ItemStack.EMPTY : container.getSlot(KnappingContainer.SLOT_OUTPUT).getItem().copy());
    }

    @Override
    public ItemStack takeOutput(StationContext station, Player player, String output) {
        if (container == null) {
            return ItemStack.EMPTY;
        }
        ItemStack result = container.getSlot(KnappingContainer.SLOT_OUTPUT).getItem();
        if (result.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack taken = result.copy();
        container.getSlot(KnappingContainer.SLOT_OUTPUT).set(ItemStack.EMPTY);
        container.onSlotTake(player, KnappingContainer.SLOT_OUTPUT, taken);
        // TFC's take empties the grid; with enough left in the hand a fresh piece comes up, as reopening TFC's screen gives one.
        container = null;
        ItemStack held = station.heldStack();
        if (!held.isEmpty() && type.matches(held)) {
            container(station, player);
        } else {
            // A copy: the state only sends data that differs from what it holds.
            CompoundTag data = station.state().data().copy();
            data.putInt(KnappingStation.PATTERN, 0);
            station.state().setData(data);
        }
        // Straight into the inventory, not onto the cursor: a carried stack would keep the next knocks from landing on the slab.
        net.neoforged.neoforge.items.ItemHandlerHelper.giveItemToPlayer(player, taken);
        // The taken piece must leave the result spot at once; nothing else refreshes it until the next knock.
        updateOutputs(station);
        return ItemStack.EMPTY;
    }

    @Override
    public void onClose(StationContext station, Player player) {
        if (container != null && !station.isClientSide()) {
            container.removed(player);
            container = null;
        }
    }

    /** Tells the clients which squares stand and what the piece is made of. */
    private void share(StationContext station) {
        if (container == null) {
            return;
        }
        int bits = 0;
        for (int i = 0; i < SQUARES; i++) {
            if (container.getPattern().get(i)) {
                bits |= 1 << i;
            }
        }
        // A copy: the state only sends data that differs from what it holds, so a tag changed in place never reaches the client.
        CompoundTag data = station.state().data().copy();
        data.putInt(KnappingStation.PATTERN, bits);
        data.putInt(KnappingStation.PIECE, pieces);
        data.putString(KnappingStation.TYPE_ID, String.valueOf(KnappingType.MANAGER.getId(type)));
        station.state().setData(data);
    }
}
