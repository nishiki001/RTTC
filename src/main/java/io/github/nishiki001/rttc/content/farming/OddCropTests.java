package io.github.nishiki001.rttc.content.farming;

import java.util.List;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Each crop with its rule and without it. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class OddCropTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);
    /** So many random ticks that a plant which can grow surely does. */
    private static final int LONG = 400;

    private OddCropTests() {}

    /** Whether it grows up. It starts anew each time. */
    private static boolean grows(GameTestHelper h, OddCropBlock crop) {
        BlockPos at = h.absolutePos(AT);
        h.setBlock(AT, crop);
        for (int i = 0; i < LONG; i++) {
            BlockState state = h.getBlockState(AT);
            if (state.isRandomlyTicking()) {
                state.randomTick(h.getLevel(), at, h.getLevel().random);
            }
        }
        BlockState now = h.getBlockState(AT);
        h.assertTrue(crop.isMaxAge(now) || crop.getAge(now) == 0, "should grow up or not at all, but is " + now);
        return crop.isMaxAge(now);
    }

    private static boolean bonemeal(GameTestHelper h, OddCropBlock crop) {
        h.setBlock(AT, crop);
        return crop.isValidBonemealTarget(h.getLevel(), h.absolutePos(AT), h.getBlockState(AT));
    }

    @GameTest(template = "empty")
    public static void firePepperNeedsLava(GameTestHelper h) {
        OddCropBlock pepper = ModBlocks.FIRE_PEPPER.get();
        h.setBlock(AT.below(), Blocks.FARMLAND);
        BlockPos lava = AT.offset(3, -1, 0);
        h.setBlock(lava, Blocks.LAVA_CAULDRON);
        h.assertFalse(grows(h, pepper) || bonemeal(h, pepper), "not without lava");
        h.setBlock(lava, Blocks.LAVA);
        h.assertFalse(grows(h, pepper), "not with lava 3 blocks away");
        h.setBlock(lava.west(), Blocks.LAVA);
        h.assertTrue(grows(h, pepper) && bonemeal(h, pepper), "with lava 2 blocks away");
        h.succeed();
    }

    @GameTest(template = "empty", batch = "moonbell_day", skyAccess = true)
    public static void moonbellWaitsForTheNight(GameTestHelper h) {
        h.setBlock(AT.below(), Blocks.FARMLAND);
        h.setDayTime(6000);
        h.startSequence().thenIdle(2).thenExecute(() -> {
            h.assertFalse(grows(h, ModBlocks.MOONBELL.get()), "not by day");
            h.setDayTime(18000);
        }).thenIdle(3).thenExecute(() -> {
            h.assertTrue(grows(h, ModBlocks.MOONBELL.get()) && bonemeal(h, ModBlocks.MOONBELL.get()), "at night");
            h.setBlock(AT.above(2), Blocks.GLASS);
        }).thenIdle(20).thenExecute(() -> {
            h.assertTrue(grows(h, ModBlocks.MOONBELL.get()), "also under glass");
            h.setBlock(AT.above(2), Blocks.STONE);
        }).thenWaitUntil(() -> h.assertFalse(grows(h, ModBlocks.MOONBELL.get()), "not under stone")) // its shadow takes a while
                .thenExecute(() -> h.setDayTime(6000)).thenSucceed();
    }

    @GameTest(template = "empty")
    public static void slimeBulbNeedsDarkness(GameTestHelper h) {
        h.setBlock(AT.below(), Blocks.FARMLAND);
        BlockPos.betweenClosed(AT.offset(-1, -1, -1), AT.offset(1, 1, 1)).forEach(pos -> {
            if (!pos.equals(AT) && !pos.equals(AT.below())) {
                h.setBlock(pos, Blocks.STONE);
            }
        });
        h.startSequence().thenWaitUntil(() -> h.assertTrue(grows(h, ModBlocks.SLIME_BULB.get()), "in the dark")).thenExecute(() -> {
            h.assertTrue(bonemeal(h, ModBlocks.SLIME_BULB.get()), "with bone meal, too");
            h.setBlock(AT.above(), Blocks.GLOWSTONE);
        }).thenWaitUntil(() -> h.assertFalse(grows(h, ModBlocks.SLIME_BULB.get()), "not in the light"))
                .thenExecute(() -> h.assertFalse(bonemeal(h, ModBlocks.SLIME_BULB.get()), "nor with bone meal")).thenSucceed();
    }

    @GameTest(template = "empty")
    public static void marsPotatoNeedsMarsDust(GameTestHelper h) {
        BlockState potato = ModBlocks.MARS_POTATO.get().defaultBlockState();
        for (Block soil : List.of(Blocks.FARMLAND, Blocks.DIRT, ModBlocks.MOON_DUST.get())) {
            h.setBlock(AT.below(), soil);
            h.assertFalse(potato.canSurvive(h.getLevel(), h.absolutePos(AT)), "not on " + soil);
        }
        h.setBlock(AT.below(), ModBlocks.MARS_DUST.get());
        h.assertTrue(potato.canSurvive(h.getLevel(), h.absolutePos(AT)) && grows(h, ModBlocks.MARS_POTATO.get()), "on Mars Dust");
        h.setBlock(AT.below(), Blocks.STONE);
        h.assertBlockPresent(Blocks.AIR, AT);
        h.succeed();
    }

    /** What is ripe gives its harvest and a seed, and what isn't gives the seed back. */
    @GameTest(template = "empty")
    public static void oddCropsDropTheirHarvest(GameTestHelper h) {
        List<Item> harvests = List.of(ModItems.FIRE_PEPPER.get(), Items.GLOWSTONE_DUST, Items.SLIME_BALL, ModItems.MARS_POTATO.get());
        for (int i = 0; i < harvests.size(); i++) {
            BlockState young = ModBlocks.ODD_CROPS.get(i).get().defaultBlockState(), ripe = young.setValue(CropBlock.AGE, CropBlock.MAX_AGE);
            Item seed = young.getBlock().asItem(), harvest = harvests.get(i);
            List<ItemStack> few = Block.getDrops(young, h.getLevel(), h.absolutePos(AT), null), many = Block.getDrops(ripe, h.getLevel(), h.absolutePos(AT), null);
            h.assertTrue(few.size() == 1 && few.getFirst().is(seed) && few.getFirst().getCount() == 1, "young should drop its seed, not " + few);
            h.assertTrue(many.stream().anyMatch(s -> s.is(harvest)) && many.stream().filter(s -> s.is(seed)).mapToInt(ItemStack::getCount).sum() >= 1, "ripe should drop " + harvest + " and " + seed + ", not " + many);
        }
        h.succeed();
    }
}
