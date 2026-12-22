package io.github.nishiki001.rttc.registry;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Data that items carry. */
public final class ModDataComponents {
    /** What is in a tank. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> FLUID = ModRegistries.DATA_COMPONENTS
            .registerComponentType("fluid", b -> b.persistent(SimpleFluidContent.CODEC).networkSynchronized(SimpleFluidContent.STREAM_CODEC));

    /** Seconds of air left in a diving helmet. Without it the helmet is full. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> AIR = ModRegistries.DATA_COMPONENTS
            .registerComponentType("air", b -> b.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Joules in a battery and everything that has one. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ENERGY = ModRegistries.DATA_COMPONENTS
            .registerComponentType("energy", b -> b.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Seconds that a fuel rod was in a running reactor. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> BURNT = ModRegistries.DATA_COMPONENTS
            .registerComponentType("burnt", b -> b.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    private ModDataComponents() {}

    static void init() {}
}
