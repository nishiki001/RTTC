package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.content.cover.PipeCovers;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;
import io.github.nishiki001.rttc.content.gauge.Reading;
import net.minecraft.network.chat.Component;

/**
 * Items go into an inventory next to the pipe if one has room, otherwise on to another pipe, and back only from a dead end, after a wait
 * that gets longer each time: a full line would keep sending them to and fro otherwise. Without any way they wait. An item is always in exactly one place: it leaves here in the same call in which the next one takes it. Players are only
 * told when an item gets a new way; in between, the client moves it by itself.
 * What has an address, see {@link StationPipeBlock}, goes there by the shortest way and past every inventory.
 */
public class ItemPipeBlockEntity extends BlockEntity implements Reading.Source {
    /** Stacks in one pipe. */
    public static final int CAPACITY = 8;
    private static final int RETRY_INTERVAL = 8;
    private static final int MAX_BACKOFF = 4; // doublings, so 128 ticks
    /** Items a minute, for a gauge that is all the way up. */
    private static final int BUSY = 1200;

    protected final Neighbours<IItemHandler> inventories = new Neighbours<>(this, Capabilities.ItemHandler.BLOCK);
    private final List<PipeItem> items = new ArrayList<>();
    /** Of a tin pipe: where the one left over goes next, as a number of a side. */
    private int next;
    private boolean changed;
    private long lastTick;
    @Nullable
    private PipeMeter meter;

