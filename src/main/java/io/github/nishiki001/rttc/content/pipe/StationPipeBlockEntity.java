package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.machine.Described;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.HashSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** What comes by without an address gets that of a store, and never goes into the inventory next to it just because that is there. */
abstract class StationPipeBlockEntity extends ItemPipeBlockEntity implements Described {
    /** Ticks from one look at what there is to do to the next. All look in the same tick, so that what is under way is counted only once. */
    static final int WORK = 10;

    StationPipeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected boolean lets(Direction side, ItemStack stack) {
        return pipe((ServerLevel) this.level, side) != null;
    }

    @Nullable
    @Override
    protected BlockPos address(ServerLevel level, ItemStack stack) {
        PipeNetwork network = PipeNetworks.at(level, this.worldPosition);
        return network == null ? null : network.store(this.worldPosition, stack);
    }

    /** The inventory at that side, or null if there is none or a pipe. */
    @Nullable
    final IItemHandler inventory(ServerLevel level, Direction side) {
        return ItemPipeBlock.isConnected(getBlockState(), side) && pipe(level, side) == null ? this.inventories.at(level, side) : null;
    }

    final boolean hasInventory(ServerLevel level) {
        for (Direction side : Direction.values()) {
            if (inventory(level, side) != null) {
                return true;
            }
        }
        return false;
    }

    /** One place for each inventory next to it: both halves of a double chest are the same one. */
    final Set<BlockPos> touches() {
        Set<BlockPos> places = new HashSet<>();
        for (Direction side : Direction.values()) {
            if (inventory((ServerLevel) this.level, side) != null) {
                places.add(place(side));
            }
        }
        return places;
    }

    final BlockPos place(Direction side) {
        BlockPos pos = this.worldPosition.relative(side);
        BlockState state = this.level.getBlockState(pos);
        if (state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            BlockPos other = pos.relative(ChestBlock.getConnectedDirection(state));
            return other.compareTo(pos) < 0 ? other : pos;
        }
        return pos;
    }

    /** Into the inventories next to it. Returns what is left; the stack stays as it is. */
    final ItemStack insert(ServerLevel level, ItemStack stack, boolean simulate) {
        ItemStack left = stack.copy();
        for (Direction side : Direction.values()) {
            IItemHandler inventory = left.isEmpty() ? null : inventory(level, side);
            if (inventory != null) {
                left = ItemHandlerHelper.insertItemStacked(inventory, left, simulate);
            }
        }
        return left;
    }

    /** How many of so many would fit. */
    final int room(ServerLevel level, ItemStack kind, int count) {
        return count - insert(level, kind.copyWithCount(count), true).getCount();
    }

    /** Adds what others can have from here. An inventory at one of the places was counted already. */
    void offer(ServerLevel level, Object2IntMap<ItemStack> to, Set<BlockPos> places) {}

    /** Takes out up to that many, but not from those places. */
    ItemStack take(ServerLevel level, ItemStack kind, int most, Set<BlockPos> not) {
        return ItemStack.EMPTY;
    }

    /** Into this pipe, and off to that station. */
    final void dispatch(ServerLevel level, ItemStack stack, BlockPos to) {
        Direction from = Direction.UP;
        for (Direction side : Direction.values()) {
            from = inventory(level, side) != null ? side : from;
        }
        accept(level, stack, from, 0, to);
    }

    static MutableComponent text(String key, Object... args) {
        return Component.translatable("message.rttc.request_pipe." + key, args);
    }
}
