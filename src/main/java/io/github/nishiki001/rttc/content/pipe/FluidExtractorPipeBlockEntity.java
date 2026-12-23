package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/** Never ticks and holds nothing: it only remembers the tanks around it. */
public class FluidExtractorPipeBlockEntity extends BlockEntity implements Extractor {
    private final Neighbours<IFluidHandler> tanks = new Neighbours<>(this, Capabilities.FluidHandler.BLOCK);

    public FluidExtractorPipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLUID_EXTRACTOR_PIPE.get(), pos, state);
    }

    @Nullable
    private IFluidHandler source(ServerLevel level, Direction side) {
        IFluidHandler tank = FluidPipeBlock.isConnected(getBlockState(), side) ? this.tanks.at(level, side) : null;
        return tank instanceof FluidPipeBlock.Entrance ? null : tank;
    }

    @Override
    public boolean extract(ServerLevel level, int force, boolean simulate) {
        int left = ActuatorBlockEntity.MB << force;
        for (Direction side : Direction.values()) {
            if (left > 0) {
                left -= ActuatorBlockEntity.moveFluid(source(level, side), new FluidPipeBlock.Entrance(level, this.worldPosition, side), left, simulate);
            }
        }
        return left < ActuatorBlockEntity.MB << force;
    }

    @Nullable
    @Override
    public Component problem(ServerLevel level) {
        boolean source = false, goal = false;
        for (Direction side : Direction.values()) {
            source |= source(level, side) != null;
            goal |= FluidPipeBlock.isConnected(getBlockState(), side) && this.tanks.at(level, side) instanceof FluidPipeBlock.Entrance;
        }
        return !source ? Extractor.noSource() : !goal ? Extractor.noGoal() : null;
    }
}
