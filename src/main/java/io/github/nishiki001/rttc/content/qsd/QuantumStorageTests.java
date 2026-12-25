package io.github.nishiki001.rttc.content.qsd;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.builder.BuilderBlock;
import io.github.nishiki001.rttc.content.builder.BuilderBlockEntity;
import io.github.nishiki001.rttc.content.builder.BuilderTests;
import io.github.nishiki001.rttc.content.desk.DeskMenu;
import io.github.nishiki001.rttc.content.desk.Stock;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.content.electric.MotorBlockEntity;
import io.github.nishiki001.rttc.content.pipe.ItemPipeBlock;
import io.github.nishiki001.rttc.content.pipe.PipeMaterial;
import io.github.nishiki001.rttc.content.workbench.WorkbenchBlockEntity;
import io.github.nishiki001.rttc.electric.EnergyHatchBlockEntity;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class QuantumStorageTests {
    /** The cube goes from 1 to 5 in all directions. */
    private static final BlockPos AT = new BlockPos(3, 2, 1), POWER = new BlockPos(3, 3, 5), HATCH = new BlockPos(5, 3, 3), UNIT = new BlockPos(3, 3, 3);

    private QuantumStorageTests() {}

    private static QuantumStorageBlockEntity build(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.QUANTUM_STORAGE.get());
        h.setBlock(UNIT, ModBlocks.STORAGE_UNIT.get());
        h.setBlock(POWER, ModBlocks.ENERGY_HATCH.get());
        h.setBlock(HATCH, ModBlocks.ITEM_HATCH.get());
        return h.getBlockEntity(AT);
    }

    private static void power(GameTestHelper h) {
        EnergyHatchBlockEntity hatch = h.getBlockEntity(POWER);
        h.onEachTick(() -> hatch.energy.set(hatch.energy.capacity()));
    }

    private static IItemHandler items(GameTestHelper h, BlockPos pos) {
        return h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(pos), null);
    }

    /** As much as its units have room for, and it all stays with the terminal when that is broken. */
    @GameTest(template = "empty")
    public static void terminalKeepsItsContents(GameTestHelper h) {
        QuantumStorageBlockEntity storage = build(h);
        Stock stock = storage.stock(h.getLevel());
        ItemStack stone = new ItemStack(Items.STONE), sword = new ItemStack(Items.IRON_SWORD);
        for (int i = 0; i < 128; i++) {
            h.assertTrue(stock.put(stone.copyWithCount(64)).isEmpty() == i < 128, "8192 fit into a unit");
        }
        h.assertTrue(stock.put(sword).getCount() == 1, "it is full");
        h.assertTrue(stock.take(stone, Integer.MAX_VALUE).getCount() == 64 && stock.put(sword).isEmpty() && stock.counts().getInt(sword) == 1, "a stack out, a sword in");
        List<ItemStack> drops = Block.getDrops(h.getBlockState(AT), h.getLevel(), h.absolutePos(AT), storage);
        h.assertTrue(drops.size() == 1 && drops.getFirst().has(ModDataComponents.QUANTUM_STORE), "the item knows its contents");
        ItemStack item = drops.getFirst();
        h.setBlock(AT, Blocks.AIR);
        h.setBlock(AT, ModBlocks.QUANTUM_STORAGE.get());
        QuantumStorageBlockEntity again = h.getBlockEntity(AT);
        h.assertTrue(again.stock(h.getLevel()).counts().isEmpty(), "a new one is empty");
        again.applyComponentsFromItemStack(item);
        h.assertTrue(again.stock(h.getLevel()).counts().getInt(stone) == 8128, "placed again it has all of it");
        BlockPos other = new BlockPos(7, 1, 7);
        h.setBlock(other, ModBlocks.QUANTUM_STORAGE.get());
        QuantumStorageBlockEntity copy = h.getBlockEntity(other);
        copy.applyComponentsFromItemStack(item);
        h.assertTrue(copy.store(h.getLevel()) == null, "a copy gets nothing while the first one stands");
        h.setBlock(UNIT, Blocks.AIR);
        h.runAfterDelay(45, () -> {
            Stock now = again.stock(h.getLevel());
            h.assertTrue(now.put(stone).getCount() == 1 && now.take(stone, 5).getCount() == 5, "without its unit nothing gets lost, but nothing new goes in");
            h.setBlock(AT.above(), Blocks.AIR);
            h.runAfterDelay(45, () -> {
                h.assertTrue(again.stock(h.getLevel()) == QuantumStorageBlockEntity.NOTHING, "a cube with a hole is closed");
                h.succeed();
            });
        });
    }

    /** The largest one, full of units, with a port in its roof. */
    @GameTest(template = "empty", batch = "large_store")
    public static void largestCubeHoldsMillions(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 40, 0), roof = at.offset(1, 7, 3), hatch = at.offset(-4, 2, 5), power = at.offset(4, 1, 4);
        QuantumStorageBlock.SIZES.getLast().forEach(at, Direction.NORTH, (pos, part) -> h.setBlock(pos, part.block() == null ? ModBlocks.STORAGE_UNIT.get() : part.block().get()));
        h.setBlock(at, ModBlocks.QUANTUM_STORAGE.get().defaultBlockState().setValue(QuantumStorageBlock.FACING, Direction.NORTH));
        h.setBlock(roof, ModBlocks.EXPORT_PORT.get());
        h.setBlock(roof.above(), Blocks.CHEST);
        h.setBlock(hatch, ModBlocks.ITEM_HATCH.get());
        h.setBlock(power, ModBlocks.ENERGY_HATCH.get());
        ExportPortBlockEntity export = h.getBlockEntity(roof);
        export.items.setStackInSlot(0, new ItemStack(Items.EMERALD));
        EnergyHatchBlockEntity energy = h.getBlockEntity(power);
        h.onEachTick(() -> energy.energy.set(energy.energy.capacity()));
        QuantumStorageBlockEntity storage = h.getBlockEntity(at);
        h.runAfterDelay(15, () -> {
            String text = storage.describe().getString();
            h.assertTrue(text.contains(Integer.toString(343 * QuantumStorageBlockEntity.ITEMS)), "343 units: " + text);
            h.assertTrue(items(h, hatch).insertItem(0, new ItemStack(Items.EMERALD, 20), false).isEmpty(), "takes emeralds");
        });
        h.runAfterDelay(35, () -> {
            ChestBlockEntity chest = h.getBlockEntity(roof.above());
            h.assertTrue(chest.countItem(Items.EMERALD) == 20, "out through the roof");
            chest.clearContent();
            BlockPos.betweenClosed(at.offset(-4, -1, 0), at.offset(4, 8, 8)).forEach(pos -> h.setBlock(pos, Blocks.AIR));
            h.succeed();
        });
    }

    /** In at a hatch, out at a port what its pictures show, and both only with power. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void portsNeedPower(GameTestHelper h) {
        QuantumStorageBlockEntity storage = build(h);
        BlockPos port = new BlockPos(5, 2, 3);
        h.setBlock(port, ModBlocks.EXPORT_PORT.get());
        h.setBlock(port.east(), Blocks.CHEST);
        ExportPortBlockEntity export = h.getBlockEntity(port);
        export.items.setStackInSlot(4, new ItemStack(Items.DIAMOND));
        ItemStack diamonds = new ItemStack(Items.DIAMOND, 70), dirt = new ItemStack(Items.DIRT, 9);
        EnergyHatchBlockEntity hatch = h.getBlockEntity(POWER);
        boolean[] on = {false};
        h.onEachTick(() -> hatch.energy.set(on[0] ? hatch.energy.capacity() : 0));
        h.runAfterDelay(50, () -> {
            h.assertTrue(items(h, HATCH).insertItem(0, dirt, false).getCount() == 9, "no power");
            on[0] = true;
        });
        h.runAfterDelay(70, () -> {
            h.assertTrue(items(h, HATCH).insertItem(0, dirt, false).isEmpty() && items(h, HATCH).insertItem(0, diamonds, true).isEmpty(), "takes all kinds");
            items(h, HATCH).insertItem(0, diamonds, false);
            h.assertTrue(items(h, HATCH).extractItem(0, 64, false).isEmpty(), "gives nothing");
        });
        h.runAfterDelay(110, () -> {
            Stock stock = storage.stock(h.getLevel());
            ChestBlockEntity chest = h.getBlockEntity(port.east());
            h.assertTrue(chest.countItem(Items.DIAMOND) == 70, "only " + chest.countItem(Items.DIAMOND) + " came out, " + stock.counts());
            h.assertTrue(stock.counts().size() == 1 && stock.counts().getInt(dirt) == 9, "the dirt stays");
            h.succeed();
        });
    }

    /** A workbench beside a port, with a motor behind it. What it makes goes through a pipe into a hatch. */
    private static CraftingPortBlockEntity crafter(GameTestHelper h, BlockPos port, Direction out, BlockPos hatch, int... slots) {
        BlockPos at = port.relative(out);
        h.setBlock(port, ModBlocks.CRAFTING_PORT.get());
        h.setBlock(hatch, ModBlocks.ITEM_HATCH.get());
        h.setBlock(at, ModBlocks.WORKBENCH.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.SOUTH));
        h.setBlock(at.north(), ModBlocks.MOTOR.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.SOUTH));
        h.setBlock(at.south(), ModBlocks.ITEM_PIPES.get(PipeMaterial.values()[0]).get());
        h.getLevel().setBlockAndUpdate(h.absolutePos(at.south()), Block.updateFromNeighbourShapes(h.getBlockState(at.south()), h.getLevel(), h.absolutePos(at.south())));
        MotorBlockEntity motor = h.getBlockEntity(at.north());
        h.onEachTick(() -> motor.energy.set(motor.energy.capacity()));
        CraftingPortBlockEntity entity = h.getBlockEntity(port);
        WorkbenchBlockEntity workbench = h.getBlockEntity(at);
        h.assertTrue(entity.fits(workbench) && workbench.fits(entity), "a linking tool may join them");
        entity.setTarget(GlobalPos.of(h.getLevel().dimension(), workbench.getBlockPos()));
        return entity;
    }

    /** Three chests out of logs: planks first, at one workbench, and then the chests at another. */
    @GameTest(template = "empty", timeoutTicks = 1500)
    public static void ordersGoFromWorkbenchToWorkbench(GameTestHelper h) {
        QuantumStorageBlockEntity storage = build(h);
        CraftingPortBlockEntity planks = crafter(h, new BlockPos(5, 3, 2), Direction.EAST, HATCH), chests = crafter(h, new BlockPos(1, 3, 2), Direction.WEST, new BlockPos(1, 3, 3));
        WorkbenchBlockEntity first = h.getBlockEntity(new BlockPos(6, 3, 2)), second = h.getBlockEntity(new BlockPos(0, 3, 2));
        first.grid.setItem(4, new ItemStack(Items.OAK_LOG));
        first.grid.setItem(4, ItemStack.EMPTY);
        for (int slot = 0; slot < 9; slot++) {
            if (slot != 4) {
                second.grid.setItem(slot, new ItemStack(Items.OAK_PLANKS));
                second.grid.setItem(slot, ItemStack.EMPTY);
            }
        }
        power(h);
        ItemStack chest = new ItemStack(Items.CHEST), log = new ItemStack(Items.OAK_LOG);
        h.startSequence().thenIdle(60).thenExecute(() -> {
            Stock stock = storage.stock(h.getLevel());
            stock.put(log.copyWithCount(7));
            h.assertTrue(stock.orderable().size() == 2, "planks and chests");
            Component missing = stock.order(chest, 4);
            h.assertTrue(missing != null && missing.getString().contains("1 Oak Log") && storage.job() == null, "eight logs would be needed: " + missing);
            h.assertTrue(stock.order(chest, 3) == null && stock.order(chest, 1) != null, "three are fine, but only one order at a time");
            h.assertTrue(storage.job().steps.getFirst().port.equals(planks.getBlockPos()) && storage.job().steps.getFirst().crafts == 6 && storage.job().steps.getLast().port.equals(chests.getBlockPos())
                    && storage.job().steps.getLast().crafts == 3, "six times planks, then three chests");
        }).thenWaitUntil(() -> h.assertTrue(storage.job() == null, "still at it: " + storage.stock(h.getLevel()).order())).thenExecute(() -> {
            Stock stock = storage.stock(h.getLevel());
            h.assertTrue(stock.counts().getInt(chest) == 3 && stock.counts().getInt(log) == 1 && stock.counts().getInt(new ItemStack(Items.OAK_PLANKS)) == 0, "three chests, one log: " + stock.counts());
            h.setBlock(new BlockPos(6, 3, 2), Blocks.STONE);
            h.assertTrue(stock.orderable().size() == 1, "without its workbench a port makes nothing");
        }).thenSucceed();
    }

    /** Pistons of four ingredients, at a workbench that is 60 blocks of pipe away, and as far back. Up in the air, where nothing is in the way. */
    @GameTest(template = "empty", timeoutTicks = 20000)
    public static void ordersGoOverLongPipes(GameTestHelper h) {
        int far = 60, amount = 40;
        ServerLevel level = h.getLevel();
        QuantumStorageBlockEntity storage = build(h);
        BlockPos port = new BlockPos(5, 3, 2), there = port.east(), back = HATCH.east(), bench = there.above(far);
        Map<BlockPos, BlockState> before = new HashMap<>();
        BlockPos.betweenClosed(there.north(), bench.south()).forEach(pos -> before.put(pos.immutable(), h.getBlockState(pos)));
        h.setBlock(port, ModBlocks.CRAFTING_PORT.get());
        h.setBlock(bench, ModBlocks.WORKBENCH.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.SOUTH));
        h.setBlock(bench.north(), ModBlocks.MOTOR.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.SOUTH));
        for (int y = 0; y <= far; y++) {
            h.setBlock(back.above(y), ModBlocks.ITEM_PIPES.get(PipeMaterial.BRONZE).get());
            if (y < far) {
                h.setBlock(there.above(y), ModBlocks.ITEM_PIPES.get(PipeMaterial.STONE).get());
            }
        }
        before.keySet().stream().filter(pos -> h.getBlockState(pos).getBlock() instanceof ItemPipeBlock)
                .forEach(pos -> level.setBlockAndUpdate(h.absolutePos(pos), Block.updateFromNeighbourShapes(h.getBlockState(pos), level, h.absolutePos(pos))));
        WorkbenchBlockEntity workbench = h.getBlockEntity(bench);
        Item[] recipe = {Items.OAK_PLANKS, Items.OAK_PLANKS, Items.OAK_PLANKS, Items.COBBLESTONE, Items.IRON_INGOT, Items.COBBLESTONE, Items.COBBLESTONE, Items.REDSTONE, Items.COBBLESTONE};
        for (int slot = 0; slot < recipe.length; slot++) {
            workbench.grid.setItem(slot, new ItemStack(recipe[slot]));
            workbench.grid.setItem(slot, ItemStack.EMPTY);
        }
        CraftingPortBlockEntity crafting = h.getBlockEntity(port);
        crafting.setTarget(GlobalPos.of(level.dimension(), workbench.getBlockPos()));
        MotorBlockEntity motor = h.getBlockEntity(bench.north());
        h.onEachTick(() -> motor.energy.set(motor.energy.capacity()));
        power(h);
        ItemStack piston = new ItemStack(Items.PISTON);
        h.startSequence().thenIdle(60).thenExecute(() -> {
            Stock stock = storage.stock(level);
            stock.put(new ItemStack(Items.OAK_PLANKS, 64));
            stock.put(new ItemStack(Items.OAK_PLANKS, 56));
            stock.put(new ItemStack(Items.COBBLESTONE, 64));
            stock.put(new ItemStack(Items.COBBLESTONE, 64));
            stock.put(new ItemStack(Items.COBBLESTONE, 32));
            stock.put(new ItemStack(Items.IRON_INGOT, 40));
            stock.put(new ItemStack(Items.REDSTONE, 40));
            Component problem = stock.order(piston, amount);
            h.assertTrue(problem == null, "exactly enough, but " + problem);
        }).thenWaitUntil(() -> {
            h.assertTrue(storage.job() == null, "still at it: " + storage.stock(level).order());
        }).thenExecute(() -> {
            Stock stock = storage.stock(level);
            h.assertTrue(stock.counts().getInt(piston) == amount && stock.counts().size() == 1, "all pistons and nothing left over: " + stock.counts());
            h.assertTrue(workbench.grid.isEmpty(), "nothing stays in the workbench");
            before.forEach((pos, state) -> level.setBlock(h.absolutePos(pos), state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
        }).thenSucceed();
    }

    /** A builder on the roof takes its blocks through an export port, and has the planks made that are missing. */
    @GameTest(template = "empty", timeoutTicks = 900)
    public static void builderBuildsOutOfTheStore(GameTestHelper h) {
        BuilderTests.site(h);
        h.setBlock(new BlockPos(1, 2, 1), Blocks.OAK_PLANKS);
        h.setBlock(new BlockPos(2, 2, 2), Blocks.STONE);
        h.setBlock(new BlockPos(3, 2, 2), Blocks.OAK_PLANKS);
        h.setBlock(new BlockPos(3, 2, 3), Blocks.OAK_PLANKS);
        ItemStack blueprint = BuilderTests.copy(h);
        h.assertTrue(!blueprint.isEmpty(), "should be copied");
        BlockPos.betweenClosed(0, 1, 0, 7, 2, 7).forEach(pos -> h.setBlock(pos, Blocks.AIR));
        QuantumStorageBlockEntity storage = build(h);
        crafter(h, new BlockPos(5, 3, 2), Direction.EAST, HATCH);
        WorkbenchBlockEntity planks = h.getBlockEntity(new BlockPos(6, 3, 2));
        planks.grid.setItem(4, new ItemStack(Items.OAK_LOG));
        planks.grid.setItem(4, ItemStack.EMPTY);
        BlockPos port = new BlockPos(3, 5, 2), at = port.above();
        h.setBlock(port, ModBlocks.EXPORT_PORT.get());
        BlockPos.betweenClosed(1, 6, 1, 5, 7, 5).forEach(pos -> h.setBlock(pos, Blocks.AIR));
        h.setBlock(at, ModBlocks.BUILDER.get().defaultBlockState().setValue(BuilderBlock.FACING, Direction.NORTH));
        BuilderBlockEntity builder = h.getBlockEntity(at);
        EnergyHatchBlockEntity hatch = h.getBlockEntity(POWER);
        boolean[] on = {true};
        h.onEachTick(() -> {
            builder.energy.set(builder.energy.capacity());
            hatch.energy.set(on[0] ? hatch.energy.capacity() : 0);
        });
        h.startSequence().thenIdle(60).thenExecute(() -> {
            storage.stock(h.getLevel()).put(new ItemStack(Items.STONE, 5));
            on[0] = false;
        }).thenIdle(100).thenExecute(() -> BuilderTests.insert(builder, blueprint)).thenIdle(60).thenExecute(() -> {
            h.assertBlockPresent(Blocks.AIR, new BlockPos(3, 6, 4)); // no power, no blocks
            on[0] = true;
        }).thenWaitUntil(() -> h.assertBlockPresent(Blocks.STONE, new BlockPos(3, 6, 4))).thenIdle(60).thenExecute(() -> {
            h.assertTrue(storage.job() == null && !builder.isDone(), "without logs there is nothing to order");
            storage.stock(h.getLevel()).put(new ItemStack(Items.OAK_LOG, 3));
        }).thenWaitUntil(() -> h.assertTrue(builder.isDone(), "should finish: " + builder.describe().getString())).thenExecute(() -> {
            Stock stock = storage.stock(h.getLevel());
            int placed = (int) BlockPos.betweenClosedStream(2, 6, 3, 4, 6, 5).filter(pos -> h.getBlockState(pos).is(Blocks.OAK_PLANKS)).count();
            h.assertTrue(placed == 3 && stock.counts().getInt(new ItemStack(Items.STONE)) == 4, placed + " planks, and " + stock.counts());
            BlockPos.betweenClosed(1, 6, 1, 5, 7, 5).forEach(pos -> h.setBlock(pos, Blocks.AIR));
        }).thenSucceed();
    }

    /** What has left comes home as something nobody ordered; what hasn't goes back at once. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void ordersCanBeCancelled(GameTestHelper h) {
        QuantumStorageBlockEntity storage = build(h);
        CraftingPortBlockEntity port = crafter(h, new BlockPos(5, 3, 2), Direction.EAST, HATCH);
        WorkbenchBlockEntity workbench = h.getBlockEntity(new BlockPos(6, 3, 2));
        workbench.grid.setItem(4, new ItemStack(Items.OAK_LOG, 64)); // so that nothing more fits in
        power(h);
        ItemStack log = new ItemStack(Items.OAK_LOG);
        h.startSequence().thenIdle(45).thenExecute(() -> {
            workbench.grid.setItem(4, new ItemStack(Items.OAK_LOG, 64));
            storage.stock(h.getLevel()).put(log.copyWithCount(20));
            h.assertTrue(storage.stock(h.getLevel()).order(new ItemStack(Items.OAK_PLANKS), 80) == null, "there is enough");
        }).thenWaitUntil(() -> h.assertTrue(storage.stock(h.getLevel()).counts().getInt(log) < 20, "should begin")).thenExecute(() -> {
            CraftingJob loaded = CraftingJob.load(storage.job().save(h.getLevel().registryAccess()), h.getLevel().registryAccess());
            h.assertTrue(loaded.amount == 80 && loaded.steps.size() == 1 && loaded.steps.getFirst().sent == storage.job().steps.getFirst().sent, "an order is saved");
            int waiting = 0;
            for (int slot = 0; slot < PortBlockEntity.SLOTS; slot++) {
                waiting += port.items.getStackInSlot(slot).getCount();
            }
            int before = storage.stock(h.getLevel()).counts().getInt(log);
            storage.stock(h.getLevel()).cancelOrder();
            h.assertTrue(storage.job() == null && port.isEmpty() && storage.stock(h.getLevel()).counts().getInt(log) == before + waiting, "they should be back");
        }).thenSucceed();
    }

    /** It fills up by itself, but not out of what it should keep, and gives way to a player. */
    @GameTest(template = "empty", timeoutTicks = 1200)
    public static void storeKeepsWhatIsWanted(GameTestHelper h) {
        QuantumStorageBlockEntity storage = build(h);
        crafter(h, new BlockPos(5, 3, 2), Direction.EAST, HATCH);
        crafter(h, new BlockPos(1, 3, 2), Direction.WEST, new BlockPos(1, 3, 3));
        WorkbenchBlockEntity blocks = h.getBlockEntity(new BlockPos(6, 3, 2)), ingots = h.getBlockEntity(new BlockPos(0, 3, 2));
        for (int slot = 0; slot < 9; slot++) {
            blocks.grid.setItem(slot, new ItemStack(Items.GOLD_INGOT));
            blocks.grid.setItem(slot, ItemStack.EMPTY);
        }
        ingots.grid.setItem(4, new ItemStack(Items.GOLD_BLOCK));
        ingots.grid.setItem(4, ItemStack.EMPTY);
        power(h);
        ItemStack block = new ItemStack(Items.GOLD_BLOCK), ingot = new ItemStack(Items.GOLD_INGOT);
        h.startSequence().thenIdle(60).thenExecute(() -> {
            Stock stock = storage.stock(h.getLevel());
            stock.put(ingot.copyWithCount(12));
            stock.put(block);
            stock.keep(block, 2);
            stock.keep(ingot, 12);
            stock.keep(new ItemStack(Items.DIRT), 5);
            h.assertTrue(stock.orderable().size() == 2 && stock.orderable().getInt(block) == 2 && stock.orderable().getInt(ingot) == 12, "keeps both, but not dirt that nothing makes");
        }).thenIdle(400).thenExecute(() -> {
            Stock stock = storage.stock(h.getLevel());
            h.assertTrue(storage.job() == null && stock.counts().getInt(block) == 1 && stock.counts().getInt(ingot) == 12, "no block out of the ingots that it keeps: " + stock.counts());
            stock.put(ingot.copyWithCount(9));
        }).thenWaitUntil(() -> h.assertTrue(storage.job() != null && storage.job().automatic, "nine more, and it begins by itself")).thenExecute(() -> {
            Stock stock = storage.stock(h.getLevel());
            h.assertTrue(stock.order(ingot, 9) == null && !storage.job().automatic && storage.job().kind.is(Items.GOLD_INGOT), "a player comes first");
            stock.cancelOrder();
            h.assertTrue(stock.orderable().getInt(ingot) == 12, "that has nothing to do with what it keeps");
        }).thenWaitUntil(() -> h.assertTrue(storage.stock(h.getLevel()).counts().getInt(block) == 2 && storage.stock(h.getLevel()).counts().getInt(ingot) == 12, "then two blocks and twelve ingots: "
                + storage.stock(h.getLevel()).counts())).thenExecute(() -> {
            QuantumStorageBlockEntity loaded = new QuantumStorageBlockEntity(storage.getBlockPos(), storage.getBlockState());
            loaded.loadWithComponents(storage.saveWithoutMetadata(h.getLevel().registryAccess()), h.getLevel().registryAccess());
            h.assertTrue(loaded.saveWithoutMetadata(h.getLevel().registryAccess()).equals(storage.saveWithoutMetadata(h.getLevel().registryAccess())), "saved and loaded");
            storage.stock(h.getLevel()).keep(block, 0);
            h.assertTrue(storage.stock(h.getLevel()).orderable().getInt(block) == 0, "0 ends it");
        }).thenSucceed();
    }

    /** A supply link fills up the hand from it: only what is used by hand, only from a whole device in the same world, and also when that isn't loaded. */
    @GameTest(template = "empty", batch = "supply_link")
    public static void supplyLinkFillsTheHand(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        QuantumStorageBlockEntity storage = build(h);
        Stock stock = storage.stock(level);
        stock.put(new ItemStack(Items.TORCH, 64));
        stock.put(new ItemStack(Items.TORCH, 20));
        stock.put(new ItemStack(Items.DIAMOND, 9));
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack link = ModItems.SUPPLY_LINK.toStack(), torches = new ItemStack(Items.TORCH, 31), diamond = new ItemStack(Items.DIAMOND);
        link.set(ModDataComponents.ENERGY, 3 * SupplyLinkItem.JOULES);
        h.assertTrue(SupplyLinkItem.problem(level, link) != null, "not linked yet");
        player.setItemInHand(InteractionHand.MAIN_HAND, link);
        link.onItemUseFirst(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(h.absolutePos(AT)), Direction.NORTH, h.absolutePos(AT), false)));
        SupplyLinkItem.fill(level, link, torches);
        h.assertTrue(torches.getCount() == 64 && stock.counts().getInt(torches) == 51 && EnergyItem.energy(link) == 2 * SupplyLinkItem.JOULES, "33 torches came");
        SupplyLinkItem.fill(level, link, torches);
        SupplyLinkItem.fill(level, link, diamond);
        h.assertTrue(diamond.getCount() == 1 && EnergyItem.energy(link) == 2 * SupplyLinkItem.JOULES, "nothing to do for a full stack, nor for a diamond");
        torches.setCount(5);
        h.setBlock(AT.above(3), Blocks.AIR); // an edge
        h.runAfterDelay(100, () -> {
            SupplyLinkItem.fill(level, link, torches);
            h.assertTrue(torches.getCount() == 5, "not whole");
            QuantumStore store = QuantumStore.of(level.getServer(), storage.id(level));
            BlockPos far = h.absolutePos(AT).north(18_000);
            store.setOwner(GlobalPos.of(level.dimension(), far));
            SupplyLinkItem.fill(level, link, torches);
            h.assertTrue(torches.getCount() == 56 && store.count(torches) == 0 && !level.isLoaded(far), "the last 51, and nothing loads");
            store.setOwner(GlobalPos.of(Level.NETHER, far));
            h.assertTrue(SupplyLinkItem.problem(level, link) != null, "not between worlds");
            store.setOwner(null);
            h.assertTrue(SupplyLinkItem.problem(level, link) != null, "nor when it is packed up");
            store.setOwner(GlobalPos.of(level.dimension(), h.absolutePos(AT)));
            h.succeed();
        });
    }

    /** The same screen in the hand: also while nobody is at the storage, but only as long as one holds it, in the same world. */
    @GameTest(template = "empty", batch = "supply_link")
    public static void tabletOpensTheStorage(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        QuantumStorageBlockEntity storage = build(h);
        storage.stock(level).put(new ItemStack(Items.DIAMOND, 9));
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        ItemStack tablet = ModItems.STORAGE_TABLET.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, tablet);
        tablet.set(ModDataComponents.ENERGY, 2 * StorageTabletItem.OPENING);
        tablet.use(level, player, InteractionHand.MAIN_HAND);
        h.assertTrue(player.containerMenu == player.inventoryMenu, "not linked yet");
        UUID id = storage.id(level);
        tablet.set(ModDataComponents.STORE, id);
        tablet.use(level, player, InteractionHand.MAIN_HAND);
        h.assertTrue(player.containerMenu instanceof DeskMenu && EnergyItem.energy(tablet) == StorageTabletItem.OPENING, "opens");
        AbstractContainerMenu menu = player.containerMenu;
        menu.getSlot(0).set(new ItemStack(Items.EMERALD, 3));
        QuantumStore store = QuantumStore.of(level.getServer(), id);
        BlockPos far = h.absolutePos(AT).north(18_000);
        store.setOwner(GlobalPos.of(level.dimension(), far));
        Stock stock = QuantumStorageBlockEntity.stock(level, id);
        h.assertTrue(menu.stillValid(player) && stock.take(new ItemStack(Items.DIAMOND), 4).getCount() == 4 && stock.put(new ItemStack(Items.APPLE, 5)).isEmpty(), "from far away");
        h.assertTrue(store.count(new ItemStack(Items.APPLE)) == 5 && !level.isLoaded(far) && stock.orderable().isEmpty(), "nothing loads, and nothing is made");
        player.closeContainer();
        h.assertTrue(store.count(new ItemStack(Items.EMERALD)) == 3, "what lay in the grid goes back");
        tablet.use(level, player, InteractionHand.MAIN_HAND);
        player.getInventory().setItem(player.getInventory().selected, ItemStack.EMPTY);
        h.assertFalse(player.containerMenu.stillValid(player), "not without the tablet");
        player.setItemInHand(InteractionHand.MAIN_HAND, tablet);
        store.setOwner(GlobalPos.of(Level.NETHER, far));
        h.assertTrue(!player.containerMenu.stillValid(player) && QuantumStorageBlockEntity.stock(level, id) == null, "not between worlds");
        player.closeContainer();
        store.setOwner(GlobalPos.of(level.dimension(), h.absolutePos(AT)));
        tablet.use(level, player, InteractionHand.MAIN_HAND);
        h.assertTrue(player.containerMenu == player.inventoryMenu, "empty");
        level.getServer().getPlayerList().remove(player);
        h.succeed();
    }

    /** It is made out of a link, and stays linked and charged. */
    @GameTest(template = "empty")
    public static void tabletKeepsTheLink(GameTestHelper h) {
        ItemStack link = ModItems.SUPPLY_LINK.toStack(), shell = new ItemStack(Items.SHULKER_SHELL), plate = ModItems.TITANIUM_PLATE.toStack(), none = ItemStack.EMPTY;
        UUID id = UUID.randomUUID();
        link.set(ModDataComponents.STORE, id);
        link.set(ModDataComponents.ENERGY, 1234);
        CraftingInput input = CraftingInput.of(3, 3, List.of(none, shell, none, plate, link, plate, none, new ItemStack(ModBlocks.STORE_DESK), none));
        ItemStack made = h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, h.getLevel()).map(r -> r.value().assemble(input, h.getLevel().registryAccess())).orElse(none);
        h.assertTrue(made.is(ModItems.STORAGE_TABLET) && id.equals(made.get(ModDataComponents.STORE)) && EnergyItem.energy(made) == 1234, "a linked tablet");
        h.succeed();
    }
}
