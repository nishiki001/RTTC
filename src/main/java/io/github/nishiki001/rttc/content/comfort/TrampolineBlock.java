package io.github.nishiki001.rttc.content.comfort;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.paint.DyedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Throws players a little higher each time, until they sneak. Several next to each other are one big one. */
public class TrampolineBlock extends DyedBlock {
    private static final VoxelShape SHAPE = box(0, 0, 0, 16, 8, 16);
    /** In blocks a tick. The fastest goes up about six blocks; what is slower than a jump just stands there. */
    static final double FASTEST = 1.1, SLOWEST = 0.25;
    private static final double SPRING = 1.4, OTHERS = 0.75;

    public TrampolineBlock(Properties properties) {
        super(properties);
        BlockState state = defaultBlockState();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side), false);
        }
        registerDefaultState(state);
    }

    @Override
    protected MapCodec<TrampolineBlock> codec() {
        return simpleCodec(TrampolineBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PipeBlock.NORTH, PipeBlock.EAST, PipeBlock.SOUTH, PipeBlock.WEST);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side), context.getLevel().getBlockState(context.getClickedPos().relative(side)).is(this));
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos next) {
        return side.getAxis().isVertical() ? state : state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side), neighbour.is(this));
    }

    /** It catches everybody, sneaking or not. */
    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float distance) {
        if (!level.isClientSide && distance > 0.5F && !entity.isSuppressingBounce()) {
            level.playSound(null, pos, SoundEvents.SLIME_BLOCK_FALL, SoundSource.BLOCKS, 0.6F, 1.2F);
        }
    }

    /** A player's own game works out how they move, so this runs there too. */
    @Override
    public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
        Vec3 speed = entity.getDeltaMovement();
        if (entity.isSuppressingBounce() || speed.y > -SLOWEST) {
            super.updateEntityAfterFallOn(level, entity);
        } else {
            entity.setDeltaMovement(speed.x, entity instanceof Player ? Math.min(FASTEST, -speed.y * SPRING) : -speed.y * OTHERS, speed.z);
        }
    }
}
