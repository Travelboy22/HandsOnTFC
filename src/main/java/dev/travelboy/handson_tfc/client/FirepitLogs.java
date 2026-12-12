package dev.travelboy.handson_tfc.client;

import java.util.List;
import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.neoforge.client.event.ModelEvent;

import net.dries007.tfc.common.blockentities.AbstractFirepitBlockEntity;

import dev.travelboy.handson_tfc.HandsOnTFC;

/**
 * The firepit's waiting fuel: TFC's fuel slots 1 to 3 (the logs not yet burning) are drawn leaning on the stones outside the
 * pit, on its west side (the player's left in the firepit's view), the newest (the fuel place) nearest the player; only slot 0, the burning log, lies in the fire.
 */
public final class FirepitLogs {
    private static final List<String> STAGES = List.of("cold", "dried", "fresh", "red", "white");

    private FirepitLogs() {
    }

    private static ModelResourceLocation id(int slot, String stage) {
        return ModelResourceLocation.standalone(HandsOnTFC.id("block/firepit_lean/" + slot + "_" + stage));
    }

    static void register(ModelEvent.RegisterAdditional event) {
        for (int slot = 1; slot <= 3; slot++) {
            for (String stage : STAGES) {
                event.register(id(slot, stage));
            }
        }
    }

    /** The leaning log for this waiting fuel slot at its burn stage. */
    public static BakedModel leaning(int slot, AbstractFirepitBlockEntity.BurnStage stage) {
        return Minecraft.getInstance().getModelManager().getModel(id(slot, stage.name().toLowerCase(Locale.ROOT)));
    }
}
