package io.github.nishiki001.rttc.content.gauge;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Knows nothing: it is only here so that the hands are drawn. */
public class StationClockBlockEntity extends BlockEntity {
    public StationClockBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STATION_CLOCK.get(), pos, state);
    }
}
