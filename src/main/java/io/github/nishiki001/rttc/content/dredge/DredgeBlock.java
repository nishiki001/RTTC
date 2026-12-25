package io.github.nishiki001.rttc.content.dredge;

import io.github.nishiki001.rttc.kinetic.GathererBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Stands on the shore with its back to the water. Its ladder of buckets goes down between two arms, and what they bring up comes out at the front. The shaft goes in at the top. */
public class DredgeBlock extends GathererBlock implements MultiblockController {
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("T.T", "T.T", "T.T", "TBT", "TCT")
            .layer("   ", " . ", "L.L", "   ", "   ")
            .layer("   ", "   ", "LBL", "   ", "   ")
            .controller('C').block('T', ModBlocks.TREATED_PLANKS).block('B', ModBlocks.BRONZE_CASING).block('L', () -> ModBlocks.BRONZE_CASINGS.wall().get()).clear('.')
            .build();

    public DredgeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return side == Direction.UP;
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DredgeBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? (l, pos, s, be) -> ((DredgeBlockEntity) be).clientTick() : super.getTicker(level, state, type);
    }
}
