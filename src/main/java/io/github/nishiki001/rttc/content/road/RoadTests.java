package io.github.nishiki001.rttc.content.road;

import java.util.List;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.machine.VehicleItem;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class RoadTests {
    private RoadTests() {}

    private static void floor(GameTestHelper h, Block block) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, block));
    }

    private static RoadCar car(GameTestHelper h, double x, double z, float yaw) {
        RoadCar car = VehicleItem.at(ModEntities.ROAD_CAR.get(), h.getLevel(), h.absoluteVec(new Vec3(x, 2, z)), yaw);
        h.getLevel().addFreshEntity(car);
        return car;
    }

    /** Its speed after so many ticks ahead, always from the same place. */
    private static double speed(RoadCar car, int ticks) {
        Vec3 start = car.position();
        for (int i = 0; i < ticks; i++) {
            car.drive(1, 0);
            car.setPos(start);
        }
        return car.getDeltaMovement().horizontalDistance();
    }

    /** Not without diesel; fast on asphalt, also with paint on it, and slow on grass. */
    @GameTest(template = "empty")
    public static void carNeedsRoad(GameTestHelper h) {
        floor(h, ModBlocks.ASPHALT.get());
        RoadCar car = car(h, 4, 4, 0);
        h.runAfterDelay(5, () -> {
            h.assertTrue(speed(car, 20) == 0, "no diesel");
            car.diesel.fill(new FluidStack(ModFluids.DIESEL.source, 1000), IFluidHandler.FluidAction.EXECUTE);
        });
        h.runAfterDelay(8, () -> {
            double road = speed(car, 80);
            floor(h, Blocks.GRASS_BLOCK);
            double rough = speed(car, 200);
            h.assertTrue(Math.abs(road - RoadCar.ROAD) < 0.03 && Math.abs(rough - RoadCar.ROUGH) < 0.03, "road " + road + ", grass " + rough);
            h.succeed();
        });
    }

    /** Up a block, but not up two. */
    @GameTest(template = "empty")
    public static void carClimbs(GameTestHelper h) {
        floor(h, Blocks.STONE);
        BlockPos.betweenClosed(0, 2, 4, 7, 2, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        BlockPos.betweenClosed(0, 3, 7, 7, 4, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        Vec3 ahead = h.absoluteVec(new Vec3(4, 2, 5)).subtract(h.absoluteVec(new Vec3(4, 2, 2)));
        RoadCar car = car(h, 4, 1.5, (float) Math.toDegrees(Math.atan2(-ahead.x, ahead.z)));
        car.diesel.fill(new FluidStack(ModFluids.DIESEL.source, 1000), IFluidHandler.FluidAction.EXECUTE);
        h.runAfterDelay(5, () -> {
            for (int i = 0; i < 60; i++) {
                car.drive(1, 0);
            }
            double up = car.getY() - h.absolutePos(new BlockPos(0, 2, 0)).getY();
            h.assertTrue(Math.abs(up - 1) < 0.01 && car.getDeltaMovement().horizontalDistance() < 0.05, "should stand on the step in front of the wall, is at " + up);
            h.succeed();
        });
    }

    /** Colour, a bucket, two seats, and it keeps everything when it is picked up. */
    @GameTest(template = "empty")
    public static void carKeepsItsColour(GameTestHelper h) {
        floor(h, Blocks.STONE);
        RoadCar car = car(h, 4, 4, 0);
        Player player = h.makeMockPlayer(GameType.SURVIVAL), friend = h.makeMockPlayer(GameType.SURVIVAL), third = h.makeMockPlayer(GameType.SURVIVAL);
        List.of(player, friend, third).forEach(guest -> guest.setPos(car.position()));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BLUE_DYE));
        car.interact(player, InteractionHand.MAIN_HAND);
        h.assertTrue(car.colour() == DyeColor.BLUE && player.getMainHandItem().isEmpty(), "blue");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModFluids.DIESEL.bucket.get()));
        car.interact(player, InteractionHand.MAIN_HAND);
        h.assertTrue(player.getMainHandItem().is(Items.BUCKET), "should take the diesel");
        car.interact(player, InteractionHand.OFF_HAND);
        car.interact(friend, InteractionHand.MAIN_HAND);
        car.interact(third, InteractionHand.MAIN_HAND);
        h.assertTrue(car.getControllingPassenger() == player && friend.getVehicle() == car && third.getVehicle() == null, "two seats");
        player.stopRiding();
        friend.stopRiding();
        h.assertTrue(player.distanceTo(car) < 2, "should stand beside it");
        car.hurt(h.getLevel().damageSources().playerAttack(player), 100);
        var item = h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, car.getBoundingBox().inflate(3)).getFirst();
        h.assertTrue(item.getItem().is(ModItems.ROAD_CAR), "should drop itself");
        player.setItemInHand(InteractionHand.MAIN_HAND, item.getItem().copy());
        item.discard();
        player.moveTo(h.absoluteVec(new Vec3(4, 4, 4)));
        player.setXRot(90);
        player.getMainHandItem().use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        RoadCar again = h.getEntities(ModEntities.ROAD_CAR.get()).getFirst();
        h.assertTrue(again.colour() == DyeColor.BLUE && again.status().getString().contains("1.0"), "should be the same car: " + again.status().getString());
        h.succeed();
    }

    /** Only while there is some, and no more than fits. */
    @GameTest(template = "empty")
    public static void fuelPumpFillsCars(GameTestHelper h) {
        floor(h, Blocks.STONE);
        BlockPos at = new BlockPos(1, 2, 1);
        h.setBlock(at, ModBlocks.FUEL_PUMP.get());
        FuelPumpBlockEntity pump = h.getBlockEntity(at);
        RoadCar car = car(h, 4, 3, 0);
        pump.tank.fill(new FluidStack(ModFluids.DIESEL.source, 5500), IFluidHandler.FluidAction.EXECUTE);
        pump.pump();
        h.assertTrue(pump.tank.getFluidAmount() == 4500, "a bucket at a time");
        for (int i = 0; i < 5; i++) {
            pump.pump();
        }
        h.assertTrue(pump.tank.getFluidAmount() == 1500 && car.status().getString().contains("4.0"), "should be full, " + car.status().getString());
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void markingsNeedGround(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at.below(), ModBlocks.ASPHALT.get());
        h.setBlock(at, ModBlocks.ROAD_ARROW.get());
        h.setBlock(at.below(), Blocks.AIR);
        h.assertBlockPresent(Blocks.AIR, at);
        h.succeed();
    }

    /** Each on their own side, whichever way the car stands; on the other one if there is a wall. */
    @GameTest(template = "empty")
    public static void peopleGetOutBesideTheCar(GameTestHelper h) {
        floor(h, ModBlocks.ASPHALT.get());
        for (int turn = 0; turn < 4; turn++) {
            RoadCar car = h.spawn(ModEntities.ROAD_CAR.get(), new BlockPos(3, 2, 3));
            car.setYRot(90 * turn);
            Player driver = h.makeMockPlayer(GameType.SURVIVAL), other = h.makeMockPlayer(GameType.SURVIVAL);
            driver.setPos(car.position());
            other.setPos(car.position());
            h.assertTrue(driver.startRiding(car) && other.startRiding(car), "two seats");
            car.positionRider(driver);
            car.positionRider(other);
            Vec3 left = car.getDismountLocationForPassenger(driver).subtract(car.position()), right = car.getDismountLocationForPassenger(other).subtract(car.position());
            Vec3 seat = driver.position().subtract(car.position()).multiply(1, 0, 1);
            h.assertTrue(left.dot(seat) > 0 && right.dot(seat) < 0, "on the wrong side at " + 90 * turn + ": " + left + " and " + right);
            BlockPos wall = BlockPos.containing(car.position().add(left));
            h.getLevel().setBlockAndUpdate(wall, Blocks.STONE.defaultBlockState());
            h.getLevel().setBlockAndUpdate(wall.above(), Blocks.STONE.defaultBlockState());
            h.getLevel().setBlockAndUpdate(wall.above(2), Blocks.STONE.defaultBlockState());
            h.assertTrue(car.getDismountLocationForPassenger(driver).subtract(car.position()).dot(seat) < 0, "on the other side of a wall");
            for (int up = 0; up < 3; up++) {
                h.getLevel().removeBlock(wall.above(up), false);
            }
            driver.stopRiding();
            other.stopRiding();
            car.discard();
        }
        h.succeed();
    }

    private static void at(GameTestHelper h, ServerPlayer player, double x, double z) {
        Vec3 there = h.absoluteVec(new Vec3(x, 2, z));
        player.setPos(there.x, there.y, there.z);
    }

    /** A lap counts when it has led away, also for somebody too fast to touch the line; the times stay when a part of the line goes. */
    @GameTest(template = "empty", timeoutTicks = 100, batch = "laps") // the player goes far away, and would pick up what lies in other tests
    public static void finishLineTimesLaps(GameTestHelper h) {
        floor(h, Blocks.STONE);
        for (int x = 2; x <= 4; x++) {
            h.setBlock(new BlockPos(x, 2, 3), ModBlocks.FINISH_LINE.get());
        }
        BlockPos middle = new BlockPos(3, 2, 3);
        FinishLineBlock block = ModBlocks.FINISH_LINE.get();
        FinishLineBlockEntity line = block.first(h.getLevel(), h.absolutePos(middle), h.getBlockState(middle));
        h.assertTrue(line == block.first(h.getLevel(), h.absolutePos(middle.west()), h.getBlockState(middle)) && line == block.first(h.getLevel(), h.absolutePos(middle.east()), h.getBlockState(middle)), "three are one line");
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setNoGravity(true);
        Runnable touch = () -> h.getBlockState(middle).entityInside(h.getLevel(), h.absolutePos(middle), player);
        at(h, player, 3.5, 3.5);
        touch.run();
        h.runAfterDelay(3, () -> {
            touch.run();
            h.assertTrue(line.best().isEmpty(), "standing on the line is no lap");
            at(h, player, 3.5, 3.5 + FinishLineBlockEntity.AWAY + 9);
        });
        h.runAfterDelay(20, () -> at(h, player, 3.5, 7.5)); // too far for a tick: teleported, but not over the line
        h.runAfterDelay(23, () -> {
            h.assertTrue(line.best().isEmpty(), "it hasn't come back yet");
            at(h, player, 3.5, 0.5);
        });
        h.runAfterDelay(26, () -> {
            h.assertTrue(line.best().size() == 1 && Math.abs(line.best().getFirst().score() - 21) <= 2, "a lap of about 21 ticks, got " + line.best());
            touch.run();
            h.assertTrue(line.best().getFirst().score() > 10, "going back at once is no lap");
            h.getLevel().getServer().getPlayerList().remove(player);
            Reading reading = line.reading();
            h.assertTrue(reading.list().size() == 1 && reading.list().getFirst().right().startsWith("0:01."), "a board shows it, got " + reading);
            h.destroyBlock(middle.west());
            h.destroyBlock(middle.west()); // nothing there any more
            FinishLineBlockEntity left = block.first(h.getLevel(), h.absolutePos(middle), h.getBlockState(middle));
            h.assertTrue(left != line && left.best().size() == 1, "the next block has the times");
            h.setBlock(middle.west(), block);
            FinishLineBlockEntity again = block.first(h.getLevel(), h.absolutePos(middle), h.getBlockState(middle));
            h.assertTrue(again != left && again.best().size() == 1 && left.best().isEmpty(), "a new first block takes them");
            FinishLineBlockEntity loaded = new FinishLineBlockEntity(again.getBlockPos(), again.getBlockState());
            loaded.loadWithComponents(again.saveWithoutMetadata(h.getLevel().registryAccess()), h.getLevel().registryAccess());
            h.assertTrue(loaded.best().equals(again.best()), "they are saved");
            h.assertTrue(FinishLineBlockEntity.time(1269).equals("1:03.45"), "got " + FinishLineBlockEntity.time(1269));
            h.succeed();
        });
    }

    /** With a driver, diesel and its blade down, on a stone floor. It faces along z of the test. */
    private static Bulldozer bulldozer(GameTestHelper h, ServerPlayer driver) {
        floor(h, Blocks.STONE);
        Vec3 ahead = h.absoluteVec(new Vec3(4, 2, 5)).subtract(h.absoluteVec(new Vec3(4, 2, 2)));
        Bulldozer dozer = VehicleItem.at(ModEntities.BULLDOZER.get(), h.getLevel(), h.absoluteVec(new Vec3(3.5, 2, 2.5)), (float) Math.toDegrees(Math.atan2(-ahead.x, ahead.z)));
        h.getLevel().addFreshEntity(dozer);
        dozer.diesel.fill(new FluidStack(ModFluids.DIESEL.source, 1000), IFluidHandler.FluidAction.EXECUTE);
        driver.setPos(dozer.position());
        driver.startRiding(dozer);
        h.assertTrue(dozer.lower(false).equals("down"), "the blade should go down");
        return dozer;
    }

    /** Ground goes into the hold, and out of it into holes. What is built stays, and so does what is higher or beside. */
    @GameTest(template = "empty")
    public static void bulldozerLevels(GameTestHelper h) {
        ServerPlayer driver = h.makeMockServerPlayerInLevel();
        Bulldozer dozer = bulldozer(h, driver);
        BlockPos.betweenClosed(1, 2, 4, 5, 5, 4).forEach(pos -> h.setBlock(pos, Blocks.DIRT));
        h.setBlock(3, 3, 4, Blocks.OAK_PLANKS);
        h.setBlock(4, 2, 4, Blocks.CHEST);
        h.setBlock(3, 1, 4, Blocks.AIR);
        dozer.work(h.getLevel(), driver);
        h.assertBlockPresent(Blocks.OAK_PLANKS, 3, 3, 4);
        h.assertBlockPresent(Blocks.CHEST, 4, 2, 4);
        h.assertBlockPresent(Blocks.DIRT, 3, 5, 4);
        h.assertBlockPresent(Blocks.DIRT, 1, 2, 4);
        h.assertBlockPresent(Blocks.DIRT, 3, 1, 4);
        h.assertBlockPresent(Blocks.AIR, 2, 2, 4);
        h.assertBlockPresent(Blocks.AIR, 4, 4, 4);
        h.assertTrue(dozer.cargo.countItem(Items.DIRT) == 6, "should have 7 less the one in the hole, has " + dozer.cargo.countItem(Items.DIRT));
        driver.disconnect();
        h.getLevel().getServer().getPlayerList().remove(driver);
        h.succeed();
    }

    /** A full hold takes nothing more, and it goes down one block and no further. */
    @GameTest(template = "empty")
    public static void bulldozerGoesDeeper(GameTestHelper h) {
        ServerPlayer driver = h.makeMockServerPlayerInLevel();
        Bulldozer dozer = bulldozer(h, driver);
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> {
            h.setBlock(pos, Blocks.DIRT);
            h.setBlock(pos.below(), Blocks.STONE);
        });
        h.assertTrue(dozer.lower(true).equals("deeper") && dozer.lower(true).equals("deeper"), "should go deeper");
        for (int slot = 0; slot < dozer.cargo.getContainerSize(); slot++) {
            dozer.cargo.setItem(slot, new ItemStack(Items.STICK));
        }
        dozer.work(h.getLevel(), driver);
        h.assertBlockPresent(Blocks.DIRT, 3, 1, 4);
        dozer.cargo.clearContent();
        dozer.work(h.getLevel(), driver);
        dozer.work(h.getLevel(), driver);
        h.assertBlockPresent(Blocks.AIR, 3, 1, 4);
        h.assertBlockPresent(Blocks.STONE, 3, 0, 4);
        h.assertTrue(dozer.lower(false).equals("up") && dozer.maxUpStep() == 1, "should go up again");
        driver.disconnect();
        h.getLevel().getServer().getPlayerList().remove(driver);
        h.succeed();
    }

    /** Far from the others: the wheel takes a hill as wide as it swings, but no house, and makes room for ores by itself. */
    @GameTest(template = "empty", batch = "excavator", timeoutTicks = 200)
    public static void excavatorEatsHills(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos at = h.absolutePos(BlockPos.ZERO).offset(0, 0, 8600).atY(60);
        List<ChunkPos> chunks = ChunkPos.rangeClosed(new ChunkPos(at), 2).toList();
        chunks.forEach(c -> level.setChunkForced(c.x, c.z, true));
        int quiet = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
        BlockPos.betweenClosed(at.offset(-9, -1, -4), at.offset(9, -1, 13)).forEach(pos -> level.setBlock(pos, Blocks.STONE.defaultBlockState(), quiet));
        BlockPos.betweenClosed(at.offset(-9, 0, 4), at.offset(9, 7, 13)).forEach(pos -> level.setBlock(pos, Blocks.STONE.defaultBlockState(), quiet));
        BlockPos ore = at.offset(0, 2, 8), house = at.offset(1, 1, 7), hole = at.offset(1, -1, 4);
        level.setBlock(ore, Blocks.COAL_ORE.defaultBlockState(), quiet);
        level.setBlock(house, Blocks.OAK_PLANKS.defaultBlockState(), quiet);
        level.setBlock(hole, Blocks.AIR.defaultBlockState(), quiet);
        ServerPlayer driver = h.makeMockServerPlayerInLevel();
        Excavator excavator = VehicleItem.at(ModEntities.EXCAVATOR.get(), level, Vec3.atBottomCenterOf(at), 0); // looks south
        excavator.lower(false);
        for (int slot = 0; slot < excavator.cargo.getContainerSize(); slot++) {
            excavator.cargo.setItem(slot, new ItemStack(slot < 2 ? Items.COBBLESTONE : Items.STICK, 64));
        }
        for (int phase = 0; phase < 400; phase++) {
            excavator.swingTo(phase % 200);
            excavator.work(level, driver);
        }
        h.assertTrue(level.getBlockState(house).is(Blocks.OAK_PLANKS), "should leave the house alone");
        h.assertTrue(level.getBlockState(ore).isAir() && excavator.cargo.countItem(Items.COAL) == 1, "should have the coal, has " + excavator.cargo.countItem(Items.COAL));
        h.assertTrue(!level.getBlockState(hole).isAir(), "should fill the hole");
        for (int side = -5; side <= 5; side++) {
            for (int up = 0; up < 7; up++) {
                BlockPos pos = at.offset(side, up, 9);
                h.assertTrue(level.getBlockState(pos).isAir(), "should be free " + side + " to the side and " + up + " up");
            }
        }
        h.assertTrue(level.getBlockState(at.offset(0, 7, 8)).is(Blocks.STONE) && level.getBlockState(at.offset(8, 1, 9)).is(Blocks.STONE), "should leave what is out of reach");
        for (int slot = 0; slot < excavator.cargo.getContainerSize(); slot++) {
            excavator.cargo.setItem(slot, new ItemStack(Items.STICK, 64));
        }
        level.setBlock(ore, Blocks.COAL_ORE.defaultBlockState(), quiet);
        excavator.swingTo(0);
        excavator.work(level, driver);
        h.assertTrue(level.getBlockState(ore).is(Blocks.COAL_ORE), "should stop when there is no room");
        BlockPos.betweenClosed(at.offset(-9, -1, -4), at.offset(9, 7, 13)).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), quiet));
        chunks.forEach(c -> level.setChunkForced(c.x, c.z, false));
        driver.disconnect();
        level.getServer().getPlayerList().remove(driver);
        h.succeed();
    }

    private static Walker walker(GameTestHelper h, Vec3 at) {
        Walker walker = VehicleItem.at(ModEntities.WALKER.get(), h.getLevel(), h.absoluteVec(at), 0); // looks south
        walker.diesel.fill(new FluidStack(ModFluids.DIESEL.source, 1000), IFluidHandler.FluidAction.EXECUTE);
        h.getLevel().addFreshEntity(walker);
        return walker;
    }

    /** Over a step of two blocks but not of three, and up in the air. */
    @GameTest(template = "empty", batch = "walker")
    public static void walkerClimbsAndJumps(GameTestHelper h) {
        BlockPos.betweenClosed(0, 0, 0, 7, 0, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        Walker walker = walker(h, new Vec3(3.5, 1, 1.5));
        h.startSequence().thenIdle(3).thenExecute(() -> {
            BlockPos.betweenClosed(0, 1, 4, 7, 2, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
            double floor = h.absolutePos(new BlockPos(0, 1, 0)).getY(), highest = 0;
            for (int i = 0; i < 40; i++) {
                walker.walk(1, 0, false);
            }
            h.assertTrue(walker.getY() == floor + 2, "should step up two blocks, is " + (walker.getY() - floor) + " up");
            walker.walk(0, 0, true);
            for (int i = 0; i < 60; i++) {
                walker.walk(0, 0, false);
                highest = Math.max(highest, walker.getY());
            }
            h.assertTrue(highest > floor + 5, "should jump more than three blocks, not " + (highest - floor - 2));
            h.assertTrue(walker.getY() == floor + 2, "should land again");
        }).thenSucceed();
    }

    /** Monsters around it are hurt when it lands. The fist hits what is in front but no pets, and the cab shields its driver. */
    @GameTest(template = "empty", batch = "walker_fights")
    public static void walkerFights(GameTestHelper h) {
        BlockPos.betweenClosed(0, 0, 0, 7, 0, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        Walker walker = walker(h, new Vec3(3.5, 1, 2));
        ServerPlayer driver = h.makeMockServerPlayerInLevel();
        driver.setPos(walker.position());
        h.startSequence().thenIdle(3).thenExecute(() -> {
            driver.startRiding(walker);
            Vec3 ahead = Vec3.directionFromRotation(0, walker.getYRot());
            var husk = h.spawnWithNoFreeWill(EntityType.HUSK, new Vec3(3.5, 1, 5));
            husk.setPos(walker.position().add(ahead.scale(2.5)));
            var wolf = h.spawnWithNoFreeWill(EntityType.WOLF, new Vec3(3.5, 1, 5));
            wolf.setPos(husk.position());
            wolf.tame(driver);
            h.assertTrue(walker.punch(h.getLevel(), driver) == 1, "should hit only the monster");
            h.assertTrue(husk.getHealth() < husk.getMaxHealth() - 8 && wolf.getHealth() == wolf.getMaxHealth(), "should hurt only the monster");
            var other = h.spawnWithNoFreeWill(EntityType.HUSK, new Vec3(3.5, 1, 5));
            other.setPos(walker.position().subtract(ahead.scale(2)));
            walker.causeFallDamage(1, 1, h.getLevel().damageSources().fall());
            h.assertTrue(other.getHealth() == other.getMaxHealth(), "a step is no stomp");
            walker.causeFallDamage(4, 1, h.getLevel().damageSources().fall());
            h.assertTrue(other.getHealth() < other.getMaxHealth(), "should hurt what is around it");
            LivingIncomingDamageEvent event = new LivingIncomingDamageEvent(driver, new DamageContainer(h.getLevel().damageSources().mobAttack(other), 8));
            Walker.onHurt(event);
            h.assertTrue(event.getAmount() == 2, "should shield its driver, lets through " + event.getAmount());
            driver.disconnect();
            h.getLevel().getServer().getPlayerList().remove(driver);
        }).thenSucceed();
    }

    /** Fast on planks, slower on grass, and faster than running on both. It needs nothing but takes no more than two. */
    @GameTest(template = "empty", batch = "bicycle")
    public static void bicycleRuns(GameTestHelper h) {
        for (boolean hard : new boolean[] {true, false}) {
            BlockPos.betweenClosed(0, 0, 0, 7, 0, 7).forEach(pos -> h.setBlock(pos, hard ? Blocks.OAK_PLANKS : Blocks.GRASS_BLOCK));
            Bicycle bicycle = VehicleItem.at(ModEntities.BICYCLE.get(), h.getLevel(), h.absoluteVec(new Vec3(4, 1, 4)), 0);
            for (int i = 0; i < 60; i++) {
                bicycle.setPos(h.absoluteVec(new Vec3(4, 1, 4))); // on the spot
                bicycle.drive(1, 0);
            }
            double speed = bicycle.getDeltaMovement().horizontalDistance(), wanted = hard ? Bicycle.HARD : Bicycle.SOFT;
            h.assertTrue(Math.abs(speed - wanted) < 0.03, "should go " + wanted + ", goes " + speed);
        }
        Bicycle bicycle = VehicleItem.at(ModEntities.BICYCLE.get(), h.getLevel(), h.absoluteVec(new Vec3(4, 1, 4)), 0);
        ServerPlayer[] riders = {h.makeMockServerPlayerInLevel(), h.makeMockServerPlayerInLevel(), h.makeMockServerPlayerInLevel()};
        for (int i = 0; i < riders.length; i++) {
            h.assertTrue(riders[i].startRiding(bicycle) == (i < 2), "seats two, not number " + (i + 1));
        }
        riders[0].getAbilities().invulnerable = false;
        riders[0].zza = 1;
        bicycle.tick();
        bicycle.setPos(bicycle.position().add(0, 0, 0.5)); // as the driver's game does
        float before = riders[0].getFoodData().getExhaustionLevel();
        bicycle.tick();
        h.assertTrue(riders[0].getFoodData().getExhaustionLevel() > before, "pedalling should tire");
        for (ServerPlayer rider : riders) {
            rider.disconnect();
            h.getLevel().getServer().getPlayerList().remove(rider);
        }
        h.succeed();
    }

    /** On at night, off by day, and it goes on looking. */
    @GameTest(template = "empty", batch = "street_lamp", timeoutTicks = 400)
    public static void streetLampShinesAtNight(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        long before = h.getLevel().getDayTime();
        h.setDayTime(18000);
        h.setBlock(at, ModBlocks.STREET_LAMP.get());
        h.startSequence().thenWaitUntil(() -> h.assertBlockProperty(at, StreetLampBlock.LIT, true)).thenExecute(() -> {
            h.assertTrue(h.getBlockState(at).getLightEmission(h.getLevel(), h.absolutePos(at)) == StreetLampBlock.LIGHT, "should shine");
            h.setDayTime(6000);
        }).thenWaitUntil(() -> h.assertBlockProperty(at, StreetLampBlock.LIT, false)).thenExecute(() -> h.getLevel().setDayTime(before)).thenSucceed();
    }

    /** Only the uppermost is a lamp, also after that has gone. */
    @GameTest(template = "empty")
    public static void streetLampsStack(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at, ModBlocks.STREET_LAMP.get());
        h.setBlock(at.above(), ModBlocks.STREET_LAMP.get());
        h.assertBlockProperty(at, StreetLampBlock.POST, true);
        h.assertBlockProperty(at.above(), StreetLampBlock.POST, false);
        h.destroyBlock(at.above());
        h.assertBlockProperty(at, StreetLampBlock.POST, false);
        h.succeed();
    }

    /** A tree falls as a whole. A wall of logs stays, and what fits into a hold without an empty slot still goes in. */
    @GameTest(template = "empty")
    public static void bulldozerKnowsTrees(GameTestHelper h) {
        ServerPlayer driver = h.makeMockServerPlayerInLevel();
        Bulldozer dozer = bulldozer(h, driver);
        BlockPos.betweenClosed(2, 2, 4, 2, 4, 4).forEach(pos -> h.setBlock(pos, Blocks.OAK_LOG));
        BlockPos.betweenClosed(4, 2, 4, 4, 5, 4).forEach(pos -> h.setBlock(pos, Blocks.BIRCH_LOG));
        BlockPos.betweenClosed(4, 6, 4, 5, 6, 4).forEach(pos -> h.setBlock(pos, Blocks.BIRCH_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.DISTANCE, pos.getX() - 3)));
        h.setBlock(3, 2, 4, Blocks.DIRT);
        for (int slot = 0; slot < dozer.cargo.getContainerSize(); slot++) {
            dozer.cargo.setItem(slot, new ItemStack(slot == 0 ? Items.DIRT : slot == 1 ? Items.BIRCH_LOG : Items.STICK));
        }
        for (int look = 0; look < 10; look++) { // it asks about one log in each
            dozer.work(h.getLevel(), driver);
        }
        BlockPos.betweenClosed(2, 2, 4, 2, 4, 4).forEach(pos -> h.assertBlockPresent(Blocks.OAK_LOG, pos));
        BlockPos.betweenClosed(4, 2, 4, 4, 5, 4).forEach(pos -> h.assertBlockPresent(Blocks.AIR, pos));
        h.assertTrue(dozer.cargo.countItem(Items.DIRT) == 2 && dozer.cargo.countItem(Items.BIRCH_LOG) == 5, "dirt and birch should fit");
        driver.disconnect();
        h.getLevel().getServer().getPlayerList().remove(driver);
        h.succeed();
    }

    /** Behind it, instead of the ground, as long as there is some, and not over what somebody has built. */
    @GameTest(template = "empty")
    public static void bulldozerPaves(GameTestHelper h) {
        ServerPlayer driver = h.makeMockServerPlayerInLevel();
        Bulldozer dozer = bulldozer(h, driver);
        h.setBlock(2, 1, 1, Blocks.OAK_PLANKS);
        dozer.work(h.getLevel(), driver);
        h.assertBlockPresent(Blocks.STONE, 3, 1, 1);
        dozer.cargo.addItem(new ItemStack(ModItems.ASPHALT.get(), 3));
        dozer.work(h.getLevel(), driver);
        h.assertBlockPresent(Blocks.OAK_PLANKS, 2, 1, 1);
        h.assertBlockPresent(ModBlocks.ASPHALT.get(), 3, 1, 1);
        h.assertBlockPresent(ModBlocks.ASPHALT.get(), 4, 1, 1);
        h.assertTrue(dozer.cargo.countItem(ModItems.ASPHALT.get()) == 1 && dozer.cargo.countItem(Items.COBBLESTONE) == 2, "2 asphalt for 2 cobblestone");
        driver.disconnect();
        h.getLevel().getServer().getPlayerList().remove(driver);
        h.succeed();
    }

    /** What was in the hold falls out once, and nothing of it is in the item. */
    @GameTest(template = "empty")
    public static void bulldozerDropsItsHold(GameTestHelper h) {
        floor(h, Blocks.STONE);
        Bulldozer dozer = VehicleItem.at(ModEntities.BULLDOZER.get(), h.getLevel(), h.absoluteVec(new Vec3(4, 2, 4)), 0);
        h.getLevel().addFreshEntity(dozer);
        dozer.cargo.setItem(3, new ItemStack(Items.DIRT, 60));
        dozer.cargo.setItem(20, new ItemStack(Items.DIRT, 40));
        dozer.destroy(dozer.getDropItem());
        int dirt = 0;
        ItemStack packed = ItemStack.EMPTY;
        for (var item : h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, dozer.getBoundingBox().inflate(3))) {
            dirt += item.getItem().is(Items.DIRT) ? item.getItem().getCount() : 0;
            packed = item.getItem().is(ModItems.BULLDOZER) ? item.getItem() : packed;
        }
        h.assertTrue(dirt == 100 && !packed.isEmpty() && !packed.toString().contains("dirt") && packed.get(net.minecraft.core.component.DataComponents.ENTITY_DATA).copyTag().getList("Items", 10).isEmpty(), "100 dirt and an empty bulldozer, not " + dirt);
        h.succeed();
    }

    private static Mower mower(GameTestHelper h, ServerPlayer driver, Direction way) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, Blocks.GRASS_BLOCK));
        Mower mower = VehicleItem.at(ModEntities.MOWER.get(), h.getLevel(), h.absoluteVec(new Vec3(3.5, 2, 3.5)), way.toYRot());
        h.getLevel().addFreshEntity(mower);
        driver.setPos(mower.position());
        driver.startRiding(mower);
        return mower;
    }

    /** What grows on it goes into the hold, but not the flowers, and the way back has another shade. */
    @GameTest(template = "empty")
    public static void mowerMakesStripes(GameTestHelper h) {
        ServerPlayer driver = h.makeMockServerPlayerInLevel();
        Mower mower = mower(h, driver, Direction.EAST);
        h.setBlock(3, 2, 3, Blocks.SHORT_GRASS);
        h.setBlock(3, 2, 4, Blocks.TALL_GRASS);
        h.setBlock(3, 3, 4, Blocks.TALL_GRASS.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
        h.setBlock(3, 2, 2, Blocks.POPPY);
        h.setBlock(6, 2, 6, Blocks.SHORT_GRASS);
        mower.work(h.getLevel(), driver);
        h.assertBlockPresent(Blocks.AIR, 3, 2, 3);
        h.assertBlockPresent(Blocks.AIR, 3, 2, 4);
        h.assertBlockPresent(Blocks.AIR, 3, 3, 4);
        h.assertBlockPresent(Blocks.POPPY, 3, 2, 2);
        h.assertBlockPresent(Blocks.SHORT_GRASS, 6, 2, 6);
        h.assertBlockPresent(Blocks.GRASS_BLOCK, 6, 1, 6);
        h.assertTrue(mower.cargo.countItem(Items.SHORT_GRASS) == 3, "should keep one and two of them, has " + mower.cargo.countItem(Items.SHORT_GRASS));
        for (int side = 2; side <= 4; side++) { // the arena may be turned, but the middle and what is beside it are the same
            h.assertBlockPresent(ModBlocks.LAWN.get(), 3, 1, side);
        }
        boolean dark = h.getBlockState(new BlockPos(3, 1, 3)).getValue(LawnBlock.DARK);
        mower.setYRot(mower.getYRot() + 180);
        mower.work(h.getLevel(), driver);
        h.assertBlockProperty(new BlockPos(3, 1, 3), LawnBlock.DARK, !dark);
        driver.disconnect();
        h.getLevel().getServer().getPlayerList().remove(driver);
        h.succeed();
    }

    /** With a full hold it still cuts, and drops nothing on the lawn. */
    @GameTest(template = "empty")
    public static void fullMowerStillMows(GameTestHelper h) {
        ServerPlayer driver = h.makeMockServerPlayerInLevel();
        Mower mower = mower(h, driver, Direction.EAST);
        for (int slot = 0; slot < mower.cargo.getContainerSize(); slot++) {
            mower.cargo.setItem(slot, new ItemStack(Items.STICK));
        }
        h.setBlock(3, 2, 3, Blocks.SHORT_GRASS);
        mower.work(h.getLevel(), driver);
        h.assertBlockPresent(Blocks.AIR, 3, 2, 3);
        h.assertItemEntityCountIs(Items.SHORT_GRASS, new BlockPos(3, 2, 3), 5, 0);
        driver.disconnect();
        h.getLevel().getServer().getPlayerList().remove(driver);
        h.succeed();
    }

    /** Bone meal lets it grow, a hoe makes farmland, and plants stand on it. */
    @GameTest(template = "empty")
    public static void lawnIsStillGrass(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 1, 3);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        h.setBlock(at, ModBlocks.LAWN.get());
        h.setBlock(at.above(), Blocks.OAK_SAPLING);
        h.setBlock(at.above().north(), Blocks.STONE);
        h.setBlock(at.above().north(), Blocks.AIR);
        h.assertBlockPresent(Blocks.OAK_SAPLING, at.above());
        h.setBlock(at.above(), Blocks.AIR);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_HOE));
        h.placeAt(player, player.getMainHandItem(), at.below(), Direction.UP);
        h.assertBlockPresent(Blocks.FARMLAND, at);
        h.setBlock(at, ModBlocks.LAWN.get());
        h.assertTrue(BoneMealItem.applyBonemeal(new ItemStack(Items.BONE_MEAL), h.getLevel(), h.absolutePos(at), player), "should take bone meal");
        h.assertBlockPresent(Blocks.GRASS_BLOCK, at);
        h.succeed();
    }

    private static Trailer trailer(GameTestHelper h, double x, double z, float yaw) {
        Trailer trailer = VehicleItem.at(ModEntities.TRAILER.get(), h.getLevel(), h.absoluteVec(new Vec3(x, 2, z)), yaw);
        h.getLevel().addFreshEntity(trailer);
        return trailer;
    }

    /** One tick in which the car goes along so far, with the trailer before it or after it. */
    private static void pull(RoadCar car, Trailer trailer, Vec3 way, boolean trailerFirst) {
        if (trailerFirst) {
            trailer.tick();
        }
        car.setPos(car.position().add(way));
        car.hitch().moved();
        if (!trailerFirst) {
            trailer.tick();
        }
    }

    /** Its bar stays on the hook, also around a corner and whichever of the two moves first; too far away it is lost. */
    @GameTest(template = "empty", batch = "trailer")
    public static void trailerFollowsCar(GameTestHelper h) {
        floor(h, Blocks.STONE);
        Vec3 ahead = h.absoluteVec(new Vec3(4, 2, 5)).subtract(h.absoluteVec(new Vec3(4, 2, 4))), side = h.absoluteVec(new Vec3(5, 2, 4)).subtract(h.absoluteVec(new Vec3(4, 2, 4)));
        float yaw = (float) Math.toDegrees(Math.atan2(-ahead.x, ahead.z)), sideYaw = (float) Math.toDegrees(Math.atan2(-side.x, side.z));
        RoadCar car = car(h, 3, 4.4, yaw);
        Trailer trailer = trailer(h, 3, 1.4, yaw);
        h.assertTrue(trailer.toggle().equals("on") && !car.hitch().isFree(), "should be hitched");
        for (int i = 0; i < 16; i++) {
            pull(car, trailer, ahead.scale(0.1), i % 2 == 0);
            double off = trailer.position().add(Vec3.directionFromRotation(0, trailer.getYRot()).scale(1.5)).distanceTo(car.hitch().place());
            h.assertTrue(off < 0.15, "the bar is " + off + " from the hook");
        }
        car.setYRot(sideYaw);
        for (int i = 0; i < 25; i++) {
            pull(car, trailer, side.scale(0.1), i % 2 == 0);
        }
        float bend = Math.abs(Mth.wrapDegrees(trailer.getYRot() - sideYaw));
        h.assertTrue(bend < 60, "should turn after the car, but is still at " + bend);
        car.setPos(car.position().add(side.scale(20)));
        trailer.tick();
        car.hitch().moved();
        h.assertTrue(trailer.tower() == null && car.hitch().isFree(), "should be lost");
        car.discard();
        trailer.discard();
        h.succeed();
    }

    /** Trailers go behind trailers, but not in a circle, and only one to a hook. One finds its car again after it was loaded. */
    @GameTest(template = "empty", batch = "trailer_train")
    public static void trailersGoInARow(GameTestHelper h) {
        floor(h, Blocks.STONE);
        Vec3 ahead = h.absoluteVec(new Vec3(4, 2, 5)).subtract(h.absoluteVec(new Vec3(4, 2, 4)));
        float yaw = (float) Math.toDegrees(Math.atan2(-ahead.x, ahead.z));
        Trailer front = trailer(h, 4, 5.5, yaw), back = trailer(h, 4, 3, yaw);
        h.assertTrue(back.toggle().equals("on"), "should go behind the other");
        h.assertTrue(front.toggle().equals("none"), "should not go in a circle");
        Trailer third = trailer(h, 5.5, 3, yaw);
        h.assertTrue(third.toggle().equals("none") || third.tower() == back.hitch(), "the hook is taken");
        third.discard();
        back.cargo.setItem(0, new ItemStack(Items.APPLE, 3));
        h.assertTrue(back.load() == 1, "should show that something is in it");
        CompoundTag tag = back.saveWithoutId(new CompoundTag());
        back.discard();
        Trailer again = ModEntities.TRAILER.get().create(h.getLevel());
        again.load(tag);
        h.getLevel().addFreshEntity(again);
        h.assertTrue(again.tower() == null, "should not know yet");
        again.tick();
        h.assertTrue(again.tower() == front.hitch() && again.cargo.getItem(0).getCount() == 3, "should find the other again and keep the apples");
        again.destroy(ModItems.TRAILER.get());
        h.assertItemEntityPresent(Items.APPLE);
        h.assertItemEntityPresent(ModItems.TRAILER.get());
        h.assertTrue(front.hitch().isFree(), "the hook should be free");
        front.discard();
        h.succeed();
    }

    /** From land over deep water, without getting wet, and up a bank that is a block higher; as fast on one as on the other. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void hovercraftCrossesWater(GameTestHelper h) {
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 2, 7, 2, 6)) {
            boolean water = pos.getX() >= 2 && pos.getX() <= 5 && pos.getZ() > 2 && pos.getZ() < 6;
            h.setBlock(pos, water ? Blocks.WATER : Blocks.STONE);
        }
        for (int z = 2; z <= 6; z++) {
            h.setBlock(new BlockPos(6, 3, z), Blocks.STONE);
            h.setBlock(new BlockPos(7, 3, z), Blocks.STONE);
        }
        Hovercraft craft = VehicleItem.at(ModEntities.HOVERCRAFT.get(), h.getLevel(), h.absoluteVec(new Vec3(1, 3, 4.5)), -90);
        h.getLevel().addFreshEntity(craft);
        craft.diesel.fill(new FluidStack(ModFluids.DIESEL.source, 1000), IFluidHandler.FluidAction.EXECUTE);
        double middle = h.absolutePos(BlockPos.ZERO).getX() + 4, floor = h.absolutePos(BlockPos.ZERO).getY();
        h.runAfterDelay(10, () -> {
            double lowest = Double.MAX_VALUE;
            for (int i = 0; i < 200 && craft.getX() < middle; i++) {
                craft.drive(1, 0);
                lowest = Math.min(lowest, craft.getY());
                h.assertTrue(!craft.isInWater(), "should stay dry");
            }
            h.assertTrue(craft.getX() >= middle && lowest > floor + 2.9, "should float, was as low as " + (lowest - floor));
            double water = speed(craft, 200);
            h.assertTrue(Math.abs(water - Hovercraft.FAST) < 0.03, "over water " + water);
            craft.setDeltaMovement(Vec3.ZERO);
            for (int i = 0; i < 60; i++) {
                craft.drive(0, 0); // nobody drives
            }
            h.assertTrue(Math.abs(craft.getY() - floor - 3.04) < 0.1 && craft.getDeltaMovement().length() < 0.01, "should rest on the water, is at " + (craft.getY() - floor));
            for (int i = 0; i < 100 && craft.getX() < middle + 2; i++) {
                craft.drive(1, 0);
            }
            h.assertTrue(craft.getX() >= middle + 2 && craft.getY() > floor + 3.9, "should climb the bank, is at " + craft.position().subtract(middle, floor, 0));
            craft.discard();
            h.succeed();
        });
    }

    /** It goes on where it was going when it turns, unlike a car. */
    @GameTest(template = "empty")
    public static void hovercraftSlides(GameTestHelper h) {
        floor(h, Blocks.GRASS_BLOCK);
        Hovercraft craft = VehicleItem.at(ModEntities.HOVERCRAFT.get(), h.getLevel(), h.absoluteVec(new Vec3(4, 2, 4)), 0);
        h.getLevel().addFreshEntity(craft);
        craft.diesel.fill(new FluidStack(ModFluids.DIESEL.source, 1000), IFluidHandler.FluidAction.EXECUTE);
        h.runAfterDelay(5, () -> {
            double fast = speed(craft, 200);
            Vec3 start = craft.position();
            for (int i = 0; i < 30; i++) {
                craft.drive(0, 1);
                craft.setPos(start);
            }
            Vec3 motion = craft.getDeltaMovement();
            h.assertTrue(Math.abs(fast - Hovercraft.FAST) < 0.03, "on grass " + fast);
            h.assertTrue(Math.abs(craft.getYRot()) > 80 && motion.z > 3 * Math.abs(motion.x) && motion.z > 0.15, "should point aside and slide on, but " + craft.getYRot() + " and " + motion);
            craft.discard();
            h.succeed();
        });
    }

    private static Vec3 fly(Vec3 motion, int ticks, float ahead, int climb) {
        for (int i = 0; i < ticks; i++) {
            motion = Biplane.next(motion, motion.x, new Vec3(1, 0, 0), false, ahead, climb);
        }
        return motion;
    }

    /** Level at full speed, slower uphill, faster downhill; without the engine it glides, and one that is too slow falls until it is fast enough. */
    @GameTest(template = "empty")
    public static void biplaneFlies(GameTestHelper h) {
        Vec3 level = fly(new Vec3(0.6, 0, 0), 400, 1, 0), up = fly(level, 400, 1, 1), down = fly(level, 100, 1, -1), glide = fly(level, 600, 0, 0);
        h.assertTrue(Math.abs(level.x - Biplane.FAST) < 0.01 && Math.abs(level.y) < 0.001, "level: " + level);
        h.assertTrue(up.length() < level.length() - 0.2 && up.y > 0.3, "up: " + up);
        h.assertTrue(down.length() > level.length() + 0.2 && down.y < -0.6, "down: " + down);
        h.assertTrue(glide.x > Biplane.FLIES && glide.y < -0.05 && glide.y > -0.15, "without the engine: " + glide);
        Vec3 slow = fly(new Vec3(0.1, 0, 0), 5, 0, 1), later = fly(slow, 200, 0, 0);
        h.assertTrue(slow.y < -0.2 && later.x > Biplane.FLIES && later.y > -0.15, "too slow: " + slow + ", then " + later);
        h.succeed();
    }

    /** It doesn't leave the ground before it is fast enough, nor without diesel, and stops on its wheels after landing. */
    @GameTest(template = "empty")
    public static void biplaneTakesOff(GameTestHelper h) {
        floor(h, Blocks.GRASS_BLOCK);
        Biplane plane = VehicleItem.at(ModEntities.BIPLANE.get(), h.getLevel(), h.absoluteVec(new Vec3(4, 2, 4)), 0);
        h.getLevel().addFreshEntity(plane);
        h.runAfterDelay(5, () -> {
            Vec3 start = plane.position();
            for (int i = 0; i < 20; i++) {
                plane.fly(1, 0, 1);
            }
            h.assertTrue(plane.position().distanceTo(start) < 0.1, "should stand there without diesel");
            plane.diesel.fill(new FluidStack(ModFluids.DIESEL.source, 1000), IFluidHandler.FluidAction.EXECUTE);
        });
        h.runAfterDelay(8, () -> {
            Vec3 start = plane.position();
            double ran = 0;
            for (int i = 0; i < 200 && plane.onGround(); i++) {
                plane.fly(1, 0, 1);
                ran += plane.getDeltaMovement().horizontalDistance();
                plane.setPos(start.x, plane.getY(), start.z);
            }
            h.assertTrue(!plane.onGround() && ran > 10 && ran < 25, "should take off after some 20 blocks, not " + ran);
            for (int i = 0; i < 400 && (!plane.onGround() || plane.getDeltaMovement().horizontalDistance() > 0.01); i++) {
                plane.fly(0, 0, 0);
                plane.setPos(start.x, plane.getY(), start.z);
            }
            h.assertTrue(plane.onGround() && Math.abs(plane.getY() - start.y) < 0.01, "should have landed");
            plane.discard();
            h.succeed();
        });
    }

    /** One half of a double chest with what is in it, turned with the forklift, on top of a crate and it keeps it when there is no room. */
    @GameTest(template = "empty")
    public static void forkliftCarriesChests(GameTestHelper h) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        ServerPlayer driver = h.makeMockServerPlayerInLevel();
        Direction way = h.getTestRotation().rotate(Direction.EAST), side = way.getClockWise();
        Forklift forklift = VehicleItem.at(ModEntities.FORKLIFT.get(), h.getLevel(), h.absoluteVec(new Vec3(3.5, 2, 3.5)), way.toYRot());
        h.getLevel().addFreshEntity(forklift);
        forklift.diesel.fill(new FluidStack(ModFluids.DIESEL.source, 1000), IFluidHandler.FluidAction.EXECUTE);
        driver.setPos(forklift.position());
        driver.startRiding(forklift);
        forklift.tick();
        ServerLevel level = h.getLevel();
        BlockPos near = BlockPos.containing(forklift.position()).relative(way, 2);
        forklift.jumped(driver);
        h.assertTrue(forklift.carried().isAir(), "nothing there");

        BlockState chest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, way.getOpposite());
        level.setBlockAndUpdate(near, chest.setValue(ChestBlock.TYPE, ChestType.RIGHT));
        BlockPos other = near.relative(ChestBlock.getConnectedDirection(level.getBlockState(near)));
        level.setBlockAndUpdate(other, chest.setValue(ChestBlock.TYPE, ChestType.LEFT));
        ((ChestBlockEntity) level.getBlockEntity(near)).setItem(5, new ItemStack(Items.DIAMOND, 7));
        ((ChestBlockEntity) level.getBlockEntity(other)).setItem(5, new ItemStack(Items.DIRT));
        forklift.jumped(driver);
        h.assertTrue(forklift.carried().is(Blocks.CHEST) && level.getBlockState(near).isAir(), "should carry it");
        h.assertTrue(level.getBlockState(other).getValue(ChestBlock.TYPE) == ChestType.SINGLE && level.getEntitiesOfClass(ItemEntity.class, forklift.getBoundingBox().inflate(4)).isEmpty(), "the other half stays, and nothing drops");
        h.assertFalse(forklift.hurt(level.damageSources().playerAttack(driver), 100), "can't be broken with something on it");

        CompoundTag saved = new CompoundTag();
        forklift.addAdditionalSaveData(saved);
        forklift.readAdditionalSaveData(saved);
        forklift.setYRot(side.toYRot());
        BlockPos there = near.subtract(BlockPos.containing(forklift.position())).rotate(Rotation.CLOCKWISE_90).offset(BlockPos.containing(forklift.position()));
        level.setBlockAndUpdate(there, ModBlocks.CRATES.values().iterator().next().get().defaultBlockState());
        forklift.jumped(driver);
        h.assertTrue(forklift.carried().isAir() && level.getBlockEntity(there.above()) instanceof ChestBlockEntity down && down.getItem(5).getCount() == 7, "on top of the crate, with everything in it");
        h.assertTrue(level.getBlockState(there.above()).getValue(ChestBlock.FACING) == side.getOpposite(), "still looks at the driver");

        forklift.jumped(driver);
        for (int up = 1; up < 3; up++) {
            level.setBlockAndUpdate(there.above(up), Blocks.STONE.defaultBlockState());
        }
        forklift.jumped(driver);
        h.assertTrue(forklift.carried().is(Blocks.CHEST), "no room: it keeps it");
        level.getServer().getPlayerList().remove(driver);
        forklift.discard();
        h.succeed();
    }

    /** It hovers, goes where it points, slower with a load, and comes down gently without the engine. */
    @GameTest(template = "empty")
    public static void helicopterFlies(GameTestHelper h) {
        Vec3 heading = new Vec3(1, 0, 0), still = hover(new Vec3(0.4, 0.2, 0.3), 0, 0, true, false), ahead = hover(Vec3.ZERO, 1, 0, true, false), up = hover(Vec3.ZERO, 0, 1, true, false);
        h.assertTrue(still.length() < 0.001, "hovers: " + still);
        h.assertTrue(Math.abs(ahead.x - Helicopter.FAST) < 0.001 && ahead.y == 0 && hover(Vec3.ZERO, 1, 0, true, true).x < ahead.x - 0.2, "ahead: " + ahead);
        h.assertTrue(up.y > 0.25 && up.horizontalDistance() < 0.001, "up: " + up);
        Vec3 off = hover(ahead, 1, 1, false, false);
        h.assertTrue(off.y < -0.2 && off.y > -0.3 && off.x < 0.1, "without the engine: " + off);
        h.assertTrue(Helicopter.next(Vec3.ZERO, heading, 1, 0, true, true, false).x == 0, "stays on the ground until it climbs");
        h.succeed();
    }

    private static Vec3 hover(Vec3 motion, float ahead, int climb, boolean runs, boolean loaded) {
        for (int i = 0; i < 200; i++) {
            motion = Helicopter.next(motion, new Vec3(1, 0, 0), ahead, climb, runs, false, loaded);
        }
        return motion;
    }

    /** What hangs on the hook goes along but not into the ground, a second player still finds a seat, and it is let go when the pilot leaves. */
    @GameTest(template = "empty", batch = "helicopter")
    public static void helicopterLifts(GameTestHelper h) {
        floor(h, Blocks.GRASS_BLOCK);
        Helicopter craft = VehicleItem.at(ModEntities.HELICOPTER.get(), h.getLevel(), h.absoluteVec(new Vec3(4, 4, 4)), 0);
        h.getLevel().addFreshEntity(craft);
        Pig pig = h.spawnWithNoFreeWill(EntityType.PIG, new Vec3(4, 2, 4));
        ServerPlayer pilot = h.makeMockServerPlayerInLevel(), second = h.makeMockServerPlayerInLevel();
        pilot.startRiding(craft, true);
        craft.onHorn();
        h.assertTrue(pig.getVehicle() == craft && craft.getControllingPassenger() == pilot, "on the hook");
        h.assertTrue(second.startRiding(craft) && craft.getPassengers().size() == 3, "the second seat");
        double ground = pig.getY();
        for (int i = 0; i < 60; i++) {
            craft.fly(0, 0, i < 20 ? 1 : -1, true);
            craft.positionRider(pig);
            h.assertTrue(pig.getY() > ground - 0.01, "not into the ground");
            h.assertTrue(i != 19 || pig.getY() > ground + 0.5, "should have gone up, but " + (pig.getY() - ground));
        }
        second.stopRiding();
        pilot.stopRiding();
        h.runAfterDelay(3, () -> {
            h.assertTrue(!pig.isPassenger() && pig.getY() < ground + 0.6, "let go");
            List.of(pilot, second).forEach(player -> h.getLevel().getServer().getPlayerList().remove(player));
            craft.discard();
            h.succeed();
        });
    }

    /** It fills up at a pond by itself. The jet puts out fire, wets a field, cools lava, and hurts and pushes a blaze. */
    @GameTest(template = "empty", batch = "fire_engine")
    public static void fireEnginePutsOutFire(GameTestHelper h) {
        floor(h, Blocks.NETHERRACK);
        h.setBlock(new BlockPos(1, 1, 2), Blocks.WATER);
        FireEngine engine = VehicleItem.at(ModEntities.FIRE_ENGINE.get(), h.getLevel(), h.absoluteVec(new Vec3(1.5, 2, 4.5)), -90);
        h.getLevel().addFreshEntity(engine);
        ServerPlayer driver = h.makeMockServerPlayerInLevel();
        driver.startRiding(engine, true);
        driver.setYRot(-90);
        driver.setXRot(35);
        engine.jumped(driver);
        h.assertTrue(!engine.hasJet(), "no water yet");
        BlockPos fire = new BlockPos(5, 2, 4), lava = new BlockPos(6, 2, 5), field = new BlockPos(6, 1, 3);
        h.runAfterDelay(25, () -> {
            h.assertTrue(engine.inlet().getFluidInTank(1).getAmount() >= 1000, "should have filled up at the pond");
            engine.jumped(driver);
            h.assertTrue(engine.hasJet(), "the water is on");
            h.setBlock(fire, Blocks.FIRE);
            h.setBlock(lava, Blocks.LAVA);
            h.setBlock(field, Blocks.FARMLAND);
            LivingEntity blaze = h.spawnWithNoFreeWill(EntityType.BLAZE, new Vec3(4.5, 2, 4.5));
            engine.spray(h.getLevel(), driver);
            h.assertBlockPresent(Blocks.AIR, fire);
            h.assertBlockPresent(Blocks.OBSIDIAN, lava);
            h.assertBlockProperty(field, FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE);
            h.assertTrue(blaze.getHealth() < blaze.getMaxHealth() && blaze.getDeltaMovement().x > 0.1, "a blaze doesn't like it: " + blaze.getHealth() + ", " + blaze.getDeltaMovement());
            driver.stopRiding();
        });
        h.runAfterDelay(28, () -> {
            h.assertTrue(!engine.hasJet(), "nobody there any more");
            h.getLevel().getServer().getPlayerList().remove(driver);
            engine.discard();
            h.succeed();
        });
    }

    /** Up the stairs and off their end: much higher than they are, and it lands without harm. */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void motorbikeJumps(GameTestHelper h) {
        floor(h, Blocks.STONE);
        for (int z = 3; z <= 4; z++) {
            for (int i = 0; i < 2; i++) {
                h.setBlock(new BlockPos(3 + i, 2 + i, z), Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST));
            }
        }
        Motorbike bike = VehicleItem.at(ModEntities.MOTORBIKE.get(), h.getLevel(), h.absoluteVec(new Vec3(0.8, 2, 4)), -90);
        h.getLevel().addFreshEntity(bike);
        bike.setOnGround(true);
        bike.setDeltaMovement(0.8, 0, 0);
        h.assertFalse(bike.causeFallDamage(9, 1, h.getLevel().damageSources().fall()), "good springs");
        double top = h.absolutePos(new BlockPos(0, 4, 0)).getY();
        h.succeedWhen(() -> h.assertTrue(bike.getY() > top + 0.5 && !bike.onGround(), "should fly, is " + (bike.getY() - top) + " above the stairs"));
    }

    /** First it makes a field of a meadow and sows it, then it brings in the harvest and sows the same again. What isn't ripe stays, and so does a path. */
    @GameTest(template = "empty", batch = "tractor")
    public static void tractorTendsField(GameTestHelper h) {
        floor(h, Blocks.GRASS_BLOCK);
        BlockPos ripe = new BlockPos(3, 2, 3), young = new BlockPos(3, 2, 4), weeds = new BlockPos(3, 2, 2), path = new BlockPos(3, 1, 5);
        h.setBlock(weeds, Blocks.SHORT_GRASS);
        h.setBlock(path, Blocks.DIRT_PATH);
        Tractor tractor = VehicleItem.at(ModEntities.TRACTOR.get(), h.getLevel(), h.absoluteVec(new Vec3(5.1, 2, 3.5)), h.getTestRotation().rotate(Direction.EAST).toYRot());
        h.getLevel().addFreshEntity(tractor);
        ServerPlayer driver = h.makeMockServerPlayerInLevel();
        driver.setPos(tractor.position());
        driver.startRiding(tractor, true);
        tractor.cargo.addItem(new ItemStack(Items.STICK));
        tractor.cargo.addItem(new ItemStack(Items.CARROT, 3));
        tractor.work(h.getLevel(), driver);
        h.assertBlockPresent(Blocks.FARMLAND, ripe.below());
        h.assertBlockPresent(Blocks.DIRT_PATH, path);
        h.assertTrue(tractor.cargo.countItem(Items.CARROT) == 0, "three carrots are in the ground");
        h.assertTrue(BlockPos.betweenClosedStream(3, 2, 1, 4, 2, 5).filter(pos -> h.getBlockState(pos).is(Blocks.CARROTS)).count() == 3, "and there they grow");
        BlockPos.betweenClosedStream(2, 2, 1, 4, 2, 5).forEach(pos -> h.setBlock(pos, Blocks.AIR));
        CropBlock wheat = (CropBlock) Blocks.WHEAT;
        h.setBlock(ripe, wheat.getStateForAge(CropBlock.MAX_AGE));
        h.setBlock(young, wheat.getStateForAge(3));
        tractor.cargo.clearContent();
        tractor.cargo.addItem(new ItemStack(Items.POTATO));
        tractor.cargo.addItem(new ItemStack(Items.WHEAT_SEEDS, 5));
        tractor.work(h.getLevel(), driver);
        h.assertBlockProperty(ripe, CropBlock.AGE, 0);
        h.assertBlockProperty(young, CropBlock.AGE, 3);
        h.assertTrue(tractor.cargo.countItem(Items.WHEAT) == 1, "the harvest is in the hold");
        driver.stopRiding();
        driver.disconnect();
        h.getLevel().getServer().getPlayerList().remove(driver);
        tractor.discard();
        h.succeed();
    }

    /** By day nobody can sleep in it, at night one can, without a new home. In the morning, or when it drives off, one stands beside it. */
    @GameTest(template = "empty", batch = "caravan")
    public static void caravanIsForSleeping(GameTestHelper h) {
        floor(h, Blocks.STONE);
        Caravan caravan = VehicleItem.at(ModEntities.CARAVAN.get(), h.getLevel(), h.absoluteVec(new Vec3(4.5, 2, 4.5)), 0);
        h.getLevel().addFreshEntity(caravan);
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setPos(caravan.position().add(1.5, 0, 0));
        long before = h.getLevel().getDayTime();
        h.setDayTime(6000);
        h.startSequence().thenExecuteAfter(2, () -> {
            h.assertTrue(caravan.sleep(player) != null && !player.isSleeping(), "not by day");
            h.setDayTime(18000);
        }).thenExecuteAfter(2, () -> {
            Zombie zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(1.5, 2, 1.5));
            h.assertTrue(caravan.isDangerous(player), "not with a zombie there");
            zombie.discard();
            h.assertTrue(!caravan.isDangerous(player), "now it is safe");
            h.assertTrue(caravan.sleep(player) == null && player.isSleeping(), "good night");
            h.assertTrue(player.getRespawnPosition() == null, "home is somewhere else");
        }).thenExecuteAfter(10, () -> {
            player.doTick(); // nobody else does that for a mock player
            h.assertTrue(player.isSleeping() && caravan.isOccupied(), "still asleep");
            player.stopSleepInBed(false, true);
        }).thenExecuteAfter(2, () -> {
            h.assertTrue(!player.isSleeping() && !caravan.isOccupied() && !player.getBoundingBox().intersects(caravan.getBoundingBox()), "stands beside it, at " + player.position().subtract(caravan.position()));
            h.assertTrue(caravan.sleep(player) == null, "once more");
            caravan.setPos(caravan.position().add(0, 0, -2));
            player.doTick();
            h.assertTrue(!player.isSleeping(), "it has driven off");
        }).thenExecuteAfter(2, () -> {
            h.assertTrue(!caravan.isOccupied(), "nobody in it");
            h.getLevel().setDayTime(before);
            player.disconnect();
            h.getLevel().getServer().getPlayerList().remove(player);
            caravan.discard();
        }).thenSucceed();
    }

    /** One swing breaks a hole into a wall, but not into obsidian, and then the ball hangs still again. Without diesel nothing moves. */
    @GameTest(template = "empty", batch = "wrecking_crane", timeoutTicks = 300)
    public static void wreckingCraneBreaksWalls(GameTestHelper h) {
        BlockPos low = new BlockPos(0, 60, 0), high = new BlockPos(10, 70, 7); // it is too tall for the room
        for (BlockPos pos : BlockPos.betweenClosed(0, 60, 0, 7, 60, 7)) {
            h.setBlock(pos, Blocks.STONE);
        }
        BlockPos.betweenClosed(9, 61, 1, 9, 66, 6).forEach(pos -> h.setBlock(pos, Blocks.BRICKS));
        BlockPos.betweenClosed(10, 61, 1, 10, 66, 6).forEach(pos -> h.setBlock(pos, Blocks.OBSIDIAN));
        WreckingCrane crane = VehicleItem.at(ModEntities.WRECKING_CRANE.get(), h.getLevel(), h.absoluteVec(new Vec3(2, 61, 4)), -90);
        h.getLevel().addFreshEntity(crane);
        ServerPlayer driver = h.makeMockServerPlayerInLevel();
        driver.startRiding(crane, true);
        driver.setXRot(20);
        crane.jumped(driver);
        h.startSequence().thenExecuteAfter(5, () -> {
            h.assertTrue(crane.angle(0) == 0, "no diesel");
            crane.diesel.fill(new FluidStack(ModFluids.DIESEL.source, 1000), IFluidHandler.FluidAction.EXECUTE);
        }).thenExecuteAfter(80, () -> {
            h.assertTrue(crane.rope(0) > 8, "the ball is let down, rope " + crane.rope(0));
            crane.jumped(driver);
        }).thenExecuteAfter(70, () -> {
            long bricks = BlockPos.betweenClosedStream(9, 61, 1, 9, 66, 6).filter(pos -> h.getBlockState(pos).is(Blocks.BRICKS)).count();
            h.assertTrue(bricks < 32 && bricks > 0, "a hole, but not all of it; left " + bricks);
            h.assertTrue(BlockPos.betweenClosedStream(10, 61, 1, 10, 66, 6).allMatch(pos -> h.getBlockState(pos).is(Blocks.OBSIDIAN)), "too hard");
            h.assertTrue(crane.angle(0) == 0, "hangs still again");
            driver.stopRiding();
            driver.disconnect();
            h.getLevel().getServer().getPlayerList().remove(driver);
            crane.discard();
            BlockPos.betweenClosedStream(low, high).forEach(pos -> h.setBlock(pos, Blocks.AIR));
            h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(low)).inflate(70)).forEach(ItemEntity::discard);
        }).thenSucceed();
    }

    /** It drives up two blocks at once. */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void monsterTruckClimbs(GameTestHelper h) {
        floor(h, Blocks.STONE);
        BlockPos.betweenClosed(4, 2, 1, 7, 3, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        MonsterTruck truck = VehicleItem.at(ModEntities.MONSTER_TRUCK.get(), h.getLevel(), h.absoluteVec(new Vec3(1.7, 2, 4)), h.getTestRotation().rotate(Direction.EAST).toYRot());
        h.getLevel().addFreshEntity(truck);
        truck.setOnGround(true);
        truck.setDeltaMovement(Vec3.directionFromRotation(0, truck.getYRot()).scale(0.4));
        double top = h.absolutePos(new BlockPos(0, 4, 0)).getY();
        h.succeedWhen(() -> h.assertTrue(truck.getY() > top - 0.01 && truck.onGround(), "should be up there, is at " + (truck.getY() - top)));
    }

    /** Fences, leaves and monsters are in its way; walls and cows are not for flattening. */
    @GameTest(template = "empty", batch = "monster_truck")
    public static void monsterTruckFlattens(GameTestHelper h) {
        floor(h, Blocks.STONE);
        BlockPos fence = new BlockPos(4, 2, 3), leaves = new BlockPos(4, 3, 4), wall = new BlockPos(4, 2, 5), far = new BlockPos(7, 2, 4);
        h.setBlock(fence, Blocks.OAK_FENCE);
        h.setBlock(leaves, Blocks.OAK_LEAVES);
        h.setBlock(wall, Blocks.COBBLESTONE);
        h.setBlock(far, Blocks.OAK_FENCE);
        MonsterTruck truck = VehicleItem.at(ModEntities.MONSTER_TRUCK.get(), h.getLevel(), h.absoluteVec(new Vec3(2, 2, 4.5)), h.getTestRotation().rotate(Direction.EAST).toYRot());
        h.getLevel().addFreshEntity(truck);
        ServerPlayer driver = h.makeMockServerPlayerInLevel();
        driver.startRiding(truck, true);
        LivingEntity zombie = h.spawnWithNoFreeWill(EntityType.HUSK, new Vec3(3.8, 2, 4.5)), cow = h.spawnWithNoFreeWill(EntityType.COW, new Vec3(3.8, 2, 3.8));
        truck.flatten(h.getLevel(), driver, Vec3.directionFromRotation(0, truck.getYRot()));
        h.assertBlockPresent(Blocks.AIR, fence);
        h.assertBlockPresent(Blocks.AIR, leaves);
        h.assertBlockPresent(Blocks.COBBLESTONE, wall);
        h.assertBlockPresent(Blocks.OAK_FENCE, far);
        h.assertTrue(zombie.getHealth() < zombie.getMaxHealth(), "the husk is hit");
        h.assertTrue(cow.getHealth() == cow.getMaxHealth(), "the cow isn't");
        driver.stopRiding();
        driver.disconnect();
        h.getLevel().getServer().getPlayerList().remove(driver);
        truck.discard();
        h.succeed();
    }
}
