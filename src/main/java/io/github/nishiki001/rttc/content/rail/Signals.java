package io.github.nishiki001.rttc.content.rail;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.nishiki001.rttc.network.BlockNetworks;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

/**
 * Which train may be on which stretch of rails between {@link SignalRailBlock}s. A stretch is looked up only when a train comes to a signal,
 * so there is nothing to keep up to date when somebody changes the rails. A long one isn't loaded from end to end, though. For that,
 * this remembers which signals trains have come from and gone to, and the stretch that each train has entered.
 */
final class Signals extends SavedData {
    private static final String FILE = "rttc_signals";
    private static final Factory<Signals> FACTORY = new Factory<>(Signals::new, Signals::load);
    private static final int MOST_RAILS = 1024;

    /** One end of a stretch: a signal, and the side of it on which the stretch is. */
    record End(BlockPos signal, Direction side) {
        static final Codec<End> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockPos.CODEC.fieldOf("signal").forGetter(End::signal), Direction.CODEC.fieldOf("side").forGetter(End::side)).apply(i, End::new));
    }

    private record Stretch(Set<BlockPos> rails, Set<End> ends) {}

    private static final Codec<Map<UUID, End>> ENTERED = Codec.unboundedMap(UUIDUtil.STRING_CODEC, End.CODEC);
    private static final Codec<List<List<End>>> LINKS = End.CODEC.listOf().listOf();

    /** Where trains have entered the stretch they are on, by one of their carts. */
    private final Map<UUID, End> entered = new HashMap<>();
    /** Ends of the same stretch. */
    private final Map<End, Set<End>> links = new HashMap<>();

    static Signals of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, FILE);
    }

    /** A train is on a signal and wants to go on that way. If no other train is there, the stretch is its own from now on. */
    boolean enter(ServerLevel level, List<AbstractMinecart> train, BlockPos signal, Direction ahead) {
        End end = new End(signal.immutable(), ahead), behind = new End(end.signal, ahead.getOpposite());
        End from = train.stream().map(c -> this.entered.get(c.getUUID())).filter(e -> e != null).findFirst().orElse(null);
        if (from != null && !from.equals(behind) && !from.signal.equals(end.signal)) {
            link(from, behind);
        }
        Stretch stretch = stretch(level, end);
        if (!isFree(level, train, stretch)) {
            return false;
        }
        train.forEach(c -> this.entered.remove(c.getUUID()));
        this.entered.put(train.getFirst().getUUID(), end);
        setDirty();
        return true;
    }

    private void link(End one, End other) {
        if (this.links.computeIfAbsent(one, e -> new HashSet<>()).add(other) | this.links.computeIfAbsent(other, e -> new HashSet<>()).add(one)) {
            setDirty();
        }
    }

    private boolean isFree(ServerLevel level, List<AbstractMinecart> train, Stretch stretch) {
        Set<UUID> own = new HashSet<>();
        train.forEach(c -> own.add(c.getUUID()));
        for (Map.Entry<UUID, End> entry : this.entered.entrySet()) {
            if (stretch.ends.contains(entry.getValue()) && !own.contains(entry.getKey())) {
                return false;
            }
        }
        return Trains.in(level).carts().noneMatch(c -> !own.contains(c.getUUID()) && stretch.rails.contains(c.getCurrentRailPosition()));
    }

    /** All rails that are connected behind that end, up to the next signals. */
    private Stretch stretch(ServerLevel level, End start) {
        Set<BlockPos> rails = new HashSet<>();
        Set<End> ends = new HashSet<>();
        ends.add(start);
        Deque<BlockPos> open = new ArrayDeque<>();
        boolean complete = visit(level, start.signal, start.side, rails, ends, open);
        while (!open.isEmpty() && rails.size() < MOST_RAILS) {
            BlockPos rail = open.remove();
            for (Direction side : Direction.Plane.HORIZONTAL) {
                complete &= visit(level, rail, side, rails, ends, open);
            }
        }
        if (!complete || !open.isEmpty()) {
            List<End> known = new ArrayList<>(ends);
            for (int i = 0; i < known.size(); i++) {
                for (End other : this.links.getOrDefault(known.get(i), Set.of())) {
                    if (ends.add(other)) {
                        known.add(other);
                    }
                }
            }
        }
        return new Stretch(rails, ends);
    }

    /** Looks at what is next to a rail on one side. Returns false if that isn't loaded. */
    private static boolean visit(ServerLevel level, BlockPos rail, Direction side, Set<BlockPos> rails, Set<End> ends, Deque<BlockPos> open) {
        BlockPos beside = rail.relative(side);
        if (BlockNetworks.loadedChunk(level, beside) == null) {
            return false;
        }
        boolean leads = leads(level, rail, side);
        for (int y = -1; y <= 1; y++) {
            BlockPos next = beside.above(y);
            if (rails.contains(next) || !BaseRailBlock.isRail(level, next) || !leads && !leads(level, next, side.getOpposite())) {
                continue;
            }
            if (level.getBlockState(next).getBlock() instanceof SignalRailBlock) {
                if (leads(level, next, side.getOpposite())) {
                    ends.add(new End(next, side.getOpposite()));
                }
            } else {
                rails.add(next);
                open.add(next);
            }
        }
        return true;
    }

    /** Whether one of the two ends of a rail is on that side. */
    private static boolean leads(ServerLevel level, BlockPos pos, Direction side) {
        BlockState state = level.getBlockState(pos);
        RailShape shape = ((BaseRailBlock) state.getBlock()).getRailDirection(state, level, pos, null);
        return switch (shape) {
            case NORTH_SOUTH, ASCENDING_NORTH, ASCENDING_SOUTH -> side.getAxis() == Direction.Axis.Z;
            case EAST_WEST, ASCENDING_EAST, ASCENDING_WEST -> side.getAxis() == Direction.Axis.X;
            case SOUTH_EAST -> side == Direction.SOUTH || side == Direction.EAST;
            case SOUTH_WEST -> side == Direction.SOUTH || side == Direction.WEST;
            case NORTH_WEST -> side == Direction.NORTH || side == Direction.WEST;
            case NORTH_EAST -> side == Direction.NORTH || side == Direction.EAST;
        };
    }

    /** The cart doesn't exist any more. */
    void remove(AbstractMinecart cart) {
        if (this.entered.remove(cart.getUUID()) != null) {
            setDirty();
        }
    }

    /** Signals have come or gone, so other ends belong together now. The next trains show which. */
    void forgetLinks() {
        if (!this.links.isEmpty()) {
            this.links.clear();
            setDirty();
        }
    }

    @Nullable
    End entered(AbstractMinecart cart) {
        return this.entered.get(cart.getUUID());
    }

    static Signals load(CompoundTag tag, HolderLookup.Provider registries) {
        Signals signals = new Signals();
        ENTERED.parse(NbtOps.INSTANCE, tag.get("entered")).ifSuccess(signals.entered::putAll);
        LINKS.parse(NbtOps.INSTANCE, tag.get("links")).ifSuccess(links -> links.forEach(l -> signals.links.put(l.getFirst(), new HashSet<>(l.subList(1, l.size())))));
        return signals;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        List<List<End>> links = new ArrayList<>();
        this.links.forEach((end, others) -> {
            List<End> list = new ArrayList<>(List.of(end));
            list.addAll(others);
            links.add(list);
        });
        tag.put("entered", ENTERED.encodeStart(NbtOps.INSTANCE, this.entered).getOrThrow());
        tag.put("links", LINKS.encodeStart(NbtOps.INSTANCE, links).getOrThrow());
        return tag;
    }
}
