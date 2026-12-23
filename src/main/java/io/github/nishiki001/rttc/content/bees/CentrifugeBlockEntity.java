package io.github.nishiki001.rttc.content.bees;

import io.github.nishiki001.rttc.kinetic.ProcessorBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;

public class CentrifugeBlockEntity extends ProcessorBlockEntity<CentrifugingRecipe> {
    public static final int POWER = 200;
    public static final int TICKS = 100; // 5 s
    /** Wax, honey and what only some combs have. */
    public static final int OUTPUTS = 3;

    public CentrifugeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CENTRIFUGE.get(), pos, state, ModRecipes.CENTRIFUGING.get(), POWER, TICKS, 1, OUTPUTS, SoundEvents.HONEY_BLOCK_SLIDE);
    }
}
