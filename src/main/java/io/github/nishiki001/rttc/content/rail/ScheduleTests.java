package io.github.nishiki001.rttc.content.rail;

import static io.github.nishiki001.rttc.content.rail.TrainTests.cart;
import static io.github.nishiki001.rttc.content.rail.TrainTests.couple;
import static io.github.nishiki001.rttc.content.rail.TrainTests.line;
import static io.github.nishiki001.rttc.content.rail.TrainTests.locomotive;
import static io.github.nishiki001.rttc.content.rail.TrainTests.rail;
import static io.github.nishiki001.rttc.content.rail.TrainTests.special;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.EnumSet;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Station names, schedules, and trains that find their own way. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ScheduleTests {
    private static final String EMPTY = "empty";
    private static final int Y = 2;
    private static final float EAST = -90;
    private static final BlockPos END = new BlockPos(7, Y, 3), SIDE = new BlockPos(4, Y, 6);

    private ScheduleTests() {}

    /** From west to east, with a branch to the south in the middle, and a station at the end of both. Names are for one test only. */
    private static void fork(GameTestHelper h, String end, String side) {
        line(h);
        rail(h, 4, 4, RailShape.NORTH_SOUTH);
        rail(h, 4, 5, RailShape.NORTH_SOUTH);
        station(h, END, RailShape.EAST_WEST, end);
        station(h, SIDE, RailShape.NORTH_SOUTH, side);
    }

    private static void station(GameTestHelper h, BlockPos pos, RailShape shape, String name) {
        special(h, ModBlocks.STATION_RAIL.get(), pos.getX(), pos.getZ(), shape);
        Stations.of(h.getLevel()).name(h.absolutePos(pos), name);
    }

    private static ItemStack schedule(Schedule.Leave leave, String... stations) {
        ItemStack stack = new ItemStack(ModItems.TRAIN_SCHEDULE.get());
        stack.set(ModDataComponents.SCHEDULE, new Schedule(Stream.of(stations).map(name -> new Schedule.Stop(name, leave)).toList()));
        return stack;
    }

    private static boolean isAt(GameTestHelper h, AbstractMinecart cart, BlockPos pos) {
        return cart.getCurrentRailPosition().equals(h.absolutePos(pos));
    }

    private static String where(GameTestHelper h, AbstractMinecart cart) {
        return h.relativePos(cart.blockPosition()).toShortString();
    }

    /** Into the branch, then back out of it and on to the other end. The junction is set for it both times. */
    @GameTest(template = EMPTY, timeoutTicks = 600)
    public static void trainFindsItsWay(GameTestHelper h) {
        fork(h, "way end", "way side");
        SteamLocomotive locomotive = locomotive(h, 1.5, 3);
        locomotive.exchange(schedule(Schedule.Leave.DONE, "way side", "way end"));
        locomotive.start(EAST);
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(isAt(h, locomotive, SIDE), "should go into the branch, is at " + where(h, locomotive)))
                .thenWaitUntil(() -> h.assertTrue(isAt(h, locomotive, END), "should go to the other end, is at " + where(h, locomotive)))
                .thenWaitUntil(() -> h.assertTrue(isAt(h, locomotive, SIDE), "should start again, is at " + where(h, locomotive)))
                .thenSucceed();
    }

    /** Another cart is behind it, and the station lies behind both. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void trainTurnsRoundForStation(GameTestHelper h) {
        line(h);
        station(h, new BlockPos(0, Y, 3), RailShape.EAST_WEST, "round west");
        SteamLocomotive locomotive = locomotive(h, 5.5, 3);
        couple(h, cart(h, EntityType.CHEST_MINECART, 3.9, 3));
        locomotive.exchange(schedule(Schedule.Leave.SIGNAL, "round west"));
        locomotive.start(EAST);
        h.succeedWhen(() -> h.assertTrue(locomotive.getX() < h.absolutePos(new BlockPos(3, Y, 3)).getX(), "should push the cart west, is at " + where(h, locomotive)));
    }

    /** It drives through a station that isn't its stop, and waits at its own until redstone comes. */
    @GameTest(template = EMPTY, timeoutTicks = 500)
    public static void trainPassesOtherStations(GameTestHelper h) {
        line(h);
        station(h, new BlockPos(3, Y, 3), RailShape.EAST_WEST, "pass this");
        station(h, new BlockPos(6, Y, 3), RailShape.EAST_WEST, "pass stop");
        station(h, new BlockPos(0, Y, 3), RailShape.EAST_WEST, "pass back");
        SteamLocomotive locomotive = locomotive(h, 1.5, 3);
        locomotive.exchange(schedule(Schedule.Leave.SIGNAL, "pass stop", "pass back"));
        locomotive.start(EAST);
        h.startSequence()
                .thenExecuteAfter(75, () -> h.assertTrue(isAt(h, locomotive, new BlockPos(6, Y, 3)), "should have passed the first one, is at " + where(h, locomotive)))
                .thenExecuteAfter(150, () -> {
                    h.assertTrue(isAt(h, locomotive, new BlockPos(6, Y, 3)), "should wait for redstone, is at " + where(h, locomotive));
                    h.setBlock(new BlockPos(6, Y, 4), Blocks.REDSTONE_BLOCK);
                })
                .thenWaitUntil(() -> h.assertTrue(isAt(h, locomotive, new BlockPos(0, Y, 3)), "should have gone back, is at " + where(h, locomotive)))
                .thenSucceed();
    }

    /** It stays where it is while there is no way, and goes as soon as there is one. */
    @GameTest(template = EMPTY, timeoutTicks = 700)
    public static void trainWaitsForWay(GameTestHelper h) {
        fork(h, "gap end", "gap side");
        h.setBlock(new BlockPos(4, Y, 5), Blocks.AIR);
        SteamLocomotive locomotive = locomotive(h, 1.5, 3);
        double start = locomotive.getX();
        locomotive.exchange(schedule(Schedule.Leave.DONE, "gap side"));
        locomotive.start(EAST);
        h.startSequence()
                .thenExecuteAfter(100, () -> {
                    h.assertTrue(Math.abs(locomotive.getX() - start) < 0.5, "should not move, is at " + where(h, locomotive));
                    rail(h, 4, 5, RailShape.NORTH_SOUTH);
                })
                .thenWaitUntil(() -> h.assertTrue(isAt(h, locomotive, SIDE), "should go now, is at " + where(h, locomotive)))
                .thenSucceed();
    }

    /** Two platforms with one name: a train stands on the nearer one. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void trainTakesFreePlatform(GameTestHelper h) {
        fork(h, "platform", "platform");
        locomotive(h, 7.5, 3);
        SteamLocomotive locomotive = locomotive(h, 1.5, 3);
        locomotive.exchange(schedule(Schedule.Leave.SIGNAL, "platform"));
        locomotive.start(EAST);
        h.succeedWhen(() -> h.assertTrue(isAt(h, locomotive, SIDE), "should take the free one, is at " + where(h, locomotive)));
    }

    /** Full means every slot, and a locomotive's own fuel doesn't count. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void trainWaitsUntilFull(GameTestHelper h) {
        line(h);
        station(h, new BlockPos(5, Y, 3), RailShape.EAST_WEST, "full here");
        station(h, new BlockPos(1, Y, 3), RailShape.EAST_WEST, "full there");
        SteamLocomotive locomotive = locomotive(h, 3.5, 3);
        MinecartChest chest = cart(h, EntityType.CHEST_MINECART, 1.9, 3);
        couple(h, chest);
        chest.setItem(0, new ItemStack(Items.COBBLESTONE, 64));
        locomotive.exchange(schedule(Schedule.Leave.FULL, "full here", "full there"));
        locomotive.start(EAST);
        h.startSequence()
                .thenExecuteAfter(200, () -> {
                    h.assertTrue(isAt(h, locomotive, new BlockPos(5, Y, 3)), "should wait for more, is at " + where(h, locomotive));
                    for (int slot = 0; slot < chest.getContainerSize(); slot++) {
                        chest.setItem(slot, new ItemStack(Items.COBBLESTONE, 64));
                    }
                })
                .thenWaitUntil(() -> h.assertTrue(locomotive.nextStop().station().equals("full there"), "should be done here"))
                .thenSucceed();
    }

    /** Two tracks side by side are not a junction, three rails that lead to a fourth are. */
    @GameTest(template = EMPTY)
    public static void doubleTrackIsNoJunction(GameTestHelper h) {
        fork(h, "", "");
        for (int x = 0; x < 8; x++) {
            rail(h, x, 2, RailShape.EAST_WEST);
        }
        h.assertTrue(Rails.junction(h.getLevel(), h.absolutePos(new BlockPos(2, Y, 3))).isEmpty(), "just two tracks");
        BlockPos fork = h.absolutePos(new BlockPos(4, Y, 3));
        h.assertTrue(Rails.junction(h.getLevel(), fork).equals(EnumSet.of(Direction.WEST, Direction.EAST, Direction.SOUTH)), "should be a junction of three");
        Rails.set(h.getLevel(), fork, Direction.SOUTH, Direction.WEST);
        h.assertTrue(Rails.shape(h.getLevel(), fork) == RailShape.SOUTH_WEST, "should be set");
        h.assertTrue(Rails.junction(h.getLevel(), fork).size() == 3, "still the same junction");
        h.succeed();
    }

    /** By hand: in, another one in, out with the wrench. It is saved, and falls out when the locomotive breaks. */
    @GameTest(template = EMPTY)
    public static void scheduleGoesInAndOut(GameTestHelper h) {
        line(h);
        SteamLocomotive locomotive = locomotive(h, 3.5, 3);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, schedule(Schedule.Leave.DONE, "hand a"));
        locomotive.interact(player, InteractionHand.MAIN_HAND);
        h.assertTrue(player.getMainHandItem().isEmpty() && locomotive.nextStop().station().equals("hand a"), "should be in");
        player.setItemInHand(InteractionHand.MAIN_HAND, schedule(Schedule.Leave.DONE, "hand b", "hand c"));
        locomotive.interact(player, InteractionHand.MAIN_HAND);
        h.assertTrue(player.getInventory().countItem(ModItems.TRAIN_SCHEDULE.get()) == 1, "should give the old one back");
        locomotive.goOn();
        CompoundTag tag = locomotive.saveWithoutId(new CompoundTag());
        SteamLocomotive loaded = new SteamLocomotive(ModEntities.LOCOMOTIVE.get(), h.getLevel());
        loaded.load(tag);
        h.assertTrue(loaded.nextStop().station().equals("hand c"), "should be saved, with the stop");
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.WRENCH.get()));
        locomotive.interact(player, InteractionHand.MAIN_HAND);
        h.assertTrue(locomotive.nextStop() == null && player.getInventory().countItem(ModItems.TRAIN_SCHEDULE.get()) == 1, "the wrench should take it out");
        locomotive.exchange(schedule(Schedule.Leave.DONE, "hand d"));
        locomotive.kill();
        h.assertItemEntityCountIs(ModItems.TRAIN_SCHEDULE.get(), new BlockPos(3, Y, 3), 3, 1);
        h.succeed();
    }

    /** A name tag gives the name, and it goes with the rail. */
    @GameTest(template = EMPTY)
    public static void nameTagNamesStation(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, Y, 3);
        special(h, ModBlocks.STATION_RAIL.get(), 3, 3, RailShape.EAST_WEST);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack tag = new ItemStack(Items.NAME_TAG);
        tag.set(DataComponents.CUSTOM_NAME, Component.literal("  A name that is much too long for a station  "));
        player.setItemInHand(InteractionHand.MAIN_HAND, tag);
        h.useBlock(pos, player);
        Stations stations = Stations.of(h.getLevel());
        String name = stations.name(h.absolutePos(pos));
        h.assertTrue(name != null && name.startsWith("A name") && name.length() <= Stations.LONGEST, "should be named, is " + name);
        h.assertTrue(Stations.all(h.getLevel().getServer()).contains(name), "should be in the list");
        CompoundTag saved = stations.save(new CompoundTag(), h.getLevel().registryAccess());
        h.assertTrue(name.equals(Stations.load(saved, h.getLevel().registryAccess()).name(h.absolutePos(pos))), "should be saved");
        h.setBlock(pos, Blocks.AIR);
        h.assertTrue(stations.name(h.absolutePos(pos)) == null, "should be gone with the rail");
        h.succeed();
    }

    /** Only what is in the hand is written, and only what makes sense. */
    @GameTest(template = EMPTY)
    public static void scheduleIsWritten(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = new ItemStack(ModItems.TRAIN_SCHEDULE.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        ScheduleMenu menu = new ScheduleMenu(1, player.getInventory(), stack, List.of("a"), Schedule.NONE);
        Schedule schedule = new Schedule(List.of(new Schedule.Stop("a", Schedule.Leave.FULL)));
        menu.write(schedule);
        menu.write(new Schedule(List.of(new Schedule.Stop(" ", Schedule.Leave.FULL))));
        h.assertTrue(schedule.equals(stack.get(ModDataComponents.SCHEDULE)), "should say what was written first");
        h.assertTrue(menu.stillValid(player), "still in the hand");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        h.assertFalse(menu.stillValid(player), "not in the hand any more");
        h.succeed();
    }
}
