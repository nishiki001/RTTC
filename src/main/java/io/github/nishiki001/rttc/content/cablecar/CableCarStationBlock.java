package io.github.nishiki001.rttc.content.cablecar;

import io.github.nishiki001.rttc.kinetic.KineticBlock;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** One end of a cable car, with the wheel on top that the rope goes around. */
public class CableCarStationBlock extends KineticBlock implements EntityBlock {
    public CableCarStationBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return side != Direction.UP;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return CablePostBlockEntity.create(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return type != ModBlockEntities.CABLE_POST.get() ? null : level.isClientSide ? (l, pos, s, be) -> ((CablePostBlockEntity) be).clientTick()
                : (l, pos, s, be) -> ((CableCarStationBlockEntity) be).serverTick();
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        CablePylonBlock.untie(state, level, pos, newState);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
