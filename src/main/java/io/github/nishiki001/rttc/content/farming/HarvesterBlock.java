package io.github.nishiki001.rttc.content.farming;

import io.github.nishiki001.rttc.kinetic.GathererBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Hangs over the middle of a field, on a shaft from above or from a side, and turns its scythes just above the ground. */
public class HarvesterBlock extends GathererBlock {
    public HarvesterBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return side != Direction.DOWN && side != state.getValue(FACING);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HarvesterBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? (l, pos, s, be) -> ((HarvesterBlockEntity) be).clientTick() : super.getTicker(level, state, type);
    }
}
