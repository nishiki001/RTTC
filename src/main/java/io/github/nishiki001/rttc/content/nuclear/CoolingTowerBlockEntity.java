package io.github.nishiki001.rttc.content.nuclear;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.multiblock.FluidHatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import it.unimi.dsi.fastutil.HashCommon;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Works once a second, and only as much as somebody takes. */
public class CoolingTowerBlockEntity extends BlockEntity implements Panelled, HatchedMultiblock, ElectricBlock.Ticking, Described {
    /** In mB a second: enough for four turbines. */
    public static final int RATE = 4 * 20 * SteamTurbineBlockEntity.COOLING;
    private static final int INTERVAL = 20, CAPACITY = 4 * FluidType.BUCKET_VOLUME;

    private final SavedTank water = new SavedTank(this, CAPACITY, f -> f.is(FluidTags.WATER));
    private final SavedTank cooled = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.COOLING_WATER));
    private boolean leftFirst;
    private final IFluidHandler inlet = TankAccess.fillOnly(this.water), outlet = TankAccess.drainOnly(this.cooled);

    public CoolingTowerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COOLING_TOWER.get(), pos, state);
    }

    @Override
    public void serverTick() {
        if (Math.floorMod(this.level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()), INTERVAL) != 0) {
            return;
        }
        ServerLevel level = (ServerLevel) this.level;
        BlockState state = getBlockState();
        boolean works = false;
        boolean busy = !this.water.isEmpty() || !this.cooled.isEmpty();
        if (busy && CoolingTowerBlock.PATTERN.status(level, this.worldPosition, state.getValue(CoolingTowerBlock.FACING)) == MultiblockPattern.Status.FORMED) {
            int made = this.water.drain(Math.min(RATE, this.cooled.getSpace()), IFluidHandler.FluidAction.EXECUTE).getAmount();
            if (made > 0) {
                this.cooled.fill(new FluidStack(ModFluids.COOLING_WATER, made), IFluidHandler.FluidAction.EXECUTE);
            }
            works = made > 0 | push(level, state);
        }
        if (state.getValue(CoolingTowerBlock.LIT) != works) {
            level.setBlockAndUpdate(this.worldPosition, state.setValue(CoolingTowerBlock.LIT, works));
        }
    }

    /** Returns whether anybody took some. Each side is the first one every other time. */
    private boolean push(ServerLevel level, BlockState state) {
        this.leftFirst = !this.leftFirst;
        Direction first = this.leftFirst ? state.getValue(CoolingTowerBlock.FACING).getClockWise() : state.getValue(CoolingTowerBlock.FACING).getCounterClockWise();
        BlockPos middle = CoolingTowerBlock.middle(state, this.worldPosition);
        boolean taken = false;
        for (Direction side : new Direction[] {first, first.getOpposite()}) {
            if (!this.cooled.isEmpty() && level.getBlockEntity(middle.relative(side, CoolingTowerBlock.RADIUS)) instanceof FluidHatchBlockEntity hatch) {
                taken |= hatch.push(level, this.cooled);
            }
        }
        return taken;
    }

    @Override
    public Component describe() {
        return Component.translatable("message.rttc.cooling_tower." + (getBlockState().getValue(CoolingTowerBlock.LIT) ? "running" : this.cooled.getSpace() == 0 ? "idle" : "no_water"));
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        Direction facing = getBlockState().getValue(CoolingTowerBlock.FACING);
        BlockPos middle = CoolingTowerBlock.middle(getBlockState(), this.worldPosition);
        return hatch.equals(middle.relative(facing.getOpposite(), CoolingTowerBlock.RADIUS)) ? this.inlet
                : hatch.equals(middle.relative(facing.getClockWise(), CoolingTowerBlock.RADIUS)) || hatch.equals(middle.relative(facing.getCounterClockWise(), CoolingTowerBlock.RADIUS)) ? this.outlet : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("water", this.water.writeToNBT(registries, new CompoundTag()));
        tag.put("cooled", this.cooled.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.water.readFromNBT(registries, tag.getCompound("water"));
        this.cooled.readFromNBT(registries, tag.getCompound("cooled"));
    }

    @Override
    public void panel(Panel panel) {
        panel.tank(this.water).tank(this.cooled);
    }
}
