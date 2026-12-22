package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/** Twice a second, pushes half a bucket out of a tank next to it into its pipes. A redstone signal stops it. */
public class FluidExtractorBlockEntity extends BlockEntity {
    private static final int INTERVAL = 10;
    /** In mB each time. */
    public static final int STROKE = 500;

    private final Neighbours<IFluidHandler> tanks = new Neighbours<>(this, Capabilities.FluidHandler.BLOCK);
    private int next; // the side it looks at first

    public FluidExtractorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLUID_EXTRACTOR.get(), pos, state);
    }

    void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if ((level.getGameTime() + (this.worldPosition.hashCode() & 0xFF)) % INTERVAL != 0 || level.hasNeighborSignal(this.worldPosition)) {
            return;
        }
        FluidNetwork network = FluidNetworks.at(level, this.worldPosition);
        Direction[] sides = Direction.values();
        for (int i = 0; network != null && i < sides.length; i++) {
            Direction side = sides[(this.next + i) % sides.length];
            BlockPos from = this.worldPosition.relative(side);
            if (PipeShapeBlock.isConnected(getBlockState(), side) && !(level.getBlockState(from).getBlock() instanceof FluidPipeBlock)
                    && move(this.tanks.at(level, side), network, from)) {
                this.next = (side.ordinal() + 1) % sides.length;
                return;
            }
        }
    }

    private static boolean move(IFluidHandler tank, FluidNetwork network, BlockPos from) {
        FluidStack offered = tank == null ? FluidStack.EMPTY : tank.drain(STROKE, FluidAction.SIMULATE);
        int room = network.fill(offered, FluidAction.SIMULATE, from, true);
        if (room <= 0) {
            return false;
        }
        FluidStack taken = tank.drain(offered.copyWithAmount(room), FluidAction.EXECUTE);
        int left = taken.getAmount() - network.fill(taken, FluidAction.EXECUTE, from, true);
        if (left > 0) { // somebody promised too much
            tank.fill(taken.copyWithAmount(left), FluidAction.EXECUTE);
        }
        return true;
    }
}
