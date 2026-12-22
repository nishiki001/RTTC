package io.github.nishiki001.rttc.content.steel;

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

/** Makes steel: a tall chimney of fire bricks with flames coming out of it. */
public class BlastFurnaceBlock extends HearthBlock {
    public static final MapCodec<BlastFurnaceBlock> CODEC = simpleCodec(BlastFurnaceBlock::new);

    /** The steam comes in at the back. */
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("FHF", "FFF", "FCF")
            .layer("FFF", "F.F", "FFF")
            .layer("FFF", "F.F", "FFF")
            .layer(" F ", "F.F", " F ")
            .layer(" F ", "F.F", " F ")
            .controller('C').block('F', ModBlocks.FIRE_BRICKS).block('H', ModBlocks.FLUID_HATCH).clear('.')
            .build();

    public BlastFurnaceBlock(Properties properties) {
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
        return new BlastFurnaceBlockEntity(pos, state);
    }

    /** Flames and smoke out of the chimney. */
    @Override
    protected void animateTop(BlockState state, Level level, BlockPos shaft, RandomSource random) {
        double top = shaft.getY() + PATTERN.height() - 1.9;
        for (int i = 0; i < 4; i++) {
            level.addAlwaysVisibleParticle(ParticleTypes.FLAME, true, shaft.getX() + 0.2 + random.nextDouble() * 0.6, top + random.nextDouble() * 0.4,
                    shaft.getZ() + 0.2 + random.nextDouble() * 0.6, 0, 0.05 + random.nextDouble() * 0.04, 0);
        }
        level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, shaft.getX() + 0.5, top + 0.6, shaft.getZ() + 0.5, 0, 0.09, 0);
    }
}
