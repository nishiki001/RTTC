package io.github.nishiki001.rttc.content.telescope;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Only there to be drawn. */
public class OrreryBlockEntity extends BlockEntity {
    public OrreryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ORRERY.get(), pos, state);
    }
}
