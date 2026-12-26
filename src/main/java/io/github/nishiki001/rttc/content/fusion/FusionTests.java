package io.github.nishiki001.rttc.content.fusion;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.bank.BankTests;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.content.electric.ElectrolyzerBlockEntity;
import io.github.nishiki001.rttc.content.fabricator.MatterFabricatorBlockEntity;
import io.github.nishiki001.rttc.content.freezer.FreezerBlockEntity;
import io.github.nishiki001.rttc.content.laser.CoreLaserBlock;
import io.github.nishiki001.rttc.content.laser.CoreLaserBlockEntity;
import io.github.nishiki001.rttc.content.storm.LightningTowerBlockEntity;
import io.github.nishiki001.rttc.electric.Cooling;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyHatchBlockEntity;
import io.github.nishiki001.rttc.electric.SpeedCards;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** High above the other tests, because it is larger than their rooms. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class FusionTests {
    private static final IFluidHandler.FluidAction DO = IFluidHandler.FluidAction.EXECUTE;
    private static final BlockPos AT = new BlockPos(3, 40, -2);
    /** In the outer row, next to the coils in front. */
    private static final BlockPos TERMINAL = AT.south().west(), HATCH = AT.south().east(), FAR = AT.south(19).east(), ITEMS = AT.south(9).east(9);

    private FusionTests() {}

    /** All of its chunks: the test itself only loads those around its own room. */
    private static void load(GameTestHelper h, boolean on) {
        ChunkPos.rangeClosed(new ChunkPos(h.absolutePos(AT.south(10))), 1).forEach(chunk -> h.getLevel().setChunkForced(chunk.x, chunk.z, on));
    }

    private static FusionReactorBlockEntity build(GameTestHelper h) {
        load(h, true);
        ElectricTests.build(h, AT, ModBlocks.FUSION_REACTOR.get());
        h.setBlock(TERMINAL, ModBlocks.ENERGY_HATCH.get());
        h.setBlock(HATCH, ModBlocks.FLUID_HATCH.get());
        h.setBlock(FAR, ModBlocks.FLUID_HATCH.get());
        h.setBlock(ITEMS, ModBlocks.ITEM_HATCH.get());
        return h.getBlockEntity(AT);
    }

    private static FusionReactorBlockEntity ready(GameTestHelper h) {
        FusionReactorBlockEntity reactor = build(h);
        reactor.deuterium.setFluid(new FluidStack(ModFluids.DEUTERIUM, 2000));
        reactor.nitrogen.setFluid(new FluidStack(ModFluids.LIQUID_NITROGEN, 4000));
        reactor.lithium.setStackInSlot(0, new ItemStack(ModItems.LITHIUM.get(), 2));
        return reactor;
    }

    private static EnergyHatchBlockEntity terminal(GameTestHelper h) {
        return h.getBlockEntity(TERMINAL);
    }

    private static void remove(GameTestHelper h) {
        BlockPos.betweenClosed(AT.offset(-10, 0, 0), AT.offset(10, 6, 20)).forEach(pos -> h.setBlock(pos, Blocks.AIR));
        load(h, false);
    }

    /** It takes the jolt through its terminal, burns, and gives power out through the same one. */
    @GameTest(template = "empty", timeoutTicks = 300, batch = "fusion_1")
    public static void fusionIgnitesAndGivesPower(GameTestHelper h) {
        FusionReactorBlockEntity reactor = ready(h);
        reactor.startOrStop();
        h.assertTrue(reactor.phase() == FusionReactorBlockEntity.Phase.HEATING, "should start: " + reactor.describe().getString());
        h.assertTrue(terminal(h).superPort().role() == ElectricPort.Role.MACHINE && terminal(h).superPort().wanted() == 600_000, "takes 12 MW, not " + terminal(h).superPort().wanted());
        int[] ticks = {0};
        h.onEachTick(() -> {
            if (reactor.phase() == FusionReactorBlockEntity.Phase.HEATING && ticks[0]++ < 20) {
                terminal(h).superPort().give(terminal(h).superPort().wanted(), 0);
            }
        });
        h.runAfterDelay(100, () -> {
            h.assertTrue(reactor.phase() == FusionReactorBlockEntity.Phase.BURNING && h.getBlockState(AT).getValue(FusionReactorBlock.LIT), "should burn: " + reactor.describe().getString());
            double made = reactor.energy.energy();
            h.assertTrue(made >= 70 * 200_000 && made <= FusionReactorBlockEntity.CAPACITY, "should make 200 kJ a tick, has " + made);
            h.assertTrue(terminal(h).superPort().role() == ElectricPort.Role.SOURCE && terminal(h).superPort().available() == 300_000, "gives 6 MW at most, not " + terminal(h).superPort().available());
            h.assertTrue(terminal(h).port().available() == EnergyHatchBlockEntity.WATTS / 20.0 && terminal(h).port().wanted() == 0, "and 200 kW into ordinary cables");
            h.assertTrue(reactor.deuterium.getFluidAmount() < 2000 && reactor.helium.getFluidAmount() > 0 && reactor.lithium.stack().getCount() == 1, "should use fuel and leave helium");
            remove(h);
            h.succeed();
        });
    }

    /** 200 kW never get it hot, so after a minute it gives up. */
    @GameTest(template = "empty", timeoutTicks = 1400, batch = "fusion_2")
    public static void fusionNeedsAJolt(GameTestHelper h) {
        FusionReactorBlockEntity reactor = ready(h);
        reactor.startOrStop();
        h.onEachTick(() -> {
            if (reactor.phase() == FusionReactorBlockEntity.Phase.HEATING) {
                terminal(h).port().give(terminal(h).port().wanted(), 0);
            }
        });
        h.runAfterDelay(600, () -> h.assertTrue(reactor.phase() == FusionReactorBlockEntity.Phase.HEATING && reactor.heat.energy() < FusionReactorBlockEntity.IGNITION / 2, "still trying"));
        h.runAfterDelay(1300, () -> {
            h.assertTrue(reactor.phase() == FusionReactorBlockEntity.Phase.OFF && reactor.heat.energy() == 0, "should have given up");
            remove(h);
            h.succeed();
        });
    }

    /** Three of them do, although a fourth has no cable. */
    @GameTest(template = "empty", timeoutTicks = 700, batch = "fusion_3")
    public static void fusionIgnitesOnOrdinaryCables(GameTestHelper h) {
        FusionReactorBlockEntity reactor = ready(h);
        BlockPos[] places = {TERMINAL, AT.south(19).west(), AT.south(9).west(9)};
        for (BlockPos pos : places) {
            h.setBlock(pos, ModBlocks.ENERGY_HATCH.get());
        }
        h.setBlock(AT.south(11).west(9), ModBlocks.ENERGY_HATCH.get());
        reactor.startOrStop();
        h.assertTrue(reactor.energyHatches() == 4, "should find all four, not " + reactor.energyHatches());
        h.onEachTick(() -> {
            if (reactor.phase() == FusionReactorBlockEntity.Phase.HEATING) {
                for (BlockPos pos : places) {
                    EnergyHatchBlockEntity terminal = h.getBlockEntity(pos);
                    terminal.port().give(terminal.port().wanted(), 0);
                }
            }
        });
        h.runAfterDelay(300, () -> h.assertTrue(reactor.phase() == FusionReactorBlockEntity.Phase.HEATING, "not that fast"));
        h.runAfterDelay(600, () -> {
            h.assertTrue(reactor.phase() == FusionReactorBlockEntity.Phase.BURNING, "should burn: " + reactor.describe().getString());
            remove(h);
            h.succeed();
        });
    }

    /** Without cold, fuel or a wall it goes out, and nothing around it breaks. With nobody to take the power it needs only a tenth of the fuel. */
    @GameTest(template = "empty", timeoutTicks = 400, batch = "fusion_4")
    public static void fusionGoesOutSafely(GameTestHelper h) {
        FusionReactorBlockEntity reactor = ready(h);
        burn(reactor);
        reactor.energy.set(FusionReactorBlockEntity.CAPACITY);
        h.startSequence().thenExecuteAfter(100, () -> {
            h.assertTrue(reactor.phase() == FusionReactorBlockEntity.Phase.BURNING && reactor.deuterium.getFluidAmount() >= 1990, "should idle, has " + reactor.deuterium.getFluidAmount());
            reactor.nitrogen.setFluid(FluidStack.EMPTY);
        }).thenExecuteAfter(25, () -> {
            h.assertTrue(reactor.phase() == FusionReactorBlockEntity.Phase.OFF, "out without nitrogen");
            h.assertTrue(terminal(h).superPort().available() > 0, "what it has made is still there");
            reactor.nitrogen.setFluid(new FluidStack(ModFluids.LIQUID_NITROGEN, 4000));
            burn(reactor);
            h.setBlock(AT.south(10).above(6), Blocks.AIR); // the top of the column
        }).thenExecuteAfter(25, () -> {
            h.assertTrue(reactor.phase() == FusionReactorBlockEntity.Phase.OFF, "out with a broken wall");
            h.assertTrue(terminal(h).superPort().available() == 0 && h.getBlockState(AT.south()).is(ModBlocks.FUSION_COIL), "and nothing exploded");
            remove(h);
        }).thenSucceed();
    }

    private static void burn(FusionReactorBlockEntity reactor) {
        reactor.startOrStop();
        reactor.heat.set(FusionReactorBlockEntity.IGNITION);
    }

    /** Also the hatch at the back, which is too far away to find its controller by itself. */
    @GameTest(template = "empty", timeoutTicks = 200, batch = "fusion_5")
    public static void fusionHatchesWork(GameTestHelper h) {
        FusionReactorBlockEntity reactor = build(h);
        h.runAfterDelay(110, () -> {
            for (BlockPos hatch : new BlockPos[] {HATCH, FAR}) {
                IFluidHandler tank = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(hatch), Direction.UP);
                h.assertTrue(tank.fill(new FluidStack(ModFluids.DEUTERIUM, 100), DO) == 100 && tank.fill(new FluidStack(ModFluids.LIQUID_NITROGEN, 100), DO) == 100, "takes both");
                h.assertTrue(tank.fill(new FluidStack(ModFluids.HELIUM, 100), DO) == 0 && tank.fill(new FluidStack(ModFluids.OXYGEN, 100), DO) == 0, "and nothing else");
                h.assertTrue(tank.drain(100, DO).isEmpty(), "gives only helium");
            }
            var items = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(ITEMS), Direction.UP);
            h.assertTrue(items.insertItem(0, new ItemStack(ModItems.LITHIUM.get()), false).isEmpty() && reactor.lithium.stack().getCount() == 1, "lithium goes in");
            reactor.startOrStop();
            h.assertTrue(reactor.phase() == FusionReactorBlockEntity.Phase.OFF, "200 mB are not enough to start");
            remove(h);
            h.succeed();
        });
    }

    /** One strike of a large tower lights it even with copper coils, as the wiki says; one of a medium tower doesn't with the best ones. */
    @GameTest(template = "empty", timeoutTicks = 200, batch = "fusion_6")
    public static void lightningLightsIt(GameTestHelper h) {
        FusionReactorBlockEntity reactor = ready(h);
        BlockPos near = TERMINAL.north(), next = near.north(), end = next.north();
        h.setBlock(end, ModBlocks.LIGHTNING_TOWER.get());
        BankTests.cable(h, ModBlocks.SUPERCONDUCTING_CABLE.get(), near, next);
        LightningTowerBlockEntity tower = h.getBlockEntity(end);
        reactor.startOrStop();
        h.startSequence().thenIdle(25).thenExecute(() -> {
            BankTests.cooling(h, next).remember(h.getLevel().getGameTime(), Cooling.COLDEST);
            BankTests.struck(h, tower, 0.98 * 5_000_000, LightningTowerBlockEntity.BURST);
        }).thenIdle(LightningTowerBlockEntity.BURST + 5).thenExecute(() -> {
            h.assertTrue(reactor.phase() == FusionReactorBlockEntity.Phase.HEATING && reactor.heat.energy() > FusionReactorBlockEntity.IGNITION / 2, "the medium tower is not enough: " + reactor.phase() + " " + reactor.heat.energy() + " of " + tower.energy.energy());
            reactor.heat.set(0);
            BankTests.cooling(h, next).remember(h.getLevel().getGameTime(), Cooling.COLDEST);
            BankTests.struck(h, tower, 0.75 * 12_000_000, LightningTowerBlockEntity.BURST);
        }).thenIdle(LightningTowerBlockEntity.BURST + 5).thenExecute(() -> {
            h.assertTrue(reactor.phase() == FusionReactorBlockEntity.Phase.BURNING, "should burn: " + reactor.describe().getString() + " " + reactor.heat.energy());
            h.setBlock(end, Blocks.AIR);
            h.setBlock(next, Blocks.AIR);
            h.setBlock(near, Blocks.AIR);
            remove(h);
        }).thenSucceed();
    }

    /** A whole plant for a minute, out of water, air and clay: two electrolyzers with three speed cards each make more fuel than the reactor burns, a freezer its nitrogen and a third electrolyzer its lithium, and the reactor runs a matter fabricator and a core laser at full power. */
    @GameTest(template = "empty", timeoutTicks = 1700, batch = "fusion_7")
    public static void reactorFeedsItself(GameTestHelper h) {
        FusionReactorBlockEntity reactor = ready(h);
        BlockPos copierAt = new BlockPos(-3, 40, -7);
        south(h, copierAt, ModBlocks.MATTER_FABRICATOR.get());
        h.setBlock(copierAt.east(), ModBlocks.ENERGY_HATCH.get());
        List<BlockPos> cable = new ArrayList<>(), pipe = new ArrayList<>();
        BlockPos.betweenClosed(copierAt.offset(1, 0, 1), new BlockPos(7, 40, -6)).forEach(pos -> cable.add(pos.immutable()));
        BlockPos.betweenClosed(TERMINAL.north(), TERMINAL.north(4)).forEach(pos -> cable.add(pos.immutable()));
        BlockPos laserAt = new BlockPos(2, 33, -8), rock = laserAt.offset(0, -2, -CoreLaserBlock.TO_BEAM), chest = laserAt.west().south();
        south(h, laserAt, ModBlocks.CORE_LASER.get());
        h.setBlock(laserAt.east(), ModBlocks.ENERGY_HATCH.get());
        h.setBlock(laserAt.west(), ModBlocks.ITEM_HATCH.get());
        h.setBlock(chest, Blocks.BARREL);
        h.setBlock(rock, Blocks.BEDROCK);
        cable.add(laserAt.offset(1, 0, 1));
        BlockPos.betweenClosed(laserAt.offset(1, 0, 2), laserAt.offset(1, 6, 2)).forEach(pos -> cable.add(pos.immutable()));
        BankTests.cable(h, ModBlocks.SUPERCONDUCTING_CABLE.get(), cable.toArray(BlockPos[]::new));
        BlockPos gas = new BlockPos(11, 44, -9), corner = new BlockPos(gas.getX() + 1, gas.getY(), -4), down = corner.below(4), end = HATCH.north();
        BlockPos.betweenClosed(gas.east(), corner).forEach(pos -> pipe.add(pos.immutable()));
        BlockPos.betweenClosed(down, corner.below()).forEach(pos -> pipe.add(pos.immutable()));
        BlockPos.betweenClosed(new BlockPos(end.getX(), down.getY(), down.getZ()), down.west()).forEach(pos -> pipe.add(pos.immutable()));
        BlockPos.betweenClosed(end.north(), end).forEach(pos -> pipe.add(pos.immutable()));
        BankTests.cable(h, ModBlocks.FLUID_PIPE.get(), pipe.toArray(BlockPos[]::new));
        List<ElectrolyzerBlockEntity> makers = Stream.of(gas, gas.east().above()).map(pos -> {
            h.setBlock(pos, ModBlocks.ELECTROLYZER.get());
            ElectrolyzerBlockEntity maker = h.getBlockEntity(pos);
            maker.keepDeuterium(true);
            for (int slot = 0; slot < SpeedCards.SLOTS; slot++) {
                maker.cards().setStackInSlot(slot, new ItemStack(ModItems.SPEED_CARD.get()));
            }
            return maker;
        }).toList();
        MatterFabricatorBlockEntity copier = h.getBlockEntity(copierAt);
        copier.items.setStackInSlot(0, new ItemStack(Items.DIAMOND));
        reactor.lithium.setStackInSlot(0, new ItemStack(ModItems.LITHIUM.get()));
        BlockPos freezerAt = FAR.south(), hopper = ITEMS.east(2), splitterAt = hopper.above(); // the ring is wider above the hatch
        for (BlockPos pos : List.of(ITEMS.east(), hopper)) {
            h.setBlock(pos, Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.WEST));
        }
        h.setBlock(freezerAt, ModBlocks.FREEZER.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
        h.setBlock(splitterAt, ModBlocks.ELECTROLYZER.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
        FreezerBlockEntity freezer = h.getBlockEntity(freezerAt);
        ElectrolyzerBlockEntity splitter = h.getBlockEntity(splitterAt);
        IItemHandler clay = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(splitterAt), Direction.UP);
        ItemHandlerHelper.insertItem(clay, new ItemStack(Items.CLAY, 64), false);
        h.onEachTick(() -> {
            BankTests.cooling(h, cable.getFirst()).remember(h.getLevel().getGameTime(), Cooling.COLDEST);
            makers.forEach(maker -> {
                maker.fluids.fill(new FluidStack(Fluids.WATER, 1000), DO);
                maker.port.give(maker.port.wanted(), 0);
            });
            freezer.fluids.fill(new FluidStack(ModFluids.COMPRESSED_AIR, 1000), DO);
            freezer.energy.set(freezer.energy.capacity());
            splitter.port.give(splitter.port.wanted(), 0);
        });
        ElectricTests.carry(h, gas, gas.east());
        ElectricTests.carry(h, gas.east().above(), gas.east());
        ElectricTests.carry(h, freezerAt, FAR);
        ElectricTests.carry(h, laserAt.west(), chest);
        CoreLaserBlockEntity laser = h.getBlockEntity(laserAt);
        int[] before = new int[3];
        h.startSequence().thenIdle(25).thenExecute(() -> burn(reactor)).thenIdle(200).thenExecute(() -> {
            before[0] = reactor.deuterium.getFluidAmount();
            before[1] = diamonds(copier);
            before[2] = laser.found();
        }).thenIdle(1200).thenExecute(() -> {
            String now = reactor.describe().getString() + ", " + reactor.deuterium.getFluidAmount() + " mB after " + before[0] + ", " + makers.getFirst().describe().getString() + ", " + copier.describe().getString();
            h.assertTrue(reactor.phase() == FusionReactorBlockEntity.Phase.BURNING, "should still burn: " + now);
            h.assertTrue(reactor.nitrogen.getFluidAmount() > 3000 && reactor.lithium.stack().getCount() > 1, "should have nitrogen and lithium left: " + reactor.nitrogen.getFluidAmount() + " mB, " + reactor.lithium.stack());
            h.assertTrue(reactor.deuterium.getFluidAmount() > before[0] + 200, "should have more fuel than before: " + now);
            int made = diamonds(copier) - before[1];
            h.assertTrue(made >= 14 && made <= 15, "a diamond every 4 seconds, not " + made + ": " + now);
            int finds = laser.found() - before[2];
            h.assertTrue(finds >= 236 && finds <= 244, "4 finds a second, not " + finds + ": " + laser.describe().getString());
            h.setBlock(splitterAt, Blocks.AIR);
            h.setBlock(hopper, Blocks.AIR);
            BlockPos.betweenClosed(laserAt.offset(-2, -2, -4), laserAt.offset(2, 6, 2)).forEach(pos -> h.setBlock(pos, Blocks.AIR));
            BlockPos.betweenClosed(new BlockPos(-6, 40, -12), new BlockPos(13, 45, -2)).forEach(pos -> h.setBlock(pos, Blocks.AIR));
            remove(h);
        }).thenSucceed();
    }

    private static int diamonds(MatterFabricatorBlockEntity copier) {
        int count = 0;
        for (int slot = 1; slot < copier.items.getSlots(); slot++) {
            count += copier.items.getStackInSlot(slot).getCount();
        }
        return count;
    }

    /** With its front to the south. */
    private static void south(GameTestHelper h, BlockPos at, Block controller) {
        ((MultiblockController) controller).multiblock().forEach(at, Direction.SOUTH, (pos, part) -> h.setBlock(pos, part.block() == null ? Blocks.AIR : part.block().get()));
        h.setBlock(at, controller.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
    }
}
