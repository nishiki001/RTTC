package io.github.nishiki001.rttc.content.anchor;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.ServerSettings;
import io.github.nishiki001.rttc.registry.ModBlocks;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ForcedChunksSavedData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class WorldAnchorTests {
    private static final String EMPTY = "empty";
    private static final BlockPos AT = new BlockPos(3, 2, 3);

    private WorldAnchorTests() {}

    /** Only the world anchors hold chunks for a block. */
    private static int held(GameTestHelper h) {
        return h.getLevel().getDataStorage().computeIfAbsent(ForcedChunksSavedData.factory(), ForcedChunksSavedData.FILE_ID).getBlockForcedChunks().getTickingChunks()
                .values().stream().mapToInt(LongSet::size).sum();
    }

    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void anchorHoldsChunks(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.WORLD_ANCHOR.get());
        WorldAnchorBlockEntity anchor = h.getBlockEntity(AT);
        h.assertTrue(anchor.pearls.insertItem(0, new ItemStack(Items.DIRT), false).getCount() == 1, "only takes ender pearls");
        h.runAfterDelay(3, () -> {
            h.assertTrue(held(h) == 0, "no pearl, no chunks");
            anchor.pearls.insertItem(0, new ItemStack(Items.ENDER_PEARL, 2), false);
            h.runAfterDelay(3, () -> {
                h.assertTrue(held(h) == 9 && anchor.pearls.getStackInSlot(0).getCount() == 1, "should hold 9 chunks for one pearl, holds " + held(h));
                h.setBlock(AT.above(), Blocks.REDSTONE_BLOCK);
                h.runAfterDelay(3, () -> {
                    h.assertTrue(held(h) == 0, "redstone should let them go");
                    h.setBlock(AT.above(), Blocks.AIR);
                    h.runAfterDelay(3, () -> {
                        h.assertTrue(held(h) == 9 && anchor.pearls.getStackInSlot(0).getCount() == 1, "should go on with the same pearl");
                        h.setBlock(AT, Blocks.AIR);
                        h.assertTrue(held(h) == 0, "should let go when it is broken");
                        h.assertItemEntityCountIs(Items.ENDER_PEARL, AT, 2, 1);
                        h.succeed();
                    });
                });
            });
        });
    }

    @GameTest(template = EMPTY, batch = "reinforced")
    public static void reinforcedBlocksHold(GameTestHelper h) {
        BlockPos stone = AT.east(), glass = AT.west(), dirt = AT.north();
        h.setBlock(stone, ModBlocks.REINFORCED_STONE.get());
        h.setBlock(glass, ModBlocks.REINFORCED_GLASS.get());
        h.setBlock(dirt, Blocks.STONE);
        Vec3 at = Vec3.atCenterOf(h.absolutePos(AT));
        h.getLevel().explode(null, at.x, at.y, at.z, 6, Level.ExplosionInteraction.TNT);
        h.assertBlockPresent(ModBlocks.REINFORCED_STONE.get(), stone);
        h.assertBlockPresent(ModBlocks.REINFORCED_GLASS.get(), glass);
        h.assertBlockPresent(Blocks.AIR, dirt);
        h.succeed();
    }

    @GameTest(template = EMPTY, batch = "anchor_forbidden")
    public static void anchorCanBeForbidden(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.WORLD_ANCHOR.get());
        WorldAnchorBlockEntity anchor = h.getBlockEntity(AT);
        anchor.pearls.insertItem(0, new ItemStack(Items.ENDER_PEARL, 2), false);
        h.runAfterDelay(3, () -> {
            h.assertTrue(held(h) == 9, "holds");
            ServerSettings.WORLD_ANCHORS.set(false);
            try {
                anchor.serverTick();
                h.assertTrue(held(h) == 0 && !h.getBlockState(AT).getValue(WorldAnchorBlock.LIT), "should let go");
            } finally {
                ServerSettings.WORLD_ANCHORS.set(true);
            }
            h.runAfterDelay(3, () -> {
                h.assertTrue(held(h) == 9 && anchor.pearls.getStackInSlot(0).getCount() == 1, "goes on with the same pearl");
                h.setBlock(AT, Blocks.AIR);
                h.succeed();
            });
        });
    }
}
