package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Steam for a few blows of a whistle or calliope. */
public class WhistleBlockEntity extends BlockEntity {
    /** In mB. A blow takes as much as an engine in 2 seconds. */
    public static final int BLOW = 40 * BoilerBlockEntity.MB, CAPACITY = 4 * BLOW;

    private final FluidTank tank = new FluidTank(CAPACITY, f -> f.is(ModFluids.STEAM)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    /** For boilers and pipes. */
    public final IFluidHandler inlet = TankAccess.fillOnly(this.tank);

    public WhistleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WHISTLE.get(), pos, state);
    }

    /** Whether there was this much. */
    boolean blow(int steam) {
        return this.tank.getFluidAmount() >= steam && !this.tank.drain(steam, IFluidHandler.FluidAction.EXECUTE).isEmpty();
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
    }
}
