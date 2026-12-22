package io.github.nishiki001.rttc.registry;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Fluids that only exist in tanks and pipes: no block and no bucket. */
public final class ModFluids {
    public static final DeferredHolder<FluidType, FluidType> STEAM_TYPE = ModRegistries.FLUID_TYPES.register("steam",
            () -> new FluidType(FluidType.Properties.create().density(-1000).viscosity(200).temperature(400).canSwim(false).canDrown(false).canPushEntity(false)));
    public static final DeferredHolder<Fluid, FlowingFluid> STEAM = ModRegistries.FLUIDS.register("steam", () -> new BaseFlowingFluid.Source(steam()));
    /** Never used, but a fluid has to have one. */
    private static final DeferredHolder<Fluid, FlowingFluid> FLOWING_STEAM =
            ModRegistries.FLUIDS.register("flowing_steam", () -> new BaseFlowingFluid.Flowing(steam()));

    private ModFluids() {}

    private static BaseFlowingFluid.Properties steam() {
        return new BaseFlowingFluid.Properties(STEAM_TYPE, STEAM, FLOWING_STEAM);
    }

    static void init() {}
}
