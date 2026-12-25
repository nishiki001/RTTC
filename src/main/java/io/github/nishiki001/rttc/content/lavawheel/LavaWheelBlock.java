package io.github.nishiki001.rttc.content.lavawheel;

import io.github.nishiki001.rttc.kinetic.SpokedWheelBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A paddle wheel on the shore of a sea of lava. */
public class LavaWheelBlock extends SpokedWheelBlock {
    static final MultiblockPattern PATTERN = pattern(() -> Blocks.NETHER_BRICKS, ModBlocks.MACHINE_CASING, false);

    public LavaWheelBlock(Properties properties) {
        super(properties, PATTERN);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LavaWheelBlockEntity(pos, state);
    }
}
