package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.content.fluid.TankBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.content.oil.RefiningBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyHatchBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class MixingTankTests {
    private static final String EMPTY = "empty";
    private static final BlockPos AT = new BlockPos(3, 1, 2);

    private MixingTankTests() {}

    private static MixingTankBlockEntity build(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.MIXING_TANK.get());
        return h.getBlockEntity(AT);
    }

    private static IFluidHandler fluids(GameTestHelper h, BlockPos pos) {
        return h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(pos), Direction.UP);
    }

    private static IItemHandler items(GameTestHelper h, BlockPos pos) {
        return h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(pos), Direction.UP);
    }

    /** 100 mB water -> 100 mB Lunar Solution once a second for 2 kW, 250 mB per Moon Dust, pushed out at its hatches. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void makesSolutionAtTheRightRate(GameTestHelper h) {
        MixingTankBlockEntity tank = build(h);
        BlockPos rightHatch = AT.south().east(), itemHatch = AT.south().above(3), out = rightHatch.east();
        h.setBlock(out, ModBlocks.TANKS.get(TankMaterial.COPPER).get());
        ElectricTests.carry(h, rightHatch, out);
        h.assertTrue(h.getLevel().getCapability(ElectricPort.CAPABILITY, h.absolutePos(AT), Direction.WEST) == null, "cables don't connect to the controller");
        h.assertTrue(fluids(h, rightHatch).fill(new FluidStack(Fluids.WATER, 500), IFluidHandler.FluidAction.EXECUTE) == 500, "water goes in");
        h.assertTrue(items(h, itemHatch).insertItem(0, new ItemStack(ModItems.MOON_DUST.get(), 2), false).isEmpty(), "dust goes in");
        tank.energy.set(2 * MixingTankBlockEntity.WATTS); // enough for exactly 2 seconds
        boolean[] powered = {false};
        h.onEachTick(() -> {
            if (powered[0]) {
                tank.energy.set(tank.energy.capacity());
            }
        });
        h.runAfterDelay(65, () -> {
            FluidStack made = h.<TankBlockEntity>getBlockEntity(out).tank.getFluid();
            h.assertTrue(tank.energy.energy() == 0 && tank.water.getFluidAmount() == 300, "2 seconds of work, water left " + tank.water.getFluidAmount());
            h.assertTrue(tank.input.stack().getCount() == 1, "one Moon Dust used so far, left " + tank.input.stack().getCount());
            h.assertTrue(made.is(ModFluids.LUNAR_SOLUTION.source) && made.getAmount() == 200 && tank.product.isEmpty(), "200 mB taken out, got " + made);
            h.assertFalse(h.getBlockState(AT).getValue(MixingTankBlock.LIT), "stops without power");
            h.assertTrue(h.<EnergyHatchBlockEntity>getBlockEntity(AT.south(2)).port().store() == tank.energy, "and waits for it at the hatch");
            powered[0] = true;
        });
        h.runAfterDelay(150, () -> {
            FluidStack made = h.<TankBlockEntity>getBlockEntity(out).tank.getFluid();
            h.assertTrue(tank.water.isEmpty() && tank.input.stack().isEmpty() && tank.product.isEmpty(), "2 Moon Dust and 500 mB water all used");
            h.assertTrue(made.is(ModFluids.LUNAR_SOLUTION.source) && made.getAmount() == 500, "500 mB total, got " + made);
            h.assertFalse(h.getBlockState(AT).getValue(MixingTankBlock.LIT), "stops when empty");
            h.succeed();
        });
    }

    /** Stands still without water, without dust, without power, when full, or with a wall missing, losing nothing. */
    @GameTest(template = EMPTY, timeoutTicks = 320)
    public static void standsStillWhenSomethingIsMissing(GameTestHelper h) {
        MixingTankBlockEntity tank = build(h);
        tank.input.insertItem(0, new ItemStack(ModItems.MOON_DUST.get()), false);
        tank.energy.set(tank.energy.capacity());
        h.assertTrue(tank.problem() != null, "needs water");
        h.runAfterDelay(45, () -> {
            h.assertTrue(tank.input.stack().getCount() == 1 && tank.energy.energy() == tank.energy.capacity() && tank.product.isEmpty() && !h.getBlockState(AT).getValue(MixingTankBlock.LIT), "no water");
            tank.input.takeAll();
            tank.water.setFluid(new FluidStack(Fluids.WATER, 1000));
            h.assertTrue(tank.problem() != null, "needs dust");
        });
        h.runAfterDelay(90, () -> {
            h.assertTrue(tank.water.getFluidAmount() == 1000 && tank.energy.energy() == tank.energy.capacity() && tank.product.isEmpty(), "no dust");
            tank.input.insertItem(0, new ItemStack(ModItems.MOON_DUST.get()), false);
            tank.energy.set(MixingTankBlockEntity.WATTS - 1);
            h.assertTrue(tank.problem() != null, "needs power");
        });
        h.runAfterDelay(135, () -> {
            h.assertTrue(tank.water.getFluidAmount() == 1000 && tank.input.stack().getCount() == 1 && tank.energy.energy() == MixingTankBlockEntity.WATTS - 1 && tank.product.isEmpty(), "no power");
            tank.energy.set(tank.energy.capacity());
            tank.product.setFluid(new FluidStack(ModFluids.LUNAR_SOLUTION.source, RefiningBlockEntity.CAPACITY));
            h.assertTrue(tank.problem() != null, "full");
        });
        h.runAfterDelay(180, () -> {
            h.assertTrue(tank.water.getFluidAmount() == 1000 && tank.input.stack().getCount() == 1 && tank.energy.energy() == tank.energy.capacity() && tank.product.getFluidAmount() == RefiningBlockEntity.CAPACITY, "when full");
            tank.product.setFluid(FluidStack.EMPTY);
            h.setBlock(AT.above(), Blocks.AIR);
        });
        h.runAfterDelay(225, () -> {
            h.assertTrue(tank.water.getFluidAmount() == 1000 && tank.input.stack().getCount() == 1 && tank.energy.energy() == tank.energy.capacity() && tank.product.isEmpty(), "with a wall missing");
            h.setBlock(AT.above(), ModBlocks.HARDENED_GLASS.get());
            h.setBlock(AT.south(), ModBlocks.FLUID_HATCH.get()); // middle of the bottom must stay a casing
        });
        h.runAfterDelay(270, () -> {
            h.assertTrue(tank.water.getFluidAmount() == 1000 && tank.input.stack().getCount() == 1 && tank.product.isEmpty(), "middle of bottom cannot be a hatch");
            h.succeed();
        });
    }

    /** Fluid hatches accept only water and give only Lunar Solution; item hatches and hoppers accept only Moon Dust. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void hatchesTakeWaterAndDustAndGiveSolution(GameTestHelper h) {
        MixingTankBlockEntity tank = build(h);
        BlockPos bottomFluid = AT.south().west(), topItem = AT.south().above(3);
        BlockPos bottomItem = AT.east(), topFluid = AT.above(3);
        h.setBlock(bottomItem, ModBlocks.ITEM_HATCH.get());
        h.setBlock(topFluid, ModBlocks.FLUID_HATCH.get());

        for (BlockPos hatch : new BlockPos[] {bottomFluid, topFluid}) {
            IFluidHandler handler = fluids(h, hatch);
            h.assertTrue(handler.fill(new FluidStack(Fluids.LAVA, 1000), IFluidHandler.FluidAction.EXECUTE) == 0, "refuses lava");
            h.assertTrue(handler.fill(new FluidStack(ModFluids.LUNAR_SOLUTION.source, 1000), IFluidHandler.FluidAction.EXECUTE) == 0, "refuses solution");
            h.assertTrue(handler.fill(new FluidStack(Fluids.WATER, 500), IFluidHandler.FluidAction.EXECUTE) == 500, "takes water");
            h.assertTrue(handler.drain(1000, IFluidHandler.FluidAction.EXECUTE).isEmpty(), "does not drain water");
        }
        tank.product.setFluid(new FluidStack(ModFluids.LUNAR_SOLUTION.source, 600));
        FluidStack drained = fluids(h, topFluid).drain(1000, IFluidHandler.FluidAction.EXECUTE);
        h.assertTrue(drained.is(ModFluids.LUNAR_SOLUTION.source) && drained.getAmount() == 600 && tank.water.getFluidAmount() == 1000, "drains only solution");

        IItemHandler bottomItems = items(h, bottomItem);
        h.assertTrue(bottomItems.insertItem(0, new ItemStack(Items.DIRT), false).getCount() == 1, "refuses dirt");
        h.assertTrue(bottomItems.insertItem(0, new ItemStack(ModItems.MOON_DUST.get(), 2), false).isEmpty(), "takes Moon Dust");
        h.assertTrue(bottomItems.extractItem(0, 1, false).isEmpty(), "cannot pull dust back out");

        BlockPos hopper = topItem.above();
        h.setBlock(hopper, Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN));
        h.<HopperBlockEntity>getBlockEntity(hopper).setItem(0, new ItemStack(ModItems.MOON_DUST.get(), 3));
        h.runAfterDelay(30, () -> {
            h.assertTrue(tank.input.stack().getCount() > 2, "hopper feeds Moon Dust through item hatch, count " + tank.input.stack().getCount());
            h.succeed();
        });
    }

    /** Water, solution, dust, energy and what is left of the last Moon Dust are all saved and restored. */
    @GameTest(template = EMPTY, timeoutTicks = 140)
    public static void everythingIsSaved(GameTestHelper h) {
        MixingTankBlockEntity tank = build(h);
        LevelChunk chunk = h.getLevel().getChunkAt(h.absolutePos(AT));
        chunk.setUnsaved(false);
        tank.water.fill(new FluidStack(Fluids.WATER, 500), IFluidHandler.FluidAction.EXECUTE);
        h.assertTrue(chunk.isUnsaved(), "water marks chunk unsaved");
        chunk.setUnsaved(false);
        tank.input.insertItem(0, new ItemStack(ModItems.MOON_DUST.get(), 2), false);
        h.assertTrue(chunk.isUnsaved(), "dust marks chunk unsaved");
        tank.energy.set(MixingTankBlockEntity.WATTS + 500); // one second of work -> 150 mB dust and 500 J left

        h.runAfterDelay(30, () -> {
            h.assertTrue(tank.water.getFluidAmount() == 400 && tank.product.getFluidAmount() == 100 && tank.input.stack().getCount() == 1 && tank.energy.energy() == 500, "ran once");
            CompoundTag tag = tank.saveWithoutMetadata(h.getLevel().registryAccess());
            h.setBlock(AT, Blocks.AIR);
            h.assertItemEntityCountIs(ModItems.MOON_DUST.get(), AT, 2, 1);
            h.setBlock(AT, ModBlocks.MIXING_TANK.get());
            MixingTankBlockEntity loaded = h.getBlockEntity(AT);
            loaded.loadWithComponents(tag, h.getLevel().registryAccess());
            h.assertTrue(loaded.water.getFluidAmount() == 400 && loaded.product.getFluidAmount() == 100 && loaded.input.stack().getCount() == 1 && loaded.energy.energy() == 500, "restored tanks, slot and energy");
            loaded.input.takeAll(); // only the saved 150 mB remainder is left
            loaded.energy.set(2 * MixingTankBlockEntity.WATTS);
        });
        h.runAfterDelay(90, () -> {
            MixingTankBlockEntity loaded = h.getBlockEntity(AT);
            h.assertTrue(loaded.water.getFluidAmount() == 300 && loaded.product.getFluidAmount() == 200, "ran once more from the saved remainder, water " + loaded.water.getFluidAmount());
            h.assertTrue(loaded.energy.energy() == MixingTankBlockEntity.WATTS && loaded.problem() != null, "stops with 50 mB left");
            h.succeed();
        });
    }

    /** Two hatches on one pipe are still one tank: it must not promise the same room twice. */
    @GameTest(template = EMPTY)
    public static void twoHatchesAreOneTank(GameTestHelper h) {
        MixingTankBlockEntity tank = build(h);
        for (BlockPos hatch : new BlockPos[] {AT.above(3).east(), AT.above(3).west()}) {
            h.setBlock(hatch, ModBlocks.FLUID_HATCH.get());
        }
        for (int x = -1; x <= 1; x++) {
            BlockPos pipe = h.absolutePos(AT.above(4).east(x));
            h.getLevel().setBlockAndUpdate(pipe, Block.updateFromNeighbourShapes(ModBlocks.TITANIUM_FLUID_PIPE.get().defaultBlockState(), h.getLevel(), pipe));
        }
        IFluidHandler pipes = fluids(h, AT.above(4));
        FluidStack water = new FluidStack(Fluids.WATER, 1_000_000);
        pipes.fill(water, IFluidHandler.FluidAction.SIMULATE); // it has to get there first
        h.runAfterDelay(5, () -> {
            int room = pipes.fill(water, IFluidHandler.FluidAction.SIMULATE);
            h.assertTrue(room > 0 && room == tank.water.getSpace(), "room for " + tank.water.getSpace() + ", but promises " + room);
            h.assertTrue(pipes.fill(water, IFluidHandler.FluidAction.EXECUTE) == room, "keeps its promise");
            h.succeed();
        });
    }

    /** Another mod's tank may take less than it says. */
    @GameTest(template = EMPTY)
    public static void nothingIsLostInLyingTank(GameTestHelper h) {
        FluidTank from = new FluidTank(4000), to = new FluidTank(4000) {
            @Override
            public int fill(FluidStack fluid, FluidAction action) {
                return super.fill(action.simulate() ? fluid : fluid.copyWithAmount(fluid.getAmount() / 4), action);
            }
        };
        from.fill(new FluidStack(Fluids.WATER, 4000), IFluidHandler.FluidAction.EXECUTE);
        int moved = TankAccess.move(from, to, 1000, false);
        h.assertTrue(moved == 250 && to.getFluidAmount() == 250 && from.getFluidAmount() == 3750, "moved " + moved + ", left " + from.getFluidAmount());
        h.succeed();
    }
}
