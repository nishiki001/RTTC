package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.network.BlockNetwork;
import io.github.nishiki001.rttc.network.BlockNetworks;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/** Connected item pipes: the shortest way to each {@link StationPipeBlock}, and what is on its way to them. */
final class PipeNetwork extends BlockNetwork {
    private static final int MOST = 2048, SIDES = Direction.values().length;
    private static final byte NONE = -1;

    private final Set<BlockPos> stations = new LinkedHashSet<>();
    private final Long2IntMap numbers = new Long2IntOpenHashMap();
    /** For each part and each of its sides, the number of the part that can send something in there, or -1. Null until somebody asks for a way. */
    @Nullable
    private int[] senders;
    /** For each station, the side at which each part sends on what goes there. */
    private final Map<BlockPos, byte[]> ways = new HashMap<>();
    private Map<BlockPos, Object2IntMap<ItemStack>> underWay = Map.of();
    private long counted = Long.MIN_VALUE;

    PipeNetwork(PipeNetworks owner, ServerLevel level) {
        super(owner, level);
    }

    @Override
    protected int most() {
        return MOST;
    }

    @Override
    protected boolean connects(BlockState part, Direction side) {
        return PipeShapeBlock.isConnected(part, side);
    }

    @Override
    protected void found(BlockPos pos, BlockState part) {
        if (part.getBlock() instanceof StationPipeBlock) {
            this.stations.add(pos);
        }
    }

    boolean isUsable() {
        return isValid();
    }

    /** The next side on the way from this pipe to that station, or null if there is none. */
    @Nullable
    Direction next(BlockPos from, BlockPos station) {
        if (!this.stations.contains(station)) {
            return null;
        }
        byte[] way = this.ways.computeIfAbsent(station.immutable(), this::ways);
        int part = this.numbers.get(from.asLong());
        return part < 0 || way[part] == NONE ? null : Direction.from3DDataValue(way[part]);
    }

    boolean leads(BlockPos from, BlockPos station) {
        return from.equals(station) || next(from, station) != null;
    }

    private byte[] ways(BlockPos station) {
        int[] senders = senders();
        byte[] way = new byte[size()];
        Arrays.fill(way, NONE);
        int[] open = new int[size()];
        int start = this.numbers.get(station.asLong()), end = 1;
        open[0] = start;
        for (int i = 0; i < end; i++) {
            for (Direction side : Direction.values()) {
                int sender = senders[open[i] * SIDES + side.get3DDataValue()];
                if (sender >= 0 && sender != start && way[sender] == NONE) {
                    way[sender] = (byte) side.getOpposite().get3DDataValue();
                    open[end++] = sender;
                }
            }
        }
        return way;
    }

    private int[] senders() {
        if (this.senders != null) {
            return this.senders;
        }
        this.numbers.defaultReturnValue(-1);
        for (int i = 0; i < size(); i++) {
            this.numbers.put(this.parts.getLong(i), i);
        }
        this.senders = new int[size() * SIDES];
        Arrays.fill(this.senders, -1);
        for (int i = 0; i < size(); i++) {
            BlockPos pos = BlockPos.of(this.parts.getLong(i));
            BlockState part = loadedState(pos);
            for (Direction side : Direction.values()) {
                BlockPos next = pos.relative(side);
                int sender = part != null && letsIn(part, side) ? this.numbers.get(next.asLong()) : -1;
                if (sender >= 0 && loadedState(next) instanceof BlockState there && letsOut(there, side.getOpposite())) {
                    this.senders[i * SIDES + side.get3DDataValue()] = sender;
                }
            }
        }
        return this.senders;
    }

    private static boolean letsIn(BlockState pipe, Direction side) {
        return PipeShapeBlock.isConnected(pipe, side) && !(pipe.getBlock() instanceof ExtractorPipeBlock) && !(pipe.getBlock() instanceof OneWayPipeBlock && pipe.getValue(OneWayPipeBlock.OUT) == side);
    }

    private static boolean letsOut(BlockState pipe, Direction side) {
        return PipeShapeBlock.isConnected(pipe, side) && !(pipe.getBlock() instanceof OneWayPipeBlock && pipe.getValue(OneWayPipeBlock.OUT) != side);
    }

