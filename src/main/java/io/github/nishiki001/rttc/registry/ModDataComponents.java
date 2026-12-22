package io.github.nishiki001.rttc.registry;

import net.minecraft.core.component.DataComponentType;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Data that items carry. */
public final class ModDataComponents {
    /** What is in a tank. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> FLUID = ModRegistries.DATA_COMPONENTS
            .registerComponentType("fluid", b -> b.persistent(SimpleFluidContent.CODEC).networkSynchronized(SimpleFluidContent.STREAM_CODEC));

    private ModDataComponents() {}

    static void init() {}
}
