package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.registry.ModAttachments;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

/** When trains came to the stations of a level, and so when the next one is due. Not saved: after two trains it knows again. */
public final class Timetable {
    private static final int SECOND = 20, STEP = 5, GIVE_UP = 4;

    /** Ticks after which a train that hasn't said that it still waits is gone: broken, or taken away. */
    private static final int GONE = 40;

    /** A train with a schedule that comes here next: where it goes from here, and in how many ticks it comes. 0 if it is here. */
    record Visitor(String to, int ticks) {
        static final int SOMETIME = Integer.MAX_VALUE;

        Reading.Line line() {
            return new Reading.Line(this.to, this.ticks == 0 ? "HERE" : this.ticks == SOMETIME ? "--" : clock(inSteps(this.ticks)));
        }
    }

    /** every is 0 until a second train has come. seen: when one last stood there. */
    private record Visit(long arrived, long every, long seen, boolean left) {
        boolean isHere(long now) {
            return !this.left && now - this.seen <= GONE;
        }
    }

    private final Map<BlockPos, Visit> visits = new HashMap<>();

    static Timetable of(ServerLevel level) {
        return level.getData(ModAttachments.TIMETABLE);
    }

    /** Often, while a train waits. The same train stays the same visit, also when a cart is hung on. */
    void waits(BlockPos station, long time) {
        Visit last = this.visits.get(station);
        boolean same = last != null && last.isHere(time);
        this.visits.put(station.immutable(), new Visit(same ? last.arrived : time, same ? last.every : last == null ? 0 : time - last.arrived, time, false));
    }

    void leaves(BlockPos station) {
        this.visits.computeIfPresent(station, (pos, visit) -> new Visit(visit.arrived, visit.every, visit.seen, true));
    }

    /** For gauges and display boards: when a train is due, and a list of those with a schedule that come here next. In steps of 5 seconds, or a board would have to tell all players about it every second. */
    public static Reading read(ServerLevel level, BlockPos station) {
        Reading reading = next(level, station);
        String name = Stations.of(level).name(station);
        if (name == null) {
            return reading;
        }
        List<Reading.Line> list = Trains.visitors(level.getServer(), name).stream().map(Visitor::line).toList();
        return new Reading(reading.part(), list.isEmpty() ? reading.big() : name, Component.literal(name + ": ").append(reading.text()), list);
    }

    /** Seconds, rounded up. */
    private static long inSteps(long ticks) {
        return (ticks + STEP * SECOND - 1) / (STEP * SECOND) * STEP;
    }

    private static String clock(long seconds) {
        return seconds / 60 + ":" + (seconds % 60 < 10 ? "0" : "") + seconds % 60;
    }

    private static Reading next(ServerLevel level, BlockPos station) {
        Visit visit = of(level).visits.get(station);
        if (visit != null && visit.isHere(level.getGameTime())) {
            return new Reading(1, "HERE", Component.translatable("message.rttc.station.here"));
        }
        long since = visit == null ? 0 : level.getGameTime() - visit.arrived;
        if (visit == null || visit.every <= 0 || since > GIVE_UP * visit.every) {
            return new Reading(0, "--", Component.translatable("message.rttc.station.unknown"));
        }
        long left = Math.max(0, inSteps(visit.every - since));
        return new Reading(Math.clamp(1 - left * SECOND / (double) visit.every, 0, 1), clock(left), Component.translatable("message.rttc.station.due", left, visit.every / SECOND));
    }
}
