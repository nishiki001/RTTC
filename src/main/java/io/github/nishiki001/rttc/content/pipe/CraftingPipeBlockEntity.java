package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.content.workbench.WorkbenchBlockEntity;
import io.github.nishiki001.rttc.content.workbench.WorkbenchBlockEntity.Pattern;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Has one thing made by the machine next to it: what an automatic workbench remembers, or for any other machine what the player says. The ingredients wait in here until there is a
 * whole set of them. What is made waits in here as well, and whoever needs it takes it, so what is left over is no special case.
 */
public class CraftingPipeBlockEntity extends ConsumerPipeBlockEntity implements Panelled {
    private static final int KINDS = 9;
    /** Sets in the machine: more would be made in vain if somebody cancels it. */
    private static final int AT_ONCE = 4;
    /** Sets that wait in here, results that may wait before the machine has to, and ticks after which nothing more is expected of it. */
    private static final int AHEAD = 16, FULL = 512, GIVEN_UP = 2400;
    private static final int TIDY = 10 * WORK;

    private static final class Task {
        final long order;
        int crafts;

        Task(long order, int crafts) {
            this.order = order;
            this.crafts = crafts;
        }
    }

    /** Pictures with how many of each it takes and makes. */
    final ItemStackHandler needs = pictures(KINDS), makes = pictures(1);
    private final List<Task> tasks = new ArrayList<>();
    private final Object2IntMap<ItemStack> in = ItemCounts.create(), out = ItemCounts.create();
    /** Results that the machine still has. */
    private int expected;
    private long lastResult;

