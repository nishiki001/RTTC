package io.github.nishiki001.rttc.multiblock;

import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.EmptyFluidHandler;

/** Looks for its controller only when somebody moves a fluid. */
public class FluidHatchBlockEntity extends HatchBlockEntity<IFluidHandler> {
    /** What pipes and actuators see; what they may do with it is up to the machine. */
    public final IFluidHandler tank = new TankAccess(this::findTank, true, true);

    public FluidHatchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLUID_HATCH.get(), pos, state);
    }

    private IFluidHandler findTank() {
        IFluidHandler tank = find();
        return tank == null ? EmptyFluidHandler.INSTANCE : tank;
    }

    @Override
    protected IFluidHandler behind(HatchedMultiblock machine) {
        return machine.tankBehind(this.worldPosition);
    }
}
