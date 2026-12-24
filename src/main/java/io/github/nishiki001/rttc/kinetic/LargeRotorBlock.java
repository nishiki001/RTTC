package io.github.nishiki001.rttc.kinetic;

import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The controller of a multiblock with something huge that turns for nothing, in wind or water. The shaft comes out of its front. */
public abstract class LargeRotorBlock extends FacingMachineBlock implements MultiblockController {
    private final List<MultiblockPattern> sizes;

    protected LargeRotorBlock(Properties properties, List<MultiblockPattern> sizes) {
        super(properties);
        this.sizes = sizes;
    }

    @Override
    public MultiblockPattern multiblock() {
        return this.sizes.getFirst();
    }

    @Override
    public List<MultiblockPattern> sizes() {
        return this.sizes;
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return side == state.getValue(FACING);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? (l, pos, s, be) -> ((LargeRotorBlockEntity) be).clientTick() : (l, pos, s, be) -> ((LargeRotorBlockEntity) be).serverTick();
    }

    /** Both sides need it: whoever draws it has to know where its middle is. */
    public abstract BlockPos hub(BlockPos pos, BlockState state, int size);
}
