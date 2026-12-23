package io.github.nishiki001.rttc.content.paint;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.DyeColor;

/** What is in a paint sprayer: enough for so many blocks. */
public record Paint(DyeColor color, int left) {
    public static final Codec<Paint> CODEC = RecordCodecBuilder.create(i -> i.group(
            DyeColor.CODEC.fieldOf("color").forGetter(Paint::color), ExtraCodecs.POSITIVE_INT.fieldOf("left").forGetter(Paint::left)).apply(i, Paint::new));
    public static final StreamCodec<ByteBuf, Paint> STREAM_CODEC = StreamCodec.composite(DyeColor.STREAM_CODEC, Paint::color, ByteBufCodecs.VAR_INT, Paint::left, Paint::new);
}
