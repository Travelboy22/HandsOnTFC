package dev.travelboy.handson_tfc.station;

import java.lang.reflect.Field;

import net.minecraftforge.items.IItemHandlerModifiable;

import net.dries007.tfc.common.blockentities.InventoryBlockEntity;

/**
 * A TFC block entity's own inventory (TFC 4's getInventory()). TFC 3 keeps the field to itself; it is read by reflection (TFC
 * is not obfuscated, so the name holds).
 */
public final class Inv {
    private static final Field INVENTORY;

    static {
        try {
            INVENTORY = InventoryBlockEntity.class.getDeclaredField("inventory");
            INVENTORY.setAccessible(true);
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException("TFC's InventoryBlockEntity has no inventory field", e);
        }
    }

    private Inv() {
    }

    public static IItemHandlerModifiable of(InventoryBlockEntity<?> be) {
        try {
            return (IItemHandlerModifiable) INVENTORY.get(be);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
