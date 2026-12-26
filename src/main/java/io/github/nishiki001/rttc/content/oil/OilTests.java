package io.github.nishiki001.rttc.content.oil;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.AlternatorBlock;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.content.electric.PowerTerminalBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyHatchBlockEntity;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModWorldgen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class OilTests {
    private static final String EMPTY = "empty";

    private OilTests() {}

    /** The worst place for one: a bit of ground with nothing but air below. The oil must stay in its walls all the same. */
    @GameTest(template = EMPTY)
    public static void wellsAreWatertight(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos ground = h.absolutePos(new BlockPos(3, 0, 3)).atY(120);
        BlockState oil = ModFluids.OIL.block.get().defaultBlockState();
        Iterable<BlockPos> area = BlockPos.betweenClosed(ground.offset(-9, -60, -9), ground.offset(9, 12, 9));
        try {
            for (int seed = 0; seed < 5; seed++) {
                h.assertFalse(place(level, ground, seed), "should need ground");
                BlockPos.betweenClosed(ground.offset(-6, -1, -6), ground.offset(6, 0, 6)).forEach(pos -> level.setBlock(pos, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS));
                h.assertTrue(place(level, ground, seed), "should fit");
                int blocks = 0;
                for (BlockPos pos : area) {
                    if (level.getBlockState(pos) != oil) {
                        continue;
                    }
                    blocks++;
                    for (Direction side : Direction.values()) {
                        if (pos.getY() <= ground.getY() && side != Direction.UP) {
                            BlockState next = level.getBlockState(pos.relative(side));
                            h.assertTrue(next == oil || next.isSolid(), "leaks at " + pos.subtract(ground) + " to the " + side);
                        }
                    }
                }
                h.assertTrue(blocks >= 250 && blocks <= 1050, "a well of " + blocks);
                area.forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
            }
        } finally {
            area.forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
        }
        h.succeed();
    }

    private static final BlockPos TOWER = new BlockPos(3, 1, 2);

    /** Higher than the test's own box, so {@link #remove} it. */
    private static DistillationTowerBlockEntity tower(GameTestHelper h, int levels) {
        DistillationTowerBlock.SIZES.get(levels - 1).forEach(TOWER, Direction.NORTH, (pos, part) -> h.setBlock(pos, part.block() == null ? Blocks.AIR : part.block().get()));
        h.setBlock(TOWER, ModBlocks.DISTILLATION_TOWER.get());
        DistillationTowerBlockEntity tower = h.getBlockEntity(TOWER);
        tower.energy.set(tower.energy.capacity());
        tower.steam.setFluid(new FluidStack(ModFluids.STEAM, 4000));
        return tower;
    }

    private static void remove(GameTestHelper h) {
        BlockPos.betweenClosed(TOWER.offset(-1, 0, 0), TOWER.offset(1, 10, 3)).forEach(pos -> h.setBlock(pos, Blocks.AIR));
    }

    /** Everything a tower with four levels makes comes out at its own height, at any side, also right after it was built. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void towerMakesFourProducts(GameTestHelper h) {
        DistillationTowerBlockEntity tower = tower(h, 4);
        BlockPos oil = TOWER.south(2), side = TOWER.south().west().above(8);
        h.setBlock(side, ModBlocks.FLUID_HATCH.get()); // a second one for kerosene
        h.setBlock(side.west(), ModBlocks.TANKS.get(TankMaterial.COPPER).get());
        ElectricTests.carry(h, side, side.west());
        h.assertTrue(h.getLevel().getCapability(ElectricPort.CAPABILITY, h.absolutePos(TOWER), Direction.WEST) == null, "cables shouldn't connect to the front block");
        h.onEachTick(() -> tower.energy.set(tower.energy.capacity()));
        h.assertTrue(fluids(h, oil).fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE) == 0, "takes no water");
        tower.steam.setFluid(FluidStack.EMPTY);
        BlockPos left = TOWER.south().east(), right = TOWER.south().west();
        h.setBlock(left, ModBlocks.FLUID_HATCH.get());
        h.setBlock(right, ModBlocks.FLUID_HATCH.get());
        for (BlockPos hatch : new BlockPos[] {left, right}) {
            h.assertTrue(fluids(h, hatch).fill(new FluidStack(ModFluids.STEAM, 300), IFluidHandler.FluidAction.EXECUTE) == 300, "takes steam at the sides");
            h.assertTrue(fluids(h, hatch).fill(new FluidStack(ModFluids.OIL.source, 300), IFluidHandler.FluidAction.EXECUTE) == 0, "but no oil there");
        }
        h.assertTrue(fluids(h, oil).fill(new FluidStack(ModFluids.STEAM, 300), IFluidHandler.FluidAction.EXECUTE) == 0, "and no steam at the back");
        h.assertTrue(fluids(h, oil).fill(new FluidStack(ModFluids.OIL.source, 350), IFluidHandler.FluidAction.EXECUTE) == 350, "takes oil at its foot");
        h.runAfterDelay(100, () -> {
            h.assertTrue(tower.steam.isEmpty(), "200 mB of steam each time, " + tower.steam.getFluidAmount() + " left");
            h.assertTrue(tower.oil.getFluidAmount() == 50 && !h.getBlockState(TOWER).getValue(DistillationTowerBlock.LIT) && tower.levels() == 4, "three times, and then too little is left, but " + tower.oil.getFluidAmount());
            for (DistillationTowerBlockEntity.Product product : DistillationTowerBlockEntity.Product.values()) {
                BlockPos hatch = oil.above(2 * product.ordinal() + 2);
                FluidStack made = fluids(h, hatch).drain(1000, IFluidHandler.FluidAction.EXECUTE);
                if (product == DistillationTowerBlockEntity.Product.KEROSENE) {
                    made = h.<TankBlockEntity>getBlockEntity(side.west()).tank.getFluid();
                }
                h.assertTrue(made.is(product.stack().getFluid()) && made.getAmount() == 3 * product.amount, product + " should come out there, but " + made);
                h.assertTrue(fluids(h, hatch).fill(new FluidStack(ModFluids.OIL.source, 100), IFluidHandler.FluidAction.EXECUTE) == 0, "and no oil goes in");
            }
            remove(h);
            h.succeed();
        });
    }

    /** Tar without room is burnt off. Anything else stops it, unless somebody has said to burn that off too. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void fullTowerStops(GameTestHelper h) {
        DistillationTowerBlockEntity tower = tower(h, 2);
        h.onEachTick(() -> tower.energy.set(tower.energy.capacity()));
        tower.oil.setFluid(new FluidStack(ModFluids.OIL.source, 5000));
        tower.tanks.get(0).setFluid(new FluidStack(ModFluids.TAR.source, RefiningBlockEntity.CAPACITY));
        h.runAfterDelay(45, () -> {
            h.assertTrue(tower.isBurning() && h.getBlockState(TOWER).getValue(DistillationTowerBlock.LIT) && tower.oil.getFluidAmount() < 5000, "should burn off tar");
            tower.tanks.get(1).setFluid(new FluidStack(ModFluids.DIESEL.source, RefiningBlockEntity.CAPACITY));
            int left = tower.oil.getFluidAmount();
            h.runAfterDelay(45, () -> {
                h.assertTrue(tower.oil.getFluidAmount() == left && !h.getBlockState(TOWER).getValue(DistillationTowerBlock.LIT), "should stop with all full");
                CompoundTag tag = tower.saveCustomOnly(h.getLevel().registryAccess());
                tag.putBoolean("burns_off", true);
                tower.loadCustomOnly(tag, h.getLevel().registryAccess());
            });
            h.runAfterDelay(90, () -> {
                h.assertTrue(tower.oil.getFluidAmount() == left, "also then, or it would burn oil for nothing");
                tower.tanks.get(0).setFluid(FluidStack.EMPTY);
            });
            h.runAfterDelay(135, () -> {
                h.assertTrue(tower.oil.getFluidAmount() < left && tower.isBurning(), "goes on for the tar, and burns the diesel");
                remove(h);
                h.succeed();
            });
        });
    }

    /** Without power or steam, or with a wall missing, nothing happens to the oil. More levels need more power. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void towerNeedsPowerAndWalls(GameTestHelper h) {
        DistillationTowerBlockEntity tower = tower(h, 2);
        tower.oil.setFluid(new FluidStack(ModFluids.OIL.source, 1000));
        tower.energy.set(DistillationTowerBlockEntity.Product.TAR.watts);
        h.runAfterDelay(50, () -> {
            h.assertTrue(tower.oil.getFluidAmount() == 1000 && tower.energy.energy() == DistillationTowerBlockEntity.Product.TAR.watts, "that is only enough for one level");
            tower.energy.set(tower.energy.capacity());
            h.setBlock(TOWER.south().above(5), Blocks.AIR);
            h.runAfterDelay(50, () -> {
                h.assertTrue(tower.oil.getFluidAmount() == 1000, "should need its flare on top");
                h.setBlock(TOWER.south().above(5), ModBlocks.STEEL_BEAM.get());
                tower.steam.setFluid(new FluidStack(ModFluids.STEAM, 2 * DistillationTowerBlockEntity.STEAM - 1));
            });
            h.runAfterDelay(100, () -> {
                h.assertTrue(tower.oil.getFluidAmount() == 1000, "should need steam for both levels");
                remove(h);
                h.succeed();
            });
        });
    }

    /** Kerosene in at the left, as much rocket fuel out at the right, power at the back; nothing without a wall. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void refineryMakesRocketFuel(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 1, 2), power = at.south(), left = at.east(), right = at.west(), wall = at.south().above(3);
        ElectricTests.build(h, at, ModBlocks.REFINERY.get());
        h.setBlock(right.west(), ModBlocks.TANKS.get(TankMaterial.COPPER).get());
        ElectricTests.carry(h, right, right.west());
        RefineryBlockEntity refinery = h.getBlockEntity(at);
        h.assertTrue(fluids(h, left).fill(new FluidStack(ModFluids.DIESEL.source, 100), IFluidHandler.FluidAction.EXECUTE) == 0, "takes no diesel");
        h.assertTrue(fluids(h, left).fill(new FluidStack(ModFluids.KEROSENE.source, 120), IFluidHandler.FluidAction.EXECUTE) == 120, "takes kerosene");
        h.runAfterDelay(45, () -> {
            h.assertTrue(refinery.raw.getFluidAmount() == 120, "should need power");
            StorePort port = h.<EnergyHatchBlockEntity>getBlockEntity(power).port();
            h.assertTrue(port.store() == refinery.energy && port.role() == ElectricPort.Role.MACHINE, "the hatch at the back should fill it");
            port.give(port.wanted(), 0);
            h.assertTrue(refinery.energy.energy() == refinery.energy.capacity(), "in one go");
            h.setBlock(wall, Blocks.AIR);
        });
        h.runAfterDelay(90, () -> {
            h.assertTrue(refinery.raw.getFluidAmount() == 120, "should need its walls");
            h.setBlock(wall, ModBlocks.MACHINE_CASING.get());
        });
        h.runAfterDelay(160, () -> {
            FluidStack made = h.<TankBlockEntity>getBlockEntity(right.west()).tank.getFluid();
            h.assertTrue(refinery.raw.getFluidAmount() == 20 && made.is(ModFluids.ROCKET_FUEL.source) && made.getAmount() == 100, "should have made 100 mB, but " + made);
            refinery.energy.set(refinery.energy.capacity());
            h.assertTrue(fluids(h, left).fill(new FluidStack(ModFluids.ETHANOL.source, 199), IFluidHandler.FluidAction.EXECUTE) == 199, "ethanol goes in there, too");
        });
        h.runAfterDelay(220, () -> {
            FluidStack made = h.<TankBlockEntity>getBlockEntity(right.west()).tank.getFluid();
            h.assertTrue(refinery.ethanol.getFluidAmount() == 99 && made.getAmount() == 150, "half as much out of ethanol, but " + made);
            h.succeed();
        });
    }

    /** Also what a machine takes while it can't run must be there after a restart. */
    @GameTest(template = EMPTY)
    public static void tanksAreSaved(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 1, 2);
        h.setBlock(at, ModBlocks.DISTILLATION_TOWER.get());
        LevelChunk chunk = h.getLevel().getChunkAt(h.absolutePos(at));
        chunk.setUnsaved(false);
        h.<DistillationTowerBlockEntity>getBlockEntity(at).oil.fill(new FluidStack(ModFluids.OIL.source, 1000), IFluidHandler.FluidAction.EXECUTE);
        h.assertTrue(chunk.isUnsaved(), "should be saved with its oil");
        h.setBlock(at, ModBlocks.DIESEL_ENGINE.get());
        chunk.setUnsaved(false);
        h.<DieselEngineBlockEntity>getBlockEntity(at).diesel.fill(new FluidStack(ModFluids.DIESEL.source, 1000), IFluidHandler.FluidAction.EXECUTE);
        h.assertTrue(chunk.isUnsaved(), "should be saved with its diesel");
        h.succeed();
    }

    /** One engine turns one alternator, burns what that takes, and nothing while that rests. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void engineTurnsAnAlternator(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 1, 4), shaft = at.north(), alternator = shaft.north(), hatch = at.south(DieselEngineBlock.LENGTH).above();
        ElectricTests.build(h, at, ModBlocks.DIESEL_ENGINE.get());
        h.setBlock(shaft, ModBlocks.SHAFTS.get(KineticMaterial.STEEL).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z));
        AlternatorBlock.PATTERN.forEach(alternator, Direction.SOUTH, (pos, part) -> h.setBlock(pos, part.block() == null ? Blocks.AIR : part.block().get()));
        h.setBlock(alternator, ModBlocks.ALTERNATOR.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
        PowerTerminalBlockEntity terminal = h.getBlockEntity(alternator.north(2));
        DieselEngineBlockEntity engine = h.getBlockEntity(at);
        h.assertTrue(fluids(h, hatch).fill(new FluidStack(ModFluids.DIESEL.source, 2000), IFluidHandler.FluidAction.EXECUTE) == 2000, "takes diesel at the back");
        h.runAfterDelay(40, () -> {
            h.assertBlockProperty(at, KineticPart.TURNING, true);
            h.assertTrue(engine.problem() == null && engine.details() != null, "should say how it is doing");
            terminal.energy.set(0);
            int before = engine.diesel.getFluidAmount();
            h.runAfterDelay(50, () -> {
                int used = before - engine.diesel.getFluidAmount();
                h.assertTrue(used >= 110 && used <= 130, "48 mB a second at full power, used " + used);
                h.assertTrue(Math.abs(terminal.energy.energy() - 120_000) < 10_000, "48 kW, made " + terminal.energy.energy());
                terminal.energy.set(terminal.energy.capacity());
                h.runAfterDelay(5, () -> {
                    int left = engine.diesel.getFluidAmount();
                    h.runAfterDelay(30, () -> {
                        h.assertTrue(engine.diesel.getFluidAmount() == left && engine.supply() == DieselEngineBlockEntity.POWER, "should burn nothing for nothing, but be ready");
                        h.succeed();
                    });
                });
            });
        });
    }

    /** Redstone, a missing wall and an empty tank each stop it, and it goes on afterwards. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void engineStops(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 1, 2), wall = at.above();
        ElectricTests.build(h, at, ModBlocks.DIESEL_ENGINE.get());
        DieselEngineBlockEntity engine = h.getBlockEntity(at);
        engine.diesel.fill(new FluidStack(ModFluids.DIESEL.source, DieselEngineBlockEntity.START - 1), IFluidHandler.FluidAction.EXECUTE);
        h.runAfterDelay(25, () -> {
            h.assertTrue(engine.supply() == 0 && engine.problem() != null, "that is too little to start");
            engine.diesel.fill(new FluidStack(ModFluids.DIESEL.source, 1), IFluidHandler.FluidAction.EXECUTE);
        });
        h.runAfterDelay(50, () -> {
            h.assertTrue(engine.supply() == DieselEngineBlockEntity.POWER && engine.problem() == null, "should run");
            h.setBlock(at.west().north(), Blocks.REDSTONE_BLOCK);
            h.setBlock(at.north(), Blocks.REDSTONE_BLOCK);
        });
        h.runAfterDelay(55, () -> {
            h.assertTrue(engine.supply() == 0 && engine.problem() != null, "redstone should stop it");
            h.setBlock(at.west().north(), Blocks.AIR);
            h.setBlock(at.north(), Blocks.AIR);
            h.setBlock(wall, Blocks.AIR);
        });
        h.runAfterDelay(85, () -> {
            h.assertTrue(engine.supply() == 0, "a wall is missing");
            h.setBlock(wall, ModBlocks.MACHINE_CASING.get());
        });
        h.runAfterDelay(115, () -> {
            h.assertTrue(engine.supply() == DieselEngineBlockEntity.POWER, "should go on");
            engine.diesel.drain(DieselEngineBlockEntity.START, IFluidHandler.FluidAction.EXECUTE);
        });
        h.runAfterDelay(118, () -> {
            h.assertTrue(engine.supply() == 0, "the tank is empty");
            h.succeed();
        });
    }

    private static IFluidHandler fluids(GameTestHelper h, BlockPos pos) {
        return h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(pos), Direction.UP);
    }

    private static boolean place(ServerLevel level, BlockPos ground, long seed) {
        return ModWorldgen.OIL_WELL.get().place(NoneFeatureConfiguration.INSTANCE, level, level.getChunkSource().getGenerator(), RandomSource.create(seed), ground);
    }

    /** A bucket of lava becomes 100 kJ, and none of it is wasted while nobody needs power. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void lavaGeneratorBurnsLava(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at, ModBlocks.LAVA_GENERATOR.get());
        FluidGeneratorBlockEntity generator = h.getBlockEntity(at);
        IFluidHandler tank = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(at), Direction.UP);
        h.assertTrue(tank.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE) == 0, "not water");
        h.assertTrue(tank.fill(new FluidStack(Fluids.LAVA, 1000), IFluidHandler.FluidAction.EXECUTE) == 1000, "but lava");
        h.assertTrue(tank.drain(1000, IFluidHandler.FluidAction.EXECUTE).isEmpty(), "only the generator takes it out");
        h.runAfterDelay(60, () -> {
            h.assertTrue(generator.energy.energy() == generator.energy.capacity() && !h.getBlockState(at).getValue(FluidGeneratorBlock.LIT), "should be full and rest");
            h.assertTrue(generator.fuel.getFluidAmount() == 1000 - (int) (generator.energy.capacity() / 100), "should have used 1 mB for 100 J, has " + generator.fuel.getFluidAmount());
            generator.energy.set(0);
            h.runAfterDelay(5, () -> {
                h.assertTrue(h.getBlockState(at).getValue(FluidGeneratorBlock.LIT) && generator.energy.energy() > 0, "should run again");
                h.succeed();
            });
        });
    }
}
