package io.github.nishiki001.rttc.content.factory;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class NeonSignBlockEntity extends LetteredBlockEntity {
    public NeonSignBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NEON_SIGN.get(), pos, state, "NEON");
    }
}
