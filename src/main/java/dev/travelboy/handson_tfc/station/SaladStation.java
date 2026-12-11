package dev.travelboy.handson_tfc.station;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.state.SlotRef;
import com.pockyl.diegesis.api.state.SlotRules;
import com.pockyl.diegesis.api.state.SlotStorage;
import com.pockyl.diegesis.api.state.StationSchema;
import com.pockyl.diegesis.api.station.StationContext;
import com.pockyl.diegesis.api.station.StationLogic;
import com.pockyl.diegesis.api.station.StationType;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.container.SaladContainer;

import dev.travelboy.handson_tfc.HandsOnConfig;
import dev.travelboy.handson_tfc.HandsOnTFC;

/**
 * A salad, made in the bowl in your hand: drop up to five foods into it and take the salad. TFC's own salad container works it out
 * (its nutrition, water and the rule that rotten food spoils it); the bowls it uses come from the hand. Sneaking keeps TFC's screen.
 */
public final class SaladStation {
    public static final ResourceLocation ID = HandsOnTFC.id("salad");
    public static final String INPUT = "input";
    public static final String RESULT = "result";

    public static final StationType TYPE = Diegesis.station(ID)
            .heldTag(TFCTags.Items.SALAD_BOWLS)
            .openWhenHeld((player, hand, stack) -> HandsOnConfig.enabled("salad") && !player.isSecondaryUseActive())
            .schema(StationSchema.builder()
                    .slots(INPUT, 5, SlotRules.DEFAULT.kept())
                    .output(RESULT)
                    .build())
            .logic(Logic::new)
            .build();

    private SaladStation() {
    }

    public static void register() {
        Diegesis.register(TYPE);
    }

    private record Slots(SaladContainer menu, Runnable changed) implements SlotStorage {
        @Override
        public int size() {
            return 5;
        }

        @Override
        public ItemStack get(int index) {
            return menu.getSlot(SaladContainer.SLOT_INPUT_START + index).getItem();
        }

        @Override
        public void set(int index, ItemStack stack) {
            menu.getSlot(SaladContainer.SLOT_INPUT_START + index).set(stack);
            changed.run();
        }

        @Override
        public boolean mayPlace(int index, ItemStack stack) {
            return menu.getSlot(SaladContainer.SLOT_INPUT_START + index).mayPlace(stack);
        }
    }

    private static final class Logic implements StationLogic {
        private SaladContainer menu;

        Logic(StationContext station) {
        }

        @Override
        public void onOpen(StationContext station, Player player) {
            if (menu != null || station.isClientSide()) {
                return;
            }
            InteractionHand hand = station.heldHand().orElse(InteractionHand.MAIN_HAND);
            ItemStack held = player.getItemInHand(hand);
            menu = SaladContainer.create(-1, player.getInventory());
            // TFC's container takes the bowls out of the hand; they stay in the hand here, and the container works on a copy.
            Slot bowls = menu.getSlot(SaladContainer.SLOT_BOWLS);
            if (player.getItemInHand(hand).isEmpty() && bowls.getItem() == held) {
                player.setItemInHand(hand, held);
            }
            station.state().bindSlots(INPUT, new Slots(menu, () -> recompute(station)));
            recompute(station);
        }

        /** Gives TFC's container a copy of the bowls in hand and lets it make the salad. */
        private void recompute(StationContext station) {
            if (menu == null) {
                return;
            }
            menu.getSlot(SaladContainer.SLOT_BOWLS).set(station.heldStack().copy());
            menu.setAndUpdateSlots(SaladContainer.SLOT_BOWLS);
            updateOutputs(station);
        }

        @Override
        public void onSlotChanged(StationContext station, SlotRef slot) {
            recompute(station);
        }

        @Override
        public void updateOutputs(StationContext station) {
            station.state().setOutput(RESULT, menu == null ? ItemStack.EMPTY : menu.getSlot(SaladContainer.SLOT_OUTPUT).getItem().copy());
        }

        @Override
        public ItemStack takeOutput(StationContext station, Player player, String output) {
            if (menu == null) {
                return ItemStack.EMPTY;
            }
            ItemStack salad = menu.getSlot(SaladContainer.SLOT_OUTPUT).getItem().copy();
            if (salad.isEmpty()) {
                return ItemStack.EMPTY;
            }
            menu.onSlotTake(player, SaladContainer.SLOT_OUTPUT, salad);
            menu.getSlot(SaladContainer.SLOT_OUTPUT).set(ItemStack.EMPTY);
            station.heldStack().shrink(salad.getCount());
            recompute(station);
            return salad;
        }

        @Override
        public void onClose(StationContext station, Player player) {
            if (menu != null && !station.isClientSide()) {
                // The bowls never left the hand: only the foods go back.
                menu.getSlot(SaladContainer.SLOT_BOWLS).set(ItemStack.EMPTY);
                menu.getSlot(SaladContainer.SLOT_OUTPUT).set(ItemStack.EMPTY);
                menu.removed(player);
                menu = null;
            }
        }
    }
}
