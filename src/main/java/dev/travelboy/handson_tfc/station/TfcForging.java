package dev.travelboy.handson_tfc.station;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.dries007.tfc.common.blockentities.AnvilBlockEntity;
import net.dries007.tfc.common.capabilities.forge.ForgeStep;
import net.dries007.tfc.common.capabilities.forge.ForgeSteps;
import net.dries007.tfc.common.capabilities.forge.Forging;
import net.dries007.tfc.common.capabilities.heat.HeatCapability;
import net.dries007.tfc.common.capabilities.heat.IHeat;
import net.dries007.tfc.common.recipes.AnvilRecipe;
import net.dries007.tfc.common.recipes.TFCRecipeTypes;
import net.dries007.tfc.common.recipes.WeldingRecipe;

/** TFC 3's forging, read the way the stations read TFC 4's: the plan, the work, the last steps, whether it is worked. */
public final class TfcForging {
    private TfcForging() {
    }

    public static AnvilRecipe recipe(Forging forging, Level level) {
        return forging == null ? null : forging.getRecipe(level);
    }

    public static int work(Forging forging) {
        return forging.getWork();
    }

    public static int target(Forging forging) {
        return forging.getWorkTarget();
    }

    /** The last steps struck, oldest first, as TFC 4 lists them. */
    public static List<ForgeStep> lastSteps(Forging forging) {
        ForgeSteps steps = forging.getSteps();
        List<ForgeStep> out = new ArrayList<>(3);
        for (ForgeStep step : new ForgeStep[] {steps.thirdLast(), steps.secondLast(), steps.last()}) {
            if (step != null) {
                out.add(step);
            }
        }
        return out;
    }

    /** How many steps the piece has had. */
    public static int totalWorked(Forging forging) {
        return forging.getSteps().total();
    }

    public static boolean isWorked(Forging forging) {
        return forging.getSteps().any();
    }

    /** TFC's anvil plan by id, from the level's recipes. */
    public static AnvilRecipe anvilRecipe(Level level, ResourceLocation id) {
        return level.getRecipeManager().byKey(id).filter(r -> r instanceof AnvilRecipe).map(r -> (AnvilRecipe) r).orElse(null);
    }

    /**
     * Whether the anvil can weld now (TFC 4's canWeldNow): two pieces and flux on it, both hot enough to weld, and a welding
     * recipe for them at this anvil's tier.
     */
    public static boolean canWeldNow(AnvilBlockEntity anvil) {
        Level level = anvil.getLevel();
        var inventory = Inv.of(anvil);
        ItemStack first = inventory.getStackInSlot(AnvilBlockEntity.SLOT_INPUT_MAIN);
        ItemStack second = inventory.getStackInSlot(AnvilBlockEntity.SLOT_INPUT_SECOND);
        if (level == null || first.isEmpty() || second.isEmpty() || inventory.getStackInSlot(AnvilBlockEntity.SLOT_CATALYST).isEmpty()) {
            return false;
        }
        IHeat a = HeatCapability.get(first);
        IHeat b = HeatCapability.get(second);
        if (a == null || b == null || !a.canWeld() || !b.canWeld()) {
            return false;
        }
        WeldingRecipe.Inventory welding = (WeldingRecipe.Inventory) inventory;
        for (WeldingRecipe recipe : level.getRecipeManager().getAllRecipesFor(TFCRecipeTypes.WELDING.get())) {
            if (recipe.matches(welding, level) && recipe.isCorrectTier(anvil.getTier())) {
                return true;
            }
        }
        return false;
    }
}
