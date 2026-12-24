package io.github.nishiki001.rttc.content.arm;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.belt.ConveyorBeltBlock;
import io.github.nishiki001.rttc.kinetic.TestPower;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class RobotArmTests {
    private static final BlockPos ARM = new BlockPos(3, 2, 3);

    private RobotArmTests() {}

    private static RobotArmBlockEntity arm(GameTestHelper h) {
        h.setBlock(ARM, ModBlocks.ROBOT_ARM.get().defaultBlockState().setValue(RobotArmBlock.FACING, Direction.EAST));
        RobotArmBlockEntity arm = h.getBlockEntity(ARM);
        arm.energy.set(arm.energy.capacity());
        return arm;
    }

    private static ChestBlockEntity chest(GameTestHelper h, BlockPos pos) {
        h.setBlock(pos, Blocks.CHEST);
        return h.getBlockEntity(pos);
    }

    private static void has(GameTestHelper h, ChestBlockEntity chest, Item item, int count) {
        h.assertTrue(chest.countItem(item) == count, "should have " + count + " of " + item + ", not " + chest.countItem(item));
    }

    /** Over a gap to a chest three blocks away, only what is on its pictures, and without power it stops. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void armTakesWhatItWants(GameTestHelper h) {
        RobotArmBlockEntity arm = arm(h);
        ChestBlockEntity from = chest(h, ARM.west()), to = chest(h, ARM.east(3));
        from.setItem(0, new ItemStack(Items.DIRT, 64));
        from.setItem(1, new ItemStack(Items.COAL, 40));
        from.setItem(2, new ItemStack(Items.COAL, 10));
        arm.wanted.setStackInSlot(0, new ItemStack(Items.COAL));
        arm.energy.set(3 * RobotArmBlockEntity.JOULES); // there, back, and there
        h.startSequence().thenWaitUntil(() -> has(h, to, Items.COAL, 40)).thenExecute(() -> has(h, to, Items.DIRT, 0)).thenIdle(80).thenExecute(() -> {
            h.assertTrue(arm.energy.energy() == 0 && arm.held().getCount() == 10, "should stand still with 10 pieces of coal");
            has(h, to, Items.COAL, 40);
            h.setBlock(ARM, Blocks.AIR);
            h.assertItemEntityCountIs(Items.COAL, ARM, 1, 10);
        }).thenSucceed();
    }

    /** It takes no more than there is room for, and leaves the rest where it is. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void armTakesWhatFits(GameTestHelper h) {
        ChestBlockEntity from = chest(h, ARM.west(2)), to = chest(h, ARM.east());
        for (int slot = 0; slot < to.getContainerSize(); slot++) {
            to.setItem(slot, new ItemStack(Items.COBBLESTONE, slot == 0 ? 60 : 64));
        }
        from.setItem(5, new ItemStack(Items.COBBLESTONE, 20));
        RobotArmBlockEntity arm = arm(h);
        h.startSequence().thenIdle(120).thenExecute(() -> {
            has(h, from, Items.COBBLESTONE, 16);
            has(h, to, Items.COBBLESTONE, 27 * 64);
            h.assertTrue(arm.held().isEmpty(), "should hold nothing");
        }).thenSucceed();
    }

    /** Off a belt that runs, and onto another one, which brings it to a chest. A signal stops it. */
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void armWorksAtBelts(GameTestHelper h) {
        BlockPos in = ARM.west(), out = ARM.east(2);
        for (int z = 1; z <= 4; z++) {
            h.setBlock(new BlockPos(in.getX(), 2, z), ModBlocks.CONVEYOR_BELT.get().defaultBlockState().setValue(ConveyorBeltBlock.FACING, Direction.NORTH));
        }
        h.setBlock(out, ModBlocks.CONVEYOR_BELT.get().defaultBlockState().setValue(ConveyorBeltBlock.FACING, Direction.NORTH));
        ChestBlockEntity to = chest(h, out.north());
        TestPower.turn(h, out);
        RobotArmBlockEntity arm = arm(h);
        h.setBlock(ARM.above(), Blocks.REDSTONE_BLOCK);
        Vec3 at = h.absoluteVec(Vec3.atBottomCenterOf(in).add(0, 0.6, 0));
        ItemEntity item = new ItemEntity(h.getLevel(), at.x, at.y, at.z, new ItemStack(Items.IRON_INGOT, 5), 0, 0, 0);
        h.getLevel().addFreshEntity(item);
        h.startSequence().thenIdle(40).thenExecute(() -> {
            h.assertTrue(item.isAlive() && arm.held().isEmpty(), "should be stopped");
            h.setBlock(ARM.above(), Blocks.AIR);
        }).thenWaitUntil(() -> has(h, to, Items.IRON_INGOT, 5)).thenExecute(() -> h.assertEntityNotPresent(EntityType.ITEM)).thenSucceed();
    }
}
