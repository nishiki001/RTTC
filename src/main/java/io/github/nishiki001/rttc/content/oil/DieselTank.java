package io.github.nishiki001.rttc.content.oil;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.registry.ModFluids;
import java.util.Locale;
import java.util.function.Predicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** What a vehicle with a diesel engine drives on: diesel or biodiesel, and whatever goes in becomes what is in there already. */
public final class DieselTank extends FluidTank {
    private static final String KEY = "diesel";
    /** Ticks of driving for 1 mB: a bucket for 200 seconds. */
    private static final int TICKS = 4;

    /** For pumps, pipes and players. */
    public final IFluidHandler inlet = TankAccess.fillOnly(this);
    private int driven;

    public DieselTank(int buckets) {
        super(buckets * FluidType.BUCKET_VOLUME, DieselTank::isDiesel);
    }

    public static boolean isDiesel(FluidStack fluid) {
        return fluid.is(ModFluids.DIESEL.source) || fluid.is(ModFluids.BIODIESEL.source);
    }

    /** The other kind as well, so that nobody has to empty a tank first. */
    private static FluidStack mixed(FluidTank tank, FluidStack more) {
        return !isDiesel(tank.getFluid()) || !isDiesel(more) ? more : tank.getFluid().copyWithAmount(more.getAmount());
    }

    /** The same for a machine. */
    public static SavedTank of(BlockEntity owner, int capacity) {
        return of(owner, capacity, DieselTank::isDiesel);
    }

    /** For one that can hold something else instead. */
    public static SavedTank of(BlockEntity owner, int capacity, Predicate<FluidStack> valid) {
        return new SavedTank(owner, capacity, valid) {
            @Override
            public int fill(FluidStack resource, FluidAction action) {
                return super.fill(mixed(this, resource), action);
            }
        };
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        return super.fill(mixed(this, resource), action);
    }

    /** Every tick while it drives. */
    public void burn() {
        if (++this.driven >= TICKS) {
            this.driven = 0;
            drain(1, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    /** For the player. */
    public String buckets() {
        return String.format(Locale.ROOT, "%.1f", getFluidAmount() / (float) FluidType.BUCKET_VOLUME);
    }

    public void save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put(KEY, writeToNBT(registries, new CompoundTag()));
    }

    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        readFromNBT(registries, tag.getCompound(KEY));
    }
}
