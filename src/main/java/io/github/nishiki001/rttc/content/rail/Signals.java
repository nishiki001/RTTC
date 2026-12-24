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
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

/**
 * Which train may be on which stretch of rails between {@link SignalRailBlock}s. A stretch is looked up only when a train comes to a signal,
 * so there is nothing to keep up to date when somebody changes the rails. A long one isn't loaded from end to end, though. The first train that wants
 * to go there waits until all of it has been seen once. From then on this remembers which signals belong together, and the stretch that each train has entered.
 * A portal that trains know is an end like a signal, and the stretch goes on behind it.
 */
final class Signals extends SavedData {
    private static final String FILE = "rttc_signals";
    private static final Factory<Signals> FACTORY = new Factory<>(Signals::new, Signals::load);
    /** In one dimension. Nobody builds a longer stretch without a signal. */
    private static final int MOST_RAILS = 20000;
    /** In ticks, until a train asks again. Looking takes about 1 ms for 1000 rails, so it asks later when there are many. */
    private static final int BUSY = 20, EXPLORING = 1, RAILS_A_TICK = 50;

    /** One end of a stretch: a signal or the last rail before a portal, and the side of it on which the stretch is. */
    record End(BlockPos signal, Direction side) {
        static final Codec<End> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockPos.CODEC.fieldOf("signal").forGetter(End::signal), Direction.CODEC.fieldOf("side").forGetter(End::side)).apply(i, End::new));
    }

    private static final EntityTypeTest<Entity, AbstractMinecart> CARTS = EntityTypeTest.forClass(AbstractMinecart.class);
    private static final Codec<Map<UUID, End>> ENTERED = Codec.unboundedMap(UUIDUtil.STRING_CODEC, End.CODEC);
    private static final Codec<List<List<End>>> LINKS = End.CODEC.listOf().listOf();

    /** Where trains have entered the stretch they are on, by one of their carts. */
    private final Map<UUID, End> entered = new HashMap<>();
    /** Ends of the same stretch. */
    private final Map<End, Set<End>> links = new HashMap<>();
    /** Stretches that are being looked at for the first time. Not saved. */
    private final Map<End, Stretch> explored = new HashMap<>();

    static Signals of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, FILE);
    }

    /**
     * A train is on a signal and wants to go on that way. Returns in how many ticks it should ask again. If that is 0, no other train is there, and the
     * stretch is its own from now on.
     */
    int enter(ServerLevel level, List<AbstractMinecart> train, BlockPos signal, Direction ahead) {
        End end = new End(signal.immutable(), ahead), behind = new End(end.signal, ahead.getOpposite());
        End from = train.stream().map(c -> this.entered.get(c.getUUID())).filter(e -> e != null).findFirst().orElse(null);
        if (from != null && !from.equals(behind) && !from.signal.equals(end.signal)) {
            link(from, behind);
        }
        List<Part> parts = parts(level, end);
        if (parts == null) {
            return EXPLORING;
        }
        if (!parts.stream().allMatch(part -> of(part.level).isFree(part.level, train, part.stretch))) {
            return BUSY + parts.stream().mapToInt(part -> part.stretch.rails.size()).sum() / RAILS_A_TICK;
        }
        train.forEach(c -> this.entered.remove(c.getUUID()));
        this.entered.put(train.getFirst().getUUID(), end);
        setDirty();
        return 0;
    }

    /** It came out of a portal onto that rail. */
    void arrive(AbstractMinecart first, BlockPos rail, Direction ahead) {
        this.entered.put(first.getUUID(), new End(rail, ahead));
        setDirty();
    }

    /** The stretch behind an end, and what belongs to it on the other side of portals. Null while some of it is explored. */
    @Nullable
    private static List<Part> parts(ServerLevel level, End start) {
        RailMap map = RailMap.of(level.getServer());
        List<Part> parts = new ArrayList<>();
        Stretch first = of(level).stretch(level, start);
        if (first == null) {
            return null;
        }
        parts.add(new Part(level, first));
        for (int i = 0; i < parts.size(); i++) {
            Part part = parts.get(i);
            for (End end : part.stretch.ends) {
                RailMap.Gate exit = map.behind(new RailMap.Gate(GlobalPos.of(part.level.dimension(), end.signal), end.side.getOpposite()));
                ServerLevel there = exit == null ? null : level.getServer().getLevel(exit.rail().dimension());
                if (there == null) {
                    continue;
                }
                End behind = new End(exit.rail().pos(), exit.way());
                if (parts.stream().noneMatch(p -> p.level == there && p.stretch.ends.contains(behind))) {
                    Stretch next = of(there).stretch(there, behind);
                    if (next == null) {
                        return null;
                    }
                    parts.add(new Part(there, next));
                }
            }
        }
        return parts;
    }

    /** With all of its ends, and those of its rails that are loaded. Null while it is explored. */
    @Nullable
    private Stretch stretch(ServerLevel level, End end) {
        if (this.explored.containsKey(end) && !explore(level, end)) {
            return null;
        }
        Stretch stretch = new Stretch(end);
        if (!stretch.look(level, MOST_RAILS, false)) {
            if (!this.links.containsKey(end) && !explore(level, end)) {
                return null;
            }
            addLinked(stretch.ends);
            stretch.lookFromEnds(level, MOST_RAILS); // the last carts of a train that is past the other end may still be there
        }
        return stretch;
    }

    /** Goes over all of it once, as fast as its chunks can be loaded, and remembers its ends. Returns whether it is done. */
    private boolean explore(ServerLevel level, End end) {
        Stretch stretch = this.explored.computeIfAbsent(end, Stretch::new);
        if (!stretch.look(level, MOST_RAILS, true) && stretch.rails.size() < MOST_RAILS) {
            return false;
        }
        this.explored.remove(end);
        this.links.computeIfAbsent(end, e -> new HashSet<>());
        stretch.ends.stream().filter(other -> !other.equals(end)).forEach(other -> link(end, other));
        setDirty();
        return true;
    }

    private void addLinked(Set<End> ends) {
        List<End> known = new ArrayList<>(ends);
        for (int i = 0; i < known.size(); i++) {
            for (End other : this.links.getOrDefault(known.get(i), Set.of())) {
                if (ends.add(other)) {
                    known.add(other);
                }
            }
        }
    }

    private void link(End one, End other) {
        if (this.links.computeIfAbsent(one, e -> new HashSet<>()).add(other) | this.links.computeIfAbsent(other, e -> new HashSet<>()).add(one)) {
            setDirty();
        }
    }

    private boolean isFree(ServerLevel level, List<AbstractMinecart> train, Stretch stretch) {
        Set<UUID> own = new HashSet<>();
        train.forEach(c -> own.add(c.getUUID()));
        for (Map.Entry<UUID, End> entry : List.copyOf(this.entered.entrySet())) {
            if (stretch.ends.contains(entry.getValue()) && !own.contains(entry.getKey())) {
                if (level.getEntity(entry.getKey()) instanceof AbstractMinecart cart && Trains.trainOf(cart).isEmpty() && !stretch.rails.contains(cart.getCurrentRailPosition())) {
                    remove(cart); // uncoupled, and pushed away since
                } else {
                    return false;
                }
            }
        }
        return level.getEntities(CARTS, c -> !own.contains(c.getUUID()) && stretch.rails.contains(c.getCurrentRailPosition())).isEmpty();
    }

    /** The cart doesn't exist any more. */
    void remove(AbstractMinecart cart) {
        if (this.entered.remove(cart.getUUID()) != null) {
            setDirty();
        }
    }

    /** Signals or known portals have come or gone, so other ends belong together now. The next train finds out. */
    void forgetLinks() {
        this.explored.clear();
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

    private record Part(ServerLevel level, Stretch stretch) {}

    /** All rails that are connected behind an end, up to the next signals and portals. */
    private static final class Stretch {
        private final End start;
        private final Set<BlockPos> rails = new HashSet<>();
        private final Set<End> ends = new HashSet<>();
        private final Deque<BlockPos> open = new ArrayDeque<>();

        private Stretch(End start) {
            this.start = start;
            this.ends.add(start);
        }

        /** Returns whether it has seen all of it. If it should load what isn't, it stops there and goes on next time. */
        private boolean look(ServerLevel level, int most, boolean loads) {
            boolean complete = true;
            if (this.rails.isEmpty() && !isLoaded(level, this.start.signal, loads)) {
                return false;
            }
            if (this.rails.isEmpty() && isPlainRail(level, this.start.signal)) { // before a portal
                this.rails.add(this.start.signal);
                this.open.add(this.start.signal);
            } else if (this.rails.isEmpty()) {
                complete = visit(level, this.start.signal, this.start.side, loads);
            }
            while (!this.open.isEmpty() && this.rails.size() < most && (complete || !loads)) {
                BlockPos rail = this.open.peek();
                boolean seen = true;
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    seen &= visit(level, rail, side, loads);
                }
                if (seen || !loads) {
                    this.open.remove();
                }
                complete &= seen;
            }
            return complete && this.open.isEmpty();
        }

        /** Also at what is loaded behind its other ends. */
        private void lookFromEnds(ServerLevel level, int most) {
            for (End end : List.copyOf(this.ends)) {
                if (isLoaded(level, end.signal, false)) {
                    visit(level, end.signal, end.side, false);
                }
            }
            look(level, most, false);
        }

        /** Looks at what is next to a rail on one side. Returns false if that isn't loaded. */
        private boolean visit(ServerLevel level, BlockPos rail, Direction side, boolean loads) {
            BlockPos beside = rail.relative(side);
            if (!isLoaded(level, beside, loads)) {
                return false;
            }
            boolean leads = Rails.leads(level, rail, side), ends = leads;
            for (int y = -1; y <= 1; y++) {
                BlockPos next = beside.above(y);
                if (this.rails.contains(next) || !BaseRailBlock.isRail(level, next) || !leads && !Rails.leads(level, next, side.getOpposite())) {
                    ends &= !this.rails.contains(next);
                    continue;
                }
                ends = false;
                if (level.getBlockState(next).getBlock() instanceof SignalRailBlock) {
                    if (Rails.leads(level, next, side.getOpposite())) {
                        this.ends.add(new End(next, side.getOpposite()));
                    }
                } else {
                    this.rails.add(next);
                    this.open.add(next);
                }
            }
            if (ends && RailMap.of(level.getServer()).behind(new RailMap.Gate(GlobalPos.of(level.dimension(), rail), side)) != null) {
                this.ends.add(new End(rail, side.getOpposite()));
            }
            return true;
        }

        private static boolean isPlainRail(ServerLevel level, BlockPos pos) {
            BlockState state = level.getBlockState(pos);
            return state.getBlock() instanceof BaseRailBlock && !(state.getBlock() instanceof SignalRailBlock);
        }

        private static boolean isLoaded(ServerLevel level, BlockPos pos, boolean loads) {
            boolean loaded = BlockNetworks.loadedChunk(level, pos) != null;
            if (!loaded && loads) {
                RouteSearch.load(level, pos);
            }
            return loaded;
        }
    }
}
