package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.oil.RefiningBlockEntity;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.machine.InputSlot;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.multiblock.FluidHatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.HatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/** Dissolves Moon Dust in water to make Lunar Solution, 100 mB a second for 2 kW at 100 V. One Moon Dust lasts for 250 mB. */
public class MixingTankBlockEntity extends RefiningBlockEntity {
    public static final int WATTS = 2000;
    /** In mB a second: water in and Lunar Solution out. */
    public static final int AMOUNT = 100;
    /** In mB of Lunar Solution from one block of Moon Dust. */
    public static final int DUST = 250;

    public final FluidTank water = new SavedTank(this, CAPACITY, f -> f.is(Fluids.WATER));
    public final FluidTank solution = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.LUNAR_SOLUTION.source));
    public final InputSlot dust = new InputSlot(this, stack -> stack.is(ModItems.MOON_DUST));
    /** On the client. */
    public final Spin spin = new Spin(12);
    private final IFluidHandler tanks = new Tanks();
    private final List<BlockPos> hatches = new ArrayList<>();
    /** What is left of the last piece of Moon Dust, in mB. */
    private int dustLeft;

    public MixingTankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MIXING_TANK.get(), pos, state, WATTS);
    }

    @Nullable
    @Override
    protected Component problem() {
        String problem = this.water.getFluidAmount() < AMOUNT ? "no_water"
                : this.dustLeft < AMOUNT && this.dust.stack().isEmpty() ? "no_dust"
                : this.solution.getSpace() < AMOUNT ? "full"
                : this.energy.energy() < WATTS ? "no_power" : null;
        return problem == null ? null : Component.translatable("message.rttc.mixing_tank." + problem);
    }

    @Override
    protected boolean isWhole(ServerLevel level) {
        Direction facing = getBlockState().getValue(MixingTankBlock.FACING);
        if (MixingTankBlock.PATTERN.status(level, this.worldPosition, facing) != MultiblockPattern.Status.FORMED) {
            return false;
        }
        this.hatches.clear();
        MixingTankBlock.PATTERN.forEach(this.worldPosition, facing, (pos, part) -> {
            if (level.getBlockEntity(pos) instanceof HatchBlockEntity<?> hatch) {
                hatch.claim(level, this.worldPosition);
                if (hatch instanceof FluidHatchBlockEntity) {
                    this.hatches.add(pos);
                }
            }
        });
        return true;
    }

    @Override
    protected int watts() {
        return WATTS;
    }

    @Override
    protected void work() {
        if (this.dustLeft < AMOUNT) {
            this.dust.use(1);
            this.dustLeft += DUST;
        }
        this.dustLeft -= AMOUNT;
        this.water.drain(AMOUNT, IFluidHandler.FluidAction.EXECUTE);
        this.solution.fill(new FluidStack(ModFluids.LUNAR_SOLUTION.source, AMOUNT), IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    protected boolean hasProducts() {
        return !this.solution.isEmpty();
    }

    @Override
    protected boolean push(ServerLevel level) {
        boolean taken = false;
        for (BlockPos hatch : this.hatches) {
            taken |= push(level, hatch, this.solution);
        }
        return taken;
    }

    @Override
    protected int look() {
        return step(this.water) * (STEPS + 1) + step(this.solution);
    }

    @Override
    public Component describe() {
        Component problem = problem();
        return problem != null ? problem : Component.translatable("message.rttc.mixing_tank.running");
    }

    /** Any place in the bottom or top layer except the controller and the middle of the bottom. */
    private boolean isHatchSpot(BlockPos pos) {
        Direction facing = getBlockState().getValue(MixingTankBlock.FACING);
        BlockPos middle = this.worldPosition.relative(facing.getOpposite());
        int dy = pos.getY() - this.worldPosition.getY();
        if (dy != 0 && dy != 3 || Math.abs(pos.getX() - middle.getX()) > 1 || Math.abs(pos.getZ() - middle.getZ()) > 1) {
            return false;
        }
        return dy == 3 || !pos.equals(this.worldPosition) && !pos.equals(middle);
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return isHatchSpot(hatch) ? this.tanks : null;
    }

    @Nullable
    @Override
    public IItemHandler itemsBehind(BlockPos hatch) {
        return isHatchSpot(hatch) ? this.dust : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("dust", this.dust.serializeNBT(registries));
        tag.putInt("dust_left", this.dustLeft);
    }

    @Override
    protected void saveLook(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("water", this.water.writeToNBT(registries, new CompoundTag()));
        tag.put("solution", this.solution.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.water.readFromNBT(registries, tag.getCompound("water"));
        this.solution.readFromNBT(registries, tag.getCompound("solution"));
        if (tag.contains("dust")) {
            this.dust.deserializeNBT(registries, tag.getCompound("dust"));
        }
        if (tag.contains("dust_left")) {
            this.dustLeft = Math.max(0, tag.getInt("dust_left"));
        }
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.water).tank(this.solution).in(this.dust, 0);
    }

    /** Water goes in, Lunar Solution comes out, through every fluid hatch. */
    private final class Tanks implements IFluidHandler {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? MixingTankBlockEntity.this.water.getFluid() : MixingTankBlockEntity.this.solution.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && MixingTankBlockEntity.this.water.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return MixingTankBlockEntity.this.water.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return MixingTankBlockEntity.this.solution.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return MixingTankBlockEntity.this.solution.drain(maxDrain, action);
        }
    }
}
