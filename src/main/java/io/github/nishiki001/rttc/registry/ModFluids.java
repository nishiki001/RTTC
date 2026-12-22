package io.github.nishiki001.rttc.registry;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Steam only exists in tanks and pipes, so it has no block and no bucket. */
public final class ModFluids {
    public static final DeferredHolder<FluidType, FluidType> STEAM_TYPE = ModRegistries.FLUID_TYPES.register("steam",
            () -> new FluidType(FluidType.Properties.create().density(-1000).viscosity(200).temperature(400).canSwim(false).canDrown(false).canPushEntity(false)));
    public static final DeferredHolder<Fluid, FlowingFluid> STEAM = ModRegistries.FLUIDS.register("steam", () -> new BaseFlowingFluid.Source(steam()));
    /** Never used, but a fluid has to have one. */
    private static final DeferredHolder<Fluid, FlowingFluid> FLOWING_STEAM =
            ModRegistries.FLUIDS.register("flowing_steam", () -> new BaseFlowingFluid.Flowing(steam()));

    /** Tar out of the coke oven. */
    public static final DeferredHolder<FluidType, FluidType> CREOSOTE_TYPE = ModRegistries.FLUID_TYPES.register("creosote",
            () -> new FluidType(FluidType.Properties.create().density(1100).viscosity(3000).canExtinguish(false)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));
    public static final DeferredHolder<Fluid, FlowingFluid> CREOSOTE = ModRegistries.FLUIDS.register("creosote", () -> new BaseFlowingFluid.Source(creosote()));
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_CREOSOTE =
            ModRegistries.FLUIDS.register("flowing_creosote", () -> new BaseFlowingFluid.Flowing(creosote()));

    private ModFluids() {}

    private static BaseFlowingFluid.Properties steam() {
        return new BaseFlowingFluid.Properties(STEAM_TYPE, STEAM, FLOWING_STEAM);
    }

    /** Thick: it flows slowly and not far. */
    private static BaseFlowingFluid.Properties creosote() {
        return new BaseFlowingFluid.Properties(CREOSOTE_TYPE, CREOSOTE, FLOWING_CREOSOTE).block(ModBlocks.CREOSOTE).bucket(ModItems.CREOSOTE_BUCKET)
                .tickRate(15).levelDecreasePerBlock(2);
    }

    static void init() {}
}
