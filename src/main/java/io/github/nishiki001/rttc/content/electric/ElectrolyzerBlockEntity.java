package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.ElectricProcessorBlockEntity;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModRecipes;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;


/** Splits things into what they are made of: metals that no fire gets out of them. */
public class ElectrolyzerBlockEntity extends ElectricProcessorBlockEntity {
    public static final int WATTS = 2000, TICKS = 200;

    private final RecipeManager.CachedCheck<SingleRecipeInput, ElectrolyzingRecipe> recipes = RecipeManager.createCheck(ModRecipes.ELECTROLYZING.get());

    public ElectrolyzerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELECTROLYZER.get(), pos, state, Voltage.LOW, WATTS, TICKS, SoundEvents.BREWING_STAND_BREW);
    }

    @Override
    protected Optional<Made> find(ItemStack stack) {
        return find(this.recipes, stack);
    }
}
