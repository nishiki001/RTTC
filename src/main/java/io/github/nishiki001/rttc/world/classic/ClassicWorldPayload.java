package io.github.nishiki001.rttc.world.classic;

import io.github.nishiki001.rttc.RTTC;
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Sent at login: tells the client whether this is a Classic world, which it can't see itself. Drives the Classic look. */
public record ClassicWorldPayload(boolean classic) implements CustomPacketPayload {
    public static final Type<ClassicWorldPayload> TYPE = new Type<>(RTTC.id("classic_world"));
    private static final StreamCodec<ByteBuf, ClassicWorldPayload> CODEC =
            ByteBufCodecs.BOOL.map(ClassicWorldPayload::new, ClassicWorldPayload::classic);
    /** Set by the client entry point; runs on the client's main thread. */
    public static Consumer<Boolean> clientHandler = classic -> {};

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, CODEC, (payload, context) -> clientHandler.accept(payload.classic()));
    }

    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            boolean classic = player.server.overworld().getChunkSource().getGenerator().getBiomeSource() instanceof ClassicBiomeSource;
            PacketDistributor.sendToPlayer(player, new ClassicWorldPayload(classic));
        }
    }

    @Override
    public Type<ClassicWorldPayload> type() {
        return TYPE;
    }
}
