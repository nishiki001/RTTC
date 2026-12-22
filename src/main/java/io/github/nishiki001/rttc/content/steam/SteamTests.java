package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.bronze.CrucibleBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.content.stoneage.BloomeryBlockEntity;
import io.github.nishiki001.rttc.hearth.HearthBlock;
import io.github.nishiki001.rttc.hearth.HearthBlockEntity;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.KineticStatus;
import io.github.nishiki001.rttc.kinetic.ProcessorBlockEntity;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class SteamTests {
    private static final String EMPTY = "empty";
    private static final BlockPos BOILER = new BlockPos(1, 2, 2), ENGINE = BOILER.east(), SHAFT = ENGINE.east(), HAMMER = SHAFT.east();

    private SteamTests() {}

    private static BoilerBlockEntity boiler(GameTestHelper h, int steam, int water, int coal) {
        h.setBlock(BOILER, ModBlocks.BOILER.get());
        BoilerBlockEntity boiler = h.getBlockEntity(BOILER);
        boiler.tank.fill(new FluidStack(Fluids.WATER, water), IFluidHandler.FluidAction.EXECUTE);
        boiler.fuel.insertItem(0, new ItemStack(Items.COAL, coal), false);
        set(h, boiler, "steam", steam);
        return boiler;
    }

    private static void set(GameTestHelper h, BlockEntity machine, String key, int value) {
        CompoundTag tag = machine.saveWithoutMetadata(h.getLevel().registryAccess());
        tag.putInt(key, value);
        machine.loadWithComponents(tag, h.getLevel().registryAccess());
    }

    private static int get(GameTestHelper h, BlockEntity machine, String key) {
        return machine.saveWithoutMetadata(h.getLevel().registryAccess()).getInt(key);
    }

    private static void engine(GameTestHelper h) {
        h.setBlock(ENGINE, ModBlocks.STEAM_ENGINE.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.EAST));
        h.setBlock(SHAFT, ModBlocks.SHAFTS.get(KineticMaterial.BRONZE).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
    }

    /** Its output goes south. */
    private static TripHammerBlockEntity hammer(GameTestHelper h, int ingots) {
        h.setBlock(HAMMER, ModBlocks.TRIP_HAMMER.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.SOUTH));
        TripHammerBlockEntity hammer = h.getBlockEntity(HAMMER);
        hammer.insert(new ItemStack(Items.IRON_INGOT, ingots));
        return hammer;
    }

    private static String status(GameTestHelper h, BlockPos pos) {
        return ((TranslatableContents) KineticStatus.describe(h.getLevel(), h.absolutePos(pos)).getContents()).getKey();
    }

    private static void turning(GameTestHelper h, boolean turning) {
        h.assertBlockProperty(SHAFT, KineticPart.TURNING, turning);
    }

    @GameTest(template = EMPTY)
    public static void boilerBurnsUntilFull(GameTestHelper h) {
        BoilerBlockEntity boiler = boiler(h, BoilerBlockEntity.FULL - 500, 1000, 2);
        h.runAfterDelay(20, () -> {
            h.assertBlockProperty(BOILER, BoilerBlock.LIT, true);
            h.assertTrue(boiler.fuel.getStackInSlot(0).getCount() == 1, "should burn one coal at a time");
            set(h, boiler, "steam", BoilerBlockEntity.FULL - 70);
        });
        h.runAfterDelay(65, () -> {
            h.assertBlockProperty(BOILER, BoilerBlock.LIT, false);
            int left = get(h, boiler, "burning"), water = boiler.tank.getFluidAmount();
            h.assertTrue(get(h, boiler, "steam") == BoilerBlockEntity.FULL && water < 1000, "should be full of steam, and have used water");
            h.runAfterDelay(30, () -> {
                h.assertTrue(get(h, boiler, "burning") == left && boiler.tank.getFluidAmount() == water, "a full boiler should cost nothing");
                h.succeed();
            });
        });
    }

    @GameTest(template = EMPTY)
    public static void boilerNeedsWaterAndCoal(GameTestHelper h) {
        BoilerBlockEntity boiler = boiler(h, 0, 0, 1);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        h.runAfterDelay(10, () -> {
            h.assertBlockProperty(BOILER, BoilerBlock.LIT, false);
            h.assertTrue(boiler.fuel.getStackInSlot(0).getCount() == 1, "should not burn coal without water");
            h.assertTrue(boiler.fuel.insertItem(0, new ItemStack(Items.OAK_PLANKS), true).getCount() == 1, "planks are no boiler fuel");
            h.assertTrue(boiler.fuel.extractItem(0, 1, true).isEmpty(), "hoppers must not take the coal out");
            ItemStack bucket = new ItemStack(Items.WATER_BUCKET);
            player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
            BlockPos pos = h.absolutePos(BOILER);
            h.getLevel().getBlockState(pos).useItemOn(bucket, h.getLevel(), player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
            h.assertTrue(player.getMainHandItem().is(Items.BUCKET) && boiler.tank.getFluidAmount() == 1000, "should take the water");
        });
        h.runAfterDelay(20, () -> {
            h.assertBlockProperty(BOILER, BoilerBlock.LIT, true);
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void steamHammersPlates(GameTestHelper h) {
        boiler(h, BoilerBlockEntity.FULL, 1000, 1);
        engine(h);
        TripHammerBlockEntity hammer = hammer(h, 5);
        h.setBlock(HAMMER.south(), Blocks.CHEST);
        h.runAfterDelay(120, () -> {
            turning(h, true);
            h.assertTrue(h.<ChestBlockEntity>getBlockEntity(HAMMER.south()).countItem(ModItems.IRON_PLATE.get()) == 2,
                    "3 ingots should make 2 plates");
            h.assertTrue(hammer.getItem(ProcessorBlockEntity.INPUT).getCount() == 2, "2 ingots are not enough for another");
            h.succeed();
        });
    }

    /** Starts at half pressure, runs down to nothing, and then waits for half pressure again. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void engineRunsOutOfSteam(GameTestHelper h) {
        BoilerBlockEntity boiler = boiler(h, BoilerBlockEntity.READY - 1, 0, 0);
        engine(h);
        hammer(h, 0);
        h.runAfterDelay(15, () -> {
            turning(h, false);
            h.assertTrue(status(h, ENGINE).equals("message.rttc.steam.no_steam"), "should say that there is no steam, got " + status(h, ENGINE));
            set(h, boiler, "steam", BoilerBlockEntity.READY);
        });
        h.runAfterDelay(30, () -> {
            turning(h, true);
            h.assertTrue(get(h, boiler, "steam") < BoilerBlockEntity.READY, "should use steam");
            set(h, boiler, "steam", 5);
        });
        h.runAfterDelay(50, () -> {
            turning(h, false);
            h.assertTrue(get(h, boiler, "steam") == 0, "should use all of it");
            h.setBlock(BOILER, Blocks.STONE);
        });
        h.runAfterDelay(60, () -> {
            h.assertTrue(status(h, ENGINE).equals("message.rttc.steam.no_boiler"), "should miss the boiler, got " + status(h, ENGINE));
            h.succeed();
        });
    }

    @GameTest(template = EMPTY)
    public static void idleEngineUsesNoSteam(GameTestHelper h) {
        BoilerBlockEntity boiler = boiler(h, BoilerBlockEntity.FULL, 0, 0);
        engine(h);
        h.runAfterDelay(40, () -> {
            turning(h, true);
            h.assertTrue(get(h, boiler, "steam") == BoilerBlockEntity.FULL, "nothing needs its power");
            var network = KineticNetworks.at(h.getLevel(), h.absolutePos(SHAFT));
            h.assertTrue(network.supply() == SteamEngineBlockEntity.POWER && network.speed() == SteamEngineBlockEntity.SPEED, "wrong power or speed");
            h.succeed();
        });
    }

    private static final BlockPos CONTROLLER = new BlockPos(4, 2, 1), HATCH = CONTROLLER.south(2);

    private static void build(GameTestHelper h, Block controller) {
        ((MultiblockController) controller).multiblock().forEach(CONTROLLER, Direction.NORTH, (pos, part) -> {
            if (part.block() != null) {
                h.setBlock(pos, part.block().get());
            }
        });
        h.setBlock(CONTROLLER, controller);
    }

    private static <T extends HearthBlockEntity> T hearth(GameTestHelper h, HearthBlock controller, ItemStack... slots) {
        build(h, controller);
        T hearth = h.getBlockEntity(CONTROLLER);
        for (int i = 0; i < slots.length; i++) {
            hearth.setItem(i, slots[i]);
        }
        return hearth;
    }

    private static int pushSteam(GameTestHelper h, int amount) {
        return h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(HATCH), Direction.SOUTH)
                .fill(new FluidStack(ModFluids.STEAM, amount), IFluidHandler.FluidAction.EXECUTE);
    }

    /** From a boiler through a pipe and the hatch: 15 s an ingot, and two from one charcoal. */
    @GameTest(template = EMPTY, timeoutTicks = 800)
    public static void steamBloomeryIsFasterAndSavesCharcoal(GameTestHelper h) {
        SteamBloomeryBlockEntity bloomery = hearth(h, ModBlocks.STEAM_BLOOMERY.get(), new ItemStack(Items.RAW_IRON, 3), new ItemStack(Items.CHARCOAL));
        BlockPos boiler = HATCH.offset(-2, 0, 1);
        h.setBlock(boiler, ModBlocks.BOILER.get());
        set(h, h.getBlockEntity(boiler), "steam", BoilerBlockEntity.FULL);
        BlockPos[] pipes = {boiler.above(), boiler.above().east(), boiler.above().east(2), boiler.east(2)};
        for (int pass = 0; pass < 2; pass++) { // the second time they connect to each other
            for (BlockPos pipe : pipes) {
                BlockPos at = h.absolutePos(pipe);
                h.getLevel().setBlockAndUpdate(at, Block.updateFromNeighbourShapes(ModBlocks.FLUID_PIPE.get().defaultBlockState(), h.getLevel(), at));
            }
        }
        h.runAfterDelay(20, () -> bloomery.setLit(true));
        h.runAfterDelay(30 + SteamBloomeryBlockEntity.TICKS_WITH_STEAM, () ->
                h.assertTrue(bloomery.getItem(BloomeryBlockEntity.OUTPUT).getCount() == 1, "should have made one ingot"));
        h.runAfterDelay(40 + 2 * SteamBloomeryBlockEntity.TICKS_WITH_STEAM, () -> {
            h.assertTrue(bloomery.getItem(BloomeryBlockEntity.OUTPUT).getCount() == 2, "should have made two, got " + bloomery.getItem(BloomeryBlockEntity.OUTPUT));
            h.assertFalse(bloomery.isLit(), "the charcoal should be used up");
            h.succeed();
        });
    }

    /** Without steam it is a plain bloomery. The hatch takes only steam, and nothing once the controller is gone. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void steamBloomeryWorksWithoutSteam(GameTestHelper h) {
        SteamBloomeryBlockEntity bloomery = hearth(h, ModBlocks.STEAM_BLOOMERY.get(), new ItemStack(Items.RAW_IRON), new ItemStack(Items.CHARCOAL));
        h.assertTrue(bloomery.isFormed(), "should be complete");
        h.runAfterDelay(5, () -> bloomery.setLit(true));
        h.runAfterDelay(105, () -> {
            int progress = get(h, bloomery, "progress");
            h.assertTrue(progress >= 99 && progress <= 101, "should be as slow as a plain one, got " + progress);
            IFluidHandler hatch = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(HATCH), Direction.SOUTH);
            h.assertTrue(hatch.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE) == 0, "should take no water");
            h.assertTrue(pushSteam(h, 1000) == 200, "should take some steam");
            h.assertTrue(hatch.drain(1000, IFluidHandler.FluidAction.EXECUTE).isEmpty(), "should not give it back");
            h.destroyBlock(CONTROLLER);
            h.assertTrue(pushSteam(h, 1000) == 0, "nobody is there to take it");
            h.succeed();
        });
    }

    /** A boiler against the hatch needs no pipe. Hot without bellows, and one more bronze. */
    @GameTest(template = EMPTY, timeoutTicks = 700)
    public static void steamCrucibleLosesNothing(GameTestHelper h) {
        SteamCrucibleBlockEntity crucible = hearth(h, ModBlocks.STEAM_CRUCIBLE.get(), new ItemStack(Items.COPPER_INGOT, 3),
                new ItemStack(ModItems.TIN_INGOT.get()), new ItemStack(Items.CHARCOAL, 2));
        set(h, crucible, "heat", CrucibleBlockEntity.MELTING - 100);
        h.runAfterDelay(5, () -> {
            h.assertTrue(crucible.canLight(), "should be ready, but: " + crucible.problem());
            crucible.setLit(true);
        });
        h.runAfterDelay(45, () -> {
            h.assertTrue(crucible.heat() < CrucibleBlockEntity.MELTING - 100 && get(h, crucible, "progress") == 0, "should cool down without steam");
            h.setBlock(HATCH.south(), ModBlocks.BOILER.get());
            set(h, h.getBlockEntity(HATCH.south()), "steam", BoilerBlockEntity.FULL);
        });
        h.runAfterDelay(140 + SteamCrucibleBlockEntity.TICKS_WITH_STEAM, () -> {
            h.assertTrue(crucible.getItem(CrucibleBlockEntity.OUTPUT).getCount() == 3, "should be one more, got " + crucible.getItem(CrucibleBlockEntity.OUTPUT));
            h.assertTrue(crucible.heat() > 1200, "should get hotter than with bellows, got " + crucible.heat());
            h.assertFalse(crucible.isLit(), "should go out");
            h.succeed();
        });
    }

    /** Water in at the back, steam out of the top, four times as much as a small one for three times the coal. Without a wall it stops. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void largeBoilerIsWorthFour(GameTestHelper h) {
        build(h, ModBlocks.LARGE_BOILER.get());
        LargeBoilerBlockEntity boiler = h.getBlockEntity(CONTROLLER);
        BlockPos top = CONTROLLER.south().above(2), wall = CONTROLLER.above();
        h.assertTrue(boiler.isFormed(), "should be complete");
        h.assertTrue(BoilerBlockEntity.at(h.getLevel(), h.absolutePos(CONTROLLER)) == null, "gives steam only at the top");
        IFluidHandler back = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(HATCH), Direction.SOUTH);
        IFluidHandler above = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(top), Direction.UP);
        h.assertTrue(above.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE) == 0, "water goes in at the back");
        h.assertTrue(back.fill(new FluidStack(Fluids.WATER, 20000), IFluidHandler.FluidAction.EXECUTE) == 16000, "should hold 16 buckets");
        boiler.fuel.insertItem(0, new ItemStack(Items.COAL, 2), false);
        h.runAfterDelay(100, () -> {
            int steam = get(h, boiler, "steam"), used = 1600 - get(h, boiler, "burning");
            h.assertTrue(steam >= 98 * 8 && steam <= 102 * 8, "should make 8 a tick, got " + steam);
            h.assertTrue(used * 8 == steam * 3, "should burn 3 for every 8, used " + used + " for " + steam);
            h.setBlock(wall, Blocks.AIR);
        });
        h.runAfterDelay(125, () -> { // it looks once a second
            h.setBlock(top.above(), ModBlocks.TANKS.get(TankMaterial.GLASS).get());
            set(h, boiler, "steam", BoilerBlockEntity.READY * LargeBoilerBlockEntity.SIZE);
        });
        h.runAfterDelay(150, () -> {
            h.assertTrue(tankAt(h, top.above()).isEmpty() && !h.getBlockState(CONTROLLER).getValue(BoilerBlock.LIT), "should stand still without a wall");
            h.setBlock(wall, ModBlocks.BRONZE_CASING.get());
        });
        h.runAfterDelay(195, () -> {
            h.assertTrue(tankAt(h, top.above()).getFluid().is(ModFluids.STEAM.get()), "should push steam into the tank");
            h.succeed();
        });
    }

    private static FluidTank tankAt(GameTestHelper h, BlockPos pos) {
        return h.<TankBlockEntity>getBlockEntity(pos).tank;
    }

    /** From one source block, which stays; it stops when the boiler is full. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void pumpFillsTheBoiler(GameTestHelper h) {
        BoilerBlockEntity steam = boiler(h, BoilerBlockEntity.FULL, 0, 0);
        engine(h);
        BlockPos pump = HAMMER, tank = pump.south();
        h.setBlock(pump, ModBlocks.PUMP.get());
        h.setBlock(tank, ModBlocks.BOILER.get());
        BoilerBlockEntity filled = h.getBlockEntity(tank);
        h.runAfterDelay(30, () -> {
            h.assertTrue(status(h, pump).equals("message.rttc.pump.no_water"), "should miss the water, got " + status(h, pump));
            for (Direction side : Direction.Plane.HORIZONTAL) {
                h.setBlock(pump.below().relative(side), Blocks.STONE);
            }
            h.setBlock(pump.below(), Blocks.WATER);
        });
        h.runAfterDelay(80, () -> {
            h.assertTrue(filled.tank.getFluidAmount() == 4000, "should be full, got " + filled.tank.getFluidAmount());
            h.assertTrue(h.<PumpBlockEntity>getBlockEntity(pump).demand() == 0, "should rest when there is no room");
            h.assertBlockPresent(Blocks.WATER, pump.below());
            h.succeed();
        });
    }

    /** Two layers with a chest and bedrock in them, and a chest for what it digs. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void drillDigs(GameTestHelper h) {
        BlockPos lift = new BlockPos(0, 3, 0), drill = HAMMER.offset(lift);
        h.setBlock(BOILER.offset(lift), ModBlocks.BOILER.get());
        set(h, h.getBlockEntity(BOILER.offset(lift)), "steam", BoilerBlockEntity.FULL);
        h.setBlock(ENGINE.offset(lift), ModBlocks.STEAM_ENGINE.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.EAST));
        h.setBlock(SHAFT.offset(lift), ModBlocks.SHAFTS.get(KineticMaterial.BRONZE).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        BlockPos.betweenClosed(drill.offset(-1, -3, -1), drill.offset(1, -1, 1)).forEach(p -> h.setBlock(p, Blocks.BEDROCK));
        BlockPos.betweenClosed(drill.offset(-1, -1, -1), drill.offset(1, -1, 1)).forEach(p -> h.setBlock(p, Blocks.DIRT));
        BlockPos kept = drill.offset(1, -1, 1);
        h.setBlock(kept, Blocks.BARREL);
        h.setBlock(drill.offset(0, -2, 0), Blocks.DIAMOND_ORE);
        h.setBlock(drill.offset(1, -2, 1), Blocks.OBSIDIAN);
        h.setBlock(drill, ModBlocks.DRILL.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.SOUTH));
        h.setBlock(drill.south(), Blocks.CHEST);
        h.runAfterDelay(300, () -> {
            ChestBlockEntity chest = h.getBlockEntity(drill.south());
            h.assertTrue(chest.countItem(Items.DIRT) == 8 && chest.countItem(Items.DIAMOND) == 1, "should have dug 8 dirt and a diamond, got "
                    + chest.countItem(Items.DIRT) + " and " + chest.countItem(Items.DIAMOND));
            h.assertBlockPresent(Blocks.BARREL, kept);
            h.assertBlockPresent(Blocks.OBSIDIAN, drill.offset(1, -2, 1));
            h.assertBlockPresent(Blocks.BEDROCK, drill.offset(1, -2, 0));
            h.assertBlockPresent(Blocks.AIR, drill.below());
            h.succeed();
        });
    }

    /** Stone keeps it from putting out what it dug: it waits, remembers everything when saved, and drops it when broken. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void drillWaitsWhenItIsBlocked(GameTestHelper h) {
        boiler(h, BoilerBlockEntity.FULL, 0, 2);
        engine(h);
        BlockPos.betweenClosed(HAMMER.offset(-1, -1, -1), HAMMER.offset(1, -1, 1)).forEach(p -> h.setBlock(p, Blocks.DIRT));
        h.setBlock(HAMMER, ModBlocks.DRILL.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.SOUTH));
        h.setBlock(HAMMER.south(), Blocks.STONE);
        DrillBlockEntity drill = h.getBlockEntity(HAMMER);
        h.runAfterDelay(80, () -> {
            h.assertTrue(status(h, HAMMER).equals("message.rttc.kinetic.blocked") && drill.demand() == 0, "should be blocked, got " + status(h, HAMMER));
            h.assertTrue(get(h, drill, "next") == 1, "should stop after one block");
            CompoundTag saved = drill.saveWithoutMetadata(h.getLevel().registryAccess());
            DrillBlockEntity loaded = new DrillBlockEntity(drill.getBlockPos(), drill.getBlockState());
            loaded.loadWithComponents(saved, h.getLevel().registryAccess());
            h.assertTrue(loaded.saveWithoutMetadata(h.getLevel().registryAccess()).equals(saved), "should remember what it dug");
            h.destroyBlock(HAMMER);
            h.assertItemEntityPresent(Items.DIRT, HAMMER, 2);
            h.destroyBlock(BOILER);
            h.assertItemEntityPresent(Items.COAL, BOILER, 2);
            h.succeed();
        });
    }

    /** With a water wheel the hammer does nothing, and asks for nothing. */
    @GameTest(template = EMPTY)
    public static void hammerNeedsSteam(GameTestHelper h) {
        BlockPos wheel = ENGINE.above(), spring = wheel.offset(0, 2, 1);
        h.setBlock(wheel, ModBlocks.WATER_WHEEL.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_AXIS, Direction.Axis.X));
        for (Direction side : Direction.Plane.HORIZONTAL) {
            h.setBlock(spring.relative(side), Blocks.STONE);
        }
        h.setBlock(spring, Blocks.WATER);
        Block shaft = ModBlocks.SHAFTS.get(KineticMaterial.WOOD).get();
        h.setBlock(wheel.east(), shaft.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        BlockPos at = wheel.east(2);
        h.setBlock(at, ModBlocks.TRIP_HAMMER.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.NORTH));
        TripHammerBlockEntity hammer = h.getBlockEntity(at);
        hammer.insert(new ItemStack(Items.IRON_INGOT, 3));
        h.runAfterDelay(90, () -> {
            h.assertBlockProperty(wheel.east(), KineticPart.TURNING, true);
            h.assertTrue(hammer.demand() == 0 && get(h, hammer, "progress") == 0, "should do nothing");
            h.assertTrue(status(h, at).equals("message.rttc.kinetic.too_slow"), "should say why, got " + status(h, at));
            h.succeed();
        });
    }

    /** Empty means empty for everyone, also for an engine that has nothing to do, until there is pressure again. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void emptyBoilerStopsEveryone(GameTestHelper h) {
        BoilerBlockEntity boiler = boiler(h, BoilerBlockEntity.READY, 0, 0);
        engine(h);
        SteamEngineBlockEntity engine = h.getBlockEntity(ENGINE);
        h.runAfterDelay(5, () -> {
            h.assertTrue(engine.supply() > 0 && get(h, boiler, "steam") == BoilerBlockEntity.READY, "should turn, and without a machine cost nothing");
            for (int i = 0; i < BoilerBlockEntity.READY; i++) {
                h.assertTrue(boiler.takeSteam(), "should last to the end");
            }
            h.assertFalse(boiler.takeSteam(), "should be empty");
            set(h, boiler, "steam", BoilerBlockEntity.READY - 1);
            h.assertFalse(boiler.takeSteam(), "should build up pressure first");
        });
        h.runAfterDelay(10, () -> {
            h.assertTrue(engine.supply() == 0, "the engine should stop too");
            set(h, boiler, "steam", BoilerBlockEntity.READY);
        });
        h.runAfterDelay(15, () -> {
            h.assertTrue(engine.supply() > 0, "should start again");
            h.succeed();
        });
    }

    /** Boiler, a pipe over it, and an engine that doesn't touch the boiler. */
    /** The boiler notices a pipe that comes later, and keeps half of its steam for machines. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void tanksOnlyGetSpareSteam(GameTestHelper h) {
        BoilerBlockEntity boiler = boiler(h, BoilerBlockEntity.FULL, 0, 0);
        BlockPos pipe = h.absolutePos(BOILER.above()), tank = BOILER.above().east();
        h.runAfterDelay(25, () -> {
            h.setBlock(tank, ModBlocks.TANKS.get(TankMaterial.GLASS).get());
            h.getLevel().setBlockAndUpdate(pipe, Block.updateFromNeighbourShapes(ModBlocks.FLUID_PIPE.get().defaultBlockState(), h.getLevel(), pipe));
        });
        h.runAfterDelay(110, () -> {
            int stored = h.<TankBlockEntity>getBlockEntity(tank).tank.getFluidAmount(), left = get(h, boiler, "steam");
            h.assertTrue(left == BoilerBlockEntity.READY && stored == BoilerBlockEntity.READY * BoilerBlockEntity.MB, "should store half, has " + stored + ", left " + left);
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void pipesBringSteam(GameTestHelper h) {
        BoilerBlockEntity boiler = boiler(h, BoilerBlockEntity.READY - 1, 0, 0);
        for (BlockPos pos : new BlockPos[] {BOILER.above(), BOILER.above().south(), BOILER.south()}) {
            h.setBlock(pos, ModBlocks.FLUID_PIPE.get());
        }
        BlockPos engineAt = BOILER.south().east();
        h.setBlock(engineAt, ModBlocks.STEAM_ENGINE.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.EAST));
        for (BlockPos pos : new BlockPos[] {BOILER.above(), BOILER.above().south(), BOILER.south()}) {
            BlockPos at = h.absolutePos(pos);
            h.getLevel().setBlockAndUpdate(at, Block.updateFromNeighbourShapes(h.getBlockState(pos), h.getLevel(), at));
        }
        SteamEngineBlockEntity engine = h.getBlockEntity(engineAt);
        h.runAfterDelay(30, () -> {
            h.assertTrue(engine.supply() == 0 && get(h, boiler, "steam") == BoilerBlockEntity.READY - 1, "should wait for pressure");
            set(h, boiler, "steam", BoilerBlockEntity.READY);
        });
        h.runAfterDelay(60, () -> {
            h.assertTrue(engine.supply() > 0, "should run now");
            h.assertTrue(get(h, boiler, "steam") == BoilerBlockEntity.READY - 40, "should only fill the engine's buffer while there is no work, left "
                    + get(h, boiler, "steam"));
            var water = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(BOILER), Direction.NORTH);
            boiler.tank.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);
            h.assertTrue(water.drain(1000, IFluidHandler.FluidAction.EXECUTE).isEmpty(), "pipes must not take the water out");
            h.succeed();
        });
    }
}
