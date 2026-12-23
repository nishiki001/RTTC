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

    /** every is 0 until a second train has come. */
    private record Visit(long arrived, long every, boolean here) {}

    private final Map<BlockPos, Visit> visits = new HashMap<>();

    static Timetable of(ServerLevel level) {
        return level.getData(ModAttachments.TIMETABLE);
    }

    void arrive(BlockPos station, long time) {
        Visit last = this.visits.get(station);
        this.visits.put(station.immutable(), new Visit(time, last == null ? 0 : time - last.arrived, true));
    }

    void leave(BlockPos station) {
        this.visits.computeIfPresent(station, (pos, visit) -> new Visit(visit.arrived, visit.every, false));
    }

    /** For gauges and display boards. In steps of 5 seconds, or a board would have to tell all players about it every second. */
    public static Reading read(ServerLevel level, BlockPos station) {
        Visit visit = of(level).visits.get(station);
        if (visit != null && visit.here) {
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
