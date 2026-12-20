package dev.travelboy.handson_tfc.station;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.state.SlotRules;
import com.pockyl.diegesis.api.state.StationSchema;
import com.pockyl.diegesis.api.station.StationContext;
import com.pockyl.diegesis.api.station.StationLogic;
import com.pockyl.diegesis.api.station.StationType;
import net.dries007.tfc.common.blockentities.InventoryBlockEntity;

import dev.travelboy.handson_tfc.HandsOnConfig;
import dev.travelboy.handson_tfc.HandsOnTFC;

/**
 * A station over a TFC device whose work is all in its inventory (a firepit, a forge, a crucible, a vessel): every slot group is a
 * window on a range of TFC's own slots, checked by TFC's own {@code isItemValid}, so TFC ticks, heats, cooks and melts as always.
 * <p>
 * Who opens it: a player who does not sneak, with an empty hand or with something one of the station's slots takes that is no tool.
 * Anything else in the hand (a firestarter, a torch, a bucket, a bowl, a tool) gets TFC's own use of the block, so those keep working
 * as TFC made them: a pot takes any item as an ingredient, but a firestarter must still light the fire under it.
 */
public final class Device {
    /**
     * One slot group: {@code count} TFC slots from {@code start}; {@code takeOnly} for outputs; {@code accepts}, when set, what the
     * player's own game may place there (TFC's {@code isItemValid} decides on the server; this lets a shift click on the client go
     * where the server will put the stack, instead of showing it in a slot that will not take it).
     */
    public record Group(String name, int start, int count, boolean takeOnly, java.util.function.Predicate<net.minecraft.world.item.ItemStack> accepts) {
        public static Group of(String name, int start, int count) {
            return new Group(name, start, count, false, null);
        }

        public static Group output(String name, int start, int count) {
            return new Group(name, start, count, true, null);
        }

        /** The same group, taking only what {@code accepts} passes. */
        public Group taking(java.util.function.Predicate<net.minecraft.world.item.ItemStack> accepts) {
            return new Group(name, start, count, takeOnly, accepts);
        }
    }

    /** An extra rule for opening, on top of the config switch, sneaking and the hand. */
    public interface Opens {
        boolean test(Player player, BlockPos pos, BlockState state, BlockEntity blockEntity);
    }

    /**
     * Devices where TFC, without Shift, does nothing with an item in hand but put it in or open its own screen: the blast furnace,
     * the charcoal forge, the crucible and the firebox. A firestarter lights them with Shift held, as in TFC. So the station opens
     * with any item in hand, a tool too, not only with one its slots take.
     */
    private static final java.util.Set<String> ANY_ITEM = java.util.Set.of("blast_furnace", "charcoal_forge", "crucible");

    /**
     * The firepit, grill and pot: TFC, without Shift, does nothing with a firestarter or another tool there but open its own screen
     * (a bucket or jug does fill the pot, so those stay TFC's), so the station opens for one. A firestarter lights them with Shift
     * held, as in TFC.
     */
    private static final java.util.Set<String> TOOLS_OPEN = java.util.Set.of("firepit", "grill", "pot");

    private Device() {
    }

    public static StationType build(String name, Supplier<? extends Collection<? extends Block>> blocks, Class<? extends InventoryBlockEntity<?>> type,
                                    List<Group> groups, Opens opens, StationLogic.Factory extra) {
        return build(name, blocks, type, groups, opens, extra, StationType.Orientation.AUTO);
    }

    /**
     * As above, with the scene's orientation: {@code FIXED} for a block without a facing whose TFC renderer draws its contents at
     * fixed places in the world (the forge), so the scene's pads lie over what TFC draws whichever side the player comes from.
     */
    public static StationType build(String name, Supplier<? extends Collection<? extends Block>> blocks, Class<? extends InventoryBlockEntity<?>> type,
                                    List<Group> groups, Opens opens, StationLogic.Factory extra, StationType.Orientation orientation) {
        return build(name, blocks, type, groups, opens, extra, orientation, false);
    }

