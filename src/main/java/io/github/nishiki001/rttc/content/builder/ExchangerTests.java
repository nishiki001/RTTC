package io.github.nishiki001.rttc.content.builder;

import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class ExchangerTests {
    private static final BlockPos LOW = new BlockPos(2, 2, 4);

    private static boolean use(GameTestHelper h, ServerPlayer player, BlockPos at, boolean sneaks) {
        player.setShiftKeyDown(sneaks);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(h.absolutePos(at)).add(0, 0, -0.5), Direction.NORTH, h.absolutePos(at), false);
        return player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit)).consumesAction();
    }

    private static int count(GameTestHelper h, Block block) {
        return (int) BlockPos.betweenClosedStream(LOW, LOW.offset(2, 1, 0)).filter(pos -> h.getBlockState(pos).is(block)).count();
    }

    /** A wall of glass becomes stone as far as the stone lasts. A tank in it stays. */
    @GameTest(template = "empty")
    public static void exchangerSwapsAWall(GameTestHelper h) {
        BlockPos.betweenClosed(LOW, LOW.offset(2, 1, 0)).forEach(pos -> h.setBlock(pos, Blocks.GLASS));
        h.setBlock(LOW.above(), ModBlocks.TANKS.get(TankMaterial.GLASS).get());
        BlockPos sample = new BlockPos(6, 2, 4);
        h.setBlock(sample, Blocks.STONE_BRICKS);
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        player.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(1, 2, 0))));
        player.getInventory().clearContent();
        ItemStack tool = ModItems.EXCHANGER.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        h.assertFalse(use(h, player, LOW, false), "nothing chosen");
        h.assertFalse(use(h, player, LOW.above(), true), "not a tank");
        h.assertTrue(use(h, player, sample, true) && ExchangerItem.chosen(tool) == Blocks.STONE_BRICKS, "stone bricks");
        player.getInventory().setItem(5, new ItemStack(Items.STONE_BRICKS, 3));
        h.assertFalse(use(h, player, LOW, false), "no power");
        tool.set(ModDataComponents.ENERGY, 10 * ExchangerItem.JOULES);
        h.assertTrue(use(h, player, LOW, false) && count(h, Blocks.STONE_BRICKS) == 3 && count(h, Blocks.GLASS) == 2, "as many as there are: " + count(h, Blocks.STONE_BRICKS));
        h.assertTrue(player.getInventory().countItem(Items.GLASS) == 3 && player.getInventory().countItem(Items.STONE_BRICKS) == 0, "one for one");
        h.assertTrue(EnergyItem.energy(tool) == 7 * ExchangerItem.JOULES, "and paid for");
        h.assertBlockPresent(ModBlocks.TANKS.get(TankMaterial.GLASS).get(), LOW.above());
        player.discard();
        h.getLevel().getServer().getPlayerList().remove(player);
        h.succeed();
    }

    /** Stairs keep the way they stand, and nobody swaps bedrock. */
    @GameTest(template = "empty")
    public static void exchangerKeepsTheShape(GameTestHelper h) {
        BlockState stairs = Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST).setValue(StairBlock.HALF, Half.TOP);
        h.setBlock(LOW, stairs);
        h.setBlock(LOW.east(2), Blocks.BEDROCK);
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.CREATIVE);
        ItemStack tool = ModItems.EXCHANGER.toStack();
        tool.set(ModDataComponents.EXCHANGES, Blocks.BRICK_STAIRS);
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        h.assertTrue(use(h, player, LOW, false) && h.getBlockState(LOW) == Blocks.BRICK_STAIRS.withPropertiesOf(stairs), "the same way round");
        h.assertFalse(use(h, player, LOW.east(2), false), "bedrock");
        player.discard();
        h.getLevel().getServer().getPlayerList().remove(player);
        h.succeed();
    }
}
