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

/** Copies what lies in it, again and again, with most of what a steam turbine makes. Nothing that burns can be copied, so it never pays for itself. */
public class MatterFabricatorBlockEntity extends ElectricProcessorBlockEntity {
    public static final int WATTS = 80_000, TICKS = 1000;

    private final RecipeManager.CachedCheck<SingleRecipeInput, CopyingRecipe> recipes = RecipeManager.createCheck(ModRecipes.COPYING.get());

    public MatterFabricatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MATTER_FABRICATOR.get(), pos, state, Voltage.HIGH, WATTS, TICKS, SoundEvents.ILLUSIONER_CAST_SPELL);
    }

    @Override
    protected Optional<Made> find(ItemStack stack) {
        return find(this.recipes, stack);
    }
}
