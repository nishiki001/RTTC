package io.github.nishiki001.rttc.content.radio;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.factory.ShutterBlock;
import io.github.nishiki001.rttc.content.logic.LogicMode;
import io.github.nishiki001.rttc.content.logic.LogicPlateBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Every test has colours of its own, because the air is the same for all of them. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class RadioTests {
    private static final String EMPTY = "empty";
    private static final BlockPos SENDER = new BlockPos(1, 1, 1), RECEIVER = new BlockPos(5, 1, 5);

    private RadioTests() {}

    private static void place(GameTestHelper h, BlockPos pos, boolean sends, DyeColor colour) {
        h.setBlock(pos, ModBlocks.RADIO.get().defaultBlockState().setValue(RadioBlock.SENDS, sends));
        h.<RadioBlockEntity>getBlockEntity(pos).setColour(h.getLevel(), 0, colour);
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void radioCarriesASignal(GameTestHelper h) {
        BlockPos second = SENDER.east(3), other = RECEIVER.west(3);
        place(h, SENDER, true, DyeColor.RED);
        place(h, second, true, DyeColor.RED);
        place(h, RECEIVER, false, DyeColor.RED);
        place(h, other, false, DyeColor.BLUE);
        h.setBlock(SENDER.north(), Blocks.REDSTONE_BLOCK);
        h.setBlock(second.north(), Blocks.REDSTONE_BLOCK);
        h.runAfterDelay(5, () -> {
            h.assertBlockProperty(RECEIVER, RadioBlock.POWER, 15);
            h.assertTrue(h.getLevel().getBestNeighborSignal(h.absolutePos(RECEIVER.above())) == 15, "should give it to all sides");
            h.assertBlockProperty(other, RadioBlock.POWER, 0);
            h.getLevel().removeBlockEntity(h.absolutePos(SENDER)); // as a nuke does it
            h.setBlock(SENDER, Blocks.AIR);
        });
        h.runAfterDelay(10, () -> {
            h.assertBlockProperty(RECEIVER, RadioBlock.POWER, 15);
            h.<RadioBlockEntity>getBlockEntity(second).setColour(h.getLevel(), 1, DyeColor.LIME);
        });
        h.runAfterDelay(15, () -> {
            h.assertBlockProperty(RECEIVER, RadioBlock.POWER, 0);
            h.setBlock(second, Blocks.AIR);
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void radioSwitchesOver(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        BlockPos at = h.absolutePos(RECEIVER);
        place(h, SENDER, true, DyeColor.GREEN);
        place(h, RECEIVER, true, DyeColor.WHITE);
        h.setBlock(SENDER.north(), Blocks.REDSTONE_BLOCK);
        // the front faces north, so the left knob is in the east
        ItemStack dye = new ItemStack(Items.GREEN_DYE, 2);
        BlockHitResult left = new BlockHitResult(Vec3.atLowerCornerOf(at).add(0.9, 0.5, 0.25), Direction.NORTH, at, false);
        h.getBlockState(RECEIVER).useItemOn(dye, h.getLevel(), player, InteractionHand.MAIN_HAND, left);
        h.getBlockState(RECEIVER).useItemOn(dye, h.getLevel(), player, InteractionHand.MAIN_HAND, left);
        RadioBlockEntity radio = h.getBlockEntity(RECEIVER);
        h.assertTrue(radio.colour(0) == DyeColor.GREEN && radio.colour(2) == DyeColor.WHITE && dye.getCount() == 1, "one dye for the left knob");
        h.getBlockState(RECEIVER).useWithoutItem(h.getLevel(), player, left);
        h.runAfterDelay(5, () -> {
            h.assertBlockProperty(RECEIVER, RadioBlock.POWER, 15);
            h.setBlock(SENDER, Blocks.AIR);
        });
        h.runAfterDelay(10, () -> {
            h.assertBlockProperty(RECEIVER, RadioBlock.POWER, 0);
            h.succeed();
        });
    }

    /** What an unloaded transmitter sent last is still there after a restart. */
    @GameTest(template = EMPTY)
    public static void radioWavesAreSaved(GameTestHelper h) {
        RadioWaves waves = new RadioWaves();
        BlockPos pos = h.absolutePos(SENDER);
        waves.send(h.getLevel(), pos, 77, 9);
        waves.send(h.getLevel(), pos.east(), 77, 4);
        RadioWaves loaded = RadioWaves.load(waves.save(new CompoundTag(), h.getLevel().registryAccess()), h.getLevel().registryAccess());
        h.assertTrue(loaded.strength(77, 0) == 9 && loaded.strength(78, 0) == 0, "should be the same");
        loaded.send(h.getLevel(), pos, 77, 0);
        h.assertTrue(loaded.strength(77, 0) == 4, "the weaker one is left");
        h.succeed();
    }

    /** Tuned with a click on the radio, which doesn't switch over, it listens to those colours in that dimension only. */
    @GameTest(template = EMPTY)
    public static void pagerListens(GameTestHelper h) {
        place(h, SENDER, true, DyeColor.CYAN);
        RadioBlockEntity radio = h.getBlockEntity(SENDER);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack pager = ModItems.PAGER.toStack();
        TunedItem.Channel here = new TunedItem.Channel(h.getLevel().dimension(), radio.frequency());
        player.setItemInHand(InteractionHand.MAIN_HAND, pager);
        h.assertTrue(PagerItem.pager(player, here).isEmpty(), "a new one listens nowhere");
        h.useBlock(SENDER, player);
        h.assertBlockProperty(SENDER, RadioBlock.SENDS, true);
        h.assertTrue(PagerItem.pager(player, here) == pager, "should listen now");
        h.assertTrue(PagerItem.pager(player, new TunedItem.Channel(Level.NETHER, radio.frequency())).isEmpty()
                && PagerItem.pager(player, new TunedItem.Channel(Level.OVERWORLD, radio.frequency() + 1)).isEmpty(), "nowhere else");
        Tag saved = pager.save(h.getLevel().registryAccess());
        h.assertTrue(ItemStack.isSameItemSameComponents(pager, ItemStack.parse(h.getLevel().registryAccess(), saved).orElseThrow()), "should remember it");
        h.succeed();
    }

    /** Once when it begins, not for a stronger signal, and a clock doesn't make it beep all the time. */
    @GameTest(template = EMPTY)
    public static void pagerBeeps(GameTestHelper h) {
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        ItemStack pager = ModItems.PAGER.toStack();
        pager.set(ModDataComponents.CHANNEL, new TunedItem.Channel(h.getLevel().dimension(), 78));
        player.getInventory().setItem(20, pager);
        RadioWaves waves = new RadioWaves();
        waves.send(h.getLevel(), h.absolutePos(SENDER), 78, 9); // must not fail with a real player
        long now = h.getLevel().getGameTime();
        h.assertTrue(!waves.mayPage(78, now + 50) && waves.mayPage(79, now + 50) && waves.mayPage(78, now + 100), "not more often than every 5 seconds for the same colours");
        player.disconnect();
        h.getLevel().getServer().getPlayerList().remove(player);
        h.succeed();
    }

    /** A base where everything goes wrong at once: every one of ten pagers says so, by its name. Who comes back later hears of what still goes on. */
    @GameTest(template = EMPTY)
    public static void tenPagersBeepAtOnce(GameTestHelper h) {
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        List<BlockPos> radios = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            BlockPos pos = new BlockPos(1 + i % 5, 1, 2 + 3 * (i / 5));
            place(h, pos, true, DyeColor.byId(i));
            RadioBlockEntity radio = h.getBlockEntity(pos);
            radio.setColour(h.getLevel(), 2, DyeColor.BROWN);
            ItemStack pager = ModItems.PAGER.toStack();
            TunedItem.tune(pager, player, radio);
            pager.set(DataComponents.CUSTOM_NAME, Component.literal("Alarm " + i));
            player.getInventory().setItem(3 * i, pager);
            radios.add(pos);
        }
        h.startSequence().thenIdle(5).thenExecute(() -> { // what is sent to a player leaves at the end of a tick
            beeps(player);
            radios.forEach(pos -> h.setBlock(pos.above(), Blocks.REDSTONE_BLOCK));
        }).thenExecuteAfter(2, () -> {
            List<String> all = beeps(player);
            h.assertTrue(all.size() == 10 && Set.copyOf(all).size() == 10, "all ten should beep once, but there was " + all);
            radios.subList(0, 7).forEach(pos -> h.setBlock(pos.above(), Blocks.AIR));
        }).thenExecuteAfter(2, () -> {
            h.assertTrue(beeps(player).isEmpty(), "none beeps when it ends");
            NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedInEvent(player));
        }).thenExecuteAfter(2, () -> {
            List<String> left = beeps(player);
            h.assertTrue(left.size() == 3 && left.stream().allMatch(line -> line.matches("Alarm [789]")), "three still go on, but there was " + left);
            player.disconnect();
            h.getLevel().getServer().getPlayerList().remove(player);
        }).thenSucceed();
    }

    /** The names of the pagers that beeped since the last look. */
    private static List<String> beeps(ServerPlayer player) {
        List<String> names = new ArrayList<>();
        EmbeddedChannel channel = (EmbeddedChannel) player.connection.getConnection().channel();
        for (Object packet = channel.readOutbound(); packet != null; packet = channel.readOutbound()) {
            if (packet instanceof ClientboundSystemChatPacket chat && chat.content().getContents() instanceof TranslatableContents text && text.getKey().equals("message.rttc.pager.beeps")) {
                names.add(((Component) text.getArgs()[0]).getString());
            }
        }
        return names;
    }

    /** Tuned to a receiver, one click makes it give a signal for a second, and a second click later does it again. */
    @GameTest(template = EMPTY)
    public static void remoteGivesAPulse(GameTestHelper h) {
        place(h, RECEIVER, false, DyeColor.LIME);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack remote = ModItems.REMOTE.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, remote);
        remote.use(h.getLevel(), player, InteractionHand.MAIN_HAND); // tuned to nothing
        h.useBlock(RECEIVER, player);
        h.assertBlockProperty(RECEIVER, RadioBlock.SENDS, false);
        for (int start = 5; start < 60; start += 40) {
            h.runAfterDelay(start, () -> {
                h.assertBlockProperty(RECEIVER, RadioBlock.POWER, 0);
                remote.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
            });
            h.runAfterDelay(start + 10, () -> h.assertBlockProperty(RECEIVER, RadioBlock.POWER, 15));
            h.runAfterDelay(start + RadioWaves.PULSE + 5, () -> h.assertBlockProperty(RECEIVER, RadioBlock.POWER, 0));
        }
        h.runAfterDelay(75, h::succeed);
    }

    /** What the wiki says about a gate: a logic plate holds it open for five seconds after a click, and then it closes behind the car. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void remoteOpensAGate(GameTestHelper h) {
        BlockPos radio = new BlockPos(3, 2, 2), gate = radio.south(2);
        place(h, radio, false, DyeColor.PINK);
        h.setBlock(radio.south().below(), Blocks.STONE);
        h.setBlock(radio.south(), ModBlocks.LOGIC_PLATE.get().defaultBlockState().setValue(LogicPlateBlock.MODE, LogicMode.PULSE).setValue(LogicPlateBlock.TIME, 3));
        for (BlockPos pos : BlockPos.betweenClosed(gate.west(), gate.east().above(2))) {
            h.setBlock(pos, ModBlocks.SHUTTER.get());
        }
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack remote = ModItems.REMOTE.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, remote);
        h.useBlock(radio, player);
        BlockPos corner = gate.west().above(2);
        h.startSequence().thenIdle(5).thenExecute(() -> {
            h.assertBlockProperty(corner, ShutterBlock.OPEN, false);
            remote.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        }).thenIdle(10).thenExecute(() -> h.assertBlockProperty(corner, ShutterBlock.OPEN, true))
                .thenIdle(80).thenExecute(() -> h.assertBlockProperty(corner, ShutterBlock.OPEN, true))
                .thenIdle(25).thenExecute(() -> h.assertBlockProperty(corner, ShutterBlock.OPEN, false)).thenSucceed();
    }
}
