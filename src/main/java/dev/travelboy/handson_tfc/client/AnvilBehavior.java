package dev.travelboy.handson_tfc.client;

import java.util.List;
import java.util.Locale;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.event.SceneEvent;
import com.pockyl.diegesis.api.state.SlotRef;
import com.pockyl.diegesis.api.state.StationState;
import net.dries007.tfc.common.component.forge.ForgeRule;
import net.dries007.tfc.common.component.forge.ForgeStep;
import net.dries007.tfc.common.component.forge.Forging;
import net.dries007.tfc.common.component.forge.ForgingCapability;
import net.dries007.tfc.common.recipes.AnvilRecipe;

import dev.travelboy.handson_tfc.station.AnvilStation;

/**
 * The hand at the anvil. Each of TFC's eight techniques is a button in front of the anvil (a node named after the step, drawn with
 * TFC's own button and icon); a click brings the hammer down on the piece and asks the server for that blow. The wooden scale
 * between the buttons and the anvil (along z, work 0 on the left) shows TFC's work bar: the iron peg is where the piece is, the
 * copper peg the plan's target, and the three marks the plan's rules, green once they are met.
 */
final class AnvilBehavior implements StationBehavior {
    /** The scale's length in scene pixels and its left end, for TFC's work from 0 to {@link ForgeStep#LIMIT}. */
    private static final float SCALE_FROM = 1.0F;
    private static final float SCALE_LENGTH = 14.0F;
    /** The pegs stand on the board: scene pixels above the scale's root. */
    private static final float PEG_HEIGHT = 1.8F;
    private static final String WORK_PEG = "work_peg";
    private static final String TARGET_PEG = "target_peg";
    private static final String HAMMER_HEAD = "hammer_blow";
    private static final String RULE = "rule_";
    private static final String WELD = "weld";
    private static final int GREEN = 0xFF5FBF4F;
    private static final int RED = 0xFFBF4F3F;
    private static final int GREY = 0xFF8F8F8F;

    private float blowTime = -1.0F;

    AnvilBehavior(StationView view) {
    }

    @Override
    public void onEvent(StationView view, SceneEvent event) {
        if (!(event instanceof SceneEvent.Click click) || click.button() != 0) {
            return;
        }
        String node = click.node();
        if (WELD.equals(node)) {
            view.sendAction(AnvilStation.ACTION_WELD, new CompoundTag());
            blow(view, node);
            return;
        }
        for (ForgeStep step : ForgeStep.VALUES) {
            String name = step.name().toLowerCase(Locale.ROOT);
            if (name.equals(node)) {
                CompoundTag data = new CompoundTag();
                data.putString(AnvilStation.STEP, name);
                view.sendAction(AnvilStation.ACTION_STRIKE, data);
                blow(view, AnvilStation.MAIN);
                return;
            }
        }
    }

    /** The hammer comes down on the piece (or the weld) and lifts again. */
    private void blow(StationView view, String target) {
        view.playGesture("hammer");
        view.node(target).ifPresent(zone -> view.node(HAMMER_HEAD).ifPresent(hammer -> {
            var at = zone.scenePosition();
            hammer.setVisible(true);
            hammer.moveTo(at.x(), at.y() + 6.0F, at.z(), 0.0F);
            hammer.moveTo(at.x(), at.y() + 0.5F, at.z(), 0.08F);
        }));
        blowTime = view.age();
    }

    @Override
    public void frame(StationView view, float deltaSeconds) {
        if (blowTime >= 0.0F && view.age() - blowTime > 0.25F) {
            view.node(HAMMER_HEAD).ifPresent(hammer -> hammer.setVisible(false));
            blowTime = -1.0F;
        }
    }

    @Override
    public void onSceneReady(StationView view) {
        refresh(view);
    }

    @Override
    public void onStateChanged(StationView view, StationState.Changes changes) {
        refresh(view);
    }

    /** Moves the pegs and colours the rule marks from the forging data TFC keeps on the piece itself. */
    private void refresh(StationView view) {
        ItemStack piece = view.state().getItem(SlotRef.of(AnvilStation.MAIN, 0));
        ItemStack second = view.state().getItem(SlotRef.of(AnvilStation.SECOND, 0));
        view.node(WELD).ifPresent(node -> node.setEnabled(!second.isEmpty()));
        Forging forging = piece.isEmpty() ? null : ForgingCapability.get(piece);
        AnvilRecipe recipe = forging == null ? null : forging.getRecipe();
        view.node(WORK_PEG).ifPresent(peg -> {
            peg.setVisible(forging != null);
            if (forging != null) {
                peg.moveTo(0.0F, PEG_HEIGHT, along(forging.work()), 0.15F);
            }
        });
        view.node(TARGET_PEG).ifPresent(peg -> {
            peg.setVisible(recipe != null);
            if (forging != null && recipe != null) {
                peg.moveTo(0.0F, PEG_HEIGHT, along(forging.target()), 0.0F);
            }
        });
        List<ForgeRule> rules = recipe == null ? List.of() : recipe.getRules();
        for (int i = 0; i < 3; i++) {
            final int index = i;
            view.node(RULE + i).ifPresent(mark -> {
                if (index < rules.size()) {
                    ForgeRule rule = rules.get(index);
                    mark.setVisible(true);
                    mark.setTint(forging.matches(rule) ? GREEN : forging.lastSteps().isEmpty() ? GREY : RED);
                    mark.setTooltip(rule.getDescriptionId());
                } else {
                    mark.setVisible(false);
                }
            });
        }
        view.node(AnvilStation.MAIN).ifPresent(node -> node.setTooltip(recipe == null
                ? Component.translatable("handson_tfc.anvil.no_plan")
                : Component.translatable("handson_tfc.anvil.plan", recipe.getResultItem(view.level().registryAccess()).getHoverName())));
    }

    private static float along(int work) {
        return SCALE_FROM + SCALE_LENGTH * Math.clamp(work, 0, ForgeStep.LIMIT) / ForgeStep.LIMIT;
    }

    static ResourceLocation recipeId(AnvilRecipe recipe) {
        return AnvilRecipe.getId(recipe);
    }
}