    public ItemPipeBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.ITEM_PIPE.get(), pos, state);
    }

    protected ItemPipeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Whether such items may leave at that side. */
    protected boolean lets(Direction side, ItemStack stack) {
        return !(getBlockState().getBlock() instanceof OneWayPipeBlock) || side == getBlockState().getValue(OneWayPipeBlock.OUT);
    }

    /** Whether it takes something from that side now. */
    protected boolean canEnter(Direction side) {
        return hasRoom() && !(getBlockState().getBlock() instanceof OneWayPipeBlock && side == getBlockState().getValue(OneWayPipeBlock.OUT));
    }

    public int speed() {
        return ((ItemPipeBlock) getBlockState().getBlock()).material.speed;
    }

    public List<PipeItem> items() {
        return this.items;
    }

    protected boolean hasRoom() {
        return this.items.size() < CAPACITY;
    }

    /** Where something that comes in without an address should go, or null if that doesn't matter. */
    @Nullable
    protected BlockPos address(ServerLevel level, ItemStack stack) {
        return null;
    }

    /** Something with the address of this pipe is here. What stays in it waits, or looks for another way if its address is gone. */
    protected void arrive(ServerLevel level, PipeItem item) {
        item.goal = null; // there was another pipe here
    }

    /** Takes a whole stack, or nothing if it is full. What has an address always gets in, or two lines of it could block each other; whoever asks for it never asks for too much. */
    protected boolean accept(ServerLevel level, ItemStack stack, Direction from, int turns, @Nullable BlockPos goal) {
        if (goal == null && !hasRoom()) {
            return false;
        }
        if (this.meter != null) {
            this.meter.add(level.getGameTime(), stack.getCount());
        }
        PipeItem item = new PipeItem(stack, from, turns);
        item.goal = goal == null ? address(level, stack) : goal;
        item.to = item.goal == null ? findWay(level, item, false) : wayToGoal(level, item);
        this.items.add(item);
        this.changed = true;
        level.blockEntityChanged(this.worldPosition);
        if (this.lastTick == level.getGameTime()) {
            sync(level); // its own turn is over, and the item would be gone for a tick
        }
        return true;
    }

    /** It counts from the first time that a gauge or a board asks. */
    @Override
    public Reading reading() {
        if (this.meter == null) {
            this.meter = new PipeMeter();
        }
        int items = this.meter.minute(this.level.getGameTime());
        return new Reading(Math.min(1, items / (double) BUSY), items + "/m", Component.translatable("message.rttc.gauge.pipe", items));
    }

    void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        this.lastTick = level.getGameTime();
        for (int i = this.items.size() - 1; i >= 0; i--) {
            if (i < this.items.size()) { // an inventory may do anything when something comes in, even break this pipe
                move(level, this.items.get(i));
            }
        }
        if (this.changed && !isRemoved()) {
            level.blockEntityChanged(this.worldPosition); // saved, but nothing for comparators
            sync(level);
        }
    }

    private void sync(ServerLevel level) {
        this.changed = false;
        ClientboundBlockEntityDataPacket packet = ClientboundBlockEntityDataPacket.create(this);
        level.getChunkSource().chunkMap.getPlayers(new ChunkPos(this.worldPosition), false).forEach(p -> p.connection.send(packet));
    }

    private boolean every(ServerLevel level, int ticks) {
        return (level.getGameTime() + (this.worldPosition.hashCode() & 0xFF)) % ticks == 0;
    }

    /** One tick. */
    private void move(ServerLevel level, PipeItem item) {
        if (item.progress == PipeItem.MIDDLE) {
            if (item.to == null && !every(level, RETRY_INTERVAL)) {
                return;
            }
            if (item.goal == null) {
                item.goal = item.to == null ? address(level, item.stack) : null;
            } else if (item.goal.equals(this.worldPosition)) {
                deliver(level, item);
                return;
            }
            if (item.goal != null) {
                Direction way = wayToGoal(level, item);
                this.changed |= way != item.to;
                item.to = way;
                if (way == null) {
                    return;
                }
            } else if (!(sharesOut() && share(level, item)) && (item.to == null || !takes(level, item.to, item.stack))) { // things may have changed since it came in
                Direction way = findWay(level, item, every(level, RETRY_INTERVAL << Math.min(item.turns, MAX_BACKOFF)));
                this.changed |= way != item.to;
                item.to = way;
                if (way == null) {
                    return;
                }
                item.turns += way == item.from ? 1 : 0;
            }
        }
        item.advance(speed());
        if (item.progress < PipeItem.END) {
            return;
        }
        this.items.remove(item); // first, so that it can't be in two places
        this.changed = true;
        ItemPipeBlockEntity pipe = pipe(level, item.to);
        IItemHandler inventory = pipe == null && item.goal == null ? this.inventories.at(level, item.to) : null;
        if (pipe != null && pipe.accept(level, item.stack, item.to.getOpposite(), item.turns, item.goal)) {
            return;
        }
        if (inventory != null) {
            item.stack = ItemHandlerHelper.insertItemStacked(inventory, item.stack, false);
        }
        if (item.stack.isEmpty()) {
            return;
        }
        if (isRemoved()) {
            Block.popResource(level, this.worldPosition, item.stack);
            return;
        }
        item.refused = pipe == null;
        item.from = item.to; // turns round
        item.progress = 0;
        item.to = item.goal == null ? findWay(level, item, false) : wayToGoal(level, item);
        this.items.add(item);
    }

    private void deliver(ServerLevel level, PipeItem item) {
        int before = item.stack.getCount();
        this.items.remove(item);
        arrive(level, item);
        this.changed |= item.goal == null || item.stack.getCount() != before;
        if (item.stack.isEmpty()) {
            return;
        }
        if (isRemoved()) {
            Block.popResource(level, this.worldPosition, item.stack);
        } else {
            this.items.add(item);
        }
    }

    /** The next side, or null while it has to wait. Without any way it gets the address of a store, or none. */
    @Nullable
    private Direction wayToGoal(ServerLevel level, PipeItem item) {
        PipeNetwork network = item.goal.equals(this.worldPosition) ? null : PipeNetworks.at(level, this.worldPosition);
        if (network == null) {
            return null;
        }
        Direction way = network.next(this.worldPosition, item.goal);
        if (way == null && network.isComplete()) {
            item.goal = network.store(this.worldPosition, item.stack);
        }
        return way == null || pipe(level, way) == null ? null : way;
    }

    private boolean sharesOut() {
        return ((ItemPipeBlock) getBlockState().getBlock()).material == PipeMaterial.TIN;
    }

    /** Splits it into equal parts for all other sides that take it, inventories and pipes alike. What is left over goes round. Returns whether there is such a side. */
    private boolean share(ServerLevel level, PipeItem item) {
        Direction[] sides = Direction.values();
        List<Direction> ways = new ArrayList<>(sides.length);
        for (int i = 0; i < sides.length; i++) {
            Direction side = sides[(this.next + i) % sides.length];
            if (side != item.from && takes(level, side, item.stack)) {
                ways.add(side);
            }
        }
        if (ways.isEmpty()) {
            return false;
        }
        ItemStack all = item.stack;
        int each = all.getCount() / ways.size(), over = all.getCount() % ways.size();
        for (int i = 0; i < ways.size() && (each > 0 || i < over); i++) {
            PipeItem part = i == 0 ? item : new PipeItem(all, item.from, item.turns);
            part.stack = all.copyWithCount(each + (i < over ? 1 : 0));
            part.to = ways.get(i);
            if (i > 0) {
                part.progress = PipeItem.MIDDLE;
                part.advance(speed()); // on its way, or it would be split again
                this.items.add(part);
            }
        }
        if (over > 0) {
            this.next = (ways.get(over - 1).ordinal() + 1) % sides.length;
        }
        this.changed = true;
        return true;
    }

    /** One of the inventories that have room for some of it, or else one of the pipes. Back only if there is nothing else, into a pipe if allowed. */
    @Nullable
    private Direction findWay(ServerLevel level, PipeItem item, boolean backIntoPipe) {
        Direction inventory = null, pipe = null;
        int inventories = 0, pipes = 0;
        for (Direction side : Direction.values()) {
            if (side == item.from || !takes(level, side, item.stack)) {
                continue;
            }
            if (pipe(level, side) != null) { // each with the same chance
                pipe = level.random.nextInt(++pipes) == 0 ? side : pipe;
            } else {
                inventory = level.random.nextInt(++inventories) == 0 ? side : inventory;
            }
        }
        if (inventory != null || pipe != null) {
            return inventory != null ? inventory : pipe;
        }
        return (pipe(level, item.from) != null ? backIntoPipe : item.refused) && takes(level, item.from, item.stack) ? item.from : null;
    }

    protected boolean takes(ServerLevel level, Direction side, ItemStack stack) {
        if (!ItemPipeBlock.isConnected(getBlockState(), side) || !lets(side, stack)) {
            return false;
        }
        ItemPipeBlockEntity pipe = pipe(level, side);
        if (pipe != null) {
            return pipe.canEnter(side.getOpposite());
        }
        IItemHandler inventory = this.inventories.at(level, side);
        return inventory != null && ItemHandlerHelper.insertItemStacked(inventory, stack.copy(), true).getCount() < stack.getCount();
    }

    @Nullable
    protected ItemPipeBlockEntity pipe(ServerLevel level, Direction side) {
        BlockPos pos = this.worldPosition.relative(side);
        LevelChunk chunk = KineticNetworks.loadedChunk(level, pos);
        return chunk != null && level.shouldTickBlocksAt(pos) && chunk.getBlockState(pos).getBlock() instanceof ItemPipeBlock && chunk.getBlockEntity(pos) instanceof ItemPipeBlockEntity pipe
                ? pipe : null;
    }

    /** For hoppers and machines, which can only put things in. */
    @Nullable
    public IItemHandler entrance(@Nullable Direction side) {
        return side == null || PipeCovers.isClosed(this.level, this.worldPosition, side) ? null : new IItemHandler() {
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
                if (stack.isEmpty() || !(level instanceof ServerLevel server) || !canEnter(side) || isRemoved()
                        || !server.shouldTickBlocksAt(worldPosition)) { // where it stands still, it would only fill up
                    return stack;
                }
                int taken = Math.min(stack.getCount(), stack.getMaxStackSize()); // more couldn't be saved
                if (!simulate) {
                    accept(server, stack.copyWithCount(taken), side, 0, null);
                }
                return stack.copyWithCount(stack.getCount() - taken);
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
        };
    }

    void dropContents() {
        this.items.forEach(i -> Block.popResource(this.level, this.worldPosition, i.stack));
        this.items.clear();
    }

    void clientTick() {
        for (PipeItem item : this.items) {
            item.advance(speed());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        saveItems(tag, registries);
        if (this.next != 0) {
            tag.putInt("next", this.next);
        }
    }

    private void saveItems(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        this.items.forEach(i -> list.add(i.save(registries)));
        tag.put("items", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.next = tag.getInt("next");
        this.items.clear();
        for (Tag entry : tag.getList("items", Tag.TAG_COMPOUND)) {
            CompoundTag item = (CompoundTag) entry;
            ItemStack.parse(registries, item.getCompound("stack")).ifPresent(s -> this.items.add(PipeItem.load(s, item)));
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveItems(tag, registries);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
