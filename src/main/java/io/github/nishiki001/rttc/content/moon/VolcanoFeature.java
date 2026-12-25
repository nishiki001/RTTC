package io.github.nishiki001.rttc.content.moon;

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

/** A cone with a lake of lava in its top, streaks of magma down its sides, and sulphur on them. */
public class VolcanoFeature extends Feature<NoneFeatureConfiguration> {
    /** From the middle of its chunk it may reach a whole chunk further. */
    static final int LARGEST = 23;
    private static final int SMALLEST = 17, STEEP = 12, STREAKS = 3;
    /** Of the radius: the lake, and of the height: its surface. */
    private static final double LAKE = 0.22, FULL = 0.58;
    private static final int DEEP = 3;
    private static final float SULPHUR = 0.07F;

    public VolcanoFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        BlockPos middle = context.level().getChunk(context.origin()).getPos().getMiddleBlockPosition(0);
        int radius = Mth.nextInt(context.random(), SMALLEST, LARGEST);
        return CraterFeature.isClear(context.level(), middle, radius) && build(context.level(), middle, radius, context.random());
    }

    static boolean build(WorldGenLevel level, BlockPos middle, int radius, RandomSource random) {
        int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                int ground = level.getHeight(Heightmap.Types.WORLD_SURFACE, middle.getX() + x * radius, middle.getZ() + z * radius);
                low = Math.min(low, ground);
                high = Math.max(high, ground);
            }
        }
        if (high - low > STEEP) {
            return false;
        }
        int height = radius + 1, lake = low + (int) (FULL * height);
        double[] streaks = new double[STREAKS];
        for (int i = 0; i < STREAKS; i++) {
            streaks[i] = random.nextDouble() * 2 * Math.PI;
        }
        double bumps = random.nextDouble() * Math.PI;
        BlockState stone = ModBlocks.VOLCANIC_STONE.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                double angle = Math.atan2(z, x), far = Math.sqrt(x * x + z * z) / radius * (1 + 0.06 * Math.sin(5 * angle + bumps));
                if (far > 1) {
                    continue;
                }
                pos.set(middle.getX() + x, 0, middle.getZ() + z);
                int ground = level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ());
                boolean wet = far < LAKE;
                int top = wet ? lake - DEEP : low + (int) Math.round(height * Math.pow(1 - far, 1.2));
                for (int y = ground; y < top; y++) {
                    level.setBlock(pos.setY(y), stone, Block.UPDATE_CLIENTS);
                }
                if (wet) {
                    for (int y = Math.max(ground, lake - DEEP); y < lake; y++) {
                        level.setBlock(pos.setY(y), Blocks.LAVA.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                } else if (top > ground) {
                    if (isStreak(streaks, angle, far)) {
                        level.setBlock(pos.setY(top - 1), Blocks.MAGMA_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
                    } else if (random.nextFloat() < SULPHUR) {
                        level.setBlock(pos.setY(top - 1), ModBlocks.SULPHUR_CRUST.get().defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
        return true;
    }

    /** They wind a little on their way down. */
    private static boolean isStreak(double[] streaks, double angle, double far) {
        for (double streak : streaks) {
            double off = Mth.wrapDegrees(Math.toDegrees(angle - streak - 0.25 * Math.sin(9 * far)));
            if (Math.abs(off) * far < 3.5 && far < 0.9) {
                return true;
            }
        }
        return false;
    }
}
