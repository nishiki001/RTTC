package io.github.nishiki001.rttc.content.iron;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class IronTests {
    private static final String EMPTY = "empty";
    private static final ItemStack NONE = ItemStack.EMPTY;

    private IronTests() {}

    @GameTest(template = EMPTY)
    public static void hammerMakesPlatesAndWearsDown(GameTestHelper h) {
        ItemStack iron = new ItemStack(Items.IRON_INGOT), hammer = new ItemStack(ModItems.HAMMER.get());
        CraftingInput grid = CraftingInput.of(2, 2, List.of(iron, iron, hammer, NONE));
        CraftingRecipe recipe = recipe(h, grid);
        ItemStack made = recipe.assemble(grid, h.getLevel().registryAccess());
        h.assertTrue(made.is(ModItems.IRON_PLATE.get()) && made.getCount() == 1, "2 ingots should give 1 plate, got " + made);
        ItemStack left = recipe.getRemainingItems(grid).get(2);
        h.assertTrue(left.is(ModItems.HAMMER.get()) && left.getDamageValue() == 1 && hammer.getDamageValue() == 0, "the hammer should come back worn");
        hammer.setDamageValue(HammerItem.USES - 1);
        h.assertTrue(recipe.getRemainingItems(grid).stream().allMatch(ItemStack::isEmpty), "the last use should break it");
        h.succeed();
    }

    /** Or the repair would give back both hammers too. */
    @GameTest(template = EMPTY)
    public static void hammersCannotBeRepairedInTheGrid(GameTestHelper h) {
        ItemStack worn = new ItemStack(ModItems.HAMMER.get());
        worn.setDamageValue(50);
        CraftingInput grid = CraftingInput.of(2, 1, List.of(worn, worn.copy()));
        h.assertTrue(recipe(h, grid) == null, "two hammers must not craft into anything");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void hopperTakesPlates(GameTestHelper h) {
        h.assertTrue(recipe(h, hopper(new ItemStack(Items.IRON_INGOT))) == null, "ingots should not make a hopper");
        CraftingInput grid = hopper(new ItemStack(ModItems.IRON_PLATE.get()));
        CraftingRecipe recipe = recipe(h, grid);
        h.assertTrue(recipe != null && recipe.assemble(grid, h.getLevel().registryAccess()).is(Items.HOPPER), "5 plates and a chest should make a hopper");
        h.succeed();
    }

    private static CraftingInput hopper(ItemStack iron) {
        return CraftingInput.of(3, 3, List.of(iron, NONE, iron, iron, new ItemStack(Items.CHEST), iron, NONE, iron, NONE));
    }

    private static CraftingRecipe recipe(GameTestHelper h, CraftingInput grid) {
        return h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, h.getLevel()).map(r -> r.value()).orElse(null);
    }
}
