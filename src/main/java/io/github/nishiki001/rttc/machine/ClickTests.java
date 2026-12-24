package io.github.nishiki001.rttc.machine;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Somebody clicks around like mad in every screen, also in those added later. Whatever they do, no item appears and none gets lost. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ClickTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);
    private static final int CLICKS = 1500;
    /** Fuel, something to melt, food, one of a kind, few of a kind; none of them makes anything in a crafting grid but blocks of nine. */
    private static final List<Item> THINGS = List.of(Items.COAL, Items.RAW_IRON, Items.BREAD, Items.SADDLE, Items.ENDER_PEARL, Items.COBBLESTONE);

    private ClickTests() {}

    /** Not one that only shows a picture or what a grid would make. To be asked while all are full. */
    private static boolean isReal(AbstractContainerMenu menu, Slot slot, ServerPlayer player) {
        return slot.container == player.getInventory() || !(slot instanceof ResultSlot) && !(menu instanceof PanelMenu panel && panel.isPicture(slot)) && slot.mayPickup(player);
    }

    private static Map<Item, Integer> count(List<Slot> real, ServerPlayer player, List<ItemEntity> thrown) {
        List<ItemStack> stacks = new ArrayList<>();
        real.forEach(slot -> stacks.add(slot.getItem()));
        stacks.add(player.containerMenu.getCarried());
        stacks.add(player.getOffhandItem()); // the key for it works in every screen
        thrown.forEach(item -> stacks.add(item.getItem()));
        Map<Item, Integer> counts = new HashMap<>();
        stacks.stream().filter(stack -> !stack.isEmpty()).forEach(stack -> counts.merge(stack.getItem(), stack.getCount(), Integer::sum));
        return counts;
    }

    private static void click(AbstractContainerMenu menu, ServerPlayer player, RandomSource random) {
        int slot = random.nextInt(menu.slots.size());
        switch (random.nextInt(8)) {
            case 0, 1 -> menu.clicked(slot, random.nextInt(2), ClickType.PICKUP, player);
            case 2, 3 -> menu.clicked(slot, random.nextInt(2), ClickType.QUICK_MOVE, player);
            case 4 -> menu.clicked(slot, random.nextInt(10) == 9 ? 40 : random.nextInt(9), ClickType.SWAP, player);
            case 5 -> menu.clicked(slot, random.nextInt(2), ClickType.PICKUP_ALL, player);
            case 6 -> menu.clicked(random.nextInt(4) == 0 ? AbstractContainerMenu.SLOT_CLICKED_OUTSIDE : slot, random.nextInt(2), ClickType.THROW, player);
            default -> { // drags over some slots
                int how = random.nextInt(2);
                menu.clicked(AbstractContainerMenu.SLOT_CLICKED_OUTSIDE, AbstractContainerMenu.getQuickcraftMask(0, how), ClickType.QUICK_CRAFT, player);
                for (int i = random.nextInt(6); i >= 0; i--) {
                    menu.clicked(random.nextInt(menu.slots.size()), AbstractContainerMenu.getQuickcraftMask(1, how), ClickType.QUICK_CRAFT, player);
                }
                menu.clicked(AbstractContainerMenu.SLOT_CLICKED_OUTSIDE, AbstractContainerMenu.getQuickcraftMask(2, how), ClickType.QUICK_CRAFT, player);
            }
        }
    }

    @GameTest(template = "empty", batch = "clicks", timeoutTicks = 400)
    public static void noItemAppearsOrGetsLost(GameTestHelper h) {
        List<String> wrong = new ArrayList<>();
        int found = 0;
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        player.setPos(Vec3.atBottomCenterOf(h.absolutePos(AT.north())));
        for (var entry : ModRegistries.BLOCKS.getEntries()) {
            Block block = entry.get();
            if (!(block instanceof EntityBlock)) {
                continue;
            }
            h.setBlock(AT, block);
            BlockPos pos = h.absolutePos(AT);
            BlockEntity machine = h.getLevel().getBlockEntity(pos);
            player.getInventory().clearContent();
            RandomSource random = RandomSource.create(entry.getId().hashCode());
            for (int i = 0; i < 24; i++) {
                Item thing = THINGS.get(i % THINGS.size());
                player.getInventory().setItem(i, new ItemStack(thing, 1 + random.nextInt(thing.getDefaultMaxStackSize())));
            }
            MenuProvider provider = h.getBlockState(AT).getMenuProvider(h.getLevel(), pos);
            AbstractContainerMenu menu = machine instanceof Panelled ? new PanelMenu(1, player.getInventory(), machine)
                    : provider != null ? provider.createMenu(1, player.getInventory(), player) : machine instanceof MenuProvider own ? own.createMenu(1, player.getInventory(), player) : null;
            if (menu != null && !menu.slots.isEmpty()) {
                found++;
                player.containerMenu = menu;
                try {
                    menu.slots.stream().filter(slot -> slot.container != player.getInventory() && !slot.hasItem()).forEach(slot -> slot.set(new ItemStack(Items.BREAD, slot.getMaxStackSize() > 1 ? 5 : 1)));
                    List<Slot> real = menu.slots.stream().filter(slot -> isReal(menu, slot, player)).toList();
                    Map<Item, Integer> before = count(real, player, List.of());
                    for (int i = 0; i < CLICKS; i++) {
                        click(menu, player, random);
                    }
                    Map<Item, Integer> after = count(real, player, sweep(h));
                    if (!before.equals(after)) {
                        wrong.add(block + " " + menu.getClass().getSimpleName() + ": " + before + " became " + after);
                    }
                } catch (RuntimeException problem) {
                    wrong.add(block + ": " + problem + " at " + problem.getStackTrace()[0]);
                }
                player.containerMenu = player.inventoryMenu;
            }
            player.getInventory().clearContent();
            h.setBlock(AT, Blocks.AIR);
            sweep(h);
        }
        h.getLevel().getServer().getPlayerList().remove(player);
        h.assertTrue(wrong.isEmpty(), found + " screens\n" + String.join("\n", wrong));
        h.assertTrue(found > 80, "found only " + found);
        h.succeed();
    }

    private static List<ItemEntity> sweep(GameTestHelper h) {
        List<ItemEntity> items = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(AT)).inflate(6));
        items.forEach(Entity::discard);
        return items;
    }
}
