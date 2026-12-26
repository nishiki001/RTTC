package io.github.nishiki001.rttc.content.electric;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.field.ProjectorBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.content.fluid.TankBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.content.freezer.AirCompressorBlockEntity;
import io.github.nishiki001.rttc.content.gear.BatteryItem;
import io.github.nishiki001.rttc.content.gear.WrenchItem;
import io.github.nishiki001.rttc.content.kinetic.SawBlockEntity;
import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.content.nuclear.TurbineRotor;
import io.github.nishiki001.rttc.content.pipe.PipeShapeBlock;
import io.github.nishiki001.rttc.content.scrap.RecyclerBlockEntity;
import io.github.nishiki001.rttc.content.steam.BoilerBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricMachineBlock;
import io.github.nishiki001.rttc.electric.ElectricNetwork;
import io.github.nishiki001.rttc.electric.ElectricNetworks;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.electric.SpeedCards;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.kinetic.DirectionalMachineBlock;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.TestPower;
import io.github.nishiki001.rttc.machine.PanelMenu;
import io.github.nishiki001.rttc.machine.RecipeMachineBlockEntity;
import io.github.nishiki001.rttc.multiblock.ItemHatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.registry.ModAttachments;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModRecipes;
import io.github.nishiki001.rttc.rope.RopeEnd;
import io.github.nishiki001.rttc.rope.RopeItem;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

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
        return dynamo(h, pos, ModBlocks.DYNAMO.get());
    }

    private static DynamoBlockEntity dynamo(GameTestHelper h, BlockPos pos, Block dynamo) {
        h.setBlock(pos, dynamo);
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

    /** Some ores have a little of a rarer metal in them, which gets a slot of its own; if that is taken, the machine waits. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void maceratorFindsRareMetals(GameTestHelper h) {
        var recipes = h.getLevel().getRecipeManager();
        for (Item raw : List.of(Items.RAW_IRON, Items.RAW_COPPER, ModItems.RAW_URANIUM.get(), Items.RAW_GOLD, ModItems.RAW_TIN.get())) {
            var extras = recipes.getRecipeFor(ModRecipes.MACERATING.get(), new SingleRecipeInput(new ItemStack(raw)), h.getLevel()).orElseThrow().value().extras();
            Item rare = raw == ModItems.RAW_URANIUM.get() ? ModItems.NEODYMIUM_DUST.get() : raw == Items.RAW_IRON || raw == Items.RAW_COPPER ? ModItems.COBALT_DUST.get() : null;
            h.assertTrue(rare == null ? extras.isEmpty() : extras.size() == 1 && extras.getFirst().stack().is(rare) && extras.getFirst().chance() < 0.5F, "what is in " + raw);
        }
        BlockPos at = new BlockPos(3, 2, 3);
        cables(h, ModBlocks.COPPER_CABLE.get(), new BlockPos(2, 2, 3), 1);
        accumulator(h, new BlockPos(1, 2, 3), 100_000);
        place(h, at, ModBlocks.MACERATOR.get());
        MaceratorBlockEntity macerator = h.getBlockEntity(at);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        PanelMenu menu = new PanelMenu(1, player.getInventory(), macerator);
        int extra = 1 + SpeedCards.SLOTS + 1;
        h.assertTrue(menu.slots.size() == extra + 1 + 36 && !menu.getSlot(extra).mayPlace(new ItemStack(ModItems.COBALT_DUST.get())), "should have a slot for it");
        macerator.setItem(OUTPUT + 1, new ItemStack(ModItems.NEODYMIUM_DUST.get()));
        macerator.setItem(INPUT, new ItemStack(Items.RAW_IRON));
        h.runAfterDelay(30, () -> {
            h.assertTrue(macerator.port.received() == 0, "the slot is taken by something else");
            menu.quickMoveStack(player, extra);
            h.assertTrue(macerator.getItem(OUTPUT + 1).isEmpty() && player.getInventory().contains(new ItemStack(ModItems.NEODYMIUM_DUST.get())), "should be taken out");
            h.succeedWhen(() -> h.assertTrue(macerator.getItem(OUTPUT).is(ModItems.CRUSHED_IRON.get()), "should go on"));
        });
    }

    /** Three times as fast with two cards, for four times the power. Players put them in with a shift-click, pipes can't, and they drop with the machine. */
    @GameTest(template = EMPTY, timeoutTicks = 240)
    public static void speedCards(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        place(h, at, ModBlocks.MACERATOR.get());
        MaceratorBlockEntity macerator = h.getBlockEntity(at);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.getInventory().setItem(9, new ItemStack(ModItems.SPEED_CARD.get(), 2));
        PanelMenu menu = new PanelMenu(1, player.getInventory(), macerator);
        int mine = menu.slots.size() - 36;
        menu.quickMoveStack(player, mine);
        menu.quickMoveStack(player, mine);
        h.assertTrue(player.getInventory().isEmpty() && macerator.cards().speed() == 3 && macerator.cards().power() == 4, "both cards should be in, one in each slot");
        IItemHandler pipes = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(at), Direction.UP);
        h.assertTrue(ItemHandlerHelper.insertItem(pipes, new ItemStack(ModItems.SPEED_CARD.get()), true).getCount() == 1, "a pipe should not put one in");
        for (int slot = 0; slot < pipes.getSlots(); slot++) {
            h.assertFalse(pipes.getStackInSlot(slot).is(ModItems.SPEED_CARD), "a pipe should not see them");
        }
        macerator.setItem(INPUT, new ItemStack(Items.RAW_GOLD, 3));
        double[] given = new double[1];
        h.onEachTick(() -> {
            double joules = macerator.port.wanted();
            macerator.port.give(joules, 0);
            given[0] += joules;
        });
        h.runAfterDelay(MaceratorBlockEntity.TICKS + 5, () -> {
            h.assertTrue(macerator.getItem(INPUT).isEmpty() && macerator.getItem(OUTPUT).getCount() == 6, "three in the time of one: " + macerator.getItem(OUTPUT));
            double one = MaceratorBlockEntity.WATTS / 20.0 * MaceratorBlockEntity.TICKS, most = 2 * 4 * MaceratorBlockEntity.WATTS / 20.0;
            h.assertTrue(given[0] >= 4 * one - 1 && given[0] <= 4 * one + most + 1, "each takes 4/3 of the energy, altogether " + given[0]);
            h.setBlock(at, Blocks.AIR);
            h.assertItemEntityCountIs(ModItems.SPEED_CARD.get(), at, 2, 2);
            h.succeed();
        });
    }

    /** Four times as fast needs an energy store of eight times the size, also after a reload. */
    @GameTest(template = EMPTY)
    public static void speedCardsAreSaved(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        place(h, at, ModBlocks.AIR_COMPRESSOR.get());
        AirCompressorBlockEntity compressor = h.getBlockEntity(at);
        double small = compressor.energy.capacity();
        for (int slot = 0; slot < SpeedCards.SLOTS; slot++) {
            compressor.cards().setStackInSlot(slot, new ItemStack(ModItems.SPEED_CARD.get()));
        }
        compressor.energy.set(Double.MAX_VALUE);
        var tag = compressor.saveWithoutMetadata(h.getLevel().registryAccess());
        AirCompressorBlockEntity loaded = new AirCompressorBlockEntity(h.absolutePos(at), compressor.getBlockState());
        loaded.loadWithComponents(tag, h.getLevel().registryAccess());
        h.assertTrue(loaded.cards().speed() == 4 && loaded.energy.energy() == 8 * small, "should have its cards and energy, has " + loaded.energy.energy());
        loaded.cards().setStackInSlot(0, ItemStack.EMPTY);
        h.assertTrue(loaded.energy.energy() == 4 * small, "what has no room without a card is gone");
        h.runAfterDelay(22, () -> {
            h.assertTrue(compressor.outlet.getFluidInTank(0).getAmount() >= 4 * AirCompressorBlockEntity.AIR, "four times the air, not " + compressor.outlet.getFluidInTank(0).getAmount());
            h.succeed();
        });
    }

    /** On one steam engine with 2000 Nm. */
    private static void dynamoMakes(GameTestHelper h, Block block, DynamoMagnet magnet) {
        BlockPos at = new BlockPos(3, 2, 3);
        DynamoBlockEntity dynamo = dynamo(h, at, block);
        h.runAfterDelay(40, () -> {
            h.assertTrue(dynamo.demand() == magnet.power, "should want " + magnet.power + " Nm, wants " + dynamo.demand());
            dynamo.store().set(0);
            h.runAfterDelay(20, () -> {
                near(h, dynamo.store().energy(), magnet.watts * 4, "the energy of a second");
                h.succeed();
            });
        });
    }

    @GameTest(template = EMPTY)
    public static void cobaltDynamoMakesMore(GameTestHelper h) {
        dynamoMakes(h, ModBlocks.COBALT_DYNAMO.get(), DynamoMagnet.COBALT);
    }

    @GameTest(template = EMPTY)
    public static void neodymiumDynamoTakesAWholeEngine(GameTestHelper h) {
        dynamoMakes(h, ModBlocks.NEODYMIUM_DYNAMO.get(), DynamoMagnet.NEODYMIUM);
    }

    /** Two of the best want more than one engine has. */
    @GameTest(template = EMPTY)
    public static void tooManyDynamosStall(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        DynamoBlockEntity dynamo = dynamo(h, at, ModBlocks.NEODYMIUM_DYNAMO.get());
        h.setBlock(at.north(), ModBlocks.NEODYMIUM_DYNAMO.get());
        h.runAfterDelay(40, () -> {
            h.assertTrue(KineticNetworks.at(h.getLevel(), h.absolutePos(at)).isStalled() && dynamo.store().energy() == 0, "should stall and make nothing");
            h.succeed();
        });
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

    /** Out of a bucket of brine, and out of nothing less. */
    @GameTest(template = EMPTY)
    public static void electrolyzerMakesSodium(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        place(h, at, ModBlocks.ELECTROLYZER.get());
        ElectrolyzerBlockEntity electrolyzer = h.getBlockEntity(at);
        electrolyzer.fluids.fill(new FluidStack(ModFluids.BRINE.source, FluidType.BUCKET_VOLUME / 2), IFluidHandler.FluidAction.EXECUTE);
        runElectrolyzer(electrolyzer);
        h.assertTrue(electrolyzer.getItem(OUTPUT).isEmpty() && electrolyzer.liquid.getFluidAmount() == FluidType.BUCKET_VOLUME / 2, "half a bucket should wait");
        electrolyzer.fluids.fill(new FluidStack(ModFluids.BRINE.source, FluidType.BUCKET_VOLUME / 2), IFluidHandler.FluidAction.EXECUTE);
        runElectrolyzer(electrolyzer);
        ItemStack made = electrolyzer.getItem(OUTPUT);
        h.assertTrue(made.is(ModItems.SODIUM) && made.getCount() == 2 && electrolyzer.liquid.isEmpty(), "a bucket should make 2 sodium, has " + made);
        h.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 260)
    public static void electrolyzerMakesLithium(GameTestHelper h) {
        makes(h, ModBlocks.ELECTROLYZER.get(), Items.CLAY, ModItems.LITHIUM.get(), 1);
    }

    private static void runElectrolyzer(ElectrolyzerBlockEntity electrolyzer) {
        runElectrolyzer(electrolyzer, ElectrolyzerBlockEntity.TICKS);
    }

    private static void runElectrolyzer(ElectrolyzerBlockEntity electrolyzer, int ticks) {
        for (int i = 0; i < ticks; i++) {
            electrolyzer.port.give(ElectrolyzerBlockEntity.WATTS / 20.0, 0);
            electrolyzer.serverTick();
        }
    }

    /** After the button water gives a little deuterium and no oxygen. What was in the tank escapes, so the two never mix. */
    @GameTest(template = EMPTY)
    public static void electrolyzerKeepsDeuterium(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        place(h, at, ModBlocks.ELECTROLYZER.get());
        ElectrolyzerBlockEntity electrolyzer = h.getBlockEntity(at);
        electrolyzer.bucketTank().fill(new FluidStack(Fluids.WATER, 2000), IFluidHandler.FluidAction.EXECUTE);
        runElectrolyzer(electrolyzer);
        h.assertTrue(electrolyzer.tank.getFluid().is(ModFluids.OXYGEN), "oxygen at first");
        electrolyzer.keepDeuterium(true);
        h.assertTrue(electrolyzer.tank.isEmpty(), "the oxygen should escape");
        runElectrolyzer(electrolyzer);
        h.assertTrue(electrolyzer.tank.getFluid().is(ModFluids.DEUTERIUM) && electrolyzer.tank.getFluidAmount() == ElectrolyzerBlockEntity.DEUTERIUM, "should hold 20 mB of deuterium");
        h.succeed();
    }

    /** Water in the tank gives 1000 mB oxygen and no item, moon dust gives moon rock and 250 mB; lava and oxygen are refused, pipes can't drain input liquid, full oxygen never stops it, it pushes out and is saved. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void electrolyzerMakesOxygen(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        place(h, at, ModBlocks.ELECTROLYZER.get());
        ElectrolyzerBlockEntity electrolyzer = h.getBlockEntity(at);
        h.assertFalse(electrolyzer.accepts(new ItemStack(Items.WATER_BUCKET)), "water bucket is no longer an item recipe");
        for (Direction side : Direction.values()) {
            IFluidHandler handler = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(at), side);
            h.assertTrue(handler != null && handler.fill(new FluidStack(ModFluids.OXYGEN, 1000), IFluidHandler.FluidAction.EXECUTE) == 0, "refuses oxygen on " + side);
            h.assertTrue(handler.fill(new FluidStack(Fluids.LAVA, 1000), IFluidHandler.FluidAction.EXECUTE) == 0, "refuses lava on " + side);
        }
        IFluidHandler handler = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(at), Direction.UP);
        h.assertTrue(handler.fill(new FluidStack(Fluids.WATER, 999), IFluidHandler.FluidAction.EXECUTE) == 999, "accepts water");
        for (Direction side : Direction.values()) {
            IFluidHandler sideHandler = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(at), side);
            h.assertTrue(sideHandler.drain(1000, IFluidHandler.FluidAction.EXECUTE).isEmpty()
                    && sideHandler.drain(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE).isEmpty(), "pipes cannot draw liquid back out on " + side);
        }
        runElectrolyzer(electrolyzer);
        h.assertTrue(electrolyzer.liquid.getFluidAmount() == 999 && electrolyzer.tank.isEmpty() && electrolyzer.port.wanted() <= 0, "999 mB does nothing");

        h.assertTrue(handler.fill(new FluidStack(Fluids.WATER, 1), IFluidHandler.FluidAction.EXECUTE) == 1, "tops up to 1000 mB");
        runElectrolyzer(electrolyzer);
        h.assertTrue(electrolyzer.liquid.isEmpty() && electrolyzer.getItem(OUTPUT).isEmpty() && electrolyzer.getItem(OUTPUT + 1).isEmpty(), "water leaves no item");
        h.assertTrue(handler.getFluidInTank(1).is(ModFluids.OXYGEN) && handler.getFluidInTank(1).getAmount() == 1000, "and makes 1000 mB oxygen");

        LevelChunk chunk = h.getLevel().getChunkAt(h.absolutePos(at));
        chunk.setUnsaved(false);
        FluidStack drained = handler.drain(250, IFluidHandler.FluidAction.EXECUTE);
        h.assertTrue(drained.is(ModFluids.OXYGEN) && drained.getAmount() == 250 && chunk.isUnsaved(), "draining should mark the chunk");
        CompoundTag saved = electrolyzer.saveWithoutMetadata(h.getLevel().registryAccess());
        handler.drain(750, IFluidHandler.FluidAction.EXECUTE);
        h.assertTrue(handler.getFluidInTank(1).isEmpty(), "emptied");
        electrolyzer.loadWithComponents(saved, h.getLevel().registryAccess());
        h.assertTrue(handler.getFluidInTank(1).is(ModFluids.OXYGEN) && handler.getFluidInTank(1).getAmount() == 750, "tank should be saved");

        electrolyzer.setItem(INPUT, new ItemStack(ModBlocks.MOON_DUST.get()));
        runElectrolyzer(electrolyzer);
        h.assertTrue(electrolyzer.getItem(OUTPUT).is(ModItems.MOON_ROCK) && handler.getFluidInTank(1).getAmount() == 1000, "moon dust gives moon rock and 250 mB");

        electrolyzer.tank.setFluid(new FluidStack(ModFluids.OXYGEN, ElectrolyzerBlockEntity.CAPACITY));
        handler.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);
        runElectrolyzer(electrolyzer);
        h.assertTrue(electrolyzer.liquid.isEmpty() && electrolyzer.tank.getFluidAmount() == ElectrolyzerBlockEntity.CAPACITY, "full oxygen tank must not stop it");

        h.setBlock(at.east(), ModBlocks.TANKS.get(TankMaterial.GLASS).get());
        h.runAfterDelay(25, () -> {
            TankBlockEntity next = h.getBlockEntity(at.east());
            h.assertTrue(next.tank.isEmpty() && electrolyzer.tank.getFluidAmount() == ElectrolyzerBlockEntity.CAPACITY, "the oxygen should stay until a pipe takes it, " + next.tank.getFluidAmount() + " went next door");
            h.succeed();
        });
    }

    /** Lunar Solution gives 2 titanium piles a bucket and extras only ever neodymium; full output stops it and loses nothing; codec refuses invalid recipes. */
    @GameTest(template = EMPTY)
    public static void electrolyzerSplitsLunarSolution(GameTestHelper h) {
        var ops = RegistryOps.create(JsonOps.INSTANCE, h.getLevel().registryAccess());
        var codec = ModRecipes.ELECTROLYZING_SERIALIZER.get().codec().codec();
        h.assertTrue(codec.parse(ops, JsonParser.parseString("{\"fluid\":{\"id\":\"minecraft:water\",\"amount\":1000},\"oxygen\":1000}")).isSuccess(), "valid fluid recipe");
        h.assertTrue(codec.parse(ops, JsonParser.parseString("{\"ingredient\":{\"item\":\"minecraft:clay\"},\"fluid\":{\"id\":\"minecraft:water\",\"amount\":1000},\"oxygen\":1000}")).isError(), "cannot have both inputs");
        h.assertTrue(codec.parse(ops, JsonParser.parseString("{\"oxygen\":1000}")).isError(), "cannot have neither input");
        h.assertTrue(codec.parse(ops, JsonParser.parseString("{\"fluid\":{\"id\":\"minecraft:water\",\"amount\":1000}}")).isError(), "needs at least one product");

        BlockPos at = new BlockPos(3, 2, 3);
        place(h, at, ModBlocks.ELECTROLYZER.get());
        ElectrolyzerBlockEntity electrolyzer = h.getBlockEntity(at);
        IFluidHandler handler = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(at), Direction.NORTH);
        for (int bucket = 1; bucket <= 20; bucket++) {
            h.assertTrue(handler.fill(new FluidStack(ModFluids.LUNAR_SOLUTION.source, FluidType.BUCKET_VOLUME), IFluidHandler.FluidAction.EXECUTE) == FluidType.BUCKET_VOLUME, "takes Lunar Solution");
            runElectrolyzer(electrolyzer);
            ItemStack main = electrolyzer.getItem(OUTPUT), extra = electrolyzer.getItem(OUTPUT + 1);
            h.assertTrue(electrolyzer.liquid.isEmpty() && main.is(ModItems.TITANIUM_PILE) && main.getCount() == bucket * 2, "exactly 2 titanium piles a bucket, got " + main);
            h.assertTrue(extra.isEmpty() || extra.is(ModItems.NEODYMIUM_PILE), "extras only ever neodymium, got " + extra);
        }

        electrolyzer.setItem(OUTPUT, new ItemStack(ModItems.TITANIUM_PILE.get(), 64));
        electrolyzer.setItem(OUTPUT + 1, ItemStack.EMPTY);
        handler.fill(new FluidStack(ModFluids.LUNAR_SOLUTION.source, FluidType.BUCKET_VOLUME), IFluidHandler.FluidAction.EXECUTE);
        runElectrolyzer(electrolyzer);
        h.assertTrue(electrolyzer.liquid.getFluidAmount() == FluidType.BUCKET_VOLUME && electrolyzer.port.wanted() <= 0, "full main output stops it and loses nothing");

        electrolyzer.setItem(OUTPUT, ItemStack.EMPTY);
        electrolyzer.setItem(OUTPUT + 1, new ItemStack(ModItems.NEODYMIUM_PILE.get(), 64));
        runElectrolyzer(electrolyzer);
        h.assertTrue(electrolyzer.liquid.getFluidAmount() == FluidType.BUCKET_VOLUME && electrolyzer.getItem(OUTPUT).isEmpty() && electrolyzer.port.wanted() <= 0, "full extra output stops it and loses nothing");
        h.succeed();
    }

    /** Item goes before liquid without carrying progress; draining or swapping liquid resets progress; saving and loading halfway keeps it. */
    @GameTest(template = EMPTY)
    public static void electrolyzerPrefersItemsAndResetsLiquid(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        place(h, at, ModBlocks.ELECTROLYZER.get());
        ElectrolyzerBlockEntity electrolyzer = h.getBlockEntity(at);
        int half = ElectrolyzerBlockEntity.TICKS / 2;

        electrolyzer.fluids.fill(new FluidStack(Fluids.WATER, FluidType.BUCKET_VOLUME), IFluidHandler.FluidAction.EXECUTE);
        electrolyzer.setItem(INPUT, new ItemStack(Items.CLAY));
        runElectrolyzer(electrolyzer);
        h.assertTrue(electrolyzer.getItem(INPUT).isEmpty() && electrolyzer.getItem(OUTPUT).is(ModItems.LITHIUM) && electrolyzer.getItem(OUTPUT).getCount() == 1, "item runs first");
        h.assertTrue(electrolyzer.liquid.getFluidAmount() == FluidType.BUCKET_VOLUME && electrolyzer.tank.isEmpty(), "water waited");
        runElectrolyzer(electrolyzer);
        h.assertTrue(electrolyzer.liquid.isEmpty() && electrolyzer.tank.getFluidAmount() == FluidType.BUCKET_VOLUME, "then water runs");

        electrolyzer.setItem(OUTPUT, ItemStack.EMPTY);
        electrolyzer.tank.setFluid(FluidStack.EMPTY);
        electrolyzer.fluids.fill(new FluidStack(Fluids.WATER, FluidType.BUCKET_VOLUME), IFluidHandler.FluidAction.EXECUTE);
        runElectrolyzer(electrolyzer, half);
        electrolyzer.setItem(INPUT, new ItemStack(Items.CLAY));
        runElectrolyzer(electrolyzer, half);
        h.assertTrue(electrolyzer.getItem(OUTPUT).isEmpty() && electrolyzer.getItem(INPUT).is(Items.CLAY), "liquid progress must not carry over to item");
        runElectrolyzer(electrolyzer, ElectrolyzerBlockEntity.TICKS - half);
        h.assertTrue(electrolyzer.getItem(OUTPUT).is(ModItems.LITHIUM) && electrolyzer.getItem(INPUT).isEmpty(), "item finishes after a full cycle");

        runElectrolyzer(electrolyzer, half);
        electrolyzer.liquid.drain(500, IFluidHandler.FluidAction.EXECUTE);
        electrolyzer.fluids.fill(new FluidStack(Fluids.WATER, 500), IFluidHandler.FluidAction.EXECUTE);
        runElectrolyzer(electrolyzer, ElectrolyzerBlockEntity.TICKS - 10);
        h.assertTrue(electrolyzer.liquid.getFluidAmount() == FluidType.BUCKET_VOLUME && electrolyzer.tank.isEmpty(), "draining halfway must reset progress");
        runElectrolyzer(electrolyzer, 10);
        h.assertTrue(electrolyzer.liquid.isEmpty() && electrolyzer.tank.getFluidAmount() == FluidType.BUCKET_VOLUME, "finishes after full time");

        electrolyzer.setItem(OUTPUT, ItemStack.EMPTY);
        electrolyzer.setItem(OUTPUT + 1, ItemStack.EMPTY);
        electrolyzer.tank.setFluid(FluidStack.EMPTY);
        electrolyzer.fluids.fill(new FluidStack(Fluids.WATER, FluidType.BUCKET_VOLUME), IFluidHandler.FluidAction.EXECUTE);
        runElectrolyzer(electrolyzer, half);
        electrolyzer.liquid.drain(FluidType.BUCKET_VOLUME, IFluidHandler.FluidAction.EXECUTE);
        electrolyzer.fluids.fill(new FluidStack(ModFluids.LUNAR_SOLUTION.source, FluidType.BUCKET_VOLUME), IFluidHandler.FluidAction.EXECUTE);
        runElectrolyzer(electrolyzer, ElectrolyzerBlockEntity.TICKS - 10);
        h.assertTrue(electrolyzer.liquid.getFluidAmount() == FluidType.BUCKET_VOLUME && electrolyzer.getItem(OUTPUT).isEmpty() && electrolyzer.tank.isEmpty(), "swapping liquid halfway must reset progress");
        runElectrolyzer(electrolyzer, 10);
        h.assertTrue(electrolyzer.liquid.isEmpty() && electrolyzer.getItem(OUTPUT).is(ModItems.TITANIUM_PILE) && electrolyzer.tank.isEmpty(), "finishes swapped liquid");

        electrolyzer.setItem(OUTPUT, ItemStack.EMPTY);
        electrolyzer.setItem(OUTPUT + 1, ItemStack.EMPTY);
        electrolyzer.tank.setFluid(FluidStack.EMPTY);
        electrolyzer.fluids.fill(new FluidStack(Fluids.WATER, FluidType.BUCKET_VOLUME), IFluidHandler.FluidAction.EXECUTE);
        runElectrolyzer(electrolyzer, half);
        CompoundTag saved = electrolyzer.saveWithoutMetadata(h.getLevel().registryAccess());
        h.setBlock(at, Blocks.AIR);
        place(h, at, ModBlocks.ELECTROLYZER.get());
        ElectrolyzerBlockEntity loaded = h.getBlockEntity(at);
        loaded.loadWithComponents(saved, h.getLevel().registryAccess());
        h.assertTrue(loaded.liquid.getFluid().is(Fluids.WATER) && loaded.liquid.getFluidAmount() == FluidType.BUCKET_VOLUME && loaded.tank.isEmpty(), "liquid restored");
        runElectrolyzer(loaded, ElectrolyzerBlockEntity.TICKS - half);
        h.assertTrue(loaded.liquid.isEmpty() && loaded.tank.getFluidAmount() == FluidType.BUCKET_VOLUME, "resumes from saved progress");
        h.succeed();
    }

    /** Buckets fill it by hand without opening the screen; lava is refused and non-bucket items fall through to the screen. */
    @GameTest(template = EMPTY)
    public static void electrolyzerTakesBucketsByHand(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3), abs = h.absolutePos(at);
        place(h, at, ModBlocks.ELECTROLYZER.get());
        ElectrolyzerBlockEntity electrolyzer = h.getBlockEntity(at);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        ItemInteractionResult water = h.getLevel().getBlockState(abs).useItemOn(player.getMainHandItem(), h.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        h.assertTrue(water.consumesAction() && player.getMainHandItem().is(Items.BUCKET)
                && electrolyzer.liquid.getFluid().is(Fluids.WATER) && electrolyzer.liquid.getFluidAmount() == FluidType.BUCKET_VOLUME, "water bucket fills and returns empty bucket");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.LAVA_BUCKET));
        ItemInteractionResult lava = h.getLevel().getBlockState(abs).useItemOn(player.getMainHandItem(), h.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        h.assertTrue(lava.consumesAction() && player.getMainHandItem().is(Items.LAVA_BUCKET)
                && electrolyzer.liquid.getFluid().is(Fluids.WATER) && electrolyzer.liquid.getFluidAmount() == FluidType.BUCKET_VOLUME, "lava bucket is refused without opening screen");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
        ItemInteractionResult empty = h.getLevel().getBlockState(abs).useItemOn(player.getMainHandItem(), h.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        h.assertTrue(empty.consumesAction() && player.getMainHandItem().is(Items.BUCKET) && electrolyzer.liquid.getFluidAmount() == FluidType.BUCKET_VOLUME, "by hand, too, only oxygen comes out");
        electrolyzer.liquid.drain(FluidType.BUCKET_VOLUME, IFluidHandler.FluidAction.EXECUTE);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModFluids.LUNAR_SOLUTION.bucket.get()));
        ItemInteractionResult solution = h.getLevel().getBlockState(abs).useItemOn(player.getMainHandItem(), h.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        h.assertTrue(solution.consumesAction() && player.getMainHandItem().is(Items.BUCKET)
                && electrolyzer.liquid.getFluid().is(ModFluids.LUNAR_SOLUTION.source) && electrolyzer.liquid.getFluidAmount() == FluidType.BUCKET_VOLUME, "lunar solution bucket fills");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CLAY));
        ItemInteractionResult kelp = h.getLevel().getBlockState(abs).useItemOn(player.getMainHandItem(), h.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        h.assertTrue(kelp == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION, "other items fall through to open the screen");
        h.succeed();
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

    /** A lit one that has just been loaded: it has a second for the power to come back. */
    @GameTest(template = EMPTY)
    public static void lampStaysLitWhenLoaded(GameTestHelper h) {
        BlockPos lamp = new BlockPos(3, 2, 3);
        h.setBlock(lamp, ModBlocks.LAMP.get().defaultBlockState().setValue(LampBlock.LIT, true));
        h.runAfterDelay(10, () -> h.assertBlockProperty(lamp, LampBlock.LIT, true));
        h.runAfterDelay(30, () -> {
            h.assertBlockProperty(lamp, LampBlock.LIT, false);
            h.succeed();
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

    /** Takes out of one block and puts it into the one next to it all the time, as an extractor pipe does: items and liquids. */
    public static void carry(GameTestHelper h, BlockPos from, BlockPos to) {
        ServerLevel level = h.getLevel();
        BlockPos start = h.absolutePos(from), goal = h.absolutePos(to);
        Direction out = Direction.getNearest(goal.getX() - start.getX(), goal.getY() - start.getY(), goal.getZ() - start.getZ());
        h.onEachTick(() -> {
            IItemHandler items = level.getCapability(Capabilities.ItemHandler.BLOCK, start, out), chest = level.getCapability(Capabilities.ItemHandler.BLOCK, goal, out.getOpposite());
            if (items != null && chest != null) {
                ItemHatchBlockEntity.move(items, chest, 1);
            }
            TankAccess.move(level.getCapability(Capabilities.FluidHandler.BLOCK, start, out), level.getCapability(Capabilities.FluidHandler.BLOCK, goal, out.getOpposite()), 1000, false);
        });
    }

    public static void build(GameTestHelper h, BlockPos at, Block controller) {
        ((MultiblockController) controller).multiblock().forEach(at, Direction.NORTH, (pos, part) -> h.setBlock(pos, part.block() == null ? Blocks.AIR : part.block().get()));
        BlockState state = controller.defaultBlockState();
        h.setBlock(at, state.hasProperty(BlockStateProperties.HORIZONTAL_FACING) ? state.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH) : state);
    }

    private static void transformer(GameTestHelper h, BlockPos pos, Direction high) {
        h.setBlock(pos, ModBlocks.TRANSFORMER.get().defaultBlockState().setValue(TransformerBlock.FACING, high));
    }

    /** An accumulator, 1000 V in between, and a machine: up with redstone, down without. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void transformersStepUpAndDown(GameTestHelper h) {
        BlockPos up = new BlockPos(1, 2, 3), down = new BlockPos(5, 2, 3), press = new BlockPos(5, 3, 4);
        AccumulatorBlockEntity accumulator = accumulator(h, new BlockPos(1, 2, 5), 100_000);
        h.setBlock(up.below(), Blocks.REDSTONE_BLOCK);
        h.setBlock(up, ModBlocks.TRANSFORMER.get().defaultBlockState().setValue(TransformerBlock.FACING, Direction.EAST).setValue(TransformerBlock.POWERED, true));
        transformer(h, down, Direction.WEST);
        cables(h, ModBlocks.INSULATED_COPPER_CABLE.get(), up.south(), 1);
        cables(h, ModBlocks.INSULATED_COPPER_CABLE.get(), up.east(), 3);
        cables(h, ModBlocks.INSULATED_COPPER_CABLE.get(), down.above(), 1);
        place(h, press, ModBlocks.PLATE_PRESS.get());
        slots(h, press).setItem(INPUT, new ItemStack(Items.IRON_INGOT, 8));
        h.runAfterDelay(120, () -> {
            h.assertTrue(network(h, up.east()).voltage() == Voltage.HIGH && network(h, up.south()).voltage() == Voltage.LOW && network(h, down.above()).voltage() == Voltage.LOW, "voltages");
            h.assertTrue(slots(h, press).getItem(OUTPUT).getCount() == 1, "the press should run at the other end");
            h.assertTrue(h.<PlatePressBlockEntity>getBlockEntity(press).port.received() == PlatePressBlockEntity.WATTS, "with all it wants");
            h.assertTrue(accumulator.energy.energy() < 95_000, "and the power has to come from somewhere");
            h.setBlock(up.below(), Blocks.AIR);
            h.runAfterDelay(20, () -> {
                h.assertTrue(network(h, up.east()).voltage() == Voltage.LOW, "without redstone nothing makes 1000 V");
                h.succeed();
            });
        });
    }

    /** The bang takes the machine, but nothing else. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void tooManyVoltsDestroyMachines(GameTestHelper h) {
        BlockPos terminal = new BlockPos(1, 2, 3), lamp = new BlockPos(3, 2, 3), macerator = new BlockPos(2, 3, 3);
        h.setBlock(terminal, ModBlocks.POWER_TERMINAL.get());
        place(h, macerator, ModBlocks.MACERATOR.get());
        slots(h, macerator).setItem(INPUT, new ItemStack(Items.RAW_IRON, 7));
        place(h, lamp, ModBlocks.LAMP.get());
        h.setBlock(lamp.above(), Blocks.DIRT);
        h.spawnItem(Items.DIAMOND, macerator.above());
        cables(h, ModBlocks.INSULATED_COPPER_CABLE.get(), terminal.east(), 1);
        h.runAfterDelay(40, () -> {
            h.assertItemEntityCountIs(Items.DIAMOND, macerator, 6, 1);
            h.assertBlockPresent(Blocks.AIR, macerator);
            h.assertBlockPresent(Blocks.AIR, lamp);
            h.assertBlockPresent(Blocks.DIRT, lamp.above());
            h.assertBlockPresent(ModBlocks.INSULATED_COPPER_CABLE.get(), terminal.east());
            h.assertItemEntityCountIs(ModItems.MACHINE_CASING.get(), macerator, 6, 1);
            h.assertItemEntityCountIs(Items.RAW_IRON, macerator, 6, 7);
            h.succeed();
        });
    }

    /** It needs its shape and a strong shaft. Driven by hand here, because no engine that is strong enough fits. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void alternatorFillsItsTerminal(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3), shaft = at.north();
        build(h, at, ModBlocks.ALTERNATOR.get());
        AlternatorBlockEntity alternator = h.getBlockEntity(at);
        h.setBlock(shaft, ModBlocks.SHAFTS.get(KineticMaterial.STEEL).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z));
        PowerTerminalBlockEntity terminal = h.getBlockEntity(at.south(AlternatorBlock.TERMINAL));
        h.runAfterDelay(30, () -> {
            var network = KineticNetworks.at(h.getLevel(), h.absolutePos(shaft));
            h.assertTrue(alternator.store() == terminal.energy, "should find its terminal");
            h.assertTrue(alternator.takes() == AlternatorBlockEntity.POWER && network.demand() == 0, "should want 16000 Nm, but not hold anything up");
            terminal.energy.set(terminal.energy.capacity());
            h.runAfterDelay(5, () -> {
                h.assertTrue(alternator.takes() == 0, "should rest when it is full");
                terminal.energy.set(0);
                h.setBlock(at.above(), Blocks.AIR);
                h.runAfterDelay(25, () -> {
                    h.assertTrue(alternator.takes() == 0 && alternator.store() == null, "should stop when something is missing");
                    h.succeed();
                });
            });
        });
    }

    /** A single steam engine is an eighth of what it wants, and a saw on the same shaft comes first. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void alternatorMakesDoWithLess(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 2), gearbox = at.north();
        build(h, at, ModBlocks.ALTERNATOR.get());
        h.setBlock(gearbox, ModBlocks.GEARBOXES.get(KineticMaterial.IRON).get());
        h.setBlock(gearbox.above(), ModBlocks.SHAFTS.get(KineticMaterial.IRON).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Y));
        h.setBlock(gearbox.above(2), ModBlocks.GEARBOXES.get(KineticMaterial.IRON).get());
        TestPower.turn(h, gearbox.above(2));
        PowerTerminalBlockEntity terminal = h.getBlockEntity(at.south(AlternatorBlock.TERMINAL));
        h.runAfterDelay(40, () -> {
            double before = terminal.energy.energy();
            h.runAfterDelay(10, () -> {
                near(h, terminal.energy.energy() - before, AlternatorBlockEntity.WATTS * 4 / 8 / 2.0, "an eighth of its power for half a second");
                h.setBlock(gearbox.west(), ModBlocks.SAW.get());
                h.runAfterDelay(5, () -> {
                    var network = KineticNetworks.at(h.getLevel(), h.absolutePos(gearbox));
                    int left = 2000 - SawBlockEntity.POWER;
                    h.assertTrue(network.isTurning() && network.demand() == 2000 && Math.abs(network.share() * AlternatorBlockEntity.POWER - left) < 1, "the saw comes first: " + network.share());
                    h.succeed();
                });
            });
        });
    }

    /** Each coil counts for itself, also when it is replaced while the machine stands; something else there is no coil. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void alternatorAddsUpItsCoils(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3), first = at.south().east(), second = at.south().west();
        build(h, at, ModBlocks.ALTERNATOR.get());
        AlternatorBlockEntity alternator = h.getBlockEntity(at);
        h.runAfterDelay(25, () -> {
            h.assertTrue(alternator.store() != null && alternator.watts() == AlternatorBlockEntity.WATTS && AlternatorBlockEntity.WATTS == 12_000, "copper makes 12 kW for each rad/s");
            h.setBlock(first, ModBlocks.GOLD_WINDING.get());
            h.setBlock(second, ModBlocks.SUPERCONDUCTING_WINDING.get());
            h.runAfterDelay(25, () -> {
                h.assertTrue(alternator.store() != null && alternator.watts() == 3 * WindingBlock.COPPER + WindingBlock.GOLD + WindingBlock.SUPERCONDUCTING, "mixed ones, makes " + alternator.watts());
                AlternatorBlock.PATTERN.forEach(at, Direction.NORTH, (pos, part) -> {
                    if (h.getBlockState(pos).getBlock() instanceof WindingBlock) {
                        h.setBlock(pos, ModBlocks.SUPERCONDUCTING_WINDING.get());
                    }
                });
                h.runAfterDelay(25, () -> {
                    h.assertTrue(alternator.watts() == AlternatorBlockEntity.POWER * 98 / 100, "the best ones lose only 2%, makes " + alternator.watts());
                    h.setBlock(first, Blocks.GOLD_BLOCK);
                    h.runAfterDelay(25, () -> {
                        h.assertTrue(alternator.store() == null, "that is no coil");
                        h.succeed();
                    });
                });
            });
        });
    }

    /** By hand, by redstone, and back. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void switchCutsTheCable(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3), machine = new BlockPos(5, 2, 3);
        accumulator(h, new BlockPos(1, 2, 3), 100_000);
        cables(h, ModBlocks.INSULATED_COPPER_CABLE.get(), new BlockPos(2, 2, 3), 1);
        place(h, at, ModBlocks.SWITCH.get());
        cables(h, ModBlocks.INSULATED_COPPER_CABLE.get(), new BlockPos(4, 2, 3), 1);
        place(h, machine, ModBlocks.MACERATOR.get());
        MaceratorBlockEntity macerator = h.getBlockEntity(machine);
        macerator.setItem(INPUT, new ItemStack(Items.RAW_IRON, 8));
        h.runAfterDelay(30, () -> {
            h.assertTrue(macerator.port.received() > 0, "should run");
            h.useBlock(at);
            h.runAfterDelay(25, () -> {
                h.assertTrue(macerator.port.received() == 0, "should be cut off");
                h.useBlock(at);
                h.runAfterDelay(25, () -> {
                    h.assertTrue(macerator.port.received() > 0, "should run again");
                    h.setBlock(at.above(), Blocks.REDSTONE_BLOCK);
                    h.runAfterDelay(25, () -> {
                        h.assertTrue(macerator.port.received() == 0, "redstone should cut it, too");
                        h.succeed();
                    });
                });
            });
        });
    }

    /** Only monsters, only those it can see, and only while there is no redstone signal. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void teslaCoilStrikesMonsters(GameTestHelper h) {
        BlockPos at = new BlockPos(1, 2, 1);
        build(h, at, ModBlocks.TESLA_COIL.get());
        for (int x = 2; x < 7; x++) {
            for (int z = 0; z < 7; z++) {
                h.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        for (int y = 2; y < 7; y++) { // a hiding place in the corner
            h.setBlock(new BlockPos(5, y, 6), Blocks.STONE);
            h.setBlock(new BlockPos(5, y, 5), Blocks.STONE);
            h.setBlock(new BlockPos(6, y, 5), Blocks.STONE);
        }
        h.setBlock(at.west(), Blocks.REDSTONE_BLOCK);
        TeslaCoilBlockEntity coil = h.getBlockEntity(at);
        coil.energy.set(coil.energy.capacity());
        var husk = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(4, 2, 1));
        var hidden = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(6, 2, 6));
        var pig = h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(3, 2, 3));
        h.runAfterDelay(45, () -> {
            h.assertTrue(husk.getHealth() == husk.getMaxHealth(), "it is turned off");
            h.setBlock(at.west(), Blocks.AIR);
            h.runAfterDelay(25, () -> {
                h.assertTrue(husk.getHealth() < husk.getMaxHealth(), "should strike");
                h.assertTrue(hidden.getHealth() == hidden.getMaxHealth() && pig.getHealth() == pig.getMaxHealth(), "nobody else");
                h.assertTrue(coil.energy.energy() < coil.energy.capacity(), "which costs energy");
                h.succeed();
            });
        });
    }

    /** It turns a millstone, which needs less than half of its power, and pays only for that. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void motorTurnsShafts(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3), dynamo = at.north();
        AccumulatorBlockEntity accumulator = accumulator(h, new BlockPos(3, 2, 5), 200_000);
        cables(h, ModBlocks.COPPER_CABLE.get(), new BlockPos(3, 2, 4), 1);
        h.setBlock(at, ModBlocks.MOTOR.get().defaultBlockState().setValue(DirectionalMachineBlock.FACING, Direction.NORTH));
        place(h, new BlockPos(3, 2, 4), ModBlocks.COPPER_CABLE.get());
        h.setBlock(dynamo, ModBlocks.DYNAMO.get());
        MotorBlockEntity motor = h.getBlockEntity(at);
        h.runAfterDelay(60, () -> {
            var network = KineticNetworks.at(h.getLevel(), h.absolutePos(dynamo));
            h.assertTrue(network.supply() == MotorBlockEntity.POWER && network.speed() == MotorBlockEntity.SPEED, "should turn the shaft");
            double before = accumulator.energy.energy() + motor.port(null).wanted();
            accumulator(h, dynamo.north().east(), 0); // somewhere for the dynamo's power to go
            cables(h, ModBlocks.COPPER_CABLE.get(), dynamo.east(), 1);
            h.runAfterDelay(100, () -> {
                double used = before - accumulator.energy.energy();
                h.assertTrue(network(h, dynamo.east()) != null, "a cable should be there");
                h.assertTrue(used > 8000 && used < 14_000, "400 of 1000 Nm for 5 s should take about 10 kJ, took " + used);
                double made = h.<AccumulatorBlockEntity>getBlockEntity(dynamo.north().east()).energy.energy();
                h.assertTrue(made > 4000 && made < used * 0.65, "and the dynamo should get back much less, got " + made);
                h.succeed();
            });
        });
    }

    /** Landmarks around 3 by 3 blocks. It leaves the chest there alone, and the ground around them. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void quarryDigsBetweenLandmarks(GameTestHelper h) {
        BlockPos corner = new BlockPos(2, 3, 2), at = corner.north();
        for (int x = 1; x < 7; x++) {
            for (int z = 0; z < 7; z++) {
                h.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
                h.setBlock(new BlockPos(x, 2, z), Blocks.STONE);
            }
        }
        h.setBlock(new BlockPos(4, 2, 4), Blocks.CHEST);
        h.setBlock(new BlockPos(3, 3, 3), Blocks.OBSIDIAN);
        for (BlockPos mark : new BlockPos[] {corner, corner.east(4), corner.south(4)}) {
            h.setBlock(mark, ModBlocks.LANDMARK.get());
        }
        h.setBlock(at.north(), Blocks.CHEST);
        h.setBlock(at, ModBlocks.QUARRY.get());
        QuarryBlockEntity quarry = h.getBlockEntity(at);
        h.onEachTick(() -> quarry.energy.set(quarry.energy.capacity()));
        h.runAfterDelay(100, () -> {
            var area = quarry.area();
            h.assertTrue(area.getXSpan() == 3 && area.getZSpan() == 3, "should dig 3 by 3, not " + area);
            for (int x = 1; x < 7; x++) {
                for (int z = 1; z < 7; z++) {
                    boolean inside = x > 2 && x < 6 && z > 2 && z < 6, chest = x == 4 && z == 4;
                    h.assertBlockPresent(chest ? Blocks.CHEST : inside ? Blocks.AIR : Blocks.STONE, new BlockPos(x, 2, z));
                }
            }
            h.assertTrue(slots(h, at.north()).countItem(Items.COBBLESTONE) >= 16, "the stone should be in the chest in front");
            h.assertTrue(slots(h, at.north()).countItem(Items.OBSIDIAN) == 1, "and the obsidian");
            h.setBlock(at, Blocks.AIR); // before it gets out of the test's space
            h.succeed();
        });
    }

    /** Behind it, 9 by 9, if there are no landmarks; and it waits while its output is blocked. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void quarryWaitsForRoom(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 4, 1);
        h.setBlock(at.north(), Blocks.STONE);
        h.setBlock(at.south(3), Blocks.DIRT);
        h.setBlock(at.south(4), Blocks.DIRT);
        h.setBlock(at, ModBlocks.QUARRY.get());
        QuarryBlockEntity quarry = h.getBlockEntity(at);
        h.onEachTick(() -> quarry.energy.set(quarry.energy.capacity()));
        h.runAfterDelay(60, () -> {
            h.assertTrue(quarry.area().getXSpan() == 9 && quarry.area().getZSpan() == 9, "should be 9 by 9");
            h.assertFalse(quarry.output.isEmpty(), "should hold the first block");
            h.assertTrue(quarry.energy.wanted() == 0, "and want no power");
            h.setBlock(at, Blocks.AIR);
            h.succeed();
        });
    }

    /** Picking up the landmarks changes nothing, and new ones only count before it has dug something. */
    @GameTest(template = EMPTY)
    public static void quarryRemembersLandmarks(GameTestHelper h) {
        BlockPos corner = new BlockPos(2, 3, 2), at = corner.north();
        BlockPos[] marks = {corner, corner.east(4), corner.south(4)};
        for (BlockPos mark : marks) {
            h.setBlock(mark.below(), Blocks.STONE);
            h.setBlock(mark, ModBlocks.LANDMARK.get());
        }
        h.setBlock(at, ModBlocks.QUARRY.get());
        QuarryBlockEntity quarry = h.getBlockEntity(at);
        h.runAfterDelay(3, () -> {
            for (BlockPos mark : marks) {
                h.setBlock(mark, Blocks.AIR);
            }
            quarry.lookAgain(h.getLevel());
            h.assertTrue(quarry.area().getXSpan() == 3, "should keep its size, has " + quarry.area());
            h.setBlock(corner, ModBlocks.LANDMARK.get());
            h.setBlock(corner.east(3), ModBlocks.LANDMARK.get());
            h.setBlock(corner.south(4), ModBlocks.LANDMARK.get());
            quarry.lookAgain(h.getLevel());
            h.assertTrue(quarry.area().getXSpan() == 2 && quarry.area().getZSpan() == 3, "new landmarks should count, has " + quarry.area());
            h.succeed();
        });
    }

    /** Landmarks at y = 3 with 3 by 3 blocks between them, on two layers of stone, and a filler north of the corner with a chest in front. */
    private static FillerBlockEntity filler(GameTestHelper h, FillerBlockEntity.Mode mode) {
        BlockPos corner = new BlockPos(2, 3, 2), at = corner.north();
        BlockPos.betweenClosed(1, 1, 0, 6, 2, 6).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        for (BlockPos mark : new BlockPos[] {corner, corner.east(4), corner.south(4)}) {
            h.setBlock(mark, ModBlocks.LANDMARK.get());
        }
        h.setBlock(at.north(), Blocks.CHEST);
        h.setBlock(at, ModBlocks.FILLER.get());
        FillerBlockEntity filler = h.getBlockEntity(at);
        for (int i = 0; i < mode.ordinal(); i++) {
            filler.nextMode();
        }
        h.onEachTick(() -> filler.energy.set(filler.energy.capacity()));
        return filler;
    }

    /** What sticks out goes into the chest, and comes back out of it for the holes, but not for the cave below. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void fillerFlattens(GameTestHelper h) {
        FillerBlockEntity filler = filler(h, FillerBlockEntity.Mode.FLATTEN);
        BlockPos.betweenClosed(3, 3, 3, 5, 3, 5).forEach(pos -> h.setBlock(pos, Blocks.DIRT));
        h.setBlock(new BlockPos(3, 2, 3), Blocks.AIR);
        h.setBlock(new BlockPos(4, 1, 4), Blocks.AIR); // a cave
        h.setBlock(new BlockPos(5, 2, 5), Blocks.WATER);
        h.succeedWhen(() -> {
            h.assertTrue(filler.isDone(), "should finish");
            BlockPos.betweenClosed(3, 3, 3, 5, 3, 5).forEach(pos -> h.assertBlockPresent(Blocks.AIR, pos));
            h.assertBlockPresent(Blocks.DIRT, new BlockPos(3, 2, 3));
            h.assertBlockPresent(Blocks.DIRT, new BlockPos(5, 2, 5));
            h.assertBlockPresent(Blocks.AIR, new BlockPos(4, 1, 4));
            h.assertBlockPresent(Blocks.STONE, new BlockPos(6, 2, 6));
        });
    }

    /** As high as the fourth landmark says. It waits for blocks, takes only whole ones, and doesn't wall anybody in. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void fillerBuildsWalls(GameTestHelper h) {
        h.setBlock(new BlockPos(2, 4, 2), Blocks.STONE);
        h.setBlock(new BlockPos(2, 5, 2), ModBlocks.LANDMARK.get());
        FillerBlockEntity filler = filler(h, FillerBlockEntity.Mode.WALLS);
        BlockPos chest = new BlockPos(2, 3, 0);
        slots(h, chest).setItem(0, new ItemStack(Items.TORCH, 64));
        slots(h, chest).setItem(1, new ItemStack(Items.FURNACE, 64));
        var pig = h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(3, 3, 3));
        h.runAfterDelay(60, () -> {
            h.assertBlockPresent(Blocks.AIR, new BlockPos(4, 3, 3));
            slots(h, chest).setItem(2, new ItemStack(Items.COBBLESTONE, 20));
        });
        h.runAfterDelay(120, () -> {
            h.assertTrue(slots(h, chest).countItem(Items.COBBLESTONE) == 20, "a pig stands in the way");
            pig.discard();
        });
        h.runAfterDelay(290, () -> {
            h.assertTrue(filler.isDone(), "should finish");
            BlockPos.betweenClosed(3, 3, 3, 5, 5, 5).forEach(pos -> h.assertBlockPresent(pos.getY() == 5 || pos.getX() == 4 && pos.getZ() == 4 ? Blocks.AIR : Blocks.COBBLESTONE, pos));
            h.assertTrue(slots(h, chest).countItem(Items.COBBLESTONE) == 4, "16 blocks for two layers");
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void fillerStopsWithRedstone(GameTestHelper h) {
        BlockPos dirt = new BlockPos(4, 3, 4);
        FillerBlockEntity filler = filler(h, FillerBlockEntity.Mode.CLEAR);
        h.setBlock(new BlockPos(1, 3, 1), Blocks.REDSTONE_BLOCK);
        h.setBlock(dirt, Blocks.DIRT);
        h.runAfterDelay(40, () -> {
            h.assertBlockPresent(Blocks.DIRT, dirt);
            h.assertTrue(filler.energy.wanted() == 0, "should want no power");
            h.setBlock(new BlockPos(1, 3, 1), Blocks.AIR);
            h.runAfterDelay(50, () -> {
                h.assertBlockPresent(Blocks.AIR, dirt);
                h.assertBlockPresent(Blocks.STONE, dirt.below());
                h.succeed();
            });
        });
    }

    /** By day and under the sky; not at night and not under a roof. Three panels and an inverter are one field, and the one in the shade adds nothing. */
    @GameTest(template = EMPTY, batch = "solar_mars", timeoutTicks = 1000)
    public static void solarPanelGivesHalfOnMars(GameTestHelper h) {
        BlockPos pos = h.absolutePos(new BlockPos(3, 60, 3));
        long time = h.getLevel().getDayTime();
        h.getLevel().setDayTime(6000);
        h.startSequence().thenWaitUntil(() -> { // light is worked out on another thread
            double moon = SolarPanelBlock.light(h.getLevel(), pos, Planet.MOON), mars = SolarPanelBlock.light(h.getLevel(), pos, Planet.MARS);
            h.assertTrue(moon > 0 && Math.abs(mars - moon / 2) < 1e-6, "moon " + moon + ", Mars " + mars);
        }).thenExecute(() -> h.getLevel().setDayTime(time)).thenSucceed();
    }

    @GameTest(template = EMPTY, batch = "solar_panel", timeoutTicks = 1000)
    public static void solarFieldNeedsSun(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        long time = level.getDayTime();
        level.setDayTime(6000);
        BlockPos at = h.absolutePos(new BlockPos(2, 0, 3)).atY(200), other = at.east(2), inverter = at.below();
        for (int i = 0; i < 3; i++) {
            level.setBlockAndUpdate(at.east(i), ModBlocks.SOLAR_PANEL.get().defaultBlockState());
        }
        level.setBlockAndUpdate(inverter, ModBlocks.INVERTER.get().defaultBlockState());
        level.setBlockAndUpdate(other.above(), Blocks.STONE.defaultBlockState());
        InverterBlockEntity entity = (InverterBlockEntity) level.getBlockEntity(inverter);
        h.startSequence().thenWaitUntil(() -> { // light is worked out on another thread
            h.assertTrue(SolarPanelBlock.light(level, at) == 1, "should be in the sun");
            h.assertTrue(SolarPanelBlock.light(level, other) == 0, "should be in the shade");
            h.assertTrue(entity.energy.energy() > 0, "should have made something");
            h.assertTrue(Math.abs(SolarFields.at(level, at).share() - 2 * SolarPanelBlock.WATTS) < 1e-6, "two of three have sun, makes " + SolarFields.at(level, at).share());
        }).thenExecute(() -> {
            level.setDayTime(18000);
            double night = SolarPanelBlock.light(level, at), moon = SolarPanelBlock.moonlight(level, at);
            level.setDayTime(18000 + 4 * 24000);
            double newMoon = SolarPanelBlock.moonlight(level, at);
            level.setDayTime(time);
            BlockPos.betweenClosed(inverter, other.above()).forEach(pos -> level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState()));
            h.assertTrue(night == 0, "should do nothing at night");
            h.assertTrue(moon == 1 && Math.abs(newMoon - 0.4) < 1e-6, "full moon " + moon + ", new moon " + newMoon);
        }).thenSucceed();
    }

    /** Cables never connect to a panel. Fields join and split, and two inverters at one field share it. */
    @GameTest(template = EMPTY)
    public static void invertersConnectFields(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos first = new BlockPos(1, 2, 3), last = first.east(4);
        for (int i = 0; i < 5; i++) {
            h.setBlock(first.east(i), i == 2 ? ModBlocks.MOON_PANEL.get() : ModBlocks.SOLAR_PANEL.get());
        }
        place(h, first.below(), ModBlocks.COPPER_CABLE.get());
        place(h, first.north(), ModBlocks.COPPER_CABLE.get());
        h.assertFalse(PipeShapeBlock.isConnected(h.getBlockState(first.below()), Direction.UP) || PipeShapeBlock.isConnected(h.getBlockState(first.north()), Direction.SOUTH), "cables should not connect to panels");
        h.assertTrue(level.getCapability(ElectricPort.CAPABILITY, h.absolutePos(first), Direction.DOWN) == null, "a panel has no port");
        SolarField field = SolarFields.at(level, h.absolutePos(first));
        h.assertTrue(field.size() == 5 && !field.hasInverter(), "both kinds are one field, is " + field.size());
        BlockPos inverter = last.east();
        BlockState up = ModBlocks.INVERTER.get().defaultBlockState().setValue(InverterBlock.FACING, Direction.UP);
        h.setBlock(inverter, up.setValue(InverterBlock.FACING, Direction.WEST));
        h.assertFalse(SolarFields.at(level, h.absolutePos(first)).hasInverter(), "a panel at the contact is not connected");
        h.setBlock(inverter, up);
        place(h, inverter.above(), ModBlocks.COPPER_CABLE.get());
        place(h, inverter.south(), ModBlocks.COPPER_CABLE.get());
        h.assertTrue(PipeShapeBlock.isConnected(h.getBlockState(inverter.above()), Direction.DOWN), "cables connect to the contact");
        h.assertFalse(PipeShapeBlock.isConnected(h.getBlockState(inverter.south()), Direction.NORTH), "and to no other side");
        h.assertTrue(SolarFields.at(level, h.absolutePos(first)).hasInverter(), "the field knows its inverter");
        h.setBlock(first.east(2), Blocks.AIR);
        h.assertTrue(!SolarFields.at(level, h.absolutePos(first)).hasInverter() && SolarFields.at(level, h.absolutePos(last)).hasInverter(), "two fields now, and one has no inverter");
        h.setBlock(inverter, Blocks.AIR);
        h.assertFalse(SolarFields.at(level, h.absolutePos(last)).hasInverter(), "the inverter is gone");
        h.setBlock(last.above(), ModBlocks.INVERTER.get());
        h.assertFalse(SolarFields.at(level, h.absolutePos(last)).hasInverter(), "nothing connects at the glass on top");
        h.succeed();
    }

    /** Under the sky: two inverters share a field, and one lets only so much through. */
    @GameTest(template = EMPTY, batch = "solar_panel_large", timeoutTicks = 1000)
    public static void invertersShareAField(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        long time = level.getDayTime();
        level.setDayTime(6000);
        BlockPos corner = h.absolutePos(BlockPos.ZERO).atY(200), end = corner.offset(7, 0, 7);
        BlockPos.betweenClosed(corner, end).forEach(pos -> level.setBlockAndUpdate(pos, ModBlocks.SOLAR_PANEL.get().defaultBlockState()));
        level.setBlockAndUpdate(corner.below(), ModBlocks.INVERTER.get().defaultBlockState());
        InverterBlockEntity inverter = (InverterBlockEntity) level.getBlockEntity(corner.below());
        double all = 64 * SolarPanelBlock.WATTS;
        h.startSequence().thenWaitUntil(() -> h.assertTrue(BlockPos.betweenClosedStream(corner, end).allMatch(pos -> SolarPanelBlock.light(level, pos) == 1), "no light yet"))
                .thenIdle(SolarField.INTERVAL * 2).thenExecute(() -> {
                    h.assertTrue(Math.abs(SolarFields.at(level, corner).share() - all) < 1e-6, "one gets all of it");
                    inverter.energy.set(0);
                }).thenExecuteAfter(1, () -> {
                    double made = inverter.energy.energy() * 20;
                    level.setBlockAndUpdate(end.below(), ModBlocks.INVERTER.get().defaultBlockState());
                    double share = SolarFields.at(level, corner).share();
                    level.setDayTime(time);
                    BlockPos.betweenClosed(corner.below(), end).forEach(pos -> level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState()));
                    h.assertTrue(Math.abs(made - InverterBlockEntity.WATTS) < 1e-6, "only 10 kW get through, is " + made);
                    h.assertTrue(Math.abs(share - all / 2) < 1e-6, "two share it, is " + share);
                }).thenSucceed();
    }

    /** Two cables that don't touch each other get no more out of it together than one would. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void accumulatorSharesItsRate(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        AccumulatorBlockEntity from = accumulator(h, at, 400_000);
        for (Direction side : new Direction[] {Direction.EAST, Direction.WEST, Direction.SOUTH}) {
            place(h, at.relative(side), ModBlocks.COPPER_CABLE.get());
            h.setBlock(at.relative(side, 2), ModBlocks.MOTOR.get().defaultBlockState().setValue(DirectionalMachineBlock.FACING, side));
        }
        h.runAfterDelay(20, () -> {
            double before = from.energy.energy();
            h.runAfterDelay(10, () -> {
                double given = before - from.energy.energy();
                h.assertTrue(Math.abs(given - 10 * AccumulatorBlockEntity.WATTS / 20.0) < 1, "should give 2000 W in all, gave " + given * 2 + " W");
                h.succeed();
            });
        });
    }

    /** The shaft stops with the motor. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void motorStopsWithoutPower(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3), shaft = at.north();
        h.setBlock(shaft, ModBlocks.SHAFTS.get(KineticMaterial.IRON).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z));
        h.setBlock(at, ModBlocks.MOTOR.get().defaultBlockState().setValue(DirectionalMachineBlock.FACING, Direction.NORTH));
        MotorBlockEntity motor = h.getBlockEntity(at);
        motor.energy.set(motor.energy.capacity());
        h.runAfterDelay(20, () -> {
            h.assertTrue(h.getBlockState(shaft).getValue(KineticPart.TURNING), "should turn");
            motor.energy.set(0);
            h.runAfterDelay(30, () -> {
                h.assertFalse(h.getBlockState(shaft).getValue(KineticPart.TURNING), "should stop");
                h.succeed();
            });
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void recyclerEatsAnything(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        place(h, at, ModBlocks.RECYCLER.get());
        RecyclerBlockEntity recycler = h.getBlockEntity(at);
        ItemStack full = new ItemStack(ModItems.BACKPACK.get());
        h.assertTrue(recycler.accepts(full), "an empty backpack is junk");
        full.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIAMOND))));
        h.assertFalse(recycler.accepts(full) || recycler.accepts(new ItemStack(ModItems.SCRAP.get())), "a full one isn't, nor is scrap");
        recycler.setItem(INPUT, new ItemStack(Items.COBBLESTONE, RecyclerBlockEntity.ITEMS + 3));
        h.onEachTick(() -> recycler.port.give(RecyclerBlockEntity.WATTS / 20.0, 0));
        h.runAfterDelay(2 * RecyclerBlockEntity.TICKS + 10, () -> {
            h.assertTrue(recycler.getItem(OUTPUT).is(ModItems.SCRAP) && recycler.getItem(OUTPUT).getCount() == 1 && recycler.getItem(INPUT).getCount() == 3, "8 make one, 3 make nothing");
            h.succeed();
        });
    }

    /** With a dispenser, so that this is tested, too. */
    @GameTest(template = EMPTY, timeoutTicks = 40)
    public static void scrapBoxHoldsSomething(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.UP));
        h.<DispenserBlockEntity>getBlockEntity(at).setItem(0, new ItemStack(ModItems.SCRAP_BOX.get()));
        h.setBlock(at.north(), Blocks.REDSTONE_BLOCK);
        h.succeedWhen(() -> {
            var items = h.getEntities(EntityType.ITEM, at, 4);
            h.assertTrue(items.size() == 1 && !items.getFirst().getItem().is(ModItems.SCRAP_BOX), "something should have come out");
            h.assertTrue(h.<DispenserBlockEntity>getBlockEntity(at).isEmpty(), "and the box is gone");
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void chargingPadFillsWhatIsCarried(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at, ModBlocks.CHARGING_PAD.get());
        ChargingPadBlockEntity pad = h.getBlockEntity(at);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.getInventory().setItem(20, new ItemStack(ModItems.BATTERY.get()));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.JETPACK.get()));
        h.assertFalse(pad.charge(List.of(player)), "it is empty");
        pad.port.give(ChargingPadBlockEntity.CAPACITY, 0);
        for (int i = 0; i < 100; i++) {
            pad.charge(List.of(player));
        }
        int battery = EnergyItem.energy(player.getInventory().getItem(20)), jetpack = EnergyItem.energy(player.getItemBySlot(EquipmentSlot.CHEST));
        h.assertTrue(battery == BatteryItem.CAPACITY && battery + jetpack == ChargingPadBlockEntity.CAPACITY, "should all have gone over, was " + battery + " and " + jetpack);
        h.assertFalse(pad.charge(List.of(player)), "empty again");
        h.succeed();
    }

    /** From cable to cable with 10,000 V in between, nearly without loss. Nothing goes through a wire that has gone. */
    @GameTest(template = EMPTY, timeoutTicks = 260)
    public static void powerLineCarries(GameTestHelper h) {
        BlockPos up = new BlockPos(1, 3, 3), down = new BlockPos(6, 3, 3), from = up.above(), to = down.above(), terminal = up.south(2);
        h.setBlock(terminal, ModBlocks.POWER_TERMINAL.get());
        PowerTerminalBlockEntity source = h.getBlockEntity(terminal);
        build(h, up, ModBlocks.LINE_TRANSFORMER.get());
        h.setBlock(up.north(), Blocks.REDSTONE_BLOCK);
        build(h, down, ModBlocks.LINE_TRANSFORMER.get());
        cables(h, ModBlocks.INSULATED_COPPER_CABLE.get(), up.south(), 1);
        cables(h, ModBlocks.INSULATED_COPPER_CABLE.get(), down.south(), 1);
        place(h, from, ModBlocks.POWER_POLE.get());
        place(h, to, ModBlocks.POWER_POLE.get());
        BlockPos coil = down.south(2);
        h.setBlock(coil, ModBlocks.PROJECTOR.get());
        ProjectorBlockEntity projector = h.getBlockEntity(coil);
        ItemStack wire = ModItems.POWER_LINE.toStack(2);
        PowerPoleBlockEntity first = h.getBlockEntity(from), second = h.getBlockEntity(to);
        h.onEachTick(() -> source.energy.set(source.energy.capacity()));
        h.runAfterDelay(20, () -> {
            h.assertTrue(network(h, from).size() == 1 && projector.energy.energy() == 0, "not connected yet");
            h.assertTrue(RopeItem.tie(h.getLevel(), wire, first, false).equals("first") && RopeItem.tie(h.getLevel(), wire, second, false).equals("tied") && wire.getCount() == 1, "should connect them");
            h.assertTrue(network(h, from) == network(h, to) && network(h, from).size() == 2, "one network");
        });
        h.runAfterDelay(60, () -> {
            h.assertTrue(network(h, from).voltage() == Voltage.LINE && network(h, up.south()).voltage() == Voltage.HIGH && network(h, down.south()).voltage() == Voltage.HIGH, "voltages");
            h.assertTrue(projector.energy.energy() > 0, "power should arrive");
            h.assertBlockPresent(ModBlocks.PROJECTOR.get(), coil);
            h.getLevel().removeBlockEntity(h.absolutePos(to)); // as if it had gone while the first wasn't loaded
            h.getLevel().getData(ModAttachments.ELECTRIC_NETWORKS).changed(h.absolutePos(to));
            h.assertTrue(network(h, from).size() == 1, "only one end knows the wire");
            h.setBlock(from, Blocks.AIR);
            h.assertItemEntityCountIs(ModItems.POWER_LINE.get(), from, 2, 1);
            h.succeed();
        });
    }

    /** A whole turbine goes through. 5 blocks of wire lose 0.05%, and the copper coils at the other end 5%. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void lineTransformerIsStrongEnough(GameTestHelper h) {
        BlockPos up = new BlockPos(1, 3, 3), down = up.east(5);
        for (BlockPos end : new BlockPos[] {up, down}) {
            build(h, end, ModBlocks.LINE_TRANSFORMER.get());
            place(h, end.above(), ModBlocks.POWER_POLE.get());
        }
        h.setBlock(up.north(), Blocks.REDSTONE_BLOCK);
        h.<PowerPoleBlockEntity>getBlockEntity(up.above()).tie(h.getBlockEntity(down.above()), ModItems.POWER_LINE.toStack());
        LineTransformerBlockEntity sends = h.getBlockEntity(up), gets = h.getBlockEntity(down);
        sends.energy.set(sends.energy.capacity());
        h.runAfterDelay(10, () -> {
            h.assertTrue(LineTransformerBlockEntity.WATTS > TurbineRotor.STEEL.watts, "a turbine has to fit");
            near(h, gets.energy.energy(), sends.energy.capacity() * (1 - 5 * Voltage.LINE.loss) * 0.95, "arrived");
            h.succeed();
        });
    }

    /** Each coil counts for itself, and without its core it takes nothing. */
    @GameTest(template = EMPTY, timeoutTicks = 150)
    public static void lineTransformerAddsUpItsCoils(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 3, 3), coil = at.below();
        build(h, at, ModBlocks.LINE_TRANSFORMER.get());
        LineTransformerBlockEntity transformer = h.getBlockEntity(at);
        ElectricPort line = transformer.port(Direction.UP, true);
        h.assertTrue(line != null && transformer.port(Direction.UP, false) == null && transformer.port(Direction.SOUTH, false) != null && transformer.port(Direction.SOUTH, true) == null, "each side has its own kind");
        h.runAfterDelay(5, () -> {
            near(h, transformer.kept(), 0.95, "copper");
            h.assertTrue(line.wanted() > 0, "should take power");
            h.setBlock(coil, ModBlocks.GOLD_WINDING.get());
            h.setBlock(coil.east(), ModBlocks.SUPERCONDUCTING_WINDING.get());
        });
        h.runAfterDelay(30, () -> {
            near(h, transformer.kept(), (0.95 + 0.97 + 0.995) / 3, "mixed");
            h.setBlock(at.east(), Blocks.AIR);
        });
        h.runAfterDelay(55, () -> {
            h.assertTrue(transformer.kept() == 0 && line.wanted() == 0, "not whole, takes nothing");
            h.succeed();
        });
    }

    /** 100 blocks: too far for copper, and one wire of aluminium. */
    @GameTest(template = EMPTY, batch = "aluminiumLine")
    public static void aluminiumSpansFurther(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos from = h.absolutePos(new BlockPos(0, 0, 13_000)).atY(100), to = from.east(100), beyond = from.west(30);
        List<ChunkPos> chunks = ChunkPos.rangeClosed(new ChunkPos(beyond), new ChunkPos(to)).toList();
        chunks.forEach(c -> level.setChunkForced(c.x, c.z, true));
        for (BlockPos pole : List.of(from, to, beyond)) {
            level.setBlockAndUpdate(pole, ModBlocks.POWER_POLE.get().defaultBlockState());
        }
        RopeEnd first = (RopeEnd) level.getBlockEntity(from), second = (RopeEnd) level.getBlockEntity(to), third = (RopeEnd) level.getBlockEntity(beyond);
        ItemStack copper = ModItems.POWER_LINE.toStack(), aluminium = ModItems.ALUMINIUM_LINE.toStack(2);
        RopeItem.tie(level, copper, first, false);
        h.assertTrue(RopeItem.tie(level, copper, second, false).equals("too_long"), "copper is too heavy");
        RopeItem.tie(level, aluminium, third, false);
        h.assertTrue(RopeItem.tie(level, aluminium, second, false).equals("too_long"), "130 blocks are too many");
        RopeItem.tie(level, aluminium, first, false);
        h.assertTrue(RopeItem.tie(level, aluminium, second, false).equals("tied") && aluminium.getCount() == 1, "one is enough");
        RopeItem.tie(level, copper, first, false);
        h.assertTrue(RopeItem.tie(level, copper, third, false).equals("tied"), "both kinds on one insulator");
        h.assertTrue(ElectricNetworks.at(level, beyond) == ElectricNetworks.at(level, to) && ElectricNetworks.at(level, to).size() == 3, "one line");
        for (BlockPos pole : List.of(from, to, beyond)) {
            level.setBlockAndUpdate(pole, Blocks.AIR.defaultBlockState());
        }
        chunks.forEach(c -> level.setChunkForced(c.x, c.z, false));
        h.succeed();
    }

    /** Insulators and cables have nothing to do with each other, and a cable doesn't connect to the side for the line. */
    @GameTest(template = EMPTY)
    public static void insulatorsAreNoCables(GameTestHelper h) {
        BlockPos pole = new BlockPos(3, 3, 3), transformer = pole.below();
        h.setBlock(pole.west(), ModBlocks.ACCUMULATOR.get());
        place(h, pole, ModBlocks.POWER_POLE.get());
        place(h, pole.east(), ModBlocks.COPPER_CABLE.get());
        h.assertFalse(PipeShapeBlock.isConnected(h.getBlockState(pole), Direction.EAST) || PipeShapeBlock.isConnected(h.getBlockState(pole.east()), Direction.WEST), "no cable");
        h.assertFalse(PipeShapeBlock.isConnected(h.getBlockState(pole), Direction.WEST), "no machine");
        h.assertTrue(network(h, pole) != network(h, pole.east()), "two networks");
        h.setBlock(transformer, ModBlocks.LINE_TRANSFORMER.get());
        h.assertTrue(PipeShapeBlock.isConnected(h.getBlockState(pole), Direction.DOWN), "a line transformer");
        place(h, transformer.east(), ModBlocks.COPPER_CABLE.get());
        h.assertTrue(PipeShapeBlock.isConnected(h.getBlockState(transformer.east()), Direction.WEST), "cables at its sides");
        h.setBlock(transformer, ModBlocks.TRANSFORMER.get().defaultBlockState().setValue(TransformerBlock.FACING, Direction.UP));
        h.assertFalse(PipeShapeBlock.isConnected(h.getBlockState(pole), Direction.DOWN), "not to the small transformer");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void powerLineEndsWithPole(GameTestHelper h) {
        BlockPos from = new BlockPos(1, 3, 1), to = new BlockPos(6, 3, 6);
        h.setBlock(from, ModBlocks.POWER_POLE.get());
        h.setBlock(to, ModBlocks.POWER_POLE.get());
        PowerPoleBlockEntity first = h.getBlockEntity(from), second = h.getBlockEntity(to);
        first.tie(second, ModItems.POWER_LINE.toStack());
        h.assertTrue(network(h, to).size() == 2, "connected");
        h.setBlock(from.east(), ModBlocks.ZIP_POST.get());
        ItemStack wire = ModItems.POWER_LINE.toStack();
        RopeItem.tie(h.getLevel(), wire, first, false);
        h.assertTrue(RopeItem.tie(h.getLevel(), wire, h.getBlockEntity(from.east()), false).equals("first"), "not to another kind of post");
        h.setBlock(from, Blocks.AIR);
        h.assertTrue(second.others().isEmpty() && network(h, to).size() == 1, "should let go");
        h.assertItemEntityCountIs(ModItems.POWER_LINE.get(), from, 2, 1);
        h.succeed();
    }

    /** Turned with a wrench before it has dug anything, it digs behind its new back. */
    @GameTest(template = "empty")
    public static void turnedQuarryMeasuresAgain(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at, ModBlocks.QUARRY.get());
        QuarryBlockEntity quarry = h.getBlockEntity(at);
        h.runAfterDelay(2, () -> {
            BoundingBox before = quarry.area();
            h.setBlock(at, WrenchItem.turned(h.getBlockState(at)));
            h.runAfterDelay(2, () -> {
                h.assertTrue(quarry == h.getBlockEntity(at) && before != null && quarry.area() != null && !before.equals(quarry.area()), "should have another area than " + before);
                h.succeed();
            });
        });
    }

    /** With the best coils and cold superconducting cable, 2 MW get from one end to the other. One lesser coil, or a common cable, and it is 200 kW as ever. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void strongLineCarriesMegawatts(GameTestHelper h) {
        BlockPos up = new BlockPos(1, 3, 3), down = up.east(5);
        for (BlockPos end : new BlockPos[] {up, down}) {
            build(h, end, ModBlocks.LINE_TRANSFORMER.get());
            for (int x = -1; x <= 1; x++) {
                h.setBlock(end.offset(x, -1, 0), ModBlocks.SUPERCONDUCTING_WINDING.get());
            }
            place(h, end.above(), ModBlocks.POWER_POLE.get());
        }
        h.setBlock(up.north(), Blocks.REDSTONE_BLOCK);
        h.<PowerPoleBlockEntity>getBlockEntity(up.above()).tie(h.getBlockEntity(down.above()), ModItems.POWER_LINE.toStack());
        LineTransformerBlockEntity sends = h.getBlockEntity(up), gets = h.getBlockEntity(down);
        ElectricPort in = sends.superPort(Direction.SOUTH), out = gets.superPort(Direction.SOUTH);
        h.assertTrue(sends.superPort(Direction.UP) == null && in.role() == ElectricPort.Role.MACHINE && out.role() == ElectricPort.Role.SOURCE, "at the sides, in at one end and out at the other");
        double[] sent = {0}, got = {0};
        h.onEachTick(() -> {
            if (h.getTick() > 40 && h.getTick() <= 60) {
                double joules = in.wanted();
                in.give(joules, 0);
                sent[0] += joules;
                joules = out.available();
                out.take(joules);
                got[0] += joules;
            }
        });
        h.runAfterDelay(61, () -> {
            h.assertTrue(sent[0] > 1_800_000 && sent[0] < 2_200_000 && got[0] > 1_600_000, "2 MW for a second, but " + sent[0] + " and " + got[0]);
            sends.energy.set(sends.energy.capacity());
            double full = sends.energy.energy();
            CompoundTag tag = sends.saveWithoutMetadata(h.getLevel().registryAccess());
            LineTransformerBlockEntity loaded = new LineTransformerBlockEntity(sends.getBlockPos(), sends.getBlockState());
            loaded.loadWithComponents(tag, h.getLevel().registryAccess());
            h.assertTrue(loaded.energy.energy() == full && full == LineTransformerBlockEntity.STRONG_WATTS / 10.0, "keeps what is in it");
            ElectricPort common = sends.port(Direction.SOUTH, false);
            h.assertTrue(common.wanted() <= LineTransformerBlockEntity.WATTS / 20.0, "a common cable brings no more than before");
            h.setBlock(up.below(), ModBlocks.GOLD_WINDING.get());
        });
        h.runAfterDelay(90, () -> {
            h.assertTrue(in.wanted() == 0 && sends.energy.capacity() == LineTransformerBlockEntity.WATTS / 10.0, "one of them is gold");
            h.succeed();
        });
    }

    /** From a power plant to a second base, 144 blocks away with two poles in between: as much arrives as the wiki says, and more than a cable of that length would leave over. */
    @GameTest(template = EMPTY, timeoutTicks = 1200, batch = "long_power_line")
    public static void longLineBeatsACable(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        int span = 48, spans = 3, length = span * spans;
        BlockPos up = new BlockPos(1, 40, 3), down = up.east(length);
        List<ChunkPos> chunks = ChunkPos.rangeClosed(new ChunkPos(h.absolutePos(up.offset(-2, 0, -2))), new ChunkPos(h.absolutePos(down.offset(2, 0, 2)))).toList();
        chunks.forEach(chunk -> level.setChunkForced(chunk.x, chunk.z, true));
        for (BlockPos end : new BlockPos[] {up, down}) {
            build(h, end, ModBlocks.LINE_TRANSFORMER.get());
        }
        h.setBlock(up.north(), Blocks.REDSTONE_BLOCK);
        for (int i = 0; i <= spans; i++) {
            BlockPos pole = up.above().east(i * span);
            if (i > 0 && i < spans) {
                h.setBlock(pole.below(), ModBlocks.STEEL_BEAM.get());
            }
            place(h, pole, ModBlocks.POWER_POLE.get());
        }
        ItemStack wire = ModItems.POWER_LINE.toStack(spans);
        for (int i = 0; i < spans; i++) {
            RopeItem.tie(level, wire, h.<PowerPoleBlockEntity>getBlockEntity(up.above().east(i * span)), false);
            String done = RopeItem.tie(level, wire, h.<PowerPoleBlockEntity>getBlockEntity(up.above().east((i + 1) * span)), false);
            h.assertTrue(done.equals("tied"), "wire " + i + ": " + done);
        }
        LineTransformerBlockEntity sends = h.getBlockEntity(up), gets = h.getBlockEntity(down);
        double[] sent = {0}, got = {0};
        h.onEachTick(() -> {
            ElectricPort in = sends.port(Direction.SOUTH, false), out = gets.port(Direction.SOUTH, false);
            if (in != null && out != null) {
                double joules = Math.min(in.wanted(), TurbineRotor.BRONZE.watts / 20.0);
                in.give(joules, 0);
                sent[0] += joules;
                joules = out.available();
                out.take(joules);
                got[0] += joules;
            }
        });
        int seconds = 10;
        h.startSequence().thenWaitUntil(() -> h.assertTrue(got[0] > 0, "power should arrive")).thenIdle(20).thenExecute(() -> { // by then it flows evenly
            sent[0] = 0;
            got[0] = 0;
        }).thenIdle(20 * seconds).thenExecute(() -> {
            double kept = got[0] / sent[0];
            h.assertTrue(sent[0] > 0.99 * seconds * TurbineRotor.BRONZE.watts, "a whole turbine should go in, sent " + sent[0]);
            BlockPos.betweenClosed(up.offset(-2, -2, -3), down.offset(2, 2, 3)).forEach(pos -> {
                if (!h.getBlockState(pos).isAir()) {
                    h.setBlock(pos, Blocks.AIR);
                }
            });
            chunks.forEach(chunk -> level.setChunkForced(chunk.x, chunk.z, false));
            h.assertTrue(kept > 1 - length * Voltage.HIGH.loss, "should leave over more than a cable, but kept " + kept);
        }).thenSucceed();
    }
}
