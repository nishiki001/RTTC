package io.github.nishiki001.rttc.content.games;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;

/** What a golf ball remembers: how many holes it has been in, and all strokes for them. */
public record GolfRound(int holes, int strokes) {
    public static final GolfRound NONE = new GolfRound(0, 0);
    public static final Codec<GolfRound> CODEC = RecordCodecBuilder.create(i -> i.group(
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("holes").forGetter(GolfRound::holes), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("strokes").forGetter(GolfRound::strokes)).apply(i, GolfRound::new));
    public static final StreamCodec<ByteBuf, GolfRound> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, GolfRound::holes, ByteBufCodecs.VAR_INT, GolfRound::strokes, GolfRound::new);

    GolfRound with(int strokes) {
        return new GolfRound(this.holes + 1, this.strokes + strokes);
    }
}
