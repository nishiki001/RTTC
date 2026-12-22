package io.github.nishiki001.rttc.content.storage;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemHandlerHelper;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class MetalChestTests {
    private static final String EMPTY = "empty";

    private MetalChestTests() {}

    private static MetalChestBlockEntity place(GameTestHelper h, ChestMetal metal) {
        BlockPos pos = new BlockPos(1 + metal.ordinal() * 2, 1, 1);
        h.setBlock(pos, ModBlocks.METAL_CHESTS.get(metal).get());
        return h.getBlockEntity(pos);
    }

    @GameTest(template = EMPTY)
    public static void metalChestsKeepTheirItems(GameTestHelper h) {
        HolderLookup.Provider registries = h.getLevel().registryAccess();
        for (ChestMetal metal : ChestMetal.values()) {
            MetalChestBlockEntity chest = place(h, metal);
            int last = metal.size() - 1;
            chest.setItem(0, new ItemStack(Items.DIRT, 5));
            chest.setItem(last, new ItemStack(Items.DIAMOND, 3));
            BlockEntity loaded = BlockEntity.loadStatic(chest.getBlockPos(), chest.getBlockState(), chest.saveWithFullMetadata(registries), registries);
            h.assertTrue(loaded instanceof MetalChestBlockEntity copy && copy.getItem(0).getCount() == 5 && copy.getItem(last).getCount() == 3,
                    metal + ": lost items when saved");
        }
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void brokenMetalChestDropsEverything(GameTestHelper h) {
        MetalChestBlockEntity chest = place(h, ChestMetal.BRONZE);
        BlockPos pos = new BlockPos(1 + ChestMetal.BRONZE.ordinal() * 2, 1, 1);
        chest.setItem(ChestMetal.BRONZE.size() - 1, new ItemStack(Items.DIAMOND, 3));
        h.getLevel().destroyBlock(chest.getBlockPos(), true);
        h.assertItemEntityCountIs(Items.DIAMOND, pos, 2, 3);
        h.assertItemEntityCountIs(ModBlocks.METAL_CHESTS.get(ChestMetal.BRONZE).asItem(), pos, 2, 1);
        h.succeed();
    }

    /** Shift-clicks both ways, and counting who has it open. */
    @GameTest(template = EMPTY)
    public static void metalChestMenuMovesItems(GameTestHelper h) {
        for (ChestMetal metal : ChestMetal.values()) {
            MetalChestBlockEntity chest = place(h, metal);
            Player player = h.makeMockPlayer(GameType.SURVIVAL);
            player.getInventory().setItem(9, new ItemStack(Items.COBBLESTONE, 64));
            var menu = (MetalChestMenu) chest.createMenu(1, player.getInventory());
            h.assertTrue(menu.slots.size() == metal.size() + 36, metal + ": wrong number of slots");
            menu.quickMoveStack(player, metal.size());
            h.assertTrue(chest.getItem(0).getCount() == 64 && player.getInventory().getItem(9).isEmpty(), metal + ": should go into the chest");
            menu.quickMoveStack(player, 0);
            h.assertTrue(chest.isEmpty() && player.getInventory().countItem(Items.COBBLESTONE) == 64, metal + ": should come back");
            menu.removed(player);
        }
        h.succeed();
    }

    /** What hoppers of other mods and our own machines use. */
    @GameTest(template = EMPTY)
    public static void machinesFillMetalChests(GameTestHelper h) {
        for (ChestMetal metal : ChestMetal.values()) {
            MetalChestBlockEntity chest = place(h, metal);
            var inventory = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, chest.getBlockPos(), null);
            h.assertTrue(inventory != null && inventory.getSlots() == metal.size(), metal + ": not reachable");
            for (int i = 0; i < metal.size(); i++) {
                h.assertTrue(ItemHandlerHelper.insertItemStacked(inventory, new ItemStack(Items.DIRT, 64), false).isEmpty(), metal + ": full too early");
            }
            h.assertFalse(ItemHandlerHelper.insertItemStacked(inventory, new ItemStack(Items.DIRT), false).isEmpty(), metal + ": should be full");
        }
        h.succeed();
    }
}
