package dev.travelboy.handson_tfc.station;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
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
import net.dries007.tfc.common.blocks.wood.ScribingTableBlock;
import net.dries007.tfc.common.container.ScribingTableContainer;

import dev.travelboy.handson_tfc.HandsOnConfig;
import dev.travelboy.handson_tfc.HandsOnTFC;

/**
 * The scribing table: lay the item and the ink on the table, write its new name with the keyboard as the quill moves, and take it.
 * TFC's own scribing container names the item and uses up the ink.
 */
public final class ScribingStation {
    public static final ResourceLocation ID = HandsOnTFC.id("scribing_table");
    public static final String ITEM = "item";
    public static final String INK = "ink";
    public static final String RESULT = "result";
    public static final String ACTION_NAME = "name";
    public static final String TEXT = "text";
    /** As long as a name may be, as in TFC's screen and the vanilla anvil. */
    public static final int MOST = 50;

    public static final StationType TYPE = Diegesis.station(ID)
            .blocks(() -> TfcBlocks.ofClass(ScribingTableBlock.class))
            .schema(StationSchema.builder()
                    .slots(ITEM, 1, SlotRules.DEFAULT.kept())
                    .slots(INK, 1, SlotRules.DEFAULT.kept())
                    .output(RESULT)
                    .build())
            .logic(Logic::new)
            .exclusive()
            .openWhen((player, pos, state) -> HandsOnConfig.enabled("scribing_table") && !player.isSecondaryUseActive())
            .build();

    private ScribingStation() {
    }

    public static void register() {
        Diegesis.register(TYPE);
    }

    private record Slots(ScribingTableContainer menu, int slot, Runnable changed) implements SlotStorage {
        @Override
        public int size() {
            return 1;
        }

        @Override
        public ItemStack get(int index) {
            return menu.getSlot(slot).getItem();
        }

        @Override
        public void set(int index, ItemStack stack) {
            menu.getSlot(slot).set(stack);
            changed.run();
        }

        @Override
        public boolean mayPlace(int index, ItemStack stack) {
            return menu.getSlot(slot).mayPlace(stack);
        }
    }

    private static final class Logic implements StationLogic {
        private ScribingTableContainer menu;
        private String name = "";

        Logic(StationContext station) {
        }

        @Override
        public void onOpen(StationContext station, Player player) {
            if (menu != null || station.isClientSide()) {
                return;
            }
            menu = new ScribingTableContainer(player.getInventory(), -1, ContainerLevelAccess.create(station.level(), station.pos()));
            station.state().bindSlots(ITEM, new Slots(menu, 0, () -> update(station)));
            station.state().bindSlots(INK, new Slots(menu, 1, () -> update(station)));
        }

        private void update(StationContext station) {
            if (menu == null) {
                return;
            }
            menu.createResult();
            menu.setItemName(name);
            updateOutputs(station);
        }

        @Override
        public void onSlotChanged(StationContext station, SlotRef slot) {
            update(station);
        }

        @Override
        public void onCustomAction(StationContext station, Player player, String action, CompoundTag data) {
            if (ACTION_NAME.equals(action) && menu != null) {
                String text = data.getString(TEXT);
                name = text.length() > MOST ? text.substring(0, MOST) : text;
                update(station);
            }
        }

        @Override
        public void updateOutputs(StationContext station) {
            station.state().setOutput(RESULT, menu == null ? ItemStack.EMPTY : menu.getSlot(2).getItem().copy());
        }

        @Override
        public ItemStack takeOutput(StationContext station, Player player, String output) {
            if (menu == null) {
                return ItemStack.EMPTY;
            }
            Slot result = menu.getSlot(2);
            if (!result.hasItem() || !result.mayPickup(player)) {
                return ItemStack.EMPTY;
            }
            ItemStack named = result.getItem().copy();
            result.onTake(player, named);
            result.set(ItemStack.EMPTY);
            update(station);
            return named;
        }

        @Override
        public void onClose(StationContext station, Player player) {
            if (menu != null && !station.isClientSide()) {
                menu.removed(player);
                menu = null;
            }
        }
    }
}
