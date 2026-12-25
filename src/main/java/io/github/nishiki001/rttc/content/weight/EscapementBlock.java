package io.github.nishiki001.rttc.content.weight;

import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Stands with its back to a {@link WeightDrumBlock} and turns the shaft at its front with the weight that sinks. */
public class EscapementBlock extends FacingMachineBlock {
    public EscapementBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return side == state.getValue(FACING);
    }

    /** Against a drum it faces away from it; otherwise the shaft comes out towards the player. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        boolean drum = face.getAxis().isHorizontal() && context.getLevel().getBlockState(context.getClickedPos().relative(face.getOpposite())).getBlock() instanceof WeightDrumBlock;
        return drum ? defaultBlockState().setValue(FACING, face) : super.getStateForPlacement(context);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EscapementBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (l, pos, s, be) -> ((EscapementBlockEntity) be).serverTick();
    }
}
