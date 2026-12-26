package io.github.nishiki001.rttc.content.belt;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.kinetic.FanBlock;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.ProcessorBlockEntity;
import io.github.nishiki001.rttc.kinetic.TestPower;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class BeltTests {
    private static final String EMPTY = "empty";

    private BeltTests() {}

    private static void belt(GameTestHelper h, BlockPos pos, Direction facing) {
        h.setBlock(pos, ModBlocks.CONVEYOR_BELT.get().defaultBlockState().setValue(ConveyorBeltBlock.FACING, facing));
    }

    private static ItemEntity drop(GameTestHelper h, BlockPos pos, ItemStack stack) {
        ItemEntity item = new ItemEntity(h.getLevel(), 0, 0, 0, stack, 0, 0, 0);
        item.setPos(h.absoluteVec(pos.getBottomCenter().add(0, 0.6, 0.3)));
        h.getLevel().addFreshEntity(item);
        return item;
    }

    /** Along a belt, around a corner and into a chest. */
    @GameTest(template = EMPTY)
    public static void carriesItemsIntoChest(GameTestHelper h) {
        BlockPos start = new BlockPos(1, 2, 3), corner = start.east(3), chest = corner.north(2);
        for (int x = 0; x < 3; x++) {
            belt(h, start.east(x), Direction.EAST);
        }
        belt(h, corner, Direction.NORTH);
        belt(h, corner.north(), Direction.NORTH);
        h.setBlock(chest, Blocks.CHEST);
        TestPower.turn(h, start);
        drop(h, start, new ItemStack(Items.COBBLESTONE, 20));
        h.runAfterDelay(10, () -> {
            h.assertBlockProperty(corner, KineticPart.TURNING, true);
            h.assertBlockProperty(corner, KineticPart.SPEED, 4);
            int demand = KineticNetworks.at(h.getLevel(), h.absolutePos(start)).demand();
            h.assertTrue(demand == 5 * ConveyorBeltBlock.POWER, "5 belts should need 50 Nm, need " + demand);
        });
        h.runAfterDelay(60, () -> {
            h.assertTrue(h.<ChestBlockEntity>getBlockEntity(chest).countItem(Items.COBBLESTONE) == 20, "all of it should be in the chest");
            h.assertEntityNotPresent(EntityType.ITEM);
            h.succeed();
        });
    }

    /** A hopper above a flat belt and one beside a slope. Belts take one thing after the other, and a hopper below still takes what lies on them. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void hoppersFillBelts(GameTestHelper h) {
        BlockPos start = new BlockPos(1, 2, 3), slope = start.east(), chest = slope.east();
        belt(h, start, Direction.EAST);
        h.setBlock(slope, ModBlocks.INCLINED_BELT.get().defaultBlockState().setValue(InclinedBeltBlock.FACING, Direction.EAST).setValue(InclinedBeltBlock.PART, InclinedBeltBlock.Part.FOOT));
        h.setBlock(chest, Blocks.CHEST);
        h.setBlock(start.above(), Blocks.HOPPER);
        h.setBlock(slope.north(), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.SOUTH));
        IItemHandler belt = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(start), Direction.UP);
        ItemStack stone = new ItemStack(Items.STONE);
        h.assertTrue(belt.insertItem(0, stone, false).isEmpty() && belt.insertItem(0, stone, false).getCount() == 1 && belt.insertItem(0, stone, true).getCount() == 1, "takes one, and the next one later");
        h.assertTrue(h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(start), Direction.DOWN) == null, "not from below");
        h.<HopperBlockEntity>getBlockEntity(start.above()).setItem(0, new ItemStack(Items.COBBLESTONE, 5));
        h.<HopperBlockEntity>getBlockEntity(slope.north()).setItem(0, new ItemStack(Items.DIRT, 5));
        TestPower.turn(h, start);
        h.succeedWhen(() -> {
            ChestBlockEntity filled = h.getBlockEntity(chest);
            h.assertTrue(filled.countItem(Items.COBBLESTONE) == 5 && filled.countItem(Items.DIRT) == 5 && filled.countItem(Items.STONE) == 1,
                    "all should be up in the chest, not " + filled.countItem(Items.COBBLESTONE) + " and " + filled.countItem(Items.DIRT));
        });
    }

    @GameTest(template = EMPTY)
    public static void standsStillWithoutPower(GameTestHelper h) {
        BlockPos pos = new BlockPos(2, 2, 2);
        belt(h, pos, Direction.EAST);
        ItemEntity item = drop(h, pos, new ItemStack(Items.COBBLESTONE));
        h.runAfterDelay(30, () -> {
            h.assertTrue(item.blockPosition().equals(h.absolutePos(pos)), "nothing should move it");
            h.succeed();
        });
    }

    /** 1 block a second for every rad/s. */
    @GameTest(template = EMPTY)
    public static void isAsFastAsItsShaft(GameTestHelper h) {
        speed(h, Blocks.STONE);
    }

    /** Vanilla takes the friction from the block under the belt. */
    @GameTest(template = EMPTY)
    public static void isAsFastOnIce(GameTestHelper h) {
        speed(h, Blocks.BLUE_ICE);
    }

    @GameTest(template = EMPTY)
    public static void isAsFastOnSoulSand(GameTestHelper h) {
        speed(h, Blocks.SOUL_SAND);
    }

    private static void speed(GameTestHelper h, Block ground) {
        BlockPos start = new BlockPos(0, 2, 2);
        for (int x = 0; x < 7; x++) {
            h.setBlock(start.east(x).below(), ground);
        }
        for (int x = 0; x < 7; x++) {
            belt(h, start.east(x), Direction.EAST);
        }
        TestPower.turn(h, start);
        ItemEntity item = drop(h, start, new ItemStack(Items.COBBLESTONE));
        Pig pig = h.spawnWithNoFreeWill(EntityType.PIG, start.above());
        h.runAfterDelay(10, () -> {
            double from = item.getX(), pigFrom = pig.getX();
            h.runAfterDelay(16, () -> {
                double moved = item.getX() - from, pigMoved = pig.getX() - pigFrom;
                h.assertTrue(Math.abs(moved - 3.2) < 0.3, "should move 4 blocks a second, moved " + moved);
                h.assertTrue(pigMoved > 2 && pigMoved < 3.7, "and the pig, which takes longer to get going on ice, moved " + pigMoved);
                h.succeed();
            });
        });
    }

    /** What doesn't fit stays on the belt. */
    @GameTest(template = EMPTY, timeoutTicks = 4000) // on a busy computer nothing moves before the chunks around it are there
    public static void waitsAtFullChest(GameTestHelper h) {
        BlockPos pos = new BlockPos(2, 2, 2);
        belt(h, pos, Direction.EAST);
        h.setBlock(pos.east(), Blocks.CHEST);
        ChestBlockEntity chest = h.getBlockEntity(pos.east());
        for (int i = 0; i < chest.getContainerSize(); i++) {
            chest.setItem(i, new ItemStack(Items.COBBLESTONE, i == 0 ? 60 : 64));
        }
        TestPower.turn(h, pos);
        ItemEntity item = drop(h, pos, new ItemStack(Items.COBBLESTONE, 10));
        h.startSequence().thenWaitUntil(() -> h.assertTrue(chest.getItem(0).getCount() == 64, "should fill the chest, " + item.getItem() + " is at " + h.relativeVec(item.position())))
                .thenExecuteAfter(20, () -> h.assertTrue(item.isAlive() && item.getItem().getCount() == 6 && item.blockPosition().equals(h.absolutePos(pos)), "6 should wait on the belt, but " + item.getItem() + " is at " + h.relativeVec(item.position()) + ", removed: " + item.getRemovalReason()))
                .thenSucceed();
    }

    @GameTest(template = EMPTY)
    public static void carriesAnimals(GameTestHelper h) {
        BlockPos start = new BlockPos(1, 2, 2);
        for (int x = 0; x < 5; x++) {
            belt(h, start.east(x), Direction.EAST);
        }
        TestPower.turn(h, start);
        Pig pig = h.spawnWithNoFreeWill(EntityType.PIG, start.above());
        h.runAfterDelay(35, () -> {
            double moved = pig.getX() - h.absoluteVec(start.getBottomCenter()).x;
            h.assertTrue(moved > 3, "the pig should ride along, moved " + moved);
            h.succeed();
        });
    }

    private static ItemEntity blow(GameTestHelper h, Direction facing, BlockPos fan, BlockPos item) {
        h.setBlock(fan, ModBlocks.FAN.get().defaultBlockState().setValue(FanBlock.FACING, facing));
        TestPower.turn(h, fan);
        return drop(h, item, new ItemStack(Items.COBBLESTONE));
    }

    /** 12 blocks far at 4 rad/s, but not through a wall. */
    @GameTest(template = EMPTY)
    public static void fanBlowsItemsUpToAWall(GameTestHelper h) {
        BlockPos fan = new BlockPos(0, 2, 2), wall = fan.east(5);
        h.setBlock(wall, Blocks.STONE);
        for (int x = 1; x < 8; x++) {
            h.setBlock(new BlockPos(x, 1, 2), Blocks.STONE);
        }
        ItemEntity item = blow(h, Direction.EAST, fan, fan.east()), behind = drop(h, wall.east(), new ItemStack(Items.DIRT));
        double x = behind.getX();
        h.runAfterDelay(40, () -> {
            h.assertTrue(item.blockPosition().equals(h.absolutePos(wall.west())), "should lie at the wall, is at " + h.relativePos(item.blockPosition()));
            h.assertTrue(Math.abs(behind.getX() - x) < 0.1, "should not blow through the wall");
            h.succeed();
        });
    }

    @GameTest(template = EMPTY)
    public static void fanLiftsAnimals(GameTestHelper h) {
        BlockPos fan = new BlockPos(3, 2, 2);
        h.setBlock(fan, ModBlocks.FAN.get().defaultBlockState().setValue(FanBlock.FACING, Direction.UP));
        TestPower.turn(h, fan);
        Pig pig = h.spawnWithNoFreeWill(EntityType.PIG, fan.above());
        h.runAfterDelay(30, () -> {
            double height = pig.getY() - h.absolutePos(fan.above()).getY();
            h.assertTrue(height > 1.5, "the pig should fly, is at " + height);
            h.setBlock(fan.south(2), Blocks.AIR);
            h.runAfterDelay(40, () -> {
                h.assertBlockProperty(fan, KineticPart.TURNING, false);
                h.assertTrue(pig.onGround(), "should come down without power");
                h.succeed();
            });
        });
    }

    /** Machines at the end of a belt get its power too, and what they make lands on the next belt. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void feedsMachines(GameTestHelper h) {
        BlockPos in = new BlockPos(1, 2, 2), saw = in.east(), out = saw.east();
        belt(h, in, Direction.EAST);
        h.setBlock(saw, ModBlocks.SAW.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.EAST));
        belt(h, out, Direction.EAST);
        h.setBlock(out.east(), Blocks.CHEST);
        TestPower.turn(h, in);
        h.setBlock(out.south(), ModBlocks.GEARBOXES.get(KineticMaterial.IRON).get());
        h.setBlock(saw.south(), ModBlocks.SHAFTS.get(KineticMaterial.IRON).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        h.setBlock(in.south(), ModBlocks.GEARBOXES.get(KineticMaterial.IRON).get());
        drop(h, in, new ItemStack(Items.OAK_LOG, 2));
        h.succeedWhen(() -> {
            h.assertTrue(h.<ProcessorBlockEntity<?>>getBlockEntity(saw).isEmpty(), "still sawing");
            int planks = h.<ChestBlockEntity>getBlockEntity(out.east()).countItem(Items.OAK_PLANKS);
            h.assertTrue(planks == 12, "12 planks should arrive, not " + planks);
        });
    }
}
