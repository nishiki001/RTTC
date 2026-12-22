package io.github.nishiki001.rttc.content.stoneage;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.hearth.HearthBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** The bloomery's controller: RTTC's only early source of iron. */
public class BloomeryBlock extends HearthBlock {
    public static final MapCodec<BloomeryBlock> CODEC = simpleCodec(BloomeryBlock::new);

    /** A solid base with a hollow tower on it, open at the top. */
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("WWW", "WAW", "WCW")
            .layer("AAA", "A.A", "AAA")
            .layer("AAA", "A.A", "AAA")
            .layer(" A ", "A.A", " A ")
            .controller('C').block('A', ModBlocks.ADOBE_BRICKS).block('W', ModBlocks.ADOBE_BRICKS, ModBlocks.AIR_HATCH).clear('.')
            .build();

    public BloomeryBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BloomeryBlockEntity(pos, state);
    }

    /** Fire at the bottom of the shaft, smoke out of the top. */
    @Override
    protected void animateTop(BlockState state, Level level, BlockPos shaft, RandomSource random) {
        for (int i = 0; i < 3; i++) {
            level.addParticle(ParticleTypes.FLAME, shaft.getX() + 0.2 + random.nextDouble() * 0.6, shaft.getY() + 0.1 + random.nextDouble() * 0.5,
                    shaft.getZ() + 0.2 + random.nextDouble() * 0.6, 0, 0.03, 0);
        }
        level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, shaft.getX() + 0.3 + random.nextDouble() * 0.4,
                shaft.getY() + PATTERN.height() - 1.5, shaft.getZ() + 0.3 + random.nextDouble() * 0.4, 0, 0.07, 0);
    }
}
