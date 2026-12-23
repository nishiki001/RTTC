package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.kinetic.TestPower;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The block breaker and the block placer. */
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
}
