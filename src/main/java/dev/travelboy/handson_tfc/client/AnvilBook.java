package dev.travelboy.handson_tfc.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.BookPage;
import com.pockyl.diegesis.api.client.book.BookSource;
import com.pockyl.diegesis.api.state.SlotRef;
import net.dries007.tfc.common.blockentities.AnvilBlockEntity;
import net.dries007.tfc.common.component.forge.ForgingCapability;
import net.dries007.tfc.common.recipes.AnvilRecipe;

import dev.travelboy.handson_tfc.station.AnvilStation;

/**
 * The plan book beside the anvil: TFC's anvil recipes for the piece on the face at this anvil's tier, what TFC's plan screen
 * offers. A click on a plan picks it.
 */
final class AnvilBook implements BookSource {
    private ItemStack lastPiece = ItemStack.EMPTY;
    private List<BookPage> pages = List.of();

    @Override
    public List<BookPage> pages(StationView view) {
        ItemStack piece = view.state().getItem(SlotRef.of(AnvilStation.MAIN, 0));
        if (!ItemStack.isSameItemSameComponents(piece, lastPiece)) {
            lastPiece = piece.copy();
            int tier = view.level().getBlockEntity(view.pos()) instanceof AnvilBlockEntity anvil ? anvil.getTier() : 0;
            List<BookPage> list = new ArrayList<>();
            if (!piece.isEmpty()) {
                for (RecipeHolder<AnvilRecipe> holder : AnvilRecipe.getAll(view.level(), piece, tier)) {
                    list.add(new BookPage(holder.id(), holder.value().getResultItem(view.level().registryAccess()),
                            List.of(holder.value().getInput())));
                }
            }
            pages = List.copyOf(list);
        }
        return pages;
    }

    /** The piece already on the anvil counts as at hand, so its plans are not shown greyed out when the inventory holds no other. */
    @Override
    public List<ItemStack> inStation(StationView view) {
        ItemStack piece = view.state().getItem(SlotRef.of(AnvilStation.MAIN, 0));
        return piece.isEmpty() ? List.of() : List.of(piece);
    }

    @Override
    public void picked(StationView view, BookPage page, boolean shift) {
        CompoundTag data = new CompoundTag();
        data.putString(AnvilStation.RECIPE, page.key().toString());
        view.sendAction(AnvilStation.ACTION_PLAN, data);
    }

    @Override
    public Object current(StationView view) {
        ItemStack piece = view.state().getItem(SlotRef.of(AnvilStation.MAIN, 0));
        if (piece.isEmpty()) {
            return null;
        }
        AnvilRecipe recipe = ForgingCapability.get(piece).getRecipe();
        return recipe == null ? null : AnvilRecipe.getId(recipe);
    }

    @Override
    public boolean openByDefault() {
        return true;
    }

    @Override
    public String memory() {
        return "handson_tfc_anvil";
    }
}
