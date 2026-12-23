package io.github.nishiki001.rttc.content.defence;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Goes off under whoever steps on it, unless they sneak, and with redstone. It hurts, but breaks no blocks. */
public class LandMineBlock extends Block {
    public static final MapCodec<LandMineBlock> CODEC = simpleCodec(LandMineBlock::new);
    private static final VoxelShape SHAPE = box(3, 0, 3, 13, 2, 13);
    private static final float POWER = 3;

    public LandMineBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<LandMineBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos next) {
        return side == Direction.DOWN && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide && entity instanceof LivingEntity && !entity.isSpectator() && !entity.isSteppingCarefully()) {
            blow(level, pos);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos from, boolean moved) {
        if (!level.isClientSide && level.hasNeighborSignal(pos)) {
            blow(level, pos);
        }
    }

    private static void blow(Level level, BlockPos pos) {
        level.removeBlock(pos, false); // first, or the blast would come back here
        level.explode(null, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, POWER, Level.ExplosionInteraction.NONE);
    }
}
