package io.github.nishiki001.rttc.content.geothermal;

import io.github.nishiki001.rttc.content.oil.OilWellFeature;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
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

/** A round pool with a rim of sinter, one block deep, and a vent under its middle. Only where the ground is flat. */
public class HotSpringFeature extends Feature<NoneFeatureConfiguration> {
    private static final double RIM = 1.6;
    /** It looks for flat ground in so many places, up to so far away: with its rim it stays inside the chunks that it may change. */
    private static final int TRIES = 24, AWAY = 10;

    public HotSpringFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        double radius = 2.2 + 1.3 * random.nextDouble();
        for (int i = 0; i < TRIES; i++) {
            BlockPos at = i == 0 ? context.origin() : context.origin().offset(Mth.nextInt(random, -AWAY, AWAY), 0, Mth.nextInt(random, -AWAY, AWAY));
            BlockPos middle = level.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, at).below();
            if (isFlat(level, middle, radius) && !level.getBiome(middle).value().coldEnoughToSnow(middle)) { // or it would freeze over
                build(level, middle, radius, random);
                return true;
            }
        }
        return false;
    }

    private static boolean isFlat(WorldGenLevel level, BlockPos middle, double radius) {
        int reach = (int) Math.ceil(radius + RIM);
        for (int x = -reach; x <= reach; x++) {
            for (int z = -reach; z <= reach; z++) {
                BlockPos ground = level.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, middle.offset(x, 0, z)).below();
                if (Math.hypot(x, z) <= radius + RIM && (Math.abs(ground.getY() - middle.getY()) > 1 || !OilWellFeature.isSolid(level, ground) || !level.getFluidState(ground.above()).isEmpty())) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void build(WorldGenLevel level, BlockPos middle, double radius, RandomSource random) {
        int reach = (int) Math.ceil(radius + RIM);
        BlockState sinter = ModBlocks.SINTER.get().defaultBlockState(), air = Blocks.AIR.defaultBlockState();
        for (int x = -reach; x <= reach; x++) {
            for (int z = -reach; z <= reach; z++) {
                double far = Math.hypot(x, z);
                BlockPos pos = middle.offset(x, 0, z);
                if (far <= radius) {
                    put(level, pos.below(), x == 0 && z == 0 ? ModBlocks.STEAM_VENT.get().defaultBlockState() : sinter);
                    put(level, pos, Blocks.WATER.defaultBlockState());
                    put(level, pos.above(2), air); // the higher one first, for tall plants
                    put(level, pos.above(), air);
                } else if (far <= radius + RIM - 0.6 * random.nextDouble() || far <= radius + 1) {
                    put(level, pos.below(), sinter);
                    put(level, pos, sinter);
                    if (!level.getBlockState(pos.above()).isSolid()) {
                        put(level, pos.above(2), level.getBlockState(pos.above(2)).isSolid() ? level.getBlockState(pos.above(2)) : air);
                        put(level, pos.above(), air);
                    }
                }
            }
        }
    }

    private static void put(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (!level.getBlockState(pos).is(BlockTags.FEATURES_CANNOT_REPLACE)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }
}
