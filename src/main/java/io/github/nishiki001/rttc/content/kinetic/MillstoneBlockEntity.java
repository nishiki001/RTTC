package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.ProcessorBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;

public class MillstoneBlockEntity extends ProcessorBlockEntity<MillingRecipe> {
    public static final int POWER = 400;
    public static final int TICKS = 100; // 5 s

    public MillstoneBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MILLSTONE.get(), pos, state, ModRecipes.MILLING.get(), POWER, TICKS, SoundEvents.GRINDSTONE_USE);
    }

    @Override
    protected boolean throwsOut() {
        return true;
    }
}
