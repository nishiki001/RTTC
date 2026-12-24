package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Looks for the shortest way along the rails to a station, a few rails each tick. Where chunks aren't loaded it asks for them and goes on when they have come,
 * so the game never waits for it. Nothing about the rails is remembered: whoever changes them needs to tell nobody.
 */
final class RouteSearch {
    /** On a rail, coming from that side. */
    record Place(ServerLevel level, BlockPos rail, Direction from) {
        private GlobalPos pos() {
            return GlobalPos.of(this.level.dimension(), this.rail);
        }
    }

    /** turns: whether it got there from a junction. */
    private record Step(Place place, @Nullable Step before, int length, boolean back, boolean turns) {}

    private static final TicketType<ChunkPos> TICKET = TicketType.create("rttc_route", Comparator.comparingLong(ChunkPos::toLong), 100);
    private static final int EACH_TICK = 128, MOST = 100000;
    /** Rather this many rails more than turning round, and than a platform where a train is. */
    private static final int TURNING = 40, WAITING = 200;

    private final Set<GlobalPos> goals;
    private final Predicate<GlobalPos> taken;
    private final PriorityQueue<Step> open = new PriorityQueue<>(Comparator.comparingInt(Step::length));
    private final Set<Place> seen = new HashSet<>();
    private boolean over;
    @Nullable
    private Route found;
    /** The best one so far, if a train is there. */
    @Nullable
    private Step second;

    /** front and back are the two ends of the train, each coming from its middle. */
    RouteSearch(Place front, Place back, Set<GlobalPos> goals, Predicate<GlobalPos> taken) {
        this.goals = goals;
        this.taken = taken;
        this.open.add(new Step(front, null, 0, false, false));
        this.open.add(new Step(back, null, TURNING, true, false));
        this.over = goals.isEmpty();
    }

    /** Whether it has come to an end, with or without a {@link #route}. */
    boolean tick() {
        for (int i = 0; i < EACH_TICK && !this.over; i++) {
            Step step = this.open.peek();
            if (step == null || this.seen.size() > MOST || this.second != null && step.length > this.second.length + WAITING) {
                finish(this.second);
            } else if (!isLoaded(step.place)) {
                return false;
            } else {
                this.open.remove();
                if (step.before != null && this.goals.contains(step.place.pos()) && step.place.level.getBlockState(step.place.rail).is(ModBlocks.STATION_RAIL)) {
                    if (!this.taken.test(step.place.pos())) {
                        finish(step);
                        break;
                    }
                    this.second = this.second == null ? step : this.second;
                }
                if (step.before == null || this.seen.add(step.place)) {
                    goOn(step);
                }
            }
        }
        return this.over;
    }

    @Nullable
    Route route() {
        return this.found;
    }

    /** With what is next to it, and next to that. */
    private static boolean isLoaded(Place place) {
        boolean loaded = true;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos next = place.rail.relative(side, 2);
            if (BlockNetworks.loadedChunk(place.level, next) == null) {
                load(place.level, next);
                loaded = false;
            }
        }
        return loaded;
    }

    /** Soon, and for a few seconds. */
    static void load(ServerLevel level, BlockPos pos) {
        ChunkPos chunk = new ChunkPos(pos);
        level.getChunkSource().addRegionTicket(TICKET, chunk, 0, chunk);
    }

    private void goOn(Step step) {
        Place place = step.place;
        if (!BaseRailBlock.isRail(place.level, place.rail)) {
            return;
        }
        Set<Direction> ways = step.before == null ? Set.of() : Rails.junction(place.level, place.rail); // who stands on one can't set it any more
        if (ways.contains(place.from)) {
            ways.stream().filter(way -> way != place.from).forEach(way -> add(step, way, true));
        } else {
            Direction way = Rails.through(place.level, place.rail, place.from);
            BlockState state = place.level.getBlockState(place.rail);
            if (way != null && (!(state.getBlock() instanceof SignalRailBlock) || SignalRailBlock.lets(state, way))) {
                add(step, way, false);
            }
        }
    }

    private void add(Step step, Direction way, boolean turns) {
        ServerLevel level = step.place.level;
        BlockPos rail = Rails.next(level, step.place.rail, way);
        Place next = rail == null ? null : new Place(level, rail, way.getOpposite());
        if (next == null) { // the rails end here, perhaps at a portal
            RailMap.Gate exit = RailMap.of(level.getServer()).behind(new RailMap.Gate(step.place.pos(), way));
            ServerLevel there = exit == null ? null : level.getServer().getLevel(exit.rail().dimension());
            next = there == null ? null : new Place(there, exit.rail().pos(), exit.way().getOpposite());
        }
        if (next != null && !this.seen.contains(next)) {
            this.open.add(new Step(next, step, step.length + 1, step.back, turns));
        }
    }

    private void finish(@Nullable Step last) {
        this.over = true;
        this.open.clear();
        if (last == null) {
            return;
        }
        List<Route.Turn> turns = new ArrayList<>();
        for (Step step = last; step.before != null; step = step.before) {
            Place at = step.before.place;
            if (step.turns) {
                turns.add(new Route.Turn(at.pos(), at.from, step.place.from.getOpposite()));
            }
        }
        this.found = new Route(List.copyOf(turns.reversed()), last.place.pos(), last.length, last.back);
    }
}
