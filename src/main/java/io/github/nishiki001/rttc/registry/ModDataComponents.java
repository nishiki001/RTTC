package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.content.drinks.KegContent;
import io.github.nishiki001.rttc.content.games.GolfRound;
import io.github.nishiki001.rttc.content.music.Tune;
import io.github.nishiki001.rttc.content.radio.TunedItem;
import io.github.nishiki001.rttc.content.rail.Schedule;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Unit;
import io.github.nishiki001.rttc.content.paint.Paint;
import io.github.nishiki001.rttc.content.builder.Blueprint;
import io.github.nishiki001.rttc.content.logic.Program;
import io.github.nishiki001.rttc.content.pipe.Kind;
import io.github.nishiki001.rttc.content.storage.CrateContent;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Data that items carry. */
public final class ModDataComponents {
    /** What is in a tank. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> FLUID = ModRegistries.DATA_COMPONENTS
            .registerComponentType("fluid", b -> b.persistent(SimpleFluidContent.CODEC).networkSynchronized(SimpleFluidContent.STREAM_CODEC));

    /** What is in a crate. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CrateContent>> CRATE = ModRegistries.DATA_COMPONENTS
            .registerComponentType("crate", b -> b.persistent(CrateContent.CODEC).networkSynchronized(CrateContent.STREAM_CODEC));

    /** Seconds of air left in a diving helmet. Without it the helmet is full. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> AIR = ModRegistries.DATA_COMPONENTS
            .registerComponentType("air", b -> b.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Joules in a battery and everything that has one. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ENERGY = ModRegistries.DATA_COMPONENTS
            .registerComponentType("energy", b -> b.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** On goggles whose wearer doesn't want to see in the dark now. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> NIGHT_VISION_OFF = ModRegistries.DATA_COMPONENTS
            .registerComponentType("night_vision_off", b -> b.persistent(Unit.CODEC).networkSynchronized(StreamCodec.unit(Unit.INSTANCE)));

    /** On a safety lamp whose flame is blue. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> GAS_NEAR = ModRegistries.DATA_COMPONENTS
            .registerComponentType("gas_near", b -> b.persistent(Unit.CODEC).networkSynchronized(StreamCodec.unit(Unit.INSTANCE)));

    /** Which mode a tool is in, counted from 0. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> MODE = ModRegistries.DATA_COMPONENTS
            .registerComponentType("mode", b -> b.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Seconds that a fuel rod was in a running reactor. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> BURNT = ModRegistries.DATA_COMPONENTS
            .registerComponentType("burnt", b -> b.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Which contents belong to a quantum storage terminal. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> QUANTUM_STORE = ModRegistries.DATA_COMPONENTS
            .registerComponentType("quantum_store", b -> b.persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC));

    /** Which room is inside a pocket room's block. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> POCKET_ROOM = ModRegistries.DATA_COMPONENTS
            .registerComponentType("pocket_room", b -> b.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** The first of two things that a linking tool was used on. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> LINK = ModRegistries.DATA_COMPONENTS
            .registerComponentType("link", b -> b.persistent(GlobalPos.CODEC).networkSynchronized(GlobalPos.STREAM_CODEC));

    /** Where a pager listens, and a remote control sends. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<TunedItem.Channel>> CHANNEL = ModRegistries.DATA_COMPONENTS
            .registerComponentType("channel", b -> b.persistent(TunedItem.Channel.CODEC).networkSynchronized(TunedItem.Channel.STREAM_CODEC));

    /** The colour in a paint sprayer. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Paint>> PAINT = ModRegistries.DATA_COMPONENTS
            .registerComponentType("paint", b -> b.persistent(Paint.CODEC).networkSynchronized(Paint.STREAM_CODEC));

    /** Where a train should go. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Schedule>> SCHEDULE = ModRegistries.DATA_COMPONENTS
            .registerComponentType("schedule", b -> b.persistent(Schedule.CODEC).networkSynchronized(Schedule.STREAM_CODEC));

    /** What is in a keg. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<KegContent>> KEG = ModRegistries.DATA_COMPONENTS
            .registerComponentType("keg", b -> b.persistent(KegContent.CODEC).networkSynchronized(KegContent.STREAM_CODEC));

    /** What a builder should build. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Blueprint>> BLUEPRINT = ModRegistries.DATA_COMPONENTS
            .registerComponentType("blueprint", b -> b.persistent(Blueprint.CODEC).networkSynchronized(Blueprint.STREAM_CODEC).cacheEncoding());

    /** What a golf ball has been through. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GolfRound>> GOLF_ROUND = ModRegistries.DATA_COMPONENTS
            .registerComponentType("golf_round", b -> b.persistent(GolfRound.CODEC).networkSynchronized(GolfRound.STREAM_CODEC));

    /** In blocks: the longest flight of a balsa glider. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> BEST_FLIGHT = ModRegistries.DATA_COMPONENTS
            .registerComponentType("best_flight", b -> b.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** What a sequencer plays. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Tune>> TUNE = ModRegistries.DATA_COMPONENTS
            .registerComponentType("tune", b -> b.persistent(Tune.CODEC).networkSynchronized(Tune.STREAM_CODEC).cacheEncoding());
    /** What a sorting card stands for. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Kind>> KIND = ModRegistries.DATA_COMPONENTS
            .registerComponentType("kind", b -> b.persistent(Kind.CODEC).networkSynchronized(Kind.STREAM_CODEC));
    /** What a step controller goes through. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Program>> PROGRAM = ModRegistries.DATA_COMPONENTS
            .registerComponentType("program", b -> b.persistent(Program.CODEC).networkSynchronized(Program.STREAM_CODEC).cacheEncoding());

    /** The block that an exchanger puts in. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Block>> EXCHANGES = ModRegistries.DATA_COMPONENTS
            .registerComponentType("exchanges", b -> b.persistent(BuiltInRegistries.BLOCK.byNameCodec()).networkSynchronized(ByteBufCodecs.registry(Registries.BLOCK)));

    /** The contents of the quantum storage device that a supply link takes from. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> STORE = ModRegistries.DATA_COMPONENTS
            .registerComponentType("store", b -> b.persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC));

    private ModDataComponents() {}

    static void init() {}
}