    /** As above; with {@code hidesBlock} the scene draws the block itself (the blast furnace's own model, with its tuyere hole). */
    public static StationType build(String name, Supplier<? extends Collection<? extends Block>> blocks, Class<? extends InventoryBlockEntity<?>> type,
                                    List<Group> groups, Opens opens, StationLogic.Factory extra, StationType.Orientation orientation,
                                    boolean hidesBlock) {
        ResourceLocation id = HandsOnTFC.id(name);
        StationSchema.Builder schema = StationSchema.builder();
        for (Group group : groups) {
            SlotRules rules = SlotRules.DEFAULT.kept();
            schema.slots(group.name(), group.count(), group.takeOnly() ? rules.accepts(stack -> false)
                    : group.accepts() != null ? rules.accepts(group.accepts()) : rules);
        }
        StationType.Builder builder = Diegesis.station(id)
                .blocks(blocks)
                .schema(schema.build())
                .logic(context -> new Logic(context, groups, extra == null ? null : extra.create(context)))
                .orientation(orientation)
                .openWhen((player, pos, state) -> {
                    if (!HandsOnConfig.enabled(name) || !Hands.mayOpen(player)) {
                        return false;
                    }
                    BlockEntity be = player.level().getBlockEntity(pos);
                    if (!type.isInstance(be) || (opens != null && !opens.test(player, pos, state, be))) {
                        return false;
                    }
                    ItemStack hand = player.getMainHandItem();
                    if (ANY_ITEM.contains(name)) {
                        // TFC has no use here for an item in hand but opening its screen (a firestarter lights it with Shift
                        // held, which never opens the station): the station opens instead, whatever is in hand.
                        return true;
                    }
                    if (TOOLS_OPEN.contains(name) && Hands.isTool(hand) && !Hands.isFluidContainer(hand)) {
                        // TFC only opens its screen for a firestarter or knife here: the station opens instead.
                        return true;
                    }
                    return hand.isEmpty() || (!Hands.isTool(hand) && takes((InventoryBlockEntity<?>) be, groups, hand));
                });
        if (hidesBlock) {
            builder.hidesBlock();
        }
        return builder.build();
    }

    /** Whether some slot of the station would take the stack, by TFC's own rules. */
    static boolean takes(InventoryBlockEntity<?> device, List<Group> groups, ItemStack stack) {
        for (Group group : groups) {
            if (group.takeOnly()) {
                continue;
            }
            for (int i = group.start(); i < group.start() + group.count(); i++) {
                if (dev.travelboy.handson_tfc.station.Inv.of(device).isItemValid(i, stack) && device.isItemValid(i, stack)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Binds the groups to TFC's inventory, and passes every other hook to the station's own extra logic, if any. */
    private static final class Logic implements StationLogic {
        private final StationLogic extra;

        Logic(StationContext station, List<Group> groups, StationLogic extra) {
            this.extra = extra == null ? StationLogic.NONE : extra;
            if (station.blockEntity() instanceof InventoryBlockEntity<?> device) {
                for (Group group : groups) {
                    station.state().bindSlots(group.name(), new HandlerSlots(dev.travelboy.handson_tfc.station.Inv.of(device), device, group.start(), group.count(),
                            device::setAndUpdateSlots, group.takeOnly()));
                }
            }
        }

        @Override
        public void onOpen(StationContext station, Player player) {
            extra.onOpen(station, player);
        }

        @Override
        public void onClose(StationContext station, Player player) {
            extra.onClose(station, player);
        }

        @Override
        public boolean mayPlace(StationContext station, Player player, com.pockyl.diegesis.api.state.SlotRef slot, ItemStack stack) {
            return extra.mayPlace(station, player, slot, stack);
        }

        @Override
        public boolean mayTake(StationContext station, Player player, com.pockyl.diegesis.api.state.SlotRef slot) {
            return extra.mayTake(station, player, slot);
        }

        @Override
        public void onCustomAction(StationContext station, Player player, String action, net.minecraft.nbt.CompoundTag data) {
            extra.onCustomAction(station, player, action, data);
        }

        @Override
        public void tick(StationContext station) {
            Heats.share(station);
            extra.tick(station);
        }
    }

    /** Every block given, looked up late. */
    @SafeVarargs
    public static Supplier<List<Block>> blocks(Supplier<? extends Block>... blocks) {
        return () -> {
            List<Block> list = new ArrayList<>();
            for (Supplier<? extends Block> block : blocks) {
                list.add(block.get());
            }
            return list;
        };
    }
}
