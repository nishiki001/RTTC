package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.content.ion.IonCloud;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/** One lumpy rock in the asteroid belt. What it is made of shows from outside or a little below the surface. */
public class AsteroidFeature extends Feature<NoneFeatureConfiguration> {
    /** Further than this a feature may not reach from anywhere in its chunk. */
    static final int REACH = 15;
    private static final int LARGEST = 12, BIG_ONE_IN = 7;
    /** How rough the surface is, and how wide its lumps are. */
    private static final double ROUGH = 0.22, LUMPS = 0.16;
    /** The rock for the first landing: a flat top, so wide. */
    private static final int HOME = 7, HOME_HEIGHT = 128;

    /** With the share of crystals among so many blocks of stone. */
    enum Kind {
        STONE(220), METAL(220), ICE(0), CRYSTAL(14), ION(12);

        final int crystals;

        Kind(int crystals) {
            this.crystals = crystals;
        }

        static Kind any(RandomSource random) {
            int roll = random.nextInt(10); // the last kind is only in the ion cloud
            return roll < 5 ? STONE : roll < 7 ? METAL : roll < 9 ? ICE : CRYSTAL;
        }
    }

    public AsteroidFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        RandomSource random = context.random();
        int radius = random.nextInt(BIG_ONE_IN) == 0 ? Mth.nextInt(random, 8, LARGEST) : Mth.nextInt(random, 3, 7);
        return CraterFeature.isClear(context.level(), context.origin(), radius) && place(context.level(), context.origin(), radius, random.nextInt(3) == 0 && IonCloud.isAt(context.level(), context.origin()) ? Kind.ION : Kind.any(random), random);
    }

    static boolean place(WorldGenLevel level, BlockPos middle, int radius, Kind kind, RandomSource random) {
        SimplexNoise noise = new SimplexNoise(random);
        double wide = squash(random), high = squash(random), deep = squash(random);
        Block metal = random.nextInt(6) == 0 ? Blocks.RAW_GOLD_BLOCK : random.nextInt(5) < 2 ? Blocks.RAW_COPPER_BLOCK : Blocks.RAW_IRON_BLOCK;
        int reach = Math.min(REACH, Mth.ceil(radius * (1 + ROUGH)));
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-reach, -reach, -reach), middle.offset(reach, reach, reach))) {
            int x = pos.getX() - middle.getX(), y = pos.getY() - middle.getY(), z = pos.getZ() - middle.getZ();
            double far = Math.sqrt(Mth.square(x / wide) + Mth.square(y / high) + Mth.square(z / deep)) / radius;
            if (far > 1 + ROUGH) {
                continue;
            }
            far += ROUGH * noise.getValue(x * LUMPS, y * LUMPS, z * LUMPS);
            if (far <= 1 && level.isEmptyBlock(pos)) {
                level.setBlock(pos, material(kind, far, metal, random), Block.UPDATE_CLIENTS);
            }
        }
        return true;
    }

    private static double squash(RandomSource random) {
        return 0.7 + 0.3 * random.nextDouble();
    }

    /** From the middle, 0, to the surface, 1. */
    private static BlockState material(Kind kind, double far, Block metal, RandomSource random) {
        if (kind == Kind.ICE) {
            return (far < 0.6 ? Blocks.BLUE_ICE : random.nextInt(3) == 0 ? Blocks.ICE : Blocks.PACKED_ICE).defaultBlockState();
        }
        if (kind == Kind.METAL && far < 0.7 && random.nextInt(3) == 0) {
            return metal.defaultBlockState();
        }
        return (random.nextInt(kind.crystals) != 0 ? ModBlocks.ASTEROID_STONE : kind == Kind.ION ? ModBlocks.ION_CRYSTAL_ORE : ModBlocks.STAR_CRYSTAL_ORE).get().defaultBlockState();
    }

    /** Where nothing is, a flat rock to land on. Returns the first free place on top of its middle. */
    static BlockPos home(LevelAccessor level, BlockPos column) {
        BlockPos middle = column.atY(HOME_HEIGHT);
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-HOME, -HOME, -HOME), middle.offset(HOME, 0, HOME))) {
            if (pos.distSqr(middle) <= HOME * (HOME + 0.6) && level.isEmptyBlock(pos)) {
                level.setBlock(pos, ModBlocks.ASTEROID_STONE.get().defaultBlockState(), Block.UPDATE_ALL);
            }
        }
        return middle.above();
    }
}
