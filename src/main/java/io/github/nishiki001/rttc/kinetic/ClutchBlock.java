package io.github.nishiki001.rttc.kinetic;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A shaft that lets go while it gets a redstone signal, for example to save a windmill's shafts from a storm. */
public class ClutchBlock extends TransmissionBlock {
    public static final BooleanProperty ENGAGED = BooleanProperty.create("engaged");

    private static final Map<Direction.Axis, VoxelShape> SHAPES = Map.of(
            Direction.Axis.X, Block.box(0, 2, 2, 16, 14, 14),
            Direction.Axis.Y, Block.box(2, 0, 2, 14, 16, 14),
            Direction.Axis.Z, Block.box(2, 2, 0, 14, 14, 16));

    public ClutchBlock(KineticMaterial material) {
        super(material);
        registerDefaultState(defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Y).setValue(REVERSED, false).setValue(ENGAGED, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BlockStateProperties.AXIS, REVERSED, ENGAGED);
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return state.getValue(ENGAGED) && state.getValue(BlockStateProperties.AXIS) == side.getAxis();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(BlockStateProperties.AXIS, context.getClickedFace().getAxis())
                .setValue(ENGAGED, !context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(BlockStateProperties.AXIS));
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return RotatedPillarBlock.rotatePillar(state, rotation);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean movedByPiston) {
        boolean engaged = !level.hasNeighborSignal(pos);
        if (!level.isClientSide && engaged != state.getValue(ENGAGED)) {
            level.setBlock(pos, state.setValue(ENGAGED, engaged), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.5F, engaged ? 0.6F : 0.5F);
        }
    }
}
