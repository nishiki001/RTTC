package io.github.nishiki001.rttc.content.salt;

import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.neoforged.neoforge.common.Tags;

/** White plains in dry lands, over as many chunks as they like: each chunk does its own part, and all ask the same noise. */
public class SaltFlatFeature extends Feature<NoneFeatureConfiguration> {
    /** How wide flats and pools are, and from which height of the noise on there is one. */
    private static final double WIDE = 1 / 260.0, FLAT = 0.48, POOLS = 1 / 14.0, POOL = 0.35, SHORE = 0.03;
    private static final int CHUNK = 16;
    /** So far to each side the land may only rise or fall by so much. */
    private static final int AROUND = 7, SLOPE = 4;

    public SaltFlatFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        return place(context.level(), context.origin(), noise(context.level().getSeed()), true);
    }

    static SimplexNoise noise(long seed) {
        return new SimplexNoise(RandomSource.create(seed ^ 0x5A17));
    }

    /** How far inside a flat this is, or less than 0 outside. */
    static double inside(SimplexNoise noise, int x, int z) {
        return noise.getValue(x * WIDE, z * WIDE) - FLAT;
    }

    /** The chunk from this corner on. */
    static boolean place(WorldGenLevel level, BlockPos corner, SimplexNoise noise, boolean onlyDry) {
        int[][] heights = null;
        boolean placed = false;
        for (int x = 0; x < CHUNK; x++) {
            for (int z = 0; z < CHUNK; z++) {
                double inside = inside(noise, corner.getX() + x, corner.getZ() + z);
                if (inside <= 0) {
                    continue;
                }
                if (heights == null) { // before anything has changed
                    heights = heights(level, corner);
                }
                BlockPos ground = corner.offset(x, 0, z).atY(heights[x + 1][z + 1]);
                if (steps(heights, x + 1, z + 1) > 1 || !isGround(level.getBlockState(ground)) || !isPlain(level, ground) || onlyDry && !level.getBiome(ground).is(Tags.Biomes.IS_DRY_OVERWORLD)) {
                    continue;
                }
                boolean pool = inside > SHORE && steps(heights, x + 1, z + 1) == 0 && noise.getValue(ground.getX() * POOLS, ground.getZ() * POOLS) > POOL && !isAtWater(level, ground);
                level.setBlock(ground, (pool ? ModFluids.BRINE.block : ModBlocks.SALT_CRUST).get().defaultBlockState(), Block.UPDATE_CLIENTS);
                if (pool) {
                    level.setBlock(ground.below(), ModBlocks.SALT_CRUST.get().defaultBlockState(), Block.UPDATE_CLIENTS);
                }
                placed = true;
            }
        }
        return placed;
    }

    private static boolean isPlain(WorldGenLevel level, BlockPos ground) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos there = ground.relative(side, AROUND);
            if (Math.abs(level.getHeight(Heightmap.Types.WORLD_SURFACE, there.getX(), there.getZ()) - 1 - ground.getY()) > SLOPE) {
                return false;
            }
        }
        return true;
    }

    /** Of the highest blocks, with one more row all around the chunk. */
    private static int[][] heights(WorldGenLevel level, BlockPos corner) {
        int[][] heights = new int[CHUNK + 2][CHUNK + 2];
        for (int x = 0; x < CHUNK + 2; x++) {
            for (int z = 0; z < CHUNK + 2; z++) {
                heights[x][z] = level.getHeight(Heightmap.Types.WORLD_SURFACE, corner.getX() + x - 1, corner.getZ() + z - 1) - 1;
            }
        }
        return heights;
    }

    /** The highest step to one of the eight blocks around. */
    private static int steps(int[][] heights, int x, int z) {
        int most = 0;
        for (int side = 0; side < 9; side++) {
            most = Math.max(most, Math.abs(heights[x + side % 3 - 1][z + side / 3 - 1] - heights[x][z]));
        }
        return most;
    }

    private static boolean isAtWater(WorldGenLevel level, BlockPos ground) {
        return Direction.Plane.HORIZONTAL.stream().anyMatch(side -> level.getFluidState(ground.relative(side)).is(FluidTags.WATER));
    }

    private static boolean isGround(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(BlockTags.TERRACOTTA) || state.is(Blocks.SANDSTONE);
    }
}
