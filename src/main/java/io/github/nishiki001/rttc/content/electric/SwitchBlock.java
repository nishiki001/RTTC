package io.github.nishiki001.rttc.content.electric;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.CableBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** A piece of cable that carries nothing after a right-click, or while it has a redstone signal. */
public class SwitchBlock extends CableBlock {
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN, POWERED = BlockStateProperties.POWERED;

    public SwitchBlock(Properties properties) {
        super(true, properties);
        registerDefaultState(defaultBlockState().setValue(OPEN, false).setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(SwitchBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OPEN, POWERED);
    }

    @Override
    protected boolean carries(BlockState state) {
        return !state.getValue(OPEN) && !state.getValue(POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean movedByPiston) {
        if (!level.isClientSide && state.getValue(POWERED) != level.hasNeighborSignal(pos)) {
            turn(level, pos, state, state.cycle(POWERED));
        }
        super.neighborChanged(state, level, pos, block, from, movedByPiston);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            turn(level, pos, state, state.cycle(OPEN));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void turn(Level level, BlockPos pos, BlockState before, BlockState after) {
        level.setBlock(pos, after, Block.UPDATE_CLIENTS);
        if (carries(before) != carries(after)) {
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.4F, carries(after) ? 0.6F : 0.5F);
        }
    }
}
