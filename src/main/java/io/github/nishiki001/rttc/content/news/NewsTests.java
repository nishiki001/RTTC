package io.github.nishiki001.rttc.content.news;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.kinetic.ProcessorBlock;
import io.github.nishiki001.rttc.kinetic.ProcessorBlockEntity;
import io.github.nishiki001.rttc.kinetic.TestPower;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class NewsTests {
    private static final String EMPTY = "empty";

    private NewsTests() {}

    private static String read(ItemStack newspaper) {
        StringBuilder all = new StringBuilder();
        WrittenBookContent content = newspaper.get(DataComponents.WRITTEN_BOOK_CONTENT);
        content.pages().stream().map(Filterable::raw).map(Component::getString).forEach(page -> all.append(page).append('\n'));
        return all.toString();
    }

    /** In a batch of its own: with a new day there are other news, and other tests change the time. */
    @GameTest(template = EMPTY, batch = "news_press", timeoutTicks = 200)
    public static void pressPrintsNewspapers(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at, ModBlocks.PRINTING_PRESS.get().defaultBlockState().setValue(ProcessorBlock.FACING, Direction.NORTH));
        h.setBlock(at.north(), Blocks.CHEST);
        TestPower.turn(h, at);
        PrintingPressBlockEntity press = h.getBlockEntity(at);
        h.assertTrue(!press.accepts(new ItemStack(Items.BOOK)), "paper only");
        press.insert(new ItemStack(Items.PAPER, 3));
        ChestBlockEntity chest = h.getBlockEntity(at.north());
        h.succeedWhen(() -> {
            h.assertTrue(press.countItem(ModItems.NEWSPAPER.get()) == 3 && chest.isEmpty(), "three of them, and it keeps them");
            h.assertTrue(press.getItem(ProcessorBlockEntity.OUTPUT).getCount() == 3 && press.getItem(ProcessorBlockEntity.OUTPUT).has(DataComponents.WRITTEN_BOOK_CONTENT), "all the same, with something in them");
        });
    }

    /** In a batch of its own: the news and the time are those of the whole world. */
    @GameTest(template = EMPTY, batch = "news")
    public static void newsOfTheDay(GameTestHelper h) {
        MinecraftServer server = h.getLevel().getServer();
        long before = server.overworld().getDayTime();
        News news = News.of(server);
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        try {
            server.overworld().setDayTime(400 * 24000L);
            ItemStack old = ModItems.NEWSPAPER.toStack();
            news.print(server, old);
            WitherBoss wither = h.spawn(EntityType.WITHER, new BlockPos(3, 2, 3));
            wither.setNoAi(true);
            wither.kill();
            wither.discard();
            player.setGameMode(GameType.SURVIVAL);
            player.kill();
            ItemStack sameDay = ModItems.NEWSPAPER.toStack();
            news.print(server, sameDay);
            h.assertTrue(ItemStack.isSameItemSameComponents(old, sameDay), "one edition a day");

            server.overworld().setDayTime(401 * 24000L);
            ItemStack next = ModItems.NEWSPAPER.toStack();
            news.again(h.getLevel().registryAccess()).print(server, next); // as after a restart
            h.assertTrue(read(next).contains(player.getScoreboardName()), "the player's death is in it");
            h.assertTrue(read(next).contains(EntityType.WITHER.getDescription().getString()), "and the boss");
            ItemStack reprint = ModItems.NEWSPAPER.toStack();
            news.print(server, reprint);
            h.assertTrue(ItemStack.isSameItemSameComponents(next, reprint), "a restart changes nothing");

            for (int i = 0; i < 2 * News.STORIES; i++) {
                news.add(server, News.Kind.FEAT, Component.literal("<" + i + ">"));
            }
            server.overworld().setDayTime(402 * 24000L);
            ItemStack full = ModItems.NEWSPAPER.toStack();
            news.print(server, full);
            h.assertTrue(read(full).contains("<" + (2 * News.STORIES - 1) + ">") && !read(full).contains("<" + (News.STORIES - 1) + ">"), "only the newest");

            server.overworld().setDayTime(410 * 24000L);
            player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.NEWSPAPER.toStack());
            player.getMainHandItem().use(h.getLevel(), player, InteractionHand.MAIN_HAND);
            h.assertTrue(!read(player.getMainHandItem()).contains("<"), "old news are gone, and an empty one is filled in when read");
        } finally {
            server.overworld().setDayTime(before);
            server.getPlayerList().remove(player);
        }
        h.succeed();
    }
}
