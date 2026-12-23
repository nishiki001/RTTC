package io.github.nishiki001.rttc.content.factory;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.HangingBlock;
import java.util.EnumMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A light in a colour, for signs and ceilings. A click turns it, and a redstone signal puts it out. */
public class NeonTubeBlock extends HangingBlock {
    public static final MapCodec<NeonTubeBlock> CODEC = simpleCodec(NeonTubeBlock::new);
    /** On a wall: upright. On a floor or ceiling: from north to south. */
    public static final BooleanProperty TURNED = BooleanProperty.create("turned");
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final int THICK = 3;
    private static final Map<Direction, VoxelShape> LEVEL = new EnumMap<>(Direction.class), UPRIGHT = new EnumMap<>(Direction.class);

    static {
        for (Direction facing : Direction.values()) {
            double x = facing.getStepX(), y = facing.getStepY(), z = facing.getStepZ();
            for (boolean turned : new boolean[] {false, true}) {
                Direction.Axis along = along(facing, turned);
                double[] low = new double[3], high = new double[3], step = {x, y, z};
                for (Direction.Axis axis : Direction.Axis.values()) {
                    int i = axis.ordinal();
                    low[i] = axis == along ? 0 : step[i] == 0 ? 6 : step[i] > 0 ? 0 : 16 - THICK;
                    high[i] = axis == along ? 16 : step[i] == 0 ? 10 : step[i] > 0 ? THICK : 16;
                }
                (turned ? UPRIGHT : LEVEL).put(facing, box(low[0], low[1], low[2], high[0], high[1], high[2]));
            }
        }
    }

    public NeonTubeBlock(Properties properties) {
        super(properties, 6, THICK);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(TURNED, false).setValue(LIT, true));
    }

    private static Direction.Axis along(Direction facing, boolean turned) {
        return facing.getAxis().isVertical() ? turned ? Direction.Axis.Z : Direction.Axis.X : turned ? Direction.Axis.Y : facing.getClockWise().getAxis();
    }

    @Override
    protected MapCodec<NeonTubeBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, TURNED, LIT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return (state.getValue(TURNED) ? UPRIGHT : LEVEL).get(state.getValue(FACING));
    }

    /** On floors and ceilings it runs the way the player looks. */
    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(LIT, !context.getLevel().hasNeighborSignal(context.getClickedPos()))
                .setValue(TURNED, context.getClickedFace().getAxis().isVertical() && context.getHorizontalDirection().getAxis() == Direction.Axis.Z);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos from, boolean moved) {
        if (!level.isClientSide && state.getValue(LIT) == level.hasNeighborSignal(pos)) {
            level.setBlock(pos, state.cycle(LIT), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        boolean quarter = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
        return super.rotate(quarter && state.getValue(FACING).getAxis().isVertical() ? state.cycle(TURNED) : state, rotation);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, state.cycle(TURNED), Block.UPDATE_CLIENTS);
            level.playSound(null, pos, SoundEvents.GLASS_HIT, SoundSource.BLOCKS, 0.6F, 1.4F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
