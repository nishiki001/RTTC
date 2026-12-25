package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.bronze.CrucibleBlockEntity;
import io.github.nishiki001.rttc.content.electric.MotorBlockEntity;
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
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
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
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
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

    /** With the shaft at its back; its output goes east. */
    private static TripHammerBlockEntity hammer(GameTestHelper h, int ingots) {
        build(h, HAMMER, Direction.EAST, ModBlocks.TRIP_HAMMER.get());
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
        h.setBlock(HAMMER.east(), Blocks.CHEST);
        h.runAfterDelay(80, () -> {
            turning(h, true);
            h.assertTrue(h.<ChestBlockEntity>getBlockEntity(HAMMER.east()).countItem(ModItems.IRON_PLATE.get()) == 2,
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

    /** All of its power on one steel shaft, and no more steam than the work takes. */
    @GameTest(template = EMPTY)
    public static void beamEngineIsWorthEight(GameTestHelper h) {
        BlockPos at = new BlockPos(5, 2, 4), shaft = at.north(), hammer = shaft.north();
        build(h, at, Direction.NORTH, ModBlocks.BEAM_ENGINE.get());
        h.setBlock(shaft, ModBlocks.SHAFTS.get(KineticMaterial.STEEL).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z));
        h.setBlock(hammer, ModBlocks.TRIP_HAMMER.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.NORTH)); // without its frame it needs nothing
        BlockEntity engine = h.getBlockEntity(at);
        IFluidHandler hatch = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(at.south(2)), Direction.SOUTH);
        h.assertTrue(hatch.fill(new FluidStack(ModFluids.STEAM, 5000), IFluidHandler.FluidAction.EXECUTE) == 40 * 8 * BoilerBlockEntity.MB, "should hold 2 seconds of steam for eight");
        h.runAfterDelay(20, () -> {
            var network = KineticNetworks.at(h.getLevel(), h.absolutePos(shaft));
            h.assertBlockProperty(shaft, KineticPart.TURNING, true);
            h.assertTrue(network.supply() == 16000 && network.speed() == 4, "should make 16000 Nm, makes " + network.supply());
            h.assertTrue(hatch.getFluidInTank(0).getAmount() == 1600, "should use no steam for nothing");
            build(h, hammer, Direction.NORTH, ModBlocks.TRIP_HAMMER.get());
            h.setBlock(shaft.above(), Blocks.AIR); // only room for the beam engine there
            h.runAfterDelay(40, () -> {
                int used = 1600 - hatch.getFluidInTank(0).getAmount();
                h.assertTrue(used > 0 && used <= 42 * BoilerBlockEntity.MB, "a single hammer should take the steam of one engine, took " + used);
                h.setBlock(at.above(3), Blocks.STONE);
                h.runAfterDelay(25, () -> {
                    h.assertBlockProperty(shaft, KineticPart.TURNING, false);
                    h.assertTrue(engine != null && network.supply() == 0, "should stop when something is in the way of the beam");
                    h.succeed();
                });
            });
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
        build(h, CONTROLLER, Direction.NORTH, controller);
    }

    private static void build(GameTestHelper h, BlockPos at, Direction facing, Block controller) {
        ((MultiblockController) controller).multiblock().forEach(at, facing, (pos, part) -> {
            if (part.block() != null) {
                h.setBlock(pos, part.block().get());
            }
        });
        h.setBlock(at, controller.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing));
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
        BlockPos top = CONTROLLER.south().above(3), wall = CONTROLLER.above();
        h.assertTrue(SteamSource.at(h.getLevel(), h.absolutePos(CONTROLLER)) == null, "gives steam only at the top");
        IFluidHandler back = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(HATCH), Direction.SOUTH);
        IFluidHandler above = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(top), Direction.UP);
        h.assertTrue(above.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE) == 0, "water goes in at the back");
        h.assertTrue(back.fill(new FluidStack(Fluids.WATER, 20000), IFluidHandler.FluidAction.EXECUTE) == 16000, "should hold 16 buckets");
        boiler.fuel.insertItem(0, new ItemStack(Items.COAL, 2), false);
        set(h, boiler, "heat", BoilerTier.BRONZE.warmUp);
        h.runAfterDelay(100, () -> {
            int steam = get(h, boiler, "steam"), used = 1600 - get(h, boiler, "burning");
            h.assertTrue(steam >= 98 * 8 && steam <= 102 * 8, "should make 8 a tick, got " + steam);
            h.assertTrue(used * 8 == steam * 3, "should burn 3 for every 8, used " + used + " for " + steam);
            h.setBlock(wall, Blocks.AIR);
        });
        h.runAfterDelay(125, () -> { // it looks once a second
            h.setBlock(top.above(), ModBlocks.TANKS.get(TankMaterial.GLASS).get());
            set(h, boiler, "steam", BoilerBlockEntity.READY * BoilerTier.BRONZE.size);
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

    /** Gas through a hatch in the firebox: three times as much as a small one would burn, and before the coal. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void largeBoilerBurnsGas(GameTestHelper h) {
        build(h, ModBlocks.LARGE_BOILER.get());
        BlockPos hatch = CONTROLLER.south().west();
        h.setBlock(hatch, ModBlocks.FLUID_HATCH.get());
        LargeBoilerBlockEntity boiler = h.getBlockEntity(CONTROLLER);
        boiler.tank.fill(new FluidStack(Fluids.WATER, 4000), IFluidHandler.FluidAction.EXECUTE);
        boiler.fuel.insertItem(0, new ItemStack(Items.COAL), false);
        IFluidHandler side = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(hatch), Direction.WEST);
        h.assertTrue(side.fill(new FluidStack(Fluids.WATER, 100), IFluidHandler.FluidAction.EXECUTE) == 0, "no water there");
        h.assertTrue(side.fill(new FluidStack(ModFluids.PETROLEUM_GAS, 180), IFluidHandler.FluidAction.EXECUTE) == 180, "but gas");
        h.runAfterDelay(50, () -> h.assertTrue(h.getBlockState(CONTROLLER).getValue(BoilerBlock.LIT) && boiler.gas.isEmpty() && boiler.fuel.count() == 1, "180 mB should last for three seconds, " + boiler.gas.getFluidAmount() + " left"));
        h.runAfterDelay(70, () -> {
            h.assertTrue(h.getBlockState(CONTROLLER).getValue(BoilerBlock.LIT) && boiler.fuel.count() == 0, "then it should take the coal");
            h.succeed();
        });
    }

    /** Cold, it makes little steam; hot, twice as much as one of bronze. Without a fire it cools down again, but slowly. */
    @GameTest(template = EMPTY, timeoutTicks = 320)
    public static void largeBoilersHeatUp(GameTestHelper h) {
        build(h, ModBlocks.STEEL_BOILER.get());
        LargeBoilerBlockEntity boiler = h.getBlockEntity(CONTROLLER);
        boiler.tank.fill(new FluidStack(Fluids.WATER, 100_000), IFluidHandler.FluidAction.EXECUTE);
        h.assertTrue(boiler.tank.getFluidAmount() == 32000, "should hold 32 buckets");
        boiler.fuel.insertItem(0, new ItemStack(Items.COAL, 5), false);
        h.runAfterDelay(100, () -> {
            int heat = get(h, boiler, "heat"), steam = get(h, boiler, "steam");
            h.assertTrue(heat >= 98 && heat <= 102 && steam < 100, "should still be cold, got " + heat + " and " + steam);
            h.assertTrue(boiler.describe().getContents() instanceof TranslatableContents text && text.getKey().equals("message.rttc.boiler.warming"), "and say so: " + boiler.describe());
            set(h, boiler, "heat", BoilerTier.STEEL.warmUp);
            set(h, boiler, "steam", 0);
        });
        h.runAfterDelay(150, () -> {
            int steam = get(h, boiler, "steam");
            h.assertTrue(steam >= 48 * 16 && steam <= 52 * 16, "should make 16 a tick, got " + steam);
            boiler.tank.drain(100_000, IFluidHandler.FluidAction.EXECUTE);
        });
        h.runAfterDelay(250, () -> {
            int lost = BoilerTier.STEEL.warmUp - get(h, boiler, "heat");
            h.assertTrue(lost >= 23 && lost <= 27, "should cool down slowly, lost " + lost);
            set(h, boiler, "heat", BoilerTier.STEEL.warmUp);
            set(h, boiler, "steam", BoilerBlockEntity.FULL * BoilerTier.STEEL.size);
        });
        h.runAfterDelay(300, () -> {
            h.assertTrue(get(h, boiler, "heat") == BoilerTier.STEEL.warmUp, "a full one should stay hot");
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

    /** Oil in two layers under two blocks of air: the hose goes down, every block is taken once, and then there is nothing left. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void pumpEmptiesOil(GameTestHelper h) {
        BlockPos pump = new BlockPos(3, 6, 3), tank = pump.above(), motor = pump.south();
        for (BlockPos pos : BlockPos.betweenClosed(1, 1, 1, 5, 3, 5)) {
            boolean inside = pos.getY() > 1 && pos.getX() > 1 && pos.getX() < 5 && pos.getZ() > 1 && pos.getZ() < 5;
            h.setBlock(pos, inside ? ModFluids.OIL.block.get() : Blocks.STONE);
        }
        h.setBlock(pump, ModBlocks.PUMP.get());
        h.setBlock(motor, ModBlocks.MOTOR.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.NORTH));
        h.setBlock(tank, ModBlocks.TANKS.get(TankMaterial.IRON).get());
        MotorBlockEntity power = h.getBlockEntity(motor);
        h.onEachTick(() -> power.energy.set(power.energy.capacity()));
        TankBlockEntity filled = h.getBlockEntity(tank);
        PumpBlockEntity pumping = h.getBlockEntity(pump);
        h.runAfterDelay(25, () -> h.assertTrue(pumping.hose() == 2 && filled.tank.getFluid().is(ModFluids.OIL.source), "should hang 2 blocks deep and pump, hangs " + pumping.hose()));
        h.runAfterDelay(300, () -> {
            h.assertTrue(filled.tank.getFluidAmount() == 18_000, "should get all 18 buckets, got " + filled.tank.getFluidAmount());
            h.assertTrue(status(h, pump).equals("message.rttc.pump.no_water") && pumping.hose() == 0 && pumping.demand() == 0, "should be done, says " + status(h, pump));
            h.succeed();
        });
    }

    /** A pool that is deeper away from the hose, with kelp, a slab and a lily pad in it. All of it goes, and stays away. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void pumpDrainsAPool(GameTestHelper h) {
        BlockPos pump = new BlockPos(2, 5, 3), motor = pump.south(), slab = new BlockPos(3, 3, 3);
        for (BlockPos pos : BlockPos.betweenClosed(1, 1, 1, 6, 3, 5)) {
            boolean inside = pos.getY() > (pos.getX() < 4 ? 2 : 1) && pos.getX() > 1 && pos.getX() < 6 && pos.getZ() > 1 && pos.getZ() < 5;
            h.setBlock(pos, inside ? Blocks.WATER : Blocks.STONE);
        }
        h.setBlock(slab, Blocks.STONE_SLAB.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true));
        h.setBlock(new BlockPos(5, 2, 3), Blocks.KELP);
        h.setBlock(new BlockPos(4, 4, 2), Blocks.LILY_PAD);
        h.setBlock(pump, ModBlocks.PUMP.get());
        h.setBlock(motor, ModBlocks.MOTOR.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.NORTH));
        MotorBlockEntity power = h.getBlockEntity(motor);
        h.onEachTick(() -> power.energy.set(power.energy.capacity()));
        PumpBlockEntity pumping = h.getBlockEntity(pump);
        h.runAfterDelay(30, () -> {
            h.assertBlockPresent(Blocks.WATER, new BlockPos(2, 3, 3));
            pumping.change();
        });
        h.runAfterDelay(300, () -> {
            for (BlockPos pos : BlockPos.betweenClosed(2, 2, 2, 5, 4, 4)) {
                h.assertTrue(h.getBlockState(pos).getFluidState().isEmpty() && !h.getBlockState(pos).is(Blocks.LILY_PAD), "should be dry at " + pos);
            }
            h.assertBlockPresent(Blocks.STONE_SLAB, slab);
            h.assertTrue(status(h, pump).equals("message.rttc.pump.dry") && pumping.demand() == 0, "should be done, says " + status(h, pump));
            h.succeed();
        });
    }

    /** It leaves alone what goes on too far, notices a leak, and asks before it takes something. */
    @GameTest(template = EMPTY)
    public static void drainageStopsAtTheSea(GameTestHelper h) {
        BlockPos.betweenClosed(0, 1, 2, 7, 3, 4).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        BlockPos.betweenClosed(1, 2, 3, 6, 2, 3).forEach(pos -> h.setBlock(pos, Blocks.WATER));
        BlockPos start = h.absolutePos(new BlockPos(1, 2, 3)), wall = new BlockPos(4, 2, 3);
        h.assertTrue(new Drainage(4, 100).look(h.getLevel(), start) == Drainage.Found.OPEN, "goes on for 5 blocks");
        h.assertTrue(new Drainage(5, 5).look(h.getLevel(), start) == Drainage.Found.OPEN, "6 blocks of water");
        h.setBlock(wall, Blocks.STONE);
        Drainage drainage = new Drainage(4, 100);
        h.assertTrue(drainage.look(h.getLevel(), start) == Drainage.Found.WATER && drainage.left() == 3, "closed off now, found " + drainage.left());
        Consumer<BlockEvent.BreakEvent> guard = event -> event.setCanceled(true);
        NeoForge.EVENT_BUS.addListener(guard);
        int refused = drainage.take(h.getLevel(), 10);
        NeoForge.EVENT_BUS.unregister(guard);
        h.assertTrue(refused == -1 && drainage.look(h.getLevel(), start) == Drainage.Found.WATER, "nobody lets it");
        h.assertTrue(drainage.take(h.getLevel(), 2) == 2 && drainage.take(h.getLevel(), 10) == 1, "three blocks");
        h.assertTrue(h.getLevel().getBlockState(h.absolutePos(wall.east())).is(Blocks.WATER), "not behind the wall");
        h.setBlock(wall, Blocks.WATER);
        h.setBlock(wall.west(), Blocks.WATER);
        h.assertTrue(new Drainage(1, 100).look(h.getLevel(), null) == Drainage.Found.NOTHING, "nothing known");
        h.assertTrue(drainage.look(h.getLevel(), null) == Drainage.Found.WATER && drainage.left() >= 4, "it has come back");
        h.succeed();
    }

    /** Where nobody may break blocks it stops, asks once in a while, and goes on when it may. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void pumpRespectsProtection(GameTestHelper h) {
        BlockPos pump = new BlockPos(3, 3, 3), oil = pump.below(), motor = pump.south();
        BlockPos.betweenClosed(oil.offset(-1, -1, -1), oil.offset(1, 0, 1)).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        h.setBlock(oil, ModFluids.OIL.block.get());
        h.setBlock(pump, ModBlocks.PUMP.get());
        h.setBlock(motor, ModBlocks.MOTOR.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.NORTH));
        h.setBlock(pump.above(), ModBlocks.TANKS.get(TankMaterial.IRON).get());
        MotorBlockEntity power = h.getBlockEntity(motor);
        h.onEachTick(() -> power.energy.set(power.energy.capacity()));
        BlockPos forbidden = h.absolutePos(oil);
        int[] asked = {0};
        Consumer<BlockEvent.BreakEvent> guard = event -> {
            if (event.getPos().equals(forbidden)) {
                asked[0]++;
                event.setCanceled(true);
            }
        };
        NeoForge.EVENT_BUS.addListener(guard);
        h.runAfterDelay(100, () -> {
            NeoForge.EVENT_BUS.unregister(guard);
            h.assertTrue(asked[0] == 1, "should ask once in 10 seconds, asked " + asked[0]);
            h.assertBlockPresent(ModFluids.OIL.block.get(), oil);
            h.assertTrue(status(h, pump).equals("message.rttc.pump.forbidden") && h.<PumpBlockEntity>getBlockEntity(pump).demand() == 0, "should say so, says " + status(h, pump));
        });
        h.runAfterDelay(300, () -> {
            h.assertTrue(h.<TankBlockEntity>getBlockEntity(pump.above()).tank.getFluidAmount() == 1000, "should have tried again");
            h.succeed();
        });
    }

    /** A derrick over a hole of dirt and stone, with bedrock 3 below; ores go north. */
    private static final BlockPos DRILL = HAMMER.above(2), HOLE = DRILL.south(2);

    private static DrillBlockEntity drill(GameTestHelper h) {
        BlockPos lift = new BlockPos(0, 2, 0);
        h.setBlock(BOILER.offset(lift), ModBlocks.BOILER.get());
        set(h, h.getBlockEntity(BOILER.offset(lift)), "steam", BoilerBlockEntity.FULL);
        h.setBlock(ENGINE.offset(lift), ModBlocks.STEAM_ENGINE.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.EAST));
        h.setBlock(SHAFT.offset(lift), ModBlocks.SHAFTS.get(KineticMaterial.BRONZE).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        h.setBlock(HOLE.below(), Blocks.DIRT);
        h.setBlock(HOLE.below(2), Blocks.STONE);
        h.setBlock(HOLE.below(3), Blocks.BEDROCK);
        build(h, DRILL, Direction.NORTH, ModBlocks.DRILL.get());
        return h.getBlockEntity(DRILL);
    }

    /** Alone in its batch, or it would take the ores of other tests. */
    @GameTest(template = EMPTY, batch = "drill", timeoutTicks = 500)
    public static void drillFindsOres(GameTestHelper h) {
        DrillBlockEntity drill = drill(h);
        BlockPos kept = HOLE.offset(2, -1, 1), stone = HOLE.offset(1, -2, 0);
        h.setBlock(HOLE.offset(-3, -1, 0), Blocks.DIAMOND_ORE);
        h.setBlock(HOLE.offset(3, -2, 2), Blocks.IRON_ORE);
        h.setBlock(kept, Blocks.BARREL);
        h.setBlock(stone, Blocks.STONE);
        h.setBlock(DRILL.north(), Blocks.CHEST);
        h.runAfterDelay(400, () -> {
            ChestBlockEntity chest = h.getBlockEntity(DRILL.north());
            h.assertTrue(chest.countItem(Items.DIAMOND) == 1 && chest.countItem(Items.RAW_IRON) == 1, "should have taken both ores");
            h.assertTrue(chest.countItem(Items.DIRT) == 1 && chest.countItem(Items.COBBLESTONE) == 1, "should have dug the hole and nothing else");
            h.assertBlockPresent(Blocks.BARREL, kept);
            h.assertBlockPresent(Blocks.STONE, stone);
            h.assertBlockPresent(Blocks.BEDROCK, HOLE.below(3));
            h.assertTrue(status(h, DRILL).equals("message.rttc.drill.done") && drill.demand() == 0 && drill.depth() == 2, "should be finished, got " + status(h, DRILL));
            h.succeed();
        });
    }

    /** Stone keeps it from putting out what it dug: it waits, remembers everything when saved, and drops it when broken. Without its derrick it stands still. */
    @GameTest(template = EMPTY, batch = "drillBlocked", timeoutTicks = 300)
    public static void drillWaitsWhenItIsBlocked(GameTestHelper h) {
        DrillBlockEntity drill = drill(h);
        BlockPos top = HOLE.above(3);
        h.setBlock(HOLE.offset(1, -1, 1), Blocks.COAL_ORE);
        h.setBlock(DRILL.north(), Blocks.STONE);
        h.setBlock(top, Blocks.AIR);
        h.runAfterDelay(110, () -> {
            h.assertTrue(drill.depth() == 0 && drill.demand() == 0, "should not work without the top of its derrick");
            h.setBlock(top, Blocks.IRON_BLOCK);
        });
        h.runAfterDelay(230, () -> {
            h.assertTrue(status(h, DRILL).equals("message.rttc.kinetic.blocked") && drill.demand() == 0, "should be blocked, got " + status(h, DRILL));
            h.assertTrue(drill.depth() == 1, "should stop after one block");
            CompoundTag saved = drill.saveWithoutMetadata(h.getLevel().registryAccess());
            h.assertTrue(saved.getLongArray("ores").length == 1, "should have seen the ore");
            DrillBlockEntity loaded = new DrillBlockEntity(drill.getBlockPos(), drill.getBlockState());
            loaded.loadWithComponents(saved, h.getLevel().registryAccess());
            h.assertTrue(loaded.saveWithoutMetadata(h.getLevel().registryAccess()).equals(saved), "should remember what it dug");
            h.destroyBlock(DRILL);
            h.assertItemEntityPresent(Items.DIRT, DRILL, 2);
            h.succeed();
        });
    }

    /** Without its frame it asks for nothing, and tells the player what is missing. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void hammerNeedsItsFrame(GameTestHelper h) {
        boiler(h, BoilerBlockEntity.FULL, 0, 2);
        engine(h);
        TripHammerBlockEntity hammer = hammer(h, 3);
        h.setBlock(HAMMER.above(2), Blocks.AIR);
        h.runAfterDelay(60, () -> {
            h.assertTrue(hammer.demand() == 0 && hammer.getItem(ProcessorBlockEntity.INPUT).getCount() == 3, "should do nothing");
            h.destroyBlock(BOILER);
            h.assertItemEntityPresent(Items.COAL, BOILER, 2);
            h.setBlock(HAMMER.above(2), Blocks.IRON_BLOCK);
        });
        h.runAfterDelay(90, () -> {
            h.assertTrue(hammer.demand() == TripHammerBlockEntity.POWER, "should be ready now");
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
        build(h, at, Direction.EAST, ModBlocks.TRIP_HAMMER.get());
        TripHammerBlockEntity hammer = h.getBlockEntity(at);
        hammer.insert(new ItemStack(Items.IRON_INGOT, 3));
        h.runAfterDelay(90, () -> {
            h.assertBlockProperty(wheel.east(), KineticPart.TURNING, true);
            h.assertTrue(hammer.demand() == 0 && get(h, hammer, "progress") == 0, "should do nothing");
            h.assertTrue(status(h, at).equals("message.rttc.kinetic.too_slow"), "should say why, got " + status(h, at));
            h.succeed();
        });
    }

    /** 2 raw ores make 3 crushed ones, a single one waits, and the bloomery takes them. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void stampMillCrushesOre(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 2), shaft = at.south(), engine = shaft.south();
        build(h, at, Direction.NORTH, ModBlocks.STAMP_MILL.get());
        h.setBlock(shaft, ModBlocks.SHAFTS.get(KineticMaterial.IRON).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z));
        h.setBlock(engine, ModBlocks.STEAM_ENGINE.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.NORTH));
        h.setBlock(engine.south(), ModBlocks.BOILER.get());
        set(h, h.getBlockEntity(engine.south()), "steam", BoilerBlockEntity.FULL);
        StampMillBlockEntity mill = h.getBlockEntity(at);
        mill.insert(new ItemStack(Items.RAW_IRON, 5));
        h.setBlock(at.north(), Blocks.CHEST);
        ChestBlockEntity chest = h.getBlockEntity(at.north());
        h.runAfterDelay(170, () -> {
            h.assertTrue(chest.countItem(ModItems.CRUSHED_IRON.get()) == 6, "4 raw iron should make 6 crushed, made " + chest.countItem(ModItems.CRUSHED_IRON.get()));
            h.assertTrue(mill.getItem(0).getCount() == 1, "one should be left");
            h.assertTrue(new ItemStack(ModItems.CRUSHED_IRON.get()).is(ModTags.BLOOMERY_ORES), "the bloomery should smelt it");
            h.setBlock(at.above(), Blocks.STONE);
            h.runAfterDelay(25, () -> {
                h.assertTrue(mill.demand() == 0, "should stop with a stamp stuck");
                h.succeed();
            });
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

    private static SteamCannonBlockEntity cannon(GameTestHelper h, BlockPos pos, int aim, ItemStack load) {
        h.setBlock(pos, ModBlocks.STEAM_CANNON.get().defaultBlockState().setValue(SteamCannonBlock.FACING, Direction.SOUTH).setValue(SteamCannonBlock.AIM, aim));
        SteamCannonBlockEntity cannon = h.getBlockEntity(pos);
        cannon.items.setStackInSlot(0, load);
        return cannon;
    }

    private static void steam(SteamCannonBlockEntity cannon) {
        cannon.inlet.fill(new FluidStack(ModFluids.STEAM.get(), SteamCannonBlockEntity.CAPACITY), IFluidHandler.FluidAction.EXECUTE);
    }

    @GameTest(template = EMPTY, batch = "steam_cannon")
    public static void cannonShootsItems(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 1, 1);
        SteamCannonBlockEntity cannon = cannon(h, pos, 2, new ItemStack(Items.COAL, 40));
        h.setBlock(pos.west(), Blocks.REDSTONE_BLOCK);
        h.assertTrue(cannon.items.getStackInSlot(0).getCount() == 40, "not without steam");
        steam(cannon);
        h.setBlock(pos.west(), Blocks.AIR);
        h.setBlock(pos.west(), Blocks.REDSTONE_BLOCK);
        ItemEntity shot = h.getLevel().getEntitiesOfClass(ItemEntity.class, h.getBounds(), e -> e.getItem().is(Items.COAL)).getFirst();
        h.assertTrue(shot.getItem().getCount() == 40 && shot.getDeltaMovement().z > 1 && shot.getDeltaMovement().y > 1 && cannon.items.getStackInSlot(0).isEmpty(), "the whole stack flies: " + shot.getDeltaMovement());
        shot.discard();
        cannon.items.setStackInSlot(0, new ItemStack(ModBlocks.INDUSTRIAL_TNT.get(), 3));
        h.assertTrue(cannon.fire(h.getLevel(), null) == null, "should fire");
        var lit = h.getLevel().getEntitiesOfClass(PrimedTnt.class, h.getBounds());
        lit.forEach(Entity::discard);
        h.assertTrue(lit.size() == 1 && lit.getFirst().getDeltaMovement().z > 1 && cannon.items.getStackInSlot(0).getCount() == 2, "one, and lit");
        h.assertTrue(cannon.fire(h.getLevel(), null) != null, "steam for only two shots");
        steam(cannon);
        h.setBlock(pos.offset(0, 1, 1), Blocks.STONE);
        h.assertTrue(cannon.fire(h.getLevel(), null) != null && cannon.items.getStackInSlot(0).getCount() == 2, "not into a wall");
        h.succeed();
    }

    /** Whoever stands on it goes first, and the cargo stays. */
    @GameTest(template = EMPTY, batch = "steam_cannon")
    public static void cannonShootsRiders(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 1, 1);
        SteamCannonBlockEntity cannon = cannon(h, pos, 3, new ItemStack(Items.COAL));
        steam(cannon);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atBottomCenterOf(h.absolutePos(pos.above())));
        h.getLevel().addFreshEntity(player);
        Component problem = cannon.fire(h.getLevel(), null);
        Vec3 motion = player.getDeltaMovement();
        player.discard();
        h.assertTrue(problem == null && motion.y > 2 && motion.z > 1 && player.isIgnoringFallDamageFromCurrentImpulse(), "should fly: " + motion);
        h.assertTrue(cannon.items.getStackInSlot(0).getCount() == 1, "the coal stays");
        h.succeed();
    }

    private static void stack(GameTestHelper h, BlockPos foot, int height) {
        for (int i = 0; i < height; i++) {
            h.setBlock(foot.above(i), ModBlocks.SMOKESTACK.get().defaultBlockState().setValue(SmokestackBlock.FOOT, i == 0).setValue(SmokestackBlock.TOP, i == height - 1));
        }
    }

    private static boolean smokes(GameTestHelper h, BlockPos foot) {
        ((SmokestackBlockEntity) h.getBlockEntity(foot)).look(h.getLevel(), h.absolutePos(foot), h.getBlockState(foot));
        return h.getBlockState(foot).getValue(SmokestackBlock.SMOKING);
    }

    /** On a fire, beside one, and at the wall of a big machine that has one; not with a lid on top. */
    @GameTest(template = EMPTY)
    public static void smokestackFindsItsFire(GameTestHelper h) {
        BlockPos furnace = new BlockPos(1, 2, 1), foot = furnace.above();
        h.setBlock(furnace, Blocks.FURNACE);
        stack(h, foot, 3);
        h.assertFalse(smokes(h, foot), "a cold furnace");
        h.setBlock(furnace, Blocks.FURNACE.defaultBlockState().setValue(BlockStateProperties.LIT, true));
        h.assertTrue(smokes(h, foot), "a hot one");
        h.setBlock(foot.above(3), Blocks.STONE);
        h.assertFalse(smokes(h, foot), "nothing gets out");
        h.setBlock(foot.above(3), Blocks.AIR);
        h.assertTrue(smokes(h, foot), "open again");
        stack(h, furnace.east(2), 1);
        h.assertFalse(smokes(h, furnace.east(2)), "too far away");
        BlockPos oven = new BlockPos(5, 2, 3);
        build(h, oven, Direction.NORTH, ModBlocks.COKE_OVEN.get());
        h.setBlock(oven, h.getBlockState(oven).setValue(BlockStateProperties.LIT, true));
        BlockPos beside = oven.offset(0, 0, 3); // behind its back wall
        stack(h, beside, 1);
        h.assertTrue(smokes(h, beside), "the wall of a coke oven");
        h.succeed();
    }

    /** Ten blocks save a fifth of the coal, and one that is gone saves nothing. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void smokestackSavesCoal(GameTestHelper h) {
        BoilerBlockEntity with = boiler(h, 0, 1000, 1);
        BlockPos other = BOILER.south(4);
        h.setBlock(other, ModBlocks.BOILER.get());
        BoilerBlockEntity without = h.getBlockEntity(other);
        without.tank.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);
        without.fuel.insertItem(0, new ItemStack(Items.COAL), false);
        int[] at = new int[2];
        h.startSequence().thenIdle(2).thenExecute(() -> {
            with.draw(SmokestackBlockEntity.draught(15), 101); // this tick counts as well
            at[0] = get(h, with, "burning");
            at[1] = get(h, without, "burning");
        }).thenIdle(100).thenExecute(() -> {
            int saved = at[0] - get(h, with, "burning"), all = at[1] - get(h, without, "burning");
            h.assertTrue(all == 100 && saved == 80, "should burn 80 instead of 100, not " + saved + " and " + all);
        }).thenIdle(50).thenExecute(() -> h.assertTrue(at[0] - get(h, with, "burning") == 130, "without a chimney it burns as before")).thenSucceed();
    }
}
