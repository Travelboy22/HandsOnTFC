package dev.travelboy.handson_tfc.station;

import java.util.function.IntConsumer;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

import com.pockyl.diegesis.api.state.SlotStorage;
import net.dries007.tfc.common.container.ISlotCallback;

/**
 * A window on some slots of a TFC block's own item handler, so the station works on TFC's inventory and nothing else. What goes in
 * is checked by the handler and by the block entity's own slot rules ({@link ISlotCallback}, where TFC keeps rules such as the
 * blast furnace's tuyere or the crucible's limits); an output window takes nothing at all.
 */
public final class HandlerSlots implements SlotStorage {
    private final IItemHandlerModifiable handler;
    private final ISlotCallback rules;
    private final int start;
    private final int count;
    private final IntConsumer changed;
    private final boolean takeOnly;

    public HandlerSlots(IItemHandlerModifiable handler, int start, int count, IntConsumer changed) {
        this(handler, null, start, count, changed, false);
    }

    public HandlerSlots(IItemHandlerModifiable handler, ISlotCallback rules, int start, int count, IntConsumer changed, boolean takeOnly) {
        this.handler = handler;
        this.rules = rules;
        this.start = start;
        this.count = count;
        this.changed = changed;
        this.takeOnly = takeOnly;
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
        return !takeOnly && handler.isItemValid(start + index, stack) && (rules == null || rules.isItemValid(start + index, stack));
    }

    @Override
    public int limit(int index, ItemStack stack) {
        int limit = Math.min(handler.getSlotLimit(start + index), stack.getMaxStackSize());
        return rules == null ? limit : Math.min(limit, rules.getSlotStackLimit(start + index));
    }
}
