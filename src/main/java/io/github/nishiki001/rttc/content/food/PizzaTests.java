package io.github.nishiki001.rttc.content.food;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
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

    /** A bag for whoever brings paper, and the rest out at the front. It only pops while it could fill one. */
    @GameTest(template = "empty")
    public static void popcornPops(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 2, 3);
        h.setBlock(pos, ModBlocks.POPCORN_MACHINE.get().defaultBlockState().setValue(PopcornMachineBlock.FACING, Direction.EAST));
        h.setBlock(pos.east(), Blocks.CHEST);
        PopcornMachineBlockEntity machine = h.getBlockEntity(pos);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.PAPER));
        h.useBlock(pos, player);
        h.assertTrue(player.getMainHandItem().is(Items.PAPER), "nothing in it");
        h.assertTrue(!machine.items.insertItem(0, new ItemStack(Items.WHEAT), true).isEmpty() && machine.items.insertItem(0, ModItems.MAIZE.toStack(3), false).isEmpty(), "only maize");
        machine.inlet.fill(new FluidStack(ModFluids.STEAM.get(), 3 * PopcornMachineBlockEntity.STEAM), IFluidHandler.FluidAction.EXECUTE);
        h.startSequence().thenIdle(25).thenExecute(() -> {
            h.assertBlockProperty(pos, PopcornMachineBlock.POPS, true);
            h.useBlock(pos, player);
            h.assertTrue(player.getMainHandItem().is(ModItems.POPCORN) && machine.beans.stack().getCount() == 2, "one bag");
            h.assertTrue(machine.items.insertItem(1, new ItemStack(Items.PAPER, 5), false).isEmpty(), "takes paper");
        }).thenIdle(65).thenExecute(() -> {
            h.assertTrue(h.<ChestBlockEntity>getBlockEntity(pos.east()).countItem(ModItems.POPCORN.get()) == 2 && machine.cups.stack().getCount() == 3, "two in the chest");
            h.assertBlockProperty(pos, PopcornMachineBlock.POPS, false);
        }).thenSucceed();
    }
}
