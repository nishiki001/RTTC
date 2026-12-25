package io.github.nishiki001.rttc.content.asteroid;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class CatcherTests {
    /** It faces north. Far from everything else, because it needs the sky. */
    private static final BlockPos AT = new BlockPos(0, 2, 14_000);
    private static final int FULL = 64;

    private CatcherTests() {}

    private static void load(GameTestHelper h, boolean on) {
        ChunkPos.rangeClosed(new ChunkPos(h.absolutePos(AT)), 1).forEach(chunk -> h.getLevel().setChunkForced(chunk.x, chunk.z, on));
    }

    /** Not in this world, not below a roof, and not without room. Then it gets a rock for what it says. */
    @GameTest(template = "empty", batch = "asteroid_catcher", timeoutTicks = 800)
    public static void catcherGrindsRocks(GameTestHelper h) {
        load(h, true);
        ElectricTests.build(h, AT, ModBlocks.ASTEROID_CATCHER.get());
        h.setBlock(AT.east(), ModBlocks.BANK_TERMINAL.get());
        h.setBlock(AT.west(), ModBlocks.ITEM_HATCH.get());
        BlockPos roof = AT.south(AsteroidCatcherBlock.TO_MIDDLE).above(AsteroidCatcherBlock.TOP + 5);
        h.setBlock(roof, Blocks.STONE);
        AsteroidCatcherBlockEntity catcher = h.getBlockEntity(AT);
        h.onEachTick(() -> catcher.energy.add(Math.min(catcher.energy.wanted(), AsteroidCatcherBlockEntity.WATTS / 20.0)));
        h.startSequence().thenExecuteAfter(110, () -> {
            h.assertTrue(says(catcher, "elsewhere") && catcher.progress(0) == 0, "there are no rocks here");
            catcher.anywhere = true;
        }).thenWaitUntil(() -> h.assertTrue(says(catcher, "no_sky"), "there is a roof")).thenExecute(() -> { // the chunks may take a while to tick
            h.assertTrue(catcher.progress(0) == 0, "not under a roof");
            h.setBlock(roof, Blocks.AIR);
            for (int slot = 0; slot <= AsteroidCatcherBlockEntity.SLOTS - AsteroidCatcherBlockEntity.ROOM; slot++) {
                catcher.items.setStackInSlot(slot, new ItemStack(Items.STONE, FULL));
            }
        }).thenExecuteAfter(210, () -> {
            h.assertTrue(catcher.progress(0) == 0, "no room");
            IItemHandler hatch = catcher.itemsBehind(h.absolutePos(AT.west()));
            h.assertTrue(hatch.insertItem(0, new ItemStack(Items.STONE), false).getCount() == 1, "nothing goes in");
            for (int slot = 0; slot < AsteroidCatcherBlockEntity.SLOTS; slot++) {
                hatch.extractItem(slot, FULL, false);
            }
        }).thenWaitUntil(() -> h.assertTrue(says(catcher, "running") && catcher.progress(0) > 0, "should work")).thenExecute(() -> {
            catcher.next();
            h.assertTrue(catcher.rock() == Rock.ICE && catcher.progress(0) == 0, "another rock");
            catcher.finish(h.getLevel()); // the rest would take most of a minute
            h.assertTrue(IntStream.range(0, AsteroidCatcherBlockEntity.SLOTS).anyMatch(slot -> catcher.items.getStackInSlot(slot).is(Items.PACKED_ICE)), "ice");
            AsteroidCatcherBlock.PATTERN.forEach(AT, Direction.NORTH, (pos, part) -> h.setBlock(pos, Blocks.AIR));
            h.setBlock(AT, Blocks.AIR);
            load(h, false);
        }).thenSucceed();
    }

    private static boolean says(AsteroidCatcherBlockEntity catcher, String what) {
        return ((TranslatableContents) catcher.describe().getContents()).getKey().equals("message.rttc.asteroid_catcher." + what);
    }

    /** Never more than it keeps room for, never nothing. */
    @GameTest(template = "empty")
    public static void rocksFit(GameTestHelper h) {
        LootParams params = new LootParams.Builder(h.getLevel()).create(LootContextParamSets.EMPTY);
        for (Rock rock : Rock.values()) {
            for (int i = 0; i < 200; i++) {
                List<ItemStack> stacks = h.getLevel().getServer().reloadableRegistries().getLootTable(rock.loot).getRandomItems(params);
                h.assertTrue(!stacks.isEmpty() && stacks.size() <= AsteroidCatcherBlockEntity.ROOM, rock + " has " + stacks);
            }
        }
        h.succeed();
    }
}
