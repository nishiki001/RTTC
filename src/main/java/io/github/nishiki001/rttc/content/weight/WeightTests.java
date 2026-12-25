package io.github.nishiki001.rttc.content.weight;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.TestPower;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class WeightTests {
    private static final BlockPos AT = new BlockPos(3, 5, 3);

    /** With an open shaft of three blocks below it, and three layers of stone would leave no way. */
    private static WeightDrumBlockEntity drum(GameTestHelper h, ItemStack weight) {
        BlockPos.betweenClosed(2, 1, 2, 4, 1, 4).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        h.setBlock(AT, ModBlocks.WEIGHT_DRUM.get());
        WeightDrumBlockEntity drum = h.getBlockEntity(AT);
        drum.weight.setStackInSlot(0, weight);
        drum.look(h.getLevel());
        return drum;
    }

    /** The shaft and the weight say how much it holds, and nobody gets something for nothing. */
    @GameTest(template = "empty")
    public static void drumHoldsWhatTheShaftAllows(GameTestHelper h) {
        WeightDrumBlockEntity drum = drum(h, new ItemStack(Items.STONE, 9));
        h.assertTrue(drum.capacity() == 9 * WeightDrumBlockEntity.JOULES * 2 && drum.torque() == 9 * WeightDrumBlockEntity.TORQUE, "nine stones, two blocks down: " + drum.capacity());
        h.assertTrue(!drum.weight.isItemValid(0, new ItemStack(Items.DIRT)) && !drum.weight.isItemValid(0, new ItemStack(Items.IRON_INGOT)) && drum.weight.isItemValid(0, new ItemStack(Items.IRON_BLOCK)), "only real weights");
        drum.weight.setStackInSlot(0, new ItemStack(Items.IRON_BLOCK, 9));
        h.assertTrue(drum.capacity() == 3 * 9 * WeightDrumBlockEntity.JOULES * 2, "iron is heavier");
        drum.release(-1000);
        drum.weight.setStackInSlot(0, new ItemStack(Items.IRON_BLOCK, 18));
        h.assertTrue(drum.joules() == 1000, "no more for a larger weight");
        h.setBlock(AT.below(3).east(), Blocks.STONE);
        drum.look(h.getLevel());
        h.assertTrue(drum.capacity() == 0 && drum.problem() != null, "no way to go");
        drum.serverTick();
        h.assertTrue(drum.joules() == 0, "and nothing left");
        h.succeed();
    }

    /** An engine winds it. The other shaft is a network of its own, gets the weight's torque, and uses only what the millstone takes. */
    @GameTest(template = "empty", timeoutTicks = 300)
    public static void weightTurnsAMillstone(GameTestHelper h) {
        WeightDrumBlockEntity drum = drum(h, new ItemStack(Items.IRON_BLOCK, 18)); // 810 Nm
        double capacity = drum.capacity();
        BlockPos out = AT.east();
        h.setBlock(out, ModBlocks.ESCAPEMENT.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.EAST));
        h.setBlock(out.east(), ModBlocks.SHAFTS.get(KineticMaterial.IRON).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        h.setBlock(out.east(2), ModBlocks.MILLSTONE.get());
        ServerLevel level = h.getLevel();
        h.startSequence().thenExecuteAfter(10, () -> {
            h.assertBlockProperty(out.east(), KineticPart.TURNING, false);
            drum.release(-capacity / 2);
        }).thenExecuteAfter(10, () -> {
            h.assertBlockProperty(out.east(), KineticPart.TURNING, true);
            h.assertTrue(KineticNetworks.at(level, h.absolutePos(out)).supply() == 18 * 3 * WeightDrumBlockEntity.TORQUE, "as strong as it is heavy");
            h.assertTrue(KineticNetworks.at(level, h.absolutePos(out)) != KineticNetworks.at(level, h.absolutePos(AT)), "two networks");
            double used = capacity / 2 - drum.joules(), most = 400 * 0.5;
            h.assertTrue(used > 0 && used <= most, "only what the millstone takes, used " + used);
            h.setBlock(out.above(), Blocks.REDSTONE_BLOCK);
        }).thenExecuteAfter(10, () -> {
            h.assertBlockProperty(out.east(), KineticPart.TURNING, false);
            h.setBlock(out.above(), Blocks.AIR);
            drum.release(capacity);
        }).thenExecuteAfter(10, () -> {
            h.assertBlockProperty(out.east(), KineticPart.TURNING, false);
            drum.release(-capacity / 20);
        }).thenExecuteAfter(10, () -> {
            h.assertBlockProperty(out.east(), KineticPart.TURNING, false); // not again for a moment's work
            TestPower.turn(h, AT);
        }).thenWaitUntil(() -> h.assertTrue(drum.joules() > capacity * 0.5, "winds up")).thenExecute(() -> h.assertBlockProperty(out.east(), KineticPart.TURNING, true)).thenSucceed();
    }
}
