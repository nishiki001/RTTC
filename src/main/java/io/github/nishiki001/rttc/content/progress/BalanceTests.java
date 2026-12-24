package io.github.nishiki001.rttc.content.progress;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.bronze.AlloyingRecipe;
import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Looks through all recipes for a way round that ends with more than one began with. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class BalanceTests {
    /** What nobody ever runs out of, so it doesn't count if some of it goes into a way round. */
    private static final List<Item> PLENTY = List.of(Items.COBBLESTONE, Items.STONE, Items.DIRT, Items.SAND, Items.GRAVEL, Items.CLAY_BALL, Items.FLINT, Items.OAK_LOG, Items.OAK_PLANKS, Items.STICK, Items.COAL, Items.CHARCOAL,
            Items.WHEAT, Items.WHEAT_SEEDS, Items.STRING, Items.LEATHER, Items.PAPER, Items.SUGAR, Items.WHITE_WOOL, Items.BONE_MEAL, Items.GLASS, Items.WATER_BUCKET);
    private static final double ENOUGH = 1e-6;

    /** Each of the needs with the items that do, and how many of them. */
    private record Need(List<Item> any, int count) {}

    private record Way(String name, List<Need> needs, Item result, double count) {}

    private BalanceTests() {}

    private static List<Way> ways(GameTestHelper h) {
        List<Way> ways = new ArrayList<>();
        for (RecipeHolder<?> holder : h.getLevel().getRecipeManager().getRecipes()) {
            Recipe<?> recipe = holder.value();
            if (recipe.getType() == ModRecipes.COPYING.get()) {
                continue; // makes more of a thing out of electricity, and that is what it is for
            }
            List<Need> needs = new ArrayList<>();
            ItemStack result = recipe.getResultItem(h.getLevel().registryAccess());
            if (recipe instanceof AlloyingRecipe alloying) {
                for (SizedIngredient part : List.of(alloying.first(), alloying.second())) {
                    needs.add(need(part.ingredient(), part.count()));
                }
                result = alloying.refined();
            } else {
                for (Ingredient ingredient : recipe.getIngredients()) {
                    if (!ingredient.isEmpty()) {
                        needs.add(need(ingredient, recipe instanceof ProcessingRecipe processing ? processing.inputCount() : 1));
                    }
                }
            }
            if (needs.isEmpty() || needs.stream().anyMatch(need -> need.any.isEmpty())) {
                continue;
            }
            String name = holder.id().toString();
            if (!result.isEmpty()) {
                ways.add(new Way(name, needs, result.getItem(), result.getCount()));
            }
            if (recipe instanceof ProcessingRecipe processing) {
                processing.extras().forEach(extra -> ways.add(new Way(name, needs, extra.stack().getItem(), extra.stack().getCount() * extra.chance())));
            }
        }
        return ways;
    }

    private static Need need(Ingredient ingredient, int count) {
        return new Need(Arrays.stream(ingredient.getItems()).map(ItemStack::getItem).distinct().toList(), count);
    }

    /** What it costs in pieces of what one began with, or infinite. */
    private static double price(Way way, Map<Item, Double> prices) {
        double sum = 0;
        for (Need need : way.needs) {
            double least = Double.POSITIVE_INFINITY;
            for (Item item : need.any) {
                least = Math.min(least, item.getDefaultInstance().getCraftingRemainingItem().is(item) ? 0 : prices.getOrDefault(item, Double.POSITIVE_INFINITY)); // a tool is still there
            }
            sum += least * need.count;
        }
        return sum / way.count;
    }

    /** Makes everything it can out of these, always the cheapest way. */
    private static void spread(Set<Item> from, Map<Item, List<Way>> uses, Map<Item, Double> prices, Map<Item, Way> best, Item begin, List<String> wrong) {
        ArrayDeque<Item> open = new ArrayDeque<>(from);
        int left = 200_000;
        while (!open.isEmpty() && left-- > 0) {
            for (Way way : uses.getOrDefault(open.poll(), List.of())) {
                double price = price(way, prices);
                if (price < prices.getOrDefault(way.result, Double.POSITIVE_INFINITY) - ENOUGH) {
                    if (way.result == begin) {
                        StringBuilder trail = new StringBuilder(begin + " for " + price + " of it: " + way.name);
                        Way before = way;
                        for (int i = 0; i < 8 && before != null; i++) {
                            before = before.needs.stream().flatMap(need -> need.any.stream()).filter(best::containsKey).findFirst().map(best::get).orElse(null);
                            trail.append(before == null ? "" : " < " + before.name);
                        }
                        wrong.add(trail.toString());
                        return;
                    }
                    prices.put(way.result, price);
                    best.put(way.result, way);
                    open.add(way.result);
                }
            }
        }
    }

    /** Every item that comes back as more than there was, and how. */
    private static List<String> gains(List<Way> ways) {
        Map<Item, List<Way>> uses = new HashMap<>();
        for (Way way : ways) {
            way.needs.stream().flatMap(need -> need.any.stream()).distinct().forEach(item -> uses.computeIfAbsent(item, key -> new ArrayList<>()).add(way));
        }
        Map<Item, Double> free = new HashMap<>();
        PLENTY.forEach(item -> free.put(item, 0.0));
        spread(new LinkedHashSet<>(PLENTY), uses, free, new HashMap<>(), Items.AIR, new ArrayList<>());
        List<String> wrong = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (!uses.containsKey(item)) {
                continue;
            }
            for (Map<Item, Double> with : List.of(Map.<Item, Double>of(), free)) {
                if (!with.containsKey(item)) {
                    Map<Item, Double> prices = new HashMap<>(with);
                    prices.put(item, 1.0);
                    spread(Set.of(item), uses, prices, new HashMap<>(), item, wrong);
                }
            }
        }
        return wrong;
    }

    /** What comes out besides the result counts by itself: two things that are only worth more together would slip through. */
    @GameTest(template = "empty", batch = "balance", timeoutTicks = 400)
    public static void nothingBecomesMoreOfItself(GameTestHelper h) {
        List<Way> ways = ways(h);
        List<String> wrong = gains(ways);
        h.assertTrue(wrong.isEmpty(), String.join("\n", wrong));
        h.assertTrue(ways.size() > 1000, "only " + ways.size() + " recipes");
        // and it would notice: one star makes two eggs, and each egg with a stick a star
        List<Way> more = new ArrayList<>(ways);
        more.add(new Way("planted, there", List.of(new Need(List.of(Items.NETHER_STAR), 1)), Items.DRAGON_EGG, 2));
        more.add(new Way("planted, back", List.of(new Need(List.of(Items.DRAGON_EGG), 1), new Need(List.of(Items.STICK), 1)), Items.NETHER_STAR, 1));
        h.assertTrue(gains(more).stream().anyMatch(gain -> gain.contains("planted")), "doesn't notice a way round");
        h.succeed();
    }
}
