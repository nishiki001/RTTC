package io.github.nishiki001.rttc.content.rail;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/** Where a train goes, one station after the other and then from the start again. */
public record Schedule(List<Stop> stops) {
    public static final int MOST = 16;
    public static final Schedule NONE = new Schedule(List.of());
    public static final Codec<Schedule> CODEC = Stop.CODEC.sizeLimitedListOf(MOST).xmap(Schedule::new, Schedule::stops);
    public static final StreamCodec<ByteBuf, Schedule> STREAM_CODEC = Stop.STREAM_CODEC.apply(ByteBufCodecs.list(MOST)).map(Schedule::new, Schedule::stops);

    /** One station by its name, and what the train waits for there. */
    public record Stop(String station, Leave leave) {
        static final Codec<Stop> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.string(1, Stations.LONGEST).fieldOf("station").forGetter(Stop::station), Leave.CODEC.fieldOf("leave").forGetter(Stop::leave)).apply(i, Stop::new));
        static final StreamCodec<ByteBuf, Stop> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(Stations.LONGEST), Stop::station, ByteBufCodecs.idMapper(i -> Leave.values()[Math.floorMod(i, Leave.values().length)], Leave::ordinal), Stop::leave, Stop::new);
    }

    /** When a train goes on. A redstone signal always sends it off. */
    public enum Leave implements StringRepresentable {
        /** As without a schedule: when nothing has been moved for a while. */
        DONE(0), FULL(0), EMPTY(0), SIGNAL(0), TEN_SECONDS(10), HALF_A_MINUTE(30), ONE_MINUTE(60), FIVE_MINUTES(300);

        static final Codec<Leave> CODEC = StringRepresentable.fromEnum(Leave::values);
        final int seconds;

        Leave(int seconds) {
            this.seconds = seconds;
        }

        public Leave next(int step) {
            return values()[Math.floorMod(ordinal() + step, values().length)];
        }

        public Component text() {
            return Component.translatable("gui.rttc.schedule.leave." + getSerializedName());
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }
}
