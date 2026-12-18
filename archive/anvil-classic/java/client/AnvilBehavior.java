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
import net.dries007.tfc.common.blockentities.AnvilBlockEntity;
import net.dries007.tfc.common.component.forge.ForgeRule;
import net.dries007.tfc.common.component.forge.ForgeStep;
import net.dries007.tfc.common.component.forge.Forging;
import net.dries007.tfc.common.component.forge.ForgingCapability;
import net.dries007.tfc.common.recipes.AnvilRecipe;

import dev.travelboy.handson_tfc.station.AnvilStation;

/**
 * The hand at the anvil. Each of TFC's eight techniques is a button in front of the anvil (a node named after the step, drawn with
 * TFC's own button and icon by {@link TfcButtonPainter}); a click brings the hammer down on the piece and asks the server for that blow. Floating between the
 * buttons and the anvil is TFC's own work bar ({@link WorkBarPainter}), and over it the plan's rules as TFC draws them ({@link RulePainter}).
 */
final class AnvilBehavior implements StationBehavior {
    /** TFC's work bar card: one pixel of TFC's screen in scene pixels (its 168 pixel strip 24 scene pixels wide). */
    private static final float SCREEN_PIXEL = 24.0F / 168.0F;
    private static final String WORK_CARD = "work_card";
    private static final String HAMMER_HEAD = "hammer_blow";
    private static final String RULE = "rule_";
    private static final String WELD = "weld";
    private final RulePainter[] rulePainters = new RulePainter[3];

    private float blowTime = -1.0F;
    private final WorkBarPainter bar = new WorkBarPainter(SCREEN_PIXEL);
    private final WeldButtonPainter weld = new WeldButtonPainter();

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
            blow(view, AnvilStation.SECOND);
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
    public void tick(StationView view) {
        weld.show(view.level().getBlockEntity(view.pos()) instanceof AnvilBlockEntity anvil && anvil.canWeldNow());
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
        view.node(WORK_CARD).ifPresent(card -> card.setPainter(bar));
        view.node(WELD).ifPresent(button -> button.setPainter(weld));
        for (ForgeStep step : ForgeStep.VALUES) {
            view.node(step.name().toLowerCase(Locale.ROOT)).ifPresent(button ->
                    button.setPainter(new TfcButtonPainter(step.buttonX(), step.buttonY(), step.iconX(), step.iconY())));
        }
        // Where each item goes: TFC's faint slot pictures, from its screen (the slots at 22,76 22,20 138,76 and 22,38).
        hint(view, AnvilStation.MAIN, 22, 76);
        hint(view, AnvilStation.SECOND, 22, 20);
        hint(view, "hammer", 138, 76);
        hint(view, "flux", 22, 38);
        for (int i = 0; i < 3; i++) {
            rulePainters[i] = new RulePainter();
            final RulePainter painter = rulePainters[i];
            view.node(RULE + i).ifPresent(button -> button.setPainter(painter));
        }
        refresh(view);
    }

    @Override
    public void onStateChanged(StationView view, StationState.Changes changes) {
        refresh(view);
    }

    private static void hint(StationView view, String slot, int u, int v) {
        view.node(slot + "_hint").ifPresent(node -> node.setPainter(new SlotHintPainter(u, v)));
    }

    /** Moves the pegs and colours the rule marks from the forging data TFC keeps on the piece itself. */
    private void refresh(StationView view) {
        ItemStack piece = view.state().getItem(SlotRef.of(AnvilStation.MAIN, 0));
        ItemStack second = view.state().getItem(SlotRef.of(AnvilStation.SECOND, 0));
        // A slot's picture shows only while the slot is empty.
        for (String slot : new String[] {AnvilStation.MAIN, AnvilStation.SECOND, "hammer", "flux"}) {
            boolean empty = view.state().getItem(SlotRef.of(slot, 0)).isEmpty();
            view.node(slot + "_hint").ifPresent(node -> node.setVisible(empty));
        }
        Forging forging = piece.isEmpty() ? null : ForgingCapability.get(piece);
        AnvilRecipe recipe = forging == null ? null : forging.getRecipe();
        bar.show(forging != null && recipe != null, forging == null ? 0 : forging.work(), forging == null ? 0 : forging.target());
        List<ForgeRule> rules = recipe == null ? List.of() : recipe.getRules();
        for (int i = 0; i < 3; i++) {
            final int index = i;
            view.node(RULE + i).ifPresent(button -> {
                if (index < rules.size()) {
                    ForgeRule rule = rules.get(index);
                    boolean met = forging.matches(rule);
                    rulePainters[index].show(rule, met);
                    button.setVisible(true);
                    button.setTooltip(rule.getDescriptionId());
                } else {
                    button.setVisible(false);
                }
            });
        }
        view.node(AnvilStation.MAIN).ifPresent(node -> node.setTooltip(piece.isEmpty()
                ? Component.translatable("handson_tfc.anvil.place_main")
                : recipe == null
                ? Component.translatable("handson_tfc.anvil.no_plan")
                : Component.translatable("handson_tfc.anvil.plan", recipe.getResultItem(view.level().registryAccess()).getHoverName())));
    }

    static ResourceLocation recipeId(AnvilRecipe recipe) {
        return AnvilRecipe.getId(recipe);
    }
}
