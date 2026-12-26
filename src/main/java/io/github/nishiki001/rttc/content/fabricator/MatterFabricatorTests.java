package io.github.nishiki001.rttc.content.fabricator;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class MatterFabricatorTests {
    private static final BlockPos AT = new BlockPos(3, 1, 1), TERMINAL = AT.east(), HATCH = AT.offset(-2, 0, 2);

    private MatterFabricatorTests() {}

    private static MatterFabricatorBlockEntity build(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.MATTER_FABRICATOR.get());
        h.setBlock(TERMINAL, ModBlocks.ENERGY_HATCH.get());
        return h.getBlockEntity(AT);
    }

    /** The original stays, every copy costs 4 MJ, and with less power it only takes longer. */
    @GameTest(template = "empty", timeoutTicks = 900)
    public static void fabricatorCopies(GameTestHelper h) {
        MatterFabricatorBlockEntity fabricator = build(h);
        h.setBlock(HATCH, ModBlocks.ITEM_HATCH.get());
        h.setBlock(HATCH.west(), Blocks.BARREL);
        ElectricTests.carry(h, HATCH, HATCH.west());
        BarrelBlockEntity barrel = h.getBlockEntity(HATCH.west());
        fabricator.items.setStackInSlot(MatterFabricatorBlockEntity.SAMPLE, new ItemStack(Items.REDSTONE));
        double[] given = new double[1];
        boolean[] full = {false};
        h.onEachTick(() -> {
            if (fabricator.hatchStore() != null) {
                double joules = Math.min(fabricator.energy.wanted(), MatterFabricatorBlockEntity.WATTS / 20.0 / (full[0] ? 1 : 4));
                fabricator.energy.add(joules);
                given[0] += joules;
            }
        });
        h.startSequence().thenWaitUntil(() -> h.assertTrue(barrel.countItem(Items.REDSTONE) == 16, "16 redstone dust into the barrel")).thenExecute(() -> {
            h.assertTrue(given[0] >= MatterFabricatorBlockEntity.COPY && given[0] < 1.2 * MatterFabricatorBlockEntity.COPY, "cost " + given[0]);
            h.assertTrue(h.getTick() > 4 * MatterFabricatorBlockEntity.TICKS, "a quarter of the power takes four times as long");
            h.assertTrue(fabricator.sample().getCount() == 1 && h.getBlockState(AT).getValue(MatterFabricatorBlock.LIT), "the original stays");
            full[0] = true;
        }).thenWaitUntil(() -> h.assertTrue(barrel.countItem(Items.REDSTONE) == 48, "two more rounds")).thenExecute(() -> h.setBlock(AT.above(2), Blocks.AIR))
                .thenWaitUntil(() -> h.assertBlockProperty(AT, MatterFabricatorBlock.LIT, false))
                .thenExecute(() -> h.assertTrue(fabricator.hatchStore() == null, "with a hole in its glass it takes no power")).thenSucceed();
    }

    /** Nothing that burns, nothing without a sample, and it stops when it is full. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void fabricatorHasItsLimits(GameTestHelper h) {
        MatterFabricatorBlockEntity fabricator = build(h);
        h.runAfterDelay(1, () -> h.assertTrue(fabricator.describe().getString().contains("Put in"), fabricator.describe().getString()));
        ItemStack[] not = {new ItemStack(Items.COAL), new ItemStack(ModItems.RAW_URANIUM.get()), new ItemStack(Items.NETHERITE_INGOT)};
        for (int i = 0; i < not.length; i++) {
            ItemStack stack = not[i];
            h.runAfterDelay(2 + 4 * i, () -> fabricator.items.setStackInSlot(MatterFabricatorBlockEntity.SAMPLE, stack));
            h.runAfterDelay(4 + 4 * i, () -> h.assertTrue(fabricator.energy.wanted() == 0, "can't copy " + stack));
        }
        h.runAfterDelay(20, () -> {
            for (int slot = 1; slot < MatterFabricatorBlockEntity.SLOTS; slot++) {
                fabricator.items.setStackInSlot(slot, new ItemStack(Items.DIAMOND, slot == 1 ? 63 : 64));
            }
            fabricator.items.setStackInSlot(MatterFabricatorBlockEntity.SAMPLE, new ItemStack(Items.DIAMOND));
        });
        h.runAfterDelay(22, () -> {
            h.assertTrue(fabricator.energy.wanted() > 0, "room for one more");
            fabricator.items.setStackInSlot(1, new ItemStack(Items.DIAMOND, 64));
        });
        h.runAfterDelay(24, () -> {
            h.assertTrue(fabricator.energy.wanted() == 0, "full");
            h.succeed();
        });
    }
}
