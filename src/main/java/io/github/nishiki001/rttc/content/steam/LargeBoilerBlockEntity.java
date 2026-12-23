package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/** As much steam as several small boilers for less coal, but it has to heat up first. When a wall is missing it stands still, but keeps what it has. */
public class LargeBoilerBlockEntity extends BoilerBlockEntity implements HatchedMultiblock {
    private static final int SECOND = 20;

    private final MultiblockWatch watch;
    /** 1 mB burns for as long as a tick of a small boiler: 1.6 buckets are worth a piece of coal. */
    private final int gasPerSecond;
    public final FluidTank gas = new SavedTank(this, 4 * FluidType.BUCKET_VOLUME, f -> f.is(ModFluids.PETROLEUM_GAS));
    private final IFluidHandler gasInlet = TankAccess.fillOnly(this.gas);

    public LargeBoilerBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, ((LargeBoilerBlock) state.getBlock()).tier);
    }

    private LargeBoilerBlockEntity(BlockPos pos, BlockState state, BoilerTier tier) {
        super(ModBlockEntities.LARGE_BOILER.get(), pos, state, tier.size, tier.coal, tier.warmUp);
        this.watch = new MultiblockWatch(tier.pattern);
        this.gasPerSecond = SECOND * tier.coal;
    }

    @Override
    protected boolean isWhole() {
        return this.watch.whileRunning(this.level, this.worldPosition, getBlockState().getValue(LargeBoilerBlock.FACING)) == MultiblockPattern.Status.FORMED;
    }

    @Override
    protected BlockPos outlet() {
        return LargeBoilerBlock.steamHatch(getBlockState(), this.worldPosition).above();
    }

    @Override
    protected boolean hasFuel() {
        return !this.gas.isEmpty() || super.hasFuel();
    }

    /** Gas first; the coal is for when that runs out. */
    @Override
    protected int burnMore() {
        int gas = this.gas.drain(this.gasPerSecond, IFluidHandler.FluidAction.EXECUTE).getAmount();
        return gas > 0 ? gas : super.burnMore();
    }

    /** Water at the back, and gas anywhere else in the firebox. */
    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return hatch.equals(LargeBoilerBlock.waterHatch(getBlockState(), this.worldPosition)) ? this.water
                : hatch.getY() == this.worldPosition.getY() && ((LargeBoilerBlock) getBlockState().getBlock()).tier.pattern.isWall(this.worldPosition, getBlockState().getValue(LargeBoilerBlock.FACING), hatch)
                ? this.gasInlet : null;
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.gas);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("gas", this.gas.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.gas.readFromNBT(registries, tag.getCompound("gas"));
    }
}
