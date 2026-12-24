package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.KineticBlock;
import io.github.nishiki001.rttc.kinetic.KineticStatus;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A post with a beam that an animal walks around with. It turns the shaft above or below it. */
public class HorseMillBlock extends KineticBlock implements EntityBlock {
    private static final VoxelShape SHAPE = Shapes.or(box(2, 0, 2, 14, 2, 14), box(5, 2, 5, 11, 16, 11));

    public HorseMillBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return side.getAxis().isVertical();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** Whoever leads an animal ties it to the beam, and sneaking lets it go again. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof HorseMillBlockEntity mill) {
            if (level.isClientSide) {
                return InteractionResult.SUCCESS;
            }
            if (player.isSecondaryUseActive() && mill.letGo() || mill.tie(player)) {
                return InteractionResult.CONSUME;
            }
        }
        return KineticStatus.use(level, pos, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof HorseMillBlockEntity mill) {
            mill.letGo();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HorseMillBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (l, pos, s, be) -> ((HorseMillBlockEntity) be).serverTick();
    }
}
