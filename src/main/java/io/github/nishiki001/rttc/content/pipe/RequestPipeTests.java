package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.MotorBlockEntity;
import io.github.nishiki001.rttc.content.workbench.WorkbenchBlockEntity;
import io.github.nishiki001.rttc.kinetic.DirectionalMachineBlock;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** A line of pipes from west to east, with a chest at the south of some of them. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class RequestPipeTests {
    private static final String EMPTY = "empty";
    private static final int Y = 2, Z = 3;
    private static final PipeMaterial B = PipeMaterial.BRONZE, P = PipeMaterial.PROVIDER, R = PipeMaterial.REQUEST, S = PipeMaterial.STORAGE, U = PipeMaterial.SUPPLIER, C = PipeMaterial.CRAFTING;
    private static final Item PLANKS = Items.OAK_PLANKS;

    private RequestPipeTests() {}

    private static BlockPos at(int x) {
        return new BlockPos(x, Y, Z);
    }

    private static BlockPos chest(int x) {
        return at(x).south();
    }

    private static void line(GameTestHelper h, PipeMaterial... pipes) {
        for (int x = 0; x < pipes.length; x++) {
            h.setBlock(at(x), ModBlocks.ITEM_PIPES.get(pipes[x]).get());
            if (ModBlocks.ITEM_PIPES.get(pipes[x]).get() instanceof StationPipeBlock && pipes[x] != PipeMaterial.CRAFTING) {
                h.setBlock(chest(x), Blocks.BARREL);
            }
        }
        connect(h, pipes.length);
    }

    /** What a player's placing does by itself. */
    private static void connect(GameTestHelper h, int length) {
        for (int x = 0; x < length; x++) {
            BlockPos pos = h.absolutePos(at(x));
            h.getLevel().setBlockAndUpdate(pos, Block.updateFromNeighbourShapes(h.getLevel().getBlockState(pos), h.getLevel(), pos));
        }
    }

    private static Container container(GameTestHelper h, int x) {
        return h.getBlockEntity(chest(x));
    }

    private static void put(GameTestHelper h, int x, Item item, int count) {
        Container chest = container(h, x);
        for (int slot = 0; count > 0; slot++) {
            if (chest.getItem(slot).isEmpty()) {
                chest.setItem(slot, new ItemStack(item, Math.min(count, item.getDefaultMaxStackSize())));
                count -= item.getDefaultMaxStackSize();
            }
        }
    }

    private static void fill(GameTestHelper h, int x, Item item, int free) {
        for (int slot = free; slot < 27; slot++) {
            container(h, x).setItem(slot, new ItemStack(item, item.getDefaultMaxStackSize()));
        }
    }

    private static Component order(GameTestHelper h, int x, Item item, int amount) {
        return h.<RequestPipeBlockEntity>getBlockEntity(at(x)).order(h.getLevel(), new ItemStack(item), amount);
    }

    private static void ordered(GameTestHelper h, int x, Item item, int amount) {
        Component refusal = order(h, x, item, amount);
        h.assertTrue(refusal == null, "should be possible: " + (refusal == null ? "" : refusal.getString()));
    }

    /** In the pipes, chests and on the ground. */
    private static int all(GameTestHelper h, Item item) {
        int count = h.getLevel().getEntitiesOfClass(ItemEntity.class, h.getBounds().expandTowards(0, -2, 0)).stream().map(ItemEntity::getItem).filter(s -> s.is(item)).mapToInt(ItemStack::getCount).sum();
        for (int x = 0; x < 8; x++) {
            if (h.getBlockState(at(x)).getBlock() instanceof ItemPipeBlock) {
                count += h.<ItemPipeBlockEntity>getBlockEntity(at(x)).items().stream().filter(i -> i.stack.is(item)).mapToInt(i -> i.stack.getCount()).sum();
            }
            if (h.getBlockState(chest(x)).is(Blocks.BARREL)) {
                count += container(h, x).countItem(item);
            }
        }
        return count;
    }

    private static void has(GameTestHelper h, int x, Item item, int count) {
        h.assertTrue(container(h, x).countItem(item) == count, "should have " + count + " " + item + ", not " + container(h, x).countItem(item));
    }

    /** Past another chest, and nothing comes that wasn't asked for. */
    @GameTest(template = EMPTY, timeoutTicks = 1200)
    public static void requestsComeFromAnywhere(GameTestHelper h) {
        line(h, P, B, B, P, B, R);
        h.setBlock(chest(2), Blocks.BARREL);
        connect(h, 6);
        put(h, 0, Items.COBBLESTONE, 100);
        put(h, 3, Items.COBBLESTONE, 50);
        put(h, 3, Items.DIRT, 10);
        h.onEachTick(() -> h.assertTrue(all(h, Items.COBBLESTONE) == 150, "lost or doubled: " + all(h, Items.COBBLESTONE)));
        h.startSequence().thenIdle(40).thenExecute(() -> {
            has(h, 5, Items.COBBLESTONE, 0);
            h.assertTrue(order(h, 5, Items.COBBLESTONE, 151) != null, "there are only 150");
            h.assertTrue(order(h, 5, Items.STONE, 1) != null, "there is none");
            ordered(h, 5, Items.COBBLESTONE, 130);
            h.assertTrue(order(h, 5, Items.COBBLESTONE, 21) != null, "the others are spoken for");
            ordered(h, 5, Items.COBBLESTONE, 20);
        }).thenWaitUntil(() -> has(h, 5, Items.COBBLESTONE, 150)).thenExecute(() -> {
            has(h, 2, Items.COBBLESTONE, 0);
            has(h, 5, Items.DIRT, 0);
            h.assertTrue(h.<RequestPipeBlockEntity>getBlockEntity(at(5)).orders().isEmpty(), "nothing left to wait for");
        }).thenSucceed();
    }

    /** With a full chest nothing leaves the other one, and it goes on when there is room. */
    @GameTest(template = EMPTY, timeoutTicks = 1200)
    public static void requestsWaitForRoom(GameTestHelper h) {
        line(h, P, B, B, R);
        put(h, 0, Items.COBBLESTONE, 300);
        fill(h, 3, Items.DIRT, 1);
        h.startSequence().thenIdle(5).thenExecute(() -> ordered(h, 3, Items.COBBLESTONE, 200)).thenIdle(200).thenExecute(() -> {
            has(h, 3, Items.COBBLESTONE, 64);
            has(h, 0, Items.COBBLESTONE, 236);
            container(h, 3).clearContent();
        }).thenWaitUntil(() -> has(h, 3, Items.COBBLESTONE, 136)).thenIdle(60).thenExecute(() -> {
            has(h, 3, Items.COBBLESTONE, 136);
            has(h, 0, Items.COBBLESTONE, 100);
            h.assertTrue(all(h, Items.COBBLESTONE) == 236, "nothing is lost");
        }).thenSucceed();
    }

    /** What was on its way is sent again as soon as there is a way. */
    @GameTest(template = EMPTY, timeoutTicks = 1500)
    public static void requestsSurviveABrokenPipe(GameTestHelper h) {
        line(h, P, B, B, B, B, R);
        put(h, 0, Items.COBBLESTONE, 128);
        h.onEachTick(() -> h.assertTrue(all(h, Items.COBBLESTONE) == 128, "lost or doubled: " + all(h, Items.COBBLESTONE)));
        h.startSequence().thenIdle(5).thenExecute(() -> ordered(h, 5, Items.COBBLESTONE, 64))
                .thenWaitUntil(() -> h.assertTrue(!h.<ItemPipeBlockEntity>getBlockEntity(at(3)).items().isEmpty(), "on its way"))
                .thenExecute(() -> h.setBlock(at(3), Blocks.AIR)).thenIdle(60).thenExecute(() -> {
                    has(h, 5, Items.COBBLESTONE, 0);
                    has(h, 0, Items.COBBLESTONE, 64);
                    h.setBlock(at(3), ModBlocks.ITEM_PIPES.get(B).get());
                    connect(h, 6);
                }).thenWaitUntil(() -> has(h, 5, Items.COBBLESTONE, 64)).thenExecute(() -> has(h, 0, Items.COBBLESTONE, 0)).thenSucceed();
    }

    /** The one who asked is gone: it goes to a store, and to the one that has some of it. */
    @GameTest(template = EMPTY, timeoutTicks = 1500)
    public static void lostItemsGoToAStore(GameTestHelper h) {
        line(h, S, S, P, B, B, B, B, R);
        put(h, 1, Items.COBBLESTONE, 1);
        put(h, 0, Items.DIRT, 1);
        put(h, 2, Items.COBBLESTONE, 64);
        container(h, 2).setItem(5, new ItemStack(Items.STICK));
        h.onEachTick(() -> h.assertTrue(all(h, Items.COBBLESTONE) == 65, "lost or doubled: " + all(h, Items.COBBLESTONE)));
        h.startSequence().thenIdle(5).thenExecute(() -> ordered(h, 7, Items.COBBLESTONE, 65))
                .thenWaitUntil(() -> h.assertTrue(!h.<ItemPipeBlockEntity>getBlockEntity(at(5)).items().isEmpty(), "on its way"))
                .thenExecute(() -> h.setBlock(at(7), Blocks.AIR)).thenWaitUntil(() -> has(h, 1, Items.COBBLESTONE, 65)).thenSucceed();
    }

    /** What comes in without an address goes to a store, not to the chest of the provider. */
    @GameTest(template = EMPTY, timeoutTicks = 600)
    public static void storesTakeWhatHasNoAddress(GameTestHelper h) {
        line(h, B, P, R, B, S);
        fill(h, 4, Items.DIRT, 1);
        h.startSequence().thenIdle(5).thenExecute(() -> {
            ItemPipeBlockEntity pipe = h.getBlockEntity(at(0));
            h.assertTrue(pipe.entrance(Direction.UP).insertItem(0, new ItemStack(Items.STICK, 64), false).isEmpty(), "takes it");
            h.assertTrue(pipe.entrance(Direction.UP).insertItem(0, new ItemStack(Items.STICK, 10), false).isEmpty(), "takes it");
        }).thenWaitUntil(() -> has(h, 4, Items.STICK, 64)).thenIdle(100).thenExecute(() -> {
            has(h, 1, Items.STICK, 0);
            has(h, 2, Items.STICK, 0);
            h.assertTrue(all(h, Items.STICK) == 74, "the rest waits in the pipes");
        }).thenSucceed();
    }

    /** Two streams that meet head-on in one line, much more than fits into it. */
    @GameTest(template = EMPTY, timeoutTicks = 3000)
    public static void streamsPassEachOther(GameTestHelper h) {
        line(h, P, R, B, B, R, P);
        put(h, 0, Items.COBBLESTONE, 1000);
        put(h, 5, Items.DIRT, 1000);
        h.startSequence().thenIdle(5).thenExecute(() -> {
            ordered(h, 4, Items.COBBLESTONE, 1000);
            ordered(h, 1, Items.DIRT, 1000);
        }).thenWaitUntil(() -> {
            has(h, 4, Items.COBBLESTONE, 1000);
            has(h, 1, Items.DIRT, 1000);
        }).thenSucceed();
    }

    /** An iron pipe the wrong way round: there is a way back, but none there. */
    @GameTest(template = EMPTY, timeoutTicks = 800)
    public static void requestsRespectOneWayPipes(GameTestHelper h) {
        line(h, P, B, PipeMaterial.IRON, B, R);
        put(h, 0, Items.COBBLESTONE, 10);
        BlockPos iron = at(2);
        h.setBlock(iron, h.getBlockState(iron).setValue(OneWayPipeBlock.OUT, Direction.WEST));
        h.startSequence().thenIdle(5).thenExecute(() -> {
            h.assertTrue(order(h, 4, Items.COBBLESTONE, 1) != null, "there is no way");
            h.setBlock(iron, h.getBlockState(iron).setValue(OneWayPipeBlock.OUT, Direction.EAST));
        }).thenExecuteAfter(1, () -> ordered(h, 4, Items.COBBLESTONE, 10)).thenWaitUntil(() -> has(h, 4, Items.COBBLESTONE, 10)).thenSucceed();
    }

    /** At both halves of a double chest, and a store at the same one: everything counts once. */
    @GameTest(template = EMPTY, timeoutTicks = 600)
    public static void doubleChestsCountOnce(GameTestHelper h) {
        line(h, P, S, B, R);
        h.setBlock(chest(0), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH).setValue(ChestBlock.TYPE, ChestType.RIGHT));
        h.setBlock(chest(1), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH).setValue(ChestBlock.TYPE, ChestType.LEFT));
        if (ChestBlock.getConnectedDirection(h.getBlockState(chest(0))) != Direction.EAST) {
            h.setBlock(chest(0), h.getBlockState(chest(0)).setValue(ChestBlock.TYPE, ChestType.LEFT));
            h.setBlock(chest(1), h.getBlockState(chest(1)).setValue(ChestBlock.TYPE, ChestType.RIGHT));
        }
        put(h, 0, Items.COBBLESTONE, 40);
        h.startSequence().thenIdle(5).thenExecute(() -> {
            h.assertTrue(order(h, 3, Items.COBBLESTONE, 41) != null, "there are 40");
            ordered(h, 3, Items.COBBLESTONE, 40);
        }).thenWaitUntil(() -> has(h, 3, Items.COBBLESTONE, 40)).thenSucceed();
    }

    /** Always 20 coal in a furnace's chest, also when some is taken, and as many as there are. */
    @GameTest(template = EMPTY, timeoutTicks = 2500)
    public static void suppliersKeepAChestStocked(GameTestHelper h) {
        line(h, P, B, U);
        put(h, 0, Items.COAL, 30);
        SupplierPipeBlockEntity supplier = h.getBlockEntity(at(2));
        supplier.wanted.setStackInSlot(3, new ItemStack(Items.COAL, 20));
        h.startSequence().thenWaitUntil(() -> has(h, 2, Items.COAL, 20)).thenIdle(100).thenExecute(() -> {
            has(h, 2, Items.COAL, 20);
            container(h, 2).clearContent();
        }).thenWaitUntil(() -> has(h, 2, Items.COAL, 10)).thenExecute(() -> put(h, 0, Items.COAL, 64)).thenWaitUntil(() -> has(h, 2, Items.COAL, 20)).thenIdle(100)
                .thenExecute(() -> has(h, 2, Items.COAL, 20)).thenSucceed();
    }

    /** A workbench with its front to the pipe, and a motor behind it. */
    private static WorkbenchBlockEntity workbench(GameTestHelper h, int x, Item... recipe) {
        BlockPos pos = chest(x);
        h.setBlock(pos, ModBlocks.WORKBENCH.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.NORTH));
        h.setBlock(pos.south(), ModBlocks.MOTOR.get().defaultBlockState().setValue(DirectionalMachineBlock.FACING, Direction.NORTH));
        MotorBlockEntity motor = h.getBlockEntity(pos.south());
        h.onEachTick(() -> motor.energy.set(motor.energy.capacity()));
        WorkbenchBlockEntity workbench = h.getBlockEntity(pos);
        for (int slot = 0; slot < recipe.length; slot++) {
            workbench.grid.setItem(slot, new ItemStack(recipe[slot]));
            workbench.grid.setItem(slot, ItemStack.EMPTY);
        }
        connect(h, 8);
        return workbench;
    }

    private static void workshop(GameTestHelper h) {
        line(h, S, B, C, B, C, B, R);
        workbench(h, 2, Items.OAK_LOG);
        workbench(h, 4, PLANKS, PLANKS, PLANKS, PLANKS, Items.AIR, PLANKS, PLANKS, PLANKS, PLANKS);
    }

    /** Three chests out of logs: planks first, at one workbench, and then the chests at another. */
    @GameTest(template = EMPTY, timeoutTicks = 3000)
    public static void ordersAreMadeFromScratch(GameTestHelper h) {
        workshop(h);
        put(h, 0, Items.OAK_LOG, 7);
        h.startSequence().thenIdle(30).thenExecute(() -> {
            Component missing = order(h, 6, Items.CHEST, 4);
            h.assertTrue(missing != null && missing.getString().contains("1 Oak Log"), "eight logs would be needed: " + missing);
            ordered(h, 6, Items.CHEST, 3);
            h.assertTrue(order(h, 6, Items.CHEST, 1) != null, "six logs are spoken for");
            ordered(h, 6, Items.OAK_LOG, 1);
        }).thenWaitUntil(() -> has(h, 6, Items.CHEST, 3)).thenExecute(() -> {
            has(h, 6, Items.OAK_LOG, 1);
            h.assertTrue(all(h, Items.OAK_LOG) == 1 && all(h, PLANKS) == 0, "nothing too much");
            h.assertTrue(h.<CraftingPipeBlockEntity>getBlockEntity(at(4)).making(new ItemStack(Items.CHEST)) == 0, "done");
        }).thenSucceed();
    }

    /** Two orders for the same workbench, and what is left of the planks goes to the store. */
    @GameTest(template = EMPTY, timeoutTicks = 3000)
    public static void twoOrdersAtOnce(GameTestHelper h) {
        workshop(h);
        put(h, 0, Items.OAK_LOG, 9);
        h.startSequence().thenIdle(30).thenExecute(() -> {
            ordered(h, 6, PLANKS, 6);
            ordered(h, 6, Items.CHEST, 2);
            ordered(h, 6, PLANKS, 7);
        }).thenWaitUntil(() -> {
            has(h, 6, PLANKS, 13);
            has(h, 6, Items.CHEST, 2);
        }).thenWaitUntil(() -> has(h, 0, PLANKS, 4 * (9 - container(h, 0).countItem(Items.OAK_LOG)) - 13 - 16)).thenSucceed();
    }

    /** Someone takes the planks out of the store while they are needed: more are made. */
    @GameTest(template = EMPTY, timeoutTicks = 4000)
    public static void stolenPartsAreMadeAgain(GameTestHelper h) {
        workshop(h);
        put(h, 0, Items.OAK_LOG, 20);
        put(h, 0, PLANKS, 24);
        h.startSequence().thenIdle(30).thenExecute(() -> {
            ordered(h, 6, Items.CHEST, 3);
            for (int slot = 0; slot < 27; slot++) {
                if (container(h, 0).getItem(slot).is(PLANKS)) {
                    container(h, 0).setItem(slot, ItemStack.EMPTY);
                }
            }
        }).thenWaitUntil(() -> has(h, 6, Items.CHEST, 3)).thenExecute(() -> has(h, 0, Items.OAK_LOG, 14)).thenSucceed();
    }

    /** After a cancelled order the workbenches stop, and everything that was on its way goes back to the store. */
    @GameTest(template = EMPTY, timeoutTicks = 4000)
    public static void cancelledOrdersGoBack(GameTestHelper h) {
        workshop(h);
        put(h, 0, Items.OAK_LOG, 64);
        RequestPipeBlockEntity request = h.getBlockEntity(at(6));
        h.startSequence().thenIdle(30).thenExecute(() -> ordered(h, 6, Items.CHEST, 32)).thenWaitUntil(() -> h.assertTrue(container(h, 6).countItem(Items.CHEST) > 0, "started"))
                .thenExecute(() -> {
                    request.cancel(h.getLevel(), 0);
                    h.assertTrue(request.orders().isEmpty() && h.<CraftingPipeBlockEntity>getBlockEntity(at(2)).wants().isEmpty(), "forgotten");
                }).thenIdle(100).thenWaitUntil(() -> {
                    int chests = container(h, 6).countItem(Items.CHEST) + container(h, 0).countItem(Items.CHEST);
                    int planks = container(h, 0).countItem(PLANKS) + 8 * chests + 4 * container(h, 0).countItem(Items.OAK_LOG);
                    h.assertTrue(chests < 16 && planks == 256, "it should stop, and nothing is lost: " + chests + " chests, " + planks);
                }).thenSucceed();
    }

    /** A machine that isn't ours: the player says what it does. */
    @GameTest(template = EMPTY, timeoutTicks = 3000)
    public static void anyMachineCanBeUsed(GameTestHelper h) {
        line(h, P, B, C, R);
        h.setBlock(chest(2), Blocks.FURNACE);
        connect(h, 4);
        put(h, 0, Items.COBBLESTONE, 10);
        container(h, 2).setItem(1, new ItemStack(Items.COAL, 10));
        CraftingPipeBlockEntity pipe = h.getBlockEntity(at(2));
        h.startSequence().thenIdle(5).thenExecute(() -> {
            h.assertTrue(order(h, 3, Items.STONE, 1) != null, "nobody knows that yet");
            pipe.needs.setStackInSlot(0, new ItemStack(Items.COBBLESTONE));
            pipe.makes.setStackInSlot(0, new ItemStack(Items.STONE));
            ordered(h, 3, Items.STONE, 4);
        }).thenWaitUntil(() -> has(h, 3, Items.STONE, 4)).thenExecute(() -> has(h, 0, Items.COBBLESTONE, 6)).thenSucceed();
    }

    /** In the middle of everything, all pipes are saved and loaded again. */
    @GameTest(template = EMPTY, timeoutTicks = 3000)
    public static void ordersSurviveAReload(GameTestHelper h) {
        workshop(h);
        put(h, 0, Items.OAK_LOG, 8);
        Consumer<Integer> reload = x -> {
            BlockEntity before = h.getBlockEntity(at(x));
            CompoundTag tag = before.saveWithFullMetadata(h.getLevel().registryAccess());
            h.getLevel().removeBlockEntity(before.getBlockPos());
            h.getLevel().setBlockEntity(BlockEntity.loadStatic(before.getBlockPos(), before.getBlockState(), tag, h.getLevel().registryAccess()));
        };
        h.startSequence().thenIdle(30).thenExecute(() -> ordered(h, 6, Items.CHEST, 4)).thenIdle(70).thenExecute(() -> IntStream.range(0, 7).forEach(reload::accept)).thenIdle(100)
                .thenExecute(() -> IntStream.range(0, 7).forEach(reload::accept)).thenWaitUntil(() -> has(h, 6, Items.CHEST, 4))
                .thenExecute(() -> h.assertTrue(all(h, Items.OAK_LOG) == 0 && all(h, PLANKS) == 0, "nothing too much")).thenSucceed();
    }

    /** Through the menu, as from the screen: numbers that don't exist do nothing, and cancelling is by place in the list. */
    @GameTest(template = EMPTY)
    public static void menuOrders(GameTestHelper h) {
        workshop(h);
        put(h, 0, Items.OAK_LOG, 10);
        RequestPipeBlockEntity pipe = h.getBlockEntity(at(6));
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.moveTo(h.absoluteVec(at(6).above().getCenter()));
        h.startSequence().thenIdle(30).thenExecute(() -> {
            RequestMenu menu = new RequestMenu(1, player.getInventory(), pipe);
            PipeNetwork network = PipeNetworks.at(h.getLevel(), pipe.getBlockPos());
            h.assertTrue(network.stock(pipe).getInt(new ItemStack(Items.OAK_LOG)) == 10, "ten logs");
            menu.look(h.getLevel());
            h.assertTrue(menu.kinds().size() == 3, "logs, planks and chests: " + menu.kinds());
            menu.order(7, 1, BlockPos.ZERO);
            menu.order(-1, 1, BlockPos.ZERO);
            menu.order(0, 0, BlockPos.ZERO);
            h.assertTrue(pipe.orders().isEmpty(), "nothing of that means anything");
            menu.order(0, 4, BlockPos.ZERO);
            menu.order(0, 5, BlockPos.ZERO);
            menu.order(0, 6, BlockPos.ZERO);
            h.assertTrue(pipe.orders().size() == 2, "there aren't six more");
            menu.order(0, 0, BlockPos.ZERO);
            h.assertTrue(pipe.orders().values().iterator().next().amount() == 5, "the first one is cancelled");
            player.moveTo(h.absoluteVec(at(6).above(40).getCenter()));
            menu.order(0, 0, BlockPos.ZERO);
            h.assertTrue(pipe.orders().size() == 1, "too far away");
        }).thenSucceed();
    }

    /** Ordered at one pipe, sent to the chest at another; a place that isn't there gets nothing. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void ordersGoToAnotherChest(GameTestHelper h) {
        line(h, R, B, P, B, R);
        put(h, 2, Items.COBBLESTONE, 64);
        ((BarrelBlockEntity) container(h, 4)).applyComponents(DataComponentMap.builder().set(DataComponents.CUSTOM_NAME, Component.literal("Workshop")).build(), DataComponentPatch.EMPTY);
        RequestPipeBlockEntity here = h.getBlockEntity(at(0)), there = h.getBlockEntity(at(4));
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.moveTo(h.absoluteVec(at(0).above().getCenter()));
        h.startSequence().thenIdle(5).thenExecute(() -> {
            RequestMenu menu = new RequestMenu(1, player.getInventory(), here);
            menu.look(h.getLevel());
            h.assertTrue(here.places(h.getLevel()).equals(List.of(here, there)), "both, this one first");
            h.assertTrue(there.place(h.getLevel()).getString().equals("Workshop") && here.place(h.getLevel()).getString().contains("Barrel"), "by its name, or what it is");
            menu.order(0, 10, h.absolutePos(at(2)));
            h.assertTrue(here.orders().isEmpty() && there.orders().isEmpty(), "nobody orders at a provider");
            menu.order(0, 40, there.getBlockPos());
            h.assertTrue(here.orders().isEmpty() && there.orders().size() == 1, "the other one waits for it");
        }).thenWaitUntil(() -> has(h, 4, Items.COBBLESTONE, 40)).thenExecute(() -> has(h, 0, Items.COBBLESTONE, 0)).thenSucceed();
    }
}
