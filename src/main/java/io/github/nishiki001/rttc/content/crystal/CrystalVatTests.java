package io.github.nishiki001.rttc.content.crystal;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class CrystalVatTests {
    /** It faces north. */
    private static final BlockPos AT = new BlockPos(3, 1, 0), WATER = AT.east(), ITEMS = AT.offset(2, 0, 2);

    private CrystalVatTests() {}

    private static CrystalVatBlockEntity build(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.CRYSTAL_VAT.get());
        h.setBlock(AT.west(), ModBlocks.BANK_TERMINAL.get());
        h.setBlock(WATER, ModBlocks.FLUID_HATCH.get());
        h.setBlock(ITEMS, ModBlocks.ITEM_HATCH.get());
        CrystalVatBlockEntity vat = h.getBlockEntity(AT);
        h.onEachTick(() -> vat.energy.add(Math.min(vat.energy.wanted(), CrystalVatBlockEntity.WATTS / 20.0)));
        return vat;
    }

    /** As if it had grown for so many steps, and most of the next. */
    private static void grow(GameTestHelper h, CrystalVatBlockEntity vat, int steps) {
        CompoundTag tag = vat.saveWithoutMetadata(h.getLevel().registryAccess());
        tag.putInt("steps", steps);
        tag.putDouble("done", 0.97 * tag.getInt("joules"));
        vat.loadWithComponents(tag, h.getLevel().registryAccess());
    }

    private static int cut(CrystalVatBlockEntity vat, Item item) {
        int count = 0;
        for (int slot = CrystalVatBlockEntity.OUT; slot < CrystalVatBlockEntity.SLOTS; slot++) {
            ItemStack there = vat.items.getStackInSlot(slot);
            count += there.is(item) ? there.getCount() : 0;
        }
        return count;
    }

    /** With the last step it is cut, the seed stays, and the next one begins. */
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void crystalGrowsUntilItIsWhole(GameTestHelper h) {
        CrystalVatBlockEntity vat = build(h);
        IItemHandler hatch = vat.itemsBehind(h.absolutePos(ITEMS));
        h.assertTrue(hatch.insertItem(0, new ItemStack(Items.DIAMOND), false).getCount() == 1 && hatch.insertItem(1, new ItemStack(Items.COBBLESTONE), false).getCount() == 1, "no diamonds, no cobblestone");
        h.assertTrue(hatch.insertItem(0, new ItemStack(Items.QUARTZ), false).isEmpty() && hatch.insertItem(1, ModItems.MOON_ROCK.toStack(5), false).isEmpty(), "a seed and rock");
        h.assertTrue(vat.tankBehind(h.absolutePos(WATER)).fill(new FluidStack(ModFluids.BRINE.source, 1000), IFluidHandler.FluidAction.EXECUTE) == 1000, "brine");
        h.startSequence()
                .thenExecuteAfter(5, () -> grow(h, vat, CrystalVatBlockEntity.STEPS - 1))
                .thenWaitUntil(() -> h.assertTrue(cut(vat, Items.QUARTZ) == 128, "a whole crystal"))
                .thenExecuteAfter(2, () -> {
                    h.assertTrue(vat.items.getStackInSlot(CrystalVatBlockEntity.SEED).getCount() == 1 && vat.harvest().isEmpty(), "the seed is still there");
                    h.assertTrue(vat.items.getStackInSlot(CrystalVatBlockEntity.ROCK).getCount() == 4 && vat.brine.getFluidAmount() == 1000 - CrystalVatBlockEntity.DOSE, "one step's worth of rock and brine");
                    h.assertTrue(vat.energy.wanted() > 0, "goes on");
                }).thenSucceed();
    }

    /** Half the time, a quarter of the crystal. Another seed cuts what is there, and without room for it nothing is lost. */
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void crystalCanBeCutEarly(GameTestHelper h) {
        CrystalVatBlockEntity vat = build(h);
        vat.items.setStackInSlot(CrystalVatBlockEntity.SEED, new ItemStack(Items.AMETHYST_SHARD));
        h.startSequence()
                .thenExecuteAfter(5, () -> {
                    h.assertTrue(vat.energy.wanted() == 0, "no rock and no brine");
                    grow(h, vat, CrystalVatBlockEntity.STEPS / 2);
                    h.assertTrue(vat.harvest().is(Items.AMETHYST_SHARD) && vat.harvest().getCount() == 16, "a quarter of 64: " + vat.harvest());
                    for (int slot = CrystalVatBlockEntity.OUT; slot < CrystalVatBlockEntity.SLOTS; slot++) {
                        vat.items.setStackInSlot(slot, new ItemStack(Items.DIRT, 64));
                    }
                    vat.items.setStackInSlot(CrystalVatBlockEntity.SEED, ModItems.MOON_CRYSTAL.toStack());
                })
                .thenExecuteAfter(5, () -> {
                    h.assertTrue(vat.harvest().is(Items.AMETHYST_SHARD), "waits for room");
                    vat.items.setStackInSlot(CrystalVatBlockEntity.OUT, ItemStack.EMPTY);
                })
                .thenExecuteAfter(5, () -> h.assertTrue(cut(vat, Items.AMETHYST_SHARD) == 16 && vat.harvest().isEmpty(), "cut")).thenSucceed();
    }
}
