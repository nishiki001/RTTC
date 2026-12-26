package io.github.nishiki001.rttc.content.moon;

import com.google.common.collect.Lists;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.coffee.CoffeeMachineBlock;
import io.github.nishiki001.rttc.content.coffee.CoffeeMachineBlockEntity;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.content.gear.DivingHelmetItem;
import io.github.nishiki001.rttc.content.gear.PoweredSuit;
import io.github.nishiki001.rttc.content.pipe.PipeMaterial;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.machine.PanelMenu;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import java.io.IOException;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemHandlerHelper;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class MoonTests {
    private static final BlockPos AT = new BlockPos(3, 1, 2), LARGE_AT = new BlockPos(3, 1, 1);

    private MoonTests() {}

    private static MissionControlBlockEntity pad(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.MISSION_CONTROL.get());
        return h.getBlockEntity(AT);
    }

    static MissionControlBlockEntity buildPad(GameTestHelper h, BlockPos at, Rocket size) {
        MissionControlBlock.SIZES.get(size.ordinal()).forEach(at, Direction.NORTH, (pos, part) -> h.setBlock(pos, part.block() == null ? Blocks.AIR : part.block().get()));
        h.setBlock(at, ModBlocks.MISSION_CONTROL.get());
        MissionControlBlockEntity control = h.getBlockEntity(at);
        control.look();
        return control;
    }

    private static void rebuildPad(GameTestHelper h, BlockPos at, Rocket size) {
        clearPadExcept(h, at);
        MissionControlBlock.SIZES.get(size.ordinal()).forEach(at, Direction.NORTH, (pos, part) -> {
            if (!pos.equals(at)) {
                h.setBlock(pos, part.block() == null ? Blocks.AIR : part.block().get());
            }
        });
    }

    static void clearPad(GameTestHelper h) {
        BlockPos.betweenClosed(0, 1, 0, 6, 10, 7).forEach(pos -> h.setBlock(pos, Blocks.AIR));
    }

    private static void clearPadExcept(GameTestHelper h, BlockPos keep) {
        BlockPos.betweenClosed(0, 1, 0, 6, 10, 7).forEach(pos -> {
            if (!pos.equals(keep)) {
                h.setBlock(pos, Blocks.AIR);
            }
        });
    }

    static void fillRocket(GameTestHelper h, MissionControlBlockEntity control, Rocket size) {
        for (Rocket.Need need : size.needs) {
            int max = need.item().get().getDefaultMaxStackSize();
            for (int remaining = need.count(); remaining > 0; remaining -= max) {
                h.assertTrue(left(control, new ItemStack(need.item().get(), Math.min(remaining, max))) == 0, "should take " + need.item().get());
            }
        }
        control.tank.setFluid(new FluidStack(ModFluids.ROCKET_FUEL.source, size.fuel));
        if (size.oxygen > 0) {
            control.oxygen.setFluid(new FluidStack(ModFluids.OXYGEN, size.oxygen));
        }
        control.energy.set(size.energy);
    }

    static MissionControlBlockEntity roundTrip(GameTestHelper h, MissionControlBlockEntity control) {
        CompoundTag saved = control.saveWithoutMetadata(h.getLevel().registryAccess());
        MissionControlBlockEntity loaded = new MissionControlBlockEntity(control.getBlockPos(), control.getBlockState());
        loaded.setLevel(h.getLevel());
        loaded.loadWithComponents(saved, h.getLevel().registryAccess());
        return loaded;
    }

    private static int left(MissionControlBlockEntity control, ItemStack stack) {
        return ItemHandlerHelper.insertItem(control.items, stack, false).getCount();
    }

    private static void parts(GameTestHelper h, MissionControlBlockEntity control) {
        h.assertTrue(left(control, new ItemStack(ModItems.STEEL_PLATE.get(), 64)) == 0 && left(control, new ItemStack(ModItems.CIRCUIT.get(), 20)) == 4 && left(control, new ItemStack(Items.DIRT)) == 1, "takes what it needs, and no more");
        for (int i = 0; i < 4; i++) {
            left(control, new ItemStack(ModItems.BATTERY.get()));
        }
        left(control, new ItemStack(ModItems.URANIUM_INGOT.get(), 4));
        h.assertTrue(control.built() == 1, "should be whole, is " + control.built());
    }

    private static void supplies(GameTestHelper h, MissionControlBlockEntity control) {
        left(control, new ItemStack(ModItems.CANNED_FOOD.get(), 8));
        left(control, new ItemStack(ModItems.COFFEE.get(), 4));
        control.energy.set(MissionControlBlockEntity.ENERGY);
        IFluidHandler hatch = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(AT.south(4)), null);
        h.assertTrue(hatch.fill(new FluidStack(ModFluids.ROCKET_FUEL.source, 20_000), IFluidHandler.FluidAction.EXECUTE) == MissionControlBlockEntity.FUEL, "16 buckets of rocket fuel at the back");
    }

    /** All the way there and back, with redstone; the rocket stays, the supplies don't. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void rocketComesHome(GameTestHelper h) {
        MissionControlBlockEntity control = pad(h);
        parts(h, control);
        control.launch(h.getLevel());
        h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.ON_THE_PAD, "not without supplies");
        supplies(h, control);
        h.setBlock(AT.north(), Blocks.REDSTONE_BLOCK);
        h.startSequence().thenWaitUntil(() -> h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.COUNTDOWN, "should count, but " + control.describe().getString()))
                .thenExecute(() -> control.skip(200)).thenExecuteAfter(2, () -> {
                    h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.RISING && control.tank.isEmpty() && control.energy.energy() == 0, "lift-off");
                    control.skip(200);
                }).thenExecuteAfter(2, () -> {
                    h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.AWAY && control.height(0) < 0, "gone");
                    control.skip(6000);
                }).thenExecuteAfter(2, () -> {
                    h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.LANDING && control.height(0) > 100, "on its way down");
                    control.skip(200);
                }).thenExecuteAfter(2, () -> {
                    h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.ON_THE_PAD && control.built() == 1, "home, in one piece");
                    int rocks = 0;
                    for (int slot = 0; slot < control.items.getSlots(); slot++) {
                        ItemStack stack = control.items.extractItem(slot, 64, false);
                        rocks += stack.is(ModItems.MOON_ROCK) ? stack.getCount() : 0;
                    }
                    h.assertTrue(rocks >= 24 && rocks <= 40, rocks + " rocks");
                    h.assertTrue(left(control, new ItemStack(ModItems.COFFEE.get(), 4)) == 0, "the coffee is gone");
                }).thenSucceed();
    }

    /** A hole in the pad stops the countdown; breaking the front gives everything back. */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void damagedPadStopsTheLaunch(GameTestHelper h) {
        MissionControlBlockEntity control = pad(h);
        parts(h, control);
        supplies(h, control);
        h.runAfterDelay(20, () -> { // until the sky is bright
            control.launch(h.getLevel());
            h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.COUNTDOWN, "should count, but " + control.describe().getString());
            h.setBlock(AT.south(1), Blocks.AIR);
            control.skip(200);
            h.runAfterDelay(2, () -> {
                h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.ON_THE_PAD && control.tank.getSpace() == 0, "should stop, with its fuel");
                h.setBlock(AT, Blocks.AIR);
                h.assertItemEntityCountIs(ModItems.STEEL_PLATE.get(), AT, 3, 64);
                h.assertItemEntityCountIs(ModItems.CANNED_FOOD.get(), AT, 3, 8);
                h.killAllEntities();
                h.succeed();
            });
        });
    }

    @GameTest(template = "empty")
    public static void moonBootsMakeLight(GameTestHelper h) {
        var zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 2, 3));
        double before = zombie.getAttributeValue(Attributes.GRAVITY);
        zombie.setItemSlot(EquipmentSlot.FEET, ModItems.MOON_BOOTS.toStack());
        h.runAfterDelay(3, () -> {
            h.assertTrue(Math.abs(zombie.getAttributeValue(Attributes.GRAVITY) - before / 2) < 1e-6 && zombie.getAttributeValue(Attributes.SAFE_FALL_DISTANCE) == 9, "half as heavy");
            h.succeed();
        });
    }

    /** Somebody launches, goes away and comes back an hour later: it has long landed. */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void rocketCatchesUp(GameTestHelper h) {
        MissionControlBlockEntity control = pad(h);
        parts(h, control);
        supplies(h, control);
        h.runAfterDelay(20, () -> {
            control.launch(h.getLevel());
            control.skip(72_000);
            h.runAfterDelay(6, () -> {
                h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.ON_THE_PAD && !control.items.getStackInSlot(6).isEmpty(), "should be home, but " + control.describe().getString());
                h.succeed();
            });
        });
    }

    /** One seat, only during the countdown. If the launch is called off, they are back on the ground. */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void somebodyClimbsIn(GameTestHelper h) {
        MissionControlBlockEntity control = pad(h);
        parts(h, control);
        supplies(h, control);
        Player first = traveller(h), second = traveller(h);
        h.runAfterDelay(20, () -> {
            h.assertFalse(control.board(h.getLevel(), first), "not before the countdown");
            control.launch(h.getLevel());
            h.assertTrue(control.board(h.getLevel(), first) && !control.board(h.getLevel(), second), "a seat for one");
            h.setBlock(AT.south(1), Blocks.AIR);
            control.skip(200);
            h.runAfterDelay(4, () -> {
                h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.ON_THE_PAD && !first.isPassenger(), "should have got out");
                h.assertTrue(first.position().distanceTo(Vec3.atCenterOf(h.absolutePos(AT))) < 5, "next to it, is at " + first.position());
                h.assertEntityNotPresent(ModEntities.ROCKET_SEAT.get());
                h.succeed();
            });
        });
    }

    /** Already here, or for one tick they reach from the middle of the world to the rocket and pick up everything in between, in other tests as well. Real players are seated at once. */
    private static Player traveller(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(h.absoluteVec(AT.above().getCenter()));
        return player;
    }

    /** It goes up with the rocket and through space. There is no moon in the test world, so they are brought back. */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void travellerRisesWithTheRocket(GameTestHelper h) {
        MissionControlBlockEntity control = pad(h);
        parts(h, control);
        supplies(h, control);
        Player player = traveller(h);
        h.runAfterDelay(20, () -> {
            control.launch(h.getLevel());
            control.board(h.getLevel(), player);
            control.skip(200);
            h.runAfterDelay(2, () -> {
                control.skip(100);
                h.runAfterDelay(3, () -> {
                    h.assertTrue(player.getVehicle() != null && player.getVehicle().getY() > h.absolutePos(AT).getY() + 20, "should be high up");
                    h.assertFalse(player.isOnFire(), "and not burn");
                    control.skip(200);
                    h.runAfterDelay(4, () -> {
                        h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.AWAY && player.isPassenger(), "it takes a while");
                        control.skip(Planet.MOON.ride);
                    });
                    h.runAfterDelay(8, () -> {
                        h.assertTrue(!player.isPassenger() && player.position().distanceTo(Vec3.atCenterOf(h.absolutePos(AT))) < 5, "should be back, is at " + player.position());
                        h.succeed();
                    });
                });
            });
        });
    }

    /** At the same place every time, also if Mission Control has forgotten it, or was built anew. */
    @GameTest(template = "empty")
    public static void rocketLandsWhereItLanded(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        h.setBlock(AT, ModBlocks.MISSION_CONTROL.get());
        MissionControlBlockEntity control = h.getBlockEntity(AT);
        BlockPos rocket = Moon.landing(level, control);
        h.assertTrue(level.getBlockEntity(rocket) instanceof LandedRocketBlockEntity there && there.home().pos().equals(control.getBlockPos()), "should know the way home");
        h.assertTrue(Moon.landing(level, control).equals(rocket), "the same one again");
        h.setBlock(AT, Blocks.AIR);
        h.setBlock(AT, ModBlocks.MISSION_CONTROL.get());
        h.assertTrue(Moon.landing(level, h.getBlockEntity(AT)).equals(rocket), "and for the next Mission Control at this place");
        level.setBlockAndUpdate(rocket.above(3), Blocks.STONE.defaultBlockState());
        h.<MissionControlBlockEntity>getBlockEntity(AT).setLanded(BlockPos.ZERO);
        h.assertTrue(Moon.landing(level, h.getBlockEntity(AT)).equals(rocket), "also under a roof");
        level.removeBlock(rocket.above(3), false);
        h.assertTrue(AirSupplies.of(level).reach(Vec3.atCenterOf(rocket), level.getGameTime()), "with air around it");
        level.removeBlock(rocket, false);
        h.assertTrue(Moon.landing(level, h.getBlockEntity(AT)).equals(rocket), "and on its old pad when it comes again");
        level.removeBlock(rocket, false);
        h.succeed();
    }

    /** It needs fuel, a pad and somebody in it. Then it takes them home, and the rocket is at Mission Control again. */
    @GameTest(template = "empty", batch = "landed_rocket", timeoutTicks = 200)
    public static void landedRocketFliesHome(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos far = new BlockPos(3, 2, 6), front = new BlockPos(0, 2, 0);
        h.setBlock(front.below(), Blocks.STONE);
        h.setBlock(front, ModBlocks.MISSION_CONTROL.get());
        MissionControlBlockEntity control = h.getBlockEntity(front);
        CompoundTag tag = control.saveWithoutMetadata(level.registryAccess());
        tag.putInt("phase", RocketSite.Phase.OUT_THERE.ordinal());
        control.loadWithComponents(tag, level.registryAccess());
        h.setBlock(far, ModBlocks.LANDED_ROCKET.get());
        LandedRocketBlockEntity rocket = h.getBlockEntity(far);
        rocket.land(GlobalPos.of(level.dimension(), h.absolutePos(front)), Rocket.SMALL);
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        player.moveTo(h.absoluteVec(far.east(3).getBottomCenter()));
        Runnable leave = () -> level.getServer().getPlayerList().remove(player);
        h.runAfterDelay(20, () -> {
            rocket.launch(player);
            h.assertTrue(rocket.phase() == RocketSite.Phase.ON_THE_PAD, "not without a pad");
            BlockPos.betweenClosed(far.offset(-1, -1, -1), far.offset(1, -1, 1)).forEach(pos -> h.setBlock(pos, ModBlocks.ASPHALT.get()));
            rocket.launch(player);
            h.assertTrue(rocket.phase() == RocketSite.Phase.ON_THE_PAD, "nor without fuel");
            IFluidHandler tank = level.getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(far), null);
            h.assertTrue(tank.fill(new FluidStack(ModFluids.ROCKET_FUEL.source, 20_000), IFluidHandler.FluidAction.EXECUTE) == Rocket.SMALL.fuel / 2, "half of what it takes to get there");
            rocket.launch(player);
            h.assertTrue(rocket.phase() == RocketSite.Phase.COUNTDOWN, "should count, but " + rocket.describe().getString());
            rocket.skip(200);
        });
        h.runAfterDelay(23, () -> {
            h.assertTrue(rocket.phase() == RocketSite.Phase.ON_THE_PAD && rocket.tank.getSpace() == 0, "never leaves without anybody");
            rocket.launch(player);
            h.assertTrue(rocket.board(level, player), "climbs in");
            rocket.skip(200);
        });
        h.runAfterDelay(26, () -> {
            h.assertTrue(rocket.phase() == RocketSite.Phase.RISING && rocket.tank.isEmpty(), "lift-off");
            rocket.skip(200);
        });
        h.runAfterDelay(29, () -> {
            h.assertTrue(rocket.phase() == RocketSite.Phase.AWAY && player.getVehicle() instanceof RocketSeat && player.getY() > h.absolutePos(far).getY() + 200, "a long way through space");
            rocket.skip(Planet.MOON.ride);
        });
        h.runAfterDelay(40, () -> {
            try {
                h.assertTrue(!player.isPassenger() && player.position().distanceTo(Vec3.atCenterOf(h.absolutePos(front))) < 5, "should be home, is at " + player.position());
                h.assertTrue(control.phase() == RocketSite.Phase.ON_THE_PAD && !control.items.getStackInSlot(6).isEmpty(), "and the rocket too");
                h.assertBlockPresent(Blocks.AIR, far);
                h.succeed();
            } finally {
                leave.run();
            }
        });
    }

    /** Without its crew, for example after an accident. Whoever logs out on the way is back beside it, and so is the rocket. */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void rocketWaitsForItsCrew(GameTestHelper h) {
        BlockPos far = new BlockPos(3, 2, 4);
        BlockPos.betweenClosed(far.offset(-1, -1, -1), far.offset(1, -1, 1)).forEach(pos -> h.setBlock(pos, ModBlocks.ASPHALT.get()));
        h.setBlock(far, ModBlocks.LANDED_ROCKET.get());
        LandedRocketBlockEntity rocket = h.getBlockEntity(far);
        rocket.land(GlobalPos.of(h.getLevel().dimension(), h.absolutePos(AT)), Rocket.SMALL);
        CompoundTag tag = rocket.saveWithoutMetadata(h.getLevel().registryAccess());
        tag.putInt("phase", RocketSite.Phase.AWAY.ordinal());
        tag.putLong("since", h.getLevel().getGameTime() - Planet.MOON.ride - 20);
        rocket.loadWithComponents(tag, h.getLevel().registryAccess());
        h.succeedWhen(() -> h.assertTrue(rocket.phase() == RocketSite.Phase.ON_THE_PAD && rocket.tank.getSpace() == 0 && h.getBlockState(far).is(ModBlocks.LANDED_ROCKET), "should stand there again, with its fuel"));
    }

    @GameTest(template = "empty")
    public static void nothingToBreatheOnTheMoon(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        LivingBreatheEvent bare = new LivingBreatheEvent(player, true, 1, 4), near = new LivingBreatheEvent(player, true, 1, 4), diver = new LivingBreatheEvent(player, true, 1, 4), below = new LivingBreatheEvent(player, false, 1, 4);
        Moon.breathe(bare, player, Planet.MOON, false);
        Moon.breathe(near, player, Planet.MOON, true);
        Moon.breathe(below, player, null, true);
        h.assertTrue(!bare.canBreathe() && near.canBreathe() && below.canBreathe(), "only near a life support, and that helps under water, too");
        player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 200));
        LivingBreatheEvent potion = new LivingBreatheEvent(player, true, 1, 4);
        Moon.breathe(potion, player, Planet.MOON, false);
        h.assertFalse(potion.canBreathe(), "water breathing, which a turtle helmet gives, is for water");
        ItemStack helmet = ModItems.DIVING_HELMET.toStack();
        helmet.set(ModDataComponents.AIR.get(), 10);
        player.setItemSlot(EquipmentSlot.HEAD, helmet);
        Moon.breathe(diver, player, Planet.MOON, false);
        DivingHelmetItem.onBreathe(diver);
        h.assertTrue(diver.canBreathe(), "or with a helmet");
        AirSupplies air = new AirSupplies();
        air.supply(BlockPos.ZERO, 100);
        h.assertTrue(air.reach(new Vec3(0, AuraBlockEntity.RADIUS - 1, 0), 120) && !air.reach(new Vec3(0, AuraBlockEntity.RADIUS + 2, 0), 120) && !air.reach(Vec3.ZERO, 200), "near it, and only while it runs");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void lifeSupportNeedsPower(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.LIFE_SUPPORT.get());
        LifeSupportBlockEntity support = h.getBlockEntity(AT);
        Vec3 near = Vec3.atCenterOf(h.absolutePos(AT.above(2)));
        support.second(h.getLevel(), true);
        h.assertTrue(!h.getBlockState(AT).getValue(AuraBlock.LIT) && !AirSupplies.of(h.getLevel()).reach(near, h.getLevel().getGameTime()), "nothing without power");
        Vec3 far = Vec3.atCenterOf(h.absolutePos(AT.above(LifeSupportBlockEntity.REACH + 1)));
        support.energy.set(1000);
        support.second(h.getLevel(), false);
        h.assertTrue(support.energy.energy() == 1000, "nobody there: costs nothing");
        support.second(h.getLevel(), true);
        h.assertTrue(support.energy.energy() == 1000 - LifeSupportBlockEntity.WATTS && h.getBlockState(AT).getValue(AuraBlock.LIT) && AirSupplies.of(h.getLevel()).reach(near, h.getLevel().getGameTime()), "air");
        h.assertFalse(AirSupplies.of(h.getLevel()).reach(far, h.getLevel().getGameTime()), "only a tent, not a hall");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void lightOnTheMoonOnly(GameTestHelper h) {
        var zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 2, 3));
        double before = zombie.getAttributeValue(Attributes.GRAVITY), fall = zombie.getAttributeValue(Attributes.SAFE_FALL_DISTANCE);
        Moon.setLight(zombie, Planet.MOON);
        Moon.setLight(zombie, Planet.MOON);
        h.assertTrue(Math.abs(zombie.getAttributeValue(Attributes.GRAVITY) - before * 0.4) < 1e-6 && zombie.getAttributeValue(Attributes.SAFE_FALL_DISTANCE) == fall + 8, "light, once");
        Moon.setLight(zombie, null);
        h.assertTrue(zombie.getAttributeValue(Attributes.GRAVITY) == before && zombie.getAttributeValue(Attributes.SAFE_FALL_DISTANCE) == fall, "and heavy again");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void moonFieldMakesLight(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.MOON_FIELD.get());
        MoonFieldBlockEntity field = h.getBlockEntity(AT);
        var zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 2, 5));
        double before = zombie.getAttributeValue(Attributes.GRAVITY);
        field.second(h.getLevel(), true);
        h.assertTrue(zombie.getAttributeValue(Attributes.GRAVITY) == before, "not without power");
        field.energy.set(5000);
        h.setBlock(AT.west(), Blocks.REDSTONE_BLOCK);
        field.second(h.getLevel(), true);
        h.assertTrue(zombie.getAttributeValue(Attributes.GRAVITY) == before && field.energy.energy() == 5000, "off with a signal");
        h.setBlock(AT.west(), Blocks.AIR);
        field.second(h.getLevel(), true);
        h.assertTrue(Math.abs(zombie.getAttributeValue(Attributes.GRAVITY) - before * 0.4) < 1e-6, "light");
        zombie.removeAllEffects();
        h.assertTrue(zombie.getAttributeValue(Attributes.GRAVITY) == before, "and heavy again");
        h.succeed();
    }

    /** A 3x2x3 hollow stone room at x=1..5, y=1..4, z=1..5 inside the 8x6x8 arena. */
    private static void stoneRoom(GameTestHelper h) {
        BlockPos.betweenClosed(1, 1, 1, 5, 4, 5).forEach(pos -> {
            boolean wall = pos.getX() == 1 || pos.getX() == 5 || pos.getY() == 1 || pos.getY() == 4 || pos.getZ() == 1 || pos.getZ() == 5;
            h.setBlock(pos, wall ? Blocks.STONE : Blocks.AIR);
        });
    }

    private static void door(GameTestHelper h, BlockPos pos, boolean open) {
        BlockState base = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH).setValue(DoorBlock.OPEN, open);
        h.setBlock(pos, base.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        h.setBlock(pos.above(), base.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    @GameTest(template = "empty")
    public static void airRoomFindsClosedRooms(GameTestHelper h) {
        stoneRoom(h);
        BlockPos inside = new BlockPos(3, 2, 3), doorPos = new BlockPos(3, 2, 1), window = new BlockPos(1, 2, 3), cable = new BlockPos(5, 2, 3);
        door(h, doorPos, false);
        h.setBlock(cable, ModBlocks.COPPER_CABLE.get());
        h.setBlock(cable.east(), ModBlocks.COPPER_CABLE.get());
        AirRoom.Result closed = AirRoom.find(h.getLevel(), h.absolutePos(inside), 64);
        // 3*2*3 = 18 air blocks + 1 cable in the wall; closed door facing north occludes the south face of doorPos
        h.assertTrue(closed.closed() && !closed.unknown() && closed.leak() == null && closed.blocks().size() == 19,
                "closed room with door and cable should have 19 blocks, got " + (closed.closed() ? closed.blocks().size() : closed));

        door(h, doorPos, true);
        AirRoom.Result openDoor = AirRoom.find(h.getLevel(), h.absolutePos(inside), 64);
        h.assertTrue(!openDoor.closed() && !openDoor.unknown() && openDoor.leak() != null, "open door should leak to the sky");

        door(h, doorPos, false);
        h.setBlock(window, Blocks.GLASS);
        AirRoom.Result glass = AirRoom.find(h.getLevel(), h.absolutePos(inside), 64);
        h.assertTrue(glass.closed() && glass.blocks().size() == 19, "a window of glass should hold");

        h.setBlock(window, Blocks.AIR);
        AirRoom.Result gap = AirRoom.find(h.getLevel(), h.absolutePos(inside), 64);
        h.assertTrue(!gap.closed() && !gap.unknown() && gap.leak() != null, "a gap should leak");

        h.setBlock(window, Blocks.STONE);
        AirRoom.Result tooSmall = AirRoom.find(h.getLevel(), h.absolutePos(inside), 10);
        h.assertTrue(!tooSmall.closed() && !tooSmall.unknown() && tooSmall.leak() == null, "room bigger than max should not be closed");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void oxygenVentSuppliesARoom(GameTestHelper h) {
        stoneRoom(h);
        BlockPos ventPos = new BlockPos(3, 2, 5);
        h.setBlock(ventPos, ModBlocks.OXYGEN_VENT.get().defaultBlockState().setValue(OxygenVentBlock.FACING, Direction.NORTH));
        OxygenVentBlockEntity vent = h.getBlockEntity(ventPos);
        Vec3 inside = Vec3.atCenterOf(h.absolutePos(new BlockPos(3, 2, 3))), outside = Vec3.atCenterOf(h.absolutePos(new BlockPos(0, 2, 3)));
        long now = h.getLevel().getGameTime();

        h.assertTrue(h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(ventPos), Direction.NORTH) == null, "no fluid on the front");
        IFluidHandler back = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(ventPos), Direction.SOUTH);
        h.assertTrue(back != null && back.drain(100, IFluidHandler.FluidAction.EXECUTE).isEmpty(), "fill-only on the other sides");

        vent.energy.set(10_000);
        vent.second(h.getLevel(), true);
        h.assertTrue(!h.getBlockState(ventPos).getValue(OxygenVentBlock.LIT) && vent.energy.energy() == 10_000 && !AirSupplies.of(h.getLevel()).reach(inside, now), "nothing without oxygen");

        back.fill(new FluidStack(ModFluids.OXYGEN, 1000), IFluidHandler.FluidAction.EXECUTE);
        h.setBlock(ventPos.south(), Blocks.REDSTONE_BLOCK);
        vent.second(h.getLevel(), true);
        h.assertTrue(!h.getBlockState(ventPos).getValue(OxygenVentBlock.LIT) && vent.energy.energy() == 10_000 && vent.tank.getFluidAmount() == 1000 && !AirSupplies.of(h.getLevel()).reach(inside, now), "nothing with redstone");
        h.setBlock(ventPos.south(), Blocks.AIR);

        vent.second(h.getLevel(), true);
        h.assertTrue(h.getBlockState(ventPos).getValue(OxygenVentBlock.LIT), "should be lit");
        h.assertTrue(AirSupplies.of(h.getLevel()).reach(inside, now) && !AirSupplies.of(h.getLevel()).reach(outside, now), "reaches inside, not outside");
        h.assertTrue(vent.energy.energy() == 10_000 - OxygenVentBlockEntity.WATTS && vent.tank.getFluidAmount() == 999, "uses 200 J and 1 mB");

        // break a wall: keeps air for 10 s once the leak is seen, then loses it and uses nothing
        h.setBlock(new BlockPos(1, 2, 3), Blocks.AIR);
        vent.second(h.getLevel(), true); // odd second, no scan yet
        for (int s = 0; s < OxygenVentBlockEntity.GRACE; s++) {
            vent.second(h.getLevel(), true);
            h.assertTrue(AirSupplies.of(h.getLevel()).reach(inside, now), "keeps air at grace second " + (s + 1));
        }
        double energyBefore = vent.energy.energy();
        int oxygenBefore = vent.tank.getFluidAmount();
        vent.second(h.getLevel(), true);
        h.assertTrue(!AirSupplies.of(h.getLevel()).reach(inside, now) && !h.getBlockState(ventPos).getValue(OxygenVentBlock.LIT), "loses air after 10 s");
        h.assertTrue(vent.energy.energy() == energyBefore && vent.tank.getFluidAmount() == oxygenBefore, "uses nothing once room is lost");
        h.succeed();
    }

    /** Charged Eclipse helmet and chestplate with oxygen give air on the Moon and under water at 1 mB/s, cost nothing where there is air, and refill in a vent's room. */
    @GameTest(template = "empty")
    public static void eclipseSuitBreathesOnTheMoon(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack helmet = EnergyItem.full(ModItems.ECLIPSE_HELMET.toStack());
        ItemStack chest = EnergyItem.full(ModItems.ECLIPSE_CHESTPLATE.toStack());
        PoweredSuit.fillOxygen(chest, 50);
        player.setItemSlot(EquipmentSlot.HEAD, helmet);
        player.setItemSlot(EquipmentSlot.CHEST, chest);

        // On the Moon without other air: breathes and uses 1 mB on the second tick, 0 on other ticks
        player.tickCount = 20;
        LivingBreatheEvent moonHit = new LivingBreatheEvent(player, true, 1, 4);
        Moon.breathe(moonHit, player, Planet.MOON, false);
        h.assertTrue(moonHit.canBreathe() && PoweredSuit.oxygen(chest) == 49, "should breathe on the Moon for 1 mB/s, has " + PoweredSuit.oxygen(chest));

        player.tickCount = 21;
        LivingBreatheEvent midSecond = new LivingBreatheEvent(player, true, 1, 4);
        Moon.breathe(midSecond, player, Planet.MOON, false);
        h.assertTrue(midSecond.canBreathe() && PoweredSuit.oxygen(chest) == 49, "should only drain once a second");

        // Under water without other air
        player.tickCount = 40;
        LivingBreatheEvent underwater = new LivingBreatheEvent(player, false, 1, 4);
        Moon.breathe(underwater, player, null, false);
        h.assertTrue(underwater.canBreathe() && PoweredSuit.oxygen(chest) == 48, "should breathe under water for 1 mB/s");

        // Where there is air (supplied on Moon, or surface): uses nothing
        player.tickCount = 60;
        LivingBreatheEvent supplied = new LivingBreatheEvent(player, true, 1, 4);
        Moon.breathe(supplied, player, Planet.MOON, true);
        h.assertTrue(supplied.canBreathe() && PoweredSuit.oxygen(chest) == 48, "supplied air costs no suit oxygen");
        LivingBreatheEvent surface = new LivingBreatheEvent(player, true, 1, 4);
        Moon.breathe(surface, player, null, false);
        h.assertTrue(surface.canBreathe() && PoweredSuit.oxygen(chest) == 48, "surface air costs no suit oxygen");

        // Missing helmet or wrong helmet
        player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        LivingBreatheEvent noHelmet = new LivingBreatheEvent(player, true, 1, 4);
        Moon.breathe(noHelmet, player, Planet.MOON, false);
        h.assertTrue(!noHelmet.canBreathe() && PoweredSuit.oxygen(chest) == 48, "needs the eclipse helmet");
        player.setItemSlot(EquipmentSlot.HEAD, EnergyItem.full(ModItems.VOLT_HELMET.toStack()));
        LivingBreatheEvent wrongHelmet = new LivingBreatheEvent(player, true, 1, 4);
        Moon.breathe(wrongHelmet, player, Planet.MOON, false);
        h.assertTrue(!wrongHelmet.canBreathe() && PoweredSuit.oxygen(chest) == 48, "volt helmet does not seal");

        // Missing chestplate
        player.setItemSlot(EquipmentSlot.HEAD, helmet);
        player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        LivingBreatheEvent noChest = new LivingBreatheEvent(player, true, 1, 4);
        Moon.breathe(noChest, player, Planet.MOON, false);
        h.assertFalse(noChest.canBreathe(), "needs the eclipse chestplate");

        // Either piece uncharged
        player.setItemSlot(EquipmentSlot.CHEST, chest);
        ItemStack emptyHelmet = ModItems.ECLIPSE_HELMET.toStack();
        player.setItemSlot(EquipmentSlot.HEAD, emptyHelmet);
        LivingBreatheEvent deadHelmet = new LivingBreatheEvent(player, true, 1, 4);
        Moon.breathe(deadHelmet, player, Planet.MOON, false);
        h.assertTrue(!deadHelmet.canBreathe() && PoweredSuit.oxygen(chest) == 48, "uncharged helmet gives no air");

        player.setItemSlot(EquipmentSlot.HEAD, helmet);
        EnergyItem.drain(chest, Integer.MAX_VALUE);
        LivingBreatheEvent deadChest = new LivingBreatheEvent(player, true, 1, 4);
        Moon.breathe(deadChest, player, Planet.MOON, false);
        h.assertTrue(!deadChest.canBreathe() && PoweredSuit.oxygen(chest) == 48, "uncharged chestplate gives no air");

        // Empty oxygen
        EnergyItem.full(chest);
        ItemStack dryChest = EnergyItem.full(ModItems.ECLIPSE_CHESTPLATE.toStack());
        player.setItemSlot(EquipmentSlot.CHEST, dryChest);
        LivingBreatheEvent noAir = new LivingBreatheEvent(player, true, 1, 4);
        Moon.breathe(noAir, player, Planet.MOON, false);
        h.assertFalse(noAir.canBreathe(), "empty oxygen gives no air");

        // Auto-refills at 20 mB/s while standing in an active Oxygen Vent's room
        stoneRoom(h);
        BlockPos ventPos = new BlockPos(3, 2, 5);
        h.setBlock(ventPos, ModBlocks.OXYGEN_VENT.get().defaultBlockState().setValue(OxygenVentBlock.FACING, Direction.NORTH));
        OxygenVentBlockEntity vent = h.getBlockEntity(ventPos);
        vent.energy.set(10_000);
        vent.tank.fill(new FluidStack(ModFluids.OXYGEN, 1000), IFluidHandler.FluidAction.EXECUTE);
        vent.second(h.getLevel(), true);
        player.setItemSlot(EquipmentSlot.CHEST, chest);
        player.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(3, 2, 3))));
        player.tickCount = 80;
        Moon.onBreathe(new LivingBreatheEvent(player, true, 1, 4));
        h.assertTrue(PoweredSuit.oxygen(chest) == 48 + PoweredSuit.OXYGEN_REFILL
                && vent.tank.getFluidAmount() == 999 - PoweredSuit.OXYGEN_REFILL,
                "should refill 20 mB from the vent, chest has " + PoweredSuit.oxygen(chest) + ", vent has " + vent.tank.getFluidAmount());
        AirSupplies.of(h.getLevel()).remove(h.absolutePos(ventPos));
        h.succeed();
    }

    /** Large pad: needs, 50 kW charge rate, both fluid hatches, oxygen in describe/Reading, and doubled cargo plus crystals. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void largeRocketNeedsAndCargo(GameTestHelper h) {
        MissionControlBlockEntity control = buildPad(h, LARGE_AT, Rocket.LARGE);
        h.assertTrue(control.rocket() == Rocket.LARGE, "large pad should form as LARGE");
        h.assertTrue(Math.abs(control.port.wanted() - Rocket.LARGE.watts / 20.0) < 1e-6, "50 kW charge rate, got " + control.port.wanted());

        // Parts: 32 titanium, 32 steel, 16 circuits, 8 batteries, 4 uranium
        h.assertTrue(left(control, new ItemStack(ModItems.TITANIUM_PLATE.get(), 40)) == 8
                && left(control, new ItemStack(ModItems.STEEL_PLATE.get(), 40)) == 8
                && left(control, new ItemStack(ModItems.CIRCUIT.get(), 20)) == 4
                && left(control, new ItemStack(Items.DIRT)) == 1, "takes exact large parts and rejects junk");
        for (int i = 0; i < 8; i++) {
            h.assertTrue(left(control, new ItemStack(ModItems.BATTERY.get())) == 0, "battery " + i);
        }
        h.assertTrue(left(control, new ItemStack(ModItems.BATTERY.get())) == 1, "no 9th battery");
        h.assertTrue(left(control, new ItemStack(ModItems.URANIUM_INGOT.get(), 4)) == 0, "4 uranium");
        h.assertTrue(control.built() == 1, "large rocket should be whole, is " + control.built());
        h.assertTrue(control.describe().getString().contains("oxygen"), "describe should name missing oxygen: " + control.describe().getString());

        // Both back hatches take rocket fuel and oxygen, refuse other fluids, and never drain
        IFluidHandler leftHatch = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(LARGE_AT.south(6).east()), null);
        IFluidHandler rightHatch = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(LARGE_AT.south(6).west()), null);
        h.assertTrue(leftHatch != null && rightHatch != null, "both back hatches should connect");
        h.assertTrue(leftHatch.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE) == 0, "refuses water");
        h.assertTrue(rightHatch.fill(new FluidStack(ModFluids.DIESEL.source, 1000), IFluidHandler.FluidAction.EXECUTE) == 0, "refuses diesel");
        h.assertTrue(leftHatch.fill(new FluidStack(ModFluids.ROCKET_FUEL.source, 16_000), IFluidHandler.FluidAction.EXECUTE) == 16_000, "fuel in left hatch");
        h.assertTrue(rightHatch.fill(new FluidStack(ModFluids.ROCKET_FUEL.source, 20_000), IFluidHandler.FluidAction.EXECUTE) == 16_000, "rest of 32 buckets in right hatch");
        double readingBeforeOxygen = control.reading().part();
        h.assertTrue(rightHatch.fill(new FluidStack(ModFluids.OXYGEN, 16_000), IFluidHandler.FluidAction.EXECUTE) == 16_000, "oxygen in right hatch");
        h.assertTrue(leftHatch.fill(new FluidStack(ModFluids.OXYGEN, 20_000), IFluidHandler.FluidAction.EXECUTE) == 16_000, "rest of 32 buckets in left hatch");
        h.assertTrue(control.reading().part() > readingBeforeOxygen, "Reading should count oxygen");
        h.assertTrue(leftHatch.drain(1000, IFluidHandler.FluidAction.EXECUTE).isEmpty() && rightHatch.drain(1000, IFluidHandler.FluidAction.EXECUTE).isEmpty(), "fill-only hatches");
        h.assertFalse(control.describe().getString().contains("oxygen"), "oxygen filled: " + control.describe().getString());

        h.assertTrue(left(control, new ItemStack(ModItems.CANNED_FOOD.get(), 16)) == 0 && left(control, new ItemStack(ModItems.COFFEE.get(), 8)) == 0, "supplies");
        control.launch(h.getLevel());
        h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.ON_THE_PAD, "not without 4 MJ");
        control.energy.set(Rocket.LARGE.energy);
        h.assertTrue(Math.abs(control.reading().part() - 1.0) < 1e-6, "full reading should be 1, got " + control.reading().part());

        h.runAfterDelay(20, () -> {
            control.launch(h.getLevel());
            h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.COUNTDOWN, "should count, but " + control.describe().getString());
            h.assertTrue(control.describe().getString().contains("4"), "countdown should mention 4 seats: " + control.describe().getString());
            control.skip(200);
        });
        h.runAfterDelay(22, () -> {
            h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.RISING && control.tank.isEmpty() && control.oxygen.isEmpty() && control.energy.energy() == 0, "lift-off uses fuel, oxygen, energy");
            control.skip(200);
        });
        h.runAfterDelay(24, () -> {
            h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.AWAY && control.height(0) < 0, "gone");
            control.skip(6000);
        });
        h.runAfterDelay(26, () -> {
            h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.LANDING && control.height(0) > 100, "landing");
            control.skip(200);
        });
        h.runAfterDelay(28, () -> {
            h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.ON_THE_PAD && control.built() == 1 && control.rocket() == Rocket.LARGE, "home intact");
            int rocks = 0, cheese = 0, crystals = 0;
            for (int slot = 0; slot < control.items.getSlots(); slot++) {
                ItemStack stack = control.items.extractItem(slot, 64, false);
                rocks += stack.is(ModItems.MOON_ROCK) ? stack.getCount() : 0;
                cheese += stack.is(ModItems.MOON_CHEESE) ? stack.getCount() : 0;
                crystals += stack.is(ModItems.MOON_CRYSTAL) ? stack.getCount() : 0;
            }
            h.assertTrue(rocks >= 48 && rocks <= 80 && cheese >= 8 && cheese <= 16 && crystals >= 2 && crystals <= 4,
                    rocks + " rocks, " + cheese + " cheese, " + crystals + " crystals");
            h.assertTrue(left(control, new ItemStack(ModItems.COFFEE.get(), 8)) == 0, "large supplies were used up");
            clearPad(h);
            h.succeed();
        });
    }

    /** Switching pads keeps overlapping parts up to the new limit, drops the rest in front, trims fluids/energy, and breaking drops all parts. */
    @GameTest(template = "empty")
    public static void padSwitchKeepsAndDropsParts(GameTestHelper h) {
        MissionControlBlockEntity control = buildPad(h, LARGE_AT, Rocket.SMALL);
        fillRocket(h, control, Rocket.SMALL);
        h.assertTrue(control.rocket() == Rocket.SMALL && control.built() == 1, "starts small");

        // SMALL -> LARGE: keeps 32 steel, drops 32 steel; keeps all circuits, batteries, uranium, food, coffee, fuel, energy
        rebuildPad(h, LARGE_AT, Rocket.LARGE);
        control.look();
        h.assertTrue(control.rocket() == Rocket.LARGE, "switched to large");
        h.assertItemEntityCountIs(ModItems.STEEL_PLATE.get(), LARGE_AT.north(), 3, 32);
        h.assertItemEntityCountIs(ModItems.CIRCUIT.get(), LARGE_AT.north(), 3, 0);
        h.assertTrue(control.items.getStackInSlot(0).isEmpty() && control.items.getStackInSlot(1).getCount() == 32
                && control.items.getStackInSlot(2).getCount() == 16 && control.items.getStackInSlot(3).getCount() == 4
                && control.items.getStackInSlot(4).getCount() == 4 && control.items.getStackInSlot(5).getCount() == 8
                && control.items.getStackInSlot(6).getCount() == 4, "overlapping items kept");
        h.assertTrue(control.tank.getFluidAmount() == Rocket.SMALL.fuel && control.oxygen.isEmpty() && control.energy.energy() == Rocket.SMALL.energy, "fuel and energy kept");
        h.killAllEntities();

        // Top up to full LARGE, then switch LARGE -> SMALL
        h.assertTrue(left(control, new ItemStack(ModItems.TITANIUM_PLATE.get(), 32)) == 0, "titanium");
        for (int i = 0; i < 4; i++) {
            h.assertTrue(left(control, new ItemStack(ModItems.BATTERY.get())) == 0, "more batteries");
        }
        h.assertTrue(left(control, new ItemStack(ModItems.CANNED_FOOD.get(), 8)) == 0 && left(control, new ItemStack(ModItems.COFFEE.get(), 4)) == 0, "more supplies");
        control.tank.setFluid(new FluidStack(ModFluids.ROCKET_FUEL.source, Rocket.LARGE.fuel));
        control.oxygen.setFluid(new FluidStack(ModFluids.OXYGEN, Rocket.LARGE.oxygen));
        control.energy.set(Rocket.LARGE.energy);

        rebuildPad(h, LARGE_AT, Rocket.SMALL);
        control.look();
        h.assertTrue(control.rocket() == Rocket.SMALL, "switched back to small");
        h.assertItemEntityCountIs(ModItems.TITANIUM_PLATE.get(), LARGE_AT.north(), 3, 32);
        h.assertItemEntityCountIs(ModItems.BATTERY.get(), LARGE_AT.north(), 3, 4);
        h.assertItemEntityCountIs(ModItems.CANNED_FOOD.get(), LARGE_AT.north(), 3, 8);
        h.assertItemEntityCountIs(ModItems.COFFEE.get(), LARGE_AT.north(), 3, 4);
        h.assertItemEntityCountIs(ModItems.STEEL_PLATE.get(), LARGE_AT.north(), 3, 0);
        h.assertTrue(control.items.getStackInSlot(0).getCount() == 32 && control.items.getStackInSlot(1).getCount() == 16
                && control.items.getStackInSlot(2).getCount() == 4 && control.items.getStackInSlot(3).getCount() == 4
                && control.items.getStackInSlot(4).getCount() == 8 && control.items.getStackInSlot(5).getCount() == 4, "small kept exact overlap");
        h.assertTrue(control.tank.getFluidAmount() == Rocket.SMALL.fuel && control.oxygen.isEmpty() && control.energy.energy() == Rocket.SMALL.energy, "fluids and energy trimmed to small");
        h.killAllEntities();

        // Rebuild LARGE, finish it, and break Mission Control: all parts come back
        rebuildPad(h, LARGE_AT, Rocket.LARGE);
        control.look();
        left(control, new ItemStack(ModItems.TITANIUM_PLATE.get(), 32));
        for (int i = 0; i < 4; i++) {
            left(control, new ItemStack(ModItems.BATTERY.get()));
        }
        h.assertTrue(control.built() == 1, "full large rocket");
        h.setBlock(LARGE_AT, Blocks.AIR);
        h.assertItemEntityCountIs(ModItems.TITANIUM_PLATE.get(), LARGE_AT, 3, 32);
        h.assertItemEntityCountIs(ModItems.STEEL_PLATE.get(), LARGE_AT, 3, 32);
        h.assertItemEntityCountIs(ModItems.CIRCUIT.get(), LARGE_AT, 3, 16);
        h.assertItemEntityCountIs(ModItems.BATTERY.get(), LARGE_AT, 3, 8);
        h.assertItemEntityCountIs(ModItems.URANIUM_INGOT.get(), LARGE_AT, 3, 4);
        h.killAllEntities();
        clearPad(h);
        h.succeed();
    }

    /** Four players fly together, a fifth is refused, and one leaving on the way doesn't throw the other out. */
    @GameTest(template = "empty", timeoutTicks = 120)
    public static void friendsFlyAndOneLeaves(GameTestHelper h) {
        MissionControlBlockEntity control = buildPad(h, LARGE_AT, Rocket.LARGE);
        fillRocket(h, control, Rocket.LARGE);
        Player first = traveller(h), second = traveller(h), third = traveller(h), fourth = traveller(h), fifth = traveller(h);

        h.runAfterDelay(20, () -> {
            control.launch(h.getLevel());
            h.assertTrue(control.board(h.getLevel(), first), "first boards");
            h.assertTrue(control.board(h.getLevel(), second), "second boards");
            h.assertTrue(control.board(h.getLevel(), third) && control.board(h.getLevel(), fourth), "two more behind them");
            h.assertFalse(control.board(h.getLevel(), fifth), "fifth refused");
            h.assertTrue(first.getVehicle().distanceTo(fourth.getVehicle()) > 1 && third.getVehicle().distanceTo(fourth.getVehicle()) > 0.7, "nobody sits on a lap");
            h.assertTrue(first.getVehicle() instanceof RocketSeat && second.getVehicle() instanceof RocketSeat && first.getVehicle() != second.getVehicle(), "two separate seats");
            control.skip(200);
        });
        h.runAfterDelay(22, () -> {
            h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.RISING, "rising");
            control.skip(100);
        });
        h.runAfterDelay(25, () -> {
            int padY = h.absolutePos(LARGE_AT).getY();
            h.assertTrue(first.getVehicle() != null && first.getVehicle().getY() > padY + 20 && !first.isOnFire(), "first rising safely");
            h.assertTrue(second.getVehicle() != null && second.getVehicle().getY() > padY + 20 && !second.isOnFire(), "second rising safely");
            first.stopRiding();
            third.stopRiding();
            fourth.stopRiding();
        });
        h.runAfterDelay(28, () -> {
            int padY = h.absolutePos(LARGE_AT).getY();
            h.assertTrue(!first.isPassenger() && first.position().distanceTo(Vec3.atCenterOf(h.absolutePos(LARGE_AT))) < 5, "first returned safely");
            h.assertTrue(second.isPassenger() && second.getVehicle().getY() > padY + 20, "second stays in seat");
            control.skip(200);
        });
        h.runAfterDelay(30, () -> control.skip(Planet.MOON.ride));
        h.runAfterDelay(34, () -> {
            h.assertTrue(!second.isPassenger() && second.position().distanceTo(Vec3.atCenterOf(h.absolutePos(LARGE_AT))) < 5, "second returned safely");
            h.assertEntityNotPresent(ModEntities.ROCKET_SEAT.get());
            clearPad(h);
            h.succeed();
        });
    }

    /** Breaking the pad after lift-off doesn't stop the flight or change the rocket's size. */
    @GameTest(template = "empty", timeoutTicks = 120)
    public static void flightGoesOnWhenPadIsBroken(GameTestHelper h) {
        MissionControlBlockEntity control = buildPad(h, LARGE_AT, Rocket.LARGE);
        fillRocket(h, control, Rocket.LARGE);

        h.runAfterDelay(20, () -> {
            control.launch(h.getLevel());
            control.skip(200);
        });
        h.runAfterDelay(22, () -> {
            h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.RISING && control.rocket() == Rocket.LARGE, "rising");
            clearPadExcept(h, LARGE_AT);
            control.skip(200);
        });
        h.runAfterDelay(24, () -> {
            h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.AWAY && control.rocket() == Rocket.LARGE, "away as LARGE");
            control.skip(6000);
        });
        h.runAfterDelay(26, () -> {
            h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.LANDING && control.rocket() == Rocket.LARGE, "landing as LARGE");
            control.skip(200);
        });
        h.runAfterDelay(28, () -> {
            h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.ON_THE_PAD && control.rocket() == Rocket.LARGE, "landed as LARGE");
            int rocks = 0, crystals = 0;
            for (int slot = 0; slot < control.items.getSlots(); slot++) {
                ItemStack stack = control.items.extractItem(slot, 64, false);
                rocks += stack.is(ModItems.MOON_ROCK) ? stack.getCount() : 0;
                crystals += stack.is(ModItems.MOON_CRYSTAL) ? stack.getCount() : 0;
            }
            h.assertTrue(rocks >= 48 && crystals >= 2, "brought large cargo: " + rocks + " rocks, " + crystals + " crystals");
            clearPad(h);
            h.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 120)
    public static void smallSavedInEveryPhase(GameTestHelper h) {
        checkSaveLoadInEveryPhase(h, Rocket.SMALL);
    }

    @GameTest(template = "empty", timeoutTicks = 120)
    public static void largeSavedInEveryPhase(GameTestHelper h) {
        checkSaveLoadInEveryPhase(h, Rocket.LARGE);
    }

    private static void checkSaveLoadInEveryPhase(GameTestHelper h, Rocket size) {
        MissionControlBlockEntity control = buildPad(h, LARGE_AT, size);
        fillRocket(h, control, size);

        MissionControlBlockEntity onPad = roundTrip(h, control);
        h.assertTrue(onPad.rocket() == size && onPad.phase() == MissionControlBlockEntity.Phase.ON_THE_PAD && onPad.built() == 1
                && onPad.tank.getFluidAmount() == size.fuel && onPad.oxygen.getFluidAmount() == size.oxygen && onPad.energy.energy() == size.energy,
                size + " ON_THE_PAD save/load");

        h.runAfterDelay(20, () -> {
            control.launch(h.getLevel());
            MissionControlBlockEntity countdown = roundTrip(h, control);
            h.assertTrue(countdown.rocket() == size && countdown.phase() == MissionControlBlockEntity.Phase.COUNTDOWN && countdown.built() == 1
                    && countdown.tank.getFluidAmount() == size.fuel && countdown.oxygen.getFluidAmount() == size.oxygen && countdown.energy.energy() == size.energy,
                    size + " COUNTDOWN save/load");
            control.skip(200);
        });
        h.runAfterDelay(22, () -> {
            MissionControlBlockEntity rising = roundTrip(h, control);
            h.assertTrue(rising.rocket() == size && rising.phase() == MissionControlBlockEntity.Phase.RISING && rising.built() == 1
                    && Math.abs(rising.height(0) - control.height(0)) < 1e-6 && rising.tank.isEmpty() && rising.oxygen.isEmpty() && rising.energy.energy() == 0,
                    size + " RISING save/load");
            control.skip(200);
        });
        h.runAfterDelay(24, () -> {
            MissionControlBlockEntity away = roundTrip(h, control);
            h.assertTrue(away.rocket() == size && away.phase() == MissionControlBlockEntity.Phase.AWAY && away.height(0) < 0,
                    size + " AWAY save/load");
            control.skip(6000);
        });
        h.runAfterDelay(26, () -> {
            MissionControlBlockEntity landing = roundTrip(h, control);
            h.assertTrue(landing.rocket() == size && landing.phase() == MissionControlBlockEntity.Phase.LANDING && Math.abs(landing.height(0) - control.height(0)) < 1e-6,
                    size + " LANDING save/load");
            clearPad(h);
            h.succeed();
        });
    }

    /** The screen of a pad that has just been rebuilt in the other size: the client gets the new size first, or its buttons would be others than the server's. */
    @GameTest(template = "empty")
    public static void rebuiltPadHasItsButtons(GameTestHelper h) {
        clearPad(h);
        MissionControlBlockEntity control = buildPad(h, LARGE_AT, Rocket.SMALL);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        for (Rocket size : new Rocket[] {Rocket.LARGE, Rocket.SMALL}) {
            rebuildPad(h, LARGE_AT, size);
            control.onOpen(player);
            h.assertTrue(control.rocket() == size, "should see at once that it is " + size);
            MissionControlBlockEntity client = new MissionControlBlockEntity(control.getBlockPos(), control.getBlockState());
            client.setLevel(h.getLevel());
            client.loadWithComponents(control.getUpdatePacket().getTag(), h.getLevel().registryAccess());
            PanelMenu here = new PanelMenu(1, player.getInventory(), control), there = new PanelMenu(1, player.getInventory(), client);
            h.assertTrue(here.buttons == there.buttons && here.gauges == there.gauges, size + ": " + here.buttons + " buttons, but the client has " + there.buttons);
        }
        clearPad(h);
        h.succeed();
    }

    /** The coffee for the crew comes by pipe. The rocket takes its eight, and the ninth waits on the way and isn't lost. */
    @GameTest(template = "empty", timeoutTicks = 800)
    public static void coffeeReachesTheRocket(GameTestHelper h) {
        MissionControlBlockEntity control = buildPad(h, LARGE_AT, Rocket.LARGE);
        BlockPos end = LARGE_AT.north(), machineAt = end.west(2);
        h.setBlock(machineAt, ModBlocks.COFFEE_MACHINE.get().defaultBlockState().setValue(CoffeeMachineBlock.FACING, Direction.EAST));
        for (BlockPos pos : List.of(h.absolutePos(end.west()), h.absolutePos(end))) {
            h.getLevel().setBlockAndUpdate(pos, Block.updateFromNeighbourShapes(ModBlocks.ITEM_PIPES.get(PipeMaterial.BRONZE).get().defaultBlockState(), h.getLevel(), pos));
        }
        CoffeeMachineBlockEntity machine = h.getBlockEntity(machineAt);
        machine.beans.insertItem(0, ModItems.ROASTED_COFFEE_BEANS.toStack(9), false);
        machine.cups.insertItem(0, ModItems.CUP.toStack(9), false);
        h.onEachTick(() -> machine.inlet.fill(new FluidStack(ModFluids.STEAM.get(), CoffeeMachineBlockEntity.STEAM), IFluidHandler.FluidAction.EXECUTE));
        h.startSequence().thenWaitUntil(() -> h.assertTrue(coffee(control) == 8 && machine.cups.stack().isEmpty(), "eight should arrive, not " + coffee(control) + ", " + machine.cups.stack().getCount() + " cups left"))
                .thenIdle(60).thenExecute(() -> {
                    h.assertTrue(coffee(control) == 8, "no more than it needs");
                    h.assertItemEntityNotPresent(ModItems.COFFEE.get(), end, 3);
                    BlockPos.betweenClosed(machineAt, end).forEach(pos -> h.setBlock(pos, Blocks.AIR));
                    h.assertItemEntityCountIs(ModItems.COFFEE.get(), end.west(), 3, 1);
                    clearPad(h);
                }).thenSucceed();
    }

    private static int coffee(MissionControlBlockEntity control) {
        int slot = control.rocket().slotOf(ModItems.COFFEE.get());
        return control.items.getStackInSlot(slot).getCount();
    }

    /** Dark plains, lower and flatter than the rest, within reach of where one lands. */
    @GameTest(template = "empty")
    public static void moonHasMaria(GameTestHelper h) throws IOException {
        BiomeSource source = Land.regions(h.getLevel(), "moon");
        for (long seed : new long[] {1, 1976, -42}) {
            RandomState random = Land.of(h.getLevel(), "moon", seed).random();
            int all = 0, dark = 0, nearest = Integer.MAX_VALUE;
            double lowest = 128, highest = 0, hills = 0;
            for (int x = -3000; x <= 3000; x += 60) {
                for (int z = -3000; z <= 3000; z += 60, all++) {
                    double y = 64 + 32 * random.router().finalDensity().compute(new DensityFunction.SinglePointContext(x, 64, z));
                    if (!source.getNoiseBiome(QuartPos.fromBlock(x), 0, QuartPos.fromBlock(z), random.sampler()).is(RTTC.id("moon_mare"))) {
                        hills = Math.max(hills, y);
                        continue;
                    }
                    dark++;
                    nearest = Math.min(nearest, (int) Math.hypot(x, z));
                    if (random.router().temperature().compute(new DensityFunction.SinglePointContext(x, 0, z)) < -0.35) { // not on the shore
                        lowest = Math.min(lowest, y);
                        highest = Math.max(highest, y);
                    }
                }
            }
            h.assertTrue(dark > all / 10 && dark < all / 2 && nearest < 1500, dark + " of " + all + " are dark, the nearest " + nearest + " away");
            h.assertTrue(highest - lowest < 8 && highest < 64 && hills > highest + 8, "flat plains from " + lowest + " to " + highest + " and hills up to " + hills);
        }
        h.succeed();
    }

    /** Only there are caves, and they go through all that the Moon is made of. */
    @GameTest(template = "empty")
    public static void mariaHaveLavaTubes(GameTestHelper h) {
        var biomes = h.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        var carvers = List.copyOf(Lists.newArrayList(biomes.getOrThrow(ResourceKey.create(Registries.BIOME, RTTC.id("moon_mare"))).getGenerationSettings().getCarvers(GenerationStep.Carving.AIR)));
        h.assertTrue(carvers.size() == 1 && Stream.of(ModBlocks.MARE_STONE, ModBlocks.MOON_STONE, ModBlocks.MOON_DUST).allMatch(block -> carvers.getFirst().value().config().replaceable.contains(block)), "one kind of cave");
        h.assertFalse(biomes.getOrThrow(ResourceKey.create(Registries.BIOME, RTTC.id("moon"))).getGenerationSettings().getCarvers(GenerationStep.Carving.AIR).iterator().hasNext(), "none in the highlands");
        h.succeed();
    }
}
