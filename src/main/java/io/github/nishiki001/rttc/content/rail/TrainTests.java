package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.ServerSettings;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.entity.player.Player;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.pipe.ActuatorBlock;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ForcedChunksSavedData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class TrainTests {
    private static final String EMPTY = "empty";
    private static final int Y = 2, LONG = 160;
    private static final float EAST = -90, WEST = 90;

    private TrainTests() {}

    static void rail(GameTestHelper h, int x, int z, RailShape shape) {
        BlockPos pos = new BlockPos(x, Y, z);
        h.setBlock(pos.below(), Blocks.STONE);
        h.getLevel().setBlock(h.absolutePos(pos), Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, shape), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    /** From 0 to 7 along x. */
    static void line(GameTestHelper h) {
        for (int x = 0; x < 8; x++) {
            rail(h, x, 3, RailShape.EAST_WEST);
        }
    }

    static void special(GameTestHelper h, Block rail, int x, int z, RailShape shape) {
        BlockPos pos = new BlockPos(x, Y, z);
        h.setBlock(pos.below(), Blocks.STONE);
        h.getLevel().setBlock(h.absolutePos(pos), rail.defaultBlockState().setValue(StraightRailBlock.SHAPE, shape), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private static void loop(GameTestHelper h, boolean steel) {
        for (int i = 1; i < 6; i++) {
            for (int side : new int[] {0, 6}) {
                if (steel) {
                    special(h, ModBlocks.STEEL_RAIL.get(), i, side, RailShape.EAST_WEST);
                    special(h, ModBlocks.STEEL_RAIL.get(), side, i, RailShape.NORTH_SOUTH);
                } else {
                    rail(h, i, side, RailShape.EAST_WEST);
                    rail(h, side, i, RailShape.NORTH_SOUTH);
                }
            }
        }
        rail(h, 0, 0, RailShape.SOUTH_EAST);
        rail(h, 6, 0, RailShape.SOUTH_WEST);
        rail(h, 6, 6, RailShape.NORTH_WEST);
        rail(h, 0, 6, RailShape.NORTH_EAST);
    }

    static <T extends AbstractMinecart> T cart(GameTestHelper h, EntityType<T> type, double x, int z) {
        T cart = type.create(h.getLevel());
        cart.setPos(h.absoluteVec(new Vec3(x, Y + 0.0625, z + 0.5)));
        h.getLevel().addFreshEntity(cart);
        return cart;
    }

    static SteamLocomotive locomotive(GameTestHelper h, double x, int z) {
        return fuelled(cart(h, ModEntities.LOCOMOTIVE.get(), x, z));
    }

    static <T extends SteamLocomotive> T fuelled(T locomotive) {
        locomotive.fuel.insertItem(0, new ItemStack(Items.COAL, 5), false);
        locomotive.water.fill(new FluidStack(Fluids.WATER, 4000), IFluidHandler.FluidAction.EXECUTE);
        return locomotive;
    }

    static void couple(GameTestHelper h, AbstractMinecart cart) {
        String problem = Trains.in(h.getLevel()).couple(cart);
        h.assertTrue(problem == null, "should couple, but " + problem);
    }

    static double x(GameTestHelper h, Entity entity) {
        return entity.getX() - h.absolutePos(BlockPos.ZERO).getX();
    }

    /** A fast one goes round a corner in one tick. Its front must still look the way it did, whichever way the corner goes and wherever it stood. */
    @GameTest(template = EMPTY)
    public static void frontStaysInFrontAtRightAngles(GameTestHelper h) {
        SteamLocomotive engine = locomotive(h, 3.5, 3);
        for (Direction before : Direction.Plane.HORIZONTAL) {
            for (Direction way : new Direction[] {before, before.getClockWise(), before.getCounterClockWise()}) {
                for (int front : new int[] {1, -1}) {
                    Vec3 was = Vec3.atLowerCornerOf(before.getNormal()), is = Vec3.atLowerCornerOf(way.getNormal());
                    engine.turn(was.scale(front));
                    h.assertTrue(engine.follow(was, is).dot(is) * front > 0.99 && engine.heading().dot(is) * front > 0.99, "from " + before + " to " + way + ", front " + front);
                }
            }
        }
        h.succeed();
    }

    /** Around four corners again and again, without losing or pushing anybody. */
    @GameTest(template = EMPTY, timeoutTicks = 260)
    public static void staysTogetherInCurves(GameTestHelper h) {
        rounds(h, false);
    }

    /** Twice as fast on the straight parts, and still not off the rails. */
    @GameTest(template = EMPTY, timeoutTicks = 260)
    public static void staysOnSteelRails(GameTestHelper h) {
        rounds(h, true);
    }

    /** Half as fast again, with no water, also through the corners. */
    @GameTest(template = EMPTY, timeoutTicks = 260)
    public static void dieselIsFaster(GameTestHelper h) {
        loop(h, false);
        rounds(h, diesel(h, 5, 0), 95, 160);
    }

    /** Never more than a block in a tick, even on steel rails, or it would miss the station. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void dieselStopsInStations(GameTestHelper h) {
        loop(h, true);
        special(h, ModBlocks.STATION_RAIL.get(), 3, 6, RailShape.EAST_WEST);
        DieselLocomotive locomotive = diesel(h, 5, 0);
        locomotive.start(EAST);
        h.runAfterDelay(80, () -> {
            h.assertTrue(locomotive.blockPosition().equals(h.absolutePos(new BlockPos(3, Y, 6))), "should wait in the station, is at " + locomotive.position().subtract(h.absoluteVec(Vec3.ZERO)));
            h.succeed();
        });
    }

    /** Without diesel it stays where it is, and takes nothing else. */
    @GameTest(template = EMPTY)
    public static void dieselNeedsDiesel(GameTestHelper h) {
        line(h);
        DieselLocomotive locomotive = cart(h, ModEntities.DIESEL_LOCOMOTIVE.get(), 3, 3);
        h.assertTrue(locomotive.diesel.fill(new FluidStack(ModFluids.OIL.source, 1000), IFluidHandler.FluidAction.EXECUTE) == 0, "shouldn't take oil");
        locomotive.start(EAST);
        h.runAfterDelay(20, () -> {
            h.assertTrue(Math.abs(x(h, locomotive) - 3) < 0.1, "should stay, is at " + x(h, locomotive));
            h.succeed();
        });
    }

    static DieselLocomotive diesel(GameTestHelper h, double x, int z) {
        DieselLocomotive locomotive = cart(h, ModEntities.DIESEL_LOCOMOTIVE.get(), x, z);
        locomotive.diesel.fill(new FluidStack(ModFluids.DIESEL.source, 1000), IFluidHandler.FluidAction.EXECUTE);
        return locomotive;
    }

    private static void rounds(GameTestHelper h, boolean steel) {
        loop(h, steel);
        rounds(h, locomotive(h, 5, 0), steel ? 90 : 60, steel ? 240 : 100);
    }

    private static void rounds(GameTestHelper h, Locomotive locomotive, int least, int most) {
        List<AbstractMinecart> carts = new ArrayList<>(List.of(locomotive));
        for (double x : new double[] {3.4, 1.8, 0.9}) {
            carts.add(x == 1.8 ? cart(h, EntityType.MINECART, x, 0) : cart(h, EntityType.CHEST_MINECART, x, 0));
            couple(h, carts.getLast());
        }
        locomotive.start(EAST);
        double[] driven = {0};
        Vec3[] last = {locomotive.position()};
        h.onEachTick(() -> {
            driven[0] += locomotive.position().distanceTo(last[0]);
            last[0] = locomotive.position();
            if (h.getTick() < 60) {
                return; // until they have closed up
            }
            for (int i = 0; i < carts.size(); i++) {
                AbstractMinecart cart = carts.get(i);
                h.assertTrue(BaseRailBlock.isRail(cart.level(), cart.blockPosition()), "cart " + i + " should be on the rails, is at " + cart.position());
                double distance = i == 0 ? 1.5 : cart.position().distanceTo(carts.get(i - 1).position());
                h.assertTrue(distance > 1.1 && distance < 1.65, "cart " + i + " is " + distance + " behind");
            }
        });
        h.runAfterDelay(240, () -> {
            h.assertTrue(driven[0] > least && driven[0] < most, "should have driven several rounds, but drove " + driven[0]);
            h.succeed();
        });
    }

    /** A powered rail without power is a stop for the whole train, and power lets it go on. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void stopsAtSignals(GameTestHelper h) {
        line(h);
        BlockPos signal = new BlockPos(5, Y, 3);
        h.setBlock(signal, Blocks.POWERED_RAIL.defaultBlockState().setValue(PoweredRailBlock.SHAPE, RailShape.EAST_WEST));
        SteamLocomotive locomotive = locomotive(h, 2, 3);
        AbstractMinecart cart = cart(h, EntityType.CHEST_MINECART, 0.7, 3);
        couple(h, cart);
        locomotive.start(EAST);
        h.runAfterDelay(80, () -> {
            h.assertTrue(locomotive.blockPosition().equals(h.absolutePos(signal)), "should wait at the signal, is at " + x(h, locomotive));
            double before = locomotive.getX();
            h.runAfterDelay(10, () -> {
                h.assertTrue(locomotive.getX() - before < 0.01, "should stand still");
                h.setBlock(signal.below(), Blocks.REDSTONE_BLOCK);
                h.runAfterDelay(20, () -> {
                    h.assertTrue(x(h, locomotive) > 6, "should go on, is at " + x(h, locomotive));
                    h.succeed();
                });
            });
        });
    }

    /** Waits while something is loaded, then goes back, because the rails end behind the station. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void waitsInStation(GameTestHelper h) {
        line(h);
        h.setBlock(new BlockPos(7, Y, 3), Blocks.AIR);
        special(h, ModBlocks.STATION_RAIL.get(), 6, 3, RailShape.EAST_WEST);
        SteamLocomotive locomotive = locomotive(h, 3, 3);
        MinecartChest chest = cart(h, EntityType.CHEST_MINECART, 1.4, 3);
        couple(h, chest);
        locomotive.start(EAST);
        h.runAfterDelay(60, () -> {
            h.assertTrue(locomotive.getX() > h.absolutePos(new BlockPos(6, Y, 3)).getX(), "should be in the station, is at " + x(h, locomotive));
            chest.setItem(0, new ItemStack(Items.COBBLESTONE));
            h.runAfterDelay(80, () -> {
                h.assertTrue(x(h, locomotive) > 6, "something was loaded, so it should wait longer");
                h.runAfterDelay(80, () -> {
                    h.assertTrue(x(h, locomotive) < 4, "should go back where it came from, is at " + x(h, locomotive));
                    h.succeed();
                });
            });
        });
    }

    /** Carts alone wait too, and get a push afterwards. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void stationPushesCarts(GameTestHelper h) {
        line(h);
        special(h, ModBlocks.STATION_RAIL.get(), 4, 3, RailShape.EAST_WEST);
        MinecartChest first = cart(h, EntityType.CHEST_MINECART, 3.4, 3), second = cart(h, EntityType.CHEST_MINECART, 1.8, 3);
        couple(h, second);
        h.runAfterDelay(2, () -> first.setDeltaMovement(0.2, 0, 0));
        h.runAfterDelay(60, () -> h.assertTrue(first.blockPosition().equals(h.absolutePos(new BlockPos(4, Y, 3))), "should wait, is at " + x(h, first)));
        h.runAfterDelay(150, () -> {
            h.assertTrue(x(h, first) > 5.2, "should have been pushed off, is at " + x(h, first));
            h.succeed();
        });
    }

    /** One train is on the stretch behind the signal, and another wants to go there. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void signalHoldsSecondTrain(GameTestHelper h) {
        line(h);
        special(h, ModBlocks.SIGNAL_RAIL.get(), 2, 3, RailShape.EAST_WEST);
        SteamLocomotive ahead = locomotive(h, 6, 3), second = locomotive(h, 0.7, 3);
        BlockPos signal = new BlockPos(2, Y, 3);
        second.start(EAST);
        h.runAfterDelay(60, () -> {
            h.assertTrue(second.blockPosition().equals(h.absolutePos(signal)), "should wait at the signal, is at " + x(h, second));
            h.assertBlockProperty(signal, SignalRailBlock.RED, true);
            ahead.discard();
        });
        h.runAfterDelay(100, () -> {
            h.assertTrue(x(h, second) > 3.5, "should go on, is at " + x(h, second));
            h.assertBlockProperty(signal, SignalRailBlock.RED, false);
            Signals signals = Signals.of(h.getLevel());
            h.assertTrue(signals.entered(second) != null, "the stretch should be taken");
            Signals loaded = Signals.load(signals.save(new CompoundTag(), h.getLevel().registryAccess()), h.getLevel().registryAccess());
            h.assertTrue(signals.entered(second).equals(loaded.entered(second)), "should be saved");
            second.discard();
            h.assertTrue(signals.entered(second) == null, "should be free again");
            h.succeed();
        });
    }

    /** What isn't on the stretch, or not connected with it, doesn't count. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void signalLooksOnlyAtItsStretch(GameTestHelper h) {
        line(h);
        special(h, ModBlocks.SIGNAL_RAIL.get(), 2, 3, RailShape.EAST_WEST);
        special(h, ModBlocks.SIGNAL_RAIL.get(), 5, 3, RailShape.EAST_WEST);
        for (int x = 0; x < 8; x++) {
            rail(h, x, 4, RailShape.EAST_WEST);
        }
        locomotive(h, 6.8, 3);
        locomotive(h, 4, 4);
        SteamLocomotive locomotive = locomotive(h, 0.7, 3);
        locomotive.start(EAST);
        h.runAfterDelay(80, () -> {
            h.assertTrue(locomotive.blockPosition().equals(h.absolutePos(new BlockPos(5, Y, 3))), "should wait only at the second one, is at " + x(h, locomotive));
            h.succeed();
        });
    }

    /** A fast one never catches up with a slow one on the same loop, and both get round. */
    @GameTest(template = EMPTY, timeoutTicks = 600)
    public static void signalsKeepTrainsApart(GameTestHelper h) {
        loop(h, false);
        special(h, ModBlocks.SIGNAL_RAIL.get(), 3, 0, RailShape.EAST_WEST);
        special(h, ModBlocks.SIGNAL_RAIL.get(), 6, 4, RailShape.NORTH_SOUTH);
        special(h, ModBlocks.SIGNAL_RAIL.get(), 1, 6, RailShape.EAST_WEST);
        SteamLocomotive slow = locomotive(h, 5, 0);
        DieselLocomotive fast = diesel(h, 1.5, 0);
        slow.start(EAST);
        fast.start(EAST);
        int[] rounds = new int[4]; // how often each has come to the north side and has been on the south side
        double middle = h.absolutePos(new BlockPos(0, Y, 3)).getZ() + 0.5;
        h.onEachTick(() -> {
            h.assertTrue(slow.distanceTo(fast) > 1.5, "too close: " + slow.distanceTo(fast));
            for (int i = 0; i < 2; i++) {
                double z = (i == 0 ? slow : fast).getZ() - middle;
                if (z > 2.5) {
                    rounds[i + 2] = 1;
                } else if (z < -2.5 && rounds[i + 2] == 1) {
                    rounds[i + 2] = 0;
                    rounds[i]++;
                }
            }
        });
        h.runAfterDelay(500, () -> {
            h.assertTrue(rounds[0] >= 3 && rounds[1] >= 3, "rounds: " + rounds[0] + " and " + rounds[1]);
            h.succeed();
        });
    }

    /** Two that want to go to the same place at the same time. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void signalLetsOneIn(GameTestHelper h) {
        line(h);
        special(h, ModBlocks.SIGNAL_RAIL.get(), 1, 3, RailShape.EAST_WEST);
        special(h, ModBlocks.SIGNAL_RAIL.get(), 6, 3, RailShape.EAST_WEST);
        SteamLocomotive east = locomotive(h, 0.6, 3), west = locomotive(h, 7.4, 3);
        east.start(EAST);
        west.start(WEST);
        h.runAfterDelay(25, () -> {
            boolean first = x(h, east) > 2, second = x(h, west) < 6;
            h.assertTrue(first != second, "only one should go: " + x(h, east) + " and " + x(h, west));
            h.succeed();
        });
    }

    /** Nobody has ever been on a long stretch, and its middle isn't loaded. Still only one of two trains at its ends may go. */
    @GameTest(template = EMPTY, timeoutTicks = 1200, batch = "long_stretch")
    public static void signalKnowsLongStretch(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos west = h.absolutePos(new BlockPos(0, 40, 0)).offset(0, 0, 200), east = west.east(LONG), middle = west.east(LONG / 2);
        List<ChunkPos> ends = longLine(level, west);
        SteamLocomotive[] trains = new SteamLocomotive[2];
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(level.getChunkSource().getChunkNow(middle.getX() >> 4, middle.getZ() >> 4) == null, "the middle should not be loaded"))
                .thenExecute(() -> {
                    for (int i = 0; i < 2; i++) {
                        trains[i] = fuelled(ModEntities.LOCOMOTIVE.get().create(level));
                        trains[i].setPos(Vec3.atBottomCenterOf(i == 0 ? west : east).add(0, 0.0625, 0));
                        level.addFreshEntity(trains[i]);
                    }
                })
                .thenExecuteAfter(5, () -> {
                    trains[0].start(EAST);
                    trains[1].start(WEST);
                })
                .thenWaitUntil(() -> h.assertTrue(trains[0].getX() > west.getX() + 8 || trains[1].getX() < east.getX() - 8, "one should go"))
                .thenExecuteAfter(40, () -> {
                    h.assertTrue(trains[0].getX() < west.getX() + 4 || trains[1].getX() > east.getX() - 4, "but only one");
                    trains[0].discard();
                    trains[1].discard();
                    ends.forEach(c -> level.setChunkForced(c.x, c.z, false));
                }).thenSucceed();
    }

    /** One that stands still doesn't hold the train up, and starting one starts them all the same way. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void locomotivesPullTogether(GameTestHelper h) {
        line(h);
        SteamLocomotive first = locomotive(h, 2.6, 3), second = locomotive(h, 1, 3);
        couple(h, second);
        second.start(WEST);
        second.stop();
        h.runAfterDelay(5, () -> first.start(EAST));
        h.runAfterDelay(40, () -> {
            h.assertTrue(second.isRunning() && x(h, first) > 4, "both should go east, is at " + x(h, first));
            second.stop();
            h.assertFalse(first.isRunning(), "both should stop");
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void redstoneSendsTrainOff(GameTestHelper h) {
        line(h);
        special(h, ModBlocks.STATION_RAIL.get(), 4, 3, RailShape.EAST_WEST);
        SteamLocomotive locomotive = locomotive(h, 2, 3);
        locomotive.start(EAST);
        h.runAfterDelay(40, () -> {
            h.assertTrue(locomotive.blockPosition().equals(h.absolutePos(new BlockPos(4, Y, 3))), "should wait, is at " + x(h, locomotive));
            h.setBlock(new BlockPos(4, Y - 1, 3), Blocks.REDSTONE_BLOCK);
            h.runAfterDelay(20, () -> {
                h.assertTrue(x(h, locomotive) > 5.5, "should go at once, is at " + x(h, locomotive));
                h.succeed();
            });
        });
    }

    /** Out of a chest cart into a tank's neighbour and so on: what an actuator does with blocks it does with carts. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void actuatorsReachCarts(GameTestHelper h) {
        rail(h, 3, 3, RailShape.EAST_WEST);
        MinecartChest cart = cart(h, EntityType.CHEST_MINECART, 3.5, 3);
        cart.setItem(5, new ItemStack(Items.COBBLESTONE, 10));
        BlockPos actuator = new BlockPos(3, Y, 2), chest = actuator.north();
        h.setBlock(chest, Blocks.CHEST);
        h.setBlock(actuator, ModBlocks.ACTUATOR.get().defaultBlockState().setValue(ActuatorBlock.FACING, Direction.SOUTH));
        h.setBlock(actuator.east(), ModBlocks.STEAM_ENGINE.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.WEST));
        h.setBlock(actuator.east(2), ModBlocks.BOILER.get());
        var tag = h.getBlockEntity(actuator.east(2)).saveWithoutMetadata(h.getLevel().registryAccess());
        tag.putInt("steam", 2000);
        h.getBlockEntity(actuator.east(2)).loadWithComponents(tag, h.getLevel().registryAccess());
        h.succeedWhen(() -> {
            ChestBlockEntity there = h.getBlockEntity(chest);
            h.assertTrue(there.countItem(Items.COBBLESTONE) == 10 && cart.isEmpty(), "should empty the cart, moved " + there.countItem(Items.COBBLESTONE));
        });
    }

    @GameTest(template = EMPTY)
    public static void tankCartKeepsItsFluid(GameTestHelper h) {
        line(h);
        TankCart cart = cart(h, ModEntities.TANK_CART.get(), 3.5, 3);
        cart.tank.fill(new FluidStack(Fluids.WATER, 5000), IFluidHandler.FluidAction.EXECUTE);
        cart.destroy(cart.getDropItem());
        ItemStack stack = h.getEntities(EntityType.ITEM).stream().map(ItemEntity::getItem).filter(s -> s.is(ModItems.TANK_CART)).findFirst().orElse(ItemStack.EMPTY);
        TankCart again = cart(h, ModEntities.TANK_CART.get(), 5.5, 3);
        again.readItem(stack);
        h.assertTrue(again.tank.getFluidAmount() == 5000, "should still have 5 buckets, has " + again.tank.getFluidAmount());
        h.succeed();
    }

    /** The first cart decides, and it stays like that until the next train. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void routingRailLooksAtTrains(GameTestHelper h) {
        line(h);
        BlockPos color = new BlockPos(3, Y, 3), load = new BlockPos(4, Y, 3);
        special(h, ModBlocks.ROUTING_RAIL.get(), 3, 3, RailShape.EAST_WEST);
        special(h, ModBlocks.ROUTING_RAIL.get(), 4, 3, RailShape.EAST_WEST);
        h.getLevel().setBlock(h.absolutePos(color), h.getBlockState(color).setValue(RoutingRailBlock.COLOR, DyeColor.RED.getId() + 1), Block.UPDATE_CLIENTS);
        SteamLocomotive locomotive = locomotive(h, 2, 3);
        MinecartChest chest = cart(h, EntityType.CHEST_MINECART, 0.6, 3);
        couple(h, chest);
        locomotive.setColor(DyeColor.RED.getId() + 1);
        locomotive.start(EAST);
        h.runAfterDelay(40, () -> {
            h.assertBlockProperty(color, RoutingRailBlock.POWERED, true);
            h.assertBlockProperty(load, RoutingRailBlock.POWERED, false);
            locomotive.setColor(DyeColor.BLUE.getId() + 1);
            chest.setItem(0, new ItemStack(Items.COBBLESTONE));
            locomotive.start(WEST);
            h.runAfterDelay(50, () -> {
                h.assertBlockProperty(color, RoutingRailBlock.POWERED, false);
                h.assertBlockProperty(load, RoutingRailBlock.POWERED, true);
                h.succeed();
            });
        });
    }

    /** On a rail at x = 0 and 1 with a chest cart behind it, in front of what the test puts from x = 2 on. */
    private static TunnelBore bore(GameTestHelper h, MinecartChest[] chest, ItemStack... cargo) {
        rail(h, 0, 3, RailShape.EAST_WEST);
        rail(h, 1, 3, RailShape.EAST_WEST);
        TunnelBore bore = fuelled(cart(h, ModEntities.TUNNEL_BORE.get(), 1.5, 3));
        chest[0] = cart(h, EntityType.CHEST_MINECART, 0.1, 3);
        for (int i = 0; i < cargo.length; i++) {
            chest[0].setItem(i, cargo[i]);
        }
        couple(h, chest[0]);
        bore.start(EAST);
        return bore;
    }

    /** Through stone, over a gap, past water. */
    @GameTest(template = EMPTY, timeoutTicks = 600)
    public static void boreDigsTunnel(GameTestHelper h) {
        for (int y = Y; y < Y + 3; y++) {
            for (int z = 2; z < 5; z++) {
                h.setBlock(new BlockPos(2, y, z), Blocks.STONE);
                h.setBlock(new BlockPos(4, y, z), y == Y && z == 3 ? Blocks.WATER : Blocks.STONE);
            }
        }
        h.setBlock(new BlockPos(2, Y - 1, 3), Blocks.STONE);
        MinecartChest[] chest = new MinecartChest[1];
        TunnelBore bore = bore(h, chest, new ItemStack(Items.RAIL, 3), new ItemStack(Items.COBBLESTONE, 8));
        h.succeedWhen(() -> {
            h.assertTrue(x(h, bore) > 4, "should have come through, is at " + x(h, bore) + ": " + bore.status().getString());
            h.assertTrue("message.rttc.tunnel_bore.no_rails".equals(((TranslatableContents) bore.status().getContents()).getKey()), "should have used all 3 rails and say so");
            for (int x = 2; x < 5; x++) {
                h.assertBlockPresent(Blocks.RAIL, new BlockPos(x, Y, 3));
                h.assertBlockPresent(Blocks.AIR, new BlockPos(x, Y + 2, 2));
            }
            h.assertBlockPresent(Blocks.COBBLESTONE, new BlockPos(3, Y - 1, 3));
            h.assertTrue(chest[0].countItem(Items.COBBLESTONE) >= 8 + 17 - 6, "should keep what it digs, has " + chest[0].countItem(Items.COBBLESTONE));
        });
    }

    /** Rails don't hold on fences, and a waterlogged one leaks. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void boreMakesItsFloor(GameTestHelper h) {
        h.setBlock(new BlockPos(2, Y - 1, 3), Blocks.OAK_FENCE);
        h.setBlock(new BlockPos(2, Y, 1), Blocks.OAK_FENCE.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true));
        TunnelBore bore = bore(h, new MinecartChest[1], new ItemStack(Items.RAIL, 1), new ItemStack(Items.COBBLESTONE, 8));
        h.succeedWhen(() -> {
            h.assertBlockPresent(Blocks.RAIL, new BlockPos(2, Y, 3));
            h.assertBlockPresent(Blocks.COBBLESTONE, new BlockPos(2, Y - 1, 3));
            h.assertBlockProperty(new BlockPos(2, Y, 1), BlockStateProperties.WATERLOGGED, false);
            h.assertTrue(x(h, bore) > 2, "should go on");
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void boreStopsAtChests(GameTestHelper h) {
        BlockPos chest = new BlockPos(2, Y + 1, 3);
        h.setBlock(chest, Blocks.CHEST);
        TunnelBore bore = bore(h, new MinecartChest[1], new ItemStack(Items.RAIL, 3), new ItemStack(Items.COBBLESTONE, 8));
        h.runAfterDelay(80, () -> {
            h.assertBlockPresent(Blocks.CHEST, chest);
            h.assertTrue(x(h, bore) < 2, "should stay on its rail");
            h.assertTrue("message.rttc.tunnel_bore.blocked".equals(((TranslatableContents) bore.status().getContents()).getKey()), "should say why");
            h.succeed();
        });
    }

    /** In the middle of the train it pushes one cart and pulls the other, whichever way it goes. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void goesBothWays(GameTestHelper h) {
        line(h);
        AbstractMinecart west = cart(h, EntityType.CHEST_MINECART, 1.7, 3), east = cart(h, EntityType.CHEST_MINECART, 4.9, 3);
        SteamLocomotive locomotive = locomotive(h, 3.3, 3);
        couple(h, west);
        couple(h, east);
        locomotive.start(EAST);
        h.runAfterDelay(20, () -> {
            h.assertTrue(x(h, locomotive) > 4, "should go east, is at " + x(h, locomotive));
            locomotive.start(WEST);
            h.runAfterDelay(50, () -> {
                h.assertTrue(x(h, locomotive) < 3, "should go west, is at " + x(h, locomotive));
                double front = locomotive.getX() - west.getX(), back = east.getX() - locomotive.getX();
                h.assertTrue(Math.abs(front - 1.6) < 0.05 && Math.abs(back - 1.6) < 0.05, "should keep their distance: " + front + ", " + back);
                h.succeed();
            });
        });
    }

    @GameTest(template = EMPTY)
    public static void needsCoalAndWater(GameTestHelper h) {
        line(h);
        SteamLocomotive locomotive = cart(h, ModEntities.LOCOMOTIVE.get(), 2, 3);
        locomotive.start(EAST);
        h.runAfterDelay(20, () -> {
            h.assertTrue(Math.abs(x(h, locomotive) - 2) < 0.01, "should stand still");
            locomotive.fuel.insertItem(0, new ItemStack(Items.COAL), false);
            locomotive.water.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);
            h.runAfterDelay(20, () -> {
                h.assertTrue(x(h, locomotive) > 3, "should go now");
                h.assertTrue(locomotive.fuel.count() == 0 && locomotive.water.getFluidInTank(0).getAmount() < 1000, "and use coal and water");
                h.succeed();
            });
        });
    }

    @GameTest(template = EMPTY)
    public static void couplesAtTwoEnds(GameTestHelper h) {
        line(h);
        AbstractMinecart[] carts = new AbstractMinecart[4];
        for (int i = 0; i < 4; i++) {
            carts[i] = cart(h, EntityType.MINECART, 1 + 1.3 * i, 3);
        }
        Trains trains = Trains.in(h.getLevel());
        couple(h, carts[0]);
        couple(h, carts[2]);
        h.runAfterDelay(3, () -> {
            couple(h, carts[2]);
            h.runAfterDelay(3, () -> {
                h.assertTrue(Trains.trainOf(carts[0]).size() == 4, "should be one train of 4");
                h.assertTrue("full".equals(trains.couple(carts[1])) && "nothing_near".equals(trains.couple(carts[0])), "no end is free but the two of the train itself");
                carts[1].kill();
                h.runAfterDelay(3, () -> {
                    h.assertTrue(Couplings.of(carts[0]).isEmpty() && Trains.trainOf(carts[2]).size() == 2, "should be torn at the broken cart");
                    h.assertItemEntityCountIs(Items.CHAIN, new BlockPos(2, Y, 3), 3, 2);
                    h.succeed();
                });
            });
        });
    }

    /** A cart in a chunk that isn't loaded is waited for, but not one that is gone. */
    @GameTest(template = EMPTY)
    public static void waitsForMissingCart(GameTestHelper h) {
        line(h);
        SteamLocomotive locomotive = locomotive(h, 4, 3);
        AbstractMinecart cart = cart(h, EntityType.MINECART, 2.7, 3);
        couple(h, cart);
        h.runAfterDelay(3, () -> {
            cart.setRemoved(Entity.RemovalReason.UNLOADED_TO_CHUNK);
            locomotive.start(EAST);
            h.runAfterDelay(20, () -> {
                h.assertTrue(Math.abs(x(h, locomotive) - 4) < 0.01 && !Couplings.of(locomotive).isEmpty(), "should wait");
                h.runAfterDelay(50, () -> {
                    h.assertTrue(Couplings.of(locomotive).isEmpty() && x(h, locomotive) > 5, "should give up and go, is at " + x(h, locomotive));
                    h.succeed();
                });
            });
        });
    }

    private static boolean keepsLoaded(GameTestHelper h) {
        ForcedChunksSavedData data = h.getLevel().getDataStorage().get(ForcedChunksSavedData.factory(), "chunks");
        return data != null && data.getEntityForcedChunks().getTickingChunks().values().stream().anyMatch(chunks -> chunks.contains(ChunkPos.asLong(h.absolutePos(BlockPos.ZERO))));
    }

    @GameTest(template = EMPTY, batch = "locomotive_chunks")
    public static void keepsChunksLoadedWhileItDrives(GameTestHelper h) {
        line(h);
        SteamLocomotive locomotive = locomotive(h, 2, 3);
        h.runAfterDelay(2, () -> {
            h.assertFalse(keepsLoaded(h), "not while it stands");
            locomotive.start(EAST);
            h.runAfterDelay(2, () -> {
                h.assertTrue(keepsLoaded(h), "while it drives");
                ServerLevel nether = h.getLevel().getServer().getLevel(Level.NETHER);
                Entity there = locomotive.changeDimension(new DimensionTransition(nether, new Vec3(0.5, 100, 0.5), Vec3.ZERO, 0, 0, DimensionTransition.DO_NOTHING));
                h.assertFalse(keepsLoaded(h), "not when it is in another dimension");
                h.assertTrue(there instanceof SteamLocomotive l && l.fuel.count() > 0, "should take its coal along");
                there.discard();
                SteamLocomotive another = locomotive(h, 2, 3);
                another.start(EAST);
                h.runAfterDelay(3, () -> {
                    h.assertTrue(keepsLoaded(h), "the other one drives");
                    another.kill();
                    h.assertFalse(keepsLoaded(h), "not when it is gone");
                    h.succeed();
                });
            });
        });
    }

    /** Closed as long as the cart is on the rail next to it, and three seconds more. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void levelCrossingCloses(GameTestHelper h) {
        BlockPos post = new BlockPos(3, Y, 4);
        special(h, Blocks.DETECTOR_RAIL, 3, 3, RailShape.EAST_WEST);
        h.setBlock(post, ModBlocks.LEVEL_CROSSING.get());
        AbstractMinecart cart = cart(h, EntityType.MINECART, 3.5, 3);
        h.runAfterDelay(70, () -> {
            h.assertBlockProperty(post, LevelCrossingBlock.CLOSED, LevelCrossingBlock.AFTER);
            cart.discard();
        });
        h.runAfterDelay(110, () -> h.assertTrue(h.getBlockState(post).getValue(LevelCrossingBlock.CLOSED) > 0, "a train is longer than that"));
        h.runAfterDelay(170, () -> {
            h.assertBlockProperty(post, LevelCrossingBlock.CLOSED, 0);
            h.succeed();
        });
    }

    /** Two trains make a timetable. */
    @GameTest(template = "empty")
    public static void stationKnowsWhenTheNextOneComes(GameTestHelper h) {
        BlockPos station = h.absolutePos(new BlockPos(3, 2, 3));
        h.setBlock(new BlockPos(3, 1, 3), Blocks.STONE);
        h.setBlock(new BlockPos(3, 2, 3), ModBlocks.STATION_RAIL.get());
        long now = h.getLevel().getGameTime();
        Timetable times = Timetable.of(h.getLevel());
        times.waits(station, now - 1300);
        times.leaves(station);
        h.assertTrue(Timetable.read(h.getLevel(), station).big().equals("--"), "one isn't enough");
        times.waits(station, now - 100);
        h.assertTrue(!Timetable.read(h.getLevel(), station).big().equals("HERE"), "somebody broke it while it waited");
        times.waits(station, now - 20);
        times.waits(station, now);
        h.assertTrue(Timetable.read(h.getLevel(), station).big().equals("HERE"), "waits");
        times.leaves(station);
        h.assertTrue(Timetable.read(h.getLevel(), station).big().equals("0:05"), "every 4 seconds, one just now, not " + Timetable.read(h.getLevel(), station).big());
        h.succeed();
    }

    /** From any cart of a train with a locomotive, but not all the time. */
    @GameTest(template = "empty")
    public static void hornSounds(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        h.assertFalse(Horn.sound(player), "rides nothing");
        AbstractMinecart alone = cart(h, EntityType.MINECART, 2, 3);
        player.setPos(alone.position());
        player.startRiding(alone, true);
        h.assertFalse(Horn.sound(player), "a cart alone has none");
        player.stopRiding();
        player.startRiding(locomotive(h, 5, 3), true);
        h.assertTrue(Horn.sound(player), "a locomotive has");
        h.assertFalse(Horn.sound(player), "but not at once again");
        player.stopRiding();
        h.killAllEntities();
        h.succeed();
    }

    /** Four get in and a fifth doesn't. They sit in their own places, and the train takes all of them along. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void carriageTakesFour(GameTestHelper h) {
        line(h);
        SteamLocomotive locomotive = locomotive(h, 3, 3);
        PassengerCarriage carriage = cart(h, ModEntities.PASSENGER_CARRIAGE.get(), 1.4, 3);
        couple(h, carriage);
        List<ServerPlayer> players = new ArrayList<>();
        for (int i = 0; i <= PassengerCarriage.SEATS; i++) {
            ServerPlayer player = h.makeMockServerPlayerInLevel();
            players.add(player);
            carriage.interact(player, InteractionHand.MAIN_HAND);
        }
        h.assertTrue(carriage.getPassengers().equals(players.subList(0, PassengerCarriage.SEATS)), "four should sit in it, but " + carriage.getPassengers().size());
        Pig pig = h.spawn(EntityType.PIG, new BlockPos(1, Y, 5));
        h.assertFalse(pig.startRiding(carriage), "no seats for pigs");
        players.getLast().setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BLUE_DYE));
        carriage.interact(players.getLast(), InteractionHand.MAIN_HAND);
        h.assertTrue(carriage.color() == DyeColor.BLUE.getId() + 1, "should be blue");
        locomotive.start(EAST);
        h.startSequence().thenIdle(5).thenWaitUntil(() -> h.assertTrue(x(h, carriage) > 3, "should drive"))
                .thenExecute(() -> {
                    double front = carriage.heading().x;
                    h.assertTrue(Math.abs(front) > 0.99, "should stand along the rails, not " + carriage.heading());
                    for (int i = 0; i < PassengerCarriage.SEATS; i++) {
                        Vec3 seat = players.get(i).position().subtract(carriage.position());
                        h.assertTrue(seat.x * front > -0.2 == i < 2 && seat.z * front < 0 == (i % 2 == 0), "seat " + i + " is at " + seat);
                    }
                    players.getLast().setItemInHand(InteractionHand.MAIN_HAND, ModItems.WRENCH.toStack());
                    carriage.interact(players.getLast(), InteractionHand.MAIN_HAND);
                    h.assertTrue(carriage.heading().x * front < -0.99, "a wrench should turn it around");
                    players.forEach(p -> h.getLevel().getServer().getPlayerList().remove(p));
                })
                .thenSucceed();
    }

    /** Two pump it faster than one, towards where the first one looks, and it pulls another cart along. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void handcarIsPumped(GameTestHelper h) {
        line(h);
        Handcar handcar = cart(h, ModEntities.HANDCAR.get(), 1.5, 3);
        List<ServerPlayer> players = new ArrayList<>();
        for (int i = 0; i <= Handcar.SEATS; i++) {
            ServerPlayer player = h.makeMockServerPlayerInLevel();
            players.add(player);
            handcar.interact(player, InteractionHand.MAIN_HAND);
            player.setYRot(EAST);
        }
        h.assertTrue(handcar.getPassengers().size() == Handcar.SEATS, "two should ride it, not " + handcar.getPassengers().size());
        double[] speeds = new double[2];
        h.startSequence().thenIdle(3).thenExecute(() -> {
            h.assertTrue(handcar.getDeltaMovement().horizontalDistance() < 0.01, "should stand while nobody pumps");
            for (int riders = 1; riders <= 2; riders++) {
                for (int i = 0; i < 60; i++) {
                    players.get(0).zza = 1;
                    players.get(1).zza = riders - 1;
                    if (x(h, handcar) > 6) {
                        handcar.setPos(handcar.position().subtract(4, 0, 0)); // the line is short
                    }
                    Vec3 before = handcar.position();
                    handcar.tick();
                    speeds[riders - 1] = handcar.position().subtract(before).x;
                }
                handcar.setDeltaMovement(Vec3.ZERO);
            }
            h.assertTrue(speeds[0] > 0.1 && speeds[1] > speeds[0] * 1.3, "two should be faster than one: " + speeds[0] + " and " + speeds[1]);
            players.forEach(p -> h.getLevel().getServer().getPlayerList().remove(p));
        }).thenSucceed();
    }

    /** Whichever end of the train it is at. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void handcarMovesOtherCarts(GameTestHelper h) {
        line(h);
        AbstractMinecart chest = cart(h, EntityType.CHEST_MINECART, 3, 3);
        Handcar handcar = cart(h, ModEntities.HANDCAR.get(), 1.5, 3);
        couple(h, handcar);
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        handcar.interact(player, InteractionHand.MAIN_HAND);
        h.onEachTick(() -> {
            player.setYRot(EAST);
            player.zza = x(h, chest) < 5.5 ? 1 : 0;
        });
        h.startSequence().thenWaitUntil(() -> h.assertTrue(x(h, chest) > 5, "should push the chest along"))
                .thenExecute(() -> h.getLevel().getServer().getPlayerList().remove(player)).thenSucceed();
    }

    /** Pushed by another cart, it clears the track in front, and nothing else; backwards it does nothing. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void snowPloughClearsTheTrack(GameTestHelper h) {
        line(h);
        BlockPos snow = new BlockPos(5, Y, 2), leaves = new BlockPos(5, Y + 2, 3), stone = new BlockPos(5, Y, 4), behind = new BlockPos(0, Y, 2);
        h.setBlock(snow, Blocks.SNOW_BLOCK);
        h.setBlock(leaves, Blocks.OAK_LEAVES);
        h.setBlock(stone, Blocks.STONE);
        h.setBlock(behind, Blocks.SNOW_BLOCK);
        SnowPlough plough = cart(h, ModEntities.SNOW_PLOUGH.get(), 2, 3);
        plough.turn(new Vec3(1, 0, 0));
        var sheep = h.spawnWithNoFreeWill(EntityType.SHEEP, new Vec3(3.3, Y, 3.6));
        float health = sheep.getHealth();
        h.startSequence().thenIdle(3).thenExecute(() -> {
            h.assertBlockPresent(Blocks.SNOW_BLOCK, snow); // while it stands
            plough.setDeltaMovement(0.35, 0, 0);
        }).thenWaitUntil(() -> {
            h.assertBlockPresent(Blocks.AIR, snow);
            h.assertBlockPresent(Blocks.AIR, leaves);
        }).thenExecute(() -> {
            h.assertBlockPresent(Blocks.STONE, stone);
            h.assertBlockPresent(Blocks.SNOW_BLOCK, behind);
            h.assertTrue(sheep.getHealth() == health && Math.abs(sheep.getZ() - plough.getZ()) > 0.8, "the sheep should be beside the track, unhurt, is " + (sheep.getZ() - plough.getZ()) + " from it");
        }).thenSucceed();
    }

    /** Alone it is a cart like others, and turns by itself in a curve. Broken, it is an item. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void carriageRollsAlone(GameTestHelper h) {
        for (int x = 0; x < 4; x++) {
            rail(h, x, 3, RailShape.EAST_WEST);
        }
        rail(h, 4, 3, RailShape.SOUTH_WEST);
        rail(h, 4, 4, RailShape.NORTH_SOUTH);
        rail(h, 4, 5, RailShape.NORTH_SOUTH);
        PassengerCarriage carriage = cart(h, ModEntities.PASSENGER_CARRIAGE.get(), 1.5, 3);
        carriage.setDeltaMovement(0.4, 0, 0);
        h.startSequence().thenExecuteAfter(2, () -> h.assertTrue(Math.abs(carriage.heading().x) > 0.99, "should stand along the rails"))
                .thenWaitUntil(() -> h.assertTrue(carriage.blockPosition().equals(h.absolutePos(new BlockPos(4, Y, 5))), "should get around the curve"))
                .thenExecute(() -> {
                    h.assertTrue(Math.abs(carriage.heading().z) > 0.99, "should have turned");
                    carriage.destroy(ModItems.PASSENGER_CARRIAGE.get());
                })
                .thenExecuteAfter(1, () -> h.assertItemEntityPresent(ModItems.PASSENGER_CARRIAGE.get()))
                .thenSucceed();
    }

    @GameTest(template = EMPTY, batch = "locomotive_chunks_off")
    public static void trainsCanBeForbiddenToLoadChunks(GameTestHelper h) {
        line(h);
        SteamLocomotive locomotive = locomotive(h, 2, 3);
        locomotive.start(EAST);
        h.runAfterDelay(3, () -> {
            h.assertTrue(keepsLoaded(h), "while it drives");
            ServerSettings.TRAINS_LOAD_CHUNKS.set(false);
            try {
                locomotive.tick();
                h.assertFalse(keepsLoaded(h), "not when the server forbids it");
            } finally {
                ServerSettings.TRAINS_LOAD_CHUNKS.set(true);
            }
            locomotive.kill();
            h.succeed();
        });
    }

    /** With a signal three rails from either end. Only the ends are loaded. */
    private static List<ChunkPos> longLine(ServerLevel level, BlockPos west) {
        List<ChunkPos> ends = Stream.of(west, west.east(LONG)).flatMap(end -> ChunkPos.rangeClosed(new ChunkPos(end), 1)).toList();
        ends.forEach(c -> level.setChunkForced(c.x, c.z, true));
        for (int x = 0; x <= LONG; x++) {
            BlockPos pos = west.east(x);
            level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
            boolean signal = x == 3 || x == LONG - 3;
            level.setBlock(pos, signal ? ModBlocks.SIGNAL_RAIL.get().defaultBlockState().setValue(StraightRailBlock.SHAPE, RailShape.EAST_WEST)
                    : Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.EAST_WEST), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        return ends;
    }

    /** The last cart of a train that is past the other end is still on the stretch, behind a part that isn't loaded. */
    @GameTest(template = EMPTY, timeoutTicks = 2400, batch = "long_tail")
    public static void signalSeesTailFarAway(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos west = h.absolutePos(new BlockPos(0, 40, 0)).offset(0, 0, 200), middle = west.east(LONG / 2);
        List<ChunkPos> ends = longLine(level, west);
        AbstractMinecart[] carts = new AbstractMinecart[2];
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(level.getChunkSource().getChunkNow(middle.getX() >> 4, middle.getZ() >> 4) == null, "the middle should not be loaded"))
                .thenExecute(() -> {
                    for (int i = 0; i < 2; i++) {
                        carts[i] = i == 0 ? fuelled(ModEntities.LOCOMOTIVE.get().create(level)) : EntityType.CHEST_MINECART.create(level);
                        carts[i].setPos(Vec3.atBottomCenterOf(west.east(i == 0 ? 0 : LONG - 5)).add(0, 0.0625, 0));
                        level.addFreshEntity(carts[i]);
                    }
                })
                .thenExecuteAfter(5, () -> ((Locomotive) carts[0]).start(EAST))
                .thenExecuteAfter(600, () -> {
                    h.assertTrue(level.getChunkSource().getChunkNow(middle.getX() >> 4, middle.getZ() >> 4) == null, "the middle should not be loaded any more");
                    h.assertTrue(carts[0].getX() < west.getX() + 4, "should wait");
                    carts[1].discard();
                })
                .thenWaitUntil(() -> h.assertTrue(carts[0].getX() > west.getX() + 8, "should go when it is free"))
                .thenExecute(() -> {
                    carts[0].discard();
                    ends.forEach(c -> level.setChunkForced(c.x, c.z, false));
                }).thenSucceed();
    }

    /** Somebody has left a cart in the middle of a very long stretch, all of which is loaded. */
    @GameTest(template = EMPTY, timeoutTicks = 1200, batch = "long_loaded")
    public static void signalSeesCartInTheMiddle(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        int rails = 3000;
        BlockPos west = h.absolutePos(new BlockPos(0, 40, 0)).offset(0, 0, 2800), east = west.east(rails);
        List<ChunkPos> chunks = ChunkPos.rangeClosed(new ChunkPos(west), new ChunkPos(east)).toList();
        chunks.forEach(c -> level.setChunkForced(c.x, c.z, true));
        AbstractMinecart[] carts = new AbstractMinecart[2];
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(chunks.stream().allMatch(c -> level.getChunkSource().getChunkNow(c.x, c.z) != null), "loads"))
                .thenExecute(() -> {
                    for (int x = 0; x <= rails; x++) {
                        BlockPos rail = west.east(x);
                        level.setBlock(rail.below(), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                        level.setBlock(rail, x == 0 || x == rails ? ModBlocks.SIGNAL_RAIL.get().defaultBlockState().setValue(BlockStateProperties.RAIL_SHAPE_STRAIGHT, RailShape.EAST_WEST)
                                : Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.EAST_WEST), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    }
                    for (int i = 0; i < 2; i++) {
                        carts[i] = EntityType.CHEST_MINECART.create(level);
                        carts[i].setPos(Vec3.atBottomCenterOf(west.east(i == 0 ? 0 : rails / 2)).add(0, 0.0625, 0));
                        level.addFreshEntity(carts[i]);
                    }
                })
                .thenWaitUntil(() -> h.assertTrue(level.getEntity(carts[1].getUUID()) != null, "is there"))
                .thenExecuteAfter(5, () -> {
                    Signals signals = Signals.of(level);
                    List<AbstractMinecart> train = List.of(carts[0]);
                    h.assertTrue(signals.enter(level, train, west, Direction.EAST) == 20 + (rails - 1) / 50, "should see the cart, and not ask too often");
                    carts[1].discard();
                    h.assertTrue(signals.enter(level, train, west, Direction.EAST) == 0, "free without it");
                    carts[0].discard();
                    for (int x = 0; x <= rails; x++) {
                        level.setBlock(west.east(x), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    }
                    chunks.forEach(c -> level.setChunkForced(c.x, c.z, false));
                }).thenSucceed();
    }

    /** One that was left behind holds others up. Pushed away, it doesn't, although it was the one that had entered. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void signalSeesLoneCart(GameTestHelper h) {
        line(h);
        special(h, ModBlocks.SIGNAL_RAIL.get(), 2, 3, RailShape.EAST_WEST);
        MinecartChest cart = cart(h, EntityType.CHEST_MINECART, 6, 3);
        SteamLocomotive second = locomotive(h, 0.7, 3);
        Signals.of(h.getLevel()).arrive(cart, h.absolutePos(new BlockPos(2, Y, 3)), Direction.EAST);
        second.start(EAST);
        h.runAfterDelay(60, () -> {
            h.assertTrue(second.blockPosition().equals(h.absolutePos(new BlockPos(2, Y, 3))), "should wait at the signal, is at " + x(h, second));
            cart.setPos(h.absoluteVec(new Vec3(6, Y, 6.5)));
        });
        h.runAfterDelay(120, () -> {
            h.assertTrue(x(h, second) > 3.5, "should go on, is at " + x(h, second));
            h.succeed();
        });
    }

    /** After a crash it may have more chunks than it knows of. */
    @GameTest(template = EMPTY, timeoutTicks = 1400, batch = "locomotive_claims")
    public static void lostChunksAreGivenBack(GameTestHelper h) {
        line(h);
        SteamLocomotive locomotive = locomotive(h, 2, 3);
        ChunkPos here = locomotive.chunkPosition(), far = new ChunkPos(here.x + 20, here.z);
        Locomotive.TICKETS.forceChunk(h.getLevel(), locomotive, far.x, far.z, true, true);
        Trains.in(h.getLevel()).claim(locomotive.getUUID(), LongSet.of(here.toLong(), far.toLong()));
        locomotive.start(EAST);
        h.runAfterDelay(1300, () -> {
            LongSet chunks = h.getLevel().getDataStorage().get(ForcedChunksSavedData.factory(), "chunks").getEntityForcedChunks().getTickingChunks().values().stream()
                    .collect(LongOpenHashSet::new, LongOpenHashSet::addAll, LongOpenHashSet::addAll);
            h.assertTrue(locomotive.keepsLoaded(here) && chunks.contains(here.toLong()), "keeps what is around it");
            h.assertFalse(chunks.contains(far.toLong()), "but not the others");
            locomotive.discard();
            h.succeed();
        });
    }

    /** Nobody knows how long a train is when a part of it isn't loaded. */
    @GameTest(template = EMPTY)
    public static void incompleteTrainIsNotCoupled(GameTestHelper h) {
        line(h);
        MinecartChest cart = cart(h, EntityType.CHEST_MINECART, 2, 3), other = cart(h, EntityType.CHEST_MINECART, 3.6, 3);
        Couplings.of(other).with(UUID.randomUUID()).save(other);
        other.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        MinecartChest again = EntityType.CHEST_MINECART.create(h.getLevel());
        again.restoreFrom(other);
        h.getLevel().addFreshEntity(again);
        String problem = Trains.in(h.getLevel()).couple(cart);
        h.assertTrue("incomplete".equals(problem), "should not couple, but " + problem);
        h.succeed();
    }

    /** It serves everybody on its train who is hungry, not more than they need, and keeps the bowl. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void diningCarServes(GameTestHelper h) {
        line(h);
        SteamLocomotive locomotive = locomotive(h, 4.4, 3);
        PassengerCarriage carriage = cart(h, ModEntities.PASSENGER_CARRIAGE.get(), 2.8, 3);
        DiningCar car = cart(h, ModEntities.DINING_CAR.get(), 1.2, 3);
        couple(h, locomotive); // not the one in the middle: it is as close to one as to the other
        couple(h, car);
        ServerPlayer hungry = h.makeMockServerPlayerInLevel(), full = h.makeMockServerPlayerInLevel(), starving = h.makeMockServerPlayerInLevel();
        for (ServerPlayer player : List.of(hungry, full, starving)) {
            player.setGameMode(GameType.SURVIVAL);
        }
        h.assertTrue(car.items.insertItem(0, new ItemStack(Items.STONE), true).getCount() == 1, "stones aren't food");
        h.assertTrue(car.items.insertItem(0, new ItemStack(Items.COOKED_BEEF, 5), false).isEmpty() && car.items.insertItem(1, new ItemStack(Items.MUSHROOM_STEW), false).isEmpty(), "food is");
        carriage.interact(hungry, InteractionHand.MAIN_HAND);
        carriage.interact(full, InteractionHand.MAIN_HAND);
        car.interact(starving, InteractionHand.MAIN_HAND);
        hungry.getFoodData().setFoodLevel(14); // too little room for a steak, but for the stew
        starving.getFoodData().setFoodLevel(3);
        h.startSequence().thenIdle(DiningCar.ROUND + 5).thenExecute(() -> {
            h.assertTrue(hungry.getFoodData().getFoodLevel() == 20 && full.getFoodData().getFoodLevel() == 20, "the stew");
            h.assertTrue(starving.getFoodData().getFoodLevel() >= 11, "a steak, not " + starving.getFoodData().getFoodLevel());
            h.assertTrue(car.items.getStackInSlot(0).getCount() == 4 || car.items.getStackInSlot(0).getCount() == 3, "steaks left: " + car.items.getStackInSlot(0));
            h.assertTrue(car.items.getStackInSlot(1).is(Items.BOWL), "the bowl stays, not " + car.items.getStackInSlot(1));
            DiningCar copy = ModEntities.DINING_CAR.get().create(h.getLevel());
            copy.load(car.saveWithoutId(new CompoundTag()));
            h.assertTrue(copy.items.getStackInSlot(1).is(Items.BOWL), "it is saved");
            List.of(hungry, full, starving).forEach(player -> h.getLevel().getServer().getPlayerList().remove(player));
            car.kill();
            h.assertItemEntityPresent(Items.BOWL, new BlockPos(1, Y, 3), 3);
        }).thenSucceed();
    }
}
