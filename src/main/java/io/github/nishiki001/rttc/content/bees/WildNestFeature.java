package io.github.nishiki001.rttc.content.bees;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;

/** One nest close by: under the lowest leaves of a tree, or on sand for dune bees. */
public class WildNestFeature extends Feature<BlockStateConfiguration> {
    private static final int RANGE = 7, DEEPEST = 12;

    public WildNestFeature() {
        super(BlockStateConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<BlockStateConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockState nest = context.config().state;
        RandomSource random = context.random();
        List<BlockPos> columns = new ArrayList<>();
        BlockPos.betweenClosed(context.origin().offset(-RANGE, 0, -RANGE), context.origin().offset(RANGE, 0, RANGE)).forEach(pos -> columns.add(pos.immutable()));
        Util.shuffle(columns, random);
        for (BlockPos column : columns) {
            BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column).below();
            BlockPos place = nest.getValue(WildNestBlock.BREED) == BeeBreed.DUNE ? onSand(level, top) : underLeaves(level, top);
            if (place != null) {
                level.setBlock(place, nest, Block.UPDATE_CLIENTS);
                return true;
            }
        }
        return false;
    }

    @Nullable
    private static BlockPos onSand(WorldGenLevel level, BlockPos top) {
        return level.getBlockState(top).is(BlockTags.SAND) && level.isEmptyBlock(top.above()) ? top.above() : null;
    }

    @Nullable
    private static BlockPos underLeaves(WorldGenLevel level, BlockPos top) {
        if (!level.getBlockState(top).is(BlockTags.LEAVES)) {
            return null;
        }
        BlockPos pos = top;
        for (int i = 0; i < DEEPEST && level.getBlockState(pos).is(BlockTags.LEAVES); i++) {
            pos = pos.below();
        }
        return level.isEmptyBlock(pos) && level.isEmptyBlock(pos.below()) ? pos : null;
    }
}
