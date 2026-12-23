package io.github.nishiki001.rttc.machine;

import java.util.EnumMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Something flat on the side of another block, facing away from it. It falls off with that block. */
public abstract class HangingBlock extends DirectionalBlock {
    private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

    /** In pixels: how far it stays away from the edges, and how thick it is. */
    protected HangingBlock(Properties properties, double inset, double depth) {
        super(properties);
        double far = 16 - inset, back = 16 - depth;
        this.shapes.put(Direction.NORTH, box(inset, inset, back, far, far, 16));
        this.shapes.put(Direction.SOUTH, box(inset, inset, 0, far, far, depth));
        this.shapes.put(Direction.WEST, box(back, inset, inset, 16, far, far));
        this.shapes.put(Direction.EAST, box(0, inset, inset, depth, far, far));
        this.shapes.put(Direction.DOWN, box(inset, back, inset, far, 16, far));
        this.shapes.put(Direction.UP, box(inset, 0, inset, far, depth, far));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.shapes.get(state.getValue(FACING));
    }

    protected static BlockPos behind(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite());
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getClickedFace());
        return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
    }

    /** Anything that has a shape will do, or it wouldn't fit most machines. */
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos behind = behind(state, pos);
        BlockState block = level.getBlockState(behind);
        return !block.canBeReplaced() && !(block.getBlock() instanceof HangingBlock) && !block.getShape(level, behind).isEmpty();
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos next) {
        return side == state.getValue(FACING).getOpposite() && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }
}
