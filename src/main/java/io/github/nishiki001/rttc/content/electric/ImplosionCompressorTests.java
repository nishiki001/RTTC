package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ImplosionCompressorTests {
    private static final BlockPos AT = new BlockPos(3, 2, 2), HATCH = AT.south().east(), TERMINAL = AT.south().west();

    private ImplosionCompressorTests() {}

    private static ImplosionCompressorBlockEntity build(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.IMPLOSION_COMPRESSOR.get());
        h.setBlock(TERMINAL, ModBlocks.BANK_TERMINAL.get());
        h.setBlock(HATCH, ModBlocks.ITEM_HATCH.get());
        return h.getBlockEntity(AT);
    }

    private static void power(ImplosionCompressorBlockEntity compressor) {
        if (compressor.terminalStore() != null) {
            compressor.energy.add(Math.min(compressor.energy.wanted(), ImplosionCompressorBlockEntity.WATTS / 20.0));
        }
    }

    /** Two rounds through the hatch, and neither the walls nor a pig beside it notice. */
    @GameTest(template = "empty", timeoutTicks = 500)
    public static void implosionPressesGems(GameTestHelper h) {
        ImplosionCompressorBlockEntity compressor = build(h);
        Pig pig = h.spawnWithNoFreeWill(EntityType.PIG, AT.north());
        IItemHandler hatch = compressor.itemsBehind(h.absolutePos(HATCH));
        h.assertTrue(hatch.insertItem(0, new ItemStack(Items.DIRT), false).getCount() == 1 && hatch.insertItem(1, new ItemStack(Items.TNT), false).getCount() == 1
                && hatch.insertItem(0, new ItemStack(ModBlocks.INDUSTRIAL_TNT), false).getCount() == 1, "takes nothing wrong");
        h.assertTrue(hatch.insertItem(0, ModItems.DIAMOND_POWDER.toStack(8), false).isEmpty() && hatch.insertItem(1, new ItemStack(ModBlocks.INDUSTRIAL_TNT, 5), false).isEmpty(), "takes powder and TNT");
        h.onEachTick(() -> power(compressor));
        h.succeedWhen(() -> {
            ItemStack made = hatch.getStackInSlot(ImplosionCompressorBlockEntity.OUTPUT);
            h.assertTrue(made.is(Items.DIAMOND) && made.getCount() == 6, "two rounds, got " + made);
            h.assertTrue(hatch.getStackInSlot(0).getCount() == 2 && hatch.getStackInSlot(1).getCount() == 3, "used six powder and two TNT");
            h.assertTrue(pig.getHealth() == pig.getMaxHealth(), "nobody got hurt");
            h.assertBlockPresent(ModBlocks.REINFORCED_GLASS.get(), AT.above());
            h.assertBlockProperty(AT, ImplosionCompressorBlock.LIT, false);
        });
    }

    /** It wants no power without enough of both or without room, and starts anew with something else. */
    @GameTest(template = "empty", timeoutTicks = 500)
    public static void implosionHasItsLimits(GameTestHelper h) {
        ImplosionCompressorBlockEntity compressor = build(h);
        compressor.items.setStackInSlot(0, new ItemStack(Items.COAL_BLOCK, 32));
        compressor.items.setStackInSlot(1, new ItemStack(ModBlocks.INDUSTRIAL_TNT, 7));
        h.startSequence().thenExecuteAfter(2, () -> {
            h.assertTrue(compressor.energy.wanted() == 0, "one TNT too few");
            compressor.items.setStackInSlot(1, new ItemStack(ModBlocks.INDUSTRIAL_TNT, 8));
            compressor.items.setStackInSlot(2, new ItemStack(Items.DIAMOND, 64));
        }).thenExecuteAfter(2, () -> {
            h.assertTrue(compressor.energy.wanted() == 0, "no room");
            compressor.items.setStackInSlot(2, ItemStack.EMPTY);
        }).thenWaitUntil(() -> h.assertTrue(compressor.terminalStore() != null && compressor.energy.wanted() > 0, "wants power now"))
                .thenExecute(() -> compressor.energy.add(200)).thenExecuteAfter(3, () -> {
                    h.assertTrue(compressor.progress(0) > 0, "has begun");
                    compressor.items.setStackInSlot(0, ModItems.QUARTZ_POWDER.toStack(3));
                }).thenExecuteAfter(2, () -> h.assertTrue(compressor.progress(0) == 0, "begins again with something else")).thenSucceed();
    }

    /** Without a part of its wall it neither goes off nor uses anything up. */
    @GameTest(template = "empty", timeoutTicks = 500)
    public static void implosionNeedsItsWalls(GameTestHelper h) {
        ImplosionCompressorBlockEntity compressor = build(h);
        compressor.items.setStackInSlot(0, ModItems.MOON_CRYSTAL_POWDER.toStack(4));
        compressor.items.setStackInSlot(1, new ItemStack(ModBlocks.INDUSTRIAL_TNT));
        h.startSequence().thenWaitUntil(() -> h.assertTrue(compressor.terminalStore() != null, "stands")).thenExecute(() -> power(compressor)).thenExecuteAfter(3, () -> h.setBlock(AT.above(), Blocks.AIR))
                .thenWaitUntil(() -> h.assertTrue(compressor.terminalStore() == null, "a window is missing")).thenExecuteFor(120, () -> {
                    power(compressor);
                    h.assertTrue(compressor.items.getStackInSlot(1).getCount() == 1 && compressor.items.getStackInSlot(2).isEmpty(), "must not go off");
                }).thenSucceed();
    }
}
