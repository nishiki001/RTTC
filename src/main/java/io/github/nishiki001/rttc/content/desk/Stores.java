package io.github.nishiki001.rttc.content.desk;

import io.github.nishiki001.rttc.content.pipe.PipeShapeBlock;
import io.github.nishiki001.rttc.content.storage.CrateBlockEntity;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.registry.ModTags;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenCustomHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The chests and crates that touch a desk or one of the {@link StorageInterfaceBlock interfaces} that hang on its {@link StorageCableBlock cables}, and what is in them at
 * this moment. Only for one tick: whoever needs it later looks again.
 */
final class Stores {
    /** Chests and crates, and pieces of cable with their interfaces. */
    static final int MOST = 128, LONGEST = 512;

    /** Crates say how much they hold, which their one slot doesn't, and burn nothing that a player puts in. */
    private record Store(IItemHandler items, CrateBlockEntity crate) {}

    private final List<Store> all = new ArrayList<>();
    private final Map<ItemStack, List<Store>> holding = new Object2ObjectOpenCustomHashMap<>(ItemStackLinkedSet.TYPE_AND_TAG);
    private final Object2IntMap<ItemStack> counts = new Object2IntOpenCustomHashMap<>(ItemStackLinkedSet.TYPE_AND_TAG);

    /** Never loads anything. */
    Stores(ServerLevel level, BlockPos desk) {
        Set<BlockPos> line = new HashSet<>(Set.of(desk)), stores = new HashSet<>();
        ArrayDeque<BlockPos> open = new ArrayDeque<>(List.of(desk));
        while (!open.isEmpty()) {
            BlockPos from = open.remove();
            LevelChunk here = KineticNetworks.loadedChunk(level, from);
            BlockState cable = here != null && here.getBlockState(from).getBlock() instanceof StorageCableBlock ? here.getBlockState(from) : null;
            for (Direction side : Direction.values()) {
                BlockPos pos = from.relative(side);
                LevelChunk chunk = cable == null || PipeShapeBlock.isConnected(cable, side) ? KineticNetworks.loadedChunk(level, pos) : null;
                if (chunk == null) {
                    continue;
                }
                BlockState state = chunk.getBlockState(pos);
                if (state.getBlock() instanceof StorageCableBlock || state.getBlock() instanceof StorageInterfaceBlock) { // another desk doesn't lead on
                    if (line.size() < LONGEST && line.add(pos)) {
                        open.add(pos);
                    }
                } else if (cable == null && state.is(ModTags.DESK_REACHES) && stores.size() < MOST && stores.add(pos)) {
                    add(level, pos, state, stores);
                }
            }
        }
    }

    private void add(ServerLevel level, BlockPos pos, BlockState state, Set<BlockPos> stores) {
        if (state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            BlockPos other = pos.relative(ChestBlock.getConnectedDirection(state));
            if (stores.contains(other) || KineticNetworks.loadedChunk(level, other) == null) {
                return; // both halves offer the whole chest
            }
        }
        IItemHandler items = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, state, null, null);
        if (items == null) {
            return;
        }
        Store store = new Store(items, level.getBlockEntity(pos) instanceof CrateBlockEntity crate ? crate : null);
        this.all.add(store);
        if (store.crate != null) {
            count(store, store.crate.content().kind(), store.crate.content().count());
            return;
        }
        for (int i = 0; i < items.getSlots(); i++) {
            ItemStack stack = items.getStackInSlot(i);
            count(store, stack, stack.getCount());
        }
    }

    private void count(Store store, ItemStack stack, int count) {
        if (count == 0) {
            return;
        }
        List<Store> holding = this.holding.get(stack);
        if (holding == null) {
            ItemStack kind = stack.copyWithCount(1);
            holding = new ArrayList<>();
            this.holding.put(kind, holding);
            this.counts.put(kind, 0);
        }
        if (holding.isEmpty() || holding.getLast() != store) {
            holding.add(store);
        }
        this.counts.mergeInt(stack, count, Integer::sum);
    }

    boolean isEmpty() {
        return this.all.isEmpty();
    }

    /** Of each kind that there is. A kind has a count of 1. */
    Object2IntMap<ItemStack> counts() {
        return this.counts;
    }

    /** The kind there is most of, among those that fit, or nothing. */
    ItemStack most(Predicate<ItemStack> fits) {
        ItemStack best = ItemStack.EMPTY;
        int most = 0;
        for (Object2IntMap.Entry<ItemStack> entry : this.counts.object2IntEntrySet()) {
            if (entry.getIntValue() > most && fits.test(entry.getKey())) {
                best = entry.getKey();
                most = entry.getIntValue();
            }
        }
        return best;
    }

    /** Up to a stack, or what is really there. */
    ItemStack take(ItemStack kind, int most) {
        int wanted = Math.min(most, kind.getMaxStackSize()), taken = 0;
        for (Store store : this.holding.getOrDefault(kind, List.of())) {
            for (int i = 0; i < store.items.getSlots() && taken < wanted; i++) {
                if (ItemStack.isSameItemSameComponents(store.items.getStackInSlot(i), kind)) {
                    taken += store.items.extractItem(i, wanted - taken, false).getCount();
                }
            }
        }
        if (taken > 0) {
            this.counts.mergeInt(kind, -taken, Integer::sum);
        }
        return taken == 0 ? ItemStack.EMPTY : kind.copyWithCount(taken);
    }

    /** First to its own kind, then where there is room, but never into a crate that has no kind yet. Returns what is left; the stack stays as it is. */
    ItemStack put(ItemStack stack) {
        ItemStack left = stack.copy();
        for (Store store : List.copyOf(this.holding.getOrDefault(stack, List.of()))) {
            left = put(store, left);
        }
        for (Store store : this.all) {
            if (store.crate != null && !store.crate.content().isEmpty()) { // may be locked and empty
                left = put(store, left);
            }
        }
        for (Store store : this.all) {
            if (store.crate == null) {
                left = put(store, left);
            }
        }
        return left;
    }

    private ItemStack put(Store store, ItemStack stack) {
        if (stack.isEmpty()) {
            return stack;
        }
        ItemStack left = store.crate != null ? stack.copyWithCount(stack.getCount() - store.crate.insert(stack, false)) : ItemHandlerHelper.insertItemStacked(store.items, stack, false);
        if (left.getCount() < stack.getCount()) {
            count(store, stack, stack.getCount() - left.getCount());
        }
        return left;
    }
}
