package dev.travelboy.handson_tfc.station;

import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import com.pockyl.diegesis.api.state.SlotRef;
import com.pockyl.diegesis.api.station.StationContext;
import com.pockyl.diegesis.api.station.StationLogic;
import net.dries007.tfc.common.blockentities.AnvilBlockEntity;
import net.dries007.tfc.common.capabilities.forge.ForgeStep;
import net.dries007.tfc.common.capabilities.forge.Forging;
import net.dries007.tfc.common.capabilities.forge.ForgingBonus;
import net.dries007.tfc.common.capabilities.forge.ForgingCapability;
import net.dries007.tfc.common.recipes.AnvilRecipe;

/**
 * The server's side of the hammer anvil. TFC's own anvil inventory is bound to the station's slots. For every blow the player
 * strikes, {@link ForgePlanner} works out the next of TFC's forging steps toward the plan (meeting its rules), and TFC's own
 * {@code work} applies it with its heat check, hammer wear and finishing. The blows' scores are averaged; when TFC finishes the
 * piece, that average replaces TFC's step-count forging bonus. With two pieces and flux on the anvil, two blows weld them.
 */
final class AnvilLogic implements StationLogic {
    /** Blows needed to weld. */
    private static final int WELD_BLOWS = 2;
    /** The places on the piece a blow may be asked for, taken in turn (see the client's spots). */
    private static final int SPOTS = 7;

    private float scoreSum;
    private int scored;
    private int done;
    private int weldBlows;
    /** What was last shared, to share again only when the piece or the plan changes. */
    private String shared = "";

    AnvilLogic(StationContext station) {
        if (station.blockEntity() instanceof AnvilBlockEntity anvil) {
            bind(station, anvil, AnvilStation.MAIN, AnvilBlockEntity.SLOT_INPUT_MAIN);
            bind(station, anvil, AnvilStation.SECOND, AnvilBlockEntity.SLOT_INPUT_SECOND);
            bind(station, anvil, AnvilStation.HAMMER, AnvilBlockEntity.SLOT_HAMMER);
            bind(station, anvil, AnvilStation.FLUX, AnvilBlockEntity.SLOT_CATALYST);
        }
    }

    private static void bind(StationContext station, AnvilBlockEntity anvil, String group, int slot) {
        station.state().bindSlots(group, new HandlerSlots(dev.travelboy.handson_tfc.station.Inv.of(anvil), anvil, slot, 1, changed -> updated(anvil, changed), false));
    }

    /**
     * After a slot changes, TFC picks a plan by itself for an unworked piece (the anvil's last plan, or the only one). Here the
     * player picks: a plan TFC chose on its own, or one an unworked piece brought with it, is taken off again. A plan the player
     * picked stays while the other slots change, and once the piece is struck it is kept.
     */
    static void updated(AnvilBlockEntity anvil, int slot) {
        ItemStack before = dev.travelboy.handson_tfc.station.Inv.of(anvil).getStackInSlot(AnvilBlockEntity.SLOT_INPUT_MAIN);
        boolean picked = slot != AnvilBlockEntity.SLOT_INPUT_MAIN && !before.isEmpty() && TfcForging.recipe(ForgingCapability.get(before), anvil.getLevel()) != null;
        anvil.setAndUpdateSlots(slot);
        if (!picked) {
            ForgingCapability.clearRecipeIfNotWorked(dev.travelboy.handson_tfc.station.Inv.of(anvil).getStackInSlot(AnvilBlockEntity.SLOT_INPUT_MAIN));
            anvil.markForSync();
        }
    }

    @Override
    public void onOpen(StationContext station, Player player) {
        share(station, true);
    }

    @Override
    public void onSlotChanged(StationContext station, SlotRef slot) {
        if (AnvilStation.MAIN.equals(slot.group())) {
            weldBlows = 0;
        }
        share(station, false);
    }

    @Override
    public void tick(StationContext station) {
        if (!station.isClientSide() && station.level().getGameTime() % 10 == 0) {
            share(station, false);
        }
    }

