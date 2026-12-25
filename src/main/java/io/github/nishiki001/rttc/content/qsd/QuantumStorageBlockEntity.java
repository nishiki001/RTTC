package io.github.nishiki001.rttc.content.qsd;

import io.github.nishiki001.rttc.content.desk.Stock;
import io.github.nishiki001.rttc.content.workbench.WorkbenchBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.electric.EnergyHatchBlockEntity;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.HatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockSizes;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import it.unimi.dsi.fastutil.HashCommon;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

/** Finds what is in its cube every few seconds, and twice a second lets the ports work. What it holds is in a {@link QuantumStore}. */
public class QuantumStorageBlockEntity extends BlockEntity implements HatchedMultiblock, ElectricBlock.Ticking, Described {
    /** What each storage unit has room for. */
    public static final int ITEMS = 8192, KINDS = 64;
    /** For its ports, in W. Hands always work. */
    public static final int WATTS = 5000;
    /** The most that one can order at once, and crafts that one workbench may have before it. */
    public static final int MOST = 10_000;
    static final int AHEAD = 16;
    static final int WORK = 10;
    private static final int LOOK = 40;
    /** Looks from one check of what it should keep to the next. */
    private static final int CHECK = 3;

    /** A terminal without a whole cube. */
    static final Stock NOTHING = new Stock() {
        @Override
        public Object2IntMap<ItemStack> counts() {
            return Object2IntMaps.emptyMap();
        }

        @Override
        public ItemStack take(ItemStack kind, int most) {
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack put(ItemStack stack) {
            return stack.copy();
        }
    };

    private final EnergyStore energy = new EnergyStore(2 * WATTS, WATTS / 20.0);
    private final MultiblockSizes size = new MultiblockSizes(QuantumStorageBlock.SIZES);
    private final IItemHandler inlet = new Inlet();
    @Nullable
    private UUID id;
    @Nullable
    private MultiblockPattern.Status status;
    private int units;
    private final List<BlockPos> hatches = new ArrayList<>(), exports = new ArrayList<>(), crafters = new ArrayList<>();
    @Nullable
    private CraftingJob job;
    /** How many of a kind there should always be. Only what its ports can make. */
    private final Object2IntMap<ItemStack> kept = new Object2IntOpenCustomHashMap<>(ItemStackLinkedSet.TYPE_AND_TAG);
    private int untilCheck;

    public QuantumStorageBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.QUANTUM_STORAGE.get(), pos, state);
    }

    /** Its contents, or null if a copy of it has them already. */
    @Nullable
    QuantumStore store(ServerLevel level) {
        if (this.id == null) {
            this.id = UUID.randomUUID();
            setChanged();
        }
        QuantumStore store = QuantumStore.of(level.getServer(), this.id);
        GlobalPos here = GlobalPos.of(level.dimension(), this.worldPosition), owner = store.owner();
        if (here.equals(owner)) {
            return store;
        }
        if (owner != null) {
            ServerLevel there = level.getServer().getLevel(owner.dimension());
            LevelChunk chunk = there == null ? null : BlockNetworks.loadedChunk(there, owner.pos());
            if (there != null && (chunk == null || chunk.getBlockEntity(owner.pos()) instanceof QuantumStorageBlockEntity other && this.id.equals(other.id))) {
                return null;
            }
        }
        store.setOwner(here);
        return store;
    }

    /** The block is gone; whoever places the item may open it. */
    void leave(ServerLevel level) {
        QuantumStore store = this.id == null ? null : store(level);
        if (store != null) {
            store.setOwner(null);
        }
    }

    private Direction facing() {
        return getBlockState().getValue(QuantumStorageBlock.FACING);
    }

    private void look(ServerLevel level) {
        this.status = this.size.look(level, this.worldPosition, facing());
        if (this.status == MultiblockPattern.Status.UNLOADED) {
            return; // what was there is still there
        }
        this.units = 0;
        this.hatches.clear();
        this.exports.clear();
        this.crafters.clear();
        if (this.status != MultiblockPattern.Status.FORMED) {
            return;
        }
        this.size.pattern().forEach(this.worldPosition, facing(), (pos, part) -> {
            if (!part.optional()) {
                return;
            }
            BlockState state = level.getBlockState(pos);
            if (state.is(ModBlocks.STORAGE_UNIT)) {
                this.units++;
            } else if (state.hasBlockEntity()) {
                BlockEntity entity = level.getBlockEntity(pos);
                if (entity instanceof HatchBlockEntity<?> hatch) {
                    hatch.claim(level, this.worldPosition);
                } else if (entity instanceof EnergyHatchBlockEntity) {
                    this.hatches.add(pos);
                } else if (entity instanceof ExportPortBlockEntity) {
                    this.exports.add(pos);
                } else if (entity instanceof CraftingPortBlockEntity) {
                    this.crafters.add(pos);
                }
            }
        });
    }

    /** Of its contents, or null if it can't open them. */
    @Nullable
    UUID id(ServerLevel level) {
        return store(level) == null ? null : this.id;
    }

    boolean isWhole(ServerLevel level) {
        if (this.status == null) {
            look(level);
        }
        return this.status == MultiblockPattern.Status.FORMED;
    }

    private int put(QuantumStore store, ItemStack stack) {
        return store.put(stack, this.units * ITEMS, this.units * KINDS);
    }

    @Override
    public void serverTick() {
        int time = Math.floorMod(this.level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()), LOOK);
        if (time % WORK != 0) {
            return;
        }
        ServerLevel level = (ServerLevel) this.level;
        if (time == 0) {
            look(level);
        }
        QuantumStore store = isWhole(level) ? store(level) : null;
        if (store != null) {
            store.setUnits(this.units);
        }
        boolean powered = store != null && draw(level);
        if (powered) {
            for (BlockPos pos : this.exports) {
                if (level.getBlockEntity(pos) instanceof ExportPortBlockEntity port) {
                    port.export(level, this, store, out(pos));
                }
            }
            if (this.job != null) {
                work(level, store, this.job);
            } else if (time == 0 && !this.kept.isEmpty() && --this.untilCheck < 0) {
                this.untilCheck = CHECK;
                refill(level, store);
            }
            for (BlockPos pos : this.crafters) {
                if (level.getBlockEntity(pos) instanceof CraftingPortBlockEntity port) {
                    port.send(level, out(pos));
                }
            }
        }
        if (getBlockState().getValue(QuantumStorageBlock.LIT) != powered) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(QuantumStorageBlock.LIT, powered));
        }
    }

    private boolean draw(ServerLevel level) {
        for (BlockPos pos : this.hatches) {
            if (level.getBlockEntity(pos) instanceof EnergyHatchBlockEntity hatch) {
                hatch.empty(this.energy);
            }
        }
        double price = WATTS * WORK / 20.0;
        if (this.energy.energy() < price) {
            return false;
        }
        this.energy.use(price);
        setChanged();
        return true;
    }

    /** Away from the cube. Hatches and ports are never on its edges, so there is only one such side. */
    private Direction out(BlockPos port) {
        int edge = QuantumStorageBlock.EDGES.get(this.size.current()), radius = edge / 2;
        BlockPos from = port.subtract(QuantumStorageBlock.bottom(getBlockState(), this.worldPosition, edge).above(radius));
        return Math.abs(from.getX()) == radius ? from.getX() > 0 ? Direction.EAST : Direction.WEST : Math.abs(from.getY()) == radius ? from.getY() > 0 ? Direction.UP : Direction.DOWN
                : from.getZ() > 0 ? Direction.SOUTH : Direction.NORTH;
    }

    /** What the workbenches at its ports make. */
    private Map<BlockPos, WorkbenchBlockEntity.Pattern> patterns(ServerLevel level) {
        Map<BlockPos, WorkbenchBlockEntity.Pattern> patterns = new LinkedHashMap<>();
        for (BlockPos pos : this.crafters) {
            WorkbenchBlockEntity.Pattern pattern = level.getBlockEntity(pos) instanceof CraftingPortBlockEntity port ? port.pattern(level) : null;
            if (pattern != null) {
                patterns.put(pos, pattern);
            }
        }
        return patterns;
    }

    /** Sends off what is there for each step, some crafts at once. */
    private void work(ServerLevel level, QuantumStore store, CraftingJob job) {
        if (job.isDone()) {
            this.job = null;
            setChanged();
            return;
        }
        for (CraftingJob.Step step : job.steps) {
            if (step.sent >= step.crafts || !(level.getBlockEntity(step.port) instanceof CraftingPortBlockEntity port) || !port.isEmpty()) {
                continue;
            }
            WorkbenchBlockEntity.Pattern pattern = port.pattern(level);
            if (pattern == null || !ItemStack.isSameItemSameComponents(pattern.result(), step.result) || pattern.result().getCount() != step.result.getCount()) {
                continue; // it waits until the workbench is as it was, or somebody cancels it
            }
            int crafts = Math.min(step.crafts - step.sent, AHEAD - step.open());
            for (ItemStack need : pattern.needs()) {
                crafts = Math.min(crafts, Math.min(need.getMaxStackSize() - step.open(), Math.min(need.getMaxStackSize(), store.count(need)) / need.getCount()));
            }
            if (crafts <= 0) {
                continue;
            }
            List<ItemStack> load = new ArrayList<>();
            for (ItemStack need : pattern.needs()) {
                load.add(need.copyWithCount(store.take(need, need.getCount() * crafts)));
            }
            port.load(load);
            step.sent += crafts;
            setChanged();
        }
    }

    /**
     * Orders the first kind that there is too little of and that can be made. What is kept itself is only used beyond its own number, or ingots and blocks of them would become each
     * other for ever.
     */
    private void refill(ServerLevel level, QuantumStore store) {
        Object2IntMap<ItemStack> free = null;
        Map<BlockPos, WorkbenchBlockEntity.Pattern> patterns = null;
        for (Object2IntMap.Entry<ItemStack> entry : this.kept.object2IntEntrySet()) {
            int wanted = entry.getIntValue() - store.count(entry.getKey());
            if (wanted <= 0) {
                continue;
            }
            if (free == null) {
                patterns = patterns(level);
                free = new Object2IntOpenCustomHashMap<>(store.counts(), ItemStackLinkedSet.TYPE_AND_TAG);
                for (Object2IntMap.Entry<ItemStack> other : this.kept.object2IntEntrySet()) {
                    free.put(other.getKey(), Math.max(0, store.count(other.getKey()) - other.getIntValue()));
                }
            }
            CraftingJob next = CraftingJob.plan(entry.getKey(), wanted, true, free, patterns, new Object2IntOpenCustomHashMap<>(ItemStackLinkedSet.TYPE_AND_TAG));
            if (next != null) {
                this.job = next;
                setChanged();
                return;
            }
        }
    }

    /** What hasn't left yet goes back, and the rest comes in as if nobody had ordered it. */
    private void cancel(ServerLevel level, QuantumStore store) {
        for (CraftingJob.Step step : this.job.steps) {
            if (level.getBlockEntity(step.port) instanceof CraftingPortBlockEntity port) {
                for (int slot = 0; slot < PortBlockEntity.SLOTS; slot++) {
                    ItemStack stack = port.items.getStackInSlot(slot);
                    port.items.setStackInSlot(slot, stack.copyWithCount(stack.getCount() - put(store, stack)));
                }
            }
        }
        this.job = null;
        setChanged();
    }

    /** For whoever has its screen open. */
    Stock stock(ServerLevel level) {
        QuantumStore store = isWhole(level) ? store(level) : null;
        return store == null ? NOTHING : new Contents(level, store);
    }

    /** From anywhere in the same world. While its chunk isn't loaded, one can put in and take out, but it makes nothing. Null if it stands nowhere, or in another world. */
    @Nullable
    static Stock stock(ServerLevel level, UUID id) {
        QuantumStore store = QuantumStore.of(level.getServer(), id);
        GlobalPos owner = store.owner();
        if (owner == null || owner.dimension() != level.dimension()) {
            return null;
        }
        LevelChunk chunk = BlockNetworks.loadedChunk(level, owner.pos());
        return chunk == null ? new Shelves(store) : chunk.getBlockEntity(owner.pos()) instanceof QuantumStorageBlockEntity storage ? storage.stock(level) : null;
    }

    @Nullable
    CraftingJob job() {
        return this.job;
    }

    /** Only what is in it. */
    private static class Shelves implements Stock {
        final QuantumStore store;

        Shelves(QuantumStore store) {
            this.store = store;
        }

        @Override
        public Object2IntMap<ItemStack> counts() {
            return this.store.counts();
        }

        @Override
        public ItemStack take(ItemStack kind, int most) {
            int taken = this.store.take(kind, Math.min(most, kind.getMaxStackSize()));
            return taken == 0 ? ItemStack.EMPTY : kind.copyWithCount(taken);
        }

        @Override
        public ItemStack put(ItemStack stack) {
            return stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - this.store.put(stack, this.store.units() * ITEMS, this.store.units() * KINDS));
        }
    }

    /** And what can be made. */
    private final class Contents extends Shelves {
        private final ServerLevel level;

        Contents(ServerLevel level, QuantumStore store) {
            super(store);
            store.setUnits(QuantumStorageBlockEntity.this.units);
            this.level = level;
        }

        @Override
        public Object2IntMap<ItemStack> orderable() {
            Object2IntMap<ItemStack> kinds = new Object2IntOpenCustomHashMap<>(ItemStackLinkedSet.TYPE_AND_TAG);
            for (WorkbenchBlockEntity.Pattern pattern : patterns(this.level).values()) {
                kinds.put(pattern.result().copyWithCount(1), kept.getInt(pattern.result()));
            }
            return kinds;
        }

        @Override
        public void keep(ItemStack kind, int amount) {
            if (amount <= 0) {
                kept.removeInt(kind);
            } else if (orderable().containsKey(kind)) {
                kept.put(kind.copyWithCount(1), Math.min(amount, MOST));
            }
            setChanged();
        }

        @Override
        public Component order(ItemStack kind, int amount) {
            String key = "message.rttc.quantum_storage.";
            if (job != null && !job.automatic) {
                return Component.translatable(key + "busy");
            }
            Object2IntMap<ItemStack> missing = new Object2IntOpenCustomHashMap<>(ItemStackLinkedSet.TYPE_AND_TAG);
            CraftingJob next = CraftingJob.plan(kind, Math.clamp(amount, 1, MOST), false, this.store.counts(), patterns(this.level), missing);
            if (next == null) {
                return Component.translatable(key + "missing", missing.object2IntEntrySet().stream().limit(3).map(e -> e.getIntValue() + " " + e.getKey().getHoverName().getString())
                        .collect(Collectors.joining(", ")));
            }
            if (job != null) {
                cancel(this.level, this.store);
            }
            job = next;
            setChanged();
            return null;
        }

        /** One that it began by itself would begin again at once, so then it doesn't keep that any more. */
        @Override
        public void cancelOrder() {
            if (job != null) {
                if (job.automatic) {
                    kept.removeInt(job.kind);
                }
                cancel(this.level, this.store);
            }
        }

        @Nullable
        @Override
        public Component order() {
            return job == null ? null : Component.translatable("message.rttc.quantum_storage." + (job.automatic ? "keeping" : "making"), job.made(), job.amount, job.kind.getHoverName());
        }
    }

    /** What pipes see at an item hatch: one slot that takes everything there is room for. */
    private final class Inlet implements IItemHandler {
        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty() || !(level instanceof ServerLevel server) || !getBlockState().getValue(QuantumStorageBlock.LIT) || !isWhole(server)) {
                return stack;
            }
            QuantumStore store = store(server);
            if (store == null) {
                return stack;
            }
            int taken = simulate ? store.room(stack, units * ITEMS, units * KINDS) : put(store, stack);
            if (!simulate && taken > 0 && job != null) {
                job.receive(stack, taken);
                setChanged();
            }
            return taken == 0 ? stack : stack.copyWithCount(stack.getCount() - taken);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return Item.ABSOLUTE_MAX_STACK_SIZE;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return true;
        }
    }

    @Nullable
    @Override
    public IItemHandler itemsBehind(BlockPos hatch) {
        return this.size.pattern().isWall(this.worldPosition, facing(), hatch) ? this.inlet : null;
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return null;
    }

    @Override
    public Component describe() {
        String key = "message.rttc.quantum_storage.";
        QuantumStore store = this.level instanceof ServerLevel server ? store(server) : null;
        if (store == null) {
            return Component.translatable(key + "elsewhere");
        }
        if (this.units == 0) {
            return Component.translatable(key + "no_units");
        }
        return Component.translatable(key + (getBlockState().getValue(QuantumStorageBlock.LIT) ? "holds" : "no_power"), store.total(), this.units * ITEMS, store.kinds(), this.units * KINDS);
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        this.id = input.get(ModDataComponents.QUANTUM_STORE);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(ModDataComponents.QUANTUM_STORE, this.id);
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove("id_of_store");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.energy.save(tag);
        tag.putInt("size", this.size.current());
        tag.putInt("units", this.units);
        if (this.id != null) {
            tag.putUUID("id_of_store", this.id);
        }
        if (this.job != null) {
            tag.put("job", this.job.save(registries));
        }
        tag.put("kept", ItemCounts.save(this.kept, registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.energy.load(tag);
        this.size.setCurrent(tag.getInt("size"));
        this.units = tag.getInt("units");
        this.id = tag.hasUUID("id_of_store") ? tag.getUUID("id_of_store") : null;
        this.kept.clear();
        ItemCounts.load(tag.getList("kept", Tag.TAG_COMPOUND), registries, this.kept::put);
        this.job = tag.contains("job") ? CraftingJob.load(tag.getCompound("job"), registries) : null;
    }
}
