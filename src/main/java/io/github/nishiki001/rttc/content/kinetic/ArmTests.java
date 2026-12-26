package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.kinetic.TestPower;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The block breaker, the block placer and the mechanical hand. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ArmTests {
    private static final String EMPTY = "empty";
    private static final BlockPos POS = new BlockPos(3, 2, 2);

    private ArmTests() {}

    private static BlockBreakerBlockEntity breaker(GameTestHelper h) {
        h.setBlock(POS, ModBlocks.BLOCK_BREAKER.get().defaultBlockState().setValue(ArmBlock.FACING, Direction.EAST));
        h.setBlock(POS.west(), Blocks.CHEST);
        TestPower.turn(h, POS);
        return h.getBlockEntity(POS);
    }

    private static BlockPlacerBlockEntity placer(GameTestHelper h, ItemStack stack) {
        h.setBlock(POS, ModBlocks.BLOCK_PLACER.get().defaultBlockState().setValue(ArmBlock.FACING, Direction.EAST));
        TestPower.turn(h, POS);
        BlockPlacerBlockEntity placer = h.getBlockEntity(POS);
        placer.items.insertItem(0, stack, false);
        return placer;
    }

    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void breakerFillsChest(GameTestHelper h) {
        breaker(h);
        h.setBlock(POS.east(), Blocks.STONE);
        h.runAfterDelay(30, () -> {
            h.assertBlockPresent(Blocks.AIR, POS.east());
            ChestBlockEntity chest = h.getBlockEntity(POS.west());
            h.assertTrue(chest.countItem(Items.COBBLESTONE) == 1, "should be in the chest");
            h.succeed();
        });
    }

    /** What has something inside, what an iron pickaxe can't mine, and everything while there is a signal. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void breakerLeavesAlone(GameTestHelper h) {
        BlockBreakerBlockEntity breaker = breaker(h);
        h.setBlock(POS.east(), Blocks.OBSIDIAN);
        h.runAfterDelay(80, () -> {
            h.assertBlockPresent(Blocks.OBSIDIAN, POS.east());
            h.assertTrue(breaker.demand() == 0 && breaker.problem() != null, "should say so, and need no power");
            h.setBlock(POS.east(), Blocks.FURNACE);
        });
        h.runAfterDelay(140, () -> {
            h.assertBlockPresent(Blocks.FURNACE, POS.east());
            h.setBlock(POS.above(), Blocks.REDSTONE_BLOCK);
        });
        h.runAfterDelay(150, () -> h.setBlock(POS.east(), Blocks.DIRT));
        h.runAfterDelay(200, () -> {
            h.assertBlockPresent(Blocks.DIRT, POS.east());
            h.setBlock(POS.above(), Blocks.AIR);
        });
        h.runAfterDelay(230, () -> {
            h.assertBlockPresent(Blocks.AIR, POS.east());
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void placerPutsBlocks(GameTestHelper h) {
        BlockPlacerBlockEntity placer = placer(h, new ItemStack(Items.COBBLESTONE, 3));
        h.assertTrue(placer.items.insertItem(0, new ItemStack(Items.STICK), true).getCount() == 1, "only blocks");
        h.runAfterDelay(30, () -> {
            h.assertBlockPresent(Blocks.COBBLESTONE, POS.east());
            h.assertTrue(placer.items.getStackInSlot(0).getCount() == 2 && placer.demand() == 0, "one is enough");
            h.setBlock(POS.east(), Blocks.WATER);
        });
        h.runAfterDelay(60, () -> {
            h.assertBlockPresent(Blocks.COBBLESTONE, POS.east());
            h.assertTrue(placer.items.getStackInSlot(0).getCount() == 1, "used one more");
            h.succeed();
        });
    }

    /** Sugar cane can't grow there, so it must not get lost. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void placerKeepsWhatDoesNotFit(GameTestHelper h) {
        BlockPlacerBlockEntity placer = placer(h, new ItemStack(Items.SUGAR_CANE, 2));
        h.runAfterDelay(50, () -> {
            h.assertBlockPresent(Blocks.AIR, POS.east());
            h.assertTrue(placer.items.getStackInSlot(0).getCount() == 2, "should still have both");
            h.succeed();
        });
    }

    private static MechanicalHandBlockEntity hand(GameTestHelper h, Direction facing, ItemStack stack) {
        h.setBlock(POS, ModBlocks.MECHANICAL_HAND.get().defaultBlockState().setValue(ArmBlock.FACING, facing));
        TestPower.turn(h, POS);
        MechanicalHandBlockEntity hand = h.getBlockEntity(POS);
        hand.items.insertItem(0, stack, false);
        return hand;
    }

    private static boolean holds(MechanicalHandBlockEntity hand, Item item, int count) {
        ItemStack stack = hand.items.getStackInSlot(0);
        return count == 0 ? stack.isEmpty() : stack.is(item) && stack.getCount() == count;
    }

    /** One bucket after the other, also the last one, which turns into milk in the hand itself. */
    @GameTest(template = EMPTY, timeoutTicks = 120)
    public static void handMilks(GameTestHelper h) {
        MechanicalHandBlockEntity hand = hand(h, Direction.EAST, new ItemStack(Items.BUCKET, 2));
        h.setBlock(POS.west(), Blocks.CHEST);
        h.setBlock(POS.east().below(), Blocks.STONE);
        h.spawnWithNoFreeWill(EntityType.COW, POS.east());
        h.runAfterDelay(80, () -> {
            ChestBlockEntity chest = h.getBlockEntity(POS.west());
            h.assertTrue(chest.countItem(Items.MILK_BUCKET) == 2 && chest.countItem(Items.BUCKET) == 0, "two buckets of milk");
            h.assertTrue(holds(hand, Items.BUCKET, 0) && hand.demand() == 0 && hand.problem() != null, "should say that it is empty");
            h.succeed();
        });
    }

    /** With a wall behind it, it waits with its milk instead of losing it. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void handWaitsWhileItIsFull(GameTestHelper h) {
        MechanicalHandBlockEntity hand = hand(h, Direction.EAST, new ItemStack(Items.BUCKET, 3));
        h.setBlock(POS.west(), Blocks.STONE);
        h.setBlock(POS.east().below(), Blocks.STONE);
        h.spawnWithNoFreeWill(EntityType.COW, POS.east());
        h.runAfterDelay(80, () -> {
            h.assertTrue(holds(hand, Items.BUCKET, 2) && hand.demand() == 0, "one only");
            h.setBlock(POS.west(), Blocks.CHEST);
        });
        h.runAfterDelay(180, () -> {
            h.assertTrue(h.<ChestBlockEntity>getBlockEntity(POS.west()).countItem(Items.MILK_BUCKET) == 3, "all three");
            h.succeed();
        });
    }

    /** Bone meal is used up, whatever mode the world starts players in, and it stops when there is nothing left to do. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void handSpreadsBoneMeal(GameTestHelper h) {
        MechanicalHandBlockEntity hand = hand(h, Direction.EAST, new ItemStack(Items.BONE_MEAL, 20));
        h.setBlock(POS.east().below(), Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7));
        h.setBlock(POS.east(), Blocks.WHEAT);
        h.runAfterDelay(200, () -> {
            h.assertBlockProperty(POS.east(), CropBlock.AGE, 7);
            int left = hand.items.getStackInSlot(0).getCount();
            h.assertTrue(left < 20 && left >= 13, "used " + (20 - left));
            h.runAfterDelay(60, () -> {
                h.assertTrue(holds(hand, Items.BONE_MEAL, left), "nothing for ripe wheat");
                h.succeed();
            });
        });
    }

    /** Over the gap below it: tills the dirt, and the hoe wears. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void handTillsBelow(GameTestHelper h) {
        till(h, Blocks.DIRT, Blocks.FARMLAND);
    }

    /** With the first use. The second one tills that dirt. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void handMakesDirtOfCoarseDirt(GameTestHelper h) {
        till(h, Blocks.COARSE_DIRT, Blocks.DIRT);
    }

    private static void till(GameTestHelper h, Block from, Block to) {
        MechanicalHandBlockEntity hand = hand(h, Direction.DOWN, new ItemStack(Items.IRON_HOE));
        h.setBlock(POS.below(2), from);
        h.succeedWhen(() -> {
            h.assertBlockPresent(to, POS.below(2));
            h.assertTrue(holds(hand, Items.IRON_HOE, 1) && hand.items.getStackInSlot(0).getDamageValue() == 1, "worn by one");
        });
    }

    /** One after the other: feeds a cow, dyes a sheep, and gives a machine what it takes. */
    @GameTest(template = EMPTY, timeoutTicks = 260)
    public static void handFeedsDyesAndFills(GameTestHelper h) {
        MechanicalHandBlockEntity hand = hand(h, Direction.EAST, new ItemStack(Items.WHEAT, 5));
        h.setBlock(POS.east().below(), Blocks.STONE);
        Cow cow = h.spawnWithNoFreeWill(EntityType.COW, POS.east());
        h.runAfterDelay(80, () -> {
            h.assertTrue(cow.isInLove() && holds(hand, Items.WHEAT, 4), "fed once");
            cow.discard();
            Sheep sheep = h.spawnWithNoFreeWill(EntityType.SHEEP, POS.east());
            sheep.setColor(DyeColor.WHITE);
            hand.items.setStackInSlot(0, new ItemStack(Items.BLUE_DYE, 5));
            h.runAfterDelay(80, () -> {
                h.assertTrue(sheep.getColor() == DyeColor.BLUE && holds(hand, Items.BLUE_DYE, 4), "dyed once");
                sheep.discard();
                h.setBlock(POS.east(), ModBlocks.BLOCK_PLACER.get().defaultBlockState().setValue(ArmBlock.FACING, Direction.EAST));
                hand.items.setStackInSlot(0, new ItemStack(Items.COBBLESTONE, 7));
            });
        });
        h.runAfterDelay(240, () -> {
            h.assertTrue(h.<BlockPlacerBlockEntity>getBlockEntity(POS.east()).items.getStackInSlot(0).getCount() == 7 && holds(hand, Items.COBBLESTONE, 0), "all in the placer");
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void handFillsBucket(GameTestHelper h) {
        MechanicalHandBlockEntity hand = hand(h, Direction.EAST, new ItemStack(Items.BUCKET));
        h.setBlock(POS.west(), Blocks.CHEST);
        for (BlockPos side : new BlockPos[] {POS.east().below(), POS.east(2), POS.east().north(), POS.east().south()}) {
            h.setBlock(side, Blocks.STONE);
        }
        h.setBlock(POS.east(), Blocks.LAVA);
        h.runAfterDelay(40, () -> {
            h.assertTrue(h.<ChestBlockEntity>getBlockEntity(POS.west()).countItem(Items.LAVA_BUCKET) == 1 && holds(hand, Items.BUCKET, 0), "a bucket of lava");
            h.assertBlockPresent(Blocks.AIR, POS.east());
            h.succeed();
        });
    }

    /** Nothing that waits for a player afterwards: levers, trading, leads, eating. And nothing with a signal. */
    @GameTest(template = EMPTY, timeoutTicks = 260)
    public static void handLeavesAlone(GameTestHelper h) {
        MechanicalHandBlockEntity hand = hand(h, Direction.EAST, new ItemStack(Items.BREAD, 4));
        h.assertTrue(hand.items.insertItem(0, new ItemStack(Items.LEAD), true).getCount() == 1 && !hand.items.isItemValid(0, new ItemStack(Items.LEAD)), "no leads");
        h.setBlock(POS.east(2), Blocks.STONE);
        h.setBlock(POS.east(), Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACING, Direction.WEST));
        h.runAfterDelay(70, () -> {
            h.assertBlockProperty(POS.east(), LeverBlock.POWERED, false);
            h.setBlock(POS.east(), Blocks.AIR);
            h.setBlock(POS.east().below(), Blocks.STONE);
            Villager villager = h.spawnWithNoFreeWill(EntityType.VILLAGER, POS.east());
            villager.setVillagerData(villager.getVillagerData().setProfession(VillagerProfession.FARMER));
            h.runAfterDelay(80, () -> {
                h.assertTrue(!villager.isTrading() && holds(hand, Items.BREAD, 4), "nobody trades, and nothing is eaten");
                villager.discard();
                h.setBlock(POS.above(), Blocks.REDSTONE_BLOCK);
                hand.items.setStackInSlot(0, new ItemStack(Items.IRON_AXE));
                h.runAfterDelay(6, () -> h.setBlock(POS.east(), Blocks.OAK_LOG));
            });
            h.runAfterDelay(130, () -> {
                h.assertBlockPresent(Blocks.OAK_LOG, POS.east());
                h.setBlock(POS.above(), Blocks.AIR);
            });
            h.runAfterDelay(180, () -> {
                h.assertBlockPresent(Blocks.STRIPPED_OAK_LOG, POS.east());
                h.succeed();
            });
        });
    }
}
