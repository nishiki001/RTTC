package io.github.nishiki001.rttc.content.pipe;

import net.minecraft.world.level.block.Block;
import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.registry.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Hands fluids on, see {@link FluidNetwork}. Pumps and boilers push into it; a {@link FluidExtractorBlock} also empties tanks. */
public class FluidPipeBlock extends PipeShapeBlock {
    public FluidPipeBlock(Properties properties) {
        this(false, properties);
    }

    protected FluidPipeBlock(boolean extractor, Properties properties) {
        super(Capabilities.FluidHandler.BLOCK, extractor, properties);
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(FluidPipeBlock::new);
    }

    @Override
    protected boolean isPipe(Block block) {
        return block instanceof FluidPipeBlock;
    }

    /** Also when it only connects differently. */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level instanceof ServerLevel server) {
            server.getData(ModAttachments.FLUID_NETWORKS).changed(pos);
            if (!state.is(oldState.getBlock())) { // there is no block entity that would do it: boilers and pumps remember what was here
                server.invalidateCapabilities(pos);
            }
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (level instanceof ServerLevel server && !(newState.getBlock() instanceof FluidPipeBlock)) { // else onPlace does it
            server.getData(ModAttachments.FLUID_NETWORKS).changed(pos);
            server.invalidateCapabilities(pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /** Where pumps, boilers and other mods' machines push into the pipe. Nothing can be taken out of it. */
    public record Entrance(Level level, BlockPos pos, Direction side) implements IFluidHandler {
        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return fill(resource, action, true);
        }

        /** Without storage, tanks get nothing. */
        public int fill(FluidStack resource, FluidAction action, boolean storage) {
            FluidNetwork network = this.level instanceof ServerLevel server ? FluidNetworks.at(server, this.pos) : null;
            return network == null ? 0 : network.fill(resource, action, this.pos.relative(this.side), storage);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return true;
        }
    }
}
