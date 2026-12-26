package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.fluid.TankBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.content.steam.BoilerBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class FluidPipeTests {
    private static final String EMPTY = "empty";
    /** A row of pipes along x. */
    private static final BlockPos FIRST = new BlockPos(1, 2, 2);

    private FluidPipeTests() {}

    /** Placed as a player does: it connects to what is there, and what is there to it. */
    private static void place(GameTestHelper h, BlockPos pos, Block block) {
        BlockPos at = h.absolutePos(pos);
        ServerLevel level = h.getLevel();
        level.setBlockAndUpdate(at, Block.updateFromNeighbourShapes(block.defaultBlockState(), level, at));
    }

    private static void row(GameTestHelper h, int length) {
        for (int i = 0; i < length; i++) {
            place(h, FIRST.east(i), ModBlocks.TITANIUM_FLUID_PIPE.get());
        }
    }

    private static TankBlockEntity tank(GameTestHelper h, BlockPos pos) {
        place(h, pos, ModBlocks.TANKS.get(TankMaterial.GLASS).get());
        return h.getBlockEntity(pos);
    }

    /** From below the first pipe, into a line that is full already. */
    private static int push(GameTestHelper h, Fluid fluid, int amount, FluidAction action) {
        h.forEveryBlockInStructure(pos -> {
            if (h.getBlockState(pos).getBlock() instanceof FluidPipeBlock) {
                h.<FluidPipeBlockEntity>getBlockEntity(pos).show(h.getLevel(), new FluidStack(fluid, 1));
            }
        });
        return pour(h, fluid, amount, action);
    }

    private static int pour(GameTestHelper h, Fluid fluid, int amount, FluidAction action) {
        IFluidHandler pipe = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(FIRST), Direction.DOWN);
        return pipe.fill(new FluidStack(fluid, amount), action);
    }

    @GameTest(template = EMPTY)
    public static void fluidPipesShareEvenly(GameTestHelper h) {
        row(h, 4);
        TankBlockEntity a = tank(h, FIRST.above()), b = tank(h, FIRST.east(4)), c = tank(h, FIRST.east(2).north());
        h.assertTrue(push(h, Fluids.WATER, 900, FluidAction.SIMULATE) == 900 && a.tank.isEmpty(), "only asking must not move anything");
        h.assertTrue(push(h, Fluids.WATER, 900, FluidAction.EXECUTE) == 900, "should take it all");
        h.assertTrue(a.tank.getFluidAmount() == 300 && b.tank.getFluidAmount() == 300 && c.tank.getFluidAmount() == 300, "should share evenly");
        a.tank.fill(new FluidStack(Fluids.WATER, 1_000_000), FluidAction.EXECUTE);
        c.tank.setFluid(new FluidStack(Fluids.LAVA, 1000));
        h.assertTrue(push(h, Fluids.WATER, 900, FluidAction.EXECUTE) == 900 && b.tank.getFluidAmount() == 1200, "all of it should go where there is room");
        h.assertTrue(push(h, Fluids.WATER, 1_000_000, FluidAction.EXECUTE) == 14800, "should tell how much really fitted");
        h.assertTrue(push(h, Fluids.WATER, 1000, FluidAction.EXECUTE) == 0, "should take nothing when all are full");
        h.succeed();
    }

    /** The first of it needs a while to the other end. The pipes show how far it is, and some time after the last of it they are empty. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void fluidsTakeTimeToTravel(GameTestHelper h) {
        int ticks = FluidPipeMaterial.STONE.ticks;
        for (int i = 0; i < 4; i++) {
            place(h, FIRST.east(i), ModBlocks.STONE_FLUID_PIPE.get());
        }
        TankBlockEntity near = tank(h, FIRST.above()), far = tank(h, FIRST.east(4));
        h.assertTrue(pour(h, Fluids.WATER, 20, FluidAction.SIMULATE) == 20, "there at once where it goes in");
        h.assertTrue(FluidNetworks.isFilling(h.getLevel(), h.absolutePos(FIRST)), "still on its way to the other end");
        h.runAfterDelay(3 * ticks - 2, () -> {
            h.assertTrue(pour(h, Fluids.WATER, 100, FluidAction.EXECUTE) == 100 && near.tank.getFluidAmount() == 100 && far.tank.isEmpty(), "not there yet");
            h.assertTrue(shown(h, 1).is(Fluids.WATER) && shown(h, 3).isEmpty(), "should be seen up to there");
        });
        h.runAfterDelay(3 * ticks + 2, () -> {
            h.assertTrue(pour(h, Fluids.WATER, 100, FluidAction.EXECUTE) == 100 && far.tank.getFluidAmount() == 50 && shown(h, 3).is(Fluids.WATER), "there");
            h.assertFalse(FluidNetworks.isFilling(h.getLevel(), h.absolutePos(FIRST)), "everywhere now");
            place(h, FIRST.east(3).above(), ModBlocks.STONE_FLUID_PIPE.get());
            h.assertTrue(pour(h, Fluids.WATER, 100, FluidAction.EXECUTE) == 100 && far.tank.getFluidAmount() == 100, "a line that is wet stays so when one more pipe is put on it");
        });
        h.runAfterDelay(100, () -> h.assertTrue(shown(h, 0).is(Fluids.WATER), "for a while"));
        h.runAfterDelay(390, () -> {
            for (int i = 0; i < 4; i++) {
                h.assertTrue(shown(h, i).isEmpty(), "should be empty again");
            }
            pour(h, Fluids.WATER, 100, FluidAction.EXECUTE);
            h.assertTrue(far.tank.getFluidAmount() == 100, "and has to run through again");
            h.succeed();
        });
    }

    private static FluidStack shown(GameTestHelper h, int pipe) {
        return h.<FluidPipeBlockEntity>getBlockEntity(FIRST.east(pipe)).shown();
    }

    /** One tank at two pipes is still one tank, and the pipes notice what is built and broken. */
    @GameTest(template = EMPTY)
    public static void fluidPipesNoticeChanges(GameTestHelper h) {
        row(h, 3);
        place(h, FIRST.above(), ModBlocks.TITANIUM_FLUID_PIPE.get());
        TankBlockEntity tank = tank(h, FIRST.above().east());
        h.assertTrue(push(h, Fluids.WATER, 1_000_000, FluidAction.SIMULATE) == 16000, "should count the tank once");
        push(h, Fluids.WATER, 1000, FluidAction.EXECUTE);
        h.assertTrue(tank.tank.getFluidAmount() == 1000, "should arrive");
        h.destroyBlock(FIRST.above().east());
        h.assertTrue(push(h, Fluids.WATER, 1000, FluidAction.EXECUTE) == 0, "the tank is gone");
        tank = tank(h, FIRST.east(3));
        h.destroyBlock(FIRST.east());
        h.assertTrue(push(h, Fluids.WATER, 1000, FluidAction.EXECUTE) == 0, "the row is broken");
        place(h, FIRST.east(), ModBlocks.TITANIUM_FLUID_PIPE.get());
        h.assertTrue(push(h, Fluids.WATER, 1000, FluidAction.EXECUTE) == 1000 && tank.tank.getFluidAmount() == 1000, "the row is whole again");
        BlockState lonely = h.getBlockState(FIRST.east());
        h.assertTrue(lonely.getValue(FluidPipeBlock.EAST) && !lonely.getValue(FluidPipeBlock.NORTH), "arms only where something is");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void machinesComeBeforeTanks(GameTestHelper h) {
        row(h, 3);
        TankBlockEntity tank = tank(h, FIRST.above());
        place(h, FIRST.east(3), ModBlocks.BOILER.get());
        BoilerBlockEntity boiler = h.getBlockEntity(FIRST.east(3));
        push(h, Fluids.WATER, 3000, FluidAction.EXECUTE);
        h.assertTrue(boiler.tank.getFluidAmount() == 3000 && tank.tank.isEmpty(), "the boiler should be served first");
        h.assertTrue(push(h, Fluids.WATER, 3000, FluidAction.EXECUTE) == 3000 && tank.tank.getFluidAmount() == 2000, "the tank should get the rest");
        h.succeed();
    }

    /** One way, and by hand and by redstone. Pipes connect to both of its ends. */
    @GameTest(template = EMPTY)
    public static void valveLetsThroughOneWay(GameTestHelper h) {
        row(h, 2);
        BlockPos at = FIRST.east(2), behind = at.east();
        h.setBlock(at, ModBlocks.FLUID_VALVE.get().defaultBlockState().setValue(FluidValveBlock.FACING, Direction.EAST));
        place(h, behind, ModBlocks.TITANIUM_FLUID_PIPE.get());
        TankBlockEntity tank = tank(h, behind.above());
        h.assertTrue(PipeShapeBlock.isConnected(h.getBlockState(behind), Direction.WEST) && PipeShapeBlock.isConnected(h.getBlockState(at.west()), Direction.EAST), "connected");
        h.assertTrue(push(h, Fluids.WATER, 1000, FluidAction.SIMULATE) == 1000 && push(h, Fluids.WATER, 1000, FluidAction.EXECUTE) == 1000 && tank.tank.getFluidAmount() == 1000, "through");
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        h.useBlock(at, player);
        h.assertTrue(push(h, Fluids.WATER, 1000, FluidAction.EXECUTE) == 0, "shut by hand");
        h.setBlock(at.above(), Blocks.REDSTONE_BLOCK);
        h.assertTrue(push(h, Fluids.WATER, 1000, FluidAction.EXECUTE) == 1000, "a signal opens it again");
        h.useBlock(at, player);
        h.assertTrue(push(h, Fluids.WATER, 1000, FluidAction.EXECUTE) == 0, "or shuts an open one");
        h.setBlock(at.above(), Blocks.AIR);
        TankBlockEntity before = tank(h, FIRST.above());
        IFluidHandler back = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(behind), Direction.EAST);
        h.assertTrue(back.fill(new FluidStack(Fluids.WATER, 1000), FluidAction.EXECUTE) == 1000 && before.tank.isEmpty(), "nothing goes back");
        h.succeed();
    }

    /** What is behind an overflow valve comes last. A boiler that keeps its steam out of tanks does so through a valve as well. */
    @GameTest(template = EMPTY)
    public static void overflowComesLast(GameTestHelper h) {
        row(h, 2);
        BlockPos at = FIRST.east(2);
        TankBlockEntity first = tank(h, FIRST.above());
        h.setBlock(at, ModBlocks.FLUID_VALVE.get().defaultBlockState().setValue(FluidValveBlock.FACING, Direction.EAST).setValue(FluidValveBlock.OVERFLOW, true));
        TankBlockEntity last = tank(h, at.east());
        int room = first.tank.getCapacity();
        h.assertTrue(push(h, Fluids.WATER, room, FluidAction.EXECUTE) == room && last.tank.isEmpty(), "the other tank first");
        IFluidHandler line = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(FIRST), Direction.WEST);
        h.assertTrue(((FluidPassage) line).fill(new FluidStack(Fluids.WATER, 500), FluidAction.EXECUTE, false) == 0, "no storage behind it either");
        h.assertTrue(push(h, Fluids.WATER, 500, FluidAction.EXECUTE) == 500 && last.tank.getFluidAmount() == 500, "then the rest");
        h.succeed();
    }

    private static IFluidHandler entrance(GameTestHelper h, BlockPos pipe, Direction side) {
        return h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(pipe), side);
    }

    /** What nobody used is kept for a second, for pumps that push now and then, and no more. One pipe of bronze makes a line of bronze. */
    @GameTest(template = EMPTY)
    public static void weakestFluidPipeDecides(GameTestHelper h) {
        int bronze = FluidPipeMaterial.BRONZE.flow, gold = FluidPipeMaterial.GOLD.flow;
        for (int i = 0; i < 3; i++) {
            place(h, FIRST.east(i), ModBlocks.GOLDEN_FLUID_PIPE.get());
        }
        TankBlockEntity tank = tank(h, FIRST.east(3));
        h.assertTrue(push(h, Fluids.WATER, 100_000, FluidAction.SIMULATE) == 20 * gold && push(h, Fluids.WATER, 100_000, FluidAction.EXECUTE) == 20 * gold, "a second of gold");
        h.assertTrue(push(h, Fluids.WATER, 100, FluidAction.EXECUTE) == 0, "no more in the same tick");
        place(h, FIRST.east(), ModBlocks.FLUID_PIPE.get());
        push(h, Fluids.WATER, 100_000, FluidAction.EXECUTE);
        tank.tank.setFluid(FluidStack.EMPTY);
        int[] ticks = {0};
        h.onEachTick(() -> {
            if (ticks[0] < 40) {
                ticks[0]++;
                push(h, Fluids.WATER, 1000, FluidAction.EXECUTE);
            }
        });
        h.runAfterDelay(45, () -> {
            int got = tank.tank.getFluidAmount();
            h.assertTrue(got >= 39 * bronze && got <= 41 * bronze, "40 ticks of bronze are " + 40 * bronze + ", got " + got);
            h.succeed();
        });
    }

    @GameTest(template = EMPTY)
    public static void stoneFluidPipesKeepToThemselves(GameTestHelper h) {
        place(h, FIRST, ModBlocks.STONE_FLUID_PIPE.get());
        place(h, FIRST.east(), ModBlocks.FLUID_PIPE.get());
        h.assertFalse(PipeShapeBlock.isConnected(h.getBlockState(FIRST), Direction.EAST) || PipeShapeBlock.isConnected(h.getBlockState(FIRST.east()), Direction.WEST), "stone and bronze stay apart");
        place(h, FIRST.above(), ModBlocks.GOLDEN_FLUID_PIPE.get());
        place(h, FIRST.above().east(), ModBlocks.FLUID_EXTRACTOR_PIPE.get());
        h.assertTrue(PipeShapeBlock.isConnected(h.getBlockState(FIRST), Direction.UP) && PipeShapeBlock.isConnected(h.getBlockState(FIRST.east()), Direction.UP), "but both go with gold and with wood");
        h.succeed();
    }

    /** Water has a side of its own, lava goes where nothing is chosen, nothing goes back, and a full side holds up only its own fluid. */
    @GameTest(template = EMPTY)
    public static void diamondFluidPipeSorts(GameTestHelper h) {
        place(h, FIRST, ModBlocks.GOLDEN_FLUID_PIPE.get());
        BlockPos at = FIRST.east();
        TankBlockEntity right = tank(h, at.east()), up = tank(h, at.above());
        place(h, at, ModBlocks.SORTING_FLUID_PIPE.get());
        SortingFluidPipeBlockEntity pipe = h.getBlockEntity(at);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        SortingPipeMenu menu = (SortingPipeMenu) pipe.createMenu(1, player.getInventory(), player);
        int east = Direction.EAST.ordinal() * SidePictures.PER_SIDE;
        menu.setCarried(new ItemStack(Items.STONE));
        menu.clicked(east, 0, ClickType.PICKUP, player);
        h.assertTrue(pipe.wanted.getItem(east).isEmpty(), "a stone holds no fluid");
        menu.setCarried(new ItemStack(Items.WATER_BUCKET));
        menu.clicked(east, 0, ClickType.PICKUP, player);
        h.assertTrue(pipe.wanted.getItem(east).is(Items.WATER_BUCKET) && menu.getCarried().is(Items.WATER_BUCKET), "only a picture of it");
        h.assertTrue(push(h, Fluids.WATER, 1000, FluidAction.EXECUTE) == 1000 && right.tank.getFluidAmount() == 1000 && up.tank.isEmpty(), "water to the right");
        h.assertTrue(push(h, Fluids.LAVA, 1000, FluidAction.EXECUTE) == 1000 && up.tank.getFluid().is(Fluids.LAVA) && up.tank.getFluidAmount() == 1000, "lava anywhere else");
        right.tank.setFluid(new FluidStack(Fluids.WATER, right.tank.getCapacity()));
        h.assertTrue(push(h, Fluids.WATER, 500, FluidAction.EXECUTE) == 0 && push(h, Fluids.LAVA, 500, FluidAction.EXECUTE) == 500, "only the water has to wait");
        h.assertTrue(entrance(h, at, Direction.UP).fill(new FluidStack(Fluids.LAVA, 100), FluidAction.EXECUTE) == 0, "never back to where it came from");
        CompoundTag saved = pipe.saveWithoutMetadata(h.getLevel().registryAccess());
        h.destroyBlock(at);
        place(h, at, ModBlocks.SORTING_FLUID_PIPE.get());
        h.getBlockEntity(at).loadWithComponents(saved, h.getLevel().registryAccess());
        h.assertTrue(push(h, Fluids.WATER, 100, FluidAction.EXECUTE) == 0, "remembers it after loading");
        h.succeed();
    }

    /** Two of them in a ring of pipes: it ends, and nothing is made or lost. */
    @GameTest(template = EMPTY)
    public static void diamondFluidPipesInARing(GameTestHelper h) {
        for (BlockPos pos : List.of(FIRST, FIRST.south(), FIRST.east(2), FIRST.east(2).south())) {
            place(h, pos, ModBlocks.GOLDEN_FLUID_PIPE.get());
        }
        TankBlockEntity tank = tank(h, FIRST.east(3));
        place(h, FIRST.east(), ModBlocks.SORTING_FLUID_PIPE.get());
        place(h, FIRST.east().south(), ModBlocks.SORTING_FLUID_PIPE.get());
        int taken = push(h, Fluids.WATER, 900, FluidAction.EXECUTE);
        h.assertTrue(taken == 900 && tank.tank.getFluidAmount() == 900, "took " + taken + ", and there are " + tank.tank.getFluidAmount());
        h.succeed();
    }

    /** An extractor pipe right at a diamond one, without a line between them. */
    @GameTest(template = EMPTY)
    public static void extractorIntoDiamondFluidPipe(GameTestHelper h) {
        TankBlockEntity from = tank(h, FIRST), to = tank(h, FIRST.east(3));
        from.tank.setFluid(new FluidStack(Fluids.WATER, 5000));
        place(h, FIRST.east(), ModBlocks.FLUID_EXTRACTOR_PIPE.get());
        place(h, FIRST.east(2), ModBlocks.SORTING_FLUID_PIPE.get());
        FluidExtractorPipeBlockEntity extractor = h.getBlockEntity(FIRST.east());
        h.assertTrue(extractor.problem(h.getLevel()) == null && extractor.extract(h.getLevel(), 0, false), "should work");
        h.assertTrue(to.tank.getFluidAmount() == ActuatorBlockEntity.MB && from.tank.getFluidAmount() == 5000 - ActuatorBlockEntity.MB, "one stroke, got " + to.tank.getFluidAmount());
        h.succeed();
    }
}