    public CraftingPipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRAFTING_PIPE.get(), pos, state);
    }

    private ItemStackHandler pictures(int count) {
        return new ItemStackHandler(count) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }
        };
    }

    @Nullable
    private Direction machine(ServerLevel level) {
        for (Direction side : Direction.values()) {
            if (inventory(level, side) != null) {
                return side;
            }
        }
        return null;
    }

    /** Null if it makes nothing. */
    @Nullable
    Pattern pattern(ServerLevel level) {
        Direction side = machine(level);
        if (side == null) {
            return null;
        }
        if (level.getBlockEntity(this.worldPosition.relative(side)) instanceof WorkbenchBlockEntity workbench) {
            return workbench.pattern() == null || workbench.pattern().needs().isEmpty() ? null : workbench.pattern();
        }
        Object2IntMap<ItemStack> all = ItemCounts.create();
        for (int slot = 0; slot < KINDS; slot++) {
            ItemCounts.add(all, this.needs.getStackInSlot(slot), this.needs.getStackInSlot(slot).getCount());
        }
        return all.isEmpty() || this.makes.getStackInSlot(0).isEmpty() ? null
                : new Pattern(this.makes.getStackInSlot(0).copy(), all.object2IntEntrySet().stream().map(entry -> entry.getKey().copyWithCount(entry.getIntValue())).toList());
    }

    void make(long order, int crafts) {
        this.tasks.add(new Task(order, crafts));
        setChanged();
    }

    int making(ItemStack kind) {
        Pattern pattern = this.tasks.isEmpty() && this.expected == 0 ? null : pattern((ServerLevel) this.level);
        return pattern == null || !ItemStack.isSameItemSameComponents(pattern.result(), kind) ? 0
                : this.expected + pattern.result().getCount() * this.tasks.stream().mapToInt(task -> task.crafts).sum();
    }

    @Override
    void forget(long order) {
        super.forget(order);
        this.tasks.removeIf(task -> task.order == order);
    }

    /** Some sets at once, or a lot of one ingredient would leave no room for the others. */
    @Override
    protected int limit(ServerLevel level, ItemStack kind, int underWay) {
        Pattern pattern = pattern(level);
        int each = pattern == null ? 0 : pattern.needs().stream().filter(need -> ItemStack.isSameItemSameComponents(need, kind)).mapToInt(ItemStack::getCount).sum();
        return Math.max(0, AHEAD * each - this.in.getInt(kind));
    }

    @Override
    protected void arrive(ServerLevel level, PipeItem item) {
        ItemCounts.add(this.in, item.stack, item.stack.getCount());
        received(item.stack, item.stack.getCount());
        item.stack = ItemStack.EMPTY;
    }

    @Override
    protected boolean canEnter(Direction side) {
        return pipe((ServerLevel) this.level, side) != null ? super.canEnter(side) : ItemCounts.total(this.out) < FULL;
    }

    /** What the machine pushes out stays in here. */
    @Override
    protected boolean accept(ServerLevel level, ItemStack stack, Direction from, int turns, @Nullable BlockPos to) {
        if (to != null || pipe(level, from) != null) {
            return super.accept(level, stack, from, turns, to);
        }
        made(level, stack);
        return true;
    }

    private void made(ServerLevel level, ItemStack stack) {
        Pattern pattern = this.expected == 0 ? null : pattern(level);
        if (pattern != null && ItemStack.isSameItemSameComponents(pattern.result(), stack)) {
            this.expected = Math.max(0, this.expected - stack.getCount());
            this.lastResult = level.getGameTime();
        }
        ItemCounts.add(this.out, stack, stack.getCount());
        setChanged();
    }

    @Override
    void serverTick() {
        super.serverTick();
        ServerLevel level = (ServerLevel) this.level;
        long now = level.getGameTime();
        if (isRemoved() || now % WORK != 0) {
            return;
        }
        if (!this.tasks.isEmpty() && !this.in.isEmpty()) {
            feed(level);
        }
        if (this.expected > 0) {
            fetch(level);
        }
        if (now % TIDY == 0 && (!this.in.isEmpty() || !this.out.isEmpty())) {
            tidy(level);
        }
    }

    /** The top of a machine first and then its other sides: where a furnace takes ore, or for what comes out, its bottom. */
    private List<IItemHandler> sides(ServerLevel level, Direction first) {
        Direction machine = machine(level);
        if (machine == null) {
            return List.of();
        }
        BlockPos pos = this.worldPosition.relative(machine);
        Set<Direction> order = new LinkedHashSet<>(List.of(first, machine.getOpposite()));
        order.addAll(List.of(Direction.values()));
        return order.stream().map(side -> level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side)).filter(handler -> handler != null).toList();
    }

    /** Whole sets only. */
    private void feed(ServerLevel level) {
        Pattern pattern = pattern(level);
        List<IItemHandler> sides = pattern == null ? List.of() : sides(level, Direction.UP);
        while (!sides.isEmpty() && !this.tasks.isEmpty() && this.expected < AT_ONCE * pattern.result().getCount()) {
            for (ItemStack need : pattern.needs()) {
                if (this.in.getInt(need) < need.getCount() || sides.stream().noneMatch(side -> ItemHandlerHelper.insertItemStacked(side, need.copy(), true).isEmpty())) {
                    return;
                }
            }
            for (ItemStack need : pattern.needs()) {
                ItemStack left = need.copy();
                for (IItemHandler side : sides) {
                    if (ItemHandlerHelper.insertItemStacked(side, left, true).isEmpty()) {
                        left = ItemHandlerHelper.insertItemStacked(side, left, false);
                        break;
                    }
                }
                ItemCounts.add(this.in, need, left.getCount() - need.getCount());
            }
            Task task = this.tasks.getFirst();
            if (--task.crafts <= 0) {
                this.tasks.removeFirst();
            }
            this.expected += pattern.result().getCount();
            this.lastResult = level.getGameTime();
            setChanged();
        }
    }

    /** What the machine doesn't push out by itself. */
    private void fetch(ServerLevel level) {
        Pattern pattern = pattern(level);
        if (level.getGameTime() - this.lastResult > GIVEN_UP) {
            this.expected = 0; // somebody took it, or the machine is something else now
            setChanged();
        }
        if (pattern == null || level.getBlockEntity(this.worldPosition.relative(machine(level))) instanceof WorkbenchBlockEntity) {
            return;
        }
        for (IItemHandler side : sides(level, Direction.DOWN)) {
            for (int slot = 0; slot < side.getSlots() && this.expected > 0 && ItemCounts.total(this.out) < FULL; slot++) {
                if (ItemStack.isSameItemSameComponents(side.getStackInSlot(slot), pattern.result())) {
                    ItemStack stack = side.extractItem(slot, this.expected, false);
                    if (!stack.isEmpty()) {
                        made(level, stack);
                    }
                }
            }
        }
    }

    /** What nobody waits for goes to a store, if there is one: empty buckets, one plank too many, or the ingredients for an order that was cancelled. */
    private void tidy(ServerLevel level) {
        if (this.tasks.isEmpty() && wants().isEmpty() && !this.in.isEmpty()) {
            this.in.object2IntEntrySet().forEach(entry -> ItemCounts.add(this.out, entry.getKey(), entry.getIntValue()));
            this.in.clear();
            setChanged();
        }
        PipeNetwork network = this.out.isEmpty() ? null : network(level);
        Object2IntMap<ItemStack> reserved = network == null ? null : network.reserved();
        for (Map.Entry<ItemStack, Integer> entry : network == null ? Set.<Map.Entry<ItemStack, Integer>>of() : Map.copyOf(this.out).entrySet()) {
            BlockPos store = reserved.getInt(entry.getKey()) > 0 ? null : network.store(this.worldPosition, entry.getKey());
            if (store != null) {
                dispatch(level, take(level, entry.getKey(), entry.getKey().getMaxStackSize(), Set.of()), store);
            }
        }
    }

    @Override
    void offer(ServerLevel level, Object2IntMap<ItemStack> to, Set<BlockPos> places) {
        this.out.object2IntEntrySet().forEach(entry -> ItemCounts.add(to, entry.getKey(), entry.getIntValue()));
    }

    @Override
    ItemStack take(ServerLevel level, ItemStack kind, int most, Set<BlockPos> not) {
        int count = Math.min(most, this.out.getInt(kind));
        if (count <= 0) {
            return ItemStack.EMPTY;
        }
        ItemCounts.add(this.out, kind, -count);
        setChanged();
        return kind.copyWithCount(count);
    }

    @Override
    public void panel(Panel panel) {
        panel.counted(this.needs, Component.translatable("gui.rttc.crafting_pipe.needs")).counted(this.makes, Component.translatable("gui.rttc.crafting_pipe.makes"));
    }

    @Override
    public Component describe() {
        if (!(this.level instanceof ServerLevel server) || machine(server) == null) {
            return text("no_machine");
        }
        Pattern pattern = pattern(server);
        if (pattern == null) {
            return text("nothing");
        }
        int making = making(pattern.result());
        return making == 0 ? text("makes", pattern.result().getHoverName()) : wants().isEmpty() || this.expected > 0 ? text("making", making, pattern.result().getHoverName())
                : text("waits", wants().getFirst().left, wants().getFirst().kind.getHoverName());
    }

    @Override
    void dropContents() {
        super.dropContents();
        for (Object2IntMap<ItemStack> all : List.of(this.in, this.out)) {
            all.object2IntEntrySet().forEach(entry -> {
                for (int left = entry.getIntValue(); left > 0; left -= entry.getKey().getMaxStackSize()) {
                    Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), entry.getKey().copyWithCount(Math.min(left, entry.getKey().getMaxStackSize())));
                }
            });
            all.clear();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("needs", this.needs.serializeNBT(registries));
        tag.put("makes", this.makes.serializeNBT(registries));
        tag.put("in", ItemCounts.save(this.in, registries));
        tag.put("out", ItemCounts.save(this.out, registries));
        tag.putInt("expected", this.expected);
        ListTag list = new ListTag();
        for (Task task : this.tasks) {
            CompoundTag entry = new CompoundTag();
            entry.putLong("order", task.order);
            entry.putInt("crafts", task.crafts);
            list.add(entry);
        }
        tag.put("tasks", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (!tag.contains("needs")) { // not in what clients are sent
            return;
        }
        this.needs.deserializeNBT(registries, tag.getCompound("needs"));
        this.makes.deserializeNBT(registries, tag.getCompound("makes"));
        ItemCounts.load(tag.getList("in", Tag.TAG_COMPOUND), registries, this.in);
        ItemCounts.load(tag.getList("out", Tag.TAG_COMPOUND), registries, this.out);
        this.expected = tag.getInt("expected");
        this.lastResult = this.level == null ? 0 : this.level.getGameTime();
        this.tasks.clear();
        for (Tag t : tag.getList("tasks", Tag.TAG_COMPOUND)) {
            this.tasks.add(new Task(((CompoundTag) t).getLong("order"), ((CompoundTag) t).getInt("crafts")));
        }
    }
}
