package io.github.nishiki001.rttc.content.bronze;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class TinTests {
    private static final String EMPTY = "empty";

    private TinTests() {}

    @GameTest(template = EMPTY)
    public static void tinIsInEveryOverworldBiome(GameTestHelper h) {
        var tin = ResourceKey.create(Registries.PLACED_FEATURE, RTTC.id("ore_tin"));
        int ours = 0;
        for (var biome : h.getLevel().registryAccess().registryOrThrow(Registries.BIOME).getTagOrEmpty(BiomeTags.IS_OVERWORLD)) {
            var ores = biome.value().getGenerationSettings().features().get(GenerationStep.Decoration.UNDERGROUND_ORES.ordinal());
            h.assertTrue(ores.stream().anyMatch(f -> f.is(tin)), "no tin in " + biome.getRegisteredName());
            ours += biome.unwrapKey().orElseThrow().location().getNamespace().equals(RTTC.MODID) ? 1 : 0;
        }
        h.assertTrue(ours > 0, "the Classic biomes should be among them");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void tinReplacesStone(GameTestHelper h) {
        BlockPos.betweenClosed(0, 1, 0, 7, 7, 7).forEach(p -> h.setBlock(p, p.getX() < 4 ? Blocks.STONE : Blocks.DEEPSLATE));
        var vein = h.getLevel().registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getOrThrow(
                ResourceKey.create(Registries.CONFIGURED_FEATURE, RTTC.id("ore_tin")));
        RandomSource random = RandomSource.create(1);
        for (int i = 0; i < 20; i++) {
            vein.place(h.getLevel(), h.getLevel().getChunkSource().getGenerator(), random, h.absolutePos(new BlockPos(4, 4, 4)));
        }
        int stone = 0, deepslate = 0;
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 7, 7, 7)) {
            stone += h.getBlockState(pos).is(ModBlocks.TIN_ORE.get()) ? 1 : 0;
            deepslate += h.getBlockState(pos).is(ModBlocks.DEEPSLATE_TIN_ORE.get()) ? 1 : 0;
        }
        h.assertTrue(stone > 0 && deepslate > 0, "both kinds of ore should appear: " + stone + ", " + deepslate);
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void tinSmeltsInAFurnace(GameTestHelper h) {
        for (ItemLike from : new ItemLike[] {ModItems.RAW_TIN, ModBlocks.TIN_ORE, ModBlocks.DEEPSLATE_TIN_ORE}) {
            SingleRecipeInput input = new SingleRecipeInput(new ItemStack(from));
            var recipes = h.getLevel().getRecipeManager();
            var access = h.getLevel().registryAccess();
            h.assertTrue(recipes.getRecipeFor(RecipeType.SMELTING, input, h.getLevel()).orElseThrow().value().getResultItem(access).is(ModItems.TIN_INGOT.get())
                    && recipes.getRecipeFor(RecipeType.BLASTING, input, h.getLevel()).orElseThrow().value().getResultItem(access).is(ModItems.TIN_INGOT.get()),
                    from + " should smelt into tin");
        }
        h.succeed();
    }
}
