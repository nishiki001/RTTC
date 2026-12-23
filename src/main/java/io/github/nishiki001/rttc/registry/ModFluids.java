package io.github.nishiki001.rttc.registry;

import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Steam only exists in tanks and pipes, so it has no block and no bucket; the others are {@link Liquid liquids}. */
public final class ModFluids {
    public static final DeferredHolder<FluidType, FluidType> STEAM_TYPE = ModRegistries.FLUID_TYPES.register("steam",
            () -> new FluidType(FluidType.Properties.create().density(-1000).viscosity(200).temperature(400).canSwim(false).canDrown(false).canPushEntity(false)));
    public static final DeferredHolder<Fluid, FlowingFluid> STEAM = ModRegistries.FLUIDS.register("steam", () -> new BaseFlowingFluid.Source(steam()));
    /** Never used, but a fluid has to have one. */
    private static final DeferredHolder<Fluid, FlowingFluid> FLOWING_STEAM =
            ModRegistries.FLUIDS.register("flowing_steam", () -> new BaseFlowingFluid.Flowing(steam()));

    /** Out of the coke oven. Thick: it flows slowly and not far. */
    public static final Liquid CREOSOTE = new Liquid("creosote", 1100, 3000, 15, 2, MapColor.COLOR_BROWN);
    public static final Liquid OIL = new Liquid("oil", 900, 4000, 20, 2, MapColor.COLOR_BLACK);
    /** Out of the refinery. */
    public static final Liquid DIESEL = new Liquid("diesel", 850, 1200, 5, 1, MapColor.COLOR_ORANGE);
    public static final Liquid TAR = new Liquid("tar", 1200, 8000, 30, 3, MapColor.COLOR_BLACK);
    /** Out of the experience drain. */
    public static final Liquid EXPERIENCE = new Liquid("liquid_experience", 1000, 1000, 5, 1, MapColor.COLOR_LIGHT_GREEN);

    private ModFluids() {}

    private static BaseFlowingFluid.Properties steam() {
        return new BaseFlowingFluid.Properties(STEAM_TYPE, STEAM, FLOWING_STEAM);
    }

    static void init() {}
}
