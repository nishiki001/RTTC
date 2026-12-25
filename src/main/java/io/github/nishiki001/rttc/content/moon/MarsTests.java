package io.github.nishiki001.rttc.content.moon;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.content.gear.PoweredSuit;
import io.github.nishiki001.rttc.content.worldgen.Ruins;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import io.github.nishiki001.rttc.registry.ModFluids;
import java.io.IOException;
import java.util.HashMap;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The test world has no Mars, but knows what it would be made of. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class MarsTests {
    private static final String EMPTY = "empty";
    private static final LevelHeightAccessor HEIGHT = LevelHeightAccessor.create(0, 256);

    private MarsTests() {}

    private record Land(NoiseBasedChunkGenerator generator, RandomState random) {
        static Land of(ServerLevel level, long seed) {
            var registries = level.registryAccess();
            var settings = registries.registryOrThrow(Registries.NOISE_SETTINGS).getHolderOrThrow(ResourceKey.create(Registries.NOISE_SETTINGS, RTTC.id("mars")));
            var biome = registries.registryOrThrow(Registries.BIOME).getHolderOrThrow(ResourceKey.create(Registries.BIOME, RTTC.id("mars")));
            return new Land(new NoiseBasedChunkGenerator(new FixedBiomeSource(biome), settings), RandomState.create(settings.value(), registries.lookupOrThrow(Registries.NOISE), seed));
        }

        /** Without making chunks. The density falls evenly with the height, by 1 in 64 blocks. */
        int height(int x, int z) {
            return Mth.floor(88 + 64 * this.random.router().finalDensity().compute(new DensityFunction.SinglePointContext(x, 88, z)));
        }
    }

    /** Dunes, tables and canyons, whatever the seed. */
    @GameTest(template = EMPTY)
    public static void marsHasCanyons(GameTestHelper h) {
        for (long seed : new long[] {1, 1976}) {
            Land land = Land.of(h.getLevel(), seed);
            int low = 0, high = 0, all = 0;
            for (int x = 0; x < 1600; x += 32) {
                for (int z = 0; z < 1600; z += 32) {
                    int y = land.height(x, z);
                    h.assertTrue(y > 25 && y < 140, "should be in bounds, is " + y);
                    low += y < 64 ? 1 : 0;
                    high += y > 104 ? 1 : 0;
                    all++;
                }
            }
            h.assertTrue(low > all / 100 && low < all / 5 && high > all / 100 && high < all / 3, "seed " + seed + ": " + low + " places in canyons and " + high + " on tables, of " + all);
        }
        h.succeed();
    }

    /** One chunk of it, with its surface. */
    @GameTest(template = EMPTY)
    public static void marsIsMadeOfMars(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        Land land = Land.of(level, 1976);
        var biomes = level.registryAccess().registryOrThrow(Registries.BIOME);
        ChunkPos here = new ChunkPos(40, 40); // the same land every time
        ProtoChunk chunk = new ProtoChunk(here, UpgradeData.EMPTY, HEIGHT, biomes, null);
        // a worker does it and asks the server for structures nearby, so nobody may wait for it here
        CompletableFuture<ChunkAccess> work = land.generator.fillFromNoise(Blender.empty(), land.random, level.structureManager(), chunk);
        h.succeedWhen(() -> {
            h.assertTrue(work.isDone(), "still working");
            checkSurface(h, land, work.join());
        });
    }

    /** All three within reach of where one lands, and most of it desert. */
    @GameTest(template = EMPTY)
    public static void marsHasRegions(GameTestHelper h) throws IOException {
        ServerLevel level = h.getLevel();
        JsonObject stem;
        try (var reader = level.getServer().getResourceManager().openAsReader(RTTC.id("dimension/mars.json"))) {
            stem = JsonParser.parseReader(reader).getAsJsonObject();
        }
        BiomeSource source = BiomeSource.CODEC.parse(level.registryAccess().createSerializationContext(JsonOps.INSTANCE), stem.getAsJsonObject("generator").get("biome_source")).getOrThrow();
        h.assertTrue(source.possibleBiomes().size() == 3, "three regions");
        for (long seed : new long[] {1, 1976, -42}) {
            var sampler = Land.of(level, seed).random.sampler();
            Map<String, Integer> found = new HashMap<>();
            Map<String, Integer> nearest = new HashMap<>();
            int all = 0;
            for (int x = -4000; x <= 4000; x += 100) {
                for (int z = -4000; z <= 4000; z += 100, all++) {
                    String name = source.getNoiseBiome(QuartPos.fromBlock(x), 0, QuartPos.fromBlock(z), sampler).unwrapKey().orElseThrow().location().getPath();
                    found.merge(name, 1, Integer::sum);
                    nearest.merge(name, (int) Math.hypot(x, z), Math::min);
                }
            }
            for (String name : List.of("mars_volcanoes", "mars_ice")) {
                h.assertTrue(found.getOrDefault(name, 0) > all / 10 && nearest.get(name) <= 2500, "seed " + seed + ": " + found + " of " + all + ", nearest " + nearest);
            }
            h.assertTrue(found.get("mars") > all / 3, "mostly desert: " + found + " of " + all);
        }
        h.succeed();
    }

    /** Ice and snow in the one, dark stone in the other. */
    @GameTest(template = EMPTY)
    public static void regionsLookDifferent(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        Land land = Land.of(level, 1976);
        var biomes = level.registryAccess().registryOrThrow(Registries.BIOME);
        ChunkPos here = new ChunkPos(40, 40); // the same land every time
        Map<String, CompletableFuture<ChunkAccess>> work = new HashMap<>();
        for (String name : List.of("mars_ice", "mars_volcanoes")) {
            work.put(name, land.generator.fillFromNoise(Blender.empty(), land.random, level.structureManager(), new ProtoChunk(here, UpgradeData.EMPTY, HEIGHT, biomes, null)));
        }
        h.succeedWhen(() -> {
            h.assertTrue(work.values().stream().allMatch(CompletableFuture::isDone), "still working");
            work.forEach((name, done) -> {
                ChunkAccess chunk = done.join();
                var biome = biomes.getHolderOrThrow(ResourceKey.create(Registries.BIOME, RTTC.id(name)));
                land.generator.buildSurface(chunk, new WorldGenerationContext(land.generator, HEIGHT), land.random, level.structureManager(), new BiomeManager((x, y, z) -> biome, 0), biomes, Blender.empty());
                int ice = 0;
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        int top = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
                        BlockState ground = chunk.getBlockState(new BlockPos(x, top, z));
                        h.assertTrue(name.equals("mars_ice") ? ground.is(Blocks.SNOW_BLOCK) || ground.is(BlockTags.ICE)
                                : ground.is(ModBlocks.VOLCANIC_STONE) || ground.is(ModBlocks.MARS_DUST) || top < 66 && ground.is(Blocks.MAGMA_BLOCK), name + " has " + ground + " at " + top);
                        ice += chunk.getBlockState(new BlockPos(x, top - 5, z)).is(Blocks.ICE) ? 1 : 0;
                    }
                }
                h.assertTrue(name.equals("mars_ice") == ice > 128, name + " has ice in " + ice + " places");
            });
        });
    }

    /** One that stands on a plain: its lava stays inside, and there is sulphur on it. */
    @GameTest(template = EMPTY, batch = "volcano", timeoutTicks = 200)
    public static void volcanoesHoldTheirLava(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos middle = new ChunkPos(h.absolutePos(new BlockPos(0, 0, 11_000))).getMiddleBlockPosition(0);
        ChunkPos.rangeClosed(new ChunkPos(middle), 3).forEach(c -> level.setChunkForced(c.x, c.z, true));
        int ground = level.getHeight(Heightmap.Types.WORLD_SURFACE, middle.getX(), middle.getZ()), reach = VolcanoFeature.LARGEST;
        h.assertTrue(VolcanoFeature.build(level, middle, reach, RandomSource.create(4)), "flat enough");
        h.assertTrue(level.getHeight(Heightmap.Types.WORLD_SURFACE, middle.getX() + 6, middle.getZ()) > ground + 12, "a mountain");
        h.runAfterDelay(100, () -> {
            int lava = 0, sulphur = 0;
            for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-reach - 8, ground, -reach - 8), middle.offset(reach + 8, ground + reach + 2, reach + 8))) {
                BlockState state = level.getBlockState(pos);
                if (state.is(Blocks.LAVA)) {
                    lava++;
                    h.assertTrue(state.getFluidState().isSource() && Math.hypot(pos.getX() - middle.getX(), pos.getZ() - middle.getZ()) < 7, "none runs out, but there is some at " + pos);
                }
                sulphur += state.is(ModBlocks.SULPHUR_CRUST) ? 1 : 0;
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            ChunkPos.rangeClosed(new ChunkPos(middle), 3).forEach(c -> level.setChunkForced(c.x, c.z, false));
            h.assertTrue(lava > 100 && sulphur > 30, lava + " lava and " + sulphur + " sulphur");
            h.succeed();
        });
    }

    private static void checkSurface(GameTestHelper h, Land land, ChunkAccess filled) {
        ServerLevel level = h.getLevel();
        ChunkPos here = filled.getPos();
        var biomes = level.registryAccess().registryOrThrow(Registries.BIOME);
        land.generator.buildSurface(filled, new WorldGenerationContext(land.generator, HEIGHT), land.random, level.structureManager(), level.getBiomeManager(), biomes, Blender.empty());
        int stone = 0, banded = 0;
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int top = filled.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
                BlockState ground = filled.getBlockState(new BlockPos(x, top, z));
                boolean rock = ground.is(ModBlocks.MARS_STONE) || ground.is(ModBlocks.BANDED_MARS_STONE), plain = top > 83 && top < 93;
                h.assertTrue(ground.is(ModBlocks.MARS_DUST) || rock && !plain || top < 66 && ground.is(Blocks.ICE), "on top: " + ground + " at " + top);
                h.assertTrue(filled.getBlockState(new BlockPos(x, 0, z)).is(Blocks.BEDROCK), "bedrock below");
                for (int y = 6; y < top; y++) {
                    BlockState state = filled.getBlockState(new BlockPos(x, y, z));
                    stone += state.is(ModBlocks.MARS_STONE) ? 1 : 0;
                    banded += state.is(ModBlocks.BANDED_MARS_STONE) ? 1 : 0;
                    h.assertTrue(state.getFluidState().isEmpty(), "dry");
                }
            }
        }
        int middle = filled.getHeight(Heightmap.Types.WORLD_SURFACE_WG, 8, 8);
        h.assertTrue(Math.abs(middle - land.height(here.getMinBlockX() + 8, here.getMinBlockZ() + 8)) <= 3, "the other test should measure the same: " + middle);
        h.assertTrue(stone > banded && banded > 0, stone + " stone, " + banded + " banded");
    }

    @GameTest(template = EMPTY)
    public static void marsIsLighterThanHomeButNotLikeTheMoon(GameTestHelper h) {
        var zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 2, 3));
        double before = zombie.getAttributeValue(Attributes.GRAVITY), fall = zombie.getAttributeValue(Attributes.SAFE_FALL_DISTANCE);
        Moon.setLight(zombie, Planet.MOON);
        Moon.setLight(zombie, Planet.MARS); // straight from one to the other
        h.assertTrue(Math.abs(zombie.getAttributeValue(Attributes.GRAVITY) - before * 0.6) < 1e-6 && zombie.getAttributeValue(Attributes.SAFE_FALL_DISTANCE) == fall + 4, "gravity " + zombie.getAttributeValue(Attributes.GRAVITY));
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void nothingToBreatheOnMars(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        LivingBreatheEvent bare = new LivingBreatheEvent(player, true, 1, 4), near = new LivingBreatheEvent(player, true, 1, 4), suited = new LivingBreatheEvent(player, true, 1, 4);
        Moon.breathe(bare, player, Planet.MARS, false);
        Moon.breathe(near, player, Planet.MARS, true);
        h.assertTrue(!bare.canBreathe() && near.canBreathe(), "only where there is air");
        player.setItemSlot(EquipmentSlot.HEAD, EnergyItem.full(ModItems.ECLIPSE_HELMET.toStack()));
        player.setItemSlot(EquipmentSlot.CHEST, PoweredSuit.full(ModItems.ECLIPSE_CHESTPLATE.toStack()));
        Moon.breathe(suited, player, Planet.MARS, false);
        h.assertTrue(suited.canBreathe(), "or in an Eclipse Suit");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void niobiumNeedsDiamond(GameTestHelper h) {
        BlockPos at = h.absolutePos(new BlockPos(3, 2, 3));
        BlockState ore = ModBlocks.NIOBIUM_ORE.get().defaultBlockState();
        h.assertTrue(!new ItemStack(Items.IRON_PICKAXE).isCorrectToolForDrops(ore) && new ItemStack(Items.DIAMOND_PICKAXE).isCorrectToolForDrops(ore), "needs a diamond pickaxe");
        List<ItemStack> drops = Block.getDrops(ore, h.getLevel(), at, null, null, new ItemStack(Items.DIAMOND_PICKAXE));
        h.assertTrue(drops.size() == 1 && drops.getFirst().is(ModItems.RAW_NIOBIUM), "drops " + drops);
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void marsRuinsHaveLoot(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var registries = level.registryAccess();
        var ruin = registries.registryOrThrow(Registries.STRUCTURE).get(RTTC.id("mars_ruin"));
        h.assertTrue(ruin != null && registries.registryOrThrow(Registries.STRUCTURE_SET).containsKey(RTTC.id("mars_ruins")), "should be there");
        h.assertTrue(ruin.biomes().size() == 3 && ruin.biomes().stream().allMatch(biome -> biome.unwrapKey().orElseThrow().location().getPath().startsWith("mars")), "only on Mars");
        for (String name : List.of("rover", "habitat", "greenhouse")) {
            var barrels = level.getStructureManager().get(RTTC.id("mars_ruins/" + name)).orElseThrow().filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.BARREL);
            h.assertTrue(barrels.size() == 1 && Ruins.MARS_LOOT.location().toString().equals(barrels.getFirst().nbt().getString("LootTable")), name + " should have its barrel");
        }
        h.assertTrue(level.getServer().reloadableRegistries().getLootTable(Ruins.MARS_LOOT) != LootTable.EMPTY, "with loot");
        h.succeed();
    }

    /** What the wiki says: close the holes, bring oxygen and power, and the old habitat has air again. */
    @GameTest(template = EMPTY)
    public static void habitatCanBeRepaired(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos at = h.absolutePos(new BlockPos(0, 60, 0));
        level.getStructureManager().get(RTTC.id("mars_ruins/habitat")).orElseThrow().placeInWorld(level, at, at, new StructurePlaceSettings(), level.random, Block.UPDATE_CLIENTS);
        BlockPos ventPos = at.offset(5, 1, 1);
        OxygenVentBlockEntity vent = (OxygenVentBlockEntity) level.getBlockEntity(ventPos);
        vent.energy.set(10_000);
        vent.tank.fill(new FluidStack(ModFluids.OXYGEN, 1000), IFluidHandler.FluidAction.EXECUTE);
        var inside = Vec3.atCenterOf(at.offset(5, 2, 4));
        vent.second(level, true);
        h.assertFalse(AirSupplies.of(level).reach(inside, level.getGameTime()), "leaks");
        for (BlockPos hole : BlockPos.betweenClosed(at.offset(1, 1, 1), at.offset(9, 4, 7))) {
            boolean wall = hole.getX() == at.getX() + 1 || hole.getX() == at.getX() + 9 || hole.getZ() == at.getZ() + 7 || hole.getY() == at.getY() + 4;
            if (wall && (level.getBlockState(hole).isAir() || level.getBlockState(hole).is(ModBlocks.MARS_DUST))) {
                level.setBlock(hole, ModBlocks.MARS_BRICKS.get().defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
        vent.second(level, true); // it only searches every other second
        vent.second(level, true);
        h.assertTrue(AirSupplies.of(level).reach(inside, level.getGameTime()), "holds: " + vent.describe().getString());
        AirSupplies.of(level).remove(ventPos);
        BlockPos.betweenClosed(at, at.offset(10, 4, 8)).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
        h.succeed();
    }

    /** Only the large rocket reaches Mars. The choice is kept, and each planet has its own capsule. */
    @GameTest(template = EMPTY)
    public static void rocketChoosesItsPlanet(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 1, 1);
        MissionControlBlockEntity small = MoonTests.buildPad(h, at, Rocket.SMALL);
        small.choose();
        h.assertTrue(small.destination() == Planet.MOON, "the small one only reaches the moon");
        MoonTests.clearPad(h);
        MissionControlBlockEntity control = MoonTests.buildPad(h, at, Rocket.LARGE);
        control.setCapsule(new BlockPos(1, 2, 3));
        control.choose();
        h.assertTrue(control.destination() == Planet.MARS && control.capsule() == null, "no capsule on Mars yet");
        control.setCapsule(new BlockPos(4, 5, 6));
        MissionControlBlockEntity loaded = MoonTests.roundTrip(h, control);
        h.assertTrue(loaded.destination() == Planet.MARS && new BlockPos(4, 5, 6).equals(loaded.capsule()), "saved");
        loaded.choose();
        h.assertTrue(loaded.destination() == Planet.BELT && loaded.capsule() == null, "nor in the belt");
        loaded.choose();
        h.assertTrue(loaded.destination() == Planet.MOON && new BlockPos(1, 2, 3).equals(loaded.capsule()), "and the one on the moon as well");
        CompoundTag shown = control.getUpdateTag(h.getLevel().registryAccess());
        h.assertTrue(shown.getInt("destination") == Planet.MARS.ordinal(), "the client knows");
        MoonTests.fillRocket(h, control, Rocket.LARGE);
        h.succeedWhen(() -> {
            control.launch(h.getLevel());
            h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.COUNTDOWN, "should count: " + control.describe().getString());
            control.choose();
            h.assertTrue(control.destination() == Planet.MARS, "too late to change it");
            MoonTests.clearPad(h);
        });
    }

    /** Twice as long as to the moon, and it never brings niobium. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void marsCargo(GameTestHelper h) {
        MissionControlBlockEntity control = MoonTests.buildPad(h, new BlockPos(3, 1, 1), Rocket.LARGE);
        MoonTests.fillRocket(h, control, Rocket.LARGE);
        control.choose();
        h.runAfterDelay(20, () -> {
            control.launch(h.getLevel());
            control.skip(200);
        });
        h.runAfterDelay(22, () -> control.skip(200));
        h.runAfterDelay(24, () -> control.skip(6000));
        h.runAfterDelay(26, () -> {
            h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.AWAY && control.describe().getString().contains("Mars"), "still away: " + control.describe().getString());
            control.skip(6000);
        });
        h.runAfterDelay(28, () -> control.skip(200));
        h.runAfterDelay(30, () -> {
            int stone = 0, ice = 0, other = 0;
            for (int slot = 0; slot < control.items.getSlots(); slot++) {
                ItemStack stack = control.items.extractItem(slot, 64, false);
                stone += stack.is(ModItems.MARS_STONE) ? stack.getCount() : 0;
                ice += stack.is(Items.ICE) ? stack.getCount() : 0;
                other += stack.is(ModItems.MARS_STONE) || stack.is(Items.ICE) ? 0 : stack.getCount();
            }
            h.assertTrue(stone >= 48 && stone <= 80 && ice >= 8 && ice <= 16 && other == 0, stone + " stone, " + ice + " ice, " + other + " other");
            MoonTests.clearPad(h);
            h.succeed();
        });
    }
}
