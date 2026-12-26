package io.github.nishiki001.rttc.content.cultivator;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.bees.HiveBlock;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.content.farming.OddCropBlock;
import io.github.nishiki001.rttc.content.farming.RiceBlock;
import io.github.nishiki001.rttc.content.orchard.Fruit;
import io.github.nishiki001.rttc.content.orchard.FruitLeavesBlock;
import io.github.nishiki001.rttc.content.orchard.TeaBushBlock;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.multiblock.ItemHatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.registries.DeferredBlock;

/** The field is larger than the place for a test, so most of these send the machine to one place of it. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class CultivatorTests {
    private static final String EMPTY = "empty";
    private static final int STILL = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private static final BlockPos AT = new BlockPos(4, 2, 1);
    /** The quarter at the back on the right, and how far along the tower: just behind it. */
    private static final int QUARTER = 1, ALONG = 2;

    private CultivatorTests() {}

    /** Complete, with power and water. */
    private static CultivatorBlockEntity machine(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.CULTIVATOR.get());
        CultivatorBlockEntity machine = h.getBlockEntity(AT);
        machine.energy.set(machine.energy.capacity());
        machine.water.fill(new FluidStack(Fluids.WATER, CultivatorBlockEntity.CAPACITY), IFluidHandler.FluidAction.EXECUTE);
        machine.look(h.getLevel());
        for (int out = 1; out <= 3; out++) {
            h.setBlock(plant(out).below(), Blocks.DIRT);
        }
        return machine;
    }

    /** Where a plant stands in the test, so many places out from the tower. */
    private static BlockPos plant(int out) {
        return new BlockPos(AT.getX() - out, 2, 2 + ALONG);
    }

    private static int place(int out) {
        return ALONG * (Field.width(1) / 2) + out - 1;
    }

    private static void plan(CultivatorBlockEntity machine, ItemLike item, int count) {
        machine.items.setStackInSlot(QUARTER, new ItemStack(item, count));
    }

    private static void visit(GameTestHelper h, CultivatorBlockEntity machine, int out) {
        Field field = Field.of(machine.getBlockPos(), Direction.NORTH, 1);
        h.assertTrue(field.place(QUARTER, place(out)).equals(h.absolutePos(plant(out))), "the test should look at the right place");
        machine.visit(h.getLevel(), field, QUARTER, place(out));
    }

    private static int harvested(CultivatorBlockEntity machine, ItemLike item) {
        int count = 0;
        for (int i = CultivatorInventory.OUTPUT; i < CultivatorInventory.SLOTS; i++) {
            ItemStack stack = machine.items.getStackInSlot(i);
            count += stack.is(item.asItem()) ? stack.getCount() : 0;
        }
        return count;
    }

    @GameTest(template = EMPTY)
    public static void quartersFillTheField(GameTestHelper h) {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            for (int size = 1; size <= 3; size++) {
                Field field = Field.of(BlockPos.ZERO, facing, size);
                Set<BlockPos> places = new HashSet<>(), tower = new HashSet<>(), trees = new HashSet<>();
                CultivatorBlock.SIZES.get(size - 1).forEach(BlockPos.ZERO, facing, (pos, part) -> tower.add(pos.atY(0)));
                for (int quarter = 0; quarter < Field.QUARTERS; quarter++) {
                    for (int i = 0; i < field.places(); i++) {
                        BlockPos pos = field.place(quarter, i);
                        h.assertTrue(places.add(pos) && field.contains(pos), "every place once, not outside");
                        h.assertTrue(field.isInTower(i) == tower.contains(pos), "the tower stands where it should: " + pos + " of size " + size);
                        if (field.isForTree(i)) {
                            h.assertTrue(BlockPos.betweenClosedStream(pos.offset(-1, 0, -1), pos.offset(1, 0, 1)).noneMatch(tower::contains), "a tree at the wall");
                            h.assertTrue(trees.stream().allMatch(other -> other.distSqr(pos) >= 16) && trees.add(pos), "trees too close: " + pos + " of size " + size);
                        }
                    }
                }
                int middle = Field.width(size) % 2;
                h.assertTrue(places.size() == Field.width(size) * Field.width(size) - middle, "all but the middle, if it has one");
                h.assertTrue(trees.size() == List.of(16, 32, 140).get(size - 1), "more trees in a larger one, not " + trees.size());
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    int from = tower.stream().mapToInt(pos -> pos.get(side.getAxis()) * side.getAxisDirection().getStep()).max().orElseThrow();
                    int to = places.stream().mapToInt(pos -> pos.get(side.getAxis()) * side.getAxisDirection().getStep()).max().orElseThrow();
                    h.assertTrue(to - from == List.of(6, 9, 20).get(size - 1), "as much field on every side");
                }
            }
        }
        h.succeed();
    }

    /** Nether Wart without Soul Sand: it says so after a whole round, and no longer once there is some. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void cultivatorTellsOfBadGround(GameTestHelper h) {
        CultivatorBlockEntity machine = machine(h);
        plan(machine, Items.NETHER_WART, 5);
        int round = Field.width(1) * Field.width(1) / Field.QUARTERS;
        for (int i = 0; i < round / 2; i++) {
            visit(h, machine, 1);
        }
        h.startSequence().thenExecuteAfter(5, () -> h.assertTrue(machine.state() == CultivatorBlockEntity.State.RUNNING, "it doesn't know yet, but " + machine.state()))
                .thenExecute(() -> {
                    for (int i = 0; i <= round / 2 + 1; i++) {
                        visit(h, machine, 1);
                    }
                })
                .thenWaitUntil(() -> h.assertTrue(machine.state() == CultivatorBlockEntity.State.NO_SOIL, "no Soul Sand, but " + machine.state()))
                .thenExecute(() -> {
                    h.setBlock(plant(1).below(), Blocks.SOUL_SAND);
                    visit(h, machine, 1);
                    h.assertBlockPresent(Blocks.NETHER_WART, plant(1));
                })
                .thenWaitUntil(() -> h.assertTrue(machine.state() == CultivatorBlockEntity.State.RUNNING, "all is well, but " + machine.state()))
                .thenExecute(() -> machine.items.forget(QUARTER))
                .thenSucceed();
    }

    /** By itself, with three seeds so that it can't plant anything outside of the test. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void cultivatorTillsAndPlants(GameTestHelper h) {
        CultivatorBlockEntity machine = machine(h);
        plan(machine, Items.WHEAT_SEEDS, 3);
        machine.startAt(QUARTER, place(1));
        h.succeedWhen(() -> {
            for (int out = 1; out <= 3; out++) {
                h.assertBlockPresent(Blocks.WHEAT, plant(out));
                h.assertBlockPresent(Blocks.FARMLAND, plant(out).below());
            }
            h.assertTrue(machine.energy.energy() < machine.energy.capacity() && machine.getBlockState().getValue(CultivatorBlock.LIT), "that takes power");
            h.assertTrue(machine.items.plan(QUARTER) == Items.WHEAT_SEEDS, "it remembers the plan");
            machine.items.forget(QUARTER);
        });
    }

    /** Mars Potatoes go on Mars Dust, and no soil is tilled for them in vain. */
    @GameTest(template = EMPTY)
    public static void marsPotatoesNeedNoField(GameTestHelper h) {
        CultivatorBlockEntity machine = machine(h);
        plan(machine, ModItems.MARS_POTATO, 5);
        h.setBlock(plant(1).below(), ModBlocks.MARS_DUST.get());
        visit(h, machine, 1);
        visit(h, machine, 2);
        h.assertBlockPresent(ModBlocks.MARS_POTATO.get(), plant(1));
        h.assertBlockPresent(Blocks.DIRT, plant(2).below());
        h.assertBlockPresent(Blocks.AIR, plant(2));
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void cropsAreCutAndPlantedAgain(GameTestHelper h) {
        CultivatorBlockEntity machine = machine(h);
        plan(machine, Items.WHEAT_SEEDS, 5);
        for (int out = 1; out <= 2; out++) {
            h.setBlock(plant(out).below(), Blocks.FARMLAND.defaultBlockState());
        }
        h.setBlock(plant(1), Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE));
        h.setBlock(plant(2), Blocks.CARROTS.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE));
        h.setBlock(plant(3), Blocks.POPPY);
        visit(h, machine, 1);
        visit(h, machine, 2);
        visit(h, machine, 3);
        h.assertBlockProperty(plant(1), CropBlock.AGE, 0);
        h.assertBlockPresent(Blocks.WHEAT, plant(2)); // what grew there before goes
        h.assertBlockPresent(Blocks.POPPY, plant(3));
        h.assertTrue(harvested(machine, Items.WHEAT) == 1 && harvested(machine, Items.CARROT) >= 2, "one wheat and some carrots");
        h.assertTrue(harvested(machine, Items.WHEAT_SEEDS) == 0 && machine.items.getStackInSlot(QUARTER).getCount() >= 4, "seeds go back to be planted");
        machine.items.forget(QUARTER);
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void waterAndFertilizerHelp(GameTestHelper h) {
        CultivatorBlockEntity machine = machine(h);
        plan(machine, Items.WHEAT_SEEDS, 1);
        h.setBlock(plant(1).below(), Blocks.FARMLAND.defaultBlockState());
        h.setBlock(plant(1), Blocks.WHEAT);
        int before = machine.water.getFluidAmount();
        visit(h, machine, 1);
        h.assertBlockProperty(plant(1).below(), FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE);
        h.assertTrue(before - machine.water.getFluidAmount() == CultivatorBlockEntity.WATER, "it should use water");
        h.assertTrue(machine.feed() == CultivatorBlockEntity.WATERED, "only water");
        machine.items.setStackInSlot(CultivatorInventory.FERTILIZER, ModItems.FERTILIZER.toStack(2));
        h.assertTrue(machine.feed() == CultivatorBlockEntity.WATERED + 2 && machine.items.getStackInSlot(CultivatorInventory.FERTILIZER).getCount() == 1, "with fertilizer");
        for (int i = 1; i < CultivatorBlockEntity.FED; i++) {
            machine.feed();
        }
        h.assertTrue(machine.items.getStackInSlot(CultivatorInventory.FERTILIZER).getCount() == 1, "one lasts for " + CultivatorBlockEntity.FED);
        machine.feed();
        h.assertTrue(machine.items.getStackInSlot(CultivatorInventory.FERTILIZER).isEmpty(), "then the next");
        machine.water.setFluid(FluidStack.EMPTY);
        h.assertTrue(machine.feed() == 0, "nothing without water");
        h.succeed();
    }

    /** Anywhere but between the diffusers. */
    @GameTest(template = EMPTY)
    public static void modulesHelp(GameTestHelper h) {
        CultivatorBlockEntity machine = machine(h);
        h.setBlock(AT.above(), ModBlocks.HYGROMETER.get());
        h.setBlock(AT.south().above(3), ModBlocks.ACIDITY_SENSOR.get());
        h.setBlock(AT.below(), ModBlocks.CULTIVATOR_MOTOR.get());
        h.setBlock(AT.south().below(), ModBlocks.CULTIVATOR_MOTOR.get());
        Tower tower = Tower.read(h.getLevel(), h.absolutePos(AT), Direction.NORTH, 1);
        h.assertTrue(tower.hygrometer() && tower.aciditySensor() && tower.motors() == Tower.mostMotors(1) && tower.hatches().isEmpty(), "all of it, but a small one uses one motor: " + tower);
        machine.look(h.getLevel());
        int before = machine.water.getFluidAmount();
        machine.feed();
        h.assertTrue(before - machine.water.getFluidAmount() == CultivatorBlockEntity.WATER / 2, "half the water");
        machine.items.setStackInSlot(CultivatorInventory.FERTILIZER, ModItems.FERTILIZER.toStack(2));
        for (int i = 0; i < 2 * CultivatorBlockEntity.FED; i++) {
            machine.feed();
        }
        h.assertTrue(machine.items.getStackInSlot(CultivatorInventory.FERTILIZER).getCount() == 1, "twice as long");
        machine.items.setStackInSlot(CultivatorInventory.FERTILIZER, ModItems.MULCH.toStack(3));
        for (int i = 0; i < CultivatorBlockEntity.FED / 2; i++) {
            machine.feed();
        }
        h.assertTrue(machine.items.getStackInSlot(CultivatorInventory.FERTILIZER).getCount() < 3, "mulch, too, but for less long");
        h.setBlock(AT.above(2), ModBlocks.HYGROMETER.get());
        h.assertTrue(CultivatorBlock.sizeAt(h.getLevel(), h.absolutePos(AT), Direction.NORTH, 1) == 0, "only diffusers there");
        h.succeed();
    }

    /** Every one is recognised by itself, and somebody who builds a larger one is told what that needs. */
    @GameTest(template = EMPTY)
    public static void towerHasThreeSizes(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 0), world = h.absolutePos(at);
        CultivatorBlock block = ModBlocks.CULTIVATOR.get();
        for (int size = 1; size <= 3; size++) {
            MultiblockPattern pattern = CultivatorBlock.SIZES.get(size - 1);
            h.assertTrue(pattern.height() == 5, "always as tall");
            pattern.forEach(at, Direction.NORTH, (pos, part) -> h.setBlock(pos, part.block() == null ? Blocks.AIR : part.block().get()));
            h.setBlock(at, block);
            h.assertTrue(CultivatorBlock.sizeAt(h.getLevel(), world, Direction.NORTH, 1) == size && block.status(h.getLevel(), world, Direction.NORTH) == MultiblockPattern.Status.FORMED, "size " + size);
            CultivatorBlockEntity machine = h.getBlockEntity(at);
            machine.look(h.getLevel());
            var player = h.makeMockPlayer(GameType.SURVIVAL);
            h.assertTrue(((CultivatorMenu) machine.createMenu(1, player.getInventory(), player)).width() == Field.width(size), "a larger field");
            pattern.forEach(at, Direction.NORTH, (pos, part) -> {
                if (pos.getY() == at.getY() + 3) {
                    h.setBlock(pos, Blocks.AIR);
                }
            });
            h.assertTrue(block.closest(h.getLevel(), world, Direction.NORTH) == pattern, "without its top it is still the same tower");
            pattern.forEach(at, Direction.NORTH, (pos, part) -> h.setBlock(pos, Blocks.AIR));
        }
        h.succeed();
    }

    /** All that the tower needs comes in through its walls. A hatch belongs to it only while the tower is whole. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void hatchesFeedTheTower(GameTestHelper h) {
        CultivatorBlockEntity machine = machine(h);
        plan(machine, Items.WHEAT_SEEDS, 1);
        machine.items.extractItem(QUARTER, 1, false); // so it has nothing to plant
        machine.energy.set(0);
        machine.water.setFluid(FluidStack.EMPTY);
        BlockPos energy = AT.offset(1, 0, 1), water = AT.offset(-1, 3, 2), items = AT.offset(0, -1, 2), cable = energy.east();
        h.setBlock(cable, ModBlocks.COPPER_CABLE.get());
        h.setBlock(energy, ModBlocks.ENERGY_HATCH.get());
        h.setBlock(water, ModBlocks.FLUID_HATCH.get());
        h.setBlock(items, ModBlocks.ITEM_HATCH.get());
        h.assertBlockProperty(cable, PipeBlock.WEST, true);
        h.setBlock(cable.east(), ModBlocks.ACCUMULATOR.get());
        h.getLevel().getCapability(ElectricPort.CAPABILITY, h.absolutePos(cable.east()), Direction.WEST).give(50_000, 0);
        h.setBlock(cable, Block.updateFromNeighbourShapes(h.getBlockState(cable), h.getLevel(), h.absolutePos(cable)));
        IFluidHandler tank = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(water), Direction.UP);
        IItemHandler slots = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(items), Direction.DOWN);
        FluidStack bucket = new FluidStack(Fluids.WATER, 1000);
        h.assertTrue(slots.getSlots() == 0 && slots.insertItem(0, new ItemStack(Items.WHEAT_SEEDS), false).getCount() == 1, "it isn't its hatch yet");
        machine.look(h.getLevel());
        h.assertTrue(tank.fill(bucket, IFluidHandler.FluidAction.EXECUTE) == 1000 && machine.water.getFluidAmount() == 1000, "water goes in");
        h.assertTrue(slots.insertItem(CultivatorInventory.FERTILIZER, ModItems.FERTILIZER.toStack(), false).isEmpty(), "fertilizer, too");
        machine.store(QUARTER, List.of(new ItemStack(Items.WHEAT, 5)));
        h.assertTrue(slots.extractItem(CultivatorInventory.OUTPUT, 64, false).getCount() == 5, "and the harvest comes out");
        h.startSequence().thenWaitUntil(() -> h.assertTrue(machine.energy.energy() > 9000, "power comes through the hatch, has " + machine.energy.energy()))
                .thenExecute(() -> {
                    h.setBlock(AT.above(3), Blocks.AIR);
                    machine.look(h.getLevel());
                    h.assertTrue(tank.fill(bucket, IFluidHandler.FluidAction.EXECUTE) == 0 && slots.getSlots() == 0, "not through a broken tower");
                    h.setBlock(AT.above(3), ModBlocks.WAXED_ADOBE_BRICKS.get());
                    machine.look(h.getLevel());
                    h.assertTrue(tank.fill(bucket, IFluidHandler.FluidAction.EXECUTE) == 1000, "whole again");
                    ItemHatchBlockEntity hatch = h.getBlockEntity(items), loaded = new ItemHatchBlockEntity(hatch.getBlockPos(), hatch.getBlockState());
                    loaded.loadWithComponents(hatch.saveWithoutMetadata(h.getLevel().registryAccess()), h.getLevel().registryAccess());
                    loaded.setLevel(h.getLevel());
                    h.assertTrue(loaded.items.getSlots() == CultivatorInventory.SLOTS, "it remembers its tower");
                    machine.items.forget(QUARTER);
                }).thenSucceed();
    }

    @GameTest(template = EMPTY)
    public static void everyKindOfPlantHasItsWay(GameTestHelper h) {
        CultivatorBlockEntity machine = machine(h);
        plan(machine, ModItems.TEA_LEAVES, 4);
        h.setBlock(plant(1), ModBlocks.TEA_BUSH.get().defaultBlockState().setValue(TeaBushBlock.AGE, TeaBushBlock.MAX_AGE));
        visit(h, machine, 1);
        visit(h, machine, 2);
        h.assertBlockProperty(plant(1), TeaBushBlock.AGE, 1);
        h.assertBlockPresent(ModBlocks.TEA_BUSH.get(), plant(2));
        h.assertBlockPresent(Blocks.DIRT, plant(2).below());

        for (int out = 1; out <= 3; out++) {
            h.setBlock(plant(out), Blocks.AIR);
        }
        plan(machine, Items.MELON_SEEDS, 4);
        h.setBlock(plant(1), Blocks.MELON);
        visit(h, machine, 1);
        h.assertBlockPresent(Blocks.MELON, plant(1)); // decoration
        h.setBlock(plant(1).south().below(), Blocks.FARMLAND);
        h.setBlock(plant(1).south(), Blocks.ATTACHED_MELON_STEM.defaultBlockState().setValue(AttachedStemBlock.FACING, Direction.NORTH));
        visit(h, machine, 1);
        visit(h, machine, 2);
        h.assertBlockPresent(Blocks.AIR, plant(1)); // a row for melons
        h.assertTrue(harvested(machine, Items.MELON_SLICE) > 0, "melon slices");
        h.assertBlockPresent(Blocks.MELON_STEM, plant(2));

        h.setBlock(plant(1), Blocks.WATER);
        h.setBlock(plant(2), Blocks.WATER);
        h.setBlock(plant(2).below(), Blocks.DIRT);
        plan(machine, ModItems.RICE, 4);
        visit(h, machine, 2);
        h.assertBlockPresent(ModBlocks.RICE.get(), plant(2));
        h.setBlock(plant(2), ModBlocks.RICE.get().defaultBlockState().setValue(RiceBlock.AGE, RiceBlock.MAX_AGE));
        h.setBlock(plant(2).above(), ModBlocks.RICE_EARS.get().defaultBlockState().setValue(RiceBlock.AGE, RiceBlock.MAX_AGE));
        visit(h, machine, 2);
        h.assertBlockPresent(ModBlocks.RICE.get(), plant(2));
        h.assertTrue(!h.getBlockState(plant(2).above()).is(ModBlocks.RICE_EARS.get()), "the ears are cut");

        plan(machine, Items.WHEAT_SEEDS, 4);
        h.setBlock(plant(2).above(), Blocks.AIR);
        h.setBlock(plant(2), Blocks.WATER);
        visit(h, machine, 2);
        h.assertBlockPresent(Blocks.WATER, plant(2)); // a ditch stays

        plan(machine, Items.SUGAR_CANE, 4);
        h.setBlock(plant(3).below(), Blocks.DIRT);
        h.setBlock(plant(3).below().north(), Blocks.WATER);
        h.setBlock(plant(3), Blocks.SUGAR_CANE);
        h.setBlock(plant(3).above(), Blocks.SUGAR_CANE);
        h.setBlock(plant(3).above(2), Blocks.SUGAR_CANE);
        int canes = machine.items.getStackInSlot(QUARTER).getCount();
        visit(h, machine, 3);
        h.assertBlockPresent(Blocks.SUGAR_CANE, plant(3));
        h.assertBlockPresent(Blocks.AIR, plant(3).above());
        h.assertTrue(machine.items.getStackInSlot(QUARTER).getCount() == canes + 2, "two canes, and none on the ground");
        machine.items.forget(QUARTER);
        h.killAllEntities();
        h.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void forestIsPlantedAndFelled(GameTestHelper h) {
        CultivatorBlockEntity machine = machine(h);
        plan(machine, Items.OAK_SAPLING, 1);
        visit(h, machine, 1);
        h.assertBlockPresent(Blocks.AIR, plant(1)); // trees need room
        visit(h, machine, 3);
        h.assertBlockPresent(Blocks.OAK_SAPLING, plant(3));
        for (int y = 0; y < 3; y++) {
            h.setBlock(plant(3).above(y), Blocks.OAK_LOG);
        }
        h.setBlock(plant(3).above(3), Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, 1));
        h.setBlock(plant(1), Blocks.OAK_LOG); // a post
        visit(h, machine, 3);
        h.assertTrue(machine.isFelling(QUARTER), "that is a tree");
        machine.startAt(QUARTER, place(1)); // on the way from here to the edge of the test it has time to fell it
        h.succeedWhen(() -> {
            h.assertTrue(harvested(machine, Items.OAK_LOG) == 3 && !machine.isFelling(QUARTER), "three logs, not " + harvested(machine, Items.OAK_LOG) + " while " + machine.state());
            h.assertBlockNotPresent(Blocks.OAK_LOG, plant(3));
            h.assertBlockPresent(Blocks.OAK_LOG, plant(1));
            machine.items.setStackInSlot(QUARTER, ItemStack.EMPTY);
            machine.items.forget(QUARTER);
        });
    }

    /** The second one stands in the quarter on the left. Nothing of it stays as a post, and the harvest of a plan that is gone finds its place, too. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void treesThatTouchFallTogether(GameTestHelper h) {
        CultivatorBlockEntity machine = machine(h);
        plan(machine, Items.OAK_SAPLING, 1);
        machine.items.setStackInSlot(0, new ItemStack(Items.OAK_SAPLING));
        machine.items.extractItem(QUARTER, 1, false); // so they plant nothing
        machine.items.extractItem(0, 1, false);
        BlockPos other = new BlockPos(6, 2, 5);
        for (int y = 0; y < 3; y++) {
            h.setBlock(plant(3).above(y), Blocks.OAK_LOG);
            h.setBlock(other.above(y), Blocks.OAK_LOG);
        }
        for (int x = plant(3).getX(); x <= other.getX(); x++) {
            h.setBlock(new BlockPos(x, 4, 4), Blocks.OAK_LOG);
            h.setBlock(new BlockPos(x, 5, 4), Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, 1));
        }
        for (int i = CultivatorInventory.OUTPUT; i < CultivatorInventory.SLOTS; i++) {
            machine.items.setStackInSlot(i, new ItemStack(Items.STONE, 64));
        }
        visit(h, machine, 3);
        h.assertTrue(machine.isFelling(QUARTER), "that is a tree");
        h.runAfterDelay(40, () -> {
            h.assertTrue(!machine.hasRoom(QUARTER), "it waits for room");
            machine.items.forget(QUARTER);
            for (int i = CultivatorInventory.OUTPUT; i < CultivatorInventory.SLOTS; i++) {
                machine.items.setStackInSlot(i, ItemStack.EMPTY);
            }
            h.succeedWhen(() -> {
                h.assertBlockPresent(Blocks.AIR, plant(3));
                h.assertBlockPresent(Blocks.AIR, other);
                h.assertBlockPresent(Blocks.AIR, other.above());
                h.assertTrue(machine.hasRoom(QUARTER) && harvested(machine, Items.OAK_LOG) == 11, "all of the logs, not " + harvested(machine, Items.OAK_LOG));
                machine.items.forget(0);
            });
        });
    }

    @GameTest(template = EMPTY)
    public static void housesAreNotFelled(GameTestHelper h) {
        CultivatorBlockEntity machine = machine(h);
        plan(machine, Items.OAK_SAPLING, 1);
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                h.setBlock(plant(3).offset(x, y, 0), Blocks.OAK_LOG);
            }
        }
        visit(h, machine, 3);
        h.assertTrue(!machine.isFelling(QUARTER), "a wall is no tree");
        for (int x = 1; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                h.setBlock(plant(3).offset(x, y, 0), Blocks.AIR);
            }
        }
        visit(h, machine, 3);
        h.assertTrue(!machine.isFelling(QUARTER), "nor is a post");
        machine.items.forget(QUARTER);
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void orchardIsPickedAndBeesHelp(GameTestHelper h) {
        CultivatorBlockEntity machine = machine(h);
        plan(machine, ModItems.FRUIT_SAPLINGS.get(Fruit.LEMON), 1);
        machine.items.switchPicked(QUARTER);
        visit(h, machine, 3);
        h.assertBlockPresent(ModBlocks.FRUIT_SAPLINGS.get(Fruit.LEMON).get(), plant(3));
        h.setBlock(plant(3), Blocks.BIRCH_LOG);
        h.setBlock(plant(3).above(), Blocks.BIRCH_LOG);
        BlockPos leaf = plant(3).offset(1, 1, 0);
        h.setBlock(leaf, ModBlocks.FRUIT_LEAVES.get(Fruit.LEMON).get().defaultBlockState().setValue(LeavesBlock.DISTANCE, 1).setValue(FruitLeavesBlock.STAGE, FruitLeavesBlock.RIPE));
        visit(h, machine, 3);
        h.assertBlockProperty(leaf, FruitLeavesBlock.STAGE, 0);
        h.assertBlockPresent(Blocks.BIRCH_LOG, plant(3));
        h.assertTrue(harvested(machine, ModItems.LEMON) > 0, "lemons");
        h.assertTrue(machine.feed() == CultivatorBlockEntity.WATERED, "only water");
        BlockPos decoration = plant(3).offset(-1, 1, 0);
        for (BlockPos pos : List.of(leaf, decoration)) {
            h.setBlock(pos, ModBlocks.FRUIT_LEAVES.get(Fruit.LEMON).get().defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
        }
        int water = machine.water.getFluidAmount();
        visit(h, machine, 3);
        h.assertTrue(machine.water.getFluidAmount() == water, "no water where nothing can grow");
        h.setBlock(plant(1), ModBlocks.BEEHOUSE.get().defaultBlockState().setValue(HiveBlock.BUSY, true));
        visit(h, machine, 1);
        h.assertTrue(machine.feed() == CultivatorBlockEntity.WATERED + 1, "bees help");
        machine.items.forget(QUARTER);
        h.succeed();
    }

    /** The player decides, and may think again. The choice belongs to the plan and is saved with it. */
    @GameTest(template = EMPTY)
    public static void fruitTreesArePickedOrCut(GameTestHelper h) {
        CultivatorBlockEntity machine = machine(h);
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        CultivatorMenu menu = (CultivatorMenu) machine.createMenu(1, player.getInventory(), player);
        plan(machine, Items.OAK_SAPLING, 1);
        h.assertTrue(!menu.clickMenuButton(player, QUARTER) && menu.kind(QUARTER) == Plan.FOREST, "an oak has nothing to pick");
        h.assertTrue(!menu.clickMenuButton(player, 0) && !menu.clickMenuButton(player, -1) && !menu.clickMenuButton(player, Field.QUARTERS), "nothing to choose there");
        Item sapling = ModItems.FRUIT_SAPLINGS.get(Fruit.LEMON).get();
        plan(machine, sapling, 1);
        machine.items.extractItem(QUARTER, 1, false); // so it plants nothing
        h.assertTrue(menu.kind(QUARTER) == Plan.FOREST && menu.clickMenuButton(player, QUARTER) && menu.kind(QUARTER) == Plan.ORCHARD, "for wood at first, then picked");
        CultivatorInventory loaded = new CultivatorInventory(() -> {});
        loaded.deserializeNBT(h.getLevel().registryAccess(), machine.items.serializeNBT(h.getLevel().registryAccess()));
        h.assertTrue(loaded.kind(QUARTER) == Plan.ORCHARD && loaded.plan(QUARTER) == sapling, "that is saved");
        plan(machine, sapling, 2);
        h.assertTrue(menu.kind(QUARTER) == Plan.ORCHARD, "more of the same changes nothing");
        machine.items.extractItem(QUARTER, 2, false);
        h.setBlock(plant(3), Blocks.BIRCH_LOG);
        h.setBlock(plant(3).above(), Blocks.BIRCH_LOG);
        h.setBlock(plant(3).above(2), ModBlocks.FRUIT_LEAVES.get(Fruit.LEMON).get().defaultBlockState().setValue(LeavesBlock.DISTANCE, 1));
        visit(h, machine, 3);
        h.assertTrue(!machine.isFelling(QUARTER), "it stays");
        h.assertTrue(menu.clickMenuButton(player, QUARTER) && menu.kind(QUARTER) == Plan.FOREST, "for wood again");
        visit(h, machine, 3);
        h.assertTrue(machine.isFelling(QUARTER), "it is cut");
        menu.clickMenuButton(player, QUARTER);
        plan(machine, ModItems.FRUIT_SAPLINGS.get(Fruit.MANGO), 1);
        h.assertTrue(menu.kind(QUARTER) == Plan.FOREST, "another plan begins anew");
        machine.items.forget(QUARTER);
        h.succeed();
    }

    /** One quarter without room doesn't stop the others, and nothing gets lost, also not when it is loaded again. */
    @GameTest(template = EMPTY)
    public static void fullMachineWaits(GameTestHelper h) {
        CultivatorBlockEntity machine = machine(h);
        plan(machine, Items.WHEAT_SEEDS, 64);
        for (int i = CultivatorInventory.OUTPUT; i < CultivatorInventory.SLOTS; i++) {
            machine.items.setStackInSlot(i, new ItemStack(Items.STONE, 64));
        }
        BlockState ripe = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE);
        for (int out = 1; out <= 2; out++) {
            h.setBlock(plant(out).below(), Blocks.FARMLAND.defaultBlockState());
            h.setBlock(plant(out), ripe);
        }
        visit(h, machine, 1);
        visit(h, machine, 2);
        h.assertBlockProperty(plant(1), CropBlock.AGE, 0);
        h.assertBlockProperty(plant(2), CropBlock.AGE, CropBlock.MAX_AGE); // stays until there is room
        h.assertTrue(!machine.hasRoom(QUARTER) && machine.hasRoom(0), "only this quarter waits");
        var registries = h.getLevel().registryAccess();
        CultivatorBlockEntity loaded = new CultivatorBlockEntity(machine.getBlockPos(), machine.getBlockState());
        loaded.loadWithComponents(machine.saveWithoutMetadata(registries), registries);
        loaded.setLevel(h.getLevel());
        h.assertTrue(loaded.items.plan(QUARTER) == Items.WHEAT_SEEDS && loaded.energy.energy() == machine.energy.energy() && !loaded.hasRoom(QUARTER), "all of that is saved");
        loaded.items.setStackInSlot(CultivatorInventory.OUTPUT, ItemStack.EMPTY);
        loaded.items.setStackInSlot(CultivatorInventory.OUTPUT + 1, ItemStack.EMPTY);
        h.assertTrue(loaded.hasRoom(QUARTER) && harvested(loaded, Items.WHEAT) == 1, "then it goes on");
        machine.items.forget(QUARTER);
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void oneKindDoesntFillEverything(GameTestHelper h) {
        CultivatorBlockEntity machine = machine(h);
        machine.store(QUARTER, List.of(new ItemStack(Items.WHEAT_SEEDS, 64), new ItemStack(Items.WHEAT_SEEDS, 64), new ItemStack(Items.WHEAT_SEEDS, 64), new ItemStack(Items.WHEAT_SEEDS, 10), new ItemStack(Items.WHEAT, 5)));
        h.assertTrue(harvested(machine, Items.WHEAT_SEEDS) == 192 && harvested(machine, Items.WHEAT) == 5 && !machine.hasRoom(QUARTER), "three stacks of seeds, and room for wheat");
        h.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void cultivatorTellsWhatIsWrong(GameTestHelper h) {
        CultivatorBlockEntity machine = machine(h);
        plan(machine, Items.WHEAT_SEEDS, 1);
        machine.items.extractItem(QUARTER, 1, false); // so it has nothing to plant
        machine.energy.set(0);
        h.startSequence().thenWaitUntil(() -> h.assertTrue(machine.state() == CultivatorBlockEntity.State.NO_POWER, "no power"))
                .thenExecute(() -> h.setBlock(AT.north(), Blocks.REDSTONE_BLOCK))
                .thenWaitUntil(() -> h.assertTrue(machine.state() == CultivatorBlockEntity.State.OFF, "off"))
                .thenExecute(() -> h.setBlock(new BlockPos(4, 3, 3), Blocks.AIR))
                .thenWaitUntil(() -> h.assertTrue(machine.state() == CultivatorBlockEntity.State.INCOMPLETE, "a hole in it"))
                .thenExecute(() -> machine.items.forget(QUARTER))
                .thenWaitUntil(() -> h.assertTrue(machine.state() == CultivatorBlockEntity.State.NO_PLAN, "nothing to do"))
                .thenSucceed();
    }

    /** Pipes only bring more of what a player has put there, and only a player ends a plan. */
    @GameTest(template = EMPTY)
    public static void plansBelongToThePlayer(GameTestHelper h) {
        CultivatorBlockEntity machine = machine(h);
        ItemStack seeds = new ItemStack(Items.WHEAT_SEEDS, 10);
        h.assertTrue(machine.outside.insertItem(QUARTER, seeds, false).getCount() == 10, "no plan yet");
        plan(machine, Items.WHEAT_SEEDS, 1);
        h.assertTrue(machine.outside.extractItem(QUARTER, 1, false).isEmpty(), "seeds stay");
        machine.useSeed(QUARTER);
        h.assertTrue(machine.items.plan(QUARTER) == Items.WHEAT_SEEDS && machine.outside.insertItem(QUARTER, seeds, false).isEmpty(), "it takes more of them");
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        CultivatorMenu menu = (CultivatorMenu) machine.createMenu(1, player.getInventory(), player);
        menu.clicked(QUARTER, 0, ClickType.PICKUP, player);
        h.assertTrue(menu.getCarried().getCount() == 10 && machine.items.plan(QUARTER) == Items.AIR, "a player took all of it");
        menu.clicked(QUARTER, 0, ClickType.PICKUP, player);
        machine.useSeed(QUARTER);
        machine.items.extractItem(QUARTER, 64, false);
        h.assertTrue(machine.items.plan(QUARTER) == Items.WHEAT_SEEDS, "the machine only waits for more");
        menu.clicked(QUARTER, 0, ClickType.PICKUP, player);
        h.assertTrue(machine.items.plan(QUARTER) == Items.AIR, "a click takes the plan away");
        player.getInventory().clearContent();
        menu.setCarried(ItemStack.EMPTY);
        plan(machine, Items.WHEAT_SEEDS, 60);
        player.getInventory().setItem(9, new ItemStack(Items.WHEAT_SEEDS, 10)); // the first slot of the player
        menu.quickMoveStack(player, CultivatorInventory.SLOTS);
        h.assertTrue(machine.items.getStackInSlot(QUARTER).getCount() == 64 && player.getInventory().getItem(9).getCount() == 6 && machine.items.plan(0) == Items.AIR, "the rest makes no new plan");
        machine.items.extractItem(QUARTER, 64, false);
        machine.hasSeeds(QUARTER);
        player.getInventory().setItem(9, new ItemStack(Items.CARROT, 10));
        menu.quickMoveStack(player, CultivatorInventory.SLOTS);
        h.assertTrue(machine.items.plan(0) == Items.CARROT && machine.items.plan(QUARTER) == Items.WHEAT_SEEDS, "not over another plan");
        h.assertTrue(!menu.canTakeItemForPickAll(new ItemStack(Items.CARROT), menu.getSlot(0)), "a double click ends no plan");
        h.assertTrue(menu.lacksSeeds(QUARTER), "seeds are missing");
        machine.items.forget(QUARTER);
        h.assertTrue(!menu.lacksSeeds(QUARTER), "but not without a plan");
        machine.items.forget(0);
        for (Item item : List.of(Items.TORCHFLOWER_SEEDS, Items.STONE, Items.POPPY, Items.MANGROVE_PROPAGULE)) {
            h.assertTrue(!machine.items.isItemValid(QUARTER, new ItemStack(item)), item + " is no plan");
        }
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void brokenCultivatorDropsEverything(GameTestHelper h) {
        CultivatorBlockEntity machine = machine(h);
        plan(machine, Items.WHEAT_SEEDS, 7);
        machine.store(QUARTER, List.of(new ItemStack(Items.WHEAT, 5)));
        h.setBlock(AT, Blocks.AIR);
        h.assertItemEntityCountIs(Items.WHEAT, AT, 2, 5);
        h.assertItemEntityCountIs(Items.WHEAT_SEEDS, AT, 2, 7);
        h.killAllEntities();
        h.succeed();
    }

    /** One quarter for each odd crop: pools of lava, open sky, a dark hall and Mars Dust. At noon Moonbells get nothing, at night all four fill their quarters and are harvested. */
    @GameTest(template = EMPTY, batch = "odd_field", timeoutTicks = 4000)
    public static void oddCropsFillALargeField(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos at = h.absolutePos(new BlockPos(0, 40, 5200));
        Field field = Field.of(at, Direction.NORTH, 3);
        List<ChunkPos> chunks = ChunkPos.rangeClosed(new ChunkPos(at), 2).toList();
        chunks.forEach(c -> level.setChunkForced(c.x, c.z, true));
        List<OddCropBlock> crops = ModBlocks.ODD_CROPS.stream().map(DeferredBlock::get).toList();
        int dark = crops.indexOf(ModBlocks.SLIME_BULB.get()), night = crops.indexOf(ModBlocks.MOONBELL.get());
        List<Item> harvests = List.of(ModItems.FIRE_PEPPER.get(), Items.GLOWSTONE_DUST, Items.SLIME_BALL, ModItems.MARS_POTATO.get());
        List<List<BlockPos>> places = new ArrayList<>();
        int[] harvested = new int[Field.QUARTERS];
        CultivatorBlockEntity[] machine = new CultivatorBlockEntity[1];
        h.setDayTime(6000);
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(chunks.stream().allMatch(c -> level.getChunkSource().getChunkNow(c.x, c.z) != null), "loads"))
                .thenExecute(() -> {
                    BlockPos.betweenClosed(at.offset(-24, -2, -22), at.offset(24, -1, 26)).forEach(pos -> level.setBlock(pos, Blocks.DIRT.defaultBlockState(), STILL));
                    for (int quarter = 0; quarter < Field.QUARTERS; quarter++) {
                        List<BlockPos> free = new ArrayList<>();
                        for (int place = 0; place < field.places(); place++) {
                            if (!field.isInTower(place)) {
                                free.add(field.place(quarter, place));
                            }
                        }
                        places.add(free);
                    }
                    places.get(crops.indexOf(ModBlocks.MARS_POTATO.get())).forEach(pos -> level.setBlock(pos.below(), ModBlocks.MARS_DUST.get().defaultBlockState(), STILL));
                    places.get(crops.indexOf(ModBlocks.FIRE_PEPPER.get())).stream().filter(pos -> Math.floorMod(pos.getX(), 5) == 0 && Math.floorMod(pos.getZ(), 5) == 0)
                            .forEach(pos -> level.setBlock(pos.below(), Blocks.LAVA.defaultBlockState(), STILL));
                    CultivatorBlock.SIZES.get(2).forEach(at, Direction.NORTH, (pos, part) -> level.setBlockAndUpdate(pos, part.block() == null ? Blocks.AIR.defaultBlockState() : part.block().get().defaultBlockState()));
                    level.setBlockAndUpdate(at, ModBlocks.CULTIVATOR.get().defaultBlockState());
                    for (BlockPos pos : places.get(dark)) {
                        level.setBlock(pos.above(3), Blocks.STONE.defaultBlockState(), STILL);
                        for (BlockPos wall : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 3, 1))) {
                            if (level.getBlockState(wall).isAir() && !places.get(dark).contains(wall.atY(at.getY()))) {
                                level.setBlock(wall, Blocks.STONE.defaultBlockState(), STILL);
                            }
                        }
                    }
                    places.forEach(quarter -> quarter.removeIf(pos -> !level.getBlockState(pos).isAir() || !level.getFluidState(pos.below()).isEmpty()));
                    machine[0] = (CultivatorBlockEntity) level.getBlockEntity(at);
                    for (int quarter = 0; quarter < Field.QUARTERS; quarter++) {
                        machine[0].items.setStackInSlot(quarter, new ItemStack(crops.get(quarter), 64));
                    }
                })
                .thenWaitUntil(() -> h.assertTrue(places.get(dark).stream().allMatch(pos -> level.getRawBrightness(pos, 0) <= 7), "should be dark"))
                .thenExecute(() -> {
                    machine[0].look(level);
                    farm(machine[0], field, harvests, harvested);
                    int[] water = farm(machine[0], field, harvests, harvested);
                    for (int round = 0; round < 60; round++) {
                        farm(machine[0], field, harvests, harvested);
                    }
                    for (int quarter = 0; quarter < Field.QUARTERS; quarter++) {
                        h.assertTrue(quarter == night ? harvested[quarter] == 0 && water[quarter] == 0 : harvested[quarter] > places.get(quarter).size() && water[quarter] > 0,
                                crops.get(quarter) + " at noon: " + harvested[quarter] + " harvested, " + water[quarter] + " mB");
                    }
                    h.setDayTime(18000);
                })
                .thenExecuteAfter(3, () -> {
                    for (int round = 0; round < 60; round++) {
                        farm(machine[0], field, harvests, harvested);
                    }
                    for (int quarter = 0; quarter < Field.QUARTERS; quarter++) {
                        OddCropBlock crop = crops.get(quarter);
                        List<BlockPos> bare = places.get(quarter).stream().filter(pos -> !level.getBlockState(pos).is(crop)).toList();
                        h.assertTrue(harvested[quarter] > places.get(quarter).size() && bare.isEmpty(), crop + ": " + harvested[quarter] + " harvested, nothing at " + bare);
                    }
                })
                .thenWaitUntil(() -> h.assertTrue(machine[0].state() == CultivatorBlockEntity.State.RUNNING, "has all it needs, but " + machine[0].state()))
                .thenExecute(() -> {
                    h.setDayTime(6000);
                    BlockPos.betweenClosed(at.offset(-24, -2, -22), at.offset(24, 4, 26)).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), STILL | Block.UPDATE_SUPPRESS_DROPS));
                    chunks.forEach(c -> level.setChunkForced(c.x, c.z, false));
                })
                .thenSucceed();
    }

    /** One round over all of it, with plenty of everything. Returns how much water each quarter took. */
    private static int[] farm(CultivatorBlockEntity machine, Field field, List<Item> harvests, int[] harvested) {
        int[] water = new int[Field.QUARTERS];
        for (int quarter = 0; quarter < Field.QUARTERS; quarter++) {
            for (int place = 0; place < field.places(); place++) {
                if (field.isInTower(place)) {
                    continue;
                }
                machine.energy.set(machine.energy.capacity());
                machine.water.fill(new FluidStack(Fluids.WATER, CultivatorBlockEntity.CAPACITY), IFluidHandler.FluidAction.EXECUTE);
                machine.visit((ServerLevel) machine.getLevel(), field, quarter, place);
                water[quarter] += CultivatorBlockEntity.CAPACITY - machine.water.getFluidAmount();
                harvested[quarter] += harvested(machine, harvests.get(quarter));
                for (int slot = CultivatorInventory.OUTPUT; slot < CultivatorInventory.SLOTS; slot++) {
                    machine.items.setStackInSlot(slot, ItemStack.EMPTY);
                }
            }
        }
        return water;
    }
}
