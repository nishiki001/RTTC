package io.github.nishiki001.rttc.content.fern;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.SculkSensorBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TremorFernBlockEntity extends SculkSensorBlockEntity {
    public TremorFernBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TREMOR_FERN.get(), pos, state);
    }
}
