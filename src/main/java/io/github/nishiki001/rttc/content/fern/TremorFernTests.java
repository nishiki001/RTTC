package io.github.nishiki001.rttc.content.fern;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class TremorFernTests {
    private static final BlockPos AT = new BlockPos(1, 2, 3), NOISE = AT.east(4);

    private TremorFernTests() {}

    private static void plant(GameTestHelper h, BlockPos pos) {
        h.setBlock(pos.below(), Blocks.DIRT);
        h.setBlock(pos, ModBlocks.TREMOR_FERN.get());
    }

    private static int power(GameTestHelper h, BlockPos pos) {
        return h.getBlockState(pos).getValue(SculkSensorBlock.POWER);
    }

    private static void noise(GameTestHelper h) {
        h.getLevel().gameEvent(null, GameEvent.BLOCK_OPEN, h.absolutePos(NOISE));
    }

    /** It folds up, gives a signal, and opens again. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void fernFeelsADoor(GameTestHelper h) {
        plant(h, AT);
        h.startSequence().thenIdle(20).thenExecute(() -> {
            h.assertTrue(power(h, AT) == 0, "quiet");
            noise(h);
        }).thenWaitUntil(() -> h.assertTrue(power(h, AT) > 0, "should feel it")).thenExecute(() -> {
            BlockPos pos = h.absolutePos(AT);
            h.assertTrue(h.getLevel().getSignal(pos, Direction.WEST) == power(h, AT) && h.getBlockState(AT).getAnalogOutputSignal(h.getLevel(), pos) > 0, "a signal, and its kind for a comparator");
        }).thenWaitUntil(() -> h.assertTrue(power(h, AT) == 0 && SculkSensorBlock.canActivate(h.getBlockState(AT)), "should open again")).thenSucceed();
    }

    /** Wool between them swallows it. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void woolMufflesAFern(GameTestHelper h) {
        plant(h, AT);
        BlockPos.betweenClosed(AT.offset(2, -1, -2), AT.offset(2, 2, 2)).forEach(pos -> h.setBlock(pos, Blocks.WHITE_WOOL));
        h.startSequence().thenIdle(20).thenExecute(() -> noise(h)).thenExecuteFor(20, () -> h.assertTrue(power(h, AT) == 0, "should feel nothing")).thenSucceed();
    }

    @GameTest(template = "empty")
    public static void fernNeedsEarth(GameTestHelper h) {
        plant(h, AT);
        TremorFernBlock fern = ModBlocks.TREMOR_FERN.get();
        fern.performBonemeal(h.getLevel(), h.getLevel().random, h.absolutePos(AT), h.getBlockState(AT));
        h.assertItemEntityCountIs(fern.asItem(), AT, 2, 1);
        h.assertFalse(fern.defaultBlockState().canSurvive(h.getLevel(), h.absolutePos(AT.above(2))), "not in the air");
        h.setBlock(AT.below(), Blocks.STONE);
        h.assertBlockPresent(Blocks.AIR, AT);
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void fernsGrowInEveryJungle(GameTestHelper h) {
        var features = h.getLevel().registryAccess().registryOrThrow(Registries.PLACED_FEATURE);
        ResourceKey<PlacedFeature> ferns = ResourceKey.create(Registries.PLACED_FEATURE, RTTC.id("tremor_fern"));
        h.assertTrue(features.containsKey(ferns), "no such feature");
        for (Holder<Biome> biome : h.getLevel().registryAccess().registryOrThrow(Registries.BIOME).getTagOrEmpty(Tags.Biomes.IS_JUNGLE)) {
            h.assertTrue(biome.value().getGenerationSettings().hasFeature(features.getOrThrow(ferns)), "none in " + biome.getRegisteredName());
        }
        h.succeed();
    }
}
