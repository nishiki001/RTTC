package io.github.nishiki001.rttc.content.seafloor;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.geothermal.SteamHoodBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModWorldgen;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class SeaFloorTests {
    private static final BlockPos VENT = new BlockPos(3, 2, 3), TRAP = VENT.above();

    private static MineralTrapBlockEntity trap(GameTestHelper h, boolean water) {
        h.setBlock(VENT, ModBlocks.SMOKER_VENT.get());
        h.setBlock(TRAP, ModBlocks.MINERAL_TRAP.get().defaultBlockState().setValue(SteamHoodBlock.WATERLOGGED, water));
        return h.getBlockEntity(TRAP);
    }

    private static int count(IItemHandler items) {
        return IntStream.range(0, items.getSlots()).map(slot -> items.getStackInSlot(slot).getCount()).sum();
    }

    /** A piece each time, only on a vent and only in water, and into the chest on top. */
    @GameTest(template = "empty")
    public static void trapCatchesMetal(GameTestHelper h) {
        MineralTrapBlockEntity trap = trap(h, false);
        trap.work(h.getLevel());
        h.assertTrue(count(trap.items) == 0, "nothing in the dry");
        trap = trap(h, true);
        for (int i = 0; i < 40; i++) {
            trap.work(h.getLevel());
        }
        int caught = count(trap.items);
        h.assertTrue(caught >= 40 && trap.items.insertItem(8, new ItemStack(Items.RAW_IRON), true).getCount() == 1, "a piece each time, and nobody puts something in: " + caught);
        h.setBlock(TRAP.above(), Blocks.CHEST);
        trap.work(h.getLevel());
        IItemHandler chest = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(TRAP.above()), null);
        h.assertTrue(count(trap.items) == 0 && count(chest) > caught, "all of it is in the chest");
        h.setBlock(VENT, Blocks.STONE);
        int before = count(chest);
        trap.work(h.getLevel());
        h.assertTrue(count(chest) == before, "nothing without a vent");
        h.succeed();
    }

    /** Full, it keeps what it has and doesn't make too large stacks. */
    @GameTest(template = "empty")
    public static void trapGetsFull(GameTestHelper h) {
        MineralTrapBlockEntity trap = trap(h, true);
        for (int slot = 0; slot < MineralTrapBlockEntity.SLOTS; slot++) {
            trap.items.setStackInSlot(slot, new ItemStack(Items.RAW_COPPER, 63));
        }
        for (int i = 0; i < 60; i++) {
            trap.work(h.getLevel());
        }
        for (int slot = 0; slot < MineralTrapBlockEntity.SLOTS; slot++) {
            ItemStack stack = trap.items.getStackInSlot(slot);
            h.assertTrue(stack.is(Items.RAW_COPPER) && stack.getCount() == 64, "has " + stack);
        }
        h.succeed();
    }

    /** Only deep under water. */
    @GameTest(template = "empty", batch = "black_smoker")
    public static void smokersStandInTheDeep(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos far = h.absolutePos(new BlockPos(0, 0, 16_000));
        ChunkPos.rangeClosed(new ChunkPos(far), 1).forEach(c -> level.setChunkForced(c.x, c.z, true));
        BlockPos floor = level.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, far);
        var generator = level.getChunkSource().getGenerator();
        h.assertFalse(ModWorldgen.BLACK_SMOKER.get().place(NoneFeatureConfiguration.INSTANCE, level, generator, RandomSource.create(3), far), "not on land");
        for (BlockPos pos : BlockPos.betweenClosed(floor.offset(-9, 0, -9), floor.offset(9, 13, 9))) {
            level.setBlock(pos, Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        h.assertTrue(ModWorldgen.BLACK_SMOKER.get().place(NoneFeatureConfiguration.INSTANCE, level, generator, RandomSource.create(3), far), "in deep water");
        int vents = 0;
        for (BlockPos pos : BlockPos.betweenClosed(floor.offset(-9, 0, -9), floor.offset(9, 13, 9))) {
            if (level.getBlockState(pos).is(ModBlocks.SMOKER_VENT)) {
                vents++;
                h.assertTrue(level.getFluidState(pos.above()).isSource() && level.getBlockState(pos.below()).is(ModBlocks.SMOKER_STONE) && level.getBlockState(pos).getDestroySpeed(level, pos) < 0, "a chimney with water over it");
            }
        }
        h.assertTrue(vents >= 2 && vents <= 5, "has " + vents);
        for (BlockPos pos : BlockPos.betweenClosed(floor.offset(-9, 0, -9), floor.offset(9, 13, 9))) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        ChunkPos.rangeClosed(new ChunkPos(far), 1).forEach(c -> level.setChunkForced(c.x, c.z, false));
        h.succeed();
    }
}
