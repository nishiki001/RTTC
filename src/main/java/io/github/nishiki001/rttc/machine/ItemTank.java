package io.github.nishiki001.rttc.machine;

import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.function.Predicate;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

/** In something one carries that runs on a liquid or a gas. Pipes and tanks can only fill it. */
public class ItemTank extends FluidHandlerItemStack {
    private final Predicate<FluidStack> valid;

    public ItemTank(ItemStack stack, int capacity, Predicate<FluidStack> valid) {
        super(ModDataComponents.FLUID, stack, capacity);
        this.valid = valid;
    }

    /** In mB. */
    public static int amount(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.FLUID.get(), SimpleFluidContent.EMPTY).getAmount();
    }

    /** The item itself takes some out. */
    public static void use(ItemStack stack, int amount) {
        FluidStack left = stack.getOrDefault(ModDataComponents.FLUID.get(), SimpleFluidContent.EMPTY).copy();
        left.shrink(amount);
        stack.set(ModDataComponents.FLUID.get(), SimpleFluidContent.copyOf(left));
    }

    @Override
    public boolean canFillFluidType(FluidStack fluid) {
        return this.valid.test(fluid);
    }

    @Override
    public boolean canDrainFluidType(FluidStack fluid) {
        return false;
    }
}
