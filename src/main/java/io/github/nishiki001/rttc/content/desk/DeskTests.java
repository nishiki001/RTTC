package io.github.nishiki001.rttc.content.desk;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.storage.CrateBlockEntity;
import io.github.nishiki001.rttc.content.storage.CrateMaterial;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class DeskTests {
    private static final String EMPTY = "empty";
    private static final BlockPos DESK = new BlockPos(3, 2, 3), CHEST = DESK.east(), CRATE = CHEST.above(), LONELY = DESK.offset(-2, 0, 0);

    private DeskTests() {}

    /** A desk, a double chest beside it, a crate on that beside an interface on the desk, and a chest that touches none of them. */
    private static DeskMenu open(GameTestHelper h, ServerPlayer player) {
        h.setBlock(DESK, ModBlocks.STORE_DESK.get());
        var chest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH);
        h.setBlock(CHEST, chest.setValue(ChestBlock.TYPE, ChestType.LEFT));
        h.setBlock(CHEST.relative(ChestBlock.getConnectedDirection(chest.setValue(ChestBlock.TYPE, ChestType.LEFT))), chest.setValue(ChestBlock.TYPE, ChestType.RIGHT));
        h.setBlock(CRATE, ModBlocks.CRATES.get(CrateMaterial.WOOD).get());
        h.setBlock(DESK.above(), ModBlocks.STORAGE_INTERFACE.get());
        h.setBlock(LONELY, Blocks.CHEST);
        player.setPos(h.absoluteVec(DESK.above().getCenter()));
        DeskMenu menu = new DeskMenu(ModMenus.STORE_DESK.get(), 1, player.getInventory(), Stock.Source.at(h.getLevel(), h.absolutePos(DESK)));
        player.containerMenu = menu;
        return menu;
    }

    private static ServerPlayer player(GameTestHelper h) {
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.getInventory().clearContent();
        return player;
    }

    private static void close(GameTestHelper h, ServerPlayer player) {
        player.doCloseContainer();
        h.getLevel().getServer().getPlayerList().remove(player);
        h.succeed();
    }

    /** Both halves of it. */
    private static Container chest(GameTestHelper h) {
        return ChestBlock.getContainer((ChestBlock) Blocks.CHEST, h.getBlockState(CHEST), h.getLevel(), h.absolutePos(CHEST), true);
    }

    private static CrateBlockEntity crate(GameTestHelper h) {
        return h.getBlockEntity(CRATE);
    }

    private static int count(DeskMenu menu, ItemStack kind) {
        menu.broadcastChanges();
        for (int id = 0; id < menu.kinds(); id++) {
            if (ItemStack.isSameItemSameComponents(menu.kind(id), kind)) {
                return menu.count(id);
            }
        }
        return 0;
    }

    private static int id(DeskMenu menu, ItemStack kind) {
        for (int id = 0; id < menu.kinds(); id++) {
            if (ItemStack.isSameItemSameComponents(menu.kind(id), kind)) {
                return id;
            }
        }
        return -1;
    }

    @GameTest(template = EMPTY)
    public static void deskShowsWhatTouches(GameTestHelper h) {
        ServerPlayer player = player(h);
        DeskMenu menu = open(h, player);
        chest(h).setItem(0, new ItemStack(Items.IRON_INGOT, 10));
        chest(h).setItem(5, new ItemStack(Items.IRON_INGOT, 5));
        crate(h).insert(new ItemStack(Items.COBBLESTONE, 64), false);
        crate(h).insert(new ItemStack(Items.COBBLESTONE, 64), false);
        Container lonely = h.getBlockEntity(LONELY);
        lonely.setItem(0, new ItemStack(Items.DIAMOND));
        h.assertTrue(count(menu, new ItemStack(Items.IRON_INGOT)) == 15, "a double chest counts once, but shows " + count(menu, new ItemStack(Items.IRON_INGOT)));
        h.assertTrue(count(menu, new ItemStack(Items.COBBLESTONE)) == 128, "should see all that is in the crate");
        h.assertTrue(count(menu, new ItemStack(Items.DIAMOND)) == 0, "should not see a chest that doesn't touch");
        h.setBlock(CRATE, Blocks.AIR);
        look(menu);
        h.assertTrue(count(menu, new ItemStack(Items.COBBLESTONE)) == 0, "the crate is gone");
        close(h, player);
    }

    /** What only touches another chest or a cable isn't seen; what touches an interface at the end of a cable is. */
    @GameTest(template = EMPTY)
    public static void deskFollowsItsCable(GameTestHelper h) {
        ServerPlayer player = player(h);
        DeskMenu menu = open(h, player);
        ItemStack diamond = new ItemStack(Items.DIAMOND), dirt = new ItemStack(Items.DIRT);
        Container lonely = h.getBlockEntity(LONELY);
        lonely.setItem(0, diamond.copy());
        h.setBlock(LONELY.above(), Blocks.BARREL);
        Container barrel = h.getBlockEntity(LONELY.above());
        barrel.setItem(0, dirt.copy());
        BlockPos cable = DESK.south();
        h.setBlock(cable, ModBlocks.STORAGE_CABLE.get());
        h.setBlock(cable.west(), ModBlocks.STORAGE_CABLE.get());
        h.setBlock(cable.west(2), ModBlocks.STORAGE_CABLE.get());
        h.getLevel().setBlockAndUpdate(h.absolutePos(cable), Block.updateFromNeighbourShapes(h.getBlockState(cable), h.getLevel(), h.absolutePos(cable)));
        h.assertTrue(count(menu, diamond) == 0, "a cable alone takes nothing from a chest");
        h.setBlock(cable.west(2), ModBlocks.STORAGE_INTERFACE.get());
        look(menu);
        h.assertTrue(count(menu, diamond) == 1 && count(menu, dirt) == 0, "the chest at the interface, but not the barrel on that chest");
        h.setBlock(cable.west(), Blocks.AIR);
        look(menu);
        h.assertTrue(count(menu, diamond) == 0, "the cable is cut");
        close(h, player);
    }

    private static void look(DeskMenu menu) {
        for (int i = 0; i < 12; i++) {
            menu.broadcastChanges();
        }
    }

    @GameTest(template = EMPTY)
    public static void deskTakesAndPuts(GameTestHelper h) {
        ServerPlayer player = player(h);
        DeskMenu menu = open(h, player);
        ItemStack stone = new ItemStack(Items.COBBLESTONE), iron = new ItemStack(Items.IRON_INGOT);
        chest(h).setItem(0, new ItemStack(Items.IRON_INGOT, 10));
        crate(h).insert(stone.copyWithCount(64), false);
        crate(h).insert(stone.copyWithCount(40), false);
        menu.broadcastChanges();
        menu.click(id(menu, stone), DeskPayloads.Action.TAKE_STACK);
        h.assertTrue(menu.getCarried().getCount() == 64 && crate(h).content().count() == 40, "should take a stack");
        menu.click(0, DeskPayloads.Action.PUT_ONE);
        h.assertTrue(menu.getCarried().getCount() == 63 && crate(h).content().count() == 41, "should put in one");
        menu.click(id(menu, iron), DeskPayloads.Action.TAKE_STACK);
        h.assertTrue(menu.getCarried().is(Items.COBBLESTONE), "the hand is full");
        menu.click(0, DeskPayloads.Action.PUT_ALL);
        h.assertTrue(menu.getCarried().isEmpty() && crate(h).content().count() == 104, "should put in all, and into the crate");
        menu.click(id(menu, iron), DeskPayloads.Action.TAKE_HALF);
        h.assertTrue(menu.getCarried().getCount() == 5, "should take half of ten");
        menu.click(0, DeskPayloads.Action.PUT_ALL);
        menu.click(id(menu, iron), DeskPayloads.Action.TAKE_HOME);
        h.assertTrue(player.getInventory().countItem(Items.IRON_INGOT) == 10 && chest(h).isEmpty(), "should go to the inventory");
        menu.click(id(menu, iron), DeskPayloads.Action.TAKE_STACK);
        menu.click(99, DeskPayloads.Action.TAKE_STACK);
        h.assertTrue(menu.getCarried().isEmpty(), "there is no more");
        player.getInventory().clearContent();
        player.getInventory().setItem(0, new ItemStack(Items.DIRT, 7));
        menu.clicked(menu.slots.size() - 9, 0, ClickType.QUICK_MOVE, player);
        h.assertTrue(player.getInventory().isEmpty() && chest(h).countItem(Items.DIRT) == 7, "shift-click should put it into the chest");
        player.setPos(player.position().add(0, 30, 0));
        menu.click(id(menu, stone), DeskPayloads.Action.TAKE_STACK);
        h.assertTrue(menu.getCarried().isEmpty(), "not from far away");
        close(h, player);
    }

    /** Neither claims an empty crate nor burns what a player puts in. */
    @GameTest(template = EMPTY)
    public static void deskIsCarefulWithCrates(GameTestHelper h) {
        ServerPlayer player = player(h);
        DeskMenu menu = open(h, player);
        menu.setCarried(new ItemStack(Items.DIRT, 3));
        menu.click(0, DeskPayloads.Action.PUT_ALL);
        h.assertTrue(crate(h).content().isEmpty() && chest(h).countItem(Items.DIRT) == 3, "an empty crate stays free");
        h.setBlock(CHEST.east(), Blocks.AIR);
        h.setBlock(CHEST, Blocks.AIR);
        h.setBlock(CHEST, ModBlocks.CRATES.get(CrateMaterial.WOOD).get());
        CrateBlockEntity burns = h.getBlockEntity(CHEST);
        for (int i = 0; i < CrateMaterial.WOOD.stacks; i++) {
            burns.insert(new ItemStack(Items.COBBLESTONE, 64), false);
        }
        h.useBlock(CHEST, sneaking(player), new BlockHitResult(h.absoluteVec(CHEST.getCenter()), Direction.NORTH, h.absolutePos(CHEST), false));
        h.useBlock(CHEST, player, new BlockHitResult(h.absoluteVec(CHEST.getCenter()), Direction.NORTH, h.absolutePos(CHEST), false));
        h.assertTrue(burns.items.insertItem(0, new ItemStack(Items.COBBLESTONE), true).isEmpty(), "the crate should burn by now");
        menu.setCarried(new ItemStack(Items.COBBLESTONE, 9));
        menu.click(0, DeskPayloads.Action.PUT_ALL);
        h.assertTrue(menu.getCarried().getCount() == 9, "should stay in the hand");
        close(h, player);
    }

    private static ServerPlayer sneaking(ServerPlayer player) {
        player.setShiftKeyDown(true);
        return player;
    }

    @GameTest(template = EMPTY)
    public static void deskGridFillsItself(GameTestHelper h) {
        ServerPlayer player = player(h);
        DeskMenu menu = open(h, player);
        chest(h).setItem(0, new ItemStack(Items.OAK_PLANKS, 64));
        chest(h).setItem(1, new ItemStack(Items.OAK_PLANKS, 6));
        menu.fill(ResourceLocation.withDefaultNamespace("chest"));
        h.assertTrue(menu.getSlot(DeskMenu.RESULT).getItem().is(Items.CHEST) && menu.getSlot(4).getItem().isEmpty() && chest(h).countItem(Items.OAK_PLANKS) == 62, "should lay out a chest");
        menu.clicked(DeskMenu.RESULT, 0, ClickType.PICKUP, player);
        h.assertTrue(menu.getCarried().getCount() == 1 && menu.getSlot(0).getItem().getCount() == 1 && chest(h).countItem(Items.OAK_PLANKS) == 54, "should fill itself again");
        menu.setCarried(ItemStack.EMPTY);
        menu.clicked(DeskMenu.RESULT, 0, ClickType.QUICK_MOVE, player);
        // 54 and 8 in the grid: seven chests, and 6 planks are left
        int left = 0;
        for (int i = 0; i < DeskMenu.GRID; i++) {
            left += menu.getSlot(i).getItem().getCount();
        }
        h.assertTrue(player.getInventory().countItem(Items.CHEST) == 7 && left + chest(h).countItem(Items.OAK_PLANKS) == 6, "should make 7, not " + player.getInventory().countItem(Items.CHEST) + ", and leave 6, not " + left);
        h.assertTrue(menu.getSlot(DeskMenu.RESULT).getItem().isEmpty(), "nothing more to make");
        player.doCloseContainer();
        h.assertTrue(chest(h).countItem(Items.OAK_PLANKS) == 6, "the rest goes back when it is closed");
        close(h, player);
    }

    /** Buckets go back empty, a recipe without a shape works, and a stack is enough. */
    @GameTest(template = EMPTY)
    public static void deskMakesOneStackAtATime(GameTestHelper h) {
        ServerPlayer player = player(h);
        DeskMenu menu = open(h, player);
        chest(h).setItem(0, new ItemStack(Items.OAK_LOG, 64));
        menu.fill(ResourceLocation.withDefaultNamespace("oak_planks"));
        menu.clicked(DeskMenu.RESULT, 0, ClickType.QUICK_MOVE, player);
        h.assertTrue(player.getInventory().countItem(Items.OAK_PLANKS) == 64, "should make a stack, not " + player.getInventory().countItem(Items.OAK_PLANKS));
        for (int i = 1; i < 7; i++) {
            chest(h).setItem(i, new ItemStack(Items.MILK_BUCKET));
        }
        chest(h).setItem(7, new ItemStack(Items.SUGAR, 4));
        chest(h).setItem(8, new ItemStack(Items.EGG, 2));
        chest(h).setItem(9, new ItemStack(Items.WHEAT, 6));
        menu.fill(ResourceLocation.withDefaultNamespace("cake"));
        menu.clicked(DeskMenu.RESULT, 0, ClickType.PICKUP, player);
        h.assertTrue(menu.getCarried().is(Items.CAKE) && menu.getSlot(DeskMenu.RESULT).getItem().is(Items.CAKE) && chest(h).countItem(Items.BUCKET) == 3, "should be ready for the second cake");
        close(h, player);
    }

    /** Two players at one desk, who both want the last of something: nothing is there twice, and nothing gets lost. */
    @GameTest(template = EMPTY)
    public static void twoShareADesk(GameTestHelper h) {
        ServerPlayer one = player(h), two = player(h);
        DeskMenu first = open(h, one);
        ItemStack log = new ItemStack(Items.OAK_LOG), iron = new ItemStack(Items.IRON_INGOT);
        chest(h).setItem(0, iron.copyWithCount(10));
        chest(h).setItem(1, log.copyWithCount(1));
        two.setPos(one.position());
        DeskMenu second = new DeskMenu(ModMenus.STORE_DESK.get(), 1, two.getInventory(), Stock.Source.at(h.getLevel(), h.absolutePos(DESK)));
        two.containerMenu = second;
        h.assertTrue(count(first, iron) == 10 && count(second, iron) == 10, "both see the same");
        first.click(id(first, iron), DeskPayloads.Action.TAKE_STACK);
        second.click(id(second, iron), DeskPayloads.Action.TAKE_STACK);
        h.assertTrue(first.getCarried().getCount() == 10 && second.getCarried().isEmpty(), "only one gets them");
        first.click(0, DeskPayloads.Action.PUT_ONE);
        second.click(id(second, iron), DeskPayloads.Action.TAKE_STACK);
        h.assertTrue(first.getCarried().getCount() == 9 && second.getCarried().getCount() == 1, "and the other what comes back");
        first.setCarried(ItemStack.EMPTY);
        second.setCarried(ItemStack.EMPTY);
        first.getSlot(0).set(log.copyWithCount(1));
        second.getSlot(0).set(log.copyWithCount(1));
        first.clicked(DeskMenu.RESULT, 0, ClickType.PICKUP, one);
        second.clicked(DeskMenu.RESULT, 0, ClickType.PICKUP, two);
        h.assertTrue(first.getCarried().getCount() == 4 && second.getCarried().getCount() == 4, "both craft planks");
        h.assertTrue(first.getSlot(0).hasItem() && !second.getSlot(0).hasItem() && chest(h).countItem(Items.OAK_LOG) == 0, "the last log goes to one of them");
        two.doCloseContainer();
        h.getLevel().getServer().getPlayerList().remove(two);
        close(h, one);
    }
}
