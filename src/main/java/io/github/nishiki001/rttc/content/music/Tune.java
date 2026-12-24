package io.github.nishiki001.rttc.content.music;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * What a sequencer plays: 16 steps, again and again.
 *
 * @param rows one bit for each step; first the tones, the highest one first, then the lights
 * @param pace ticks for each step
 */
public record Tune(List<Integer> rows, int pace) {
    public static final int STEPS = 16, LIGHTS = 3;
    /** Of a major scale, from high to low, as clicks of a note block. */
    private static final int[] SCALE = {18, 17, 15, 13, 11, 10, 8, 6};
    public static final int TONES = 8, ROWS = TONES + LIGHTS;
    public static final int FASTEST = 2, SLOWEST = 10;
    public static final Tune EMPTY = new Tune(Collections.nCopies(ROWS, 0), 4);

    public static final Codec<Tune> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.intRange(0, (1 << STEPS) - 1).listOf(ROWS, ROWS).fieldOf("rows").forGetter(Tune::rows),
            Codec.intRange(FASTEST, SLOWEST).fieldOf("pace").forGetter(Tune::pace)).apply(i, Tune::new));
    public static final StreamCodec<ByteBuf, Tune> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(ROWS)), Tune::rows, ByteBufCodecs.VAR_INT, Tune::pace, Tune::new);

    public Tune {
        rows = List.copyOf(rows);
    }

    boolean isOn(int row, int step) {
        return (this.rows.get(row) >> step & 1) != 0;
    }

    /** With that one switched. */
    Tune with(int row, int step) {
        List<Integer> rows = new ArrayList<>(this.rows);
        rows.set(row, rows.get(row) ^ 1 << step);
        return new Tune(rows, this.pace);
    }

    Tune at(int pace) {
        return new Tune(this.rows, Math.clamp(pace, FASTEST, SLOWEST));
    }

    /** All sequencers with the same pace are at the same step, wherever they are and whenever they were switched on. */
    public static int step(long time, int pace) {
        return (int) Math.floorMod(time / pace, (long) STEPS);
    }

    static float pitch(int tone) {
        return (float) Math.pow(2, (SCALE[tone] - 12) / 12.0);
    }
}
