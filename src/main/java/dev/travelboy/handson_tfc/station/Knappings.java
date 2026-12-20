package dev.travelboy.handson_tfc.station;

import net.minecraft.world.item.ItemStack;

import net.dries007.tfc.util.KnappingType;

/** TFC 3's knapping types, looked up by the item in hand as TFC 4 does (TFC 3 asks the player). */
public final class Knappings {
    private Knappings() {
    }

    /** The knapping type this item makes, enough of it or not; null for none. */
    public static KnappingType of(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        for (KnappingType type : KnappingType.MANAGER.getValues()) {
            if (type.inputItem().ingredient().test(stack)) {
                return type;
            }
        }
        return null;
    }

    /** Whether there is enough of the item in hand to knap it. */
    public static boolean matches(KnappingType type, ItemStack stack) {
        return type.inputItem().test(stack);
    }
}
