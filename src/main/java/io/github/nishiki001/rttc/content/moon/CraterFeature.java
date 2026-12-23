package io.github.nishiki001.rttc.content.moon;

import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.core.SectionPos;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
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

/** A bowl with a rim. Most are small; none reaches further than a feature may. */
public class CraterFeature extends Feature<NoneFeatureConfiguration> {
    private static final int BIG_ONE_IN = 4, RIM = 2, LEAST_WITH_RIM = 5;

    public CraterFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        RandomSource random = context.random();
        int radius = random.nextInt(BIG_ONE_IN) == 0 ? Mth.nextInt(random, 7, 12) : Mth.nextInt(random, 3, 6);
        return isClear(context.level(), context.origin(), radius + RIM) && dig(context.level(), context.origin(), radius);
    }

    /** Not under a ruin. */
    private static boolean isClear(WorldGenLevel level, BlockPos middle, int reach) {
        for (int x = SectionPos.blockToSectionCoord(middle.getX() - reach); x <= SectionPos.blockToSectionCoord(middle.getX() + reach); x++) {
            for (int z = SectionPos.blockToSectionCoord(middle.getZ() - reach); z <= SectionPos.blockToSectionCoord(middle.getZ() + reach); z++) {
                if (level.getChunk(x, z, ChunkStatus.EMPTY).hasAnyStructureReferences()) {
                    return false;
                }
            }
        }
        return true;
    }

    static boolean dig(WorldGenLevel level, BlockPos middle, int radius) {
        int ground = level.getHeight(Heightmap.Types.WORLD_SURFACE, middle.getX(), middle.getZ()) - 1;
        double depth = radius * 0.45;
        BlockState dust = ModBlocks.MOON_DUST.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = -radius - RIM; x <= radius + RIM; x++) {
            for (int z = -radius - RIM; z <= radius + RIM; z++) {
                double far = Math.sqrt(x * x + z * z) / radius;
                pos.set(middle.getX() + x, 0, middle.getZ() + z);
                int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ()) - 1;
                if (far <= 1) {
                    int floor = Math.max(level.getMinBuildHeight() + 5, ground - (int) Math.round(depth * (1 - far * far)));
                    for (int y = top; y > floor; y--) {
                        level.setBlock(pos.setY(y), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                    if (top >= floor) {
                        level.setBlock(pos.setY(floor), dust, Block.UPDATE_CLIENTS);
                    }
                } else if (radius >= LEAST_WITH_RIM && far * radius <= radius + RIM - 0.5 && top > level.getMinBuildHeight()) {
                    level.setBlock(pos.setY(top + 1), dust, Block.UPDATE_CLIENTS);
                }
            }
        }
        return true;
    }
}
