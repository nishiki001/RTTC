package io.github.nishiki001.rttc.content.drinks;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;

/** What is in a keg, and the game time from which it is good to drink. Nothing has to tick for that, and it goes on while the keg is carried around. */
public record KegContent(Brew brew, int cups, long ready) {
    public static final Codec<KegContent> CODEC = RecordCodecBuilder.create(i -> i.group(Brew.CODEC.fieldOf("brew").forGetter(KegContent::brew),
            ExtraCodecs.POSITIVE_INT.fieldOf("cups").forGetter(KegContent::cups), Codec.LONG.fieldOf("ready").forGetter(KegContent::ready)).apply(i, KegContent::new));
    public static final StreamCodec<ByteBuf, KegContent> STREAM_CODEC = StreamCodec.composite(Brew.STREAM_CODEC, KegContent::brew, ByteBufCodecs.VAR_INT, KegContent::cups,
            ByteBufCodecs.VAR_LONG, KegContent::ready, KegContent::new);
}
