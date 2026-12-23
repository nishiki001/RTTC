package io.github.nishiki001.rttc.content.food;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class PizzaTests {
    private PizzaTests() {}

    @GameTest(template = "empty")
    public static void pizzaHasFourSlices(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at.below(), Blocks.STONE);
        h.setBlock(at, ModBlocks.PIZZA.get());
        h.assertTrue(drops(h, at) == 1, "a whole one can be taken away");
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        h.useBlock(at, player);
        h.assertTrue(h.getBlockState(at).getValue(PizzaBlock.SLICES) == PizzaBlock.WHOLE, "nobody eats who isn't hungry");
        for (int left = PizzaBlock.WHOLE - 1; left > 0; left--) {
            player.getFoodData().setFoodLevel(10);
            h.useBlock(at, player);
            h.assertTrue(h.getBlockState(at).getValue(PizzaBlock.SLICES) == left && player.getFoodData().getFoodLevel() > 10, "should have eaten a slice");
            h.assertTrue(drops(h, at) == 0, "a bitten one can't");
        }
        player.getFoodData().setFoodLevel(10);
        h.useBlock(at, player);
        h.assertBlockPresent(Blocks.AIR, at);
        h.succeed();
    }

    private static int drops(GameTestHelper h, BlockPos at) {
        return Block.getDrops(h.getBlockState(at), h.getLevel(), h.absolutePos(at), null).size();
    }
}
