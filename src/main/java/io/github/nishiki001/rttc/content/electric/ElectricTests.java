package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.steam.BoilerBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricMachineBlock;
import io.github.nishiki001.rttc.electric.ElectricNetwork;
import io.github.nishiki001.rttc.electric.ElectricNetworks;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.machine.RecipeMachineBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ElectricTests {
    private static final String EMPTY = "empty";
    private static final int INPUT = RecipeMachineBlockEntity.INPUT, OUTPUT = RecipeMachineBlockEntity.OUTPUT;

    private ElectricTests() {}

    /** Blocks that are put down like a player does, so that cables connect. */
    private static void place(GameTestHelper h, BlockPos pos, Block block) {
        h.setBlock(pos, block);
        BlockPos at = h.absolutePos(pos);
        h.getLevel().setBlockAndUpdate(at, Block.updateFromNeighbourShapes(h.getLevel().getBlockState(at), h.getLevel(), at));
    }

    private static void cables(GameTestHelper h, Block cable, BlockPos from, int count) {
        for (int i = 0; i < count; i++) {
            place(h, from.east(i), cable);
        }
    }

    private static AccumulatorBlockEntity accumulator(GameTestHelper h, BlockPos pos, int joules) {
        place(h, pos, ModBlocks.ACCUMULATOR.get());
        AccumulatorBlockEntity accumulator = h.getBlockEntity(pos);
        accumulator.energy.set(joules);
        return accumulator;
    }

    /** With its shaft at the south, and a steam engine there that has steam. */
    private static DynamoBlockEntity dynamo(GameTestHelper h, BlockPos pos) {
        h.setBlock(pos, ModBlocks.DYNAMO.get());
        BlockPos engine = pos.south(), boiler = engine.south();
        h.setBlock(boiler, ModBlocks.BOILER.get());
        BlockEntity full = h.getBlockEntity(boiler);
        CompoundTag tag = full.saveWithoutMetadata(h.getLevel().registryAccess());
        tag.putInt("steam", BoilerBlockEntity.FULL);
        full.loadWithComponents(tag, h.getLevel().registryAccess());
        h.setBlock(engine, ModBlocks.STEAM_ENGINE.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.NORTH));
        return h.getBlockEntity(pos);
    }

    private static Container slots(GameTestHelper h, BlockPos pos) {
        return h.getBlockEntity(pos);
    }

    private static ElectricNetwork network(GameTestHelper h, BlockPos pos) {
        return ElectricNetworks.at(h.getLevel(), h.absolutePos(pos));
    }

    private static void near(GameTestHelper h, double is, double should, String what) {
        h.assertTrue(Math.abs(is - should) <= should * 0.02 + 1, what + " should be " + should + ", is " + is);
    }

    private static void makes(GameTestHelper h, Block machine, Item in, Item out, int count) {
        BlockPos at = new BlockPos(3, 2, 3);
        cables(h, ModBlocks.COPPER_CABLE.get(), new BlockPos(2, 2, 3), 1);
        accumulator(h, new BlockPos(1, 2, 3), 100_000);
        place(h, at, machine);
        Container slots = h.getBlockEntity(at);
        slots.setItem(INPUT, new ItemStack(in));
        h.succeedWhen(() -> {
            ItemStack made = slots.getItem(OUTPUT);
            h.assertTrue(made.is(out) && made.getCount() == count && slots.getItem(INPUT).isEmpty(), "should make " + count + " " + out + ", has " + made);
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 260)
    public static void maceratorDoublesOre(GameTestHelper h) {
        makes(h, ModBlocks.MACERATOR.get(), Items.RAW_IRON, ModItems.CRUSHED_IRON.get(), 2);
    }

    @GameTest(template = EMPTY, timeoutTicks = 260)
    public static void maceratorMills(GameTestHelper h) {
        makes(h, ModBlocks.MACERATOR.get(), Items.BONE, Items.BONE_MEAL, 6);
    }

    @GameTest(template = EMPTY, timeoutTicks = 160)
    public static void electricFurnaceSmeltsIron(GameTestHelper h) {
        makes(h, ModBlocks.ELECTRIC_FURNACE.get(), ModItems.CRUSHED_IRON.get(), Items.IRON_INGOT, 1);
    }

    @GameTest(template = EMPTY, timeoutTicks = 160)
    public static void electricFurnaceCooks(GameTestHelper h) {
        makes(h, ModBlocks.ELECTRIC_FURNACE.get(), Items.BEEF, Items.COOKED_BEEF, 1);
    }

    @GameTest(template = EMPTY, timeoutTicks = 140)
    public static void pressMakesOnePlateOfOneIngot(GameTestHelper h) {
        makes(h, ModBlocks.PLATE_PRESS.get(), ModItems.STEEL_INGOT.get(), ModItems.STEEL_PLATE.get(), 1);
    }

    /** What leaves the accumulator arrives, but for 1% for every block of cable; and nothing goes in or out while nothing works. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void cablesLosePower(GameTestHelper h) {
        AccumulatorBlockEntity accumulator = accumulator(h, new BlockPos(0, 2, 3), 100_000);
        cables(h, ModBlocks.COPPER_CABLE.get(), new BlockPos(1, 2, 3), 5);
        BlockPos at = new BlockPos(6, 2, 3);
        place(h, at, ModBlocks.MACERATOR.get());
        h.runAfterDelay(30, () -> {
            h.assertTrue(accumulator.energy.energy() == 100_000, "nothing works, so nothing should be used");
            slots(h, at).setItem(INPUT, new ItemStack(Items.RAW_IRON));
            h.runAfterDelay(100, () -> {
                near(h, 100_000 - accumulator.energy.energy(), 101 * MaceratorBlockEntity.WATTS / 20.0 / 0.95, "energy used");
                h.assertTrue(h.getBlockState(at).getValue(ElectricMachineBlock.LIT), "should look busy");
                h.succeed();
            });
        });
    }

    /** 1200 W for two machines that want 600 and 1200: both go on, both slower. And the shaft stops needing power when nothing works. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void machinesShareAndDynamoRests(GameTestHelper h) {
        BlockPos dynamo = new BlockPos(3, 2, 3), macerator = new BlockPos(1, 2, 3), press = new BlockPos(5, 2, 3);
        dynamo(h, dynamo);
        cables(h, ModBlocks.COPPER_CABLE.get(), new BlockPos(1, 3, 3), 5);
        place(h, macerator, ModBlocks.MACERATOR.get());
        place(h, press, ModBlocks.PLATE_PRESS.get());
        h.runAfterDelay(100, () -> {
            h.assertTrue(KineticNetworks.at(h.getLevel(), h.absolutePos(dynamo)).demand() == 0, "nothing works, so the shaft should turn freely");
            slots(h, macerator).setItem(INPUT, new ItemStack(Items.RAW_IRON, 64));
            slots(h, press).setItem(INPUT, new ItemStack(Items.IRON_INGOT, 64));
            h.runAfterDelay(100, () -> {
                int got = h.<MaceratorBlockEntity>getBlockEntity(macerator).port.received(), pressGot = h.<PlatePressBlockEntity>getBlockEntity(press).port.received();
                near(h, pressGot, got * 2, "what the press gets");
                h.assertTrue(got > 360 && got < 400, "should get two thirds of 600 W, less what the cables lose; got " + got);
                h.succeed();
            });
        });
    }

    /** The dynamo's rest goes into the accumulator, which keeps it as an item. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void accumulatorKeepsTheRest(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 1);
        dynamo(h, new BlockPos(1, 2, 1));
        AccumulatorBlockEntity accumulator = accumulator(h, at, 0);
        cables(h, ModBlocks.INSULATED_COPPER_CABLE.get(), new BlockPos(2, 2, 1), 1);
        h.runAfterDelay(100, () -> {
            double energy = accumulator.energy.energy();
            h.assertTrue(energy > 3500 && energy <= 6000, "should have 60 J a tick from soon after the start, has " + energy);
            ItemStack drop = Block.getDrops(h.getBlockState(at), h.getLevel(), h.absolutePos(at), accumulator).getFirst();
            near(h, drop.getOrDefault(ModDataComponents.ENERGY, 0), energy, "in the item");
            h.assertTrue(h.getBlockState(at).getValue(AccumulatorBlock.CHARGE) == 1, "its front should show something");
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void lampShinesUntilRedstone(GameTestHelper h) {
        BlockPos lamp = new BlockPos(3, 2, 3);
        accumulator(h, new BlockPos(1, 2, 3), 10_000);
        cables(h, ModBlocks.COPPER_CABLE.get(), new BlockPos(2, 2, 3), 1);
        place(h, lamp, ModBlocks.LAMP.get());
        h.runAfterDelay(60, () -> {
            h.assertBlockProperty(lamp, LampBlock.LIT, true);
            h.setBlock(lamp.above(), Blocks.REDSTONE_BLOCK);
            h.runAfterDelay(5, () -> {
                h.assertBlockProperty(lamp, LampBlock.LIT, false);
                h.setBlock(lamp.above(), Blocks.AIR);
                h.setBlock(new BlockPos(2, 2, 3), Blocks.AIR); // it has a little left, but not for long
                h.runAfterDelay(50, () -> {
                    h.assertBlockProperty(lamp, LampBlock.LIT, false);
                    h.succeed();
                });
            });
        });
    }

    /** Only while power flows, and only without insulation. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void bareCablesShock(GameTestHelper h) {
        accumulator(h, new BlockPos(0, 2, 3), 100_000);
        for (int x = 1; x < 6; x++) {
            h.setBlock(new BlockPos(x, 1, 3), Blocks.STONE);
        }
        cables(h, ModBlocks.COPPER_CABLE.get(), new BlockPos(1, 2, 3), 2);
        cables(h, ModBlocks.INSULATED_COPPER_CABLE.get(), new BlockPos(3, 2, 3), 2);
        BlockPos at = new BlockPos(5, 2, 3);
        place(h, at, ModBlocks.MACERATOR.get());
        Pig onBare = h.spawnWithNoFreeWill(EntityType.PIG, 1.9F, 2.7F, 3.5F), onInsulated = h.spawnWithNoFreeWill(EntityType.PIG, 4.4F, 2.7F, 3.5F);
        h.runAfterDelay(40, () -> {
            h.assertTrue(onBare.getHealth() == onBare.getMaxHealth(), "nothing flows yet");
            slots(h, at).setItem(INPUT, new ItemStack(Items.RAW_IRON, 8));
            h.runAfterDelay(40, () -> {
                h.assertTrue(onBare.getHealth() < onBare.getMaxHealth(), "should hurt");
                h.assertTrue(onInsulated.getHealth() == onInsulated.getMaxHealth(), "should not hurt");
                h.succeed();
            });
        });
    }

    /** Taking a cable away stops what is behind it, and putting it back starts it again. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void cutCableStops(GameTestHelper h) {
        BlockPos cut = new BlockPos(3, 2, 3), at = new BlockPos(5, 2, 3);
        accumulator(h, new BlockPos(1, 2, 3), 100_000);
        cables(h, ModBlocks.COPPER_CABLE.get(), new BlockPos(2, 2, 3), 3);
        place(h, at, ModBlocks.MACERATOR.get());
        MaceratorBlockEntity macerator = h.getBlockEntity(at);
        macerator.setItem(INPUT, new ItemStack(Items.RAW_IRON, 8));
        h.runAfterDelay(40, () -> {
            h.assertTrue(macerator.port.received() == MaceratorBlockEntity.WATTS, "should get all it wants, gets " + macerator.port.received());
            h.assertTrue(network(h, cut).size() == 3, "should be one network");
            h.setBlock(cut, Blocks.AIR);
            h.runAfterDelay(20, () -> {
                h.assertTrue(macerator.port.received() == 0, "should get nothing");
                h.assertBlockProperty(at, ElectricMachineBlock.LIT, false);
                place(h, cut, ModBlocks.COPPER_CABLE.get());
                h.runAfterDelay(30, () -> {
                    h.assertTrue(macerator.port.received() > 0, "should go on");
                    h.succeed();
                });
            });
        });
    }

    /** What one item gives and the other gets is what the accumulator gains and loses. Through hoppers and pipes, only what is done comes out. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void accumulatorChargesAndEmpties(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        AccumulatorBlockEntity accumulator = accumulator(h, at, 50_000);
        ItemStack drill = new ItemStack(ModItems.ELECTRIC_DRILL.get()), battery = new ItemStack(ModItems.BATTERY.get());
        EnergyItem.charge(battery, 1000);
        IItemHandler top = items(h, at, Direction.UP), side = items(h, at, Direction.NORTH), bottom = items(h, at, Direction.DOWN);
        h.assertFalse(top.insertItem(0, drill, true).isEmpty(), "only batteries are emptied");
        h.assertTrue(top.insertItem(0, battery, false).isEmpty() && side.insertItem(0, drill, false).isEmpty(), "both should fit");
        h.assertTrue(bottom.extractItem(0, 1, true).isEmpty() && bottom.extractItem(1, 1, true).isEmpty(), "nothing is done yet");
        h.runAfterDelay(40, () -> {
            int charged = EnergyItem.energy(accumulator.getItem(AccumulatorBlockEntity.CHARGED));
            h.assertTrue(charged >= 3900 && charged <= 4200, "should charge with 2000 W, has " + charged);
            near(h, accumulator.energy.energy() + charged, 51_000, "all of it");
            h.assertTrue(bottom.extractItem(1, 1, false).is(ModItems.BATTERY), "the battery is empty");
            EnergyItem.full(accumulator.getItem(AccumulatorBlockEntity.CHARGED));
            h.assertTrue(bottom.extractItem(0, 1, false).is(ModItems.ELECTRIC_DRILL), "the drill is full");
            h.succeed();
        });
    }

    private static IItemHandler items(GameTestHelper h, BlockPos pos, Direction side) {
        return h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(pos), side);
    }
}
