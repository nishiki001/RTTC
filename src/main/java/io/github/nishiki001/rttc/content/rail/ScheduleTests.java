package io.github.nishiki001.rttc.content.rail;

import static io.github.nishiki001.rttc.content.rail.TrainTests.cart;
import static io.github.nishiki001.rttc.content.rail.TrainTests.couple;
import static io.github.nishiki001.rttc.content.rail.TrainTests.line;
import static io.github.nishiki001.rttc.content.rail.TrainTests.locomotive;
import static io.github.nishiki001.rttc.content.rail.TrainTests.rail;
import static io.github.nishiki001.rttc.content.rail.TrainTests.special;
import static io.github.nishiki001.rttc.content.rail.TrainTests.x;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.machine.WallBoardBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Station names, schedules, and trains that find their own way. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ScheduleTests {
    private static final String EMPTY = "empty";
    private static final int Y = 2;
    /** Rails behind the portal. */
    private static final int WAY = 10;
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
        Stations.name(h.getLevel(), h.absolutePos(pos), name);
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

    /** The short way has a signal that points the other way, so it takes the long one. With both turned against it, it says so and waits. */
    @GameTest(template = EMPTY, timeoutTicks = 900)
    public static void trainObeysOneWaySignals(GameTestHelper h) {
        for (int x = 0; x < 8; x++) {
            rail(h, x, 3, RailShape.EAST_WEST);
        }
        rail(h, 2, 4, RailShape.NORTH_SOUTH);
        rail(h, 2, 5, RailShape.NORTH_EAST);
        rail(h, 3, 5, RailShape.EAST_WEST);
        rail(h, 5, 5, RailShape.EAST_WEST);
        rail(h, 6, 5, RailShape.NORTH_WEST);
        rail(h, 6, 4, RailShape.NORTH_SOUTH);
        station(h, new BlockPos(7, Y, 3), RailShape.EAST_WEST, "one way end");
        station(h, new BlockPos(0, Y, 3), RailShape.EAST_WEST, "one way start");
        BlockPos north = new BlockPos(4, Y, 3), south = new BlockPos(4, Y, 5);
        special(h, ModBlocks.SIGNAL_RAIL.get(), 4, 3, RailShape.EAST_WEST);
        special(h, ModBlocks.SIGNAL_RAIL.get(), 4, 5, RailShape.EAST_WEST);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.WRENCH.get()));
        player.setYHeadRot(90);
        h.useBlock(north, player);
        h.assertBlockProperty(north, SignalRailBlock.WAY, SignalRailBlock.Way.DOWN);
        player.setYHeadRot(EAST);
        h.useBlock(south, player);
        h.assertBlockProperty(south, SignalRailBlock.WAY, SignalRailBlock.Way.UP);
        SteamLocomotive locomotive = locomotive(h, 1.5, 3);
        locomotive.exchange(schedule(Schedule.Leave.DONE, "one way end", "one way start"));
        locomotive.start(EAST);
        boolean[] seen = new boolean[2];
        h.onEachTick(() -> {
            seen[0] |= isAt(h, locomotive, north);
            seen[1] |= isAt(h, locomotive, south);
        });
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(isAt(h, locomotive, new BlockPos(7, Y, 3)), "should get to the end, is at " + where(h, locomotive)))
                .thenExecute(() -> h.assertTrue(seen[1] && !seen[0], "by the long way"))
                .thenExecute(() -> seen[1] = false)
                .thenWaitUntil(() -> h.assertTrue(isAt(h, locomotive, new BlockPos(0, Y, 3)), "should come back, is at " + where(h, locomotive)))
                .thenExecute(() -> h.assertTrue(seen[0] && !seen[1], "by the short way"))
                .thenExecute(() -> {
                    player.setYHeadRot(90);
                    h.useBlock(south, player);
                    h.assertBlockProperty(south, SignalRailBlock.WAY, SignalRailBlock.Way.DOWN);
                })
                .thenExecuteAfter(220, () -> {
                    h.assertTrue(x(h, locomotive) < 4, "nobody lets it through, but it is at " + where(h, locomotive));
                    h.useBlock(south, player);
                    h.assertBlockProperty(south, SignalRailBlock.WAY, SignalRailBlock.Way.BOTH);
                })
                .thenWaitUntil(() -> h.assertTrue(isAt(h, locomotive, new BlockPos(7, Y, 3)), "should go now, is at " + where(h, locomotive)))
                .thenSucceed();
    }

    /** Turned with a structure, it still lets trains go where it did. */
    @GameTest(template = EMPTY)
    public static void oneWaySignalTurnsWithItsRails(GameTestHelper h) {
        for (RailShape shape : new RailShape[] {RailShape.NORTH_SOUTH, RailShape.EAST_WEST}) {
            BlockState rail = ModBlocks.SIGNAL_RAIL.get().defaultBlockState().setValue(StraightRailBlock.SHAPE, shape).setValue(SignalRailBlock.WAY, SignalRailBlock.Way.UP);
            Direction way = shape == RailShape.NORTH_SOUTH ? Direction.NORTH : Direction.EAST;
            for (Rotation rotation : Rotation.values()) {
                Direction turned = rotation.rotate(way);
                h.assertTrue(SignalRailBlock.lets(rail.rotate(rotation), turned) && !SignalRailBlock.lets(rail.rotate(rotation), turned.getOpposite()), way + " " + rotation);
            }
            for (Mirror mirror : Mirror.values()) {
                Direction mirrored = mirror.mirror(way);
                h.assertTrue(SignalRailBlock.lets(rail.mirror(mirror), mirrored) && !SignalRailBlock.lets(rail.mirror(mirror), mirrored.getOpposite()), way + " " + mirror);
            }
        }
        h.succeed();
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

    /** One that was stopped on its way doesn't keep its platform. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void stoppedTrainGivesUpPlatform(GameTestHelper h) {
        fork(h, "given up", "given up side");
        special(h, ModBlocks.SIGNAL_RAIL.get(), 5, 3, RailShape.EAST_WEST);
        AbstractMinecart inTheWay = cart(h, EntityType.CHEST_MINECART, 6.4, 3);
        SteamLocomotive locomotive = locomotive(h, 1.5, 3);
        locomotive.exchange(schedule(Schedule.Leave.SIGNAL, "given up"));
        locomotive.start(EAST);
        GlobalPos platform = GlobalPos.of(h.getLevel().dimension(), h.absolutePos(END));
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(isAt(h, locomotive, new BlockPos(5, Y, 3)) && Trains.isTaken(h.getLevel().getServer(), platform, null), "should be on its way"))
                .thenExecute(locomotive::stop)
                .thenExecuteAfter(2, () -> h.assertFalse(Trains.isTaken(h.getLevel().getServer(), platform, null), "is free for others"))
                .thenExecute(inTheWay::discard)
                .thenSucceed();
    }

    /** A cart stands on the rails behind the portal, but nobody has been there for a while: its chunk comes back before the cart does. */
    @GameTest(template = EMPTY, timeoutTicks = 3000, batch = "portal_unloaded")
    public static void trainSeesCartInUnloadedChunk(GameTestHelper h) {
        ServerLevel nether = h.getLevel().getServer().getLevel(Level.NETHER);
        BlockPos there = nether(h, nether);
        rails(nether, there.east(), WAY);
        AbstractMinecart parked = EntityType.CHEST_MINECART.create(nether);
        parked.setPos(Vec3.atBottomCenterOf(there.east()).add(0, 0.0625, 0));
        nether.addFreshEntity(parked);
        for (int x = 0; x < 6; x++) {
            rail(h, x, 3, RailShape.EAST_WEST);
        }
        portal(h.getLevel(), h.absolutePos(new BlockPos(6, Y, 3)));
        SteamLocomotive locomotive = locomotive(h, 1.5, 3);
        keep(nether, there, false);
        h.startSequence()
                .thenWaitUntil(() -> h.assertFalse(nether.areEntitiesLoaded(ChunkPos.asLong(there)), "nobody is there"))
                .thenExecute(() -> locomotive.start(EAST))
                .thenWaitUntil(() -> h.assertTrue(locomotive.isRemoved() || "not_free".equals(Trains.problem(locomotive)), "should come to the portal, " + Trains.problem(locomotive)))
                .thenExecute(() -> {
                    h.assertFalse(locomotive.isRemoved(), "should see the cart");
                    carts(nether, there).forEach(Entity::discard);
                })
                .thenWaitUntil(() -> h.assertTrue(locomotive.isRemoved(), "should go through now"))
                .thenExecute(() -> keep(nether, there, true))
                .thenWaitUntil(() -> h.assertTrue(carts(nether, there).stream().anyMatch(cart -> cart instanceof Locomotive), "should arrive")) // or it would come back later
                .thenExecute(() -> {
                    carts(nether, there).forEach(Entity::discard);
                    leave(h, nether, there);
                })
                .thenSucceed();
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

    /** Two high and two wide, in a frame, across a track to the east. */
    private static void portal(ServerLevel level, BlockPos rail) {
        for (BlockPos pos : BlockPos.betweenClosed(rail.offset(0, -1, -1), rail.offset(0, 3, 2))) {
            level.setBlock(pos, Blocks.OBSIDIAN.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        for (BlockPos pos : BlockPos.betweenClosed(rail, rail.offset(0, 2, 1))) {
            level.setBlock(pos, Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, Direction.Axis.Z), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private static void rails(ServerLevel level, BlockPos from, int length) {
        for (int i = 0; i < length; i++) {
            level.setBlock(from.offset(i, -1, 0), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
            level.setBlock(from.offset(i, 0, 0), Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.EAST_WEST), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private static List<AbstractMinecart> carts(ServerLevel level, BlockPos around) {
        return level.getEntitiesOfClass(AbstractMinecart.class, new AABB(around).inflate(WAY + 2, 4, 4));
    }

    private static void keep(ServerLevel nether, BlockPos there, boolean loaded) {
        ChunkPos.rangeClosed(new ChunkPos(there.offset(-2, 0, 0)), new ChunkPos(there.offset(WAY + 2, 0, 0))).forEach(c -> nether.setChunkForced(c.x, c.z, loaded));
    }

    /** Also takes down both portals: the next train would come home through this one, and whatever goes into the other one alone makes the game build a new one here. */
    private static void leave(GameTestHelper h, ServerLevel nether, BlockPos there) {
        keep(nether, there, false);
        for (int y = 0; y < 3; y++) {
            h.setBlock(new BlockPos(6, Y + y, 3), Blocks.AIR);
            h.setBlock(new BlockPos(6, Y + y, 4), Blocks.AIR);
            nether.setBlockAndUpdate(there.above(y), Blocks.AIR.defaultBlockState());
            nether.setBlockAndUpdate(there.above(y).south(), Blocks.AIR.defaultBlockState());
        }
    }

    /** The nether's side of a test, where vanilla looks for a portal. A closed room of stone around it, because lava may be in the rock above and burn a waiting locomotive. */
    private static BlockPos nether(GameTestHelper h, ServerLevel nether) {
        BlockPos here = h.absolutePos(new BlockPos(6, Y, 3)), there = new BlockPos(here.getX() / 8, 100, here.getZ() / 8);
        nether.getEntities((Entity) null, new AABB(there).inflate(3 * WAY), entity -> !(entity instanceof Player)).forEach(Entity::discard); // the test before was hardly two blocks away
        BoundingBox room = BoundingBox.fromCorners(there.offset(-2 * WAY, -3, -2 * WAY), there.offset(2 * WAY, 6, 2 * WAY)), inside = room.inflatedBy(-1);
        BlockPos.betweenClosedStream(room).forEach(pos -> nether.setBlock(pos, (inside.isInside(pos) ? Blocks.AIR : Blocks.STONE).defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
        portal(nether, there);
        keep(nether, there, true);
        ChunkPos.rangeClosed(new ChunkPos(there.offset(-2, 0, 0)), new ChunkPos(there.offset(WAY + 2, 0, 0))).flatMap(c -> ChunkPos.rangeClosed(c, 2)).distinct()
                .forEach(c -> nether.getChunk(c.x, c.z)); // tests run faster than chunks load
        return there;
    }

    /** All of it with its cargo, chains and passenger. Then it knows the way, and drives back and forth by its schedule. */
    @GameTest(template = EMPTY, timeoutTicks = 1200, batch = "portal_there_and_back")
    public static void trainGoesThroughPortal(GameTestHelper h) {
        ServerLevel nether = h.getLevel().getServer().getLevel(Level.NETHER);
        BlockPos there = nether(h, nether), stop = there.offset(WAY - 2, 0, 0);
        rails(nether, there.east(), WAY);
        nether.setBlock(stop, ModBlocks.STATION_RAIL.get().defaultBlockState().setValue(StraightRailBlock.SHAPE, RailShape.EAST_WEST), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        Stations.name(nether, stop, "portal there");
        for (int x = 0; x < 6; x++) {
            rail(h, x, 3, RailShape.EAST_WEST);
        }
        station(h, new BlockPos(0, Y, 3), RailShape.EAST_WEST, "portal here");
        portal(h.getLevel(), h.absolutePos(new BlockPos(6, Y, 3)));
        SteamLocomotive locomotive = locomotive(h, 4.5, 3);
        MinecartChest chest = cart(h, EntityType.CHEST_MINECART, 2.9, 3);
        chest.setItem(5, new ItemStack(Items.COBBLESTONE, 17));
        couple(h, chest);
        AbstractMinecart seat = cart(h, EntityType.MINECART, 1.3, 3);
        couple(h, seat);
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setPos(seat.position());
        player.startRiding(seat, true);
        locomotive.start(EAST);
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(carts(nether, there).size() == 3, "all three should come out, not " + carts(nether, there).size()))
                .thenExecute(() -> {
                    h.assertTrue(carts(h.getLevel(), h.absolutePos(new BlockPos(3, Y, 3))).isEmpty(), "nothing should stay here");
                    h.assertItemEntityNotPresent(Items.CHAIN, new BlockPos(3, Y, 3), 8);
                    h.assertTrue(player.level() == nether && player.getVehicle() instanceof AbstractMinecart, "the passenger should still sit in the train");
                })
                .thenWaitUntil(() -> {
                    MinecartChest arrived = (MinecartChest) carts(nether, there).stream().filter(c -> c instanceof MinecartChest).findFirst().orElseThrow();
                    h.assertTrue(arrived.getItem(5).getCount() == 17, "should keep its cargo");
                    List<AbstractMinecart> train = Trains.trainOf(arrived);
                    h.assertTrue(train.size() == 3 && train.getFirst() instanceof Locomotive, "should still be one train");
                    h.assertTrue(Math.abs(train.get(0).distanceTo(train.get(2)) - 3.2) < 0.1, "should have spread out");
                })
                .thenExecute(() -> carts(nether, there).stream().filter(c -> c instanceof Locomotive).forEach(c -> ((Locomotive) c).exchange(schedule(Schedule.Leave.DONE, "portal there", "portal here"))))
                .thenWaitUntil(() -> h.assertTrue(carts(h.getLevel(), h.absolutePos(new BlockPos(3, Y, 3))).size() == 3, "should come back, but there are "
                        + carts(nether, there).stream().map(c -> c.getType().toShortString() + " at " + c.position().subtract(Vec3.atLowerCornerOf(there)) + " " + (c instanceof Locomotive engine ? Trains.problem(engine) : "")).toList()))
                .thenWaitUntil(() -> h.assertTrue(carts(h.getLevel(), h.absolutePos(new BlockPos(3, Y, 3))).stream().anyMatch(c -> isAt(h, c, new BlockPos(0, Y, 3))), "should stop here, but there are "
                        + carts(h.getLevel(), h.absolutePos(new BlockPos(3, Y, 3))).stream().map(c -> c.getType().toShortString() + " at " + where(h, c) + (c instanceof Locomotive engine ? " " + Trains.describe(engine).getString() + " looks " + engine.heading() : "")).toList()))
                .thenWaitUntil(() -> h.assertTrue(carts(nether, there).size() == 3, "should go there again"))
                .thenExecute(() -> {
                    h.getLevel().getServer().getPlayerList().remove(player);
                    carts(nether, there).forEach(Entity::discard);
                    leave(h, nether, there);
                    Stations.name(nether, stop, "");
                })
                .thenSucceed();
    }

    /** One train has gone through and stands on the other side. A signal on this side keeps the next one back until it is gone, so they can't meet in the portal. */
    @GameTest(template = EMPTY, timeoutTicks = 900, batch = "portal_signal")
    public static void signalSeesThroughPortal(GameTestHelper h) {
        ServerLevel nether = h.getLevel().getServer().getLevel(Level.NETHER);
        BlockPos there = nether(h, nether), signal = new BlockPos(2, Y, 3);
        rails(nether, there.east(), WAY);
        nether.setBlock(there.east(5), Blocks.POWERED_RAIL.defaultBlockState().setValue(PoweredRailBlock.SHAPE, RailShape.EAST_WEST), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); // a stop
        for (int x = 0; x < 6; x++) {
            rail(h, x, 3, RailShape.EAST_WEST);
        }
        special(h, ModBlocks.SIGNAL_RAIL.get(), 2, 3, RailShape.EAST_WEST);
        portal(h.getLevel(), h.absolutePos(new BlockPos(6, Y, 3)));
        SteamLocomotive first = locomotive(h, 3.5, 3);
        first.start(EAST);
        SteamLocomotive[] second = new SteamLocomotive[1];
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(carts(nether, there).size() == 1, "the first one should go through"))
                .thenExecute(() -> {
                    second[0] = locomotive(h, 0.5, 3);
                    second[0].start(EAST);
                })
                .thenExecuteAfter(120, () -> {
                    h.assertTrue(isAt(h, second[0], signal), "should wait at the signal, is at " + where(h, second[0]));
                    h.assertBlockProperty(signal, SignalRailBlock.RED, true);
                    carts(nether, there).forEach(Entity::discard);
                })
                .thenWaitUntil(() -> h.assertTrue(carts(nether, there).size() == 1, "should go through now, is at " + where(h, second[0])))
                .thenExecute(() -> {
                    carts(nether, there).forEach(Entity::discard);
                    leave(h, nether, there);
                })
                .thenSucceed();
    }

    /** It waits before the portal while there are no rails on the other side, or a cart is in the way. */
    @GameTest(template = EMPTY, timeoutTicks = 900, batch = "portal_waits")
    public static void trainWaitsAtPortal(GameTestHelper h) {
        ServerLevel nether = h.getLevel().getServer().getLevel(Level.NETHER);
        BlockPos there = nether(h, nether);
        for (int x = 0; x < 6; x++) {
            rail(h, x, 3, RailShape.EAST_WEST);
        }
        portal(h.getLevel(), h.absolutePos(new BlockPos(6, Y, 3)));
        SteamLocomotive locomotive = locomotive(h, 3.5, 3);
        couple(h, cart(h, EntityType.CHEST_MINECART, 1.9, 3));
        locomotive.start(EAST);
        h.startSequence()
                .thenExecuteAfter(200, () -> {
                    h.assertFalse(locomotive.isRemoved(), "should wait here");
                    h.assertTrue("no_rails".equals(Trains.problem(locomotive)), "should say why, not " + Trains.problem(locomotive));
                    h.assertTrue(isAt(h, locomotive, new BlockPos(5, Y, 3)), "should stay on the rails, is at " + where(h, locomotive));
                    rails(nether, there.east(), WAY);
                    AbstractMinecart other = EntityType.MINECART.create(nether);
                    other.setPos(Vec3.atBottomCenterOf(there.east()));
                    nether.addFreshEntity(other);
                })
                .thenExecuteAfter(100, () -> {
                    h.assertTrue("not_free".equals(Trains.problem(locomotive)), "should wait for the other cart, not " + Trains.problem(locomotive));
                    carts(nether, there).forEach(Entity::discard);
                })
                .thenWaitUntil(() -> h.assertTrue(carts(nether, there).size() == 2, "should go through now"))
                .thenExecute(() -> {
                    carts(nether, there).forEach(Entity::discard);
                    leave(h, nether, there);
                })
                .thenSucceed();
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

    /** The board tells which trains with a schedule come next, when, and where they go from there. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void boardShowsWhatComes(GameTestHelper h) {
        TrainTests.line(h);
        BlockPos here = new BlockPos(7, Y, 3);
        station(h, new BlockPos(0, Y, 3), RailShape.EAST_WEST, "times one");
        station(h, here, RailShape.EAST_WEST, "times two");
        SteamLocomotive locomotive = locomotive(h, 1.5, 3);
        h.assertTrue(Timetable.read(h.getLevel(), h.absolutePos(here)).list().isEmpty(), "nothing has a schedule yet");
        locomotive.exchange(schedule(Schedule.Leave.SIGNAL, "times two", "times one"));
        locomotive.start(EAST);
        boolean[] announced = {false};
        h.onEachTick(() -> announced[0] |= Timetable.read(h.getLevel(), h.absolutePos(here)).list().equals(List.of(new Reading.Line("times one", "0:05"))));
        h.succeedWhen(() -> {
            Reading board = Timetable.read(h.getLevel(), h.absolutePos(here));
            h.assertTrue(board.list().equals(List.of(new Reading.Line("times one", "HERE"))) && board.big().equals("times two"), "should be here, but " + board);
            h.assertTrue(announced[0], "should have been announced");
            h.assertTrue(Timetable.read(h.getLevel(), h.absolutePos(new BlockPos(0, Y, 3))).list().isEmpty(), "goes there only after that");
        });
    }

    /** A train draws its line on the map, and the map knows where it is. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void mapShowsLinesAndTrains(GameTestHelper h) {
        TrainTests.line(h);
        station(h, new BlockPos(7, Y, 3), RailShape.EAST_WEST, "map one");
        MapBoardBlockEntity board = mapWall(h, 2, 1);
        SteamLocomotive locomotive = locomotive(h, 1.5, 3);
        locomotive.setColor(5);
        locomotive.start(EAST);
        long first = Tracks.square(h.absolutePos(new BlockPos(3, Y, 3))), last = Tracks.square(h.absolutePos(new BlockPos(6, Y, 3)));
        h.succeedWhen(() -> {
            List<Long> squares = new ArrayList<>();
            Tracks.of(h.getLevel()).forEach(h.getLevel().getGameTime(), (x, z, links, lines) -> squares.add(ChunkPos.asLong(x, z)));
            h.assertTrue(squares.contains(first) && squares.contains(last), "should have noted the line");
            board.turnPage(h.getLevel());
            while (!board.chart().dimension().equals(h.getLevel().dimension())) {
                board.turnPage(h.getLevel()); // other tests may have a railway elsewhere
            }
            h.assertTrue(board.chart().stations().stream().anyMatch(s -> s.name().equals("map one")), "should show the station, but has " + board.chart().stations().size() + " of " + Stations.of(h.getLevel()).all().size() + ", " + Stations.of(h.getLevel()).all().containsValue("map one"));
            RailChart fine = RailChart.draw(h.getLevel(), 1 << 20, 1 << 20, h.absolutePos(BlockPos.ZERO)); // the other tests may have made the board's cells larger than this line
            h.assertTrue(fine.lines().stream().anyMatch(line -> (line.lines() & 1 << 4) != 0), "should have a yellow line, has " + fine.lines());
            h.assertTrue(board.chart().wide() <= 2 * MapBoardBlockEntity.CELLS && board.chart().high() <= MapBoardBlockEntity.CELLS, "should fit, but " + board.chart());
            h.assertTrue(board.trains().stream().anyMatch(train -> train.dye() == 4), "should show the train");
        });
    }

    private static MapBoardBlockEntity mapWall(GameTestHelper h, int wide, int high) {
        BlockState board = ModBlocks.MAP_BOARD.get().defaultBlockState().setValue(MapBoardBlock.FACING, Direction.SOUTH);
        for (int x = 0; x < wide; x++) {
            for (int y = 0; y < high; y++) {
                h.setBlock(1 + x, Y + y, 0, Blocks.STONE);
                h.setBlock(new BlockPos(1 + x, Y + y, 1), board);
            }
        }
        return h.getBlockEntity(new BlockPos(1, Y, 1));
    }

    /** The one at the bottom left draws for all, and another one when that is gone. */
    @GameTest(template = EMPTY)
    public static void mapBoardsAreOneMap(GameTestHelper h) {
        MapBoardBlockEntity first = mapWall(h, 3, 2);
        h.runAfterDelay(5, () -> {
            h.assertTrue(new WallBoardBlock.Size(3, 2).equals(first.size()), "3 x 2, not " + first.size());
            h.assertTrue(h.<MapBoardBlockEntity>getBlockEntity(new BlockPos(2, Y + 1, 1)).size() == null, "only one draws");
            h.setBlock(new BlockPos(1, Y, 1), Blocks.AIR);
            h.runAfterDelay(5, () -> {
                h.assertTrue(new WallBoardBlock.Size(2, 2).equals(h.<MapBoardBlockEntity>getBlockEntity(new BlockPos(2, Y, 1)).size()), "the rest without what sticks out");
                h.succeed();
            });
        });
    }

    /** What no train uses any more vanishes from the map. */
    @GameTest(template = EMPTY)
    public static void oldTracksAreForgotten(GameTestHelper h) {
        Tracks tracks = new Tracks();
        long one = ChunkPos.asLong(0, 0), two = ChunkPos.asLong(1, 0), three = ChunkPos.asLong(1, 1);
        tracks.drives(one, ChunkPos.INVALID_CHUNK_POS, 3, 0);
        tracks.drives(two, one, 3, Tracks.FORGET);
        tracks.drives(three, two, 14, Tracks.FORGET);
        tracks.drives(two, three, 14, Tracks.FORGET);
        Map<Long, List<Integer>> left = new HashMap<>();
        tracks.forEach(Tracks.FORGET + 1, (x, z, links, lines) -> left.put(ChunkPos.asLong(x, z), List.of(links, lines)));
        h.assertTrue(left.equals(Map.of(two, List.of(1 << 2, 1 << 3 | 1 << 14), three, List.of(0, 1 << 14))), "only those in use, with their lines and one link to the south, not " + left);
        tracks.drives(two, three, 14, Tracks.FORGET + Tracks.FORGET / 2);
        tracks.forEach(Tracks.FORGET + Tracks.FORGET / 2, (x, z, links, lines) -> h.assertTrue(x != 1 || z != 0 || lines == 1 << 14, "a line that is gone loses its colour, has " + lines));
        h.succeed();
    }

    /** Stairs become a slope, a corner is cut, and a station stays on its line. Two lines on the same tracks are one with two colours. */
    @GameTest(template = EMPTY)
    public static void chartIsDrawnLikeAnUnderground(GameTestHelper h) {
        ServerLevel nowhere = h.getLevel().getServer().getLevel(Level.END);
        BlockPos start = new BlockPos(400000, 64, 400000);
        Tracks tracks = Tracks.of(nowhere);
        int x = ChunkPos.getX(Tracks.square(start)), z = ChunkPos.getZ(Tracks.square(start));
        long now = nowhere.getGameTime(), before = ChunkPos.INVALID_CHUNK_POS;
        // six east, then stairs to the southeast
        int[][] way = {{0, 0}, {1, 0}, {2, 0}, {3, 0}, {4, 0}, {5, 0}, {5, 1}, {6, 1}, {6, 2}, {7, 2}, {7, 3}, {8, 3}, {9, 3}, {10, 3}};
        for (int[] at : way) {
            long square = ChunkPos.asLong(x + at[0], z + at[1]);
            tracks.drives(square, before, 14, now);
            if (at[1] == 0) {
                tracks.drives(square, before, 11, now);
            }
            before = square;
        }
        RailChart chart = RailChart.draw(nowhere, 1 << 20, 1 << 20, start);
        int left = x - chart.west() / Tracks.SQUARE, top = z - chart.north() / Tracks.SQUARE;
        List<RailChart.Segment> ours = chart.lines().stream().filter(line -> line.x() >= left && line.x() <= left + 10 && line.z() >= top && line.z() <= top + 3).toList();
        h.assertTrue(chart.grain() == Tracks.SQUARE && ours.contains(new RailChart.Segment(left, top, 1, 0, 5, 1 << 14 | 1 << 11)), "both go east together, has " + ours);
        h.assertTrue(ours.stream().anyMatch(line -> line.dx() == 1 && line.dz() == 1 && line.length() >= 2 && line.lines() == 1 << 14) && ours.stream().noneMatch(line -> line.dx() == 0),
                "the stairs are a slope, has " + ours);
        h.assertTrue(RailChart.CODEC.encodeStart(NbtOps.INSTANCE, chart).flatMap(tag -> RailChart.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow().equals(chart), "arrives as it was sent");
        h.succeed();
    }

    /** To the far end of 25 km of track, laid to and fro to need fewer chunks. */
    @GameTest(template = EMPTY, batch = "very_long_way", timeoutTicks = 2000)
    public static void routeCanBeVeryLong(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        int wide = 125, rows = 200;
        BlockPos corner = h.absolutePos(new BlockPos(0, 60, 2000)), last = corner.south(2 * (rows - 1)).east(1);
        List<ChunkPos> chunks = ChunkPos.rangeClosed(new ChunkPos(corner.offset(-2, 0, -2)), new ChunkPos(corner.offset(wide + 2, 0, 2 * rows + 2))).toList();
        chunks.forEach(c -> level.setChunkForced(c.x, c.z, true));
        RouteSearch[] search = new RouteSearch[1];
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(chunks.stream().allMatch(c -> level.getChunkSource().getChunkNow(c.x, c.z) != null), "loads"))
                .thenExecute(() -> {
                    for (int row = 0; row < rows; row++) {
                        BlockPos west = corner.south(2 * row);
                        int turn = row % 2 == 0 ? wide - 1 : 0; // here on to the next one, and at the other end from the one before
                        for (int x = 0; x < wide; x++) {
                            boolean toNext = x == turn && row < rows - 1, fromLast = x == wide - 1 - turn && row > 0;
                            put(level, west.east(x), !toNext && !fromLast ? RailShape.EAST_WEST : toNext ? x == 0 ? RailShape.SOUTH_EAST : RailShape.SOUTH_WEST : x == 0 ? RailShape.NORTH_EAST : RailShape.NORTH_WEST);
                        }
                        if (row < rows - 1) {
                            put(level, west.east(turn).south(), RailShape.NORTH_SOUTH);
                        }
                    }
                    level.setBlock(last, ModBlocks.STATION_RAIL.get().defaultBlockState().setValue(StraightRailBlock.SHAPE, RailShape.EAST_WEST), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    BlockPos start = corner.east(3);
                    search[0] = new RouteSearch(new RouteSearch.Place(level, start, Direction.WEST), new RouteSearch.Place(level, start, Direction.EAST), Set.of(GlobalPos.of(level.dimension(), last)), pos -> false);
                })
                .thenWaitUntil(() -> h.assertTrue(search[0].tick(), "still looks"))
                .thenExecute(() -> {
                    BlockPos.betweenClosed(corner.below(), corner.offset(wide - 1, 0, 2 * rows - 2))
                            .forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
                    chunks.forEach(c -> level.setChunkForced(c.x, c.z, false));
                    Route route = search[0].route();
                    h.assertTrue(route != null && route.length() > 24000, "should find it, has " + route);
                }).thenSucceed();
    }

    private static void put(ServerLevel level, BlockPos pos, RailShape shape) {
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        level.setBlock(pos, Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, shape), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    /** Seven trains on a one-way ring, with four platforms of one name behind junctions, and one stop on the far side. All of them get everywhere again and again. */
    @GameTest(template = EMPTY, batch = "busy_station", timeoutTicks = 12000)
    public static void manyTrainsShareAStation(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos o = h.absolutePos(new BlockPos(0, 40, 4600));
        int wide = 72, deep = 24, trains = 7;
        List<ChunkPos> chunks = ChunkPos.rangeClosed(new ChunkPos(o.offset(-20, 0, -20)), new ChunkPos(o.offset(wide + 20, 0, deep + 20))).toList();
        chunks.forEach(c -> level.setChunkForced(c.x, c.z, true));
        List<List<AbstractMinecart>> all = new ArrayList<>();
        int[][] visits = new int[trains][2];
        boolean[][] there = new boolean[trains][2];
        double[] closest = {100};
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(chunks.stream().allMatch(c -> level.getChunkSource().getChunkNow(c.x, c.z) != null), "loads"))
                .thenExecute(() -> {
                    ring(level, o, 0, 0, wide, deep);
                    for (int i = 1; i <= 3; i++) { // the furthest track leaves first and comes back last
                        int west = 10 - 2 * i, east = 50 + 2 * i, z = 2 * i;
                        for (int side = 1; side < z; side++) {
                            put(level, o.offset(west, 0, side), RailShape.NORTH_SOUTH);
                            put(level, o.offset(east, 0, side), RailShape.NORTH_SOUTH);
                        }
                        put(level, o.offset(west, 0, z), RailShape.NORTH_EAST);
                        put(level, o.offset(east, 0, z), RailShape.NORTH_WEST);
                        for (int x = west + 1; x < east; x++) {
                            put(level, o.offset(x, 0, z), RailShape.EAST_WEST);
                        }
                    }
                    for (int i = 0; i <= 3; i++) {
                        oneWay(level, o.offset(12, 0, 2 * i), Direction.EAST);
                        oneWay(level, o.offset(46, 0, 2 * i), Direction.EAST);
                        platform(level, o.offset(42, 0, 2 * i), "busy here");
                    }
                    oneWay(level, o.offset(2, 0, 0), Direction.EAST);
                    oneWay(level, o.offset(60, 0, 0), Direction.EAST);
                    oneWay(level, o.offset(wide, 0, 12), Direction.SOUTH);
                    for (int x : new int[] {60, 46, 32, 18, 4}) {
                        oneWay(level, o.offset(x, 0, deep), Direction.WEST);
                    }
                    oneWay(level, o.offset(0, 0, 12), Direction.NORTH);
                    platform(level, o.offset(34, 0, deep), "busy there");
                    for (int i = 0; i < trains; i++) {
                        BlockPos front = i < 4 ? o.offset(36, 0, 2 * i) : o.offset(new int[] {20, 48, 62}[i - 4], 0, deep);
                        int back = i < 4 ? -1 : 1;
                        List<AbstractMinecart> train = new ArrayList<>();
                        for (int cart = 0; cart < 3; cart++) {
                            AbstractMinecart next = cart == 0 ? TrainTests.fuelled(ModEntities.LOCOMOTIVE.get().create(level)) : EntityType.CHEST_MINECART.create(level);
                            next.setPos(Vec3.atBottomCenterOf(front).add(back * 1.6 * cart, 0.0625, 0));
                            level.addFreshEntity(next);
                            train.add(next);
                        }
                        all.add(train);
                    }
                })
                .thenWaitUntil(() -> h.assertTrue(all.stream().flatMap(List::stream).allMatch(cart -> level.getEntity(cart.getUUID()) == cart), "all are there"))
                .thenExecuteAfter(5, () -> {
                    for (int i = 0; i < trains; i++) {
                        SteamLocomotive engine = (SteamLocomotive) all.get(i).getFirst();
                        for (AbstractMinecart wagon : all.get(i).subList(1, 3).reversed()) { // the last one first, which has only one neighbour
                            TrainTests.couple(h, wagon);
                        }
                        engine.exchange(schedule(Schedule.Leave.DONE, "busy here", "busy there"));
                        engine.start(i < 4 ? EAST : -EAST);
                    }
                })
                .thenExecuteAfter(5, () -> h.assertTrue(all.stream().allMatch(train -> Trains.trainOf(train.getFirst()).size() == 3), "should all have two wagons"))
                .thenExecuteFor(9000, () -> {
                    for (int i = 0; i < trains; i++) {
                        if (h.getTick() % 1000 == 0) {
                            TrainTests.fuelled((SteamLocomotive) all.get(i).getFirst());
                        }
                        BlockPos rail = all.get(i).getFirst().getCurrentRailPosition().subtract(o);
                        boolean[] now = {rail.getX() == 42 && rail.getZ() <= 6, rail.getX() == 34 && rail.getZ() == deep};
                        for (int stop = 0; stop < 2; stop++) {
                            visits[i][stop] += now[stop] && !there[i][stop] ? 1 : 0;
                            there[i][stop] = now[stop];
                        }
                        for (int other = 0; other < i; other++) {
                            for (AbstractMinecart one : all.get(i)) {
                                for (AbstractMinecart two : all.get(other)) {
                                    closest[0] = Math.min(closest[0], one.distanceTo(two));
                                }
                            }
                        }
                    }
                })
                .thenExecute(() -> {
                    all.forEach(train -> train.forEach(Entity::discard));
                    BlockPos.betweenClosed(o.offset(0, -1, 0), o.offset(wide, 0, deep)).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
                    chunks.forEach(c -> level.setChunkForced(c.x, c.z, false));
                    h.assertTrue(Stream.of(visits).allMatch(v -> v[0] >= 3 && v[1] >= 3), "all should have been everywhere three times: " + Arrays.deepToString(visits));
                    h.assertTrue(closest[0] > 1.5, "trains should not touch, but came as close as " + closest[0]);
                }).thenSucceed();
    }

    /** A single track with a loop at each end. A one-way signal behind each station sends the train round the loop, so its locomotive is always in front. */
    @GameTest(template = EMPTY, batch = "end_loops", timeoutTicks = 6000)
    public static void loopsKeepLocomotiveInFront(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        int size = 10, east = 60;
        BlockPos o = h.absolutePos(new BlockPos(0, 40, 6600)), west = o.offset(-size, 0, 0), stop = o.offset(-5, 0, size), other = o.offset(east + 5, 0, size);
        List<ChunkPos> chunks = ChunkPos.rangeClosed(new ChunkPos(o.offset(-30, 0, -20)), new ChunkPos(o.offset(east + 30, 0, 30))).toList();
        chunks.forEach(c -> level.setChunkForced(c.x, c.z, true));
        List<AbstractMinecart> train = new ArrayList<>();
        int[] stops = new int[2], pulled = new int[1], pushed = new int[1];
        double[] before = new double[1];
        boolean[] there = new boolean[2];
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(chunks.stream().allMatch(c -> level.getChunkSource().getChunkNow(c.x, c.z) != null), "loads"))
                .thenExecute(() -> {
                    ring(level, o, -size, 0, 0, size);
                    ring(level, o, east, 0, east + size, size);
                    for (int x = 0; x <= east; x++) {
                        put(level, o.east(x), RailShape.EAST_WEST);
                    }
                    oneWay(level, o.south(5), Direction.NORTH);
                    oneWay(level, o.offset(east, 0, 5), Direction.NORTH);
                    platform(level, stop, "loop west");
                    platform(level, other, "loop east");
                    for (int i = 0; i < 4; i++) {
                        AbstractMinecart cart = i == 0 ? TrainTests.fuelled(ModEntities.LOCOMOTIVE.get().create(level)) : EntityType.CHEST_MINECART.create(level);
                        cart.setPos(Vec3.atBottomCenterOf(o.east(20)).add(-1.6 * i, 0.0625, 0));
                        level.addFreshEntity(cart);
                        train.add(cart);
                    }
                })
                .thenWaitUntil(() -> h.assertTrue(train.stream().allMatch(cart -> level.getEntity(cart.getUUID()) == cart), "all are there"))
                .thenExecute(() -> {
                    train.subList(1, train.size()).reversed().forEach(cart -> couple(h, cart));
                    SteamLocomotive engine = (SteamLocomotive) train.getFirst();
                    before[0] = engine.getX();
                    engine.exchange(schedule(Schedule.Leave.DONE, "loop east", "loop west"));
                    engine.start(EAST);
                })
                .thenExecuteFor(4000, () -> {
                    AbstractMinecart engine = train.getFirst(), last = train.getLast();
                    if (h.getTick() % 1000 == 0) {
                        TrainTests.fuelled((SteamLocomotive) engine);
                    }
                    for (int i = 0; i < 2; i++) {
                        boolean now = engine.getCurrentRailPosition().equals(i == 0 ? stop : other);
                        stops[i] += now && !there[i] ? 1 : 0;
                        there[i] = now;
                    }
                    boolean onLine = train.stream().allMatch(cart -> cart.getX() > o.getX() + 2 && cart.getX() < o.getX() + east - 2 && cart.getZ() < o.getZ() + 1);
                    double way = engine.getX() - before[0];
                    before[0] = engine.getX();
                    pulled[0] += onLine && way * (engine.getX() - last.getX()) > 0 ? 1 : 0;
                    pushed[0] += onLine && way * (engine.getX() - last.getX()) < 0 ? 1 : 0;
                })
                .thenExecute(() -> {
                    train.forEach(Entity::discard);
                    BlockPos.betweenClosed(west.below(), o.offset(east + size, 0, size)).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
                    chunks.forEach(c -> level.setChunkForced(c.x, c.z, false));
                    h.assertTrue(stops[0] >= 2 && stops[1] >= 2 && pulled[0] > 300 && pushed[0] == 0, "stops " + Arrays.toString(stops) + ", pulled for " + pulled[0] + " and pushed for " + pushed[0] + " ticks, " + Trains.problem((Locomotive) train.getFirst()));
                }).thenSucceed();
    }

    private static void ring(ServerLevel level, BlockPos o, int x1, int z1, int x2, int z2) {
        for (int x = x1 + 1; x < x2; x++) {
            put(level, o.offset(x, 0, z1), RailShape.EAST_WEST);
            put(level, o.offset(x, 0, z2), RailShape.EAST_WEST);
        }
        for (int z = z1 + 1; z < z2; z++) {
            put(level, o.offset(x1, 0, z), RailShape.NORTH_SOUTH);
            put(level, o.offset(x2, 0, z), RailShape.NORTH_SOUTH);
        }
        put(level, o.offset(x1, 0, z1), RailShape.SOUTH_EAST);
        put(level, o.offset(x2, 0, z1), RailShape.SOUTH_WEST);
        put(level, o.offset(x2, 0, z2), RailShape.NORTH_WEST);
        put(level, o.offset(x1, 0, z2), RailShape.NORTH_EAST);
    }

    private static void oneWay(ServerLevel level, BlockPos pos, Direction way) {
        BlockState signal = ModBlocks.SIGNAL_RAIL.get().defaultBlockState().setValue(StraightRailBlock.SHAPE, way.getAxis() == Direction.Axis.X ? RailShape.EAST_WEST : RailShape.NORTH_SOUTH);
        for (SignalRailBlock.Way one : SignalRailBlock.Way.values()) {
            BlockState turned = signal.setValue(SignalRailBlock.WAY, one);
            if (SignalRailBlock.lets(turned, way) && !SignalRailBlock.lets(turned, way.getOpposite())) {
                level.setBlock(pos, turned, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    private static void platform(ServerLevel level, BlockPos pos, String name) {
        level.setBlock(pos, ModBlocks.STATION_RAIL.get().defaultBlockState().setValue(StraightRailBlock.SHAPE, RailShape.EAST_WEST), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        Stations.name(level, pos, name);
    }

    /** Somebody looks at it from close up, turns the page and goes away. */
    @GameTest(template = EMPTY)
    public static void mapOpensOnTheScreen(GameTestHelper h) {
        MapBoardBlockEntity board = mapWall(h, 2, 1);
        station(h, new BlockPos(7, Y, 3), RailShape.EAST_WEST, "screen one");
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(h.absolutePos(new BlockPos(2, Y, 3))));
        MapMenu menu = new MapMenu(1, player.getInventory(), board);
        h.runAfterDelay(5, () -> {
            h.assertTrue(menu.stillValid(player) && menu.clickMenuButton(player, MapMenu.TURN) && !menu.clickMenuButton(player, 7), "one button");
            while (board.shown(h.getLevel()) != h.getLevel()) {
                menu.clickMenuButton(player, MapMenu.TURN);
            }
            player.setPos(player.position().add(0, 0, 40));
            h.assertFalse(menu.stillValid(player), "closes when one goes away");
            h.succeed();
        });
    }

    /** Four in a carriage, and each keeps the own seat. */
    @GameTest(template = EMPTY, timeoutTicks = 600, batch = "portal_carriage")
    public static void fourGoThroughPortal(GameTestHelper h) {
        ServerLevel nether = h.getLevel().getServer().getLevel(Level.NETHER);
        BlockPos there = nether(h, nether);
        rails(nether, there.east(), WAY);
        nether.setBlock(there.east(5), Blocks.POWERED_RAIL.defaultBlockState().setValue(PoweredRailBlock.SHAPE, RailShape.EAST_WEST), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); // a stop
        for (int x = 0; x < 6; x++) {
            rail(h, x, 3, RailShape.EAST_WEST);
        }
        portal(h.getLevel(), h.absolutePos(new BlockPos(6, Y, 3)));
        SteamLocomotive locomotive = locomotive(h, 4.5, 3);
        PassengerCarriage carriage = cart(h, ModEntities.PASSENGER_CARRIAGE.get(), 2.9, 3);
        couple(h, carriage);
        List<ServerPlayer> players = new ArrayList<>();
        for (int i = 0; i < PassengerCarriage.SEATS; i++) {
            ServerPlayer player = h.makeMockServerPlayerInLevel();
            players.add(player);
            player.setPos(carriage.position());
            player.startRiding(carriage, true);
        }
        locomotive.start(EAST);
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(carts(nether, there).size() == 2, "both should come out, not " + carts(nether, there).size()))
                .thenIdle(5)
                .thenExecute(() -> {
                    AbstractMinecart arrived = carts(nether, there).stream().filter(c -> c instanceof PassengerCarriage).findFirst().orElseThrow();
                    List<UUID> seated = arrived.getPassengers().stream().map(Entity::getUUID).toList();
                    boolean same = seated.equals(players.stream().map(Entity::getUUID).toList());
                    players.forEach(player -> h.getLevel().getServer().getPlayerList().remove(player));
                    carts(nether, there).forEach(Entity::discard);
                    leave(h, nether, there);
                    h.assertTrue(same, "all four in their seats, but " + seated.size());
                })
                .thenSucceed();
    }
}
