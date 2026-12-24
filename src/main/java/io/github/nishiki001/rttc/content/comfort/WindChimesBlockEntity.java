package io.github.nishiki001.rttc.content.comfort;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Only there to be drawn. */
public class WindChimesBlockEntity extends BlockEntity {
    public WindChimesBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WIND_CHIMES.get(), pos, state);
    }
}
