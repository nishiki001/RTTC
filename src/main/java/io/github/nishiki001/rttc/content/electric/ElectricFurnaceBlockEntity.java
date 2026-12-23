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
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.state.BlockState;

/** Smelts what a furnace does, twice as fast, and iron ore, which needs a bloomery otherwise. */
public class ElectricFurnaceBlockEntity extends ElectricProcessorBlockEntity {
    public static final int WATTS = 600, TICKS = 100;

    private final RecipeManager.CachedCheck<SingleRecipeInput, ElectricSmeltingRecipe> recipes = RecipeManager.createCheck(ModRecipes.ELECTRIC_SMELTING.get());
    private final RecipeManager.CachedCheck<SingleRecipeInput, SmeltingRecipe> others = RecipeManager.createCheck(RecipeType.SMELTING);

    public ElectricFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELECTRIC_FURNACE.get(), pos, state, Voltage.LOW, WATTS, TICKS, SoundEvents.FURNACE_FIRE_CRACKLE);
    }

    @Override
    protected Optional<Made> find(ItemStack stack) {
        return find(this.recipes, stack).or(() -> find(this.others, stack));
    }
}