    @Nullable
    private ItemPipeBlockEntity pipe(BlockPos pos) {
        LevelChunk chunk = BlockNetworks.loadedChunk(this.level, pos);
        return chunk != null && chunk.getBlockEntity(pos) instanceof ItemPipeBlockEntity pipe ? pipe : null;
    }

    <T extends StationPipeBlockEntity> List<T> stations(Class<T> type) {
        List<T> found = new ArrayList<>();
        for (BlockPos pos : this.stations) {
            ItemPipeBlockEntity pipe = pipe(pos);
            if (type.isInstance(pipe)) {
                found.add(type.cast(pipe));
            }
        }
        return found;
    }

    /** What is in the pipes with the address of that station: counted, not remembered, so whatever happens to it, this is true. Once a tick. */
    Object2IntMap<ItemStack> underWay(BlockPos station) {
        if (this.counted != this.level.getGameTime()) {
            this.counted = this.level.getGameTime();
            this.underWay = new HashMap<>();
            for (int i = 0; i < size(); i++) {
                ItemPipeBlockEntity pipe = pipe(BlockPos.of(this.parts.getLong(i)));
                if (pipe != null) {
                    for (PipeItem item : pipe.items()) {
                        if (item.goal != null) {
                            count(item.goal, item.stack);
                        }
                    }
                }
            }
        }
        return this.underWay.getOrDefault(station, Object2IntMaps.emptyMap());
    }

    private void count(BlockPos station, ItemStack stack) {
        ItemCounts.add(this.underWay.computeIfAbsent(station, s -> ItemCounts.create()), stack, stack.getCount());
    }

    /** What can be had, without what lies in the inventories at that station itself. */
    Object2IntMap<ItemStack> stock(StationPipeBlockEntity station) {
        Object2IntMap<ItemStack> stock = ItemCounts.create();
        Set<BlockPos> seen = new HashSet<>(station.touches());
        for (StationPipeBlockEntity other : stations(StationPipeBlockEntity.class)) {
            if (other != station && leads(other.getBlockPos(), station.getBlockPos())) {
                other.offer(this.level, stock, seen);
            }
        }
        return stock;
    }

    /** What stations still wait for and isn't on its way yet. */
    Object2IntMap<ItemStack> reserved() {
        Object2IntMap<ItemStack> reserved = ItemCounts.create();
        for (ConsumerPipeBlockEntity station : stations(ConsumerPipeBlockEntity.class)) {
            Object2IntMap<ItemStack> way = underWay(station.getBlockPos());
            station.waitingFor().object2IntEntrySet().forEach(entry -> ItemCounts.add(reserved, entry.getKey(), Math.max(0, entry.getIntValue() - way.getInt(entry.getKey()))));
        }
        return reserved;
    }

    /** How many are being made. */
    int making(ItemStack kind) {
        return stations(CraftingPipeBlockEntity.class).stream().mapToInt(pipe -> pipe.making(kind)).sum();
    }

    /** Sends up to that many from somewhere to that station, and returns how many. */
    int send(ItemStack kind, int most, StationPipeBlockEntity to) {
        Set<BlockPos> not = to.touches();
        for (StationPipeBlockEntity from : stations(StationPipeBlockEntity.class)) {
            if (from == to || !leads(from.getBlockPos(), to.getBlockPos())) {
                continue;
            }
            ItemStack stack = from.take(this.level, kind, Math.min(most, kind.getMaxStackSize()), not);
            if (!stack.isEmpty()) {
                from.dispatch(this.level, stack, to.getBlockPos());
                if (this.counted == this.level.getGameTime()) {
                    count(to.getBlockPos(), stack);
                }
                return stack.getCount();
            }
        }
        return 0;
    }

    /** Where something without an address goes: to a store that has some of it, or else to any that has room. */
    @Nullable
    BlockPos store(BlockPos from, ItemStack stack) {
        BlockPos any = null;
        for (StorePipeBlockEntity store : stations(StorePipeBlockEntity.class)) {
            if (store.isOpen() && leads(from, store.getBlockPos()) && store.room(this.level, stack, 1) > 0) {
                if (store.holds(this.level, stack)) {
                    return store.getBlockPos();
                }
                any = any == null ? store.getBlockPos() : any;
            }
        }
        return any;
    }

    /** Nobody waits for what belongs to that order any more. What is on its way arrives as usual. */
    void cancel(long order) {
        stations(ConsumerPipeBlockEntity.class).forEach(pipe -> pipe.forget(order));
    }
}
