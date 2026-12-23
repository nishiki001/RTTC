package io.github.nishiki001.rttc.content.oil;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.AlternatorBlock;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.content.electric.PowerTerminalBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankBlock;
import io.github.nishiki001.rttc.content.fluid.TankBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModWorldgen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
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

    /** Oil in at the back; diesel and tar leave through their own hatches, and tar without room doesn't stop it. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void refineryMakesDiesel(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 1, 2), oil = at.south(2), diesel = at.south().east(), tar = at.south().west();
        ElectricTests.build(h, at, ModBlocks.REFINERY.get());
        TankBlock tank = ModBlocks.TANKS.get(TankMaterial.COPPER).get();
        h.setBlock(diesel.east(), tank);
        RefineryBlockEntity refinery = h.getBlockEntity(at);
        refinery.tar.setFluid(new FluidStack(ModFluids.TAR.source, RefineryBlockEntity.CAPACITY - 30));
        h.assertTrue(h.getLevel().getCapability(ElectricPort.CAPABILITY, h.absolutePos(at), Direction.WEST) == refinery.port, "cables should connect to the front block");
        h.onEachTick(() -> refinery.energy.set(refinery.energy.capacity));
        h.assertTrue(fluids(h, oil).fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE) == 0, "takes no water");
        h.assertTrue(fluids(h, oil).fill(new FluidStack(ModFluids.OIL.source, 550), IFluidHandler.FluidAction.EXECUTE) == 550, "takes oil at the back");
        h.assertTrue(fluids(h, diesel).fill(new FluidStack(ModFluids.OIL.source, 550), IFluidHandler.FluidAction.EXECUTE) == 0, "but not at the side");
        h.runAfterDelay(45, () -> h.assertTrue(h.getBlockState(at).getValue(RefineryBlock.LIT) && refinery.isBurningTar(), "should run and burn off tar"));
        h.runAfterDelay(140, () -> {
            h.assertTrue(refinery.oil.getFluidAmount() == 50 && !h.getBlockState(at).getValue(RefineryBlock.LIT), "too little is left, but " + refinery.oil.getFluidAmount());
            TankBlockEntity made = h.getBlockEntity(diesel.east());
            h.assertTrue(made.tank.getFluid().is(ModFluids.DIESEL.source) && made.tank.getFluidAmount() == 5 * RefineryBlockEntity.DIESEL, "the diesel should be in the tank, has " + made.tank.getFluidAmount());
            h.assertTrue(refinery.tar.getSpace() == 0 && fluids(h, tar).drain(100, IFluidHandler.FluidAction.EXECUTE).is(ModFluids.TAR.source), "tar should be on the other side");
            h.succeed();
        });
    }

    /** Without power, or with a wall missing, nothing happens to the oil. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void refineryNeedsPowerAndWalls(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 1, 2);
        ElectricTests.build(h, at, ModBlocks.REFINERY.get());
        RefineryBlockEntity refinery = h.getBlockEntity(at);
        refinery.oil.setFluid(new FluidStack(ModFluids.OIL.source, 1000));
        h.runAfterDelay(50, () -> {
            h.assertTrue(refinery.oil.getFluidAmount() == 1000, "should need power");
            refinery.energy.set(refinery.energy.capacity);
            h.setBlock(at.south().above(3), Blocks.AIR);
            h.runAfterDelay(50, () -> {
                h.assertTrue(refinery.oil.getFluidAmount() == 1000, "should need its walls");
                h.succeed();
            });
        });
    }

    /** Also what a machine takes while it can't run must be there after a restart. */
    @GameTest(template = EMPTY)
    public static void tanksAreSaved(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 1, 2);
        h.setBlock(at, ModBlocks.REFINERY.get());
        LevelChunk chunk = h.getLevel().getChunkAt(h.absolutePos(at));
        chunk.setUnsaved(false);
        h.<RefineryBlockEntity>getBlockEntity(at).oil.fill(new FluidStack(ModFluids.OIL.source, 1000), IFluidHandler.FluidAction.EXECUTE);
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
                terminal.energy.set(terminal.energy.capacity);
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

    /** Worlds from before have it under its old name. */
    @GameTest(template = EMPTY)
    public static void generatorsBecomeEngines(GameTestHelper h) {
        ResourceLocation old = RTTC.id("diesel_generator");
        h.assertTrue(BuiltInRegistries.BLOCK.get(old) == ModBlocks.DIESEL_ENGINE.get() && BuiltInRegistries.ITEM.get(old) == ModBlocks.DIESEL_ENGINE.get().asItem()
                && BuiltInRegistries.BLOCK_ENTITY_TYPE.get(old) == ModBlockEntities.DIESEL_ENGINE.get(), "the old name should lead to the engine");
        CompoundTag tag = new CompoundTag();
        tag.putString("Name", old.toString());
        CompoundTag properties = new CompoundTag();
        properties.putString("facing", "west");
        properties.putString("lit", "true");
        tag.put("Properties", properties);
        BlockState state = BlockState.CODEC.parse(NbtOps.INSTANCE, tag).resultOrPartial().orElseThrow();
        h.assertTrue(state.is(ModBlocks.DIESEL_ENGINE.get()) && state.getValue(BlockStateProperties.HORIZONTAL_FACING) == Direction.WEST, "should keep where it faces, is " + state);
        h.succeed();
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
        LavaGeneratorBlockEntity generator = h.getBlockEntity(at);
        IFluidHandler tank = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(at), Direction.UP);
        h.assertTrue(tank.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE) == 0, "not water");
        h.assertTrue(tank.fill(new FluidStack(Fluids.LAVA, 1000), IFluidHandler.FluidAction.EXECUTE) == 1000, "but lava");
        h.assertTrue(tank.drain(1000, IFluidHandler.FluidAction.EXECUTE).isEmpty(), "only the generator takes it out");
        h.runAfterDelay(60, () -> {
            h.assertTrue(generator.energy.energy() == generator.energy.capacity && !h.getBlockState(at).getValue(LavaGeneratorBlock.LIT), "should be full and rest");
            h.assertTrue(generator.lava.getFluidAmount() == 1000 - (int) (generator.energy.capacity / 100), "should have used 1 mB for 100 J, has " + generator.lava.getFluidAmount());
            generator.energy.set(0);
            h.runAfterDelay(5, () -> {
                h.assertTrue(h.getBlockState(at).getValue(LavaGeneratorBlock.LIT) && generator.energy.energy() > 0, "should run again");
                h.succeed();
            });
        });
    }
}
