package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.RTTC;
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.joml.Vector3f;

/** A flash between two places, only to look at. */
public record FlashPayload(Vector3f from, Vector3f to, Look look) implements CustomPacketPayload {
    public enum Look { LIGHTNING, LASER, BULLET }

    public static final Type<FlashPayload> TYPE = new Type<>(RTTC.id("flash"));
    private static final StreamCodec<ByteBuf, FlashPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.VECTOR3F, FlashPayload::from, ByteBufCodecs.VECTOR3F, FlashPayload::to, ByteBufCodecs.idMapper(i -> Look.values()[i], Look::ordinal), FlashPayload::look, FlashPayload::new);
    private static final double VISIBLE = 64;
    /** Set by the client entry point. */
    public static Consumer<FlashPayload> clientHandler = flash -> {};

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, CODEC, (flash, context) -> clientHandler.accept(flash));
    }

    public static void send(ServerLevel level, Vec3 from, Vec3 to, Look look) {
        PacketDistributor.sendToPlayersNear(level, null, from.x, from.y, from.z, VISIBLE, new FlashPayload(from.toVector3f(), to.toVector3f(), look));
    }

    @Override
    public Type<FlashPayload> type() {
        return TYPE;
    }
}
