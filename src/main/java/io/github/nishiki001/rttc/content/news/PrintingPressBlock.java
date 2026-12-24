package io.github.nishiki001.rttc.content.news;

import io.github.nishiki001.rttc.kinetic.ProcessorBlock;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Prints the newspaper of the day, see {@link News}. The renderer draws its rollers. */
public class PrintingPressBlock extends ProcessorBlock {
    public PrintingPressBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PrintingPressBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? (l, pos, s, be) -> ((PrintingPressBlockEntity) be).clientTick(s) : super.getTicker(level, state, type);
    }
}
