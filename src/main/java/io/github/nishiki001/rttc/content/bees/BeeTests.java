package io.github.nishiki001.rttc.content.bees;

import com.mojang.authlib.GameProfile;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.electric.EnergyHatchBlockEntity;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.kinetic.TestPower;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.TwoHigh;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModRecipes;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class BeeTests {
    private static final String EMPTY = "empty";
    private static final BlockPos ONE = new BlockPos(1, 2, 1), TWO = new BlockPos(3, 2, 1), HOME = new BlockPos(5, 2, 1);

    private BeeTests() {}

    private static HiveBlockEntity hive(GameTestHelper h, BlockPos pos, Block block, BeeBreed... breeds) {
        h.setBlock(pos, block);
        if (block == ModBlocks.BEE_TOWER.get()) {
            h.setBlock(pos.above(), block.defaultBlockState().setValue(TwoHigh.HALF, DoubleBlockHalf.UPPER));
        }
        HiveBlockEntity hive = h.getBlockEntity(pos);
        for (int i = 0; i < breeds.length; i++) {
            hive.items.setStackInSlot(i, ModItems.SWARMS.get(breeds[i]).toStack());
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

    /** All combs and whatever else came out. */
    private static int count(HiveBlockEntity hive, Item item) {
        int count = 0;
        for (int slot = hive.tier.inputs(); slot < hive.items.getSlots(); slot++) {
            count += hive.items.getStackInSlot(slot).is(item) ? hive.items.getStackInSlot(slot).getCount() : 0;
        }
        return count;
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
        HiveBlockEntity house = hive(h, ONE, ModBlocks.BEEHOUSE.get(), BeeBreed.MEADOW);
        work(h, house, 60);
        h.assertTrue(count(house, Items.HONEYCOMB) == 0, "no combs without flowers");
        flower(h, new BlockPos(1, 2, 3), Blocks.POPPY);
        flower(h, new BlockPos(2, 2, 3), Blocks.POPPY);
        work(h, house, HiveTier.BEEHOUSE.effort);
        h.assertTrue(count(house, Items.HONEYCOMB) == 1, "two of a kind count once");
        flower(h, new BlockPos(3, 2, 3), Blocks.DANDELION);
        work(h, house, HiveTier.BEEHOUSE.effort);
        h.assertTrue(count(house, Items.HONEYCOMB) == 3, "two kinds are twice as fast");
        h.assertTrue(h.getBlockState(ONE).getValue(HiveBlock.BUSY), "bees should fly");
        house.items.setStackInSlot(house.items.getSlots() - 1, new ItemStack(Items.HONEYCOMB));
        work(h, house, 100);
        h.assertTrue(count(house, Items.HONEYCOMB) == 4 && !h.getBlockState(ONE).getValue(HiveBlock.BUSY), "it should stop when full");
        h.succeed();
    }

    /** With the ticks that it schedules itself. In a batch of its own at noon, because these bees sleep at night, and the other tests may take until then. */
    @GameTest(template = EMPTY, timeoutTicks = 300, batch = "bees")
    public static void hiveTicksByItself(GameTestHelper h) {
        h.getLevel().setDayTime(6000);
        for (int i = 0; i < 5; i++) {
            flower(h, new BlockPos(1 + i, 2, 3), new Block[] {Blocks.DANDELION, Blocks.POPPY, Blocks.ALLIUM, Blocks.CORNFLOWER, Blocks.AZURE_BLUET}[i]);
        }
        HiveBlockEntity tower = hive(h, ONE, ModBlocks.BEE_TOWER.get(), BeeBreed.GOLDEN);
        for (int i = 0; i < 3; i++) {
            tower.items.setStackInSlot(2 + i, ModItems.ROYAL_FRAME.toStack());
        }
        h.succeedWhen(() -> h.assertTrue(count(tower, ModItems.COMBS.get(BeeBreed.GOLDEN).get()) > 0, "two combs in ten seconds, with everything"));
    }

    @GameTest(template = EMPTY)
    public static void breedsSleep(GameTestHelper h) {
        for (BeeBreed breed : BeeBreed.values()) {
            h.assertTrue(breed.isAwake(true, false), "all work on a nice day");
        }
        h.assertTrue(!BeeBreed.MEADOW.isAwake(false, false) && !BeeBreed.MEADOW.isAwake(true, true) && BeeBreed.FOREST.isAwake(true, true) && !BeeBreed.FOREST.isAwake(false, false)
                && BeeBreed.DUNE.isAwake(false, false) && !BeeBreed.DUNE.isAwake(true, true) && BeeBreed.ROYAL.isAwake(false, true), "who sleeps when");
        flower(h, new BlockPos(3, 2, 3), Blocks.DANDELION);
        HiveBlockEntity house = hive(h, ONE, ModBlocks.BEEHOUSE.get(), BeeBreed.MEADOW);
        for (int i = 0; i < 60; i++) {
            house.work(h.getLevel(), false, false);
        }
        h.assertTrue(count(house, Items.HONEYCOMB) == 0, "nothing at night");
        h.succeed();
    }

    /** The tests are in a mild climate. */
    @GameTest(template = EMPTY)
    public static void climateSlowsThemDown(GameTestHelper h) {
        h.assertTrue(BeeBreed.DUNE.speedIn(BeeClimate.HOT, false) == 100 && BeeBreed.DUNE.speedIn(BeeClimate.MILD, false) == 50 && BeeBreed.DUNE.speedIn(BeeClimate.COLD, false) == 0
                && BeeBreed.DUNE.speedIn(BeeClimate.MILD, true) == 100 && BeeBreed.DUNE.speedIn(BeeClimate.COLD, true) == 50 && BeeBreed.DUSK.speedIn(BeeClimate.COLD, false) == 100, "one step is half");
        h.assertTrue(BeeBreed.MEADOW.speedIn(BeeClimate.HOT, false) == 100 && BeeBreed.FOREST.speedIn(BeeClimate.COLD, false) == 100, "wild bees like it at home");
        flower(h, new BlockPos(3, 2, 3), Blocks.DANDELION);
        Item comb = ModItems.COMBS.get(BeeBreed.DUNE).get();
        HiveBlockEntity plain = hive(h, ONE, ModBlocks.APIARY.get(), BeeBreed.DUNE), warm = hive(h, TWO, ModBlocks.APIARY.get(), BeeBreed.DUNE);
        warm.items.setStackInSlot(1, ModItems.INSULATED_FRAME.toStack());
        work(h, plain, 2 * HiveTier.APIARY.effort);
        work(h, warm, 2 * HiveTier.APIARY.effort);
        h.assertTrue(count(plain, comb) == 1 && count(warm, comb) == 2, "an insulated frame makes up for it");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void framesHelpAndWearOut(GameTestHelper h) {
        flower(h, new BlockPos(3, 2, 3), Blocks.DANDELION);
        HiveBlockEntity apiary = hive(h, ONE, ModBlocks.APIARY.get(), BeeBreed.MEADOW);
        ItemStack frame = ModItems.WOODEN_FRAME.toStack();
        frame.setDamageValue(frame.getMaxDamage() - 2);
        apiary.items.setStackInSlot(1, frame);
        work(h, apiary, HiveTier.APIARY.effort * 2 / 3);
        h.assertTrue(count(apiary, Items.HONEYCOMB) == 1 && apiary.items.getStackInSlot(1).getDamageValue() == frame.getMaxDamage() - 1, "half as fast again, and it wears");
        work(h, apiary, HiveTier.APIARY.effort * 2 / 3);
        h.assertTrue(count(apiary, Items.HONEYCOMB) == 2 && apiary.items.getStackInSlot(1).isEmpty(), "then it breaks");
        work(h, apiary, HiveTier.APIARY.effort);
        h.assertTrue(count(apiary, Items.HONEYCOMB) == 3, "and the bees go on without it");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void twoBreedsMakeAThird(GameTestHelper h) {
        flower(h, new BlockPos(3, 2, 3), Blocks.DANDELION);
        HiveBlockEntity one = hive(h, ONE, ModBlocks.BEEHOUSE.get(), BeeBreed.MEADOW);
        hive(h, TWO, ModBlocks.BEEHOUSE.get(), BeeBreed.FOREST);
        work(h, one, 40);
        HiveBlockEntity home = hive(h, HOME, ModBlocks.APIARY.get());
        work(h, one, HiveBlockEntity.BROOD - 1);
        h.assertTrue(home.breed(0) == null, "it takes its time, from when there is a home");
        work(h, one, 1);
        h.assertTrue(home.breed(0) == BeeBreed.ORCHARD, "meadow and forest make orchard, not " + home.breed(0));
        h.assertTrue(one.breed(0) == BeeBreed.MEADOW, "the parents stay");
        h.succeed();
    }

    /** Forest and golden don't go together, and one alone has nobody. */
    @GameTest(template = EMPTY)
    public static void notEveryPairHasYoung(GameTestHelper h) {
        flower(h, new BlockPos(3, 2, 3), Blocks.DANDELION);
        HiveBlockEntity one = hive(h, ONE, ModBlocks.BEEHOUSE.get(), BeeBreed.FOREST), home = hive(h, HOME, ModBlocks.BEEHOUSE.get());
        work(h, one, 2 * HiveBlockEntity.BROOD);
        hive(h, TWO, ModBlocks.BEEHOUSE.get(), BeeBreed.GOLDEN);
        work(h, one, 2 * HiveBlockEntity.BROOD);
        h.assertTrue(home.breed(0) == null, "no young ones");
        h.assertTrue(BeeBreed.cross(BeeBreed.DUSK, BeeBreed.ORCHARD) == BeeBreed.ROYAL && BeeBreed.cross(BeeBreed.DUNE, BeeBreed.DUNE) == BeeBreed.DUNE, "others have");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void anotherPartnerStartsFromTheBeginning(GameTestHelper h) {
        flower(h, new BlockPos(3, 2, 3), Blocks.DANDELION);
        HiveBlockEntity one = hive(h, ONE, ModBlocks.BEEHOUSE.get(), BeeBreed.MEADOW), two = hive(h, TWO, ModBlocks.BEEHOUSE.get(), BeeBreed.FOREST), home = hive(h, HOME, ModBlocks.BEEHOUSE.get());
        work(h, one, HiveBlockEntity.BROOD - 1);
        two.items.setStackInSlot(0, ModItems.SWARMS.get(BeeBreed.DUNE).toStack());
        work(h, one, HiveBlockEntity.BROOD - 1);
        h.assertTrue(home.breed(0) == null, "the new pair needs its own time");
        work(h, one, 1);
        h.assertTrue(home.breed(0) == BeeBreed.GOLDEN, "then golden ones");
        h.succeed();
    }

    /** One young swarm waits inside, and the next only comes when that is gone. */
    @GameTest(template = EMPTY)
    public static void towerBreedsInside(GameTestHelper h) {
        flower(h, new BlockPos(3, 2, 3), Blocks.DANDELION);
        HiveBlockEntity tower = hive(h, ONE, ModBlocks.BEE_TOWER.get(), BeeBreed.ORCHARD, BeeBreed.DUSK);
        Item royal = ModItems.SWARMS.get(BeeBreed.ROYAL).get();
        work(h, tower, HiveBlockEntity.BROOD - 1);
        h.assertTrue(count(tower, royal) == 0, "not yet");
        work(h, tower, 2 * HiveBlockEntity.BROOD);
        h.assertTrue(count(tower, royal) == 1, "one and no more, not " + count(tower, royal));
        h.assertTrue(count(tower, ModItems.COMBS.get(BeeBreed.ORCHARD).get()) > 0 && count(tower, ModItems.COMBS.get(BeeBreed.DUSK).get()) > 0, "both make combs");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void pipesReachBothHalves(GameTestHelper h) {
        HiveBlockEntity tower = hive(h, ONE, ModBlocks.BEE_TOWER.get());
        IItemHandler upper = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(ONE.above()), Direction.NORTH);
        h.assertTrue(ItemHandlerHelper.insertItem(upper, ModItems.SWARMS.get(BeeBreed.DUSK).toStack(3), false).getCount() == 1, "two swarms fit");
        h.assertTrue(ItemHandlerHelper.insertItem(upper, ModItems.WAXED_FRAME.toStack(), false).isEmpty(), "and frames");
        h.assertTrue(ItemHandlerHelper.insertItem(upper, new ItemStack(Items.HONEYCOMB), false).getCount() == 1, "but no combs");
        h.assertTrue(upper.extractItem(0, 1, false).isEmpty() && upper.extractItem(2, 1, false).isEmpty(), "what lives there stays");
        tower.items.store(new ItemStack(Items.HONEYCOMB, 4));
        h.assertTrue(Described.of(h.getLevel(), h.absolutePos(ONE.above())) != null, "the upper half tells how it is, too");
        h.assertTrue(upper.extractItem(HiveTier.BEE_TOWER.inputs(), 64, false).getCount() == 4, "combs come out");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void comparatorAtTheUpperHalf(GameTestHelper h) {
        HiveBlockEntity tower = hive(h, ONE, ModBlocks.BEE_TOWER.get());
        BlockPos beside = ONE.above().east();
        h.setBlock(beside.below(), Blocks.STONE);
        h.setBlock(beside, Blocks.COMPARATOR.defaultBlockState().setValue(ComparatorBlock.FACING, Direction.WEST));
        h.startSequence().thenIdle(5).thenExecute(() -> {
            h.assertBlockProperty(beside, ComparatorBlock.POWERED, false);
            tower.items.store(new ItemStack(Items.HONEYCOMB, 64));
        }).thenIdle(5).thenExecute(() -> h.assertBlockProperty(beside, ComparatorBlock.POWERED, true)).thenSucceed();
    }

    /** Only a different swarm starts its comb from the beginning. */
    @GameTest(template = EMPTY)
    public static void sameSwarmGoesOn(GameTestHelper h) {
        flower(h, new BlockPos(3, 2, 3), Blocks.DANDELION);
        HiveBlockEntity house = hive(h, ONE, ModBlocks.BEEHOUSE.get(), BeeBreed.MEADOW);
        work(h, house, HiveTier.BEEHOUSE.effort - 1);
        house.items.setStackInSlot(0, ModItems.SWARMS.get(BeeBreed.MEADOW).toStack());
        work(h, house, 1);
        h.assertTrue(count(house, Items.HONEYCOMB) == 1, "the comb should be done");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void towerIsOneThing(GameTestHelper h) {
        ServerPlayer player = player(h, "tower");
        player.setGameMode(GameType.SURVIVAL);
        for (BlockPos broken : List.of(ONE, HOME.above())) {
            BlockPos lower = broken.getY() == ONE.getY() ? broken : broken.below();
            hive(h, lower, ModBlocks.BEE_TOWER.get(), BeeBreed.DUSK);
            player.gameMode.destroyBlock(h.absolutePos(broken));
            h.assertBlockPresent(Blocks.AIR, lower);
            h.assertBlockPresent(Blocks.AIR, lower.above());
            h.assertItemEntityCountIs(ModItems.BEE_TOWER.get(), lower, 1.5, 1);
            h.assertItemEntityCountIs(ModItems.SWARMS.get(BeeBreed.DUSK).get(), lower, 1.5, 1);
        }
        h.succeed();
    }

    /** One of two swarms goes in, by hand. */
    @GameTest(template = EMPTY)
    public static void swarmMovesIn(GameTestHelper h) {
        ServerPlayer player = player(h, "beekeeper");
        HiveBlockEntity house = hive(h, ONE, ModBlocks.BEEHOUSE.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.SWARMS.get(BeeBreed.DUNE).toStack(2));
        h.useBlock(ONE, player);
        h.useBlock(ONE, player);
        h.assertTrue(house.breed(0) == BeeBreed.DUNE && player.getMainHandItem().getCount() == 1, "one moves in, and only one");
        h.getLevel().destroyBlock(h.absolutePos(ONE), true);
        h.assertItemEntityPresent(ModItems.SWARMS.get(BeeBreed.DUNE).get(), ONE, 2);
        h.succeed();
    }

    private static GrandApiaryBlockEntity grand(GameTestHelper h, BeeBreed... breeds) {
        BlockPos at = new BlockPos(2, 1, 1);
        ElectricTests.build(h, at, ModBlocks.GRAND_APIARY.get());
        flower(h, new BlockPos(6, 2, 1), Blocks.DANDELION);
        GrandApiaryBlockEntity apiary = h.getBlockEntity(at);
        for (int i = 0; i < breeds.length; i++) {
            apiary.items.setStackInSlot(i, ModItems.SWARMS.get(breeds[i]).toStack());
        }
        return apiary;
    }

    /** Hot bees in a mild place: only with power, and that comes through a hatch. Then they work at night, too. */
    @GameTest(template = EMPTY)
    public static void grandApiaryMakesItsClimate(GameTestHelper h) {
        GrandApiaryBlockEntity apiary = grand(h, BeeBreed.RUSTY);
        Item comb = ModItems.COMBS.get(BeeBreed.RUSTY).get();
        work(h, apiary, HiveTier.GRAND_APIARY.effort);
        h.assertTrue(count(apiary, comb) == 0, "half as fast in a mild climate");
        work(h, apiary, HiveTier.GRAND_APIARY.effort);
        h.assertTrue(count(apiary, comb) == 1, "but not slower than that");
        h.assertTrue(apiary.press(3) && !apiary.press(7) && !apiary.press(-1), "hot, and no other buttons than there are");
        apiary.work(h.getLevel(), false, true);
        h.assertTrue(!apiary.isLit(), "nothing without power");
        BlockPos hatch = new BlockPos(1, 1, 1);
        h.setBlock(hatch, ModBlocks.ENERGY_HATCH.get());
        for (int i = 0; i < HiveTier.GRAND_APIARY.effort; i++) {
            apiary.energy.set(GrandApiaryBlockEntity.STEP_ENERGY);
            apiary.work(h.getLevel(), false, true);
        }
        h.assertTrue(count(apiary, comb) == 2 && apiary.energy.energy() == 0, "at full speed on a rainy night");
        h.assertTrue(h.<EnergyHatchBlockEntity>getBlockEntity(hatch).port().store() == apiary.energy, "through its hatch");
        h.succeed();
    }

    /** One pair after the other, and picky ones nowhere else. */
    @GameTest(template = EMPTY)
    public static void grandApiaryBreedsPickyBees(GameTestHelper h) {
        GrandApiaryBlockEntity apiary = grand(h, BeeBreed.FOREST, BeeBreed.GOLDEN, BeeBreed.DUNE);
        work(h, apiary, 2 * HiveBlockEntity.BROOD);
        h.assertTrue(count(apiary, ModItems.SWARMS.get(BeeBreed.SMOKY).get()) == 1 && count(apiary, ModItems.SWARMS.get(BeeBreed.DUSK).get()) == 1, "both that these three can have");
        apiary.items.setStackInSlot(0, ItemStack.EMPTY);
        apiary.items.setStackInSlot(1, ItemStack.EMPTY);
        apiary.items.setStackInSlot(2, ItemStack.EMPTY);
        HiveBlockEntity tower = hive(h, new BlockPos(6, 4, 6), ModBlocks.BEE_TOWER.get(), BeeBreed.FOREST, BeeBreed.GOLDEN);
        flower(h, new BlockPos(6, 5, 1), Blocks.DANDELION);
        work(h, tower, HiveBlockEntity.BROOD);
        h.assertTrue(count(tower, ModItems.SWARMS.get(BeeBreed.SMOKY).get()) == 0, "not in a tower");
        tower.items.setStackInSlot(0, ModItems.SWARMS.get(BeeBreed.SMOKY).toStack());
        h.assertTrue(new HiveReport(((HiveMenu) tower.createMenu(1, player(h, "keeper").getInventory(), player(h, "keeper"))).report.data(), tower.tier).state(0) == HiveReport.State.PICKY, "and they don't work there");
        h.succeed();
    }

    /** The whole family tree in one building: from wild bees to Void Bees, each pair in some climate that the button offers, and with an insulated frame. */
    @GameTest(template = EMPTY)
    public static void familyTreeReachesVoidBees(GameTestHelper h) {
        GrandApiaryBlockEntity apiary = grand(h);
        BlockPos hatch = new BlockPos(1, 1, 1);
        h.setBlock(hatch, ModBlocks.ENERGY_HATCH.get());
        Set<BeeBreed> bred = EnumSet.copyOf(BeeBreed.WILD);
        for (BeeBreed breed : BeeBreed.values()) {
            if (BeeBreed.WILD.contains(breed)) {
                continue;
            }
            h.assertTrue(bred.contains(breed.mother) && bred.contains(breed.father), breed + " needs bees that nobody has yet");
            Item young = ModItems.SWARMS.get(breed).get();
            for (BeeClimate climate : BeeClimate.values()) {
                if (count(apiary, young) > 0) {
                    break;
                }
                apiary.setClimate(true, climate, BeeHumidity.FRESH);
                clear(apiary);
                apiary.items.setStackInSlot(0, ModItems.SWARMS.get(breed.mother).toStack());
                apiary.items.setStackInSlot(1, ModItems.SWARMS.get(breed.father).toStack());
                apiary.items.setStackInSlot(apiary.tier.swarms, ModItems.INSULATED_FRAME.toStack());
                for (int steps = 0; steps < HiveBlockEntity.BROOD; steps++) {
                    apiary.energy.set(GrandApiaryBlockEntity.STEP_ENERGY);
                    apiary.work(h.getLevel(), true, false);
                }
            }
            h.assertTrue(count(apiary, young) == 1, breed + " never come");
            bred.add(breed);
        }
        h.assertTrue(bred.contains(BeeBreed.VOID) && bred.size() == BeeBreed.values().length, "all of them");
        h.succeed();
    }

    private static void clear(HiveBlockEntity hive) {
        for (int slot = 0; slot < hive.items.getSlots(); slot++) {
            hive.items.setStackInSlot(slot, ItemStack.EMPTY);
        }
    }

    /** Frames take turns, hatches carry items, and with a hole in the wall everybody stops. */
    @GameTest(template = EMPTY)
    public static void grandApiaryNeedsItsWalls(GameTestHelper h) {
        GrandApiaryBlockEntity apiary = grand(h, BeeBreed.MEADOW);
        BlockPos hatch = new BlockPos(3, 1, 1);
        h.setBlock(hatch, ModBlocks.ITEM_HATCH.get());
        IItemHandler outside = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(hatch), Direction.NORTH);
        for (int i = 0; i < 2; i++) {
            h.assertTrue(ItemHandlerHelper.insertItemStacked(outside, ModItems.WAXED_FRAME.toStack(), false).isEmpty(), "frames go in through a hatch");
        }
        work(h, apiary, HiveTier.GRAND_APIARY.effort);
        int slot = HiveTier.GRAND_APIARY.swarms;
        h.assertTrue(count(apiary, Items.HONEYCOMB) == 2 && apiary.items.getStackInSlot(slot).getDamageValue() == 1 && apiary.items.getStackInSlot(slot + 1).getDamageValue() == 1, "each frame wore once for two combs");
        h.setBlock(new BlockPos(2, 5, 3), Blocks.AIR);
        work(h, apiary, HiveTier.GRAND_APIARY.effort);
        h.assertTrue(count(apiary, Items.HONEYCOMB) == 2, "nobody works in a ruin");
        CompoundTag saved = apiary.saveWithoutMetadata(h.getLevel().registryAccess());
        apiary.press(0);
        apiary.loadWithComponents(saved, h.getLevel().registryAccess());
        h.assertTrue(apiary.climateControl(HiveReport.SETTING) == 0 && count(apiary, Items.HONEYCOMB) == 2, "it remembers");
        h.succeed();
    }

    /** The air they like makes them half again as fast, but only with power. */
    @GameTest(template = EMPTY)
    public static void rightAirMakesThemFaster(GameTestHelper h) {
        GrandApiaryBlockEntity apiary = grand(h, BeeBreed.ORCHARD);
        Item comb = ModItems.COMBS.get(BeeBreed.ORCHARD).get();
        int steps = HiveTier.GRAND_APIARY.effort;
        apiary.setClimate(true, BeeClimate.MILD, BeeHumidity.DAMP);
        for (int i = 0; i < 2 * steps; i++) {
            apiary.energy.set(GrandApiaryBlockEntity.STEP_ENERGY);
            apiary.work(h.getLevel(), true, false);
        }
        h.assertTrue(count(apiary, comb) == 4, "the wrong air does no harm: " + count(apiary, comb));
        h.assertTrue(apiary.press(5) && apiary.climateControl(HiveReport.HUMIDITY) == BeeHumidity.FRESH.ordinal(), "the second place of the second slider");
        for (int i = 0; i < 2 * steps; i++) {
            apiary.energy.set(GrandApiaryBlockEntity.STEP_ENERGY);
            apiary.work(h.getLevel(), true, false);
        }
        h.assertTrue(count(apiary, comb) == 10, "three times two instead of two: " + count(apiary, comb));
        apiary.energy.set(0);
        work(h, apiary, 2 * steps);
        h.assertTrue(count(apiary, comb) == 14, "nothing without power: " + count(apiary, comb));
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void screenSortsItems(GameTestHelper h) {
        ServerPlayer player = player(h, "reader");
        flower(h, new BlockPos(3, 2, 3), Blocks.DANDELION);
        HiveBlockEntity tower = hive(h, ONE, ModBlocks.BEE_TOWER.get(), BeeBreed.MEADOW);
        tower.items.store(new ItemStack(Items.HONEYCOMB, 5));
        player.getInventory().setItem(9, ModItems.ROYAL_FRAME.toStack());
        player.getInventory().setItem(10, new ItemStack(Items.DIRT));
        HiveMenu menu = (HiveMenu) tower.createMenu(1, player.getInventory(), player);
        int own = HiveTier.BEE_TOWER.inputs() + HiveTier.BEE_TOWER.outputs;
        menu.quickMoveStack(player, own);
        menu.quickMoveStack(player, own + 1);
        menu.quickMoveStack(player, HiveTier.BEE_TOWER.inputs());
        h.assertTrue(tower.items.getStackInSlot(2).is(ModItems.ROYAL_FRAME) && count(tower, Items.DIRT) == 0, "frames go to the frames, dirt nowhere");
        h.assertTrue(player.getInventory().countItem(Items.HONEYCOMB) == 5 && count(tower, Items.HONEYCOMB) == 0, "combs go to the player");
        h.assertTrue(menu.report.state(0) != HiveReport.State.NONE && menu.report.state(1) == HiveReport.State.NONE && !menu.report.work().getString().isEmpty(), "it knows who is there");
        tower.items.setStackInSlot(HiveTier.BEE_TOWER.inputs(), new ItemStack(Items.HONEYCOMB, 64));
        for (int i = 0; i < 36; i++) {
            player.getInventory().setItem(i, new ItemStack(Items.HONEYCOMB, i == 0 ? 60 : 64));
        }
        h.getLevel().getChunkAt(h.absolutePos(ONE)).setUnsaved(false);
        menu.quickMoveStack(player, HiveTier.BEE_TOWER.inputs());
        h.assertTrue(count(tower, Items.HONEYCOMB) == 60 && h.getLevel().getChunkAt(h.absolutePos(ONE)).isUnsaved(), "four fit, and that is saved");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void hiveSurvivesAReload(GameTestHelper h) {
        flower(h, new BlockPos(3, 2, 3), Blocks.DANDELION);
        flower(h, new BlockPos(4, 2, 3), Blocks.POPPY);
        HiveBlockEntity one = hive(h, ONE, ModBlocks.BEEHOUSE.get(), BeeBreed.MEADOW), home = hive(h, HOME, ModBlocks.BEEHOUSE.get());
        hive(h, TWO, ModBlocks.BEEHOUSE.get(), BeeBreed.FOREST);
        work(h, one, HiveBlockEntity.BROOD - 1);
        var registries = h.getLevel().registryAccess();
        CompoundTag saved = one.saveWithFullMetadata(registries);
        one.items.setStackInSlot(0, ItemStack.EMPTY);
        h.setBlock(ONE, Blocks.AIR);
        HiveBlockEntity again = hive(h, ONE, ModBlocks.BEEHOUSE.get());
        again.loadWithComponents(saved, registries);
        again.onLoad();
        h.assertTrue(again.breed(0) == BeeBreed.MEADOW && h.getLevel().getBlockTicks().hasScheduledTick(h.absolutePos(ONE), ModBlocks.BEEHOUSE.get()), "the bees are still there and go on");
        work(h, again, 1);
        h.assertTrue(home.breed(0) == BeeBreed.ORCHARD && count(again, Items.HONEYCOMB) == 1, "so are the brood and the comb");
        h.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void hopperTakesCombs(GameTestHelper h) {
        h.setBlock(ONE, Blocks.HOPPER);
        hive(h, ONE.above(), ModBlocks.BEEHOUSE.get(), BeeBreed.MEADOW).items.store(new ItemStack(Items.HONEYCOMB));
        h.succeedWhen(() -> h.assertContainerContains(ONE, Items.HONEYCOMB));
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void centrifugeSeparatesCombs(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at, ModBlocks.CENTRIFUGE.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.NORTH));
        h.setBlock(at.north(), Blocks.CHEST);
        TestPower.turn(h, at);
        CentrifugeBlockEntity centrifuge = h.getBlockEntity(at);
        h.assertTrue(!centrifuge.accepts(new ItemStack(Items.DIRT)), "combs only");
        centrifuge.insert(ModItems.COMBS.get(BeeBreed.GOLDEN).toStack());
        ChestBlockEntity chest = h.getBlockEntity(at.north());
        h.succeedWhen(() -> h.assertTrue(centrifuge.countItem(ModItems.BEESWAX.get()) == 2 && centrifuge.countItem(ModItems.HONEY.get()) == 2 && chest.isEmpty(), "wax and honey, and it keeps them"));
    }

    /** Every breed's combs have wax and honey. Half of the sticky ones have glue, which must find room, too. */
    @GameTest(template = EMPTY)
    public static void combsHaveExtras(GameTestHelper h) {
        for (BeeBreed breed : BeeBreed.values()) {
            var recipe = h.getLevel().getRecipeManager().getRecipeFor(ModRecipes.CENTRIFUGING.get(), new SingleRecipeInput(breed.combs()), h.getLevel()).orElseThrow().value();
            h.assertTrue(recipe.getResultItem(h.getLevel().registryAccess()).is(ModItems.BEESWAX) && recipe.extras().getFirst().stack().is(ModItems.HONEY)
                    && recipe.extras().size() == (breed == BeeBreed.MEADOW || breed == BeeBreed.GOLDEN ? 1 : 2), "what is in combs of " + breed);
        }
        h.setBlock(ONE, ModBlocks.CENTRIFUGE.get());
        CentrifugeBlockEntity centrifuge = h.getBlockEntity(ONE);
        centrifuge.insert(ModItems.COMBS.get(BeeBreed.FOREST).toStack());
        h.assertTrue(centrifuge.problem() == null, "empty");
        centrifuge.setItem(3, ModItems.POLLEN.toStack());
        h.assertTrue(centrifuge.problem() != null, "no room for glue where pollen lies");
        h.assertTrue(centrifuge.canTakeItemThroughFace(3, ModItems.POLLEN.toStack(), Direction.DOWN) && !centrifuge.canTakeItemThroughFace(0, ItemStack.EMPTY, Direction.DOWN), "hoppers take all but the combs");
        h.succeed();
    }

    /** Clients only learn what is in the frames. */
    @GameTest(template = EMPTY)
    public static void framesShowTheCombs(GameTestHelper h) {
        h.setBlock(ONE, ModBlocks.CENTRIFUGE.get());
        CentrifugeBlockEntity centrifuge = h.getBlockEntity(ONE);
        centrifuge.insert(ModItems.COMBS.get(BeeBreed.ROYAL).toStack(2));
        h.assertTrue(centrifuge.shown().getCount() == 2, "one comb in each frame");
        centrifuge.insert(ModItems.COMBS.get(BeeBreed.ROYAL).toStack(20));
        h.assertTrue(centrifuge.shown().getCount() == CentrifugeBlockEntity.FRAMES, "and no more than there are frames");
        var registries = h.getLevel().registryAccess();
        CentrifugeBlockEntity client = new CentrifugeBlockEntity(centrifuge.getBlockPos(), centrifuge.getBlockState());
        client.loadWithComponents(centrifuge.getUpdateTag(registries), registries);
        h.assertTrue(ItemStack.matches(client.shown(), centrifuge.shown()) && client.isEmpty(), "the client sees the same");
        centrifuge.removeItem(0, 64);
        h.assertTrue(centrifuge.shown().isEmpty(), "empty again");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void pollenFeedsNinePlants(GameTestHelper h) {
        ServerPlayer player = player(h, "farmer");
        for (BlockPos pos : BlockPos.betweenClosed(1, 2, 1, 3, 2, 3)) {
            h.setBlock(pos.below(), Blocks.FARMLAND);
            h.setBlock(pos, Blocks.WHEAT);
        }
        ItemStack pollen = ModItems.POLLEN.toStack(2);
        player.setItemInHand(InteractionHand.MAIN_HAND, pollen);
        pollen.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(h.absoluteVec(new Vec3(2.5, 2.5, 2.5)), Direction.UP, h.absolutePos(new BlockPos(2, 2, 2)), false)));
        for (BlockPos pos : BlockPos.betweenClosed(1, 2, 1, 3, 2, 3)) {
            h.assertTrue(h.getBlockState(pos).getValue(CropBlock.AGE) > 0, "all nine should grow");
        }
        h.assertTrue(pollen.getCount() == 1, "for one pollen");
        h.succeed();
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

    @GameTest(template = EMPTY, skyAccess = true)
    public static void duneBeesLiveOnSand(GameTestHelper h) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, Blocks.SAND));
        var feature = h.getLevel().registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getOrThrow(ResourceKey.create(Registries.CONFIGURED_FEATURE, RTTC.id("wild_nest_dune")));
        h.assertTrue(feature.place(h.getLevel(), h.getLevel().getChunkSource().getGenerator(), RandomSource.create(1), h.absolutePos(new BlockPos(3, 2, 3))), "there is sand");
        long mounds = BlockPos.betweenClosedStream(0, 2, 0, 7, 2, 7).filter(pos -> h.getBlockState(pos).is(ModBlocks.WILD_NEST.get())).count();
        h.assertTrue(mounds == 1, "one mound on it, not " + mounds);
        h.succeed();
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
        h.assertItemEntityPresent(ModItems.COMBS.get(BeeBreed.DUNE).get(), HOME, 1.5);
        h.assertItemEntityNotPresent(ModItems.SWARMS.get(BeeBreed.DUNE).get(), HOME, 1.5);
        h.succeed();
    }
}
