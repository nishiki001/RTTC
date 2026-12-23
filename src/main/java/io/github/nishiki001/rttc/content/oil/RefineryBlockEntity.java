package io.github.nishiki001.rttc.content.oil;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/** Makes rocket fuel out of kerosene, or out of twice as much ethanol for those who would rather have a field than a well. */
public class RefineryBlockEntity extends RefiningBlockEntity {
    public static final int WATTS = 4000;
    /** In mB a second: this much rocket fuel, out of as much kerosene or of this much ethanol. */
    public static final int AMOUNT = 50, ETHANOL = 100;

    public final FluidTank raw = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.KEROSENE.source) || f.is(ModFluids.ETHANOL.source)), fuel = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.ROCKET_FUEL.source));
    private final IFluidHandler inlet = TankAccess.fillOnly(this.raw), outlet = TankAccess.drainOnly(this.fuel);

    public RefineryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REFINERY.get(), pos, state, WATTS);
    }

    private Direction facing() {
        return getBlockState().getValue(RefineryBlock.FACING);
    }

    private int needed() {
        return this.raw.getFluid().is(ModFluids.ETHANOL.source) ? ETHANOL : AMOUNT;
    }

    @Nullable
    @Override
    protected Component problem() {
        String problem = this.raw.isEmpty() || this.raw.getFluidAmount() < needed() ? "no_kerosene" : this.fuel.getSpace() < AMOUNT ? "full" : this.energy.energy() < WATTS ? "no_power" : null;
        return problem == null ? null : Component.translatable("message.rttc.refinery." + problem);
    }

    @Override
    protected boolean isWhole(ServerLevel level) {
        return RefineryBlock.PATTERN.status(level, this.worldPosition, facing()) == MultiblockPattern.Status.FORMED;
    }

    @Override
    protected int watts() {
        return WATTS;
    }

    @Override
    protected void work() {
        this.raw.drain(needed(), IFluidHandler.FluidAction.EXECUTE);
        this.fuel.fill(new FluidStack(ModFluids.ROCKET_FUEL.source, AMOUNT), IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    protected boolean hasProducts() {
        return !this.fuel.isEmpty();
    }

    @Override
    protected boolean push(ServerLevel level) {
        return push(level, RefineryBlock.leftHatch(this.worldPosition, facing()), this.fuel) | push(level, RefineryBlock.rightHatch(this.worldPosition, facing()), this.fuel);
    }

    @Override
    protected int look() {
        return step(this.raw) * (STEPS + 1) + step(this.fuel);
    }

    @Override
    public Component describe() {
        Component problem = problem();
        return problem != null ? problem : Component.translatable("message.rttc.refinery.running");
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return hatch.equals(RefineryBlock.backHatch(this.worldPosition, facing())) ? this.inlet
                : hatch.equals(RefineryBlock.leftHatch(this.worldPosition, facing())) || hatch.equals(RefineryBlock.rightHatch(this.worldPosition, facing())) ? this.outlet : null;
    }

    @Override
    protected void saveLook(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("raw", this.raw.writeToNBT(registries, new CompoundTag()));
        tag.put("fuel", this.fuel.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.raw.readFromNBT(registries, tag.getCompound("raw"));
        this.fuel.readFromNBT(registries, tag.getCompound("fuel"));
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.raw).tank(this.fuel);
    }
}
