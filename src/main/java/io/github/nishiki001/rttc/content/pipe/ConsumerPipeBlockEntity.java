package io.github.nishiki001.rttc.content.pipe;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Waits for things, and has them sent as long as they haven't arrived: how many are on their way is counted in the pipes, so what gets lost there is simply sent again.
 * If something that was there is gone, it has it made anew.
 */
abstract class ConsumerPipeBlockEntity extends StationPipeBlockEntity {
    /** Looks without anything coming before it thinks again. */
    private static final int PATIENCE = 20;

    static final class Want {
        final long order;
        final ItemStack kind;
        final int amount;
        /** Not here yet. */
        int left;

        private Want(long order, ItemStack kind, int amount, int left) {
            this.order = order;
            this.kind = kind;
            this.amount = amount;
            this.left = left;
        }
    }

    private final List<Want> wants = new ArrayList<>();
    private int idle;

    ConsumerPipeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    final List<Want> wants() {
        return this.wants;
    }

    /** From now on it waits for so many more. */
    final void await(long order, ItemStack kind, int amount) {
        this.wants.add(new Want(order, kind.copyWithCount(1), amount, amount));
        setChanged();
    }

    void forget(long order) {
        if (this.wants.removeIf(want -> want.order == order)) {
            setChanged();
        }
    }

    final Object2IntMap<ItemStack> waitingFor() {
        Object2IntMap<ItemStack> all = ItemCounts.create();
        this.wants.forEach(want -> ItemCounts.add(all, want.kind, want.left));
        return all;
    }

    /** Has come in: the oldest order gets it first. */
    final void received(ItemStack stack, int count) {
        for (Want want : this.wants) {
            if (count > 0 && ItemStack.isSameItemSameComponents(want.kind, stack)) {
                int part = Math.min(count, want.left);
                want.left -= part;
                count -= part;
            }
        }
        this.wants.removeIf(want -> want.left == 0);
        setChanged();
    }

    /** Its network, if all of it is loaded: things in the rest of it would look lost. */
    @Nullable
    final PipeNetwork network(ServerLevel level) {
        PipeNetwork network = PipeNetworks.at(level, this.worldPosition);
        return network != null && network.isComplete() && !network.isTooLong() ? network : null;
    }

    /** How many of this kind may be on their way, if so many are already. */
    protected int limit(ServerLevel level, ItemStack kind, int underWay) {
        return room(level, kind, underWay + kind.getMaxStackSize());
    }

    @Override
    protected void arrive(ServerLevel level, PipeItem item) {
        ItemStack left = insert(level, item.stack, false);
        received(item.stack, item.stack.getCount() - left.getCount());
        item.stack = left;
        if (waitingFor().getInt(left) == 0) { // cancelled, and no room for it
            item.goal = null;
        }
    }

    @Override
    void serverTick() {
        super.serverTick();
        if (!this.wants.isEmpty() && !isRemoved() && this.level.getGameTime() % WORK == 0) {
            pull((ServerLevel) this.level);
        }
    }

    private void pull(ServerLevel level) {
        PipeNetwork network = network(level);
        if (network == null) {
            return;
        }
        Object2IntMap<ItemStack> way = network.underWay(this.worldPosition), waiting = waitingFor();
        boolean lacks = false, comes = false;
        for (Object2IntMap.Entry<ItemStack> entry : waiting.object2IntEntrySet()) {
            int there = way.getInt(entry.getKey()), most = Math.min(entry.getIntValue(), limit(level, entry.getKey(), there)) - there;
            if (most > 0 && network.send(entry.getKey(), most, this) == 0) {
                lacks = true;
            } else {
                comes |= there > 0 || most > 0;
            }
        }
        this.idle = lacks && !comes ? this.idle + 1 : 0;
        if (this.idle >= PATIENCE) {
            this.idle = 0;
            makeWhatIsGone(level, network, waiting);
        }
    }

    /** Somebody may have taken what was meant for this. */
    private void makeWhatIsGone(ServerLevel level, PipeNetwork network, Object2IntMap<ItemStack> waiting) {
        Object2IntMap<ItemStack> stock = network.stock(this), reserved = network.reserved();
        for (Want want : List.copyOf(this.wants)) {
            int gone = Math.min(waiting.getInt(want.kind), reserved.getInt(want.kind) - stock.getInt(want.kind) - network.making(want.kind));
            PipePlan plan = gone <= 0 ? null : new PipePlan(level, network, this, want.kind, gone);
            if (plan != null && plan.works()) {
                plan.start(want.order);
                return;
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ListTag list = new ListTag();
        for (Want want : this.wants) {
            CompoundTag entry = new CompoundTag();
            entry.putLong("order", want.order);
            entry.put("kind", want.kind.save(registries));
            entry.putInt("amount", want.amount);
            entry.putInt("left", want.left);
            list.add(entry);
        }
        tag.put("wants", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (!tag.contains("wants")) { // not in what clients are sent
            return;
        }
        this.wants.clear();
        for (Tag t : tag.getList("wants", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) t;
            ItemStack.parse(registries, entry.getCompound("kind")).ifPresent(kind -> this.wants.add(new Want(entry.getLong("order"), kind, entry.getInt("amount"), entry.getInt("left"))));
        }
    }
}
