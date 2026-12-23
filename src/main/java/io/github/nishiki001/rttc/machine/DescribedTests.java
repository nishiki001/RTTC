package io.github.nishiki001.rttc.machine;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class DescribedTests {
    private static final String EMPTY = "empty";
    private static final BlockPos POS = new BlockPos(3, 3, 3);

    private DescribedTests() {}

    /** Every block can be asked as soon as it is there, and asking changes nothing. */
    @GameTest(template = EMPTY)
    public static void everyBlockCanBeAsked(GameTestHelper h) {
        BlockPos at = h.absolutePos(POS);
        for (var holder : ModRegistries.BLOCKS.getEntries()) {
            h.getLevel().setBlock(at, holder.get().defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            var before = h.getLevel().getBlockState(at);
            Component first = Described.of(h.getLevel(), at);
            h.assertTrue(first == null || first.equals(Described.of(h.getLevel(), at)), holder.getId() + " should say the same twice");
            h.assertTrue(before == h.getLevel().getBlockState(at), holder.getId() + " should stay as it is");
        }
        h.setBlock(POS, ModBlocks.BOILER.get());
        h.assertTrue(Described.of(h.getLevel(), at) != null, "a boiler has something to say");
        h.setBlock(POS, ModBlocks.COPPER_CABLE.get());
        h.assertTrue(Described.of(h.getLevel(), at) != null, "a cable too");
        h.setBlock(POS, ModBlocks.MACHINE_CASING.get());
        h.assertTrue(Described.of(h.getLevel(), at) == null, "a casing hasn't");
        h.succeed();
    }
}
