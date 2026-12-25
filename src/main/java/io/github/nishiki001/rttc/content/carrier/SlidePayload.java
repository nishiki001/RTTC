package io.github.nishiki001.rttc.content.carrier;

import io.github.nishiki001.rttc.RTTC;
import io.netty.buffer.ByteBuf;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Blocks have moved by one. The client slides those that it knows, and the real ones follow {@link #TICKS} later. */
public record SlidePayload(Direction way, List<BlockPos> blocks) implements CustomPacketPayload {
    /** Vanilla's moving pistons take two, and stay where they are for a few more. */
    static final int TICKS = 3;
    public static final Type<SlidePayload> TYPE = new Type<>(RTTC.id("slide"));
    private static final StreamCodec<ByteBuf, SlidePayload> CODEC = StreamCodec.composite(Direction.STREAM_CODEC, SlidePayload::way,
            BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list(Carried.MOST + 1)), SlidePayload::blocks, SlidePayload::new);
    private static final double VISIBLE = 160;
    /** Set by the client entry point. */
    public static Consumer<SlidePayload> clientHandler = slide -> {};

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, CODEC, (slide, context) -> clientHandler.accept(slide));
    }

    static void send(ServerLevel level, BlockPos near, Direction way, Collection<BlockPos> blocks) {
        SlidePayload slide = new SlidePayload(way, List.copyOf(blocks));
        for (ServerPlayer player : level.players()) {
            if (player.blockPosition().closerThan(near, VISIBLE) && player.connection.hasChannel(TYPE)) { // not to other mods' fake players
                PacketDistributor.sendToPlayer(player, slide);
            }
        }
    }

    @Override
    public Type<SlidePayload> type() {
        return TYPE;
    }
}
