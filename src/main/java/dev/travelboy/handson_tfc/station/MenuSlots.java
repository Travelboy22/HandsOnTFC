package dev.travelboy.handson_tfc.station;

import java.util.function.Supplier;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import com.pockyl.diegesis.api.state.SlotStorage;

/**
 * Some slots of a TFC menu that exists only while a player works at the station (TFC's sewing, scribing and salad containers are
 * made for a player). The library wants a group's storage from the station's start, before any player is known: until the menu is
 * made (and always on a client, where TFC's container is never made), this shows empty slots and lets the click through: the
 * server, which holds the menu, makes the real check. Once the menu is made, every read and write goes to its own slots, checked by
 * their own rules, and {@code changed} runs after each write.
 */
final class MenuSlots implements SlotStorage {
    private final Supplier<? extends AbstractContainerMenu> menu;
    private final int start;
    private final int count;
    private final Runnable changed;
    /** On a client the menu never exists: clicks go through to the server. On the server, no menu takes nothing. */
    private final boolean client;

    MenuSlots(boolean client, Supplier<? extends AbstractContainerMenu> menu, int start, int count, Runnable changed) {
        this.client = client;
        this.menu = menu;
        this.start = start;
        this.count = count;
        this.changed = changed;
    }

    private Slot slot(int index) {
        AbstractContainerMenu now = menu.get();
        return now == null ? null : now.getSlot(start + index);
    }

    @Override
    public int size() {
        return count;
    }

    @Override
    public ItemStack get(int index) {
        Slot slot = slot(index);
        return slot == null ? ItemStack.EMPTY : slot.getItem();
    }

    @Override
    public void set(int index, ItemStack stack) {
        Slot slot = slot(index);
        if (slot != null) {
            slot.set(stack);
            slot.setChanged();
            changed.run();
        }
    }

    @Override
    public boolean mayPlace(int index, ItemStack stack) {
        Slot slot = slot(index);
        return slot == null ? client : slot.mayPlace(stack);
    }

    @Override
    public int limit(int index, ItemStack stack) {
        Slot slot = slot(index);
        return slot == null ? (client ? stack.getMaxStackSize() : 0) : slot.getMaxStackSize(stack);
    }
}
