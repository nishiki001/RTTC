package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class RedstonePipeBlockEntity extends ItemPipeBlockEntity {
    public RedstonePipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REDSTONE_PIPE.get(), pos, state);
    }

    @Override
    void serverTick() {
        super.serverTick();
        boolean on = !items().isEmpty();
        if (!isRemoved() && getBlockState().getValue(RedstonePipeBlock.POWERED) != on) {
            this.level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(RedstonePipeBlock.POWERED, on));
        }
    }
}
