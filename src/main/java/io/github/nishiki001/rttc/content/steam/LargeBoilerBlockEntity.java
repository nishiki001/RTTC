package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockSizes;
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

/** As much steam as several small boilers for less coal, but it has to heat up first. Bronze or steel walls decide how strong it is. When a wall is missing it stands still, but keeps what it has. */
public class LargeBoilerBlockEntity extends BoilerBlockEntity implements HatchedMultiblock {
    private static final int SECOND = 20;

    private final MultiblockSizes sizes = new MultiblockSizes(LargeBoilerBlock.SIZES);
    private final MultiblockWatch watch = new MultiblockWatch(this.sizes, this::lookAtWalls);
    /** 1 mB burns for as long as a tick of a small boiler: 1.6 buckets are worth a piece of coal. */
    public final FluidTank gas = new SavedTank(this, 4 * FluidType.BUCKET_VOLUME, f -> f.is(ModFluids.PETROLEUM_GAS));
    private final IFluidHandler gasInlet = TankAccess.fillOnly(this.gas);
    private final IFluidHandler water = TankAccess.fillOnly(this.tank), steam = TankAccess.drainOnly(this.pipes);

    public LargeBoilerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LARGE_BOILER.get(), pos, state, BoilerTier.BRONZE.size, BoilerTier.BRONZE.coal, BoilerTier.BRONZE.warmUp);
    }

    private BoilerTier tier() {
        return BoilerTier.values()[this.sizes.current()];
    }

    /** Its walls are what makes it strong. The front goes with them. */
    private void lookAtWalls() {
        boolean steel = tier() == BoilerTier.STEEL;
        if (getBlockState().getValue(LargeBoilerBlock.STEEL) != steel) {
            setStrength(tier().size, tier().coal, tier().warmUp);
            this.level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(LargeBoilerBlock.STEEL, steel));
            setChanged();
        }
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
        int gas = this.gas.drain(SECOND * tier().coal, IFluidHandler.FluidAction.EXECUTE).getAmount();
        return gas > 0 ? gas : super.burnMore();
    }

    /** Water at the back, steam at the top, and gas anywhere else in the firebox. */
    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return hatch.equals(LargeBoilerBlock.waterHatch(getBlockState(), this.worldPosition)) ? this.water
                : hatch.equals(LargeBoilerBlock.steamHatch(getBlockState(), this.worldPosition)) ? this.steam
                : hatch.getY() == this.worldPosition.getY() && this.sizes.pattern().isWall(this.worldPosition, getBlockState().getValue(LargeBoilerBlock.FACING), hatch)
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
        tag.putInt("size", this.sizes.current());
        tag.put("gas", this.gas.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        this.sizes.setCurrent(tag.getInt("size"));
        setStrength(tier().size, tier().coal, tier().warmUp);
        super.loadAdditional(tag, registries);
        this.gas.readFromNBT(registries, tag.getCompound("gas"));
    }
}
