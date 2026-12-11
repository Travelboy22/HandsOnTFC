package dev.travelboy.handson_tfc.station;

import java.util.function.IntConsumer;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

import com.pockyl.diegesis.api.state.SlotStorage;

/** A window on some slots of a TFC block's own item handler, so the station works on TFC's inventory and nothing else. */
public final class HandlerSlots implements SlotStorage {
    private final IItemHandlerModifiable handler;
    private final int start;
    private final int count;
    private final IntConsumer changed;

    public HandlerSlots(IItemHandlerModifiable handler, int start, int count, IntConsumer changed) {
        this.handler = handler;
        this.start = start;
        this.count = count;
        this.changed = changed;
    }

    @Override
    public int size() {
        return count;
    }

    @Override
    public ItemStack get(int index) {
        return handler.getStackInSlot(start + index);
    }

    @Override
    public void set(int index, ItemStack stack) {
        handler.setStackInSlot(start + index, stack);
        changed.accept(start + index);
    }

    @Override
    public boolean mayPlace(int index, ItemStack stack) {
        return handler.isItemValid(start + index, stack);
    }

    @Override
    public int limit(int index, ItemStack stack) {
        return Math.min(handler.getSlotLimit(start + index), stack.getMaxStackSize());
    }
}
