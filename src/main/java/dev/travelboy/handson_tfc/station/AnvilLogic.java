package dev.travelboy.handson_tfc.station;

import java.util.Locale;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import com.pockyl.diegesis.api.station.StationContext;
import com.pockyl.diegesis.api.station.StationLogic;
import net.dries007.tfc.common.blockentities.AnvilBlockEntity;
import net.dries007.tfc.common.component.forge.ForgeStep;

/** The server's side of the anvil: TFC's own anvil inventory, and TFC's own work, weld and plan for every blow. */
final class AnvilLogic implements StationLogic {
    AnvilLogic(StationContext station) {
        if (station.blockEntity() instanceof AnvilBlockEntity anvil) {
            bind(station, anvil, AnvilStation.MAIN, AnvilBlockEntity.SLOT_INPUT_MAIN);
            bind(station, anvil, AnvilStation.SECOND, AnvilBlockEntity.SLOT_INPUT_SECOND);
            bind(station, anvil, AnvilStation.HAMMER, AnvilBlockEntity.SLOT_HAMMER);
            bind(station, anvil, AnvilStation.FLUX, AnvilBlockEntity.SLOT_CATALYST);
        }
    }

    private static void bind(StationContext station, AnvilBlockEntity anvil, String group, int slot) {
        station.state().bindSlots(group, new HandlerSlots(anvil.getInventory(), anvil, slot, 1, anvil::setAndUpdateSlots, false));
    }

    @Override
    public void onCustomAction(StationContext station, Player player, String action, CompoundTag data) {
        if (!(station.blockEntity() instanceof AnvilBlockEntity anvil) || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        switch (action) {
            case AnvilStation.ACTION_STRIKE -> {
                ForgeStep step = step(data.getString(AnvilStation.STEP));
                if (step != null) {
                    anvil.work(serverPlayer, step);
                    station.effect(AnvilStation.EFFECT_BLOW, data.getString(AnvilStation.STEP));
                }
            }
            case AnvilStation.ACTION_WELD -> {
                anvil.weld(player);
                station.effect(AnvilStation.EFFECT_BLOW, AnvilStation.SECOND);
            }
            case AnvilStation.ACTION_PLAN -> {
                ResourceLocation recipe = ResourceLocation.tryParse(data.getString(AnvilStation.RECIPE));
                if (recipe != null) {
                    anvil.chooseRecipe(recipe);
                }
            }
            default -> {
            }
        }
    }

    private static ForgeStep step(String name) {
        for (ForgeStep step : ForgeStep.VALUES) {
            if (step.name().toLowerCase(Locale.ROOT).equals(name)) {
                return step;
            }
        }
        return null;
    }
}
