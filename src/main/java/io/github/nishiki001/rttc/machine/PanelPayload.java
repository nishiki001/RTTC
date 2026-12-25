package io.github.nishiki001.rttc.machine;

import io.github.nishiki001.rttc.RTTC;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** What a {@link PanelMenu} shows at the moment. Levels are in pixels. */
public record PanelPayload(int containerId, Component status, List<Gauge> gauges, List<Graph> graphs, int progress, List<Component> buttons, List<Integer> numbers) implements CustomPacketPayload {
    /** data colours a potion. Not a FluidStack, because two of the same aren't equal, and then it would be sent all the time. */
    public record Gauge(Panel.Look look, Holder<Fluid> fluid, DataComponentPatch data, int level, Component text) {
        private static final StreamCodec<RegistryFriendlyByteBuf, Gauge> CODEC = StreamCodec.composite(NeoForgeStreamCodecs.enumCodec(Panel.Look.class), Gauge::look,
                ByteBufCodecs.holderRegistry(Registries.FLUID), Gauge::fluid, DataComponentPatch.STREAM_CODEC, Gauge::data, ByteBufCodecs.VAR_INT, Gauge::level, ComponentSerialization.TRUSTED_STREAM_CODEC, Gauge::text, Gauge::new);

        Gauge(Panel.Look look, FluidStack fluid, int level, Component text) {
            this(look, fluid.getFluidHolder(), fluid.getComponentsPatch(), level, text);
        }

        public FluidStack stack() {
            return new FluidStack(this.fluid, 1, this.data);
        }
    }

    /** mark is -1 without a red line. */
    public record Graph(Component value, Component text, int mark, List<Line> lines) {
        private static final StreamCodec<RegistryFriendlyByteBuf, Graph> CODEC = StreamCodec.composite(ComponentSerialization.TRUSTED_STREAM_CODEC, Graph::value,
                ComponentSerialization.TRUSTED_STREAM_CODEC, Graph::text, ByteBufCodecs.INT, Graph::mark,
                Line.CODEC.apply(ByteBufCodecs.list()).cast(), Graph::lines, Graph::new);
    }

    public record Line(int color, List<Integer> heights) {
        private static final StreamCodec<ByteBuf, Line> CODEC = StreamCodec.composite(ByteBufCodecs.INT, Line::color, ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), Line::heights, Line::new);
    }

    /** The player has typed a number. */
    public record Typed(int containerId, int number, int value) implements CustomPacketPayload {
        public static final Type<Typed> TYPE = new Type<>(RTTC.id("panel_number"));
        private static final StreamCodec<ByteBuf, Typed> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Typed::containerId, ByteBufCodecs.VAR_INT, Typed::number, ByteBufCodecs.INT, Typed::value, Typed::new);

        @Override
        public Type<Typed> type() {
            return TYPE;
        }
    }

    public static final Type<PanelPayload> TYPE = new Type<>(RTTC.id("panel"));
    private static final StreamCodec<RegistryFriendlyByteBuf, List<Gauge>> GAUGES = Gauge.CODEC.apply(ByteBufCodecs.list());
    private static final StreamCodec<RegistryFriendlyByteBuf, List<Graph>> GRAPHS = Graph.CODEC.apply(ByteBufCodecs.list());
    private static final StreamCodec<RegistryFriendlyByteBuf, List<Component>> TEXTS = ComponentSerialization.TRUSTED_STREAM_CODEC.apply(ByteBufCodecs.list());
    private static final StreamCodec<ByteBuf, List<Integer>> NUMBERS = ByteBufCodecs.INT.apply(ByteBufCodecs.list());
    /** By hand, because composite only takes six parts. */
    static final StreamCodec<RegistryFriendlyByteBuf, PanelPayload> CODEC = StreamCodec.of((buffer, panel) -> {
        buffer.writeVarInt(panel.containerId);
        ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buffer, panel.status);
        GAUGES.encode(buffer, panel.gauges);
        GRAPHS.encode(buffer, panel.graphs);
        buffer.writeVarInt(panel.progress);
        TEXTS.encode(buffer, panel.buttons);
        NUMBERS.encode(buffer, panel.numbers);
    }, buffer -> new PanelPayload(buffer.readVarInt(), ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buffer), GAUGES.decode(buffer), GRAPHS.decode(buffer), buffer.readVarInt(),
            TEXTS.decode(buffer), NUMBERS.decode(buffer)));

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, CODEC, (payload, context) -> {
            if (context.player().containerMenu instanceof PanelMenu menu && menu.containerId == payload.containerId) {
                menu.show(payload);
            }
        }).playToServer(Typed.TYPE, Typed.CODEC, (typed, context) -> {
            if (context.player().containerMenu instanceof PanelMenu menu && menu.containerId == typed.containerId) {
                menu.setNumber(context.player(), typed.number, typed.value);
            }
        });
    }

    @Override
    public Type<PanelPayload> type() {
        return TYPE;
    }
}
