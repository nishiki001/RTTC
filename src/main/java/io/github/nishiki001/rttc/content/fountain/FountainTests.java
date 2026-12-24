package io.github.nishiki001.rttc.content.fountain;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class FountainTests {
    private FountainTests() {}

    /** As high as the signal in the floor below is strong, but only in water. */
    @GameTest(template = "empty")
    public static void fountainFollowsTheSignal(GameTestHelper h) {
        BlockPos floor = new BlockPos(3, 2, 3), wet = floor.above(), dry = wet.east();
        h.setBlock(floor, Blocks.STONE);
        h.setBlock(floor.east(), Blocks.STONE);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            h.setBlock(wet.relative(side), Blocks.GLASS);
        }
        h.setBlock(wet, Blocks.WATER);
        h.setBlock(dry, Blocks.AIR);
        place(h, floor);
        place(h, floor.east());
        h.assertBlockProperty(wet, FountainJetBlock.WATERLOGGED, true);
        h.assertBlockProperty(dry, FountainJetBlock.WATERLOGGED, false);
        h.assertTrue(FountainJetBlock.height(h.getBlockState(wet)) == 0, "no signal");
        h.setBlock(floor.below(), Blocks.REDSTONE_BLOCK);
        h.setBlock(floor, Blocks.REDSTONE_BLOCK);
        h.setBlock(floor.east(), Blocks.REDSTONE_BLOCK);
        h.assertTrue(FountainJetBlock.height(h.getBlockState(wet)) == 15, "should shoot 15 blocks up");
        h.assertTrue(FountainJetBlock.height(h.getBlockState(dry)) == 0, "no water, no fountain");
        h.setBlock(floor.below(), Blocks.AIR);
        h.setBlock(floor, Blocks.STONE);
        h.assertTrue(FountainJetBlock.height(h.getBlockState(wet)) == 0, "should stop");
        h.succeed();
    }

    private static void place(GameTestHelper h, BlockPos floor) {
        Player player = h.makeMockPlayer(GameType.CREATIVE);
        ItemStack stack = new ItemStack(ModBlocks.FOUNTAIN_JET);
        BlockPos at = h.absolutePos(floor);
        stack.useOn(new UseOnContext(h.getLevel(), player, InteractionHand.MAIN_HAND, stack, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false)));
    }
}
