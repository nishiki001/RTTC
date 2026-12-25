package io.github.nishiki001.rttc.content.seafloor;

import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** A group of dark chimneys on the floor of the deep sea, each with a vent on top. */
public class BlackSmokerFeature extends Feature<NoneFeatureConfiguration> {
    private static final int AWAY = 6, TRIES = 20, LEAST = 3, MOST = 5;
    /** Of a chimney, and how much water there has to be above the ground: a Classic sea is hardly 20 deep. */
    private static final int LOW = 3, HIGH = 7, DEEP = 12;

    public BlackSmokerFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int wanted = Mth.nextInt(random, LEAST, MOST), built = 0;
        for (int i = 0; i < TRIES && built < wanted; i++) {
            BlockPos at = context.origin().offset(Mth.nextInt(random, -AWAY, AWAY), 0, Mth.nextInt(random, -AWAY, AWAY));
            BlockPos floor = level.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, at);
            if (level.getFluidState(floor.above(DEEP)).is(FluidTags.WATER) && !level.getBlockState(floor.below()).is(ModBlocks.SMOKER_VENT) && !level.getBlockState(floor.below()).is(ModBlocks.SMOKER_STONE)) {
                build(level, floor, random);
                built++;
            }
        }
        return built > 0;
    }

    private static void build(WorldGenLevel level, BlockPos floor, RandomSource random) {
        int height = Mth.nextInt(random, LOW, HIGH);
        BlockState stone = ModBlocks.SMOKER_STONE.get().defaultBlockState();
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                int far = Math.abs(x) + Math.abs(z);
                int top = far == 0 ? height - 1 : far == 1 ? height / 2 + random.nextInt(2) : far == 2 ? random.nextInt(2) : -1;
                if (far > 2) {
                    continue;
                }
                for (int y = -2; y < top; y++) { // down into the ground, because that isn't flat
                    put(level, floor.offset(x, y, z), stone);
                }
            }
        }
        put(level, floor.above(height - 1), ModBlocks.SMOKER_VENT.get().defaultBlockState());
    }

    private static void put(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (!level.getBlockState(pos).is(BlockTags.FEATURES_CANNOT_REPLACE)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }
}
