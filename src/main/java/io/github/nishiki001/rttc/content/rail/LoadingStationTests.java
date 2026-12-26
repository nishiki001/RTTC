package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.machine.PanelMenu;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

import static io.github.nishiki001.rttc.content.rail.TrainTests.cart;
import static io.github.nishiki001.rttc.content.rail.TrainTests.couple;
import static io.github.nishiki001.rttc.content.rail.TrainTests.line;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class LoadingStationTests {
    private static final IFluidHandler.FluidAction DO = IFluidHandler.FluidAction.EXECUTE;
    /** Its rails run where those of {@link TrainTests#line} are. */
    private static final BlockPos AT = new BlockPos(4, 2, 1), ITEMS = AT.west(), FLUIDS = AT.east();
    private static final int HIGH = 40, STILL = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private LoadingStationTests() {}

    private static LoadingStationBlockEntity build(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.LOADING_STATION.get());
        h.setBlock(ITEMS, ModBlocks.ITEM_HATCH.get());
        h.setBlock(FLUIDS, ModBlocks.FLUID_HATCH.get());
        line(h);
        return h.getBlockEntity(AT);
    }

    /** Also the cart that stands beside it. What goes in through the hatches ends up in the train. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void loadingStationFillsAWholeTrain(GameTestHelper h) {
        LoadingStationBlockEntity station = build(h);
        TankCart oil = cart(h, ModEntities.TANK_CART.get(), 4.5, 3);
        MinecartChest chest = cart(h, EntityType.CHEST_MINECART, 2.9, 3);
        couple(h, chest);
        IFluidHandler tank = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(FLUIDS), Direction.UP);
        var items = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(ITEMS), Direction.UP);
        h.assertTrue(tank.fill(new FluidStack(ModFluids.DIESEL.source, 10_000), DO) == 10_000 && items.insertItem(0, new ItemStack(Items.COAL, 40), false).isEmpty(), "takes both");
        h.succeedWhen(() -> h.assertTrue(oil.tank.getFluidAmount() == 10_000 && chest.countItem(Items.COAL) == 40 && station.tank.isEmpty(),
                "should be loaded, has " + oil.tank.getFluidAmount() + " mB and " + chest.countItem(Items.COAL) + " coal"));
    }

    /** Into a chest and a tank at its hatches. Nothing goes back in, and nothing gets lost when there is no room. */
    @GameTest(template = "empty", timeoutTicks = 300)
    public static void loadingStationUnloads(GameTestHelper h) {
        LoadingStationBlockEntity station = build(h);
        station.setUnloads(true);
        h.setBlock(ITEMS.west(), Blocks.CHEST);
        ElectricTests.carry(h, ITEMS, ITEMS.west());
        TankCart oil = cart(h, ModEntities.TANK_CART.get(), 4.5, 3);
        MinecartChest chest = cart(h, EntityType.CHEST_MINECART, 2.9, 3);
        couple(h, chest);
        oil.tank.setFluid(new FluidStack(ModFluids.DIESEL.source, 20_000));
        chest.setItem(3, new ItemStack(Items.IRON_INGOT, 50));
        IFluidHandler tank = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(FLUIDS), Direction.UP);
        h.assertTrue(tank.fill(new FluidStack(ModFluids.DIESEL.source, 1000), DO) == 0, "takes nothing while it unloads");
        h.succeedWhen(() -> {
            ChestBlockEntity there = h.getBlockEntity(ITEMS.west());
            h.assertTrue(oil.tank.isEmpty() && station.tank.getFluidAmount() == 20_000, "the oil should wait in the station, has " + station.tank.getFluidAmount());
            h.assertTrue(chest.isEmpty() && there.countItem(Items.IRON_INGOT) == 50, "the iron should be in the chest, has " + there.countItem(Items.IRON_INGOT));
        });
    }

    /** A train that rolls through keeps what it has, and so does one under a station with a leg missing. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void loadingStationWaitsForAStandingTrain(GameTestHelper h) {
        LoadingStationBlockEntity station = build(h);
        station.tank.setFluid(new FluidStack(ModFluids.DIESEL.source, 10_000));
        h.setBlock(AT.above().west(), Blocks.AIR);
        TankCart oil = cart(h, ModEntities.TANK_CART.get(), 4.5, 3);
        h.runAfterDelay(30, () -> {
            h.assertTrue(oil.tank.isEmpty(), "not while a leg is missing");
            h.setBlock(AT.above().west(), ModBlocks.STEEL_BEAM.get());
            oil.setPos(h.absoluteVec(new Vec3(1.5, 2.0625, 3.5)));
            oil.setDeltaMovement(0.3, 0, 0);
        });
        h.onEachTick(() -> {
            if (oil.getDeltaMovement().horizontalDistance() > 0.05) {
                h.assertTrue(oil.tank.isEmpty(), "not while it rolls");
            }
        });
        h.runAfterDelay(100, h::succeed);
    }

    /** A mixed train keeps what this stop doesn't want. A bucket in the filter means its liquid, and pictures cost nothing. */
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void loadingStationTakesOnlyItsShare(GameTestHelper h) {
        LoadingStationBlockEntity station = build(h);
        station.setUnloads(true);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        PanelMenu menu = new PanelMenu(0, player.getInventory(), station);
        menu.setCarried(new ItemStack(Items.IRON_INGOT, 5));
        menu.clicked(menu.firstPicture, 0, ClickType.PICKUP, player);
        h.assertTrue(menu.getCarried().getCount() == 5 && station.wanted.getStackInSlot(0).getCount() == 1, "only a picture");
        menu.setCarried(ItemStack.EMPTY);
        menu.clicked(menu.firstPicture, 0, ClickType.SWAP, player);
        menu.clicked(menu.firstPicture, 0, ClickType.THROW, player);
        h.assertTrue(player.getInventory().isEmpty() && station.wanted.getStackInSlot(0).is(Items.IRON_INGOT), "nobody can take it out");
        TankCart oil = cart(h, ModEntities.TANK_CART.get(), 4.5, 3);
        MinecartChest chest = cart(h, EntityType.CHEST_MINECART, 2.9, 3);
        couple(h, chest);
        oil.tank.setFluid(new FluidStack(ModFluids.DIESEL.source, 5000));
        chest.setItem(3, new ItemStack(Items.COAL, 50));
        chest.setItem(4, new ItemStack(Items.IRON_INGOT, 50));
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(chest.countItem(Items.IRON_INGOT) == 0, "iron belongs here"))
                .thenExecuteAfter(40, () -> h.assertTrue(chest.countItem(Items.COAL) == 50 && oil.tank.getFluidAmount() == 5000, "all else goes on"))
                .thenExecute(() -> {
                    menu.setCarried(ModFluids.DIESEL.bucket.toStack());
                    menu.clicked(menu.firstPicture + 1, 0, ClickType.PICKUP, player);
                    h.assertTrue(station.saveWithoutMetadata(h.getLevel().registryAccess()).getCompound("wanted").getList("Items", 10).size() == 2, "it is saved");
                })
                .thenWaitUntil(() -> h.assertTrue(oil.tank.isEmpty() && station.tank.getFluidAmount() == 5000, "now the diesel, too"))
                .thenExecute(() -> {
                    h.assertTrue(chest.countItem(Items.COAL) == 50, "but no coal");
                    station.setUnloads(false);
                    IItemHandler hatch = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(ITEMS), Direction.UP);
                    IFluidHandler tank = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(FLUIDS), Direction.UP);
                    station.tank.setFluid(FluidStack.EMPTY);
                    h.assertTrue(tank.fill(new FluidStack(ModFluids.DEUTERIUM, 100), IFluidHandler.FluidAction.SIMULATE) == 0, "no gas");
                    ItemStack gas = ModItems.TANKS.getFirst().toStack();
                    gas.set(ModDataComponents.FLUID, SimpleFluidContent.copyOf(new FluidStack(ModFluids.DEUTERIUM, 1000)));
                    station.wanted.setStackInSlot(2, gas);
                    h.assertTrue(tank.fill(new FluidStack(ModFluids.DEUTERIUM, 100), IFluidHandler.FluidAction.SIMULATE) == 100, "a tank stands for its gas");
                    h.assertTrue(hatch.insertItem(8, new ItemStack(Items.COAL), true).getCount() == 1 && hatch.insertItem(8, new ItemStack(Items.IRON_INGOT), true).isEmpty(), "the same for loading");
                })
                .thenSucceed();
    }

    /** High above the arena, because it needs more room. The station rail lies right under it, so that the train may come from both sides. */
    private static LoadingStationBlockEntity stop(GameTestHelper h, int x, String name) {
        return stop(h, new BlockPos(x, HIGH, 1), name);
    }

    private static LoadingStationBlockEntity stop(GameTestHelper h, BlockPos at, String name) {
        ElectricTests.build(h, at, ModBlocks.LOADING_STATION.get());
        h.setBlock(at.west(), ModBlocks.ITEM_HATCH.get());
        h.setBlock(at.east(), ModBlocks.FLUID_HATCH.get());
        BlockPos rail = h.absolutePos(at.south(2));
        h.getLevel().setBlock(rail, ModBlocks.STATION_RAIL.get().defaultBlockState().setValue(StraightRailBlock.SHAPE, RailShape.EAST_WEST), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        Stations.name(h.getLevel(), rail, name);
        return h.getBlockEntity(at);
    }

    /** What a mixed train is for: iron and diesel leave it at two different stops, copper rides along (coal would go into the locomotive), and the second round is like the first. */
    @GameTest(template = "empty", timeoutTicks = 6000, batch = "goods_line")
    public static void mixedTrainServesSeveralStops(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        int length = 40, rounds = 2;
        List<ChunkPos> chunks = ChunkPos.rangeClosed(new ChunkPos(h.absolutePos(BlockPos.ZERO)), new ChunkPos(h.absolutePos(new BlockPos(length, 0, 8)))).toList();
        chunks.forEach(chunk -> level.setChunkForced(chunk.x, chunk.z, true));
        for (int x = 0; x < length; x++) {
            BlockPos pos = new BlockPos(x, HIGH, 3);
            h.setBlock(pos.below(), Blocks.STONE);
            level.setBlock(h.absolutePos(pos), Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.EAST_WEST), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        LoadingStationBlockEntity mine = stop(h, 6, "goods mine"), works = stop(h, 20, "goods works"), port = stop(h, 34, "goods port");
        works.setUnloads(true);
        works.wanted.setStackInSlot(0, new ItemStack(Items.IRON_INGOT));
        port.setUnloads(true);
        port.wanted.setStackInSlot(0, ModFluids.DIESEL.bucket.toStack());
        h.setBlock(new BlockPos(18, HIGH, 1), Blocks.CHEST);
        ElectricTests.carry(h, new BlockPos(19, HIGH, 1), new BlockPos(18, HIGH, 1));

        SteamLocomotive locomotive = up(h, ModEntities.LOCOMOTIVE.get(), 4.5);
        locomotive.fuel.insertItem(0, new ItemStack(Items.COAL, 20), false);
        locomotive.water.fill(new FluidStack(Fluids.WATER, 4000), DO);
        MinecartChest chest = up(h, EntityType.CHEST_MINECART, 2.9);
        couple(h, chest);
        TankCart oil = up(h, ModEntities.TANK_CART.get(), 1.3);
        couple(h, oil);
        ItemStack schedule = new ItemStack(ModItems.TRAIN_SCHEDULE.get());
        schedule.set(ModDataComponents.SCHEDULE, new Schedule(Stream.of("goods mine", "goods works", "goods port").map(name -> new Schedule.Stop(name, Schedule.Leave.DONE)).toList()));
        locomotive.exchange(schedule);

        IItemHandler items = level.getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(new BlockPos(5, HIGH, 1)), Direction.UP);
        IFluidHandler tank = level.getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(new BlockPos(7, HIGH, 1)), Direction.UP);
        GameTestSequence sequence = h.startSequence().thenIdle(5);
        for (int round = 1; round <= rounds; round++) {
            int now = round;
            sequence.thenExecute(() -> {
                boolean fits = items.insertItem(0, new ItemStack(Items.IRON_INGOT, 40), false).isEmpty() && items.insertItem(1, new ItemStack(Items.COPPER_INGOT, 10), false).isEmpty();
                h.assertTrue(fits && tank.fill(new FluidStack(ModFluids.DIESEL.source, 6000), DO) == 6000, "the mine should have room in round " + now);
                if (now == 1) {
                    locomotive.start(-90);
                }
            }).thenWaitUntil(() -> {
                ChestBlockEntity there = h.getBlockEntity(new BlockPos(18, HIGH, 1));
                h.assertTrue(there.countItem(Items.IRON_INGOT) == 40 * now && port.tank.getFluidAmount() == 6000 * now, "round " + now + ": " + there.countItem(Items.IRON_INGOT) + " iron at the works, "
                        + port.tank.getFluidAmount() + " mB in the port, train at " + (locomotive.getX() - h.absolutePos(BlockPos.ZERO).getX()) + " to " + locomotive.nextStop().station());
                h.assertTrue(there.countItem(Items.COPPER_INGOT) == 0 && chest.countItem(Items.COPPER_INGOT) == 10 * now && chest.countItem(Items.IRON_INGOT) == 0 && oil.tank.isEmpty() && works.tank.isEmpty(), "only the copper should stay on the train, but it has "
                        + chest.countItem(Items.COPPER_INGOT) + " copper, " + chest.countItem(Items.IRON_INGOT) + " iron and " + oil.tank.getFluidAmount() + " mB in round " + now + ", the works " + there.countItem(Items.COPPER_INGOT) + " copper and " + works.tank.getFluidAmount() + " mB");
            });
        }
        sequence.thenExecute(() -> {
            List.of(locomotive, chest, oil).forEach(Entity::discard);
            BlockPos.betweenClosed(new BlockPos(0, HIGH - 1, 0), new BlockPos(length, HIGH + 5, 6)).forEach(pos -> level.setBlock(h.absolutePos(pos), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
            chunks.forEach(chunk -> level.setChunkForced(chunk.x, chunk.z, false));
        }).thenSucceed();
    }

    /** Four tank carts fetch diesel from far away. Nobody is near, and nothing is loaded but what the train loads itself. */
    @GameTest(template = "empty", batch = "far_line", timeoutTicks = 60000)
    public static void trainFetchesOilFromFarAway(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        int length = 1000;
        BlockPos start = new BlockPos(0, HIGH, 7000), home = start.offset(20, 0, -2), well = start.offset(length - 20, 0, -2);
        List<ChunkPos> chunks = ChunkPos.rangeClosed(new ChunkPos(h.absolutePos(start.north(8))), new ChunkPos(h.absolutePos(start.offset(length, 0, 8)))).toList();
        chunks.forEach(c -> level.setChunkForced(c.x, c.z, true));
        List<AbstractMinecart> train = new ArrayList<>();
        int[] brought = new int[1], unloaded = new int[1];
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(chunks.stream().allMatch(c -> level.getChunkSource().getChunkNow(c.x, c.z) != null), "loads"))
                .thenExecute(() -> {
                    for (int x = 0; x < length; x++) {
                        BlockPos pos = h.absolutePos(start.east(x));
                        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), STILL);
                        level.setBlock(pos, Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.EAST_WEST), STILL);
                    }
                    stop(h, home, "far home").setUnloads(true);
                    stop(h, well, "far well");
                    for (int i = 0; i < 5; i++) {
                        AbstractMinecart cart = i == 0 ? ModEntities.DIESEL_LOCOMOTIVE.get().create(level) : ModEntities.TANK_CART.get().create(level);
                        cart.setPos(h.absoluteVec(new Vec3(20.5 - 1.6 * i, HIGH + 0.0625, start.getZ() + 0.5)));
                        level.addFreshEntity(cart);
                        train.add(cart);
                    }
                })
                .thenWaitUntil(() -> h.assertTrue(train.stream().allMatch(cart -> level.getEntity(cart.getUUID()) == cart), "all are there"))
                .thenExecute(() -> {
                    train.subList(1, 5).reversed().forEach(cart -> couple(h, cart));
                    DieselLocomotive engine = (DieselLocomotive) train.getFirst();
                    engine.diesel.fill(new FluidStack(ModFluids.DIESEL.source, 16_000), DO);
                    ItemStack schedule = new ItemStack(ModItems.TRAIN_SCHEDULE.get());
                    schedule.set(ModDataComponents.SCHEDULE, new Schedule(List.of(new Schedule.Stop("far well", Schedule.Leave.FULL), new Schedule.Stop("far home", Schedule.Leave.EMPTY))));
                    engine.exchange(schedule);
                    engine.start(-90);
                })
                .thenWaitUntil(() -> h.assertTrue(train.getFirst().getX() > h.absolutePos(home).getX() + 2, "sets off")) // before its first tick it loads nothing
                .thenExecute(() -> chunks.forEach(c -> level.setChunkForced(c.x, c.z, false)))
                .thenWaitUntil(() -> {
                    BlockPos a = h.absolutePos(well), b = h.absolutePos(home);
                    if (level.getChunkSource().getChunkNow(a.getX() >> 4, a.getZ() >> 4) != null && level.getBlockEntity(a) instanceof LoadingStationBlockEntity there) {
                        there.tank.setFluid(new FluidStack(ModFluids.DIESEL.source, there.tank.getCapacity()));
                    } else {
                        unloaded[0]++;
                    }
                    if (level.getChunkSource().getChunkNow(b.getX() >> 4, b.getZ() >> 4) != null && level.getBlockEntity(b) instanceof LoadingStationBlockEntity there && !there.tank.isEmpty()) {
                        brought[0] += there.tank.getFluidAmount();
                        there.tank.setFluid(FluidStack.EMPTY);
                    }
                    h.assertTrue(brought[0] == 128_000, "should bring all four carts, has " + brought[0] + " mB, is at " + train.getFirst().blockPosition().subtract(h.absolutePos(start)).toShortString());
                })
                .thenExecute(() -> {
                    h.assertTrue(unloaded[0] > 500, "the well should be left alone most of the time, was for " + unloaded[0] + " ticks");
                    train.forEach(Entity::discard);
                    chunks.forEach(c -> level.setChunkForced(c.x, c.z, true));
                })
                .thenWaitUntil(() -> h.assertTrue(chunks.stream().allMatch(c -> level.getChunkSource().getChunkNow(c.x, c.z) != null), "loads again"))
                .thenExecute(() -> {
                    BlockPos.betweenClosed(h.absolutePos(start.offset(0, -1, -4)), h.absolutePos(start.offset(length, 6, 4))).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), STILL | Block.UPDATE_SUPPRESS_DROPS));
                    chunks.forEach(c -> level.setChunkForced(c.x, c.z, false));
                })
                .thenSucceed();
    }

    private static <T extends AbstractMinecart> T up(GameTestHelper h, EntityType<T> type, double x) {
        T cart = type.create(h.getLevel());
        cart.setPos(h.absoluteVec(new Vec3(x, HIGH + 0.0625, 3.5)));
        h.getLevel().addFreshEntity(cart);
        return cart;
    }
}
