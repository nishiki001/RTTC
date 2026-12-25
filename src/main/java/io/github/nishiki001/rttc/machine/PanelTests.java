package io.github.nishiki001.rttc.machine;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.leather.AgitatedVatBlock;
import io.github.nishiki001.rttc.content.leather.AgitatedVatBlockEntity;
import io.github.nishiki001.rttc.content.steam.BoilerBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.connection.ConnectionType;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class PanelTests {
    private static final String EMPTY = "empty";
    private static final BlockPos AT = new BlockPos(3, 2, 3);
    /** What the smallest window that Minecraft allows can show. */
    private static final int HIGHEST = 240, WIDEST = 320;

    private PanelTests() {}

    private static PanelMenu open(Player player, BlockEntity machine) {
        player.setPos(Vec3.atCenterOf(machine.getBlockPos().north()));
        return new PanelMenu(1, player.getInventory(), machine);
    }

    /** Every machine that has a panel, also ones added later: it fits on the screen, and what it says survives the way to the client. */
    @GameTest(template = EMPTY)
    public static void everyPanelFits(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        int found = 0;
        for (Block block : BuiltInRegistries.BLOCK) {
            BlockEntity machine = block instanceof EntityBlock with && BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(RTTC.MODID)
                    ? with.newBlockEntity(h.absolutePos(AT), block.defaultBlockState()) : null;
            if (!(machine instanceof Panelled)) {
                continue;
            }
            found++;
            h.setBlock(AT, block);
            PanelMenu menu = open(player, h.getBlockEntity(AT));
            h.assertTrue(menu.gauges + menu.graphs + menu.ownSlots > 0 && menu.gaugesX >= 4 && (menu.graphs == 0 || menu.graphX(menu.graphs - 1) + PanelMenu.GRAPH_W + 4 <= menu.imageWidth) && menu.imageWidth <= WIDEST && menu.imageHeight <= HIGHEST, block + " doesn't fit: " + menu.gaugesX + ", " + menu.imageHeight);
            menu.slots.forEach(slot -> h.assertTrue(slot.x >= 4 && slot.x + 20 <= menu.imageWidth, block + " has a slot outside"));
            PanelPayload now = menu.read();
            RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), h.getLevel().registryAccess(), ConnectionType.NEOFORGE);
            PanelPayload.CODEC.encode(buffer, now);
            h.assertTrue(PanelPayload.CODEC.decode(buffer).equals(now), block + " says something else on the client");
            h.setBlock(AT, Blocks.AIR);
        }
        h.killAllEntities();
        h.assertTrue(found > 40, "found only " + found);
        h.succeed();
    }

    /** Shift-click puts coal in and takes it out again, although pipes can't; and nothing else goes in. */
    @GameTest(template = EMPTY)
    public static void panelMovesItems(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.BOILER.get());
        BoilerBlockEntity boiler = h.getBlockEntity(AT);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.getInventory().setItem(9, new ItemStack(Items.COAL, 20));
        player.getInventory().setItem(10, new ItemStack(Items.DIRT));
        PanelMenu menu = open(player, boiler);
        menu.clicked(1, 0, ClickType.QUICK_MOVE, player);
        menu.clicked(2, 0, ClickType.QUICK_MOVE, player);
        h.assertTrue(boiler.fuel.count() == 20 && player.getInventory().countItem(Items.DIRT) == 1, "should take the coal, not the dirt");
        menu.clicked(0, 1, ClickType.PICKUP, player);
        h.assertTrue(boiler.fuel.count() == 10 && menu.getCarried().getCount() == 10, "a right-click takes half of it");
        menu.clicked(0, 0, ClickType.PICKUP, player);
        menu.clicked(0, 0, ClickType.QUICK_MOVE, player);
        h.assertTrue(boiler.fuel.count() == 0 && player.getInventory().countItem(Items.COAL) == 20, "and all of it comes back");
        h.assertTrue(menu.stillValid(player), "is near");
        player.setPos(player.position().add(20, 0, 0));
        h.assertFalse(menu.stillValid(player), "is too far away");
        h.succeed();
    }

    /** What a sealed vat holds stays in it, and a button that isn't there does nothing. */
    @GameTest(template = EMPTY)
    public static void panelButtonsAndLocks(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.AGITATED_VAT.get());
        AgitatedVatBlockEntity vat = h.getBlockEntity(AT);
        vat.items.setStackInSlot(AgitatedVatBlockEntity.HIDES, new ItemStack(Items.ROTTEN_FLESH, 2));
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        PanelMenu menu = open(player, vat);
        menu.clickMenuButton(player, 0);
        h.assertBlockProperty(AT, AgitatedVatBlock.SEALED, false);
        h.setBlock(AT, h.getBlockState(AT).setValue(AgitatedVatBlock.SEALED, true));
        menu.clicked(AgitatedVatBlockEntity.HIDES, 0, ClickType.QUICK_MOVE, player);
        h.assertTrue(vat.items.getStackInSlot(AgitatedVatBlockEntity.HIDES).getCount() == 2, "is locked while sealed");
        h.assertFalse(menu.clickMenuButton(player, 2) || menu.clickMenuButton(player, -1), "there are only two buttons");
        h.assertTrue(menu.clickMenuButton(player, 0), "opens it");
        h.assertBlockProperty(AT, AgitatedVatBlock.SEALED, false);
        menu.clicked(AgitatedVatBlockEntity.HIDES, 0, ClickType.QUICK_MOVE, player);
        h.assertTrue(player.getInventory().countItem(Items.ROTTEN_FLESH) == 2, "and now they come out");
        player.discard();
        h.getLevel().getServer().getPlayerList().remove(player);
        h.succeed();
    }

    /** A multiblock that isn't whole says so, and has no screen. */
    @GameTest(template = EMPTY)
    public static void panelNeedsTheWholeMachine(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.TRIP_HAMMER.get());
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        Panelled.open(h.getLevel(), h.absolutePos(AT), player);
        h.assertTrue(player.containerMenu == player.inventoryMenu, "no screen yet");
        PanelMenu menu = open(player, h.getBlockEntity(AT));
        h.assertTrue(menu.read().status().getContents() instanceof TranslatableContents text && text.getKey().equals("gui.rttc.panel.incomplete"), "it was broken while somebody looked");
        h.succeed();
    }
}
