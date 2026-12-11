package dev.travelboy.handson_tfc.station;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.state.SlotRules;
import com.pockyl.diegesis.api.state.SlotStorage;
import com.pockyl.diegesis.api.state.StationSchema;
import com.pockyl.diegesis.api.station.StationContext;
import com.pockyl.diegesis.api.station.StationLogic;
import com.pockyl.diegesis.api.station.StationType;
import net.dries007.tfc.common.blocks.wood.SewingTableBlock;
import net.dries007.tfc.common.container.SewingTableContainer;

import dev.travelboy.handson_tfc.HandsOnConfig;
import dev.travelboy.handson_tfc.HandsOnTFC;

/**
 * The sewing table: cloth laid square by square on the table top and stitches set with the needle at the corners, on TFC's own
 * sewing container (made on the server for the player, never shown as a screen). Its rules, its recipes and what a finished piece
 * uses up are TFC's. The table keeps nothing: what is on it goes back to the player on leaving, as TFC's screen gives it back.
 */
public final class SewingStation {
    public static final ResourceLocation ID = HandsOnTFC.id("sewing_table");
    public static final String YARN = "yarn";
    public static final String TOOL = "tool";
    public static final String CLOTH = "cloth";
    public static final String RESULT = "result";
    /** Custom action: TFC's button {@link #BUTTON} with {@link #STITCH} and {@link #STITCH_TYPE} for a stitch. */
    public static final String ACTION_BUTTON = "button";
    public static final String BUTTON = "button";
    public static final String STITCH = "id";
    public static final String STITCH_TYPE = "stitchType";
    /** Data: the squares' materials (-1 empty, 0 burlap, 1 wool), the stitches (0 or 1), the material in hand, what is left. */
    public static final String SQUARES = "squares";
    public static final String STITCHES = "stitches";
    public static final String ACTIVE = "active";
    public static final String BURLAP = "burlap";
    public static final String WOOL = "wool";
    public static final String YARN_LEFT = "yarn_left";

    public static final StationType TYPE = Diegesis.station(ID)
            .blocks(() -> TfcBlocks.ofClass(SewingTableBlock.class))
            .schema(StationSchema.builder()
                    .slots(YARN, 1, SlotRules.DEFAULT.kept())
                    .slots(TOOL, 1, SlotRules.DEFAULT.kept())
                    .slots(CLOTH, 2, SlotRules.DEFAULT.kept())
                    .output(RESULT)
                    .build())
            .logic(Logic::new)
            .exclusive()
            .openWhen(SewingStation::opens)
            .build();

    private SewingStation() {
    }

    public static void register() {
        Diegesis.register(TYPE);
    }

    static boolean opens(Player player, BlockPos pos, BlockState state) {
        return HandsOnConfig.enabled("sewing_table") && !player.isSecondaryUseActive();
    }

    /** A window on the container's own slots. */
    private record Slots(SewingTableContainer menu, int start, int count) implements SlotStorage {
        @Override
        public int size() {
            return count;
        }

        @Override
        public ItemStack get(int index) {
            return menu.getSlot(start + index).getItem();
        }

        @Override
        public void set(int index, ItemStack stack) {
            Slot slot = menu.getSlot(start + index);
            slot.set(stack);
            slot.setChanged();
            // TFC counts the cloth and yarn in a slot listener, which runs on a broadcast.
            menu.broadcastChanges();
        }

        @Override
        public boolean mayPlace(int index, ItemStack stack) {
            return menu.getSlot(start + index).mayPlace(stack);
        }

        @Override
        public int limit(int index, ItemStack stack) {
            return menu.getSlot(start + index).getMaxStackSize(stack);
        }
    }

    private static final class Logic implements StationLogic {
        private SewingTableContainer menu;

        Logic(StationContext station) {
        }

        @Override
        public void onOpen(StationContext station, Player player) {
            if (menu != null || station.isClientSide()) {
                return;
            }
            menu = SewingTableContainer.create(player.getInventory(), -1, ContainerLevelAccess.create(station.level(), station.pos()));
            station.state().bindSlots(YARN, new Slots(menu, SewingTableContainer.SLOT_YARN, 1));
            station.state().bindSlots(TOOL, new Slots(menu, SewingTableContainer.SLOT_TOOL, 1));
            station.state().bindSlots(CLOTH, new Slots(menu, SewingTableContainer.SLOT_INPUT_1, 2));
            share(station);
        }

        @Override
        public void onSlotChanged(StationContext station, com.pockyl.diegesis.api.state.SlotRef slot) {
            share(station);
        }

        @Override
        public void onCustomAction(StationContext station, Player player, String action, CompoundTag data) {
            if (menu == null || !ACTION_BUTTON.equals(action)) {
                return;
            }
            int button = data.getInt(BUTTON);
            CompoundTag extra = null;
            if (button == SewingTableContainer.PLACE_STITCH_ID) {
                int id = data.getInt(STITCH);
                if (id < 0 || id >= SewingTableContainer.MAX_STITCHES) {
                    return;
                }
                extra = new CompoundTag();
                extra.putInt(STITCH, id);
                extra.putInt(STITCH_TYPE, data.getInt(STITCH_TYPE) == 1 ? 1 : 0);
            } else if (!(button >= 0 && button <= SewingTableContainer.NEEDLE_ID)
                    && !(button >= SewingTableContainer.PLACED_SLOTS_OFFSET && button < SewingTableContainer.PLACED_SLOTS_OFFSET + SewingTableContainer.MAX_SQUARES)) {
                return;
            }
            menu.onButtonPress(button, extra);
            share(station);
            updateOutputs(station);
        }

        @Override
        public void updateOutputs(StationContext station) {
            station.state().setOutput(RESULT, menu == null ? ItemStack.EMPTY : menu.getSlot(SewingTableContainer.SLOT_RESULT).getItem().copy());
        }

        @Override
        public ItemStack takeOutput(StationContext station, Player player, String output) {
            if (menu == null) {
                return ItemStack.EMPTY;
            }
            Slot slot = menu.getSlot(SewingTableContainer.SLOT_RESULT);
            ItemStack result = slot.getItem().copy();
            if (result.isEmpty()) {
                return ItemStack.EMPTY;
            }
            slot.set(ItemStack.EMPTY);
            menu.onSlotTake(player, SewingTableContainer.SLOT_RESULT, result);
            share(station);
            return result;
        }

        @Override
        public void onClose(StationContext station, Player player) {
            if (menu != null && !station.isClientSide()) {
                menu.removed(player);
                menu = null;
            }
        }

        private void share(StationContext station) {
            if (menu == null) {
                return;
            }
            int[] squares = new int[SewingTableContainer.MAX_SQUARES];
            for (int i = 0; i < squares.length; i++) {
                squares[i] = menu.getPlacedMaterial(i);
            }
            int[] stitches = new int[SewingTableContainer.MAX_STITCHES];
            for (int i = 0; i < stitches.length; i++) {
                stitches[i] = menu.getStitchAt(i);
            }
            CompoundTag data = station.state().data();
            data.putIntArray(SQUARES, squares);
            data.putIntArray(STITCHES, stitches);
            data.putInt(ACTIVE, menu.getActiveMaterial());
            data.putInt(BURLAP, menu.getBurlapCount());
            data.putInt(WOOL, menu.getWoolCount());
            data.putInt(YARN_LEFT, menu.getYarnCount());
            station.state().setData(data);
        }
    }
}
