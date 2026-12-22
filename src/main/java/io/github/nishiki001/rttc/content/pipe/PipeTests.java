package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class PipeTests {
    private static final String EMPTY = "empty";
    /** Source, extractor, three pipes and a goal in a row. */
    private static final BlockPos SOURCE = new BlockPos(1, 2, 2), EXTRACTOR = SOURCE.east(), PIPE = EXTRACTOR.east(), GOAL = PIPE.east(3);

    private PipeTests() {}

    /** The neighbours first, or the pipes would only connect later. */
    private static void line(GameTestHelper h, Block goal) {
        h.setBlock(SOURCE, Blocks.BARREL);
        h.setBlock(EXTRACTOR, ModBlocks.EXTRACTOR_PIPE.get());
        for (int i = 0; i < 3; i++) {
            h.setBlock(PIPE.east(i), ModBlocks.ITEM_PIPE.get());
        }
        h.setBlock(GOAL, goal);
        for (BlockPos pos = SOURCE; pos.getX() <= GOAL.getX(); pos = pos.east()) { // what a player's placing does by itself
            BlockPos at = h.absolutePos(pos);
            h.getLevel().setBlockAndUpdate(at, Block.updateFromNeighbourShapes(h.getLevel().getBlockState(at), h.getLevel(), at));
        }
    }

    private static Container container(GameTestHelper h, BlockPos pos) {
        return h.getBlockEntity(pos);
    }

    private static int inPipes(GameTestHelper h) {
        return Stream.of(EXTRACTOR, PIPE, PIPE.east(), PIPE.east(2)).filter(p -> h.getBlockState(p).getBlock() instanceof ItemPipeBlock)
                .flatMap(p -> h.<ItemPipeBlockEntity>getBlockEntity(p).items().stream()).mapToInt(i -> i.stack().getCount()).sum();
    }

    private static int everywhere(GameTestHelper h) {
        return container(h, SOURCE).countItem(Items.COBBLESTONE) + inPipes(h) + container(h, GOAL).countItem(Items.COBBLESTONE);
    }

    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void pipesCarryEverything(GameTestHelper h) {
        line(h, Blocks.BARREL);
        container(h, SOURCE).setItem(5, new ItemStack(Items.COBBLESTONE, 20));
        h.onEachTick(() -> h.assertTrue(everywhere(h) == 20, "items were lost or doubled: " + everywhere(h)));
        h.succeedWhen(() -> h.assertTrue(container(h, GOAL).countItem(Items.COBBLESTONE) == 20, "should arrive"));
    }

    /** Room for 3 of them: the rest waits in the pipes, and drops when they are broken. */
    @GameTest(template = EMPTY, timeoutTicks = 500)
    public static void itemsWaitWhenThereIsNoRoom(GameTestHelper h) {
        line(h, Blocks.BARREL);
        for (int slot = 0; slot < 27; slot++) {
            container(h, GOAL).setItem(slot, new ItemStack(Items.COBBLESTONE, slot == 13 ? 61 : 64));
        }
        int full = 27 * 64;
        container(h, SOURCE).setItem(0, new ItemStack(Items.COBBLESTONE, 40));
        h.onEachTick(() -> {
            if (h.getBlockState(PIPE).getBlock() instanceof ItemPipeBlock) {
                h.assertTrue(everywhere(h) == full + 37, "items were lost or doubled: " + everywhere(h));
            }
        });
        h.runAfterDelay(300, () -> {
            h.assertTrue(container(h, GOAL).countItem(Items.COBBLESTONE) == full, "should fill the last bit");
            int left = inPipes(h);
            h.assertTrue(left > 0, "the rest should still be in the pipes");
            for (int i = -1; i < 3; i++) {
                h.destroyBlock(PIPE.east(i));
            }
            int dropped = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(PIPE)).inflate(4), e -> e.getItem().is(Items.COBBLESTONE)).stream()
                    .mapToInt(e -> e.getItem().getCount()).sum();
            h.assertTrue(dropped == left, "broken pipes should drop what is in them, " + left + ", got " + dropped);
            h.succeed();
        });
    }

    /** A saw takes only what it can use; cobblestone goes past it, and a hopper feeds the pipe. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void hopperFeedsPipesPastASaw(GameTestHelper h) {
        line(h, Blocks.BARREL);
        h.setBlock(SOURCE, Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.EAST));
        h.setBlock(PIPE.below(), ModBlocks.SAW.get());
        container(h, SOURCE).setItem(0, new ItemStack(Items.COBBLESTONE, 3));
        container(h, SOURCE).setItem(1, new ItemStack(Items.OAK_LOG, 2));
        h.succeedWhen(() -> {
            h.assertTrue(container(h, GOAL).countItem(Items.COBBLESTONE) == 3, "cobblestone should pass");
            h.assertTrue(h.getBlockState(PIPE).getValue(ItemPipeBlock.DOWN), "should connect to the saw");
            h.assertTrue(container(h, PIPE.below()).countItem(Items.OAK_LOG) == 2, "the saw should get the logs");
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void redstoneStopsTheExtractor(GameTestHelper h) {
        line(h, Blocks.BARREL);
        h.setBlock(EXTRACTOR.above(), Blocks.REDSTONE_BLOCK);
        container(h, SOURCE).setItem(0, new ItemStack(Items.COBBLESTONE, 8));
        h.runAfterDelay(60, () -> {
            h.assertTrue(container(h, SOURCE).countItem(Items.COBBLESTONE) == 8, "should wait");
            h.setBlock(EXTRACTOR.above(), Blocks.AIR);
        });
        h.runAfterDelay(62, () -> h.succeedWhen(() -> h.assertTrue(container(h, GOAL).countItem(Items.COBBLESTONE) == 8, "should go on")));
    }

    /** Without a goal they turn round at the dead end, and nothing piles up without end. */
    @GameTest(template = EMPTY, timeoutTicks = 500)
    public static void deadEndsFillUpAndStop(GameTestHelper h) {
        line(h, Blocks.AIR);
        for (int slot = 0; slot < 27; slot++) {
            container(h, SOURCE).setItem(slot, new ItemStack(Items.COBBLESTONE, 64));
        }
        h.runAfterDelay(400, () -> {
            h.assertTrue(container(h, SOURCE).countItem(Items.COBBLESTONE) + inPipes(h) == 27 * 64, "items were lost or doubled");
            h.assertTrue(inPipes(h) <= 4 * ItemPipeBlockEntity.CAPACITY * ItemPipeBlockEntity.PULLED, "too many in the pipes: " + inPipes(h));
            ItemPipeBlockEntity pipe = h.getBlockEntity(PIPE), loaded = new ItemPipeBlockEntity(pipe.getBlockPos(), pipe.getBlockState());
            loaded.loadWithComponents(pipe.saveWithoutMetadata(h.getLevel().registryAccess()), h.getLevel().registryAccess());
            h.assertTrue(loaded.items().size() == pipe.items().size(), "should be saved");
            h.succeed();
        });
    }

    /** What a chest had no room for goes in later, even if there is only one pipe and nowhere else to go. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void refusedItemsTryAgain(GameTestHelper h) {
        h.setBlock(GOAL, Blocks.BARREL);
        h.setBlock(GOAL.west(), ModBlocks.ITEM_PIPE.get().defaultBlockState().setValue(ItemPipeBlock.EAST, true));
        for (int slot = 0; slot < 27; slot++) {
            container(h, GOAL).setItem(slot, new ItemStack(Items.COBBLESTONE, slot == 0 ? 61 : 64));
        }
        ItemPipeBlockEntity pipe = h.getBlockEntity(GOAL.west());
        ItemStack rest = pipe.entrance(Direction.WEST).insertItem(0, new ItemStack(Items.COBBLESTONE, 100), false);
        h.assertTrue(rest.getCount() == 36 && pipe.items().size() == 1, "should take one stack at a time");
        h.runAfterDelay(60, () -> {
            h.assertTrue(pipe.items().size() == 1 && pipe.items().getFirst().stack().getCount() == 61, "the rest should wait");
            container(h, GOAL).setItem(3, ItemStack.EMPTY);
        });
        h.runAfterDelay(61, () -> h.succeedWhen(() -> h.assertTrue(pipe.items().isEmpty() && container(h, GOAL).getItem(3).getCount() == 61, "should go in now")));
    }

    /** Both halves of a double chest can be filled through one of them. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void pipesFillDoubleChests(GameTestHelper h) {
        BlockState chest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST);
        h.setBlock(GOAL, chest.setValue(ChestBlock.TYPE, ChestType.LEFT));
        h.setBlock(GOAL.relative(ChestBlock.getConnectedDirection(h.getBlockState(GOAL))), chest.setValue(ChestBlock.TYPE, ChestType.RIGHT));
        h.setBlock(GOAL.west(), ModBlocks.ITEM_PIPE.get().defaultBlockState().setValue(ItemPipeBlock.EAST, true));
        BlockPos other = GOAL.relative(ChestBlock.getConnectedDirection(h.getBlockState(GOAL)));
        for (int slot = 0; slot < 27; slot++) {
            container(h, GOAL).setItem(slot, new ItemStack(Items.DIRT, 64));
        }
        ItemPipeBlockEntity pipe = h.getBlockEntity(GOAL.west());
        pipe.entrance(Direction.WEST).insertItem(0, new ItemStack(Items.COBBLESTONE, 5), false);
        h.succeedWhen(() -> h.assertTrue(container(h, other).countItem(Items.COBBLESTONE) == 5, "should go into the other half"));
    }
}
