package io.github.nishiki001.rttc.content.bees;

import com.mojang.authlib.GameProfile;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemHandlerHelper;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class BeeTests {
    private static final String EMPTY = "empty";
    private static final BlockPos ONE = new BlockPos(1, 2, 1), TWO = new BlockPos(3, 2, 1), HOME = new BlockPos(5, 2, 1);

    private BeeTests() {}

    private static HiveBlockEntity hive(GameTestHelper h, BlockPos pos, Block block, BeeBreed breed) {
        h.setBlock(pos, block);
        HiveBlockEntity hive = h.getBlockEntity(pos);
        if (breed != null) {
            hive.settle(breed);
        }
        return hive;
    }

    private static void flower(GameTestHelper h, BlockPos pos, Block flower) {
        h.setBlock(pos.below(), Blocks.GRASS_BLOCK);
        h.setBlock(pos, flower);
    }

    private static void work(GameTestHelper h, HiveBlockEntity hive, int steps) {
        for (int i = 0; i < steps; i++) {
            hive.work(h.getLevel(), true, false);
        }
    }

    private static ServerPlayer player(GameTestHelper h, String name) {
        ServerPlayer player = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
        player.getInventory().clearContent();
        player.setHealth(player.getMaxHealth());
        player.removeAllEffects();
        return player;
    }

    @GameTest(template = EMPTY)
    public static void moreFlowersMoreCombs(GameTestHelper h) {
        HiveBlockEntity skep = hive(h, ONE, ModBlocks.SKEP.get(), BeeBreed.MEADOW);
        work(h, skep, 60);
        h.assertTrue(skep.combs.getStackInSlot(0).isEmpty(), "no combs without flowers");
        flower(h, new BlockPos(1, 2, 3), Blocks.POPPY);
        flower(h, new BlockPos(2, 2, 3), Blocks.POPPY);
        work(h, skep, 30);
        h.assertTrue(skep.combs.getStackInSlot(0).getCount() == 1, "two of a kind count once");
        flower(h, new BlockPos(3, 2, 3), Blocks.DANDELION);
        work(h, skep, 30);
        h.assertTrue(skep.combs.getStackInSlot(0).getCount() == 3, "two kinds are twice as fast");
        work(h, skep, 1000);
        h.assertTrue(skep.combs.getStackInSlot(0).getCount() == HiveBlockEntity.SKEP_COMBS && !h.getBlockState(ONE).getValue(HiveBlock.BUSY), "it should stop when full");
        h.succeed();
    }

    /** With the ticks that it schedules itself. */
    @GameTest(template = EMPTY, timeoutTicks = 260)
    public static void hiveTicksByItself(GameTestHelper h) {
        flower(h, new BlockPos(3, 2, 3), Blocks.DANDELION);
        hive(h, ONE, ModBlocks.SKEP.get(), BeeBreed.DUSK);
        h.succeedWhen(() -> h.assertTrue(h.getBlockState(ONE).getValue(HiveBlock.BUSY), "bees should fly"));
    }

    @GameTest(template = EMPTY)
    public static void breedsSleep(GameTestHelper h) {
        for (BeeBreed breed : BeeBreed.values()) {
            h.assertTrue(breed.isAwake(true, false), "all work on a nice day");
        }
        h.assertTrue(!BeeBreed.MEADOW.isAwake(false, false) && !BeeBreed.MEADOW.isAwake(true, true) && BeeBreed.FOREST.isAwake(true, true) && !BeeBreed.FOREST.isAwake(false, false)
                && BeeBreed.DUNE.isAwake(false, false) && !BeeBreed.DUNE.isAwake(true, true) && BeeBreed.ROYAL.isAwake(false, true), "who sleeps when");
        flower(h, new BlockPos(3, 2, 3), Blocks.DANDELION);
        HiveBlockEntity skep = hive(h, ONE, ModBlocks.SKEP.get(), BeeBreed.MEADOW);
        for (int i = 0; i < 60; i++) {
            skep.work(h.getLevel(), false, false);
        }
        h.assertTrue(skep.combs.getStackInSlot(0).isEmpty(), "nothing at night");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void twoBreedsMakeAThird(GameTestHelper h) {
        flower(h, new BlockPos(3, 2, 3), Blocks.DANDELION);
        HiveBlockEntity one = hive(h, ONE, ModBlocks.SKEP.get(), BeeBreed.MEADOW);
        hive(h, TWO, ModBlocks.SKEP.get(), BeeBreed.FOREST);
        work(h, one, 100);
        HiveBlockEntity home = hive(h, HOME, ModBlocks.BEEHOUSE.get(), null);
        work(h, one, HiveBlockEntity.BROOD - 1);
        h.assertTrue(home.breed() == null, "it takes its time, from when there is a home");
        work(h, one, 1);
        h.assertTrue(home.breed() == BeeBreed.ORCHARD, "meadow and forest make orchard, not " + home.breed());
        h.assertTrue(one.breed() == BeeBreed.MEADOW, "the parents stay");
        h.succeed();
    }

    /** Forest and golden don't go together, and one alone has nobody. */
    @GameTest(template = EMPTY)
    public static void notEveryPairHasYoung(GameTestHelper h) {
        flower(h, new BlockPos(3, 2, 3), Blocks.DANDELION);
        HiveBlockEntity one = hive(h, ONE, ModBlocks.SKEP.get(), BeeBreed.FOREST), home = hive(h, HOME, ModBlocks.SKEP.get(), null);
        work(h, one, 2 * HiveBlockEntity.BROOD);
        hive(h, TWO, ModBlocks.SKEP.get(), BeeBreed.GOLDEN);
        work(h, one, 2 * HiveBlockEntity.BROOD);
        h.assertTrue(home.breed() == null, "no young ones");
        h.assertTrue(BeeBreed.cross(BeeBreed.DUSK, BeeBreed.ORCHARD) == BeeBreed.ROYAL && BeeBreed.cross(BeeBreed.DUNE, BeeBreed.DUNE) == BeeBreed.DUNE, "others have");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void royalJellyOnlyInABeehouse(GameTestHelper h) {
        flower(h, new BlockPos(3, 2, 3), Blocks.DANDELION);
        HiveBlockEntity house = hive(h, ONE, ModBlocks.BEEHOUSE.get(), BeeBreed.ROYAL), skep = hive(h, HOME, ModBlocks.SKEP.get(), BeeBreed.ROYAL);
        work(h, house, 18);
        work(h, skep, 30);
        h.assertTrue(house.combs.getStackInSlot(0).getCount() == 2 && house.combs.getStackInSlot(1).is(ModItems.ROYAL_JELLY), "two combs and jelly");
        h.assertTrue(skep.combs.getStackInSlot(0).is(Items.HONEYCOMB) && skep.combs.getStackInSlot(0).getCount() == 2, "a skep has room for combs only");
        h.assertTrue(ItemHandlerHelper.insertItem(house.combs, new ItemStack(Items.HONEYCOMB), true).getCount() == 1, "nothing goes in");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void swarmMovesInAndOut(GameTestHelper h) {
        ServerPlayer player = player(h, "beekeeper");
        HiveBlockEntity skep = hive(h, ONE, ModBlocks.SKEP.get(), null);
        player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.SWARMS.get(BeeBreed.DUNE).toStack(2));
        h.useBlock(ONE, player);
        h.useBlock(ONE, player);
        h.assertTrue(skep.breed() == BeeBreed.DUNE && player.getMainHandItem().getCount() == 1, "one moves in, and only one");
        player.getInventory().clearContent();
        h.assertTrue(skep.giveSwarm(player) && skep.breed() == null && player.getInventory().countItem(ModItems.SWARMS.get(BeeBreed.DUNE).get()) == 1 && !skep.giveSwarm(player), "and out again, once");
        skep.settle(BeeBreed.DUNE);
        h.getLevel().destroyBlock(h.absolutePos(ONE), true);
        h.assertItemEntityPresent(ModItems.SWARMS.get(BeeBreed.DUNE).get(), ONE, 2);
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void smokeCalmsANest(GameTestHelper h) {
        ServerPlayer player = player(h, "smoker");
        h.setBlock(ONE, ModBlocks.WILD_NEST.get().defaultBlockState().setValue(WildNestBlock.BREED, BeeBreed.FOREST));
        h.setBlock(HOME, ModBlocks.WILD_NEST.get().defaultBlockState().setValue(WildNestBlock.BREED, BeeBreed.DUNE));
        ItemStack smoker = ModItems.BEE_SMOKER.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, smoker);
        h.useBlock(ONE, player);
        h.assertTrue(h.getBlockState(ONE).getValue(WildNestBlock.CALM) && smoker.getDamageValue() == 1, "smoke calms them");
        player.gameMode.destroyBlock(h.absolutePos(ONE));
        h.assertTrue(!player.hasEffect(MobEffects.POISON), "calm bees don't sting");
        h.assertItemEntityPresent(ModItems.SWARMS.get(BeeBreed.FOREST).get(), ONE, 2);
        player.gameMode.destroyBlock(h.absolutePos(HOME));
        h.assertItemEntityPresent(Items.HONEYCOMB, HOME, 1.5);
        h.assertItemEntityNotPresent(ModItems.SWARMS.get(BeeBreed.DUNE).get(), HOME, 1.5);
        h.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 700)
    public static void smokeWearsOff(GameTestHelper h) {
        h.setBlock(ONE, ModBlocks.WILD_NEST.get());
        WildNestBlock.calm(h.getLevel(), h.absolutePos(ONE), h.getBlockState(ONE));
        h.runAfterDelay(WildNestBlock.CALM_TICKS - 20, () -> h.assertTrue(h.getBlockState(ONE).getValue(WildNestBlock.CALM), "half a minute"));
        h.runAfterDelay(WildNestBlock.CALM_TICKS + 20, () -> {
            h.assertTrue(!h.getBlockState(ONE).getValue(WildNestBlock.CALM), "and no longer");
            h.succeed();
        });
    }

    /** In Classic worlds, too, and only where one can hang. */
    @GameTest(template = EMPTY, skyAccess = true)
    public static void nestsGrowUnderLeaves(GameTestHelper h) {
        var access = h.getLevel().registryAccess();
        var biomes = access.registryOrThrow(Registries.BIOME);
        Map.of("plains", "meadow", "swamp", "meadow", "forest", "forest", "taiga", "forest", "jungle", "forest", "desert", "dune").forEach((biome, breed) -> {
            var nest = ResourceKey.create(Registries.PLACED_FEATURE, RTTC.id("wild_nest_" + breed));
            for (ResourceLocation id : List.of(RTTC.id(biome), ResourceLocation.withDefaultNamespace(biome))) {
                var features = biomes.getOrThrow(ResourceKey.create(Registries.BIOME, id)).getGenerationSettings().features().get(GenerationStep.Decoration.VEGETAL_DECORATION.ordinal());
                h.assertTrue(features.stream().anyMatch(f -> f.is(nest)), "no " + breed + " bees in " + id);
            }
        });
        BlockPos.betweenClosed(2, 6, 2, 5, 6, 5).forEach(pos -> h.setBlock(pos, Blocks.OAK_LEAVES));
        var feature = access.registryOrThrow(Registries.CONFIGURED_FEATURE).getOrThrow(ResourceKey.create(Registries.CONFIGURED_FEATURE, RTTC.id("wild_nest_forest")));
        feature.place(h.getLevel(), h.getLevel().getChunkSource().getGenerator(), RandomSource.create(1), h.absolutePos(new BlockPos(3, 2, 3)));
        int nests = 0;
        for (BlockPos pos : BlockPos.betweenClosed(2, 5, 2, 5, 5, 5)) {
            nests += h.getBlockState(pos).is(ModBlocks.WILD_NEST.get()) ? 1 : 0;
        }
        h.assertTrue(nests == 1, "one nest under the leaves, not " + nests);
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void anotherPartnerStartsFromTheBeginning(GameTestHelper h) {
        flower(h, new BlockPos(3, 2, 3), Blocks.DANDELION);
        HiveBlockEntity one = hive(h, ONE, ModBlocks.SKEP.get(), BeeBreed.MEADOW), two = hive(h, TWO, ModBlocks.SKEP.get(), BeeBreed.FOREST), home = hive(h, HOME, ModBlocks.SKEP.get(), null);
        work(h, one, HiveBlockEntity.BROOD - 1);
        two.settle(BeeBreed.DUNE);
        work(h, one, HiveBlockEntity.BROOD - 1);
        h.assertTrue(home.breed() == null, "the new pair needs its own time");
        work(h, one, 1);
        h.assertTrue(home.breed() == BeeBreed.GOLDEN, "then golden ones");
        h.succeed();
    }

    /** And the comparator says so. */
    @GameTest(template = EMPTY)
    public static void skepNeverHoldsMoreThanFits(GameTestHelper h) {
        flower(h, new BlockPos(3, 2, 3), Blocks.DANDELION);
        HiveBlockEntity skep = hive(h, ONE, ModBlocks.SKEP.get(), BeeBreed.MEADOW);
        work(h, skep, 7 * 30);
        skep.settle(BeeBreed.ORCHARD);
        work(h, skep, 100);
        h.assertTrue(skep.combs.getStackInSlot(0).getCount() == HiveBlockEntity.SKEP_COMBS, "8 and no more");
        h.assertTrue(h.getBlockState(ONE).getAnalogOutputSignal(h.getLevel(), h.absolutePos(ONE)) == 15, "full");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void hiveSurvivesAReload(GameTestHelper h) {
        flower(h, new BlockPos(3, 2, 3), Blocks.DANDELION);
        HiveBlockEntity one = hive(h, ONE, ModBlocks.SKEP.get(), BeeBreed.MEADOW), home = hive(h, HOME, ModBlocks.SKEP.get(), null);
        hive(h, TWO, ModBlocks.SKEP.get(), BeeBreed.FOREST);
        work(h, one, HiveBlockEntity.BROOD - 1);
        var registries = h.getLevel().registryAccess();
        CompoundTag saved = one.saveWithFullMetadata(registries);
        h.setBlock(ONE, Blocks.AIR);
        HiveBlockEntity again = hive(h, ONE, ModBlocks.SKEP.get(), null);
        again.loadWithComponents(saved, registries);
        again.onLoad();
        h.assertTrue(again.breed() == BeeBreed.MEADOW && h.getLevel().getBlockTicks().hasScheduledTick(h.absolutePos(ONE), ModBlocks.SKEP.get()), "the bees are still there and go on");
        work(h, again, 1);
        h.assertTrue(home.breed() == BeeBreed.ORCHARD && again.combs.getStackInSlot(0).getCount() == 1, "so are the brood and the comb");
        h.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void hopperTakesCombs(GameTestHelper h) {
        flower(h, new BlockPos(3, 3, 3), Blocks.DANDELION);
        h.setBlock(ONE, Blocks.HOPPER);
        work(h, hive(h, ONE.above(), ModBlocks.SKEP.get(), BeeBreed.MEADOW), 30);
        h.succeedWhen(() -> h.assertContainerContains(ONE, Items.HONEYCOMB));
    }

    @GameTest(template = EMPTY)
    public static void nestFallsWithItsTree(GameTestHelper h) {
        h.setBlock(ONE.above(), Blocks.OAK_LEAVES);
        h.setBlock(ONE, ModBlocks.WILD_NEST.get());
        h.setBlock(HOME.below(), Blocks.SAND);
        h.setBlock(HOME, ModBlocks.WILD_NEST.get().defaultBlockState().setValue(WildNestBlock.BREED, BeeBreed.DUNE));
        h.setBlock(ONE.south(), Blocks.STONE);
        h.setBlock(HOME.south(), Blocks.STONE);
        h.assertBlockPresent(ModBlocks.WILD_NEST.get(), ONE);
        h.assertBlockPresent(ModBlocks.WILD_NEST.get(), HOME);
        h.setBlock(ONE.above(), Blocks.AIR);
        h.setBlock(HOME.below(), Blocks.AIR);
        h.assertBlockNotPresent(ModBlocks.WILD_NEST.get(), ONE);
        h.assertBlockNotPresent(ModBlocks.WILD_NEST.get(), HOME);
        h.succeed();
    }

    @GameTest(template = EMPTY, skyAccess = true)
    public static void duneBeesLiveOnSand(GameTestHelper h) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, Blocks.SAND));
        var feature = h.getLevel().registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getOrThrow(ResourceKey.create(Registries.CONFIGURED_FEATURE, RTTC.id("wild_nest_dune")));
        h.assertTrue(feature.place(h.getLevel(), h.getLevel().getChunkSource().getGenerator(), RandomSource.create(1), h.absolutePos(new BlockPos(3, 2, 3))), "there is sand");
        long mounds = BlockPos.betweenClosedStream(0, 2, 0, 7, 2, 7).filter(pos -> h.getBlockState(pos).is(ModBlocks.WILD_NEST.get())).count();
        h.assertTrue(mounds == 1, "one mound on it, not " + mounds);
        h.succeed();
    }
}
