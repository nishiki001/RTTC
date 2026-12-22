package io.github.nishiki001.rttc.content.pipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Items come in from everywhere, but only leave at one side. Right-click with an empty hand turns it. */
public class OneWayPipeBlock extends ItemPipeBlock {
    public static final DirectionProperty OUT = BlockStateProperties.FACING;

    public OneWayPipeBlock(Properties properties) {
        super(PipeMaterial.IRON, properties);
        registerDefaultState(defaultBlockState().setValue(OUT, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(OneWayPipeBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OUT);
    }

    /** Away from what it is put against, the way a line is built. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(OUT, context.getClickedFace());
    }

    /** To the next side where something is. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        Direction[] sides = Direction.values();
        for (int i = 1; i < sides.length; i++) {
            Direction next = sides[(state.getValue(OUT).ordinal() + i) % sides.length];
            if (isConnected(state, next)) {
                level.setBlockAndUpdate(pos, state.setValue(OUT, next));
                level.playSound(player, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 1, 1);
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return super.rotate(state, rotation).setValue(OUT, rotation.rotate(state.getValue(OUT)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return super.mirror(state, mirror).setValue(OUT, mirror.mirror(state.getValue(OUT)));
    }
}
