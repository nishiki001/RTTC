package io.github.nishiki001.rttc.machine;

import io.github.nishiki001.rttc.RTTC;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** What a {@link PanelMenu} shows at the moment. Levels are in pixels. */
public record PanelPayload(int containerId, Component status, List<Gauge> gauges, int progress, List<Component> buttons) implements CustomPacketPayload {
    public record Gauge(Panel.Look look, Fluid fluid, int level, Component text) {
        private static final StreamCodec<RegistryFriendlyByteBuf, Gauge> CODEC = StreamCodec.composite(NeoForgeStreamCodecs.enumCodec(Panel.Look.class), Gauge::look,
                ByteBufCodecs.registry(Registries.FLUID), Gauge::fluid, ByteBufCodecs.VAR_INT, Gauge::level, ComponentSerialization.TRUSTED_STREAM_CODEC, Gauge::text, Gauge::new);
    }

    public static final Type<PanelPayload> TYPE = new Type<>(RTTC.id("panel"));
    static final StreamCodec<RegistryFriendlyByteBuf, PanelPayload> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, PanelPayload::containerId,
            ComponentSerialization.TRUSTED_STREAM_CODEC, PanelPayload::status, Gauge.CODEC.apply(ByteBufCodecs.list()), PanelPayload::gauges, ByteBufCodecs.VAR_INT, PanelPayload::progress,
            ComponentSerialization.TRUSTED_STREAM_CODEC.apply(ByteBufCodecs.list()), PanelPayload::buttons, PanelPayload::new);

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, CODEC, (payload, context) -> {
            if (context.player().containerMenu instanceof PanelMenu menu && menu.containerId == payload.containerId) {
                menu.show(payload);
            }
        });
    }

    @Override
    public Type<PanelPayload> type() {
        return TYPE;
    }
}
