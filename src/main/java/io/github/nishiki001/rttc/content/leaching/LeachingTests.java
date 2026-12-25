package io.github.nishiki001.rttc.content.leaching;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class LeachingTests {
    /** It faces north. The hatches are in the corners of its floor. */
    private static final BlockPos AT = new BlockPos(3, 1, 0), WATER = AT.east(), ITEMS = AT.offset(3, 0, LeachingPlantBlock.TO_MIDDLE);

    private LeachingTests() {}

    private static LeachingPlantBlockEntity build(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.LEACHING_PLANT.get());
        h.setBlock(AT.west(), ModBlocks.BANK_TERMINAL.get());
        h.setBlock(WATER, ModBlocks.FLUID_HATCH.get());
        h.setBlock(ITEMS, ModBlocks.ITEM_HATCH.get());
        return h.getBlockEntity(AT);
    }

    /** All it wants, up to what it takes. Counts what it got. */
    private static double[] power(GameTestHelper h, LeachingPlantBlockEntity plant) {
        double[] given = {0};
        h.onEachTick(() -> {
            double joules = Math.min(plant.energy.wanted(), LeachingPlantBlockEntity.WATTS / 20.0);
            plant.energy.add(joules);
            given[0] += joules;
        });
        return given;
    }

    /** Five ores, but acid for four. A second sulphur is enough for the fifth. */
    @GameTest(template = "empty", timeoutTicks = 500)
    public static void plantTriplesOre(GameTestHelper h) {
        LeachingPlantBlockEntity plant = build(h);
        IItemHandler hatch = plant.itemsBehind(h.absolutePos(ITEMS));
        ItemStack sulphur = new ItemStack(ModItems.SULPHUR.get()), ore = new ItemStack(Items.RAW_IRON, 5);
        h.assertTrue(hatch.insertItem(0, sulphur, false).getCount() == 1 && hatch.insertItem(1, ore, false).getCount() == 5, "each has its own slot");
        h.assertTrue(hatch.insertItem(0, new ItemStack(Items.COBBLESTONE), false).getCount() == 1, "takes no cobblestone");
        h.assertTrue(hatch.insertItem(0, ore, false).isEmpty() && hatch.insertItem(1, sulphur, false).isEmpty(), "takes ore and sulphur");
        h.assertTrue(plant.tankBehind(h.absolutePos(WATER)).fill(new FluidStack(Fluids.LAVA, 1000), FluidAction.EXECUTE) == 0, "takes no lava");
        h.assertTrue(plant.tankBehind(h.absolutePos(WATER)).fill(new FluidStack(Fluids.WATER, 2000), FluidAction.EXECUTE) == 2000, "takes water");
        double[] given = power(h, plant);
        h.startSequence().thenWaitUntil(() -> h.assertTrue(plant.items.getStackInSlot(2).getCount() == 12, "3 from each of 4 ores")).thenExecuteAfter(5, () -> {
            h.assertTrue(plant.acid() == 0 && plant.water.getFluidAmount() == 1000 && plant.energy.wanted() == 0, "out of acid, and it waits");
            h.assertTrue(plant.items.getStackInSlot(0).getCount() == 1, "one ore is left");
            double cost = 4 * LeachingPlantBlockEntity.ROUND;
            h.assertTrue(given[0] >= cost && given[0] <= cost + LeachingPlantBlockEntity.WATTS / 10.0, "cost " + given[0]);
            hatch.insertItem(1, sulphur, false);
        }).thenWaitUntil(() -> h.assertTrue(plant.items.getStackInSlot(0).isEmpty(), "the fifth")).thenExecute(() -> {
            h.assertTrue(plant.acid() == 1000 - LeachingPlantBlockEntity.DOSE, "and acid is left");
            ItemStack out = hatch.extractItem(2, 64, false);
            h.assertTrue(out.is(ModItems.CRUSHED_IRON) && out.getCount() == 15, "15 crushed iron, got " + out);
        }).thenSucceed();
    }

    /** Without room for all three it doesn't begin, and with a hole in its glass neither. */
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void plantHasItsLimits(GameTestHelper h) {
        LeachingPlantBlockEntity plant = build(h);
        for (int slot = LeachingPlantBlockEntity.OUT; slot < LeachingPlantBlockEntity.SLOTS; slot++) {
            plant.items.setStackInSlot(slot, new ItemStack(ModItems.CRUSHED_TIN.get(), slot == LeachingPlantBlockEntity.OUT ? 62 : 64));
        }
        plant.items.setStackInSlot(LeachingPlantBlockEntity.ORE, new ItemStack(ModItems.RAW_TIN.get()));
        plant.items.setStackInSlot(LeachingPlantBlockEntity.SULPHUR, new ItemStack(ModItems.SULPHUR.get(), 64));
        plant.water.fill(new FluidStack(Fluids.WATER, 16_000), FluidAction.EXECUTE);
        BlockPos glass = AT.above();
        h.setBlock(glass, Blocks.AIR);
        h.startSequence().thenExecuteAfter(3, () -> {
            h.assertTrue(plant.acid() == LeachingPlantBlockEntity.CAPACITY && plant.items.getStackInSlot(LeachingPlantBlockEntity.SULPHUR).getCount() == 48, "only as much acid as fits");
            h.assertTrue(plant.energy.wanted() == 0, "room for two, and it makes three");
            plant.items.extractItem(LeachingPlantBlockEntity.OUT, 1, false);
        }).thenExecuteAfter(2, () -> plant.energy.add(plant.energy.wanted())).thenExecuteAfter(110, () -> {
            h.assertTrue(!plant.items.getStackInSlot(LeachingPlantBlockEntity.ORE).isEmpty(), "there is a hole in it");
            h.setBlock(glass, Blocks.GLASS);
            power(h, plant);
        }).thenWaitUntil(() -> h.assertTrue(plant.items.getStackInSlot(LeachingPlantBlockEntity.OUT).getCount() == 64, "whole again")).thenSucceed();
    }

    /** There is sulphur in every part of the Nether. */
    @GameTest(template = "empty")
    public static void sulphurIsInTheNether(GameTestHelper h) {
        var nether = h.getLevel().getServer().getLevel(Level.NETHER);
        var features = h.getLevel().registryAccess().registryOrThrow(Registries.PLACED_FEATURE);
        var sulphur = features.getHolderOrThrow(ResourceKey.create(Registries.PLACED_FEATURE, RTTC.id("ore_sulphur")));
        for (var biome : nether.getChunkSource().getGenerator().getBiomeSource().possibleBiomes()) {
            h.assertTrue(biome.value().getGenerationSettings().hasFeature(sulphur.value()), "none in " + biome.getRegisteredName());
        }
        h.succeed();
    }
}
