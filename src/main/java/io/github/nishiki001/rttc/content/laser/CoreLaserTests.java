package io.github.nishiki001.rttc.content.laser;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.bank.BankTerminalBlockEntity;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** High above the other tests, with bedrock of its own. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class CoreLaserTests {
    private static final BlockPos AT = new BlockPos(3, 40, 1), SHAFT = AT.south(2), TERMINAL = AT.east(), HATCH = AT.west(), CHEST = HATCH.north();
    private static final int DEEP = 6;

    private CoreLaserTests() {}

    private static CoreLaserBlockEntity build(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.CORE_LASER.get());
        h.setBlock(TERMINAL, ModBlocks.BANK_TERMINAL.get());
        h.setBlock(HATCH, ModBlocks.ITEM_HATCH.get());
        h.setBlock(SHAFT.below(DEEP), Blocks.BEDROCK);
        h.setBlock(SHAFT.below(3), Blocks.IRON_ORE);
        h.setBlock(SHAFT.below(4), Blocks.WATER);
        return h.getBlockEntity(AT);
    }

    private static void remove(GameTestHelper h) {
        BlockPos.betweenClosed(AT.offset(-2, -DEEP, -1), AT.offset(2, 5, 4)).forEach(pos -> h.setBlock(pos, Blocks.AIR));
    }

    private static int found(CoreLaserBlockEntity laser) {
        int count = 0;
        for (int slot = CoreLaserBlockEntity.SAMPLE + 1; slot < CoreLaserBlockEntity.SLOTS; slot++) {
            count += laser.items.getStackInSlot(slot).getCount();
        }
        return count;
    }

    /** Through its terminal, down to the bedrock, and then into a chest at its hatch. */
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void coreLaserBoresAndFinds(GameTestHelper h) {
        CoreLaserBlockEntity laser = build(h);
        h.setBlock(CHEST, Blocks.CHEST);
        BankTerminalBlockEntity terminal = h.getBlockEntity(TERMINAL);
        h.onEachTick(() -> {
            if (terminal.superPort().store() != null) {
                terminal.superPort().give(terminal.superPort().wanted(), 0);
            }
        });
        h.runAfterDelay(260, () -> {
            h.assertTrue(terminal.superPort().role() == ElectricPort.Role.MACHINE, "terminals take power");
            h.assertBlockPresent(Blocks.AIR, SHAFT.below(3));
            h.assertBlockPresent(Blocks.BEDROCK, SHAFT.below(DEEP));
            h.assertTrue(laser.bottom() == h.absolutePos(SHAFT).getY() - DEEP + 1 && h.getBlockState(AT).getValue(CoreLaserBlock.LIT), "it reaches the bedrock: " + laser.describe().getString());
            IItemHandler chest = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(CHEST), null);
            int count = 0;
            for (int slot = 0; slot < chest.getSlots(); slot++) {
                count += chest.getStackInSlot(slot).getCount();
            }
            h.assertTrue(count > 10, "ore in the chest, not " + count);
            remove(h);
            h.succeed();
        });
    }

    /** It never burns a chest, says what is in the way, and goes on when that is gone. */
    @GameTest(template = "empty", timeoutTicks = 300)
    public static void coreLaserStopsAtAChest(GameTestHelper h) {
        CoreLaserBlockEntity laser = build(h);
        h.setBlock(SHAFT.below(2), Blocks.CHEST);
        laser.energy.set(laser.energy.capacity());
        h.runAfterDelay(60, () -> {
            h.assertBlockPresent(Blocks.CHEST, SHAFT.below(2));
            h.assertBlockPresent(Blocks.IRON_ORE, SHAFT.below(3));
            h.assertTrue(found(laser) == 0 && laser.describe().getString().contains("Chest"), "should name it: " + laser.describe().getString());
            h.setBlock(SHAFT.below(2), Blocks.AIR);
        });
        h.runAfterDelay(200, () -> {
            h.assertBlockPresent(Blocks.AIR, SHAFT.below(3));
            h.assertTrue(found(laser) > 1, "goes on by itself");
            remove(h);
            h.succeed();
        });
    }

    /** Someone builds into the shaft, and then it is full. */
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void coreLaserClearsItsShaftAndFills(GameTestHelper h) {
        CoreLaserBlockEntity laser = build(h);
        h.onEachTick(() -> laser.energy.set(laser.energy.capacity()));
        h.runAfterDelay(100, () -> h.setBlock(SHAFT.below(1), Blocks.STONE));
        h.runAfterDelay(180, () -> {
            h.assertBlockPresent(Blocks.AIR, SHAFT.below(1));
            for (int slot = CoreLaserBlockEntity.SAMPLE + 1; slot < CoreLaserBlockEntity.SLOTS; slot++) {
                laser.items.setStackInSlot(slot, new ItemStack(Items.DIRT, 64));
            }
        });
        h.runAfterDelay(360, () -> {
            h.assertTrue(found(laser) == 64 * (CoreLaserBlockEntity.SLOTS - 1) && laser.terminalStore() != null && laser.energy.wanted() == 0, "full, and takes no more power");
            h.assertTrue(!h.getBlockState(AT).getValue(CoreLaserBlock.LIT), "so it goes dark");
            remove(h);
            h.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void coreLaserFollowsItsSample(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        int plain = 0, wanted = 0;
        for (int i = 0; i < 2000; i++) {
            plain += CoreLaserBlockEntity.roll(level, ItemStack.EMPTY).stream().anyMatch(ore -> ore.is(Items.DIAMOND)) ? 1 : 0;
            wanted += CoreLaserBlockEntity.roll(level, new ItemStack(Items.DIAMOND)).stream().anyMatch(ore -> ore.is(Items.DIAMOND)) ? 1 : 0;
        }
        h.assertTrue(plain > 10 && plain < 90 && wanted > 3 * plain, "far more diamonds with a diamond in it, not " + plain + " and " + wanted);
        for (var dimension : List.of(Level.NETHER, Level.END, Planet.MOON.level, Planet.MARS.level)) {
            h.assertTrue(level.getServer().reloadableRegistries().getLootTable(CoreLaserBlockEntity.table(dimension)) != LootTable.EMPTY, "something below " + dimension.location());
        }
        h.succeed();
    }
}
