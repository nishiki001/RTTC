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


/** One plate from one ingot. */
public class PlatePressBlockEntity extends ElectricProcessorBlockEntity {
    public static final int WATTS = 1200, TICKS = 80;

    private final RecipeManager.CachedCheck<SingleRecipeInput, PressingRecipe> recipes = RecipeManager.createCheck(ModRecipes.PRESSING.get());

    public PlatePressBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PLATE_PRESS.get(), pos, state, Voltage.LOW, WATTS, TICKS, SoundEvents.ANVIL_LAND);
    }

    @Override
    protected Optional<Made> find(ItemStack stack) {
        return find(this.recipes, stack);
    }
}
