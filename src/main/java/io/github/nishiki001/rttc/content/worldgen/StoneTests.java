package io.github.nishiki001.rttc.content.worldgen;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class StoneTests {
    private StoneTests() {}

    /** Marble and basalt lie below every biome of the overworld, but not in the Nether. */
    @GameTest(template = "empty")
    public static void marbleAndBasaltAreEverywhere(GameTestHelper h) {
        var biomes = h.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        int step = GenerationStep.Decoration.UNDERGROUND_ORES.ordinal();
        for (String name : new String[] {"marble", "basalt"}) {
            var lumps = ResourceKey.create(Registries.PLACED_FEATURE, RTTC.id(name));
            for (var biome : biomes.getTagOrEmpty(BiomeTags.IS_OVERWORLD)) {
                h.assertTrue(biome.value().getGenerationSettings().features().get(step).stream().anyMatch(f -> f.is(lumps)), "no " + name + " in " + biome.getRegisteredName());
            }
            for (var biome : biomes.getTagOrEmpty(BiomeTags.IS_NETHER)) {
                h.assertTrue(biome.value().getGenerationSettings().features().stream().flatMap(features -> features.stream()).noneMatch(f -> f.is(lumps)), name + " in " + biome.getRegisteredName());
            }
        }
        h.succeed();
    }

    /** They take the place of stone, and leave ores, dirt and what somebody built alone. */
    @GameTest(template = "empty")
    public static void lumpsOnlyReplaceStone(GameTestHelper h) {
        lump(h, "marble", ModBlocks.MARBLE.get());
        lump(h, "basalt", Blocks.BASALT);
        h.succeed();
    }

    private static void lump(GameTestHelper h, String name, Block stone) {
        Block[] others = {Blocks.IRON_ORE, Blocks.DIRT, Blocks.COBBLESTONE};
        BlockPos.betweenClosed(0, 1, 0, 7, 7, 7).forEach(p -> h.setBlock(p, p.getX() < 4 ? Blocks.STONE : p.getX() < 5 ? Blocks.DEEPSLATE : others[p.getX() - 5]));
        var feature = h.getLevel().registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getOrThrow(ResourceKey.create(Registries.CONFIGURED_FEATURE, RTTC.id(name)));
        RandomSource random = RandomSource.create(1);
        for (int i = 0; i < 5; i++) {
            feature.place(h.getLevel(), h.getLevel().getChunkSource().getGenerator(), random, h.absolutePos(new BlockPos(4, 4, 4)));
        }
        int lump = 0;
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 7, 7, 7)) {
            lump += h.getBlockState(pos).is(stone) ? 1 : 0;
            if (pos.getX() >= 5) {
                h.assertBlockPresent(others[pos.getX() - 5], pos);
            }
        }
        h.assertTrue(lump > 20, "a big lump of " + name + ", not " + lump);
    }
}
