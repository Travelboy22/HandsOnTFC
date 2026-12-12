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
import com.pockyl.diegesis.api.scene.Visual;
import com.pockyl.diegesis.api.state.SlotRef;
import com.pockyl.diegesis.api.state.StationState;
import net.dries007.tfc.common.component.forge.ForgeRule;
import net.dries007.tfc.common.component.forge.ForgeStep;
import net.dries007.tfc.common.component.forge.Forging;
import net.dries007.tfc.common.component.forge.ForgingCapability;
import net.dries007.tfc.common.recipes.AnvilRecipe;

import dev.travelboy.handson_tfc.HandsOnTFC;
import dev.travelboy.handson_tfc.station.AnvilStation;

/**
 * The hand at the anvil. Each of TFC's eight techniques is a button in front of the anvil (a node named after the step, drawn with
 * TFC's own button and icon); a click brings the hammer down on the piece and asks the server for that blow. Floating between the
 * buttons and the anvil is TFC's own work bar ({@link WorkBarPainter}), and under it the plan's rules show TFC's icon for each
 * on a green button once met, red until then.
 */
final class AnvilBehavior implements StationBehavior {
    /** TFC's work bar card: one pixel of TFC's screen in scene pixels (its 168 pixel strip 24 scene pixels wide). */
    private static final float SCREEN_PIXEL = 24.0F / 168.0F;
    private static final String WORK_CARD = "work_card";
    private static final ResourceLocation TILE = HandsOnTFC.id("anvil_tile");
    private static final ResourceLocation MET = HandsOnTFC.id("anvil/button_punch");
    private static final ResourceLocation NOT_MET = HandsOnTFC.id("anvil/button_hit_light");
    /** TFC's step icons by their x on its sheet (row 240), for the rules' icons. */
    private static final String[] ICON_AT = {"punch", "bend", "upset", "shrink", "hit_light", "hit_medium", "hit_hard", "draw"};
    private static final String HAMMER_HEAD = "hammer_blow";
    private static final String RULE = "rule_";
    private static final String WELD = "weld";
    private static final int GREY = 0xFFA0A0A0;
    private static final int WHITE = 0xFFFFFFFF;

    private float blowTime = -1.0F;
    private final WorkBarPainter bar = new WorkBarPainter(SCREEN_PIXEL);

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
        view.node(WORK_CARD).ifPresent(card -> card.setPainter(bar));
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
        bar.show(forging != null && recipe != null, forging == null ? 0 : forging.work(), forging == null ? 0 : forging.target());
        List<ForgeRule> rules = recipe == null ? List.of() : recipe.getRules();
        for (int i = 0; i < 3; i++) {
            final int index = i;
            view.node(RULE + i).ifPresent(button -> {
                if (index < rules.size()) {
                    ForgeRule rule = rules.get(index);
                    boolean met = forging.matches(rule);
                    button.setVisible(true);
                    button.setVisual(Visual.ofMesh(TILE, met ? MET : NOT_MET).withTint(met || !forging.lastSteps().isEmpty() ? WHITE : GREY));
                    button.setTooltip(rule.getDescriptionId());
                    view.node(RULE + index + "_icon").ifPresent(icon -> {
                        icon.setVisible(true);
                        icon.setVisual(Visual.ofMesh(TILE, HandsOnTFC.id("anvil/icon_" + iconOf(rule))));
                    });
                } else {
                    button.setVisible(false);
                    view.node(RULE + index + "_icon").ifPresent(icon -> icon.setVisible(false));
                }
            });
        }
        view.node(AnvilStation.MAIN).ifPresent(node -> node.setTooltip(recipe == null
                ? Component.translatable("handson_tfc.anvil.no_plan")
                : Component.translatable("handson_tfc.anvil.plan", recipe.getResultItem(view.level().registryAccess()).getHoverName())));
    }

    /** The step whose icon TFC shows for a rule (its icon's place on TFC's sheet). */
    private static String iconOf(ForgeRule rule) {
        int at = rule.iconX() / 16;
        return rule.iconY() == 240 && at >= 0 && at < ICON_AT.length ? ICON_AT[at] : rule.getSerializedName().split("_")[0].replace("hit", "hit_light");
    }

    static ResourceLocation recipeId(AnvilRecipe recipe) {
        return AnvilRecipe.getId(recipe);
    }
}
