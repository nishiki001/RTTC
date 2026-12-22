package io.github.nishiki001.rttc.content.fluid;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Never ticks. Players are told only when it looks different, and comparators when their signal changes. */
public class TankBlockEntity extends BlockEntity {
    /** As many different heights can be seen. */
    private static final int STEPS = 64;

    private FluidStack shown = FluidStack.EMPTY;
    private int shownStep, signal;

    public final FluidTank tank;

    public TankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TANK.get(), pos, state);
        this.tank = new FluidTank(((TankBlock) state.getBlock()).material.buckets * FluidType.BUCKET_VOLUME) {
            @Override
            protected void onContentsChanged() {
                changed();
            }
        };
    }

    private void changed() {
        if (this.level == null || this.level.isClientSide) {
            return;
        }
        this.level.blockEntityChanged(this.worldPosition);
        if (this.signal != signal()) {
            this.signal = signal();
            this.level.updateNeighbourForOutputSignal(this.worldPosition, getBlockState().getBlock());
        }
        if (this.shownStep != step(STEPS) || !FluidStack.isSameFluidSameComponents(this.shown, this.tank.getFluid())) {
            remember();
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private void remember() {
        this.shown = this.tank.getFluid().copy();
        this.shownStep = step(STEPS);
        this.signal = signal();
    }

    /** How full it is, from 0 (only when empty) to {@code steps}. */
    private int step(int steps) {
        return Mth.positiveCeilDiv(this.tank.getFluidAmount() * steps, this.tank.getCapacity());
    }

    int signal() {
        return step(15);
    }

    /** From 0 to 1, for the renderer. */
    public float level() {
        return this.tank.getFluidAmount() / (float) this.tank.getCapacity();
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!this.tank.isEmpty()) { // or an emptied tank wouldn't stack with a new one
            components.set(ModDataComponents.FLUID.get(), SimpleFluidContent.copyOf(this.tank.getFluid()));
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput components) {
        super.applyImplicitComponents(components);
        this.tank.setFluid(components.getOrDefault(ModDataComponents.FLUID.get(), SimpleFluidContent.EMPTY).copy());
        remember();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove("Fluid");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.tank.writeToNBT(registries, tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.tank.readFromNBT(registries, tag);
        remember();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
