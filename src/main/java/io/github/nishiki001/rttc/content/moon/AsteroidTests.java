package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.ion.IonCloud;
import io.github.nishiki001.rttc.content.worldgen.Ruins;
import io.github.nishiki001.rttc.registry.ModAttachments;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import java.io.IOException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The test world has no asteroid belt, but knows what it would be made of. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class AsteroidTests {
    private static final String EMPTY = "empty";
    /** High above the other tests. */
    private static final BlockPos AT = new BlockPos(4, 120, 4);

    private AsteroidTests() {}

    private static void clear(GameTestHelper h) {
        BlockPos.betweenClosed(AT.offset(-16, -16, -16), AT.offset(16, 16, 16)).forEach(pos -> {
            if (!h.getBlockState(pos).isAir()) {
                h.setBlock(pos, Blocks.AIR);
            }
        });
    }

    /** Each kind of rock is what it says, in one piece around its middle, and none reaches too far. */
    @GameTest(template = EMPTY, batch = "asteroids", timeoutTicks = 200)
    public static void asteroidsAreMadeOfTheRightStuff(GameTestHelper h) {
        for (AsteroidFeature.Kind kind : AsteroidFeature.Kind.values()) {
            for (int radius : new int[] {3, 12}) {
                AsteroidFeature.place(h.getLevel(), h.absolutePos(AT), radius, kind, RandomSource.create(7 + radius));
                int all = 0, crystals = 0, ion = 0, metal = 0, ice = 0;
                for (BlockPos pos : BlockPos.betweenClosed(AT.offset(-16, -16, -16), AT.offset(16, 16, 16))) {
                    BlockState state = h.getBlockState(pos);
                    if (state.isAir()) {
                        continue;
                    }
                    h.assertTrue(Math.max(Math.abs(pos.getX() - AT.getX()), Math.max(Math.abs(pos.getY() - AT.getY()), Math.abs(pos.getZ() - AT.getZ()))) <= AsteroidFeature.REACH, "reaches too far");
                    all++;
                    crystals += state.is(ModBlocks.STAR_CRYSTAL_ORE) ? 1 : 0;
                    ion += state.is(ModBlocks.ION_CRYSTAL_ORE) ? 1 : 0;
                    metal += state.is(Blocks.RAW_IRON_BLOCK) || state.is(Blocks.RAW_COPPER_BLOCK) || state.is(Blocks.RAW_GOLD_BLOCK) ? 1 : 0;
                    ice += state.is(Blocks.ICE) || state.is(Blocks.PACKED_ICE) || state.is(Blocks.BLUE_ICE) ? 1 : 0;
                }
                clear(h);
                String what = kind + " of " + radius + ": " + all + " blocks, " + crystals + " crystals, " + metal + " metal, " + ice + " ice";
                h.assertTrue(all > radius * radius * radius && all < 6 * radius * radius * radius, what);
                h.assertTrue(kind == AsteroidFeature.Kind.ICE ? ice == all : ice == 0, what);
                h.assertTrue(kind == AsteroidFeature.Kind.METAL ? metal > 0 : metal == 0, what);
                h.assertTrue(kind == AsteroidFeature.Kind.ION ? ion > all / 30 && crystals == 0 : ion == 0, what);
                h.assertTrue(kind != AsteroidFeature.Kind.CRYSTAL || crystals > all / 30, what);
            }
        }
        h.succeed();
    }

    /** Between them there is nothing, not even a floor. */
    @GameTest(template = EMPTY)
    public static void beltIsEmpty(GameTestHelper h) {
        var registries = h.getLevel().registryAccess();
        var settings = registries.registryOrThrow(Registries.NOISE_SETTINGS).getOrThrow(ResourceKey.create(Registries.NOISE_SETTINGS, RTTC.id("belt")));
        RandomState random = RandomState.create(settings, registries.lookupOrThrow(Registries.NOISE), 3);
        h.assertTrue(random.router().finalDensity().compute(new DensityFunction.SinglePointContext(5, 0, 5)) < 0 && settings.defaultBlock().isAir(), "should be air");
        var biome = registries.registryOrThrow(Registries.BIOME).getOrThrow(ResourceKey.create(Registries.BIOME, RTTC.id("belt")));
        h.assertTrue(biome.getGenerationSettings().features().stream().anyMatch(step -> step.stream().anyMatch(feature -> feature.is(RTTC.id("asteroids")))), "with asteroids");
        h.succeed();
    }

    /** About a quarter of it, never too far from where one lands, with the rocks of the belt. */
    @GameTest(template = EMPTY)
    public static void beltHasIonClouds(GameTestHelper h) throws IOException {
        BiomeSource source = Land.regions(h.getLevel(), "belt");
        for (long seed : new long[] {1, 1976, -42}) {
            RandomState random = Land.of(h.getLevel(), "belt", seed).random();
            int cloud = 0, all = 0, nearest = Integer.MAX_VALUE;
            for (int x = -6000; x <= 6000; x += 100) {
                for (int z = -6000; z <= 6000; z += 100, all++) {
                    if (source.getNoiseBiome(QuartPos.fromBlock(x), 30, QuartPos.fromBlock(z), random.sampler()).is(IonCloud.BIOME)) {
                        cloud++;
                        nearest = Math.min(nearest, (int) Math.hypot(x, z));
                    }
                }
            }
            h.assertTrue(cloud > all * 0.15 && cloud < all * 0.38 && nearest < 1000, cloud + " of " + all + ", the nearest " + nearest + " away");
        }
        var biomes = h.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        h.assertTrue(biomes.getOrThrow(IonCloud.BIOME).getGenerationSettings().features().equals(
                biomes.getOrThrow(ResourceKey.create(Registries.BIOME, RTTC.id("belt"))).getGenerationSettings().features()), "with the same rocks");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void wrecksHaveLoot(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        for (String name : new String[] {"freighter", "station"}) {
            var barrels = level.getStructureManager().get(RTTC.id("belt_ruins/" + name)).orElseThrow().filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.BARREL);
            h.assertTrue(barrels.size() == 1 && Ruins.BELT_LOOT.location().toString().equals(barrels.getFirst().nbt().getString("LootTable")), name + " should have its barrel");
        }
        h.assertTrue(level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).containsKey(RTTC.id("belt_ruins")), "should be there");
        h.succeed();
    }

    /** The first landing makes its own ground. Whoever falls out comes back to it, hurt but alive, or goes home when the capsule is gone. */
    @GameTest(template = EMPTY, batch = "asteroids")
    public static void theLinePullsBack(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos top = AsteroidFeature.home(level, h.absolutePos(new BlockPos(4, 0, 4)));
        h.assertTrue(level.getBlockState(top).isAir() && level.getBlockState(top.below()).is(ModBlocks.ASTEROID_STONE) && level.getBlockState(top.offset(5, -1, 0)).is(ModBlocks.ASTEROID_STONE), "a flat rock");
        level.setBlockAndUpdate(top, ModBlocks.RETURN_CAPSULE.get().defaultBlockState());
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        try {
            player.setData(ModAttachments.BELT_CAPSULE, top);
            player.getAbilities().invulnerable = false;
            player.setHealth(3);
            player.teleportTo(level, top.getX(), 1, top.getZ(), 0, 0);
            Moon.pullBack(player);
            h.assertTrue(player.blockPosition().closerThan(top, 5) && player.getY() == top.getY(), "should stand next to the capsule, is at " + player.position());
            h.assertTrue(player.isAlive(), "and live");
            level.removeBlock(top, false);
            Moon.pullBack(player);
            h.assertTrue(player.isAlive() && !player.blockPosition().closerThan(top, 5), "wakes up at home without it");
        } finally {
            level.getServer().getPlayerList().remove(player);
            BlockPos.betweenClosed(top.offset(-8, -9, -8), top.offset(8, 1, 8)).forEach(pos -> level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState()));
        }
        h.succeed();
    }

    /** Star crystals only for those who go themselves. */
    @GameTest(template = EMPTY)
    public static void largeRocketReachesTheBelt(GameTestHelper h) {
        h.assertTrue(Rocket.LARGE.reaches(Planet.BELT) && !Rocket.SMALL.reaches(Planet.BELT), "only the large one");
        int stone = 0, iron = 0;
        for (ItemStack stack : Rocket.LARGE.cargo(Planet.BELT, h.getLevel().random)) {
            h.assertTrue(stack.is(ModItems.ASTEROID_STONE) || stack.is(Items.RAW_IRON), "not " + stack);
            stone += stack.is(ModItems.ASTEROID_STONE) ? stack.getCount() : 0;
            iron += stack.is(Items.RAW_IRON) ? stack.getCount() : 0;
        }
        h.assertTrue(stone >= 48 && iron >= 8, stone + " stone and " + iron + " iron");
        h.succeed();
    }
}
