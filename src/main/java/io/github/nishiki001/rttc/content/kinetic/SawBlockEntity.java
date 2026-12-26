package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.ProcessorBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;

public class SawBlockEntity extends ProcessorBlockEntity<SawingRecipe> {
    public static final int POWER = 200;
    public static final int TICKS = 60; // 3 s

    public SawBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SAW.get(), pos, state, ModRecipes.SAWING.get(), POWER, TICKS, SoundEvents.UI_STONECUTTER_TAKE_RESULT);
    }

    @Override
    protected boolean throwsOut() {
        return true;
    }
}
