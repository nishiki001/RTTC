package io.github.nishiki001.rttc.content.oil;

import io.github.nishiki001.rttc.registry.ModFluids;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A ball of oil deep down, a narrow shaft up from its middle, and where that comes out a fountain in a black pool. All of it is walled in, or it would run
 * into caves. Only on dry land.
 */
public class OilWellFeature extends Feature<NoneFeatureConfiguration> {
    private static final int LEAST_RADIUS = 4, MOST_RADIUS = 6;

    public OilWellFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        BlockPos ground = level.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, origin).below();
        int radius = Mth.nextInt(random, LEAST_RADIUS, MOST_RADIUS);
        BlockPos middle = ground.below(radius + Mth.nextInt(random, 20, 35));
        if (!level.getFluidState(ground.above()).isEmpty() || !isSolid(level, ground) || middle.getY() - radius < level.getMinBuildHeight() + 8) {
            return false;
        }
        BlockState oil = ModFluids.OIL.block.get().defaultBlockState();
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-radius - 1, -radius - 1, -radius - 1), middle.offset(radius + 1, radius + 1, radius + 1))) {
            double distance = Math.sqrt(pos.distSqr(middle));
            if (distance <= radius) {
                put(level, pos, oil, false);
            } else if (distance <= radius + 1.8) { // no gaps at the corners
                wall(level, pos);
            }
        }
        for (int y = middle.getY() + radius + 1; y <= ground.getY(); y++) {
            BlockPos pos = ground.atY(y);
            put(level, pos, oil, y == ground.getY());
            if (y < ground.getY()) {
                Direction.Plane.HORIZONTAL.forEach(side -> wall(level, pos.relative(side)));
            }
        }
        pool(level, ground, oil, random);
        for (int i = Mth.nextInt(random, 5, 10); i > 0; i--) {
            BlockPos pos = ground.above(i);
            if (level.getBlockState(pos).canBeReplaced() || level.getBlockState(pos).is(BlockTags.LEAVES)) {
                put(level, pos, oil, true);
            }
        }
        return true;
    }

    /** One block deep, and only where the ground is flat enough to hold it. */
    private void pool(WorldGenLevel level, BlockPos ground, BlockState oil, RandomSource random) {
        double radius = 2.5 + 2 * random.nextDouble();
        List<BlockPos> pool = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(ground.offset(-5, 0, -5), ground.offset(5, 0, 5))) {
            if (Math.sqrt(pos.distSqr(ground)) + 0.8 * random.nextDouble() <= radius && !pos.equals(ground) && isSolid(level, pos) && isSolid(level, pos.below())
                    && level.getBlockState(pos.above()).canBeReplaced() && level.getFluidState(pos.above()).isEmpty()
                    && Direction.Plane.HORIZONTAL.stream().allMatch(side -> isSolid(level, pos.relative(side)) || pos.relative(side).equals(ground))) {
                pool.add(pos.immutable());
            }
        }
        for (BlockPos pos : pool) {
            put(level, pos, oil, true);
            level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS); // no flowers on it
        }
    }

    /** Ground, not a tree. */
    public static boolean isSolid(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isSolid() && !state.is(BlockTags.LOGS) && !state.is(BlockTags.LEAVES);
    }

    /** Only what isn't walled in has to flow. */
    private static void put(WorldGenLevel level, BlockPos pos, BlockState oil, boolean flows) {
        if (!level.getBlockState(pos).is(BlockTags.FEATURES_CANNOT_REPLACE)) {
            level.setBlock(pos, oil, Block.UPDATE_CLIENTS);
            if (flows) {
                level.scheduleTick(pos.immutable(), ModFluids.OIL.source.get(), 0);
            }
        }
    }

    private static void wall(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!state.isSolid() && !state.is(ModFluids.OIL.block.get()) && !state.is(BlockTags.FEATURES_CANNOT_REPLACE)) {
            level.setBlock(pos, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
