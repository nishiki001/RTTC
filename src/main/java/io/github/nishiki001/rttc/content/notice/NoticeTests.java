package io.github.nishiki001.rttc.content.notice;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.machine.WallBoardBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class NoticeTests {
    private static final BlockPos FIRST = new BlockPos(3, 2, 1);

    private static ItemStack book(String... pages) {
        ItemStack book = new ItemStack(Items.WRITABLE_BOOK);
        book.set(DataComponents.WRITABLE_BOOK_CONTENT, new WritableBookContent(Arrays.stream(pages).map(Filterable::passThrough).toList()));
        return book;
    }

    /** Facing south, so right is east. */
    private static void hang(GameTestHelper h, BlockPos pos) {
        h.setBlock(pos.north(), Blocks.STONE);
        h.setBlock(pos, ModBlocks.NOTICE_BOARD.get().defaultBlockState().setValue(WallBoardBlock.FACING, Direction.SOUTH));
    }

    private static NoticeBoardBlockEntity board(GameTestHelper h, BlockPos pos) {
        return h.getBlockEntity(pos);
    }

    private static void use(GameTestHelper h, Player player, BlockPos pos, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        h.useBlock(pos, player);
    }

    /** Pages, colour, and the book back, all through a board that doesn't draw. */
    @GameTest(template = "empty")
    public static void boardShowsBook(GameTestHelper h) {
        for (int i = 0; i < 4; i++) {
            hang(h, FIRST.offset(i % 2, i / 2, 0));
        }
        BlockPos corner = FIRST.offset(1, 1, 0);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        h.runAfterDelay(3, () -> {
            NoticeBoardBlockEntity first = board(h, FIRST);
            h.assertTrue(new WallBoardBlock.Size(2, 2).equals(first.size()) && board(h, corner).size() == null, "2 x 2, not " + first.size());
            use(h, player, corner, book("one", "two"));
            h.assertTrue(player.getMainHandItem().isEmpty() && first.shown().getString().equals("one"), "page one");
            use(h, player, corner, ItemStack.EMPTY);
            h.assertTrue(first.shown().getString().equals("two"), "page two");
            use(h, player, corner, new ItemStack(Items.YELLOW_DYE));
            h.assertTrue(first.colour() == DyeColor.YELLOW && player.getMainHandItem().isEmpty(), "yellow");
            use(h, player, corner, ItemStack.EMPTY);
            h.assertTrue(first.page() == 0, "and again from the start");
            use(h, player, corner, book("other"));
            h.assertTrue(first.shown().getString().equals("other") && player.getInventory().contains(book("one", "two")), "the old one comes back");
            player.getInventory().clearContent();
            player.setShiftKeyDown(true);
            use(h, player, corner, ItemStack.EMPTY);
            h.assertTrue(first.book().isEmpty() && player.getInventory().contains(book("other")), "taken off");
            h.succeed();
        });
    }

    /** Another board at the left becomes the one that draws; and when a board with the book breaks, the book drops. */
    @GameTest(template = "empty")
    public static void bookMovesAlong(GameTestHelper h) {
        hang(h, FIRST);
        board(h, FIRST).setBook(book("kept"));
        h.runAfterDelay(3, () -> hang(h, FIRST.west()));
        h.runAfterDelay(7, () -> {
            h.assertTrue(board(h, FIRST).book().isEmpty() && board(h, FIRST.west()).shown().getString().equals("kept"), "should move to the new first one");
            h.assertTrue(new WallBoardBlock.Size(2, 1).equals(board(h, FIRST.west()).size()), "2 x 1");
            h.destroyBlock(FIRST.west());
        });
        h.runAfterDelay(10, () -> {
            h.assertItemEntityCountIs(Items.WRITABLE_BOOK, FIRST.west(), 2, 1);
            h.assertTrue(new WallBoardBlock.Size(1, 1).equals(board(h, FIRST).size()), "alone again");
            h.succeed();
        });
    }
}
