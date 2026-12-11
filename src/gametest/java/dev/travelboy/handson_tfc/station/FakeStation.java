package dev.travelboy.handson_tfc.station;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import com.pockyl.diegesis.api.state.SlotRef;
import com.pockyl.diegesis.api.state.StationState;
import com.pockyl.diegesis.api.station.StationContext;
import com.pockyl.diegesis.api.station.StationLogic;
import com.pockyl.diegesis.api.station.StationType;

/**
 * Dev-only (gametest source set): a station in use without Diegesis' network or client. It holds the station's state and runs the
 * station's own logic exactly as Diegesis would on the server: built from the type's logic factory, asked {@code mayPlace} before a
 * slot is written, {@code updateOutputs} after, and given custom actions as a client would send them.
 */
final class FakeStation implements StationContext {
    final StationType type;
    final ServerLevel level;
    final BlockPos pos;
    final StationState state;
    final Player player;
    final InteractionHand heldHand;
    final List<ResourceLocation> effects = new ArrayList<>();
    final StationLogic logic;

    private FakeStation(StationType type, ServerLevel level, BlockPos pos, Player player, InteractionHand heldHand) {
        this.type = type;
        this.level = level;
        this.pos = pos;
        this.player = player;
        this.heldHand = heldHand;
        this.state = new StationState(type.schema());
        this.logic = type.logic().create(this);
        logic.onOpen(this, player);
        logic.updateOutputs(this);
    }

    /** A block station at {@code pos}, opened by {@code player}. */
    static FakeStation block(StationType type, ServerLevel level, BlockPos pos, Player player) {
        return new FakeStation(type, level, pos, player, null);
    }

    /** A held station: the stack in {@code hand} is the station. */
    static FakeStation held(StationType type, ServerLevel level, Player player, InteractionHand hand) {
        return new FakeStation(type, level, player.blockPosition(), player, hand);
    }

    /** Puts a stack in a slot as a click would: refused when the logic or the bound storage refuses it. */
    boolean place(String group, int index, ItemStack stack) {
        SlotRef ref = SlotRef.of(group, index);
        if (!logic.mayPlace(this, player, ref, stack) || !state.storageAccepts(ref, stack)) {
            return false;
        }
        state.setItem(ref, stack);
        logic.onSlotChanged(this, ref);
        logic.updateOutputs(this);
        return true;
    }

    ItemStack item(String group, int index) {
        return state.getItem(SlotRef.of(group, index));
    }

    void action(String action, CompoundTag data) {
        logic.onCustomAction(this, player, action, data);
    }

    ItemStack take(String output) {
        ItemStack taken = logic.takeOutput(this, player, output);
        logic.updateOutputs(this);
        return taken;
    }

    void close() {
        logic.onClose(this, player);
    }

    @Override
    public StationType type() {
        return type;
    }

    @Override
    public Level level() {
        return level;
    }

    @Override
    public BlockPos pos() {
        return pos;
    }

    @Override
    public BlockState blockState() {
        return level.getBlockState(pos);
    }

    @Override
    public Direction facing() {
        BlockState state = blockState();
        return state.hasProperty(BlockStateProperties.HORIZONTAL_FACING) ? state.getValue(BlockStateProperties.HORIZONTAL_FACING) : Direction.NORTH;
    }

    @Override
    public StationState state() {
        return state;
    }

    @Override
    public Collection<? extends Player> users() {
        return List.of(player);
    }

    @Override
    public Optional<InteractionHand> heldHand() {
        return Optional.ofNullable(heldHand);
    }

    @Override
    public ItemStack heldStack() {
        return heldHand == null ? ItemStack.EMPTY : player.getItemInHand(heldHand);
    }

    @Override
    public void effect(ResourceLocation effect, String node, CompoundTag data) {
        effects.add(effect);
    }
}
