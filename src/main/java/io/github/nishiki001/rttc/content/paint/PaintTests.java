package io.github.nishiki001.rttc.content.paint;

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
}
