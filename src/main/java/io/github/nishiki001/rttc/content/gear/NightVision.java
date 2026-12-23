package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.RTTC;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** From the client: its player wants to switch what they see with in the dark off or on. */
public record NightVision() implements CustomPacketPayload {
    public static final Type<NightVision> TYPE = new Type<>(RTTC.id("night_vision"));
    private static final StreamCodec<ByteBuf, NightVision> CODEC = StreamCodec.unit(new NightVision());

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, CODEC, (key, context) -> ElectricGear.switchNightVision(context.player()));
    }

    @Override
    public Type<NightVision> type() {
        return TYPE;
    }
}
