package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Digs a hole 3 blocks wide straight down. What it digs comes out at the front. */
public class DrillBlock extends FacingMachineBlock {
    public DrillBlock(Properties properties) {
        super(properties);
    }

    /** Also from above, but not from below, where it digs. */
    @Override
    public boolean connects(BlockState state, Direction side) {
        return side != Direction.DOWN && side != state.getValue(FACING);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DrillBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModBlockEntities.DRILL.get()) {
            return null;
        }
        return level.isClientSide ? (l, pos, s, be) -> ((DrillBlockEntity) be).clientTick() : (l, pos, s, be) -> ((DrillBlockEntity) be).serverTick();
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof DrillBlockEntity drill) {
            drill.dropContents();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
