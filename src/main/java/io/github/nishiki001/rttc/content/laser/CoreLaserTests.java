package io.github.nishiki001.rttc.content.laser;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyHatchBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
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
        h.setBlock(TERMINAL, ModBlocks.ENERGY_HATCH.get());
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
        for (int slot = CoreLaserBlockEntity.LENS + 1; slot < CoreLaserBlockEntity.SLOTS; slot++) {
            count += laser.items.getStackInSlot(slot).getCount();
        }
        return count;
    }

    /** Through its terminal, down to the bedrock, and then into a chest at its hatch. */
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void coreLaserBoresAndFinds(GameTestHelper h) {
        CoreLaserBlockEntity laser = build(h);
        h.setBlock(CHEST, Blocks.CHEST);
        ElectricTests.carry(h, HATCH, CHEST);
        EnergyHatchBlockEntity terminal = h.getBlockEntity(TERMINAL);
        h.onEachTick(() -> {
            if (terminal.superPort().store() != null) {
                terminal.superPort().give(terminal.superPort().wanted(), 0);
            }
        });
        h.runAfterDelay(260, () -> {
            h.assertTrue(terminal.superPort().role() == ElectricPort.Role.MACHINE, "its hatches take power");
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
            for (int slot = CoreLaserBlockEntity.LENS + 1; slot < CoreLaserBlockEntity.SLOTS; slot++) {
                laser.items.setStackInSlot(slot, new ItemStack(Items.DIRT, 64));
            }
        });
        h.runAfterDelay(360, () -> {
            h.assertTrue(found(laser) == 64 * (CoreLaserBlockEntity.SLOTS - 1) && laser.hatchStore() != null && laser.energy.wanted() == 0, "full, and takes no more power");
            h.assertTrue(!h.getBlockState(AT).getValue(CoreLaserBlock.LIT), "so it goes dark");
            remove(h);
            h.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void coreLaserFollowsItsLens(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        int plain = 0, wanted = 0;
        for (int i = 0; i < 2000; i++) {
            plain += CoreLaserBlockEntity.roll(level, ItemStack.EMPTY).stream().anyMatch(ore -> ore.is(Items.DIAMOND)) ? 1 : 0;
            wanted += CoreLaserBlockEntity.roll(level, ModItems.FOCUS_LENS.get().of(DyeColor.LIGHT_BLUE)).stream().anyMatch(ore -> ore.is(Items.DIAMOND)) ? 1 : 0;
        }
        h.assertTrue(plain > 10 && plain < 90 && wanted > 3 * plain, "far more diamonds with a light blue lens, not " + plain + " and " + wanted);
        for (var dimension : List.of(Level.NETHER, Level.END, Planet.MOON.level, Planet.MARS.level)) {
            h.assertTrue(level.getServer().reloadableRegistries().getLootTable(CoreLaserBlockEntity.table(dimension)) != LootTable.EMPTY, "something below " + dimension.location());
        }
        CoreLaserBlockEntity laser = build(h);
        h.assertTrue(!laser.items.isItemValid(CoreLaserBlockEntity.LENS, new ItemStack(Items.DIAMOND)) && laser.colour() == DyeColor.RED, "only a lens goes in, and without one it is red");
        laser.items.setStackInSlot(CoreLaserBlockEntity.LENS, ModItems.FOCUS_LENS.get().of(DyeColor.LIME));
        h.assertTrue(laser.colour() == DyeColor.LIME && !laser.getUpdateTag(level.registryAccess()).getCompound("lens").isEmpty(), "the client knows its colour");
        for (var dimension : List.of(Level.OVERWORLD, Level.NETHER, Level.END, Planet.MOON.level, Planet.MARS.level)) {
            LootTable table = level.getServer().reloadableRegistries().getLootTable(CoreLaserBlockEntity.table(dimension));
            LootParams params = new LootParams.Builder(level).create(LootContextParamSets.EMPTY);
            for (int i = 0; i < 500; i++) {
                for (ItemStack ore : table.getRandomItems(params)) {
                    h.assertTrue(Arrays.stream(DyeColor.values()).filter(colour -> ore.is(FocusLensItem.finds(colour))).count() == 1, "one lens for " + ore + ", below " + dimension.location());
                }
            }
        }
        remove(h);
        h.succeed();
    }

    /** On natural land: through lava, caves and whatever else is there to the bedrock of the Nether, and through the End into the void. */
    @GameTest(template = "empty", batch = "laser_worlds", timeoutTicks = 60000)
    public static void coreLaserBoresInOtherWorlds(GameTestHelper h) {
        ServerLevel nether = h.getLevel().getServer().getLevel(Level.NETHER), end = h.getLevel().getServer().getLevel(Level.END);
        BlockPos hot = new BlockPos(8008, 70, 8008), island = new BlockPos(50, 0, 50);
        Map<ServerLevel, CoreLaserBlockEntity> lasers = new LinkedHashMap<>();
        around(hot).forEach(c -> nether.setChunkForced(c.x, c.z, true));
        around(island).forEach(c -> end.setChunkForced(c.x, c.z, true));
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(isLoaded(nether, hot) && isLoaded(end, island), "loads"))
                .thenExecute(() -> {
                    lasers.put(nether, build(nether, hot));
                    lasers.put(end, build(end, end.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, island)));
                })
                .thenWaitUntil(() -> lasers.forEach((level, laser) -> {
                    laser.energy.set(laser.energy.capacity());
                    h.assertTrue(laser.describe().getString().contains("blocked"), "finds until it is full: " + laser.describe().getString() + " at " + laser.bottom());
                }))
                .thenExecute(() -> {
                    h.assertTrue(lasers.get(nether).bottom() < 6 && holds(lasers.get(nether), Items.QUARTZ), "quartz above the bedrock, at " + lasers.get(nether).bottom());
                    h.assertTrue(lasers.get(end).bottom() == end.getMinBuildHeight() && holds(lasers.get(end), Items.ENDER_PEARL), "pearls above the void, at " + lasers.get(end).bottom());
                    lasers.forEach((level, laser) -> {
                        BlockPos at = laser.getBlockPos();
                        BlockPos.betweenClosed(at.offset(-2, 0, 0), at.offset(2, 5, 4)).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS));
                        around(at).forEach(c -> level.setChunkForced(c.x, c.z, false));
                    });
                })
                .thenSucceed();
    }

    private static CoreLaserBlockEntity build(ServerLevel level, BlockPos at) {
        BlockPos.betweenClosed(at.offset(-2, 0, 0), at.offset(2, 5, 4)).forEach(pos -> level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState()));
        CoreLaserBlock.PATTERN.forEach(at, Direction.NORTH, (pos, part) -> {
            if (part.block() != null) {
                level.setBlockAndUpdate(pos, part.block().get().defaultBlockState());
            }
        });
        level.setBlockAndUpdate(at, ModBlocks.CORE_LASER.get().defaultBlockState().setValue(CoreLaserBlock.FACING, Direction.NORTH));
        level.setBlockAndUpdate(at.east(), ModBlocks.ENERGY_HATCH.get().defaultBlockState());
        return (CoreLaserBlockEntity) level.getBlockEntity(at);
    }

    private static boolean holds(CoreLaserBlockEntity laser, Item item) {
        return IntStream.range(CoreLaserBlockEntity.LENS + 1, CoreLaserBlockEntity.SLOTS).anyMatch(slot -> laser.items.getStackInSlot(slot).is(item));
    }

    private static boolean isLoaded(ServerLevel level, BlockPos at) {
        return around(at).allMatch(c -> level.getChunkSource().getChunkNow(c.x, c.z) != null);
    }

    private static Stream<ChunkPos> around(BlockPos at) {
        return ChunkPos.rangeClosed(new ChunkPos(at), 1);
    }
}
