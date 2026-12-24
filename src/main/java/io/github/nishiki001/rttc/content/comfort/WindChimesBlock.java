package io.github.nishiki001.rttc.content.comfort;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.kinetic.Wind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Hangs under something and plays when the {@link Wind} blows, or when somebody touches it. Only the renderer moves its pipes, so it costs the server nothing. */
public class WindChimesBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = box(4, 2, 4, 12, 16, 12);
    /** In half tones. Whichever of these play together sound well. */
    private static final int[] TUNE = {-5, -3, 0, 2, 4, 7, 9, 12};
    /** How often it plays in clear weather, for each of the game's looks at blocks nearby, and how much sky it needs beside it. */
    private static final double OFTEN = 0.15;
    private static final int OUTSIDE = 9;
    private static final float SOFT = 0.35F, TOUCHED = 0.8F;

    public WindChimesBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<WindChimesBlock> codec() {
        return simpleCodec(WindChimesBlock::new);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WindChimesBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    /** How strong the wind is here: 0 inside, about 1 on a clear day, 2 in a thunderstorm. */
    public static double wind(Level level, BlockPos pos) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (level.getBrightness(LightLayer.SKY, pos.relative(side)) >= OUTSIDE) {
                return Wind.now(level);
            }
        }
        return 0;
    }

    private static void ring(Level level, BlockPos pos, RandomSource random, float volume, boolean everybody) {
        float pitch = (float) Math.pow(2, TUNE[random.nextInt(TUNE.length)] / 12.0);
        double x = pos.getX() + 0.5, y = pos.getY() + 0.5, z = pos.getZ() + 0.5;
        if (everybody) {
            level.playSound(null, x, y, z, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, volume, pitch);
        } else {
            level.playLocalSound(x, y, z, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, volume, pitch, false);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        double wind = wind(level, pos);
        if (random.nextDouble() < OFTEN * wind * wind) {
            ring(level, pos, random, SOFT, false);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            ring(level, pos, level.random, TOUCHED, true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        if (!level.isClientSide) {
            ring(level, hit.getBlockPos(), level.random, TOUCHED, true);
        }
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Block.canSupportCenter(level, pos.above(), Direction.DOWN);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos next) {
        return side == Direction.UP && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
