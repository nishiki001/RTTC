package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.kinetic.ProcessorBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** A machine that lifts something heavy in a frame and drops it on what lies in the controller: the trip hammer and the stamp mill. */
public abstract class PounderBlock extends ProcessorBlock implements MultiblockController {
    protected PounderBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? (l, pos, s, be) -> ((PounderBlockEntity<?>) be).clientTick() : super.getTicker(level, state, type);
    }
}
