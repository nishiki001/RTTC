package io.github.nishiki001.rttc.content.worldgen;

import io.github.nishiki001.rttc.RTTC;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class RuinTests {
    private static final String EMPTY = "empty";

    private RuinTests() {}

    /** Each of them has a chest with something in it. Far above, where there is room. */
    @GameTest(template = EMPTY)
    public static void ruinsHaveLoot(GameTestHelper h) {
        BlockPos at = h.absolutePos(new BlockPos(0, 100, 0));
        for (String name : new String[] {"shed", "train", "brickworks"}) {
            var ruin = h.getLevel().getStructureManager().get(RTTC.id("ruins/" + name)).orElseThrow();
            StructurePlaceSettings settings = new StructurePlaceSettings();
            h.assertTrue(ruin.placeInWorld(h.getLevel(), at, at, settings, h.getLevel().random, Block.UPDATE_CLIENTS), "should place " + name);
            var box = ruin.getBoundingBox(settings, at);
            int full = 0;
            for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
                if (h.getLevel().getBlockEntity(pos) instanceof RandomizableContainerBlockEntity chest) {
                    h.assertTrue(Ruins.LOOT.equals(chest.getLootTable()), "should have its loot table");
                    chest.unpackLootTable(null);
                    full += chest.isEmpty() ? 0 : 1;
                    chest.clearContent();
                }
            }
            h.assertTrue(full == 1, name + " has " + full + " chests with something in them");
            var carts = h.getLevel().getEntities(EntityType.CHEST_MINECART, AABB.of(box), cart -> Ruins.LOOT.equals(cart.getLootTable()));
            h.assertTrue(carts.size() == (name.equals("train") ? 1 : 0), name + " has " + carts.size() + " carts");
            h.getLevel().getEntities((Entity) null, AABB.of(box), e -> true).forEach(Entity::discard);
            for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
                h.getLevel().setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
        h.succeed();
    }

    /** They can appear in the biomes of the Classic world, too. */
    @GameTest(template = EMPTY)
    public static void ruinsHaveBiomes(GameTestHelper h) {
        var registries = h.getLevel().registryAccess();
        var ruins = registries.registryOrThrow(Registries.STRUCTURE).get(RTTC.id("ruin"));
        h.assertTrue(ruins != null && registries.registryOrThrow(Registries.STRUCTURE_SET).containsKey(RTTC.id("ruins")), "should be there");
        var source = h.getLevel().getChunkSource();
        var start = ruins.generate(registries, source.getGenerator(), source.getGenerator().getBiomeSource(), source.randomState(), h.getLevel().getStructureManager(), 1, new ChunkPos(1000, 1000), 0, h.getLevel(), biome -> true);
        h.assertTrue(start.isValid() && start.getPieces().size() == 1, "should have one piece");
        for (String biome : new String[] {"minecraft:plains", "minecraft:forest", "minecraft:taiga", "rttc:plains", "rttc:forest", "rttc:snowy_plains"}) {
            h.assertTrue(ruins.biomes().stream().anyMatch(holder -> holder.is(ResourceLocation.parse(biome))), "should be in " + biome);
        }
        h.succeed();
    }

    /** The hatch has to come out at the surface, wherever that is. */
    @GameTest(template = EMPTY)
    public static void bunkerReachesTheSurface(GameTestHelper h) {
        var level = h.getLevel();
        var registries = level.registryAccess();
        var bunker = registries.registryOrThrow(Registries.STRUCTURE).get(RTTC.id("bunker"));
        h.assertTrue(bunker != null && registries.registryOrThrow(Registries.STRUCTURE_SET).containsKey(RTTC.id("bunkers")), "should be there");
        var source = level.getChunkSource();
        var generator = source.getGenerator();
        var start = bunker.generate(registries, generator, generator.getBiomeSource(), source.randomState(), level.getStructureManager(), 1, new ChunkPos(1000, 1000), 0, level, biome -> true);
        h.assertTrue(start.isValid() && start.getPieces().size() == 1, "should have one piece");
        BoundingBox box = start.getPieces().getFirst().getBoundingBox();
        BlockPos middle = box.getCenter();
        int ground = generator.getFirstFreeHeight(middle.getX(), middle.getZ(), Heightmap.Types.WORLD_SURFACE_WG, level, source.randomState());
        h.assertTrue(box.maxY() == ground, "only the lever should be above the ground, " + box.maxY() + " and " + ground);
        var template = level.getStructureManager().get(RTTC.id("bunker")).orElseThrow();
        var chests = template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.CHEST);
        h.assertTrue(chests.size() == 1 && Ruins.BUNKER_LOOT.location().toString().equals(chests.getFirst().nbt().getString("LootTable")), "should have its chest");
        h.assertTrue(level.getServer().reloadableRegistries().getLootTable(Ruins.BUNKER_LOOT) != LootTable.EMPTY, "with loot");
        h.succeed();
    }

    /** The test world has no moon, but knows what would be there. */
    @GameTest(template = EMPTY)
    public static void moonRuinsHaveLoot(GameTestHelper h) {
        var level = h.getLevel();
        var registries = level.registryAccess();
        var ruin = registries.registryOrThrow(Registries.STRUCTURE).get(RTTC.id("moon_ruin"));
        h.assertTrue(ruin != null && registries.registryOrThrow(Registries.STRUCTURE_SET).containsKey(RTTC.id("moon_ruins")), "should be there");
        h.assertTrue(ruin.biomes().size() == 1 && ruin.biomes().stream().allMatch(biome -> biome.is(RTTC.id("moon"))), "only on the moon");
        for (String name : new String[] {"lander", "outpost", "monolith"}) {
            var template = level.getStructureManager().get(RTTC.id("moon_ruins/" + name)).orElseThrow();
            var chests = template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), name.equals("outpost") ? Blocks.BARREL : Blocks.CHEST);
            h.assertTrue(chests.size() == 1 && Ruins.MOON_LOOT.location().toString().equals(chests.getFirst().nbt().getString("LootTable")), name + " should have its chest");
        }
        h.assertTrue(level.getServer().reloadableRegistries().getLootTable(Ruins.MOON_LOOT) != LootTable.EMPTY, "with loot");
        h.succeed();
    }
}
