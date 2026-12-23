package io.github.nishiki001.rttc.content.biofuel;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.content.oil.RefineryBlock;
import io.github.nishiki001.rttc.content.oil.RefiningBlockEntity;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import javax.annotation.Nullable;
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

/** Makes biodiesel out of plant oil and a little ethanol. Either may go into either side, so nobody has to know which is which. */
public class BioRefineryBlockEntity extends RefiningBlockEntity {
    public static final int WATTS = 2000;
    /** In mB a second. It makes as much as goes in. */
    public static final int OIL = 40, ETHANOL = 10, AMOUNT = OIL + ETHANOL;

    public final FluidTank oil = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.PLANT_OIL.source)), ethanol = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.ETHANOL.source));
    public final FluidTank fuel = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.BIODIESEL.source));
    private final IFluidHandler inlet = new Inlet(), outlet = TankAccess.drainOnly(this.fuel);

    public BioRefineryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BIO_REFINERY.get(), pos, state, WATTS);
    }

    private Direction facing() {
        return getBlockState().getValue(RefineryBlock.FACING);
    }

    @Nullable
    @Override
    protected Component problem() {
        String problem = this.oil.getFluidAmount() < OIL ? "no_oil" : this.ethanol.getFluidAmount() < ETHANOL ? "no_ethanol"
                : this.fuel.getSpace() < AMOUNT ? "full" : this.energy.energy() < WATTS ? "no_power" : null;
        return problem == null ? null : Component.translatable("message.rttc.bio_refinery." + problem);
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
        this.oil.drain(OIL, IFluidHandler.FluidAction.EXECUTE);
        this.ethanol.drain(ETHANOL, IFluidHandler.FluidAction.EXECUTE);
        this.fuel.fill(new FluidStack(ModFluids.BIODIESEL.source, AMOUNT), IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    protected boolean hasProducts() {
        return !this.fuel.isEmpty();
    }

    @Override
    protected boolean push(ServerLevel level) {
        return push(level, RefineryBlock.backHatch(this.worldPosition, facing()), this.fuel);
    }

    @Override
    protected int look() {
        return (step(this.oil) * (STEPS + 1) + step(this.ethanol)) * (STEPS + 1) + step(this.fuel);
    }

    @Override
    public Component describe() {
        Component problem = problem();
        return problem != null ? problem : Component.translatable("message.rttc.bio_refinery.running");
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return hatch.equals(RefineryBlock.backHatch(this.worldPosition, facing())) ? this.outlet
                : hatch.equals(RefineryBlock.leftHatch(this.worldPosition, facing())) || hatch.equals(RefineryBlock.rightHatch(this.worldPosition, facing())) ? this.inlet : null;
    }

    @Override
    protected void saveLook(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("oil", this.oil.writeToNBT(registries, new CompoundTag()));
        tag.put("ethanol", this.ethanol.writeToNBT(registries, new CompoundTag()));
        tag.put("fuel", this.fuel.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.oil.readFromNBT(registries, tag.getCompound("oil"));
        this.ethanol.readFromNBT(registries, tag.getCompound("ethanol"));
        this.fuel.readFromNBT(registries, tag.getCompound("fuel"));
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.oil).tank(this.ethanol).tank(this.fuel);
    }

    private final class Inlet implements IFluidHandler {
        private FluidTank tank(int slot) {
            return slot == 0 ? BioRefineryBlockEntity.this.oil : BioRefineryBlockEntity.this.ethanol;
        }

        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int slot) {
            return tank(slot).getFluid();
        }

        @Override
        public int getTankCapacity(int slot) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int slot, FluidStack stack) {
            return tank(slot).isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return tank(0).fill(resource, action) + tank(1).fill(resource, action); // each takes only its own
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}
