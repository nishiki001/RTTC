package io.github.nishiki001.rttc.content.stoneage;

import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * A log in a lit charcoal pit. Advances one stage every {@link #STAGE_TICKS} (8 stages, about 2.7 minutes) and then
 * turns into a charcoal pile. Breaking it early drops nothing (loot table: empty).
 */
public class SmoulderingLogPileBlock extends Block {
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 7);
    public static final int STAGE_TICKS = 400;

    public SmoulderingLogPileBlock(Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(STAGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide && !oldState.is(this)) {
            level.scheduleTick(pos, this, STAGE_TICKS);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int stage = state.getValue(STAGE);
        if (stage < 7) {
            level.setBlock(pos, state.setValue(STAGE, stage + 1), Block.UPDATE_CLIENTS);
            level.scheduleTick(pos, this, STAGE_TICKS);
        } else {
            level.setBlock(pos, ModBlocks.CHARCOAL_PILE.get().defaultBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        // smoke out of any open face (the vent, or a gap the player opened)
        for (Direction dir : Direction.values()) {
            BlockPos side = pos.relative(dir);
            if (random.nextInt(3) == 0 && level.getBlockState(side).isAir()) {
                level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        side.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.6, side.getY() + 0.1,
                        side.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.6, 0, 0.04, 0);
            }
        }
    }
}
