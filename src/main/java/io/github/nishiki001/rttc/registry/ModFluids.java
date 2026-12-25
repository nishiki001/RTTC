package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.potion.PotionFluid;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Steam, air and nitrogen only exist in tanks and pipes, so they have no block and no bucket; the others are {@link Liquid liquids}. */
public final class ModFluids {
    public static final DeferredHolder<Fluid, FlowingFluid> STEAM = piped("steam", -1000, 200, 400);
    public static final DeferredHolder<Fluid, FlowingFluid> COMPRESSED_AIR = piped("compressed_air", -100, 200, 300);
    public static final DeferredHolder<Fluid, FlowingFluid> LIQUID_NITROGEN = piped("liquid_nitrogen", 800, 200, 77);

    /** Out of the distillation tower, for boilers. */
    public static final DeferredHolder<Fluid, FlowingFluid> PETROLEUM_GAS = piped("petroleum_gas", -500, 200, 300);
    /** Out of the electrolyzer, for oxygen vents. */
    public static final DeferredHolder<Fluid, FlowingFluid> OXYGEN = piped("oxygen", -500, 200, 300);

    /** Out of water in the electrolyzer, for the fusion reactor, and what it makes of it. */
    public static final DeferredHolder<Fluid, FlowingFluid> DEUTERIUM = piped("deuterium", -800, 100, 300);
    public static final DeferredHolder<Fluid, FlowingFluid> HELIUM = piped("helium", -800, 100, 300);
    /** Out of the cooling tower, for steam turbines. */
    public static final DeferredHolder<Fluid, FlowingFluid> COOLING_WATER = piped("cooling_water", 1000, 1000, 285);

    /** Out of the brewing vat. What is in it is a component of the stack, as with a bottle. */
    public static final DeferredHolder<Fluid, FlowingFluid> POTION = piped("potion", () -> new FluidType(properties(1000, 1000, 300)) {
        @Override
        public Component getDescription(FluidStack fluid) {
            return PotionFluid.name(PotionFluid.contents(fluid));
        }
    });

    /** Out of the coke oven. Thick: it flows slowly and not far. */
    public static final Liquid CREOSOTE = new Liquid("creosote", 1100, 3000, 15, 2, MapColor.COLOR_BROWN);
    public static final Liquid OIL = new Liquid("oil", 900, 4000, 20, 2, MapColor.COLOR_BLACK);
    /** Out of the distillation tower. */
    public static final Liquid DIESEL = new Liquid("diesel", 850, 1200, 5, 1, MapColor.COLOR_ORANGE);
    public static final Liquid TAR = new Liquid("tar", 1200, 8000, 30, 3, MapColor.COLOR_BLACK);
    public static final Liquid KEROSENE = new Liquid("kerosene", 810, 1100, 5, 1, MapColor.SAND);
    /** Out of the fermenter, the seed press and the bio refinery. */
    public static final Liquid ETHANOL = new Liquid("ethanol", 790, 1000, 5, 1, MapColor.QUARTZ);
    public static final Liquid PLANT_OIL = new Liquid("plant_oil", 920, 2500, 10, 1, MapColor.COLOR_YELLOW);
    public static final Liquid BIODIESEL = new Liquid("biodiesel", 880, 1200, 5, 1, MapColor.COLOR_LIGHT_GREEN);
    /** Out of the refinery. */
    public static final Liquid ROCKET_FUEL = new Liquid("rocket_fuel", 820, 1000, 5, 1, MapColor.COLOR_RED);
    /** Out of the mixing tank: moon dust dissolved in water. */
    public static final Liquid LUNAR_SOLUTION = new Liquid("lunar_solution", 1050, 1200, 5, 1, MapColor.COLOR_LIGHT_GRAY);
    /** Out of the evaporator: water with a lot of salt in it. */
    public static final Liquid BRINE = new Liquid("brine", 1200, 1200, 5, 1, MapColor.TERRACOTTA_WHITE);
    /** Out of the experience drain. */
    public static final Liquid EXPERIENCE = new Liquid("liquid_experience", 1000, 1000, 5, 1, MapColor.COLOR_LIGHT_GREEN);

    private ModFluids() {}

    /** A flowing one is never used, but a fluid has to have it. */
    private static DeferredHolder<Fluid, FlowingFluid> piped(String name, int density, int viscosity, int kelvin) {
        return piped(name, () -> new FluidType(properties(density, viscosity, kelvin)));
    }

    private static FluidType.Properties properties(int density, int viscosity, int kelvin) {
        return FluidType.Properties.create().density(density).viscosity(viscosity).temperature(kelvin).canSwim(false).canDrown(false).canPushEntity(false);
    }

    private static DeferredHolder<Fluid, FlowingFluid> piped(String name, Supplier<FluidType> kind) {
        Holder<FluidType> type = ModRegistries.FLUID_TYPES.register(name, kind);
        Supplier<Fluid> still = DeferredHolder.create(Registries.FLUID, RTTC.id(name)), flowing = DeferredHolder.create(Registries.FLUID, RTTC.id("flowing_" + name));
        Supplier<BaseFlowingFluid.Properties> properties = () -> new BaseFlowingFluid.Properties(type::value, still, flowing);
        ModRegistries.FLUIDS.register("flowing_" + name, () -> new BaseFlowingFluid.Flowing(properties.get()));
        return ModRegistries.FLUIDS.register(name, () -> new BaseFlowingFluid.Source(properties.get()));
    }

    static void init() {}
}