    @Override
    public void onCustomAction(StationContext station, Player player, String action, CompoundTag data) {
        if (!(station.blockEntity() instanceof AnvilBlockEntity anvil) || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        switch (action) {
            case AnvilStation.ACTION_PLAN -> {
                ResourceLocation id = ResourceLocation.tryParse(data.getString(AnvilStation.RECIPE));
                AnvilRecipe recipe = id == null ? null : TfcForging.anvilRecipe(station.level(), id);
                if (recipe != null) {
                    anvil.chooseRecipe(recipe);
                    resetScores();
                }
                share(station, true);
            }
            case AnvilStation.ACTION_BLOW -> blow(station, anvil, serverPlayer, Mth.clamp(data.getFloat(AnvilStation.SCORE), 0.0F, 1.0F));
            default -> {
            }
        }
    }

    private void blow(StationContext station, AnvilBlockEntity anvil, ServerPlayer player, float score) {
        if (TfcForging.canWeldNow(anvil)) {
            weldBlows++;
            station.effect(AnvilStation.EFFECT_BLOW, String.valueOf(Math.round(score * 100)));
            if (weldBlows >= WELD_BLOWS) {
                weldBlows = 0;
                anvil.weld(player);
                resetScores();
            }
            share(station, true);
            return;
        }
        ItemStack piece = dev.travelboy.handson_tfc.station.Inv.of(anvil).getStackInSlot(AnvilBlockEntity.SLOT_INPUT_MAIN);
        Forging forging = piece.isEmpty() ? null : ForgingCapability.get(piece);
        AnvilRecipe recipe = TfcForging.recipe(forging, station.level());
        if (recipe == null) {
            return;
        }
        List<ForgeStep> steps = ForgePlanner.plan(TfcForging.work(forging), TfcForging.target(forging), java.util.List.of(recipe.getRules()), TfcForging.lastSteps(forging));
        if (steps == null || steps.isEmpty()) {
            return;
        }
        int workedBefore = TfcForging.totalWorked(forging);
        ItemStack result = recipe.getResultItem(station.level().registryAccess());
        AnvilStation.setHammering(true);
        try {
            anvil.work(player, steps.get(0));
        } finally {
            AnvilStation.setHammering(false);
        }
        ItemStack after = dev.travelboy.handson_tfc.station.Inv.of(anvil).getStackInSlot(AnvilBlockEntity.SLOT_INPUT_MAIN);
        Forging afterForging = after.isEmpty() ? null : ForgingCapability.get(after);
        boolean finished = !after.isEmpty() && after.getItem() == result.getItem() && (afterForging == null || TfcForging.recipe(afterForging, station.level()) == null);
        boolean landed = finished || (afterForging != null && TfcForging.totalWorked(afterForging) != workedBefore);
        if (!landed) {
            // TFC refused the blow (too cold, no hammer, the anvil too low): it said why; nothing counts.
            share(station, true);
            return;
        }
        scoreSum += score;
        scored++;
        done++;
        station.effect(AnvilStation.EFFECT_BLOW, String.valueOf(Math.round(score * 100)));
        if (finished) {
            if (recipe.shouldApplyForgingBonus()) {
                // TFC set its own bonus (from the step count, always perfect here); the hammering decides it instead. TFC's set
                // leaves a stack alone for NONE, so a poorly hammered piece has the bonus taken off.
                ForgingBonus bonus = bonusFor(scoreSum / scored);
                ForgingBonus.set(after, bonus);
                // TFC's own grant waited (AnvilPerfectMixin): it is earned by the hammering.
                if (bonus == ForgingBonus.PERFECTLY_FORGED) {
                    AnvilStation.grantPerfect(player);
                }
                anvil.setAndUpdateSlots(AnvilBlockEntity.SLOT_INPUT_MAIN);
            }
            resetScores();
        }
        share(station, true);
    }

    /** How well the piece was hammered, as TFC's forging bonus. */
    static ForgingBonus bonusFor(float average) {
        return average >= 0.9F ? ForgingBonus.PERFECTLY_FORGED
                : average >= 0.75F ? ForgingBonus.EXPERTLY_FORGED
                : average >= 0.55F ? ForgingBonus.WELL_FORGED
                : average >= 0.35F ? ForgingBonus.MODESTLY_FORGED
                : ForgingBonus.NONE;
    }

    private void resetScores() {
        scoreSum = 0.0F;
        scored = 0;
        done = 0;
    }

    /** Tells the clients what to strike next: weld, forge (with the blow's strength and place), or nothing. */
    private void share(StationContext station, boolean force) {
        if (station.isClientSide() || !(station.blockEntity() instanceof AnvilBlockEntity anvil)) {
            return;
        }
        String mode = "";
        int strength = 0;
        int left = 0;
        if (TfcForging.canWeldNow(anvil)) {
            mode = AnvilStation.MODE_WELD;
            strength = weldBlows == 0 ? 2 : 3;
            left = WELD_BLOWS - weldBlows;
        } else {
            ItemStack piece = dev.travelboy.handson_tfc.station.Inv.of(anvil).getStackInSlot(AnvilBlockEntity.SLOT_INPUT_MAIN);
            Forging forging = piece.isEmpty() ? null : ForgingCapability.get(piece);
            AnvilRecipe recipe = TfcForging.recipe(forging, station.level());
            if (recipe != null) {
                List<ForgeStep> steps = ForgePlanner.plan(TfcForging.work(forging), TfcForging.target(forging), java.util.List.of(recipe.getRules()), TfcForging.lastSteps(forging));
                if (steps != null && !steps.isEmpty()) {
                    mode = AnvilStation.MODE_FORGE;
                    strength = ForgePlanner.strengthOf(steps.get(0));
                    left = steps.size();
                }
            }
        }
        int spot = mode.isEmpty() ? 0 : Math.floorMod(done * 3 + weldBlows * 5 + left, SPOTS);
        String key = mode + ":" + strength + ":" + spot + ":" + done + ":" + left;
        if (!force && key.equals(shared)) {
            return;
        }
        shared = key;
        // A copy: the state only sends data that differs from what it holds.
        CompoundTag data = station.state().data().copy();
        data.putString(AnvilStation.MODE, mode);
        data.putInt(AnvilStation.STRENGTH, strength);
        data.putInt(AnvilStation.SPOT, spot);
        data.putInt(AnvilStation.DONE, done);
        data.putInt(AnvilStation.LEFT, left);
        station.state().setData(data);
    }
}
