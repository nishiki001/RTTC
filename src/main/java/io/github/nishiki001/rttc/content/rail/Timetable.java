package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.registry.ModAttachments;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

/** When trains came to the stations of a level, and so when the next one is due. Not saved: after two trains it knows again. */
public final class Timetable {
    private static final int SECOND = 20, STEP = 5, GIVE_UP = 4;

    /** Ticks after which a train that hasn't said that it still waits is gone: broken, or taken away. */
    private static final int GONE = 40;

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

    /** For gauges and display boards. In steps of 5 seconds, or a board would have to tell all players about it every second. */
    public static Reading read(ServerLevel level, BlockPos station) {
        Reading reading = next(level, station);
        String name = Stations.of(level).name(station);
        return name == null ? reading : new Reading(reading.part(), reading.big(), Component.literal(name + ": ").append(reading.text()));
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
        long left = Math.max(0, (visit.every - since + STEP * SECOND - 1) / (STEP * SECOND) * STEP);
        return new Reading(Math.clamp(1 - left * SECOND / (double) visit.every, 0, 1), left == 0 ? "0:00" : left / 60 + ":" + (left % 60 < 10 ? "0" : "") + left % 60, Component.translatable("message.rttc.station.due", left, visit.every / SECOND));
    }
}
