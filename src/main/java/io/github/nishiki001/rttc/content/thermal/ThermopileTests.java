package io.github.nishiki001.rttc.content.thermal;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class ThermopileTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);

    /** Hot opposite cold, on any axis, and all of them together. */
    @GameTest(template = "empty")
    public static void pileNeedsBothSides(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.THERMOPILE.get());
        ThermopileBlockEntity pile = h.getBlockEntity(AT);
        h.setBlock(AT.east(), Blocks.MAGMA_BLOCK);
        h.assertTrue(pile.watts() == 0, "only hot");
        h.setBlock(AT.north(), Blocks.BLUE_ICE);
        h.assertTrue(pile.watts() == 0, "not opposite");
        h.setBlock(AT.west(), Blocks.MAGMA_BLOCK);
        h.assertTrue(pile.watts() == 0, "hot on both sides");
        h.setBlock(AT.west(), Blocks.PACKED_ICE);
        h.assertTrue(pile.watts() == 2 * 3 * ThermopileBlockEntity.WATTS, "magma and packed ice: " + pile.watts());
        h.setBlock(AT.south(), Blocks.LAVA);
        h.assertTrue(pile.watts() == (2 * 3 + 4 * 4) * ThermopileBlockEntity.WATTS, "and lava and blue ice: " + pile.watts());
        h.setBlock(AT.south(), Blocks.LAVA.defaultBlockState().setValue(LiquidBlock.LEVEL, 2));
        h.assertTrue(pile.watts() == 2 * 3 * ThermopileBlockEntity.WATTS, "only a source counts");
        h.setBlock(AT.south(), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
        h.assertTrue(pile.watts() == 2 * 3 * ThermopileBlockEntity.WATTS, "a campfire that is out");
        h.setBlock(AT.south(), Blocks.CAMPFIRE);
        h.assertTrue(pile.watts() == (2 * 3 + 2 * 4) * ThermopileBlockEntity.WATTS, "and one that burns");
        h.setBlock(AT.east(), Blocks.AIR);
        h.setBlock(AT.south(), Blocks.AIR);
        h.assertTrue(pile.watts() == 0, "gone");
        h.succeed();
    }

    /** Through a cable into an accumulator, and it stops when it is full. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void pileGivesPower(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.THERMOPILE.get());
        h.setBlock(AT.east(), Blocks.MAGMA_BLOCK);
        h.setBlock(AT.west(), Blocks.BLUE_ICE);
        ThermopileBlockEntity pile = h.getBlockEntity(AT);
        h.startSequence().thenIdle(60).thenExecute(() -> {
            double made = 2 * 4 * ThermopileBlockEntity.WATTS * 3; // three seconds
            h.assertTrue(Math.abs(pile.energy.energy() - made) < made / 10, "has " + pile.energy.energy());
            pile.energy.set(pile.energy.capacity());
        }).thenIdle(5).thenExecute(() -> h.assertTrue(pile.energy.energy() == pile.energy.capacity(), "full is full")).thenSucceed();
    }
}
