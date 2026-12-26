package io.github.nishiki001.rttc.content.peat;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class PeatTests {
    private static final BlockPos AT = new BlockPos(3, 1, 3);
    private static final int OFTEN = 100;

    private static void tick(GameTestHelper h, BlockPos at) {
        for (int i = 0; i < OFTEN; i++) {
            BlockPos pos = h.absolutePos(at);
            h.getLevel().getBlockState(pos).randomTick(h.getLevel(), pos, h.getLevel().random);
        }
    }

    /** Not beside water, and not under a roof. */
    @GameTest(template = "empty", skyAccess = true, timeoutTicks = 300)
    public static void peatDriesInTheSun(GameTestHelper h) {
        h.getLevel().setDayTime(6000);
        h.setBlock(AT, ModBlocks.PEAT.get());
        h.setBlock(AT.east(), Blocks.WATER);
        tick(h, AT);
        h.assertBlockPresent(ModBlocks.PEAT.get(), AT);
        h.setBlock(AT.east(), Blocks.STONE);
        h.setBlock(AT.above(2), Blocks.STONE);
        h.startSequence().thenWaitUntil(() -> h.assertFalse(h.getLevel().canSeeSky(h.absolutePos(AT.above())), "shade takes a while")).thenExecute(() -> {
            tick(h, AT);
            h.assertBlockPresent(ModBlocks.PEAT.get(), AT);
            h.setBlock(AT.above(2), Blocks.AIR);
        }).thenWaitUntil(() -> h.assertTrue(h.getLevel().canSeeSky(h.absolutePos(AT.above())) && h.getLevel().isDay(), "sun")).thenExecute(() -> {
            tick(h, AT);
            h.assertBlockPresent(ModBlocks.DRIED_PEAT.get(), AT);
            h.assertTrue(ModBlocks.DRIED_PEAT.toStack().is(ModTags.BOILER_FUEL) && ModBlocks.DRIED_PEAT.toStack().getBurnTime(RecipeType.SMELTING) == new ItemStack(Items.COAL).getBurnTime(RecipeType.SMELTING), "as good as coal");
            h.assertTrue(ModBlocks.PEAT.toStack().getBurnTime(RecipeType.SMELTING) == 0, "wet peat doesn't burn");
        }).thenSucceed();
    }

    /** Only dirt, and only one block under water. */
    @GameTest(template = "empty")
    public static void dirtUnderWaterTurnsIntoPeat(GameTestHelper h) {
        BlockPos.betweenClosed(AT.offset(-2, 0, -2), AT.offset(2, 1, 2)).forEach(pos -> h.setBlock(pos, Blocks.GLASS));
        h.setBlock(AT, ModBlocks.PEAT.get());
        h.setBlock(AT.above(), Blocks.WATER);
        for (BlockPos beside : new BlockPos[] {AT.east(), AT.west(), AT.north()}) {
            h.setBlock(beside, Blocks.DIRT);
            h.setBlock(beside.above(), Blocks.WATER);
        }
        h.setBlock(AT.south(), Blocks.SAND);
        h.setBlock(AT.south().above(), Blocks.WATER);
        h.setBlock(AT.west().above(2), Blocks.WATER); // too deep; the glass would let it run, so not for long
        h.setBlock(AT.north().above(), Blocks.GLASS);
        tick(h, AT);
        h.assertBlockPresent(ModBlocks.PEAT.get(), AT.east());
        h.assertBlockPresent(Blocks.DIRT, AT.west());
        h.assertBlockPresent(Blocks.DIRT, AT.north());
        h.assertBlockPresent(Blocks.SAND, AT.south());
        h.succeed();
    }
}
