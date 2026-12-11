package dev.travelboy.handson_tfc.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Blocks;

import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.BookPage;
import com.pockyl.diegesis.api.client.book.BookSource;
import com.pockyl.diegesis.api.event.SceneEvent;
import com.pockyl.diegesis.api.scene.Visual;
import com.pockyl.diegesis.api.state.StationState;
import net.dries007.tfc.common.container.SewingTableContainer;
import net.dries007.tfc.common.recipes.SewingRecipe;
import net.dries007.tfc.common.recipes.TFCRecipeTypes;

import dev.travelboy.handson_tfc.station.SewingStation;

/**
 * The table top: 8 by 4 cloth squares and 9 by 5 stitch points at their corners, as in TFC's screen. The material picks
 * (burlap, wool, unpick, needle) are TFC's buttons. A pattern picked in the book shows faintly on the table to sew over.
 */
final class SewingBehavior implements StationBehavior {
    static final String SQUARE = "square_";
    static final String STITCH = "stitch_";
    private static final String[] PICKS = {"pick_burlap", "pick_wool", "pick_remove", "pick_needle"};
    private static final Visual BURLAP = Visual.ofBlock(Blocks.BROWN_WOOL.defaultBlockState());
    private static final Visual WOOL = Visual.ofBlock(Blocks.WHITE_WOOL.defaultBlockState());
    private static final Visual THREAD = Visual.ofBlock(Blocks.WHITE_WOOL.defaultBlockState());

    /** The pattern picked in the book, if any: its squares and stitches show faintly. */
    static SewingRecipe target;

    SewingBehavior(StationView view) {
    }

    @Override
    public void onEvent(StationView view, SceneEvent event) {
        if (!(event instanceof SceneEvent.Click click)) {
            return;
        }
        String node = click.node();
        for (int i = 0; i < PICKS.length; i++) {
            if (PICKS[i].equals(node)) {
                press(view, i, -1, 0);
                return;
            }
        }
        int active = view.state().data().getInt(SewingStation.ACTIVE);
        if (node.startsWith(SQUARE)) {
            int index = Integer.parseInt(node.substring(SQUARE.length()));
            // A right click unpicks, as TFC's remove button does.
            if (click.button() == 1 && active != SewingTableContainer.REMOVE_ID) {
                press(view, SewingTableContainer.REMOVE_ID, -1, 0);
            }
            press(view, SewingTableContainer.PLACED_SLOTS_OFFSET + index, -1, 0);
        } else if (node.startsWith(STITCH)) {
            int index = Integer.parseInt(node.substring(STITCH.length()));
            int[] stitches = view.state().data().getIntArray(SewingStation.STITCHES);
            boolean there = index < stitches.length && stitches[index] == 1;
            if (!there && active != SewingTableContainer.NEEDLE_ID) {
                press(view, SewingTableContainer.NEEDLE_ID, -1, 0);
            }
            press(view, SewingTableContainer.PLACE_STITCH_ID, index, there ? 0 : 1);
            view.playGesture("press");
        }
    }

    private static void press(StationView view, int button, int stitch, int type) {
        CompoundTag data = new CompoundTag();
        data.putInt(SewingStation.BUTTON, button);
        data.putInt(SewingStation.STITCH, stitch);
        data.putInt(SewingStation.STITCH_TYPE, type);
        view.sendAction(SewingStation.ACTION_BUTTON, data);
    }

    @Override
    public void onSceneReady(StationView view) {
        refresh(view);
    }

    @Override
    public void onStateChanged(StationView view, StationState.Changes changes) {
        refresh(view);
    }

    private void refresh(StationView view) {
        CompoundTag data = view.state().data();
        int[] squares = data.getIntArray(SewingStation.SQUARES);
        int[] stitches = data.getIntArray(SewingStation.STITCHES);
        for (int i = 0; i < SewingTableContainer.MAX_SQUARES; i++) {
            int placed = i < squares.length ? squares[i] : -1;
            int wanted = target == null ? -1 : target.getSquare(i);
            final int index = i;
            view.node(SQUARE + i).ifPresent(node -> {
                if (placed >= 0) {
                    node.setVisual(placed == SewingTableContainer.BURLAP_ID ? BURLAP : WOOL);
                    node.setTint(0xFFFFFFFF);
                } else if (wanted >= 0) {
                    node.setVisual(wanted == SewingTableContainer.BURLAP_ID ? BURLAP : WOOL);
                    node.setTint(0x55FFFFFF);
                } else {
                    node.setVisual(WOOL);
                    node.setTint(0x10FFFFFF);
                }
            });
        }
        for (int i = 0; i < SewingTableContainer.MAX_STITCHES; i++) {
            boolean placed = i < stitches.length && stitches[i] == 1;
            boolean wanted = target != null && target.getStitch(i);
            view.node(STITCH + i).ifPresent(node -> {
                node.setVisual(THREAD);
                node.setTint(placed ? 0xFFFFFFFF : wanted ? 0x66FFFFFF : 0x18FFFFFF);
            });
        }
        int active = data.getInt(SewingStation.ACTIVE);
        for (int i = 0; i < PICKS.length; i++) {
            final boolean on = i == active;
            view.node(PICKS[i]).ifPresent(node -> node.setOutlined(on));
        }
    }

    /** TFC's sewing recipes: picking one lays its pattern faintly on the table. */
    static final class Book implements BookSource {
        private List<BookPage> pages;

        @Override
        public List<BookPage> pages(StationView view) {
            if (pages == null) {
                List<BookPage> list = new ArrayList<>();
                for (RecipeHolder<SewingRecipe> holder : view.level().getRecipeManager().getAllRecipesFor(TFCRecipeTypes.SEWING.get())) {
                    list.add(new BookPage(holder.id(), holder.value().getResultItem(view.level().registryAccess()), List.of()));
                }
                pages = List.copyOf(list);
            }
            return pages;
        }

        @Override
        public void picked(StationView view, BookPage page, boolean shift) {
            view.level().getRecipeManager().byKey((net.minecraft.resources.ResourceLocation) page.key())
                    .filter(holder -> holder.value() instanceof SewingRecipe)
                    .ifPresent(holder -> target = (SewingRecipe) holder.value());
        }

        @Override
        public String memory() {
            return "handson_tfc_sewing";
        }
    }
}
