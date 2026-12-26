package io.github.nishiki001.rttc.kinetic;

import io.github.nishiki001.rttc.multiblock.HatchWall;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

/** Where a shaft goes into a multiblock or comes out of it, see {@link ShaftHatchOwner}. Holds nothing and never ticks. */
public class ShaftHatchBlock extends KineticBlock {
    /** Where the shaft goes. */
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    /** How far away its controller can be, on the same level. */
    private static final int RANGE = 3;

    public ShaftHatchBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(HatchWall.WALL, HatchWall.BRONZE_CASING));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, HatchWall.WALL);
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return side == state.getValue(FACING);
    }

    @Override
    public List<BlockPos> farParts(BlockPos pos, BlockState state, Function<BlockPos, BlockState> loaded) {
        List<BlockPos> owners = new ArrayList<>();
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-RANGE, 0, -RANGE), pos.offset(RANGE, 0, RANGE))) {
            BlockState there = loaded.apply(near);
            if (there == null || there.getBlock() instanceof ShaftHatchOwner owner && owner.farParts(near.immutable(), there, loaded).contains(pos)) {
                owners.add(near.immutable());
            }
        }
        return owners;
    }

    /** Towards the player, also up and down. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return HatchWall.fit(defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite()), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        return HatchWall.fit(state, level, pos);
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
