package io.github.nishiki001.rttc.content.workbench;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.MotorBlockEntity;
import io.github.nishiki001.rttc.kinetic.DirectionalMachineBlock;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class WorkbenchTests {
    private static final String EMPTY = "empty";
    private static final BlockPos AT = new BlockPos(3, 2, 3), CHEST = AT.north(), MOTOR = AT.south();

    private WorkbenchTests() {}

    private static WorkbenchBlockEntity workbench(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.WORKBENCH.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.NORTH));
        return h.getBlockEntity(AT);
    }

    /** With a motor behind it, that never runs out. */
    private static void turn(GameTestHelper h) {
        h.setBlock(MOTOR, ModBlocks.MOTOR.get().defaultBlockState().setValue(DirectionalMachineBlock.FACING, Direction.NORTH));
        MotorBlockEntity motor = h.getBlockEntity(MOTOR);
        h.onEachTick(() -> motor.energy.set(motor.energy.capacity()));
    }

    /** The iron pickaxe: two materials, and the pattern stays when it runs out. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void workbenchCraftsAndRemembers(GameTestHelper h) {
        h.setBlock(CHEST, Blocks.CHEST);
        WorkbenchBlockEntity workbench = workbench(h);
        for (int slot : new int[] {0, 1, 2}) {
            workbench.grid.setItem(slot, new ItemStack(Items.IRON_INGOT));
        }
        for (int slot : new int[] {4, 7}) {
            workbench.grid.setItem(slot, new ItemStack(Items.STICK));
        }
        turn(h);
        ChestBlockEntity chest = h.getBlockEntity(CHEST);
        h.runAfterDelay(60, () -> {
            h.assertTrue(chest.countItem(Items.IRON_PICKAXE) == 1 && workbench.grid.isEmpty(), "should have made one");
            h.assertTrue(workbench.demand() == 0, "and then need no power");
            IItemHandler inlet = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(AT), Direction.UP);
            h.assertTrue(ItemHandlerHelper.insertItem(inlet, new ItemStack(Items.DIRT), false).getCount() == 1, "dirt doesn't belong there");
            h.assertTrue(ItemHandlerHelper.insertItem(inlet, new ItemStack(Items.IRON_INGOT, 7), true).isEmpty() && workbench.grid.isEmpty(), "only asked");
            h.assertTrue(ItemHandlerHelper.insertItem(inlet, new ItemStack(Items.IRON_INGOT, 7), false).isEmpty(), "iron does");
            h.assertTrue(workbench.grid.getItem(0).getCount() == 3 && workbench.grid.getItem(1).getCount() == 2 && workbench.grid.getItem(2).getCount() == 2, "should spread it evenly");
            h.assertTrue(inlet.extractItem(0, 1, false).isEmpty(), "nothing should come out again");
            ItemHandlerHelper.insertItem(inlet, new ItemStack(Items.STICK, 4), false);
            h.runAfterDelay(80, () -> {
                h.assertTrue(chest.countItem(Items.IRON_PICKAXE) == 3, "should have made two more, there are " + chest.countItem(Items.IRON_PICKAXE));
                h.assertTrue(workbench.grid.getItem(0).getCount() == 1, "one ingot is left over");
                h.succeed();
            });
        });
    }

    /** The hammer stays in its slot until it breaks, but empty buckets come out. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void workbenchKeepsTools(GameTestHelper h) {
        h.setBlock(CHEST, Blocks.CHEST);
        WorkbenchBlockEntity workbench = workbench(h);
        ItemStack hammer = new ItemStack(ModItems.HAMMER.get()), fresh = hammer.copy();
        hammer.setDamageValue(hammer.getMaxDamage() - 2);
        workbench.grid.setItem(3, hammer);
        workbench.grid.setItem(4, new ItemStack(Items.IRON_INGOT, 3));
        workbench.grid.setItem(5, new ItemStack(Items.IRON_INGOT, 3));
        turn(h);
        ChestBlockEntity chest = h.getBlockEntity(CHEST);
        h.runAfterDelay(120, () -> {
            h.assertTrue(chest.countItem(ModItems.IRON_PLATE.get()) == 2, "should make plates until the hammer breaks, made " + chest.countItem(ModItems.IRON_PLATE.get()));
            h.assertTrue(workbench.grid.getItem(3).isEmpty() && workbench.grid.getItem(4).getCount() == 1, "the hammer should be used up");
            h.assertTrue(workbench.grid.insertItem(0, fresh, false).isEmpty() && workbench.grid.getItem(3).is(ModItems.HAMMER.get()), "a new one should take its place");
            for (int i = 0; i < PatternGrid.SIZE; i++) {
                workbench.grid.setItem(i, ItemStack.EMPTY);
                workbench.grid.forget(i);
            }
            for (int i = 0; i < 3; i++) {
                workbench.grid.setItem(i, new ItemStack(Items.MILK_BUCKET));
                workbench.grid.setItem(6 + i, new ItemStack(Items.WHEAT));
            }
            workbench.grid.setItem(3, new ItemStack(Items.SUGAR));
            workbench.grid.setItem(4, new ItemStack(Items.EGG));
            workbench.grid.setItem(5, new ItemStack(Items.SUGAR));
            h.runAfterDelay(40, () -> {
                h.assertTrue(chest.countItem(Items.CAKE) == 1 && chest.countItem(Items.BUCKET) == 3, "should make a cake and give the buckets back");
                h.succeed();
            });
        });
    }

    /** With no room in front it waits, and nothing is lost when it is loaded again or broken. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void blockedWorkbenchLosesNothing(GameTestHelper h) {
        h.setBlock(CHEST, Blocks.STONE);
        WorkbenchBlockEntity workbench = workbench(h);
        workbench.grid.setItem(0, new ItemStack(Items.IRON_BLOCK, 3));
        turn(h);
        h.runAfterDelay(100, () -> {
            h.assertTrue(workbench.problem() != null && workbench.demand() == 0 && workbench.grid.getItem(0).getCount() == 2, "should wait after the first");
            workbench.grid.setItem(0, new ItemStack(Items.GOLD_BLOCK, 2));
            h.runAfterDelay(2, () -> h.assertTrue(workbench.preview.getItem(0).is(Items.GOLD_INGOT), "should show the new recipe even while it waits"));
        });
        h.runAfterDelay(105, () -> {
            var registries = h.getLevel().registryAccess();
            WorkbenchBlockEntity loaded = new WorkbenchBlockEntity(workbench.getBlockPos(), workbench.getBlockState());
            loaded.loadWithComponents(workbench.saveWithoutMetadata(registries), registries);
            h.assertTrue(loaded.problem() != null && loaded.grid.getItem(0).getCount() == 2 && loaded.grid.remembers(new ItemStack(Items.GOLD_BLOCK)), "should be the same after loading");
            h.setBlock(AT, Blocks.AIR);
            h.assertItemEntityCountIs(Items.IRON_INGOT, AT, 2, 9);
            h.assertItemEntityCountIs(Items.GOLD_BLOCK, AT, 2, 2);
            h.succeed();
        });
    }

    @GameTest(template = EMPTY)
    public static void workbenchScreen(GameTestHelper h) {
        WorkbenchBlockEntity workbench = workbench(h);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        workbench.grid.setItem(4, new ItemStack(Items.OAK_LOG, 2));
        WorkbenchMenu menu = (WorkbenchMenu) workbench.createMenu(1, player.getInventory(), player);
        player.getInventory().setItem(9, new ItemStack(Items.OAK_LOG, 5));
        player.getInventory().setItem(10, new ItemStack(Items.DIRT));
        menu.quickMoveStack(player, WorkbenchMenu.OWN_SLOTS);
        menu.quickMoveStack(player, WorkbenchMenu.OWN_SLOTS + 1);
        h.assertTrue(workbench.grid.getItem(4).getCount() == 7 && player.getInventory().getItem(9).isEmpty(), "logs should go to the logs");
        h.assertTrue(player.getInventory().countItem(Items.DIRT) == 1 && workbench.grid.countItem(Items.DIRT) == 0, "dirt should stay with the player");
        menu.clicked(PatternGrid.SIZE + 1 + 4, 0, ClickType.PICKUP, player);
        h.assertTrue(menu.getCarried().isEmpty(), "nobody should take the memory");
        h.runAfterDelay(3, () -> {
            h.assertTrue(menu.getSlot(PatternGrid.SIZE).getItem().is(Items.OAK_PLANKS), "should show the planks");
            menu.clicked(PatternGrid.SIZE, 0, ClickType.PICKUP, player);
            h.assertTrue(menu.getCarried().isEmpty(), "but not give them away");
            menu.clickMenuButton(player, WorkbenchMenu.CLEAR);
            h.assertTrue(workbench.grid.isEmpty() && player.getInventory().countItem(Items.OAK_LOG) == 7, "should give everything back");
            h.assertFalse(workbench.grid.remembers(new ItemStack(Items.OAK_LOG)), "and forget it");
            h.succeed();
        });
    }
}
