package io.github.nishiki001.rttc.content.games;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A duck that falls over when something hits it. A shooting gallery makes it stand up, or somebody by hand. */
public class PopUpTargetBlock extends HorizontalDirectionalBlock {
    public static final BooleanProperty UP = BooleanProperty.create("up");
    private static final VoxelShape DOWN = box(1, 0, 1, 15, 2, 15), ALONG_X = box(1, 0, 6, 15, 16, 10), ALONG_Z = box(6, 0, 1, 10, 16, 15);

    public PopUpTargetBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(UP, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(PopUpTargetBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, UP);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return !state.getValue(UP) ? DOWN : state.getValue(FACING).getAxis() == Direction.Axis.Z ? ALONG_X : ALONG_Z;
    }

    static void turn(Level level, BlockPos pos, boolean up) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof PopUpTargetBlock && state.getValue(UP) != up) {
            level.setBlock(pos, state.setValue(UP, up), UPDATE_CLIENTS);
            level.playSound(null, pos, SoundEvents.WOODEN_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.6F, up ? 1.6F : 1.1F);
        }
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        BlockPos pos = hit.getBlockPos();
        if (level.isClientSide || !state.getValue(UP)) {
            return;
        }
        turn(level, pos, false);
        level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 1, 1.4F);
        if (projectile.getOwner() instanceof Player player) {
            GalleryBlockEntity.hit(level, pos, player);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            turn(level, pos, !state.getValue(UP));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
