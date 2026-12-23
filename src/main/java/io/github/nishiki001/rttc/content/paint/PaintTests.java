package io.github.nishiki001.rttc.content.paint;

import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.InteractionResult;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class PaintTests {
    private static final String EMPTY = "empty";

    private PaintTests() {}

    /** Whatever has all sixteen, but nothing that only sounds like it, and nothing with something inside. */
    @GameTest(template = EMPTY)
    public static void findsColours(GameTestHelper h) {
        h.assertTrue(ColouredBlocks.in(Blocks.LIGHT_BLUE_WOOL, DyeColor.RED) == Blocks.RED_WOOL, "wool");
        h.assertTrue(ColouredBlocks.in(Blocks.GLASS_PANE, DyeColor.LIGHT_GRAY) == Blocks.LIGHT_GRAY_STAINED_GLASS_PANE, "glass pane");
        h.assertTrue(ColouredBlocks.in(ModBlocks.NEON_TUBES.get(DyeColor.RED).get(), DyeColor.LIME) == ModBlocks.NEON_TUBES.get(DyeColor.LIME).get(), "neon tube");
        h.assertTrue(ColouredBlocks.in(Blocks.RED_WOOL, DyeColor.RED) == null, "is red already");
        for (Block block : new Block[] {Blocks.STONE, Blocks.RED_SANDSTONE, Blocks.RED_MUSHROOM_BLOCK, Blocks.BLUE_ICE, Blocks.RED_TULIP, Blocks.RED_BED, Blocks.RED_SHULKER_BOX, Blocks.RED_BANNER}) {
            h.assertTrue(ColouredBlocks.in(block, DyeColor.WHITE) == null, "shouldn't paint " + block);
        }
        h.succeed();
    }

    /** 32 blocks with one dye, then the next one goes in. */
    @GameTest(template = EMPTY)
    public static void sprayerUsesUpDye(GameTestHelper h) {
        BlockPos start = new BlockPos(0, 2, 0);
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 7, 1, 5)) {
            h.setBlock(pos, Blocks.STONE);
        }
        for (BlockPos pos : BlockPos.betweenClosed(0, 2, 0, 7, 2, 5)) {
            h.setBlock(pos, Blocks.WHITE_CARPET);
        }
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack sprayer = ModItems.PAINT_SPRAYER.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, sprayer);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.RED_DYE));
        int painted = PaintSprayerItem.paint(h.getLevel(), player, sprayer, h.absolutePos(start), Direction.UP, DyeColor.RED, PaintSprayerItem.MOST);
        h.assertTrue(painted == PaintSprayerItem.BLOCKS && player.getOffhandItem().isEmpty() && !sprayer.has(ModDataComponents.PAINT.get()), "one dye, painted " + painted);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.RED_DYE, 2));
        BlockPos last = new BlockPos(7, 2, 5);
        painted = PaintSprayerItem.paint(h.getLevel(), player, sprayer, h.absolutePos(last), Direction.UP, DyeColor.RED, 1);
        h.assertBlockPresent(Blocks.RED_CARPET, last);
        h.assertTrue(painted == 1 && player.getOffhandItem().getCount() == 1 && sprayer.get(ModDataComponents.PAINT.get()).equals(new Paint(DyeColor.RED, PaintSprayerItem.BLOCKS - 1)), "one block");
        h.assertBlockPresent(Blocks.WHITE_CARPET, last.west());
        h.succeed();
    }

    /** A chest opens even when the sprayer is empty; wool says that paint is missing. */
    @GameTest(template = EMPTY)
    public static void emptySprayerIsNotInTheWay(GameTestHelper h) {
        BlockPos chest = new BlockPos(1, 2, 1), wool = new BlockPos(3, 2, 1);
        h.setBlock(chest, Blocks.CHEST);
        h.setBlock(wool, Blocks.WHITE_WOOL);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack sprayer = ModItems.PAINT_SPRAYER.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, sprayer);
        h.assertTrue(click(h, player, sprayer, chest) == InteractionResult.PASS, "the chest");
        h.assertTrue(click(h, player, sprayer, wool).consumesAction(), "the wool");
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.RED_DYE));
        h.assertTrue(click(h, player, sprayer, chest) == InteractionResult.PASS && click(h, player, sprayer, wool).consumesAction(), "with paint");
        h.assertBlockPresent(Blocks.RED_WOOL, wool);
        h.succeed();
    }

    private static InteractionResult click(GameTestHelper h, Player player, ItemStack sprayer, BlockPos pos) {
        BlockPos at = h.absolutePos(pos);
        return sprayer.getItem().onItemUseFirst(sprayer, new UseOnContext(h.getLevel(), player, InteractionHand.MAIN_HAND, sprayer, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false)));
    }

    /** A painted cable lets go of the old colour, and the painted ones hold on to each other. */
    @GameTest(template = EMPTY)
    public static void paintedCablesConnect(GameTestHelper h) {
        BlockPos first = new BlockPos(1, 2, 1);
        for (int i = 0; i < 4; i++) {
            BlockPos at = h.absolutePos(first.east(i));
            h.getLevel().setBlockAndUpdate(at, Block.updateFromNeighbourShapes(ModBlocks.REDSTONE_CABLES.get(DyeColor.RED).get().defaultBlockState(), h.getLevel(), at));
        }
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack sprayer = ModItems.PAINT_SPRAYER.toStack();
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.BLUE_DYE));
        for (int i = 0; i < 2; i++) {
            PaintSprayerItem.paint(h.getLevel(), player, sprayer, h.absolutePos(first.east(i)), Direction.UP, DyeColor.BLUE, 1);
        }
        for (int i = 0; i < 4; i++) {
            h.assertBlockPresent(ModBlocks.REDSTONE_CABLES.get(i < 2 ? DyeColor.BLUE : DyeColor.RED).get(), first.east(i));
            h.assertBlockProperty(first.east(i), PipeBlock.EAST, i % 2 == 0);
            h.assertBlockProperty(first.east(i), PipeBlock.WEST, i % 2 == 1);
        }
        h.succeed();
    }
}
