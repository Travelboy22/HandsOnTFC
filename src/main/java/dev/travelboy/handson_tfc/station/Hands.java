package dev.travelboy.handson_tfc.station;

import net.minecraft.world.entity.player.Player;

import net.dries007.tfc.common.TFCTags;

/** Rules for the hand that every block station shares. */
public final class Hands {
    private Hands() {
    }

    /**
     * Whether the hand may open a station at all. A prospector's pick never does: its use on any block belongs to TFC (and to packs
     * that script it, as TerraFormaRoma's column survey does).
     */
    public static boolean mayOpen(Player player) {
        return !player.isSecondaryUseActive() && !player.getMainHandItem().is(TFCTags.Items.TOOLS_PROPICK);
    }
}
