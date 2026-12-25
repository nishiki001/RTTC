package io.github.nishiki001.rttc.content.belt;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.kinetic.HorseMillBlockEntity;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.TestPower;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class InclinedBeltTests {
    private InclinedBeltTests() {}

    private static void belt(GameTestHelper h, BlockPos pos, Direction facing) {
        h.setBlock(pos, ModBlocks.CONVEYOR_BELT.get().defaultBlockState().setValue(ConveyorBeltBlock.FACING, facing));
    }

    /** Uphill to the east, on solid blocks. Returns the last one. */
    private static BlockPos slope(GameTestHelper h, BlockPos start, int length) {
        BlockPos pos = start;
        for (int i = 0; i < length; i++) {
            pos = start.offset(i, i, 0);
            h.setBlock(pos, ModBlocks.INCLINED_BELT.get().defaultBlockState().setValue(InclinedBeltBlock.FACING, Direction.EAST));
            h.setBlock(pos.east(), Blocks.STONE);
        }
        return pos;
    }

    private static ItemEntity drop(GameTestHelper h, BlockPos pos, int count) {
        ItemEntity item = new ItemEntity(h.getLevel(), 0, 0, 0, new ItemStack(Items.COBBLESTONE, count), 0, 0, 0);
        item.setPos(h.absoluteVec(pos.getBottomCenter().add(0, 0.6, 0.2)));
        h.getLevel().addFreshEntity(item);
        return item;
    }

    private static int inside(GameTestHelper h, BlockPos chest) {
        return h.<ChestBlockEntity>getBlockEntity(chest).countItem(Items.COBBLESTONE);
    }

    /** From one belt up to another and into a chest, all on one shaft. */
    @GameTest(template = "empty", timeoutTicks = 300)
    public static void slopeCarriesItemsUp(GameTestHelper h) {
        BlockPos start = new BlockPos(1, 2, 2);
        ItemEntity[] item = new ItemEntity[1];
        belt(h, start, Direction.EAST);
        BlockPos top = slope(h, start.east(), 3), last = top.east(), chest = last.east();
        belt(h, last, Direction.EAST);
        h.setBlock(chest, Blocks.CHEST);
        TestPower.turn(h, start);
        h.startSequence().thenWaitUntil(() -> h.assertBlockProperty(last, KineticPart.TURNING, true)).thenExecute(() -> {
            KineticNetwork network = KineticNetworks.at(h.getLevel(), h.absolutePos(last));
            h.assertTrue(network.demand() == 5 * ConveyorBeltBlock.POWER, "5 belts need 50 Nm, not " + network.demand());
            item[0] = drop(h, start, 20);
        }).thenWaitUntil(() -> h.assertTrue(inside(h, chest) == 20, "should arrive, is at " + h.relativeVec(item[0].position()))).thenExecute(() -> h.setBlock(start.east(2).above(), Blocks.AIR))
                .thenWaitUntil(() -> h.assertBlockProperty(top, KineticPart.TURNING, false)).thenExecute(() -> h.assertBlockProperty(start.east(), KineticPart.TURNING, true)).thenSucceed();
    }

    /** As slowly as belts go. It is too high for a test's room, so it stands above it. */
    @GameTest(template = "empty", batch = "tall", timeoutTicks = 400)
    public static void slowSlopeCarriesItemsUp(GameTestHelper h) {
        BlockPos mill = new BlockPos(4, 60, 4), start = new BlockPos(2, 63, 4), chest = start.offset(3, 2, 0);
        BlockPos.betweenClosed(new BlockPos(0, 59, 0), new BlockPos(7, 59, 7)).forEach(pos -> h.setBlock(pos.immutable(), Blocks.STONE));
        h.setBlock(mill, ModBlocks.HORSE_MILL.get());
        slope(h, start, 3);
        h.setBlock(chest, Blocks.CHEST);
        for (int y = 61; y < 65; y++) {
            h.setBlock(mill.atY(y), ModBlocks.SHAFTS.get(KineticMaterial.WOOD).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Y));
        }
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atBottomCenterOf(h.absolutePos(mill.north(2))));
        var horse = h.spawn(EntityType.HORSE, mill.east(2));
        horse.setLeashedTo(player, true);
        h.startSequence().thenExecuteAfter(2, () -> h.useBlock(mill, player)).thenWaitUntil(() -> h.assertBlockProperty(start, KineticPart.TURNING, true)).thenExecute(() -> {
            h.assertTrue(h.<HorseMillBlockEntity>getBlockEntity(mill).supply() > 0, "the horse should work");
            h.assertBlockProperty(start, KineticPart.SPEED, 1);
            drop(h, start, 5);
        }).thenWaitUntil(() -> h.assertTrue(inside(h, chest) == 5, "should arrive")).thenExecute(() -> {
            horse.discard();
            BlockPos.betweenClosed(new BlockPos(0, 59, 0), new BlockPos(7, 66, 7)).forEach(pos -> {
                if (!h.getBlockState(pos).isAir()) {
                    h.setBlock(pos.immutable(), Blocks.AIR);
                }
            });
        }).thenSucceed();
    }

    /** Sneaking turns the whole slope around, and it gives what comes down to the flat belt at its foot, which also turns it. */
    @GameTest(template = "empty", timeoutTicks = 300)
    public static void slopeRunsDown(GameTestHelper h) {
        BlockPos chest = new BlockPos(1, 2, 2), out = chest.east(), start = out.east();
        BlockPos top = slope(h, start, 3);
        belt(h, out, Direction.WEST);
        h.setBlock(chest, Blocks.CHEST);
        TestPower.turn(h, out);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        h.startSequence().thenWaitUntil(() -> h.assertBlockProperty(top, KineticPart.TURNING, true)).thenExecute(() -> {
            player.setShiftKeyDown(true);
            h.useBlock(start.east().above(), player);
            h.assertBlockProperty(start, InclinedBeltBlock.DOWN, true);
            h.assertBlockProperty(top, InclinedBeltBlock.DOWN, true);
            drop(h, top, 20);
        }).thenWaitUntil(() -> h.assertTrue(inside(h, chest) == 20, "should arrive")).thenSucceed();
    }

    /** What doesn't fit waits in front of the chest, and doesn't roll over it. */
    @GameTest(template = "empty", timeoutTicks = 300)
    public static void slopeWaitsAtFullChest(GameTestHelper h) {
        BlockPos start = new BlockPos(1, 2, 2), top = slope(h, start, 2), at = top.east();
        h.setBlock(at, Blocks.CHEST);
        ChestBlockEntity chest = h.getBlockEntity(at);
        for (int i = 0; i < chest.getContainerSize(); i++) {
            chest.setItem(i, new ItemStack(Items.COBBLESTONE, i == 0 ? 60 : 64));
        }
        TestPower.turn(h, start);
        ItemEntity[] item = new ItemEntity[1];
        h.startSequence().thenWaitUntil(() -> h.assertBlockProperty(top, KineticPart.TURNING, true)).thenExecute(() -> item[0] = drop(h, start, 10))
                .thenWaitUntil(() -> h.assertTrue(chest.getItem(0).getCount() == 64, "should fill the chest"))
                .thenExecuteAfter(40, () -> h.assertTrue(item[0].isAlive() && item[0].getItem().getCount() == 6 && item[0].blockPosition().equals(h.absolutePos(top)),
                        "6 should wait, " + item[0].getItem() + " is at " + h.relativeVec(item[0].position()))).thenSucceed();
    }

    /** It fits itself to the flat belts at its ends, and only to those. Items go over both seams. */
    @GameTest(template = "empty", timeoutTicks = 300)
    public static void slopeEndsAtFlatBelts(GameTestHelper h) {
        BlockPos before = new BlockPos(1, 2, 2), foot = before.east(), top = slope(h, foot, 3), after = top.east(), chest = after.east();
        h.assertBlockProperty(foot, InclinedBeltBlock.PART, InclinedBeltBlock.Part.MIDDLE);
        belt(h, before, Direction.EAST);
        belt(h, after, Direction.EAST);
        h.assertBlockProperty(foot, InclinedBeltBlock.PART, InclinedBeltBlock.Part.FOOT);
        h.assertBlockProperty(foot.east().above(), InclinedBeltBlock.PART, InclinedBeltBlock.Part.MIDDLE);
        h.assertBlockProperty(top, InclinedBeltBlock.PART, InclinedBeltBlock.Part.TOP);
        h.setBlock(before, Blocks.AIR);
        h.assertBlockProperty(foot, InclinedBeltBlock.PART, InclinedBeltBlock.Part.MIDDLE);
        belt(h, before, Direction.EAST);
        h.setBlock(chest, Blocks.CHEST);
        TestPower.turn(h, before);
        h.startSequence().thenWaitUntil(() -> h.assertBlockProperty(after, KineticPart.TURNING, true)).thenExecute(() -> drop(h, before, 20))
                .thenWaitUntil(() -> h.assertTrue(inside(h, chest) == 20, "should arrive")).thenSucceed();
    }

    /** An escalator for whoever stands on it. */
    @GameTest(template = "empty", timeoutTicks = 300)
    public static void slopeCarriesAnimalsUp(GameTestHelper h) {
        BlockPos start = new BlockPos(1, 2, 2), top = slope(h, start, 3);
        h.setBlock(top.east(2), Blocks.STONE);
        TestPower.turn(h, start);
        Pig pig = h.spawnWithNoFreeWill(EntityType.PIG, start.above());
        h.succeedWhen(() -> h.assertTrue(h.relativeVec(pig.position()).y >= top.getY() + 0.9, "should be on top, is at " + h.relativeVec(pig.position())));
    }
}
