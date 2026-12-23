package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.content.oil.StirredTankBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Dissolves Moon Dust in water to make Lunar Solution, 100 mB a second for 2 kW at 100 V. One Moon Dust lasts for 250 mB. */
public class MixingTankBlockEntity extends StirredTankBlockEntity {
    public static final int WATTS = 2000, AMOUNT = 100;
    /** In mB of Lunar Solution from one block of Moon Dust. */
    public static final int DUST = 250;

    public MixingTankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MIXING_TANK.get(), pos, state, ModFluids.LUNAR_SOLUTION.source, WATTS, AMOUNT);
    }

    @Override
    protected int worth(ItemStack stack) {
        return stack.is(ModItems.MOON_DUST) ? DUST : 0;
    }
}
