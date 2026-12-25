package io.github.nishiki001.rttc.content.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/** What a {@link StepControllerBlock} goes through, from the first step to the last, and then again. */
public record Program(List<Step> steps) {
    /** When a step is over. The signals come from below or from the front. */
    public enum Until implements StringRepresentable {
        TIME, BELOW_ON, BELOW_OFF, FRONT_ON, FRONT_OFF;

        public static final Codec<Until> CODEC = StringRepresentable.fromEnum(Until::values);

        Until next() {
            return values()[(ordinal() + 1) % values().length];
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /**
     * @param sides one bit for each side that has a signal: left, back, right, top
     * @param time which of the {@link #TIMES}
     */
    public record Step(int sides, Until until, int time) {
        private static final Codec<Step> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.intRange(0, (1 << SIDES) - 1).fieldOf("sides").forGetter(Step::sides),
                Until.CODEC.fieldOf("until").forGetter(Step::until), Codec.intRange(0, TIMES.length - 1).fieldOf("time").forGetter(Step::time)).apply(i, Step::new));
    }

    public static final int SIDES = 4, MOST = 12;
    /** In ticks. */
    private static final int[] TIMES = {10, 20, 40, 60, 100, 200, 300, 600, 1200, 2400, 6000, 12000};
    private static final Step BLANK = new Step(0, Until.TIME, 1);
    public static final Program EMPTY = new Program(Collections.nCopies(4, BLANK));
    public static final Codec<Program> CODEC = Step.CODEC.listOf(1, MOST).xmap(Program::new, Program::steps);
    public static final StreamCodec<ByteBuf, Program> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public Program {
        steps = List.copyOf(steps);
    }

    public static int ticks(int time) {
        return TIMES[Math.clamp(time, 0, TIMES.length - 1)];
    }

    int length() {
        return this.steps.size();
    }

    private Program with(int at, UnaryOperator<Step> change) {
        if (at >= length()) {
            return this;
        }
        List<Step> steps = new ArrayList<>(this.steps);
        steps.set(at, change.apply(steps.get(at)));
        return new Program(steps);
    }

    Program flip(int at, int side) {
        return with(at, step -> new Step(step.sides ^ 1 << side, step.until, step.time));
    }

    Program nextUntil(int at) {
        return with(at, step -> new Step(step.sides, step.until.next(), step.time));
    }

    Program longer(int at, int by) {
        return with(at, step -> new Step(step.sides, step.until, Math.clamp(step.time + by, 0, TIMES.length - 1)));
    }

    /** With one step more or less at the end. */
    Program resized(int by) {
        int length = Math.clamp(length() + by, 1, MOST);
        return new Program(Stream.concat(this.steps.stream(), Stream.generate(() -> BLANK)).limit(length).toList());
    }
}
