package io.github.nishiki001.rttc.network;

import io.github.nishiki001.rttc.RTTC;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** A line to light up for the player who asked: its parts, and the machines at its ends. */
public record LinePayload(List<BlockPos> parts, List<BlockPos> machines) implements CustomPacketPayload {
    public static final Type<LinePayload> TYPE = new Type<>(RTTC.id("line"));
    private static final StreamCodec<ByteBuf, List<BlockPos>> PLACES = BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list(BlockNetwork.MAX_PARTS));
    static final StreamCodec<ByteBuf, LinePayload> CODEC = StreamCodec.composite(PLACES, LinePayload::parts, PLACES, LinePayload::machines, LinePayload::new);
    /** Set by the client entry point. */
    public static Consumer<LinePayload> clientHandler = line -> {};

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, CODEC, (line, context) -> clientHandler.accept(line));
    }

    @Override
    public Type<LinePayload> type() {
        return TYPE;
    }
}
