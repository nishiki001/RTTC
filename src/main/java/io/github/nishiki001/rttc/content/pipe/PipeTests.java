package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.fluid.TankBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.content.gear.WrenchItem;
import io.github.nishiki001.rttc.content.steam.BoilerBlockEntity;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class PipeTests {
    private static final String EMPTY = "empty";
    /** Source, actuator, three pipes and a goal in a row. */
    private static final BlockPos SOURCE = new BlockPos(1, 2, 2), ACTUATOR = SOURCE.east(), PIPE = ACTUATOR.east(), GOAL = PIPE.east(3);

    private PipeTests() {}

    /** The neighbours first, or the pipes would only connect later. */
    private static void line(GameTestHelper h, Block goal) {
        h.setBlock(SOURCE, Blocks.BARREL);
        actuator(h);
        for (int i = 0; i < 3; i++) {
            h.setBlock(PIPE.east(i), ModBlocks.ITEM_PIPES.get(PipeMaterial.BRONZE).get());
        }
        h.setBlock(GOAL, goal);
        for (BlockPos pos = SOURCE; pos.getX() <= GOAL.getX(); pos = pos.east()) { // what a player's placing does by itself
            BlockPos at = h.absolutePos(pos);
            h.getLevel().setBlockAndUpdate(at, Block.updateFromNeighbourShapes(h.getLevel().getBlockState(at), h.getLevel(), at));
        }
    }

    /** With a steam engine behind it: a stroke every half second. */
    private static ActuatorBlockEntity actuator(GameTestHelper h) {
        BlockPos engine = ACTUATOR.south(), boiler = engine.south();
        h.setBlock(ACTUATOR, ModBlocks.ACTUATOR.get().defaultBlockState().setValue(ActuatorBlock.FACING, Direction.WEST));
        h.setBlock(boiler, ModBlocks.BOILER.get());
        BlockEntity full = h.getBlockEntity(boiler);
        CompoundTag tag = full.saveWithoutMetadata(h.getLevel().registryAccess());
        tag.putInt("steam", BoilerBlockEntity.FULL);
        full.loadWithComponents(tag, h.getLevel().registryAccess());
        h.setBlock(engine, ModBlocks.STEAM_ENGINE.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.NORTH));
        return h.getBlockEntity(ACTUATOR);
    }

    private static Container container(GameTestHelper h, BlockPos pos) {
        return h.getBlockEntity(pos);
    }

    private static int inPipes(GameTestHelper h) {
        return Stream.of(PIPE, PIPE.east(), PIPE.east(2)).filter(p -> h.getBlockState(p).getBlock() instanceof ItemPipeBlock)
                .flatMap(p -> h.<ItemPipeBlockEntity>getBlockEntity(p).items().stream()).mapToInt(i -> i.stack().getCount()).sum();
    }

    private static int everywhere(GameTestHelper h) {
        return container(h, SOURCE).countItem(Items.COBBLESTONE) + inPipes(h) + container(h, GOAL).countItem(Items.COBBLESTONE);
    }

    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void pipesCarryEverything(GameTestHelper h) {
        line(h, Blocks.BARREL);
        container(h, SOURCE).setItem(5, new ItemStack(Items.COBBLESTONE, 20));
        h.onEachTick(() -> h.assertTrue(everywhere(h) == 20, "items were lost or doubled: " + everywhere(h)));
        h.succeedWhen(() -> h.assertTrue(container(h, GOAL).countItem(Items.COBBLESTONE) == 20, "should arrive"));
    }

    /** Room for 3 of them: the rest waits in the pipes, and drops when they are broken. */
    @GameTest(template = EMPTY, timeoutTicks = 500)
    public static void itemsWaitWhenThereIsNoRoom(GameTestHelper h) {
        line(h, Blocks.BARREL);
        for (int slot = 0; slot < 27; slot++) {
            container(h, GOAL).setItem(slot, new ItemStack(Items.COBBLESTONE, slot == 13 ? 61 : 64));
        }
        int full = 27 * 64;
        container(h, SOURCE).setItem(0, new ItemStack(Items.COBBLESTONE, 40));
        h.onEachTick(() -> {
            if (h.getBlockState(PIPE).getBlock() instanceof ItemPipeBlock) {
                h.assertTrue(everywhere(h) == full + 37, "items were lost or doubled: " + everywhere(h));
            }
        });
        h.runAfterDelay(300, () -> {
            h.assertTrue(container(h, GOAL).countItem(Items.COBBLESTONE) == full, "should fill the last bit");
            int left = inPipes(h);
            h.assertTrue(left > 0, "the rest should still be in the pipes");
            for (int i = -1; i < 3; i++) {
                h.destroyBlock(PIPE.east(i));
            }
            int dropped = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(PIPE)).inflate(4), e -> e.getItem().is(Items.COBBLESTONE)).stream()
                    .mapToInt(e -> e.getItem().getCount()).sum();
            h.assertTrue(dropped == left, "broken pipes should drop what is in them, " + left + ", got " + dropped);
            h.succeed();
        });
    }

    /** A saw takes only what it can use; cobblestone goes past it, and a hopper feeds the pipe. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void hopperFeedsPipesPastASaw(GameTestHelper h) {
        line(h, Blocks.BARREL);
        h.setBlock(ACTUATOR, Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.EAST));
        h.setBlock(PIPE.below(), ModBlocks.SAW.get());
        container(h, ACTUATOR).setItem(0, new ItemStack(Items.COBBLESTONE, 3));
        container(h, ACTUATOR).setItem(1, new ItemStack(Items.OAK_LOG, 2));
        h.succeedWhen(() -> {
            h.assertTrue(container(h, GOAL).countItem(Items.COBBLESTONE) == 3, "cobblestone should pass");
            h.assertTrue(h.getBlockState(PIPE).getValue(ItemPipeBlock.DOWN), "should connect to the saw");
            h.assertTrue(container(h, PIPE.below()).countItem(Items.OAK_LOG) == 2, "the saw should get the logs");
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void redstoneStopsTheActuator(GameTestHelper h) {
        line(h, Blocks.BARREL);
        h.setBlock(ACTUATOR.above(), Blocks.REDSTONE_BLOCK);
        container(h, SOURCE).setItem(0, new ItemStack(Items.COBBLESTONE, 8));
        h.runAfterDelay(60, () -> {
            h.assertTrue(container(h, SOURCE).countItem(Items.COBBLESTONE) == 8, "should wait");
            h.setBlock(ACTUATOR.above(), Blocks.AIR);
        });
        h.runAfterDelay(62, () -> h.succeedWhen(() -> h.assertTrue(container(h, GOAL).countItem(Items.COBBLESTONE) == 8, "should go on")));
    }

    /** Without a goal they turn round at the dead end, and nothing piles up without end. */
    @GameTest(template = EMPTY, timeoutTicks = 500)
    public static void deadEndsFillUpAndStop(GameTestHelper h) {
        line(h, Blocks.AIR);
        for (int slot = 0; slot < 27; slot++) {
            container(h, SOURCE).setItem(slot, new ItemStack(Items.COBBLESTONE, 64));
        }
        h.runAfterDelay(400, () -> {
            h.assertTrue(container(h, SOURCE).countItem(Items.COBBLESTONE) + inPipes(h) == 27 * 64, "items were lost or doubled");
            h.assertTrue(inPipes(h) <= 3 * ItemPipeBlockEntity.CAPACITY * ActuatorBlockEntity.ITEMS, "too many in the pipes: " + inPipes(h));
            ItemPipeBlockEntity pipe = h.getBlockEntity(PIPE), loaded = new ItemPipeBlockEntity(pipe.getBlockPos(), pipe.getBlockState());
            loaded.loadWithComponents(pipe.saveWithoutMetadata(h.getLevel().registryAccess()), h.getLevel().registryAccess());
            h.assertTrue(loaded.items().size() == pipe.items().size(), "should be saved");
            h.succeed();
        });
    }

    /** What a chest had no room for goes in later, even if there is only one pipe and nowhere else to go. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void refusedItemsTryAgain(GameTestHelper h) {
        h.setBlock(GOAL, Blocks.BARREL);
        h.setBlock(GOAL.west(), ModBlocks.ITEM_PIPES.get(PipeMaterial.BRONZE).get().defaultBlockState().setValue(ItemPipeBlock.EAST, true));
        for (int slot = 0; slot < 27; slot++) {
            container(h, GOAL).setItem(slot, new ItemStack(Items.COBBLESTONE, slot == 0 ? 61 : 64));
        }
        ItemPipeBlockEntity pipe = h.getBlockEntity(GOAL.west());
        ItemStack rest = pipe.entrance(Direction.WEST).insertItem(0, new ItemStack(Items.COBBLESTONE, 100), false);
        h.assertTrue(rest.getCount() == 36 && pipe.items().size() == 1, "should take one stack at a time");
        h.runAfterDelay(60, () -> {
            h.assertTrue(pipe.items().size() == 1 && pipe.items().getFirst().stack().getCount() == 61, "the rest should wait");
            container(h, GOAL).setItem(3, ItemStack.EMPTY);
        });
        h.runAfterDelay(61, () -> h.succeedWhen(() -> h.assertTrue(pipe.items().isEmpty() && container(h, GOAL).getItem(3).getCount() == 61, "should go in now")));
    }

    /** Both halves of a double chest can be filled through one of them. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void pipesFillDoubleChests(GameTestHelper h) {
        BlockState chest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST);
        h.setBlock(GOAL, chest.setValue(ChestBlock.TYPE, ChestType.LEFT));
        h.setBlock(GOAL.relative(ChestBlock.getConnectedDirection(h.getBlockState(GOAL))), chest.setValue(ChestBlock.TYPE, ChestType.RIGHT));
        h.setBlock(GOAL.west(), ModBlocks.ITEM_PIPES.get(PipeMaterial.BRONZE).get().defaultBlockState().setValue(ItemPipeBlock.EAST, true));
        BlockPos other = GOAL.relative(ChestBlock.getConnectedDirection(h.getBlockState(GOAL)));
        for (int slot = 0; slot < 27; slot++) {
            container(h, GOAL).setItem(slot, new ItemStack(Items.DIRT, 64));
        }
        ItemPipeBlockEntity pipe = h.getBlockEntity(GOAL.west());
        pipe.entrance(Direction.WEST).insertItem(0, new ItemStack(Items.COBBLESTONE, 5), false);
        h.succeedWhen(() -> h.assertTrue(container(h, other).countItem(Items.COBBLESTONE) == 5, "should go into the other half"));
    }

    /** Straight from barrel to barrel. More force moves more, and too much for the engine stalls it. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void moreForceMovesMore(GameTestHelper h) {
        h.setBlock(SOURCE, Blocks.BARREL);
        h.setBlock(PIPE, Blocks.BARREL);
        for (int slot = 0; slot < 27; slot++) {
            container(h, SOURCE).setItem(slot, new ItemStack(Items.COBBLESTONE, 64));
        }
        ActuatorBlockEntity actuator = actuator(h);
        for (int i = 0; i < 3; i++) {
            actuator.nextForce();
        }
        int[] moved = new int[2];
        h.runAfterDelay(30, () -> moved[0] = container(h, PIPE).countItem(Items.COBBLESTONE));
        h.runAfterDelay(70, () -> { // four strokes later
            int more = container(h, PIPE).countItem(Items.COBBLESTONE) - moved[0];
            h.assertTrue(actuator.power() == 1600 && more == 4 * 32, "four strokes of 32 items, moved " + more);
            actuator.nextForce();
        });
        h.runAfterDelay(90, () -> moved[1] = container(h, PIPE).countItem(Items.COBBLESTONE));
        h.runAfterDelay(130, () -> {
            h.assertTrue(KineticNetworks.at(h.getLevel(), h.absolutePos(ACTUATOR)).isStalled(), "3200 Nm is too much for one engine");
            h.assertTrue(container(h, PIPE).countItem(Items.COBBLESTONE) == moved[1], "should stand still");
            container(h, SOURCE).clearContent();
        });
        h.runAfterDelay(150, () -> {
            h.assertTrue(actuator.demand() == 0, "nothing to move, so it needs nothing");
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void actuatorEmptiesTanks(GameTestHelper h) {
        h.setBlock(SOURCE, ModBlocks.TANKS.get(TankMaterial.GLASS).get());
        h.setBlock(PIPE, ModBlocks.TANKS.get(TankMaterial.GLASS).get());
        TankBlockEntity from = h.getBlockEntity(SOURCE), to = h.getBlockEntity(PIPE);
        from.tank.setFluid(new FluidStack(Fluids.WATER, 1700));
        actuator(h);
        h.onEachTick(() -> h.assertTrue(from.tank.getFluidAmount() + to.tank.getFluidAmount() == 1700, "nothing may be lost or doubled"));
        h.succeedWhen(() -> h.assertTrue(to.tank.getFluidAmount() == 1700, "should move everything"));
    }

    /** A block with its shape as if a player had put it there last. */
    private static void join(GameTestHelper h, BlockPos... places) {
        for (BlockPos pos : places) {
            BlockPos at = h.absolutePos(pos);
            h.getLevel().setBlockAndUpdate(at, Block.updateFromNeighbourShapes(h.getLevel().getBlockState(at), h.getLevel(), at));
        }
    }

    /** The actuator east of the extractor drives it: out of the barrel in the west, through a pipe on top, into the barrel above that. */
    private static final BlockPos EXTRACTOR = SOURCE, FULL = EXTRACTOR.west(), LINE = EXTRACTOR.above(), TOP = LINE.above();

    private static void extractor(GameTestHelper h, Block extractor, Block pipe, Block storage) {
        h.setBlock(FULL, storage);
        h.setBlock(TOP, storage);
        h.setBlock(EXTRACTOR.north(), storage); // it is no goal
        actuator(h);
        h.setBlock(EXTRACTOR, extractor);
        h.setBlock(LINE, pipe);
        join(h, EXTRACTOR, LINE);
        h.assertTrue(PipeShapeBlock.isConnected(h.getBlockState(EXTRACTOR), Direction.EAST), "should connect to the actuator");
    }

    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void actuatorDrivesAnExtractorPipe(GameTestHelper h) {
        extractor(h, ModBlocks.ITEM_PIPES.get(PipeMaterial.WOOD).get(), ModBlocks.ITEM_PIPES.get(PipeMaterial.BRONZE).get(), Blocks.BARREL);
        container(h, FULL).setItem(3, new ItemStack(Items.COBBLESTONE, 20));
        h.succeedWhen(() -> {
            h.assertTrue(container(h, EXTRACTOR.north()).isEmpty(), "it only hands things to pipes");
            h.assertTrue(container(h, TOP).countItem(Items.COBBLESTONE) == 20, "should arrive");
        });
    }

    /** Full at the other end: nothing comes back and nothing is lost. Nothing is taken without an actuator either. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void extractorPipesOnlyGiveToPipes(GameTestHelper h) {
        extractor(h, ModBlocks.ITEM_PIPES.get(PipeMaterial.WOOD).get(), ModBlocks.ITEM_PIPES.get(PipeMaterial.BRONZE).get(), Blocks.BARREL);
        for (int slot = 0; slot < 27; slot++) {
            container(h, TOP).setItem(slot, new ItemStack(Items.DIRT, 64));
        }
        container(h, FULL).setItem(0, new ItemStack(Items.COBBLESTONE, 64));
        container(h, FULL).setItem(1, new ItemStack(Items.COBBLESTONE, 64));
        int[] left = new int[1];
        h.runAfterDelay(250, () -> {
            int inside = Stream.of(EXTRACTOR, LINE).flatMap(p -> h.<ItemPipeBlockEntity>getBlockEntity(p).items().stream()).mapToInt(i -> i.stack().getCount()).sum();
            left[0] = container(h, FULL).countItem(Items.COBBLESTONE);
            h.assertTrue(left[0] > 0 && left[0] + inside == 128, "should stop when the pipes are full, " + left[0] + " left and " + inside + " inside");
            h.assertTrue(container(h, EXTRACTOR.north()).isEmpty(), "it only hands things to pipes");
            h.setBlock(ACTUATOR, Blocks.AIR);
            container(h, TOP).clearContent();
        });
        h.runAfterDelay(390, () -> {
            h.assertTrue(container(h, FULL).countItem(Items.COBBLESTONE) == left[0], "it takes nothing by itself");
            h.assertTrue(container(h, TOP).countItem(Items.COBBLESTONE) == 128 - left[0], "what was inside should arrive");
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void fluidExtractorPipesEmptyTanks(GameTestHelper h) {
        extractor(h, ModBlocks.FLUID_EXTRACTOR_PIPE.get(), ModBlocks.FLUID_PIPE.get(), ModBlocks.TANKS.get(TankMaterial.GLASS).get());
        TankBlockEntity from = h.getBlockEntity(FULL), to = h.getBlockEntity(TOP), beside = h.getBlockEntity(EXTRACTOR.north());
        from.tank.setFluid(new FluidStack(Fluids.WATER, 1700));
        h.onEachTick(() -> h.assertTrue(from.tank.getFluidAmount() + to.tank.getFluidAmount() == 1700 && beside.tank.isEmpty(), "nothing may be lost or go elsewhere"));
        h.succeedWhen(() -> h.assertTrue(to.tank.getFluidAmount() == 1700, "should move everything"));
    }

    /** It takes from one side only, never the one with the actuator or a pipe, and a wrench goes on to the next. When what stood there is gone, it finds another by itself. */
    @GameTest(template = EMPTY)
    public static void wrenchChoosesWhereAnExtractorTakes(GameTestHelper h) {
        for (Block extractor : new Block[] {ModBlocks.ITEM_PIPES.get(PipeMaterial.WOOD).get(), ModBlocks.FLUID_EXTRACTOR_PIPE.get()}) {
            boolean items = extractor instanceof ExtractorPipeBlock;
            extractor(h, extractor, items ? ModBlocks.ITEM_PIPES.get(PipeMaterial.BRONZE).get() : ModBlocks.FLUID_PIPE.get(), items ? Blocks.BARREL : ModBlocks.TANKS.get(TankMaterial.GLASS).get());
            BlockPos at = h.absolutePos(EXTRACTOR);
            List<Direction> seen = new ArrayList<>();
            for (int i = 0; i < 3; i++) {
                BlockState state = h.getBlockState(EXTRACTOR);
                seen.add(state.getValue(SourceSide.SIDE));
                h.getLevel().setBlockAndUpdate(at, ((WrenchItem.Turnable) extractor).turned(h.getLevel(), at, state));
            }
            h.assertTrue(seen.contains(Direction.WEST) && seen.contains(Direction.NORTH) && seen.get(0) == seen.get(2), "should go to and fro between the two, but " + seen);
            h.setBlock(EXTRACTOR.relative(seen.get(1)), Blocks.AIR);
            h.assertTrue(h.getBlockState(EXTRACTOR).getValue(SourceSide.SIDE) == seen.get(0), "finds the other one");
            h.setBlock(EXTRACTOR, Blocks.AIR);
        }
        h.succeed();
    }

    /** Without a pipe it goes straight into what else touches it, but not back into where it came from. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void extractorPipesFillWhatTheyTouch(GameTestHelper h) {
        BlockPos beside = EXTRACTOR.north();
        extractor(h, ModBlocks.ITEM_PIPES.get(PipeMaterial.WOOD).get(), Blocks.AIR, Blocks.BARREL);
        h.getLevel().setBlockAndUpdate(h.absolutePos(EXTRACTOR), h.getBlockState(EXTRACTOR).setValue(SourceSide.SIDE, Direction.WEST));
        container(h, FULL).setItem(0, new ItemStack(Items.COBBLESTONE, 40));
        h.succeedWhen(() -> h.assertTrue(container(h, beside).countItem(Items.COBBLESTONE) == 40, "should lie in the other one"));
    }

    /** Out of a tank right into a boiler, and the steam of a boiler right into a tank. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void fluidExtractorPipesServeBoilers(GameTestHelper h) {
        extractor(h, ModBlocks.FLUID_EXTRACTOR_PIPE.get(), Blocks.AIR, ModBlocks.TANKS.get(TankMaterial.GLASS).get());
        h.setBlock(EXTRACTOR.north(), ModBlocks.BOILER.get());
        h.getLevel().setBlockAndUpdate(h.absolutePos(EXTRACTOR), h.getBlockState(EXTRACTOR).setValue(SourceSide.SIDE, Direction.WEST));
        h.<TankBlockEntity>getBlockEntity(FULL).tank.setFluid(new FluidStack(Fluids.WATER, 3000));
        BoilerBlockEntity boiler = h.getBlockEntity(EXTRACTOR.north());
        h.startSequence().thenWaitUntil(() -> h.assertTrue(boiler.tank.getFluidAmount() == 3000, "should take the water, has " + boiler.tank.getFluidAmount())).thenExecute(() -> {
            var tag = boiler.saveWithoutMetadata(h.getLevel().registryAccess());
            tag.putInt("steam", BoilerBlockEntity.FULL);
            boiler.loadWithComponents(tag, h.getLevel().registryAccess());
            h.getLevel().setBlockAndUpdate(h.absolutePos(EXTRACTOR), h.getBlockState(EXTRACTOR).setValue(SourceSide.SIDE, Direction.NORTH));
        }).thenWaitUntil(() -> h.assertTrue(h.<TankBlockEntity>getBlockEntity(FULL).tank.getFluid().is(ModFluids.STEAM.get()), "and give its steam")).thenSucceed();
    }

    /** Two actuators don't take anything twice, and nothing is taken without somewhere to go. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void extractorPipesNeedAGoal(GameTestHelper h) {
        extractor(h, ModBlocks.ITEM_PIPES.get(PipeMaterial.WOOD).get(), Blocks.AIR, Blocks.BARREL);
        h.setBlock(EXTRACTOR.north(), Blocks.AIR);
        container(h, FULL).setItem(0, new ItemStack(Items.COBBLESTONE, 40));
        ActuatorBlockEntity actuator = h.getBlockEntity(ACTUATOR);
        h.runAfterDelay(60, () -> {
            h.assertTrue(container(h, FULL).countItem(Items.COBBLESTONE) == 40 && actuator.demand() == 0, "should take nothing without a pipe to lead on");
            h.assertTrue(actuator.problem() != null, "and say so");
            h.setBlock(EXTRACTOR.south(), ModBlocks.ACTUATOR.get().defaultBlockState().setValue(ActuatorBlock.FACING, Direction.NORTH));
            h.setBlock(LINE, ModBlocks.ITEM_PIPES.get(PipeMaterial.BRONZE).get());
            join(h, LINE, EXTRACTOR);
        });
        h.runAfterDelay(390, () -> {
            h.assertTrue(container(h, TOP).countItem(Items.COBBLESTONE) == 40, "exactly 40 should arrive");
            h.succeed();
        });
    }

    /** Two ender tanks of a colour are one: what doesn't fit has to stay where it is. */
    @GameTest(template = EMPTY)
    public static void theSameTankCountsOnce(GameTestHelper h) {
        BlockPos pipe = new BlockPos(3, 2, 3);
        h.setBlock(pipe.west(), ModBlocks.ENDER_TANK.get());
        h.setBlock(pipe.east(), ModBlocks.ENDER_TANK.get());
        h.setBlock(pipe, ModBlocks.FLUID_PIPE.get());
        join(h, pipe);
        ServerLevel level = h.getLevel();
        IFluidHandler shared = level.getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(pipe.west()), Direction.EAST);
        FluidStack before = shared.drain(Integer.MAX_VALUE, FluidAction.EXECUTE); // it belongs to the whole world
        int size = shared.getTankCapacity(0);
        shared.fill(new FluidStack(Fluids.WATER, size - 500), FluidAction.EXECUTE);
        IFluidHandler entrance = new FluidPipeBlock.Entrance(level, h.absolutePos(pipe), Direction.UP);
        int promised = entrance.fill(new FluidStack(Fluids.WATER, 1000), FluidAction.SIMULATE), taken = entrance.fill(new FluidStack(Fluids.WATER, 1000), FluidAction.EXECUTE);
        shared.drain(Integer.MAX_VALUE, FluidAction.EXECUTE);
        shared.fill(before, FluidAction.EXECUTE);
        h.assertTrue(promised == 500 && taken == 500, "should promise what it takes: " + promised + ", " + taken);
        h.succeed();
    }

    private static final BlockPos MIDDLE = new BlockPos(4, 2, 4);

    /** A pipe with a barrel at all four sides. */
    private static ItemPipeBlockEntity cross(GameTestHelper h, PipeMaterial material) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            h.setBlock(MIDDLE.relative(side), Blocks.BARREL);
        }
        BlockPos at = h.absolutePos(MIDDLE);
        h.getLevel().setBlockAndUpdate(at, Block.updateFromNeighbourShapes(ModBlocks.ITEM_PIPES.get(material).get().defaultBlockState(), h.getLevel(), at));
        return h.getBlockEntity(MIDDLE);
    }

    private static ItemStack put(ItemPipeBlockEntity pipe, Direction side, ItemStack stack) {
        IItemHandler entrance = pipe.entrance(side);
        return entrance.insertItem(0, stack, false);
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void ironPipesHaveOneWayOut(GameTestHelper h) {
        cross(h, PipeMaterial.IRON);
        h.setBlock(MIDDLE, h.getBlockState(MIDDLE).setValue(OneWayPipeBlock.OUT, Direction.EAST));
        ItemPipeBlockEntity pipe = h.getBlockEntity(MIDDLE);
        h.assertTrue(put(pipe, Direction.EAST, new ItemStack(Items.COBBLESTONE)).getCount() == 1, "nothing goes in where it goes out");
        for (Direction side : new Direction[] {Direction.WEST, Direction.NORTH, Direction.UP}) {
            h.assertTrue(put(pipe, side, new ItemStack(Items.COBBLESTONE, 5)).isEmpty(), "should go in at the " + side);
        }
        h.succeedWhen(() -> h.assertTrue(container(h, MIDDLE.east()).countItem(Items.COBBLESTONE) == 15, "all of it should go east"));
    }

    /** Cobblestone north, coal north and south, the rest where no row is filled. A full goal doesn't send things elsewhere. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void diamondPipesSort(GameTestHelper h) {
        SortingPipeBlockEntity pipe = (SortingPipeBlockEntity) cross(h, PipeMaterial.DIAMOND);
        int north = Direction.NORTH.ordinal() * SidePictures.PER_SIDE, south = Direction.SOUTH.ordinal() * SidePictures.PER_SIDE;
        pipe.wanted.setItem(north + 3, new ItemStack(Items.COBBLESTONE));
        pipe.wanted.setItem(south, new ItemStack(Items.COAL));
        pipe.loadWithComponents(pipe.saveWithoutMetadata(h.getLevel().registryAccess()), h.getLevel().registryAccess()); // it must remember
        for (int i = 0; i < 2; i++) {
            put(pipe, Direction.UP, new ItemStack(Items.COBBLESTONE, 7));
            put(pipe, Direction.UP, new ItemStack(Items.COAL, 5));
            put(pipe, Direction.UP, new ItemStack(Items.DIRT, 3));
        }
        h.runAfterDelay(60, () -> {
            h.assertTrue(container(h, MIDDLE.north()).countItem(Items.COBBLESTONE) == 14, "cobblestone goes north");
            h.assertTrue(container(h, MIDDLE.south()).countItem(Items.COAL) == 10, "coal goes south");
            h.assertTrue(container(h, MIDDLE.east()).countItem(Items.DIRT) + container(h, MIDDLE.west()).countItem(Items.DIRT) == 6, "dirt goes to the others");
            for (int slot = 0; slot < 27; slot++) {
                container(h, MIDDLE.north()).setItem(slot, new ItemStack(Items.DIRT, 64));
            }
            put(pipe, Direction.UP, new ItemStack(Items.COBBLESTONE, 9));
        });
        h.runAfterDelay(120, () -> {
            h.assertTrue(pipe.items().size() == 1, "should wait for its own goal");
            h.assertTrue(pipe.getUpdateTag(h.getLevel().registryAccess()).size() == 1, "clients only need the items");
            h.succeed();
        });
    }

    /** The own picture first, then the more special kind, and what fits no card goes where no pictures are. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void sortingCardsStandForKinds(GameTestHelper h) {
        SortingPipeBlockEntity pipe = (SortingPipeBlockEntity) cross(h, PipeMaterial.DIAMOND);
        int north = Direction.NORTH.ordinal() * SidePictures.PER_SIDE, south = Direction.SOUTH.ordinal() * SidePictures.PER_SIDE, east = Direction.EAST.ordinal() * SidePictures.PER_SIDE;
        pipe.wanted.setItem(north, card(Kind.GEAR));
        pipe.wanted.setItem(south, card(Kind.ENCHANTED));
        pipe.wanted.setItem(east, new ItemStack(Items.IRON_AXE));
        pipe.loadWithComponents(pipe.saveWithoutMetadata(h.getLevel().registryAccess()), h.getLevel().registryAccess());
        ItemStack enchanted = new ItemStack(Items.IRON_SWORD);
        enchanted.enchant(h.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.LOOTING), 1);
        for (ItemStack stack : new ItemStack[] {enchanted, new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_AXE), new ItemStack(Items.DIRT)}) {
            put(pipe, Direction.UP, stack);
        }
        h.runAfterDelay(60, () -> {
            h.assertTrue(container(h, MIDDLE.south()).getItem(0).isEnchanted(), "enchanted ones south");
            h.assertTrue(container(h, MIDDLE.north()).countItem(Items.IRON_SWORD) == 1 && !container(h, MIDDLE.north()).getItem(0).isEnchanted(), "other gear north");
            h.assertTrue(container(h, MIDDLE.east()).countItem(Items.IRON_AXE) == 1, "its own picture is stronger");
            h.assertTrue(container(h, MIDDLE.west()).countItem(Items.DIRT) == 1, "the rest west");
            h.succeed();
        });
    }

    private static ItemStack card(Kind kind) {
        ItemStack card = new ItemStack(ModItems.SORTING_CARD.get());
        card.set(ModDataComponents.KIND, kind);
        return card;
    }

    @GameTest(template = EMPTY)
    public static void kindsOfThings(GameTestHelper h) {
        ItemStack worn = new ItemStack(Items.BOW);
        worn.setDamageValue(3);
        Map<Kind, ItemStack> of = Map.of(Kind.WORN, worn, Kind.GEAR, new ItemStack(Items.IRON_HELMET), Kind.ORES, new ItemStack(Items.RAW_IRON), Kind.METALS, new ItemStack(ModItems.STEEL_INGOT.get()),
                Kind.FOOD, new ItemStack(Items.BREAD), Kind.PLANTS, new ItemStack(Items.WHEAT_SEEDS), Kind.FUEL, new ItemStack(ModItems.COKE.get()), Kind.BLOCKS, new ItemStack(Items.STONE));
        of.forEach((kind, stack) -> h.assertTrue(SortingCardItem.stands(card(kind), stack) && !SortingCardItem.stands(card(kind), ItemStack.EMPTY), stack + " should be " + kind));
        h.assertTrue(!Kind.WORN.has(new ItemStack(Items.BOW)) && !Kind.ENCHANTED.has(worn) && !Kind.FOOD.has(worn), "a plain bow");
        h.assertTrue(SortingCardItem.stands(new ItemStack(Items.BOW), worn) && !SortingCardItem.stands(new ItemStack(Items.BOW), new ItemStack(Items.STICK)), "other pictures as before");
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, card(Kind.BLOCKS));
        player.getMainHandItem().use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertTrue(SortingCardItem.kind(player.getMainHandItem()) == Kind.ENCHANTED, "round to the first");
        player.setShiftKeyDown(true);
        player.getMainHandItem().use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertTrue(SortingCardItem.kind(player.getMainHandItem()) == Kind.BLOCKS, "and back");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void stoneAndBronzeStayApart(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        PipeMaterial[] row = {PipeMaterial.STONE, PipeMaterial.BRONZE, PipeMaterial.GOLD, PipeMaterial.STONE, PipeMaterial.STONE};
        for (int i = 0; i < row.length; i++) {
            BlockPos at = h.absolutePos(SOURCE.east(i));
            level.setBlockAndUpdate(at, Block.updateFromNeighbourShapes(ModBlocks.ITEM_PIPES.get(row[i]).get().defaultBlockState(), level, at));
        }
        boolean[] joined = {false, true, true, true};
        for (int i = 0; i < joined.length; i++) {
            h.assertBlockProperty(SOURCE.east(i), ItemPipeBlock.EAST, joined[i]);
            h.assertBlockProperty(SOURCE.east(i + 1), ItemPipeBlock.WEST, joined[i]);
        }
        h.succeed();
    }

    /** The screen only keeps pictures: the item stays in the player's hand. */
    @GameTest(template = EMPTY)
    public static void sortingScreenTakesNothing(GameTestHelper h) {
        SortingPipeBlockEntity pipe = (SortingPipeBlockEntity) cross(h, PipeMaterial.DIAMOND);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        SortingPipeMenu menu = (SortingPipeMenu) pipe.createMenu(1, player.getInventory(), player);
        menu.setCarried(new ItemStack(Items.COAL, 12));
        menu.clicked(4, 0, ClickType.PICKUP, player);
        h.assertTrue(menu.getCarried().getCount() == 12 && pipe.wanted.getItem(4).is(Items.COAL), "should copy it");
        menu.setCarried(ItemStack.EMPTY);
        for (ClickType type : new ClickType[] {ClickType.SWAP, ClickType.THROW, ClickType.PICKUP_ALL, ClickType.CLONE}) {
            menu.clicked(4, 0, type, player);
        }
        h.assertTrue(menu.getCarried().isEmpty() && player.getInventory().isEmpty() && pipe.wanted.getItem(4).is(Items.COAL), "nothing may come out");
        menu.clicked(4, 0, ClickType.PICKUP, player);
        h.assertTrue(menu.getCarried().isEmpty() && pipe.wanted.isEmpty(), "an empty hand clears it");
        h.succeed();
    }

    /** Stacks and single items, and a full side gets nothing while the others get its share. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void tinPipesShareEvenly(GameTestHelper h) {
        ItemPipeBlockEntity pipe = cross(h, PipeMaterial.TIN);
        put(pipe, Direction.UP, new ItemStack(Items.APPLE, 41));
        for (int i = 0; i < 3; i++) {
            put(pipe, Direction.UP, new ItemStack(Items.APPLE));
        }
        h.startSequence().thenWaitUntil(() -> h.assertTrue(pipe.items().isEmpty(), "all gone")).thenExecute(() -> {
            Direction.Plane.HORIZONTAL.forEach(side -> h.assertTrue(apples(h, side) == 11, side + " got " + apples(h, side)));
            for (int slot = 0; slot < 27; slot++) {
                container(h, MIDDLE.north()).setItem(slot, new ItemStack(Items.DIRT, 64));
            }
            put(pipe, Direction.UP, new ItemStack(Items.APPLE, 15));
        }).thenWaitUntil(() -> h.assertTrue(pipe.items().isEmpty(), "all gone")).thenExecute(() -> {
            for (Direction side : new Direction[] {Direction.EAST, Direction.SOUTH, Direction.WEST}) {
                h.assertTrue(apples(h, side) == 16, side + " got " + apples(h, side));
            }
        }).thenSucceed();
    }

    private static int apples(GameTestHelper h, Direction side) {
        return container(h, MIDDLE.relative(side)).countItem(Items.APPLE);
    }

    private static ItemEntity drop(GameTestHelper h, Vec3 at, ItemStack stack) {
        Vec3 there = h.absoluteVec(at);
        ItemEntity item = new ItemEntity(h.getLevel(), there.x, there.y, there.z, stack, 0, 0, 0);
        h.getLevel().addFreshEntity(item);
        return item;
    }

    /** By itself only what is next to it, driven also what is further away. What has nowhere to go stays on the ground, and nothing is lost or doubled. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void obsidianPipesPickUp(GameTestHelper h) {
        h.setBlock(MIDDLE.below(), Blocks.HOPPER);
        HopperBlockEntity hopper = h.getBlockEntity(MIDDLE.below());
        for (int i = 1; i < 5; i++) {
            hopper.setItem(i, new ItemStack(Items.STICK, 64));
        }
        hopper.setItem(0, new ItemStack(Items.COBBLESTONE, 54));
        BlockPos at = h.absolutePos(MIDDLE);
        h.getLevel().setBlockAndUpdate(at, Block.updateFromNeighbourShapes(ModBlocks.ITEM_PIPES.get(PipeMaterial.OBSIDIAN).get().defaultBlockState(), h.getLevel(), at));
        ObsidianPipeBlockEntity pipe = h.getBlockEntity(MIDDLE);
        Vec3 middle = Vec3.atCenterOf(MIDDLE);
        ItemEntity near = drop(h, middle.add(1, 0, 0), new ItemStack(Items.COBBLESTONE, 30)), other = drop(h, middle.add(0, 0, 1), new ItemStack(Items.DIRT, 3));
        ItemEntity far = drop(h, middle.add(3, 0, 0), new ItemStack(Items.STICK, 9));
        for (ItemEntity item : List.of(near, other, far)) {
            item.setNoGravity(true);
        }
        h.runAfterDelay(60, () -> {
            h.assertTrue(!near.isAlive() && hopper.getItem(0).getCount() == 64 && pipe.items().stream().mapToInt(i -> i.stack().getCount()).sum() == 20, "10 fit in, and the rest waits in the pipe");
            h.assertTrue(other.isAlive() && far.isAlive() && far.getItem().getCount() == 9, "no room for dirt, and the sticks are too far away");
            hopper.setItem(0, ItemStack.EMPTY);
            hopper.setItem(1, ItemStack.EMPTY);
            hopper.setItem(2, ItemStack.EMPTY); // for cobblestone, dirt and sticks
        });
        h.runAfterDelay(100, () -> {
            h.assertFalse(other.isAlive(), "there is room now");
            h.assertTrue(pipe.extract(h.getLevel(), 0, true) && far.getItem().getCount() == 9, "only asking");
            h.assertTrue(pipe.extract(h.getLevel(), 0, false) && far.getItem().getCount() == 9 - ActuatorBlockEntity.ITEMS, "one stroke, left " + far.getItem().getCount());
        });
        h.runAfterDelay(140, () -> {
            int sticks = 0;
            for (int i = 0; i < hopper.getContainerSize(); i++) {
                sticks += hopper.getItem(i).is(Items.STICK) ? hopper.getItem(i).getCount() : 0;
            }
            h.assertTrue(sticks == 2 * 64 + ActuatorBlockEntity.ITEMS && hopper.countItem(Items.COBBLESTONE) == 20 && hopper.countItem(Items.DIRT) == 3, "all of it arrived, sticks: " + sticks);
            h.succeed();
        });
    }

    /** Alone it would only fill up. */
    @GameTest(template = EMPTY)
    public static void lonelyObsidianPipeLeavesThings(GameTestHelper h) {
        h.setBlock(MIDDLE, ModBlocks.ITEM_PIPES.get(PipeMaterial.OBSIDIAN).get());
        ItemEntity item = drop(h, Vec3.atCenterOf(MIDDLE).add(1, 0, 0), new ItemStack(Items.COBBLESTONE, 30));
        item.setNoGravity(true);
        h.runAfterDelay(30, () -> {
            h.assertTrue(item.isAlive() && h.<ObsidianPipeBlockEntity>getBlockEntity(MIDDLE).problem(h.getLevel()) != null, "nowhere to go");
            h.succeed();
        });
    }

    /** On while something passes, off afterwards, and on for good when it can't go on. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void redstonePipesTellWhatPasses(GameTestHelper h) {
        ItemPipeBlockEntity pipe = cross(h, PipeMaterial.REDSTONE);
        BlockPos lamp = MIDDLE.above();
        h.setBlock(lamp, Blocks.REDSTONE_LAMP);
        h.runAfterDelay(5, () -> {
            h.assertBlockProperty(lamp, BlockStateProperties.LIT, false);
            put(pipe, Direction.WEST, new ItemStack(Items.COBBLESTONE, 5));
        });
        h.runAfterDelay(8, () -> h.assertBlockProperty(lamp, BlockStateProperties.LIT, true));
        h.runAfterDelay(40, () -> {
            h.assertBlockProperty(lamp, BlockStateProperties.LIT, false);
            h.assertTrue(h.getBlockEntity(MIDDLE) == pipe, "the same pipe");
            for (Direction side : Direction.Plane.HORIZONTAL) {
                for (int slot = 0; slot < 27; slot++) {
                    container(h, MIDDLE.relative(side)).setItem(slot, new ItemStack(Items.DIRT, 64));
                }
            }
            put(pipe, Direction.WEST, new ItemStack(Items.COBBLESTONE, 5));
        });
        h.runAfterDelay(100, () -> {
            h.assertBlockProperty(lamp, BlockStateProperties.LIT, true);
            h.succeed();
        });
    }

    /** Coal and whatever the card stands for, nothing else, and it remembers. Without pictures it takes all. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void choosingPipesTakeOnlyThat(GameTestHelper h) {
        h.setBlock(SOURCE, Blocks.BARREL);
        h.setBlock(SOURCE.east(2), ModBlocks.ITEM_PIPES.get(PipeMaterial.BRONZE).get());
        h.setBlock(SOURCE.east(3), Blocks.BARREL);
        for (int i = 2; i > 0; i--) {
            BlockPos at = h.absolutePos(SOURCE.east(i));
            BlockState pipe = i == 1 ? ModBlocks.ITEM_PIPES.get(PipeMaterial.CHOOSING).get().defaultBlockState() : h.getLevel().getBlockState(at);
            h.getLevel().setBlockAndUpdate(at, Block.updateFromNeighbourShapes(pipe, h.getLevel(), at));
        }
        ChoosingPipeBlockEntity pipe = h.getBlockEntity(SOURCE.east());
        container(h, SOURCE).setItem(0, new ItemStack(Items.COBBLESTONE, 10));
        container(h, SOURCE).setItem(1, new ItemStack(Items.COAL, 3));
        container(h, SOURCE).setItem(2, new ItemStack(Items.IRON_AXE));
        pipe.wanted.setStackInSlot(4, new ItemStack(Items.COAL));
        pipe.wanted.setStackInSlot(8, card(Kind.GEAR));
        pipe.loadWithComponents(pipe.saveWithoutMetadata(h.getLevel().registryAccess()), h.getLevel().registryAccess());
        h.assertTrue(pipe.extract(h.getLevel(), 0, false), "should take the coal and the axe");
        h.assertFalse(pipe.extract(h.getLevel(), 0, false), "and nothing after that");
        h.assertTrue(container(h, SOURCE).countItem(Items.COBBLESTONE) == 10 && container(h, SOURCE).countItem(Items.COAL) == 0 && container(h, SOURCE).countItem(Items.IRON_AXE) == 0, "only the cobblestone stays");
        h.runAfterDelay(60, () -> {
            h.assertTrue(container(h, SOURCE.east(3)).countItem(Items.COAL) == 3 && container(h, SOURCE.east(3)).countItem(Items.IRON_AXE) == 1, "arrived");
            pipe.wanted.setStackInSlot(4, ItemStack.EMPTY);
            pipe.wanted.setStackInSlot(8, ItemStack.EMPTY);
            h.assertTrue(pipe.extract(h.getLevel(), 0, false) && container(h, SOURCE).countItem(Items.COBBLESTONE) == 10 - ActuatorBlockEntity.ITEMS, "takes everything now");
            h.succeed();
        });
    }
}
