package io.github.nishiki001.rttc.content.pipe;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.gear.WrenchItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

/** The same as {@link ExtractorPipeBlock} for fluids. Without another pipe the network pushes into what it touches, but never back. */
public class FluidExtractorPipeBlock extends FluidPipeBlock implements WrenchItem.Turnable {
    /** For the models, and of {@link ExtractorPipeBlock} too. */
    public static final DirectionProperty SOURCE = SourceSide.SIDE;

    public FluidExtractorPipeBlock(Properties properties) {
        super(null, properties);
        registerDefaultState(defaultBlockState().setValue(SourceSide.SIDE, Direction.DOWN));
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(FluidExtractorPipeBlock::new);
    }

    @Override
    protected boolean joins(Block pipe) {
        return !(pipe instanceof FluidExtractorPipeBlock);
    }

    @Override
    protected boolean reaches(Level level, BlockState nextState, BlockPos next, Direction side) {
        return ActuatorBlock.drives(nextState, side.getOpposite()) || super.reaches(level, nextState, next, side);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FluidExtractorPipeBlockEntity(pos, state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SourceSide.SIDE);
    }

    /** Out of what was clicked. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return SourceSide.keep(context.getLevel(), context.getClickedPos(), super.getStateForPlacement(context).setValue(SourceSide.SIDE, context.getClickedFace().getOpposite()));
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState nextState, LevelAccessor accessor, BlockPos pos, BlockPos next) {
        BlockState updated = super.updateShape(state, side, nextState, accessor, pos, next);
        return accessor instanceof Level level ? SourceSide.keep(level, pos, updated) : updated;
    }

    @Override
    public BlockState turned(Level level, BlockPos pos, BlockState state) {
        return SourceSide.next(level, pos, state);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return super.rotate(state, rotation).setValue(SourceSide.SIDE, rotation.rotate(state.getValue(SourceSide.SIDE)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return super.mirror(state, mirror).setValue(SourceSide.SIDE, mirror.mirror(state.getValue(SourceSide.SIDE)));
    }
}
