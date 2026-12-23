package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.kinetic.GathererBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Stands in front of a derrick, in which the drill goes down. What it digs comes out at the front. */
public class DrillBlock extends GathererBlock implements MultiblockController {
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("BBB", "B.B", "BBB", " C ")
            .layer("L L", " . ", "L L", "   ")
            .layer("L L", " . ", "L L", "   ")
            .layer("LBL", "BIB", "LBL", "   ")
            .controller('C').block('B', ModBlocks.BRONZE_CASING).block('L', () -> ModBlocks.BRONZE_CASINGS.wall().get()).block('I', () -> Blocks.IRON_BLOCK).clear('.')
            .build();

    public DrillBlock(Properties properties) {
        super(properties);
    }

    /** Also from above. */
    @Override
    public boolean connects(BlockState state, Direction side) {
        return side != state.getValue(FACING);
    }

    /** The open middle of the derrick, over the hole. */
    public static BlockPos hole(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite(), 2);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DrillBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? (l, pos, s, be) -> ((DrillBlockEntity) be).clientTick() : super.getTicker(level, state, type);
    }
}
