package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.content.kinetic.MillingRecipe;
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

/** Raw ore becomes two crushed ores, and some have a little of a rarer metal in them. It also does what a millstone does. */
public class MaceratorBlockEntity extends ElectricProcessorBlockEntity {
    public static final int WATTS = 600, TICKS = 200, OUTPUTS = 2;

    private final RecipeManager.CachedCheck<SingleRecipeInput, MaceratingRecipe> recipes = RecipeManager.createCheck(ModRecipes.MACERATING.get());
    private final RecipeManager.CachedCheck<SingleRecipeInput, MillingRecipe> others = RecipeManager.createCheck(ModRecipes.MILLING.get());

    public MaceratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MACERATOR.get(), pos, state, Voltage.LOW, WATTS, TICKS, OUTPUTS, SoundEvents.GRINDSTONE_USE);
    }

    @Override
    protected Optional<Made> find(ItemStack stack) {
        return find(this.recipes, stack).or(() -> find(this.others, stack));
    }
}
