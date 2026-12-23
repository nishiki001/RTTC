package io.github.nishiki001.rttc.content.livestock;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.kinetic.TestPower;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class LivestockTests {
    private static final String EMPTY = "empty";

    private LivestockTests() {}

    /** A pen of 8 × 8. */
    private static FeedingTroughBlockEntity pen(GameTestHelper h, BlockPos trough) {
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 7, 1, 7)) {
            h.setBlock(pos, Blocks.GRASS_BLOCK);
            if (pos.getX() % 7 == 0 || pos.getZ() % 7 == 0) {
                h.setBlock(pos.above(), Blocks.OAK_FENCE);
            }
        }
        h.setBlock(trough, ModBlocks.FEEDING_TROUGH.get());
        return h.getBlockEntity(trough);
    }

    /** They walk there, eat one wheat each, and have a calf. */
    @GameTest(template = EMPTY, timeoutTicks = 500)
    public static void troughBreedsCows(GameTestHelper h) {
        FeedingTroughBlockEntity trough = pen(h, new BlockPos(3, 2, 3));
        h.assertTrue(!trough.feed.insertItem(0, new ItemStack(Items.STICK), false).isEmpty() && trough.feed.insertItem(0, new ItemStack(Items.WHEAT, 3), false).isEmpty(), "only feed goes in");
        h.assertBlockProperty(new BlockPos(3, 2, 3), FeedingTroughBlock.FILLED, true);
        h.spawn(EntityType.COW, new BlockPos(1, 2, 1));
        h.spawn(EntityType.COW, new BlockPos(6, 2, 6));
        h.succeedWhen(() -> {
            h.assertEntitiesPresent(EntityType.COW, 3);
            h.assertTrue(trough.feed.getStackInSlot(0).getCount() == 1, "one each");
        });
    }

    /** One alone gets nothing, and a full pen neither. */
    @GameTest(template = EMPTY, timeoutTicks = 150)
    public static void troughStopsWhenCrowded(GameTestHelper h) {
        FeedingTroughBlockEntity trough = pen(h, new BlockPos(3, 2, 3));
        trough.feed.insertItem(0, new ItemStack(Items.WHEAT_SEEDS, 20), false);
        h.spawnWithNoFreeWill(EntityType.CHICKEN, new BlockPos(3, 2, 4));
        h.runAfterDelay(50, () -> {
            h.assertTrue(trough.feed.getStackInSlot(0).getCount() == 20, "one alone doesn't breed");
            for (int i = 1; i < FeedingTroughBlockEntity.MOST; i++) {
                h.spawnWithNoFreeWill(EntityType.CHICKEN, new BlockPos(3, 2, 4));
            }
        });
        h.runAfterDelay(140, () -> {
            h.assertTrue(trough.feed.getStackInSlot(0).getCount() == 20, "there are enough");
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void shearerTakesWool(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at, ModBlocks.SHEARER.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.NORTH));
        h.setBlock(at.north(), Blocks.CHEST);
        TestPower.turn(h, at);
        Sheep pink = h.spawnWithNoFreeWill(EntityType.SHEEP, new BlockPos(1, 2, 5)), lamb = h.spawnWithNoFreeWill(EntityType.SHEEP, new BlockPos(1, 2, 1));
        pink.setNoGravity(true);
        lamb.setNoGravity(true);
        pink.setColor(DyeColor.PINK);
        lamb.setBaby(true);
        ChestBlockEntity chest = h.getBlockEntity(at.north());
        h.runAfterDelay(150, () -> {
            int wool = chest.countItem(Items.PINK_WOOL);
            h.assertTrue(pink.isSheared() && !lamb.isSheared() && wool >= 1 && wool <= 3 && chest.countItem(Items.WHITE_WOOL) == 0, "only the big one, once");
            h.succeed();
        });
    }

    /** Mules never have foals, and a dog that sits should stay there. */
    @GameTest(template = EMPTY, timeoutTicks = 150)
    public static void troughOnlyFeedsWhoCanBreed(GameTestHelper h) {
        FeedingTroughBlockEntity carrots = pen(h, new BlockPos(3, 2, 3));
        carrots.feed.insertItem(0, new ItemStack(Items.GOLDEN_CARROT, 8), false);
        h.setBlock(new BlockPos(5, 2, 3), ModBlocks.FEEDING_TROUGH.get());
        FeedingTroughBlockEntity meat = h.getBlockEntity(new BlockPos(5, 2, 3));
        meat.feed.insertItem(0, new ItemStack(Items.BEEF, 8), false);
        for (int i = 0; i < 2; i++) {
            h.spawnWithNoFreeWill(EntityType.MULE, new BlockPos(3, 2, 4)).setTamed(true);
            var dog = h.spawnWithNoFreeWill(EntityType.WOLF, new BlockPos(5, 2, 4));
            dog.setTame(true, false);
            dog.setOrderedToSit(true);
        }
        h.runAfterDelay(100, () -> {
            h.assertTrue(carrots.feed.stack().getCount() == 8 && meat.feed.stack().getCount() == 8, "nobody should eat");
            h.succeed();
        });
    }
}
