package io.github.nishiki001.rttc.content.balloon;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.road.FuelPumpBlockEntity;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.machine.VehicleItem;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class BalloonTests {
    private static final String EMPTY = "empty";

    private BalloonTests() {}

    private static HotAirBalloon balloon(GameTestHelper h, double y) {
        HotAirBalloon balloon = HotAirBalloon.place(h.getLevel(), h.absoluteVec(new Vec3(4, y, 4)), ItemStack.EMPTY);
        h.getLevel().addFreshEntity(balloon);
        return balloon;
    }

    /** Nobody is in it. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void balloonSinksGently(GameTestHelper h) {
        BlockPos.betweenClosed(1, 0, 1, 6, 0, 6).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        HotAirBalloon balloon = balloon(h, 1.6);
        double floor = h.absolutePos(new BlockPos(4, 1, 4)).getY();
        h.runAfterDelay(5, () -> h.assertTrue(balloon.getY() > floor + 0.4, "too fast: " + balloon.getY()));
        h.runAfterDelay(40, () -> {
            h.assertTrue(Math.abs(balloon.getY() - floor) < 0.01 && balloon.onGround(), "should stand: " + balloon.getY());
            balloon.discard();
            h.succeed();
        });
    }

    /** However far it came down. */
    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void balloonLandsSoftly(GameTestHelper h) {
        BlockPos.betweenClosed(1, 0, 1, 6, 0, 6).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        HotAirBalloon balloon = balloon(h, 1.4);
        var rider = EntityType.COW.create(h.getLevel());
        rider.setPos(balloon.position());
        h.getLevel().addFreshEntity(rider);
        rider.setPos(balloon.position());
        rider.startRiding(balloon);
        balloon.fallDistance = 60;
        h.runAfterDelay(30, () -> {
            h.assertTrue(balloon.onGround() && balloon.fallDistance == 0 && rider.getVehicle() == balloon, "should have landed");
            float health = rider.getHealth();
            boolean unhurt = health == rider.getMaxHealth();
            rider.discard();
            balloon.discard();
            h.assertTrue(unhurt, "should not hurt: " + health);
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void balloonBurnsCoal(GameTestHelper h) {
        BlockPos.betweenClosed(1, 0, 1, 6, 0, 6).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        HotAirBalloon balloon = balloon(h, 1);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(balloon.position());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COAL, 9));
        for (int i = 0; i < 9; i++) {
            balloon.interact(player, InteractionHand.MAIN_HAND);
        }
        h.assertTrue(balloon.fuel() == HotAirBalloon.MOST && player.getMainHandItem().getCount() == 1, "8 pieces fit in");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BLUE_DYE));
        balloon.interact(player, InteractionHand.MAIN_HAND);
        h.assertTrue(balloon.colour() == DyeColor.BLUE && player.getMainHandItem().isEmpty(), "should be blue");
        balloon.interact(player, InteractionHand.MAIN_HAND);
        h.assertTrue(player.getVehicle() == balloon, "should be in it");
        h.runAfterDelay(5, () -> {
            h.assertTrue(balloon.fuel() == HotAirBalloon.MOST && !balloon.isBurning(), "burns only when asked");
            balloon.setFuel(1);
            player.getInventory().setItem(0, new ItemStack(Items.CHARCOAL, 2)); // first, so that nothing picked up from another test burns before it
            player.setJumping(true);
        });
        h.runAfterDelay(15, () -> {
            h.assertTrue(balloon.isBurning() && balloon.fuel() < HotAirBalloon.COAL && balloon.fuel() > HotAirBalloon.COAL - 20 && player.getInventory().getItem(0).getCount() == 1,
                    "takes the next piece from the pilot: " + balloon.fuel());
            HotAirBalloon loaded = ModEntities.HOT_AIR_BALLOON.get().create(h.getLevel());
            loaded.load(balloon.saveWithoutId(new CompoundTag()));
            h.assertTrue(loaded.colour() == DyeColor.BLUE && loaded.fuel() == balloon.fuel() && balloon.getPickResult().get(DataComponents.BASE_COLOR) == DyeColor.BLUE, "should be saved");
            player.stopRiding();
            Vec3 out = player.position();
            balloon.discard();
            h.assertTrue(out.distanceTo(balloon.position()) < 3 && Math.abs(out.y - balloon.getY()) < 0.6, "gets out beside it, not on top: " + out.subtract(balloon.position()));
            h.succeed();
        });
    }

    @GameTest(template = EMPTY)
    public static void balloonFlies(GameTestHelper h) {
        Vec3 up = Vec3.ZERO, down = Vec3.ZERO;
        for (int i = 0; i < 200; i++) {
            up = HotAirBalloon.fly(up, true, false, 0, 1, -90);
            down = HotAirBalloon.fly(down, false, false, 0, 0, 0);
        }
        h.assertTrue(up.y > 0.2 && up.y < 0.3 && up.x > 0.2 && up.x < 0.3 && Math.abs(up.z) < 0.001, "to the east and up: " + up);
        h.assertTrue(down.y < -0.1 && down.y > -0.2 && down.x == 0, "sinks: " + down);
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void balloonNeedsRoom(GameTestHelper h) {
        BlockPos.betweenClosed(1, 0, 1, 6, 0, 6).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = ModItems.HOT_AIR_BALLOON.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos floor = h.absolutePos(new BlockPos(4, 0, 4));
        UseOnContext context = new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.upFromBottomCenterOf(floor, 1), Direction.UP, floor, false));
        h.setBlock(4, 4, 4, Blocks.STONE);
        stack.useOn(context);
        h.assertTrue(stack.getCount() == 1, "not under a low roof");
        h.setBlock(4, 4, 4, Blocks.AIR);
        stack.useOn(context);
        var there = h.getLevel().getEntitiesOfClass(HotAirBalloon.class, h.getBounds());
        there.forEach(HotAirBalloon::discard);
        h.assertTrue(stack.isEmpty() && there.size() == 1, "should stand there");
        h.succeed();
    }

    private static Airship airship(GameTestHelper h, double y) {
        BlockPos.betweenClosed(0, 0, 0, 7, 0, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        Airship ship = VehicleItem.at(ModEntities.AIRSHIP.get(), h.getLevel(), h.absoluteVec(new Vec3(4, y, 4)), 0);
        h.getLevel().addFreshEntity(ship);
        return ship;
    }

    private static int fill(IFluidHandler tanks, Fluid fluid, int amount) {
        return tanks.fill(new FluidStack(fluid, amount), IFluidHandler.FluidAction.EXECUTE);
    }

    @GameTest(template = EMPTY)
    public static void airshipFliesWhereItPoints(GameTestHelper h) {
        Vec3 east = new Vec3(1, 0, 0), hot = Vec3.ZERO, light = Vec3.ZERO;
        for (int i = 0; i < 200; i++) {
            hot = Airship.fly(hot, east, 1, 0, Airship.HOT_AIR);
            light = Airship.fly(light, east, 1, 0.3, Airship.LIGHT);
        }
        h.assertTrue(Math.abs(hot.x - Airship.HOT_AIR) < 0.001 && hot.y == 0 && hot.z == 0, "ahead at one height: " + hot);
        h.assertTrue(Math.abs(light.x - Airship.LIGHT) < 0.001 && Math.abs(light.y - 0.3) < 0.001, "faster, and up: " + light);
        for (int i = 0; i < 200; i++) {
            light = Airship.fly(light, new Vec3(0, 0, 1), 0, 0, Airship.LIGHT);
        }
        h.assertTrue(light.length() < 0.001, "comes to a stop: " + light);
        h.succeed();
    }

    /** With a pilot it stays where it is, but hot air needs diesel for that. */
    @GameTest(template = EMPTY, timeoutTicks = 150)
    public static void airshipStaysUp(GameTestHelper h) {
        Airship ship = airship(h, 1.6);
        Player pilot = h.makeMockPlayer(GameType.SURVIVAL);
        fill(ship.tanks, ModFluids.DIESEL.source.get(), 10);
        pilot.setPos(ship.position()); // or for one tick it reaches from there to the ship, and picks up everything in between
        h.assertTrue(pilot.startRiding(ship), "gets in");
        double floor = h.absolutePos(new BlockPos(4, 1, 4)).getY();
        double[] high = {0};
        h.runAfterDelay(20, () -> high[0] = ship.getY());
        h.runAfterDelay(30, () -> h.assertTrue(ship.getY() == high[0] && high[0] > floor + 0.3, "stays: " + (ship.getY() - floor)));
        h.runAfterDelay(90, () -> {
            h.assertTrue(ship.onGround() && ship.status().getString().contains("0.0"), "the diesel is used up, and it comes down");
            h.assertTrue(fill(ship.tanks, ModFluids.HELIUM.get(), 9000) == Airship.HELIUM && ship.status().getString().contains("Full of helium"), "takes helium");
            ship.setPos(ship.position().add(0, 0.5, 0));
        });
        h.runAfterDelay(110, () -> {
            boolean up = ship.getY() > floor + 0.3;
            pilot.stopRiding();
            ship.discard();
            h.assertTrue(up, "needs no diesel any more");
            h.succeed();
        });
    }

    @GameTest(template = EMPTY)
    public static void airshipKeepsItsHelium(GameTestHelper h) {
        Airship ship = airship(h, 1);
        BlockPos at = new BlockPos(1, 1, 1);
        h.setBlock(at, ModBlocks.FUEL_PUMP.get());
        FuelPumpBlockEntity pump = h.getBlockEntity(at);
        h.assertTrue(fill(pump.tank, ModFluids.HELIUM.get(), 16000) == 16000 && fill(pump.tank, ModFluids.DIESEL.source.get(), 1000) == 0, "a pump takes helium, but nothing on top of it");
        for (int i = 0; i < 10; i++) {
            pump.pump();
        }
        h.assertTrue(pump.tank.getFluidAmount() == 8000, "fills it: " + pump.tank.getFluidAmount());
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.YELLOW_DYE));
        ship.interact(player, InteractionHand.MAIN_HAND);
        for (int i = 0; i < Airship.SEATS; i++) {
            Player guest = h.makeMockPlayer(GameType.SURVIVAL);
            guest.setPos(ship.position());
            h.assertTrue(guest.startRiding(ship), "seat " + i);
        }
        h.assertFalse(player.startRiding(ship), "only four");
        ship.ejectPassengers();
        ship.cargo.setItem(53, new ItemStack(Items.DIAMOND, 5));
        CompoundTag saved = ship.saveWithoutId(new CompoundTag());
        ship.hurt(h.getLevel().damageSources().playerAttack(player), 100);
        h.assertItemEntityCountIs(Items.DIAMOND, new BlockPos(4, 1, 4), 4, 5);
        ItemStack item = h.getEntities(EntityType.ITEM).stream().map(ItemEntity::getItem).filter(stack -> stack.is(ModItems.AIRSHIP)).findFirst().orElseThrow();
        Airship again = VehicleItem.at(ModEntities.AIRSHIP.get(), h.getLevel(), h.absoluteVec(new Vec3(4, 1, 4)), 0), loaded = VehicleItem.at(ModEntities.AIRSHIP.get(), h.getLevel(), h.absoluteVec(new Vec3(4, 1, 4)), 0);
        EntityType.updateCustomEntityTag(h.getLevel(), null, again, item.get(DataComponents.ENTITY_DATA));
        h.assertTrue(again.colour() == DyeColor.YELLOW && again.status().getString().contains("Full of helium") && again.cargo.isEmpty(), "keeps colour and helium, but the cargo fell out only once");
        loaded.load(saved);
        h.assertTrue(loaded.cargo.getItem(53).getCount() == 5, "the hold is saved");
        h.killAllEntities();
        h.succeed();
    }

    /** From a pump's tank, as many as there is gas for. */
    @GameTest(template = EMPTY)
    public static void balloonsAreFilled(GameTestHelper h) {
        BlockPos at = new BlockPos(2, 1, 2);
        h.setBlock(at, ModBlocks.FUEL_PUMP.get());
        FuelPumpBlockEntity pump = h.getBlockEntity(at);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack empty = ModItems.EMPTY_BALLOON.toStack(10);
        player.setItemInHand(InteractionHand.MAIN_HAND, empty);
        UseOnContext click = new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(h.absolutePos(at)), Direction.UP, h.absolutePos(at), false));
        fill(pump.tank, ModFluids.DIESEL.source.get(), 1000);
        empty.getItem().onItemUseFirst(empty, click);
        h.assertTrue(empty.getCount() == 10 && pump.tank.getFluidAmount() == 1000, "not with diesel");
        pump.tank.setFluid(new FluidStack(ModFluids.HELIUM.get(), 750));
        empty.getItem().onItemUseFirst(empty, click);
        h.assertTrue(empty.getCount() == 3 && pump.tank.getFluidAmount() == 50 && player.getInventory().countItem(ModItems.BALLOON.get()) == 7, "seven, " + empty.getCount() + " left");
        h.succeed();
    }

    /** Two pull at a pig, three carry it, and when they burst it comes down. */
    @GameTest(template = EMPTY, timeoutTicks = 150)
    public static void pigsFly(GameTestHelper h) {
        BlockPos.betweenClosed(0, 0, 0, 7, 0, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        var pig = h.spawnWithNoFreeWill(EntityType.PIG, new Vec3(4, 1, 4));
        h.assertTrue(GasBalloon.needed(pig) == 3, "needs " + GasBalloon.needed(pig));
        ItemStack stack = ModItems.BALLOON.toStack();
        GasBalloon.tie(h.getLevel(), pig, stack);
        GasBalloon.tie(h.getLevel(), pig, stack);
        double floor = pig.getY();
        h.runAfterDelay(30, () -> {
            h.assertTrue(pig.getY() == floor, "two are not enough");
            GasBalloon.tie(h.getLevel(), pig, stack);
        });
        h.runAfterDelay(80, () -> {
            h.assertTrue(pig.getY() > floor + 0.7, "should fly: " + (pig.getY() - floor));
            h.getEntities(ModEntities.BALLOON.get()).forEach(balloon -> balloon.hurt(h.getLevel().damageSources().generic(), 1));
            h.assertEntityNotPresent(ModEntities.BALLOON.get());
        });
        h.runAfterDelay(140, () -> {
            h.assertTrue(pig.getY() < floor + 0.01 && pig.isAlive(), "should be down again: " + (pig.getY() - floor));
            h.assertEntityNotPresent(EntityType.ITEM);
            pig.discard();
            h.succeed();
        });
    }

    /** On a fence: it stays on its string, is saved with it, and floats away without a lead when the fence goes. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void balloonHangsOnAFence(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 1, 3);
        h.setBlock(at, Blocks.OAK_FENCE);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = ModItems.BALLOON.toStack(2);
        stack.set(DataComponents.BASE_COLOR, DyeColor.LIME);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.getItem().onItemUseFirst(stack, new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(h.absolutePos(at)), Direction.UP, h.absolutePos(at), false)));
        GasBalloon balloon = h.getEntities(ModEntities.BALLOON.get()).getFirst();
        h.assertTrue(stack.getCount() == 1 && balloon.colour() == DyeColor.LIME && balloon.isLeashed(), "should be tied to it");
        h.runAfterDelay(60, () -> {
            double up = balloon.getY() - h.absolutePos(at).getY();
            h.assertTrue(up > 2 && up < 3.2, "on its string: " + up);
            CompoundTag saved = balloon.saveWithoutId(new CompoundTag());
            h.assertTrue(saved.contains("leash") && saved.getInt("colour") == DyeColor.LIME.getId(), "should be saved");
            Entity knot = balloon.getLeashHolder();
            h.setBlock(at, Blocks.AIR);
            knot.discard();
        });
        h.runAfterDelay(70, () -> {
            h.assertFalse(balloon.isLeashed(), "should be loose");
            h.assertEntityNotPresent(EntityType.ITEM);
            balloon.interact(player, InteractionHand.MAIN_HAND);
            h.assertTrue(balloon.isRemoved() && stack.getCount() == 2, "back in the hand");
            h.succeed();
        });
    }

    private static ServerPlayer flier(GameTestHelper h) {
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.CREATIVE);
        player.moveTo(h.absoluteVec(new Vec3(4, 12, 4))); // over the ceilings of other tests
        player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.KITE.toStack());
        return player;
    }

    /** It drifts out of the chunks that the test itself keeps running. */
    private static void keepAround(GameTestHelper h, ServerPlayer player, boolean keep) {
        ChunkPos.rangeClosed(player.chunkPosition(), 1).forEach(chunk -> h.getLevel().setChunkForced(chunk.x, chunk.z, keep));
    }

    private static void useKite(ServerPlayer player) {
        player.getMainHandItem().use(player.level(), player, InteractionHand.MAIN_HAND);
    }

    /** Up on the first click, higher with more string, and gone when it is taken in, when the item is put away, or when its player leaves. */
    @GameTest(template = EMPTY, timeoutTicks = 500, skyAccess = true, batch = "kite")
    public static void kiteFlies(GameTestHelper h) {
        ServerPlayer player = flier(h);
        keepAround(h, player, true);
        useKite(player);
        Kite kite = Kite.of(player);
        h.assertTrue(kite != null, "is up");
        h.startSequence().thenWaitUntil(() -> h.assertTrue(kite.getY() > player.getY() + 5, "rises with 8 blocks of string, now " + (kite.getY() - player.getY())))
                .thenExecute(() -> {
                    player.setShiftKeyDown(true);
                    useKite(player);
                    player.setShiftKeyDown(false);
                    h.assertTrue(Kite.of(player) == kite, "the same one, with more string");
                })
                .thenWaitUntil(() -> h.assertTrue(kite.getY() > player.getY() + 11, "rises further with 16"))
                .thenExecute(() -> {
                    useKite(player);
                    h.assertTrue(kite.isRemoved() && player.getMainHandItem().is(ModItems.KITE), "taken in, and still in the hand");
                    useKite(player);
                    h.assertTrue(Kite.of(player) != null, "up again");
                    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                })
                .thenWaitUntil(() -> h.assertTrue(Kite.of(player) == null, "nobody holds it"))
                .thenExecute(() -> {
                    player.setItemInHand(InteractionHand.OFF_HAND, ModItems.KITE.toStack());
                    player.getOffhandItem().use(player.level(), player, InteractionHand.OFF_HAND);
                    h.assertTrue(Kite.of(player) != null, "also with the other hand");
                    h.getLevel().getServer().getPlayerList().remove(player);
                })
                .thenWaitUntil(() -> h.assertTrue(h.getLevel().getEntitiesOfClass(Kite.class, h.getBounds().inflate(40)).isEmpty(), "gone with its player"))
                .thenExecute(() -> keepAround(h, player, false))
                .thenSucceed();
    }

    /** Lightning goes down the string: it hurts, and fills a battery. */
    @GameTest(template = EMPTY, batch = "kite")
    public static void kiteAndLightning(GameTestHelper h) {
        ServerPlayer player = flier(h);
        player.setGameMode(GameType.SURVIVAL);
        player.getInventory().setItem(9, ModItems.BATTERY.toStack());
        useKite(player);
        Kite kite = Kite.of(player);
        kite.strike(player);
        ItemStack battery = player.getInventory().getItem(9);
        h.assertTrue(EnergyItem.energy(battery) == Math.min(Kite.CHARGE, ((EnergyItem) battery.getItem()).capacity()), "charged with " + EnergyItem.energy(battery));
        h.assertTrue(kite.isRemoved(), "comes down");
        h.getLevel().getServer().getPlayerList().remove(player);
        h.succeed();
    }
}
