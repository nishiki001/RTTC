package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/** Remembers the tanks around it. */
public class FluidExtractorPipeBlockEntity extends FluidPipeBlockEntity implements Extractor {
    private final Neighbours<IFluidHandler> tanks = new Neighbours<>(this, Capabilities.FluidHandler.BLOCK);

    public FluidExtractorPipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLUID_EXTRACTOR_PIPE.get(), pos, state);
    }

    @Nullable
    private IFluidHandler source(ServerLevel level) {
        Direction side = getBlockState().getValue(SourceSide.SIDE);
        IFluidHandler tank = FluidPipeBlock.isConnected(getBlockState(), side) ? this.tanks.at(level, side) : null;
        return tank instanceof FluidPassage ? null : tank;
    }

    @Override
    public boolean extract(ServerLevel level, int force, boolean simulate) {
        return TankAccess.move(source(level), new FluidPipeBlock.Entrance(level, this.worldPosition, getBlockState().getValue(SourceSide.SIDE)), ActuatorBlockEntity.MB << force, simulate) > 0;
    }

    @Nullable
    @Override
    public Component problem(ServerLevel level) {
        boolean goal = false;
        for (Direction side : Direction.values()) {
            goal |= side != getBlockState().getValue(SourceSide.SIDE) && FluidPipeBlock.isConnected(getBlockState(), side) && this.tanks.at(level, side) != null;
        }
        return source(level) == null ? Extractor.noSource() : !goal ? Extractor.noGoal() : null;
    }
}
