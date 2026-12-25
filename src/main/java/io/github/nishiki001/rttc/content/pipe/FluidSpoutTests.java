package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.fluid.TankBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemHandlerHelper;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class FluidSpoutTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);

    private FluidSpoutTests() {}

    private static FluidSpoutBlockEntity spout(GameTestHelper h, Fluid fluid, int amount) {
        h.setBlock(AT, ModBlocks.FLUID_SPOUT.get());
        FluidSpoutBlockEntity spout = h.getBlockEntity(AT);
        spout.tank.fill(new FluidStack(fluid, amount), IFluidHandler.FluidAction.EXECUTE);
        return spout;
    }

    private static ItemStack put(FluidSpoutBlockEntity spout, ItemStack stack) {
        return ItemHandlerHelper.insertItem(spout.items, stack, false);
    }

    private static boolean has(FluidSpoutBlockEntity spout, int slot, ItemLike item, int count) {
        ItemStack there = spout.out.getStackInSlot(slot);
        return there.is(item.asItem()) && there.getCount() == count;
    }

    /** Buckets and bottles one by one, and no less than a whole one. */
    @GameTest(template = "empty")
    public static void spoutFills(GameTestHelper h) {
        FluidSpoutBlockEntity spout = spout(h, Fluids.WATER, 2500);
        ServerLevel level = h.getLevel();
        h.assertTrue(put(spout, new ItemStack(Items.STICK)).getCount() == 1, "no use for a stick");
        h.assertTrue(put(spout, new ItemStack(Items.BUCKET, 3)).isEmpty(), "takes buckets");
        for (int i = 0; i < 4; i++) {
            spout.work(level);
        }
        h.assertTrue(has(spout, 0, Items.WATER_BUCKET, 1) && has(spout, 1, Items.WATER_BUCKET, 1) && spout.out.getStackInSlot(2).isEmpty(), "two buckets");
        h.assertTrue(spout.input.stack().getCount() == 1 && spout.tank.getFluidAmount() == 500, "half a bucket isn't enough");
        spout.input.takeAll();
        put(spout, new ItemStack(Items.GLASS_BOTTLE, 3));
        spout.work(level);
        h.assertTrue(has(spout, 2, Items.POTION, 1) && spout.out.getStackInSlot(2).get(DataComponents.POTION_CONTENTS).is(Potions.WATER) && spout.tank.getFluidAmount() == 250, "a bottle of water");
        spout.work(level);
        h.assertTrue(spout.input.stack().getCount() == 2 && spout.tank.getFluidAmount() == 250, "no room, nothing lost");
        h.succeed();
    }

    /** What a crafting recipe does with a full bucket and 8 things around it. */
    @GameTest(template = "empty")
    public static void spoutPours(GameTestHelper h) {
        FluidSpoutBlockEntity spout = spout(h, ModFluids.TAR.source.get(), 1500);
        put(spout, new ItemStack(Items.GRAVEL, 20));
        spout.work(h.getLevel());
        spout.work(h.getLevel());
        h.assertTrue(has(spout, 0, ModBlocks.ASPHALT, 8) && spout.input.stack().getCount() == 12 && spout.tank.getFluidAmount() == 500, "8 asphalt for a bucket");
        spout = spout(h, Fluids.EMPTY, 0);
        h.setBlock(AT, Blocks.AIR);
        spout = spout(h, ModFluids.CREOSOTE.source.get(), 1000);
        put(spout, new ItemStack(Items.BIRCH_PLANKS, 8));
        spout.work(h.getLevel());
        h.assertTrue(has(spout, 0, ModBlocks.TREATED_PLANKS, 8) && spout.input.stack().isEmpty() && spout.tank.isEmpty(), "any planks");
        h.succeed();
    }

    /** The other way round, into the pipes around it. While it does that, nothing gets in from there. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void spoutEmpties(GameTestHelper h) {
        h.setBlock(AT.east(), ModBlocks.TANKS.get(TankMaterial.GLASS).get());
        FluidSpoutBlockEntity spout = spout(h, Fluids.EMPTY, 0);
        TankBlockEntity tank = h.getBlockEntity(AT.east());
        spout.change();
        h.assertTrue(spout.tank().fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.SIMULATE) == 0, "nothing gets in");
        put(spout, new ItemStack(Items.LAVA_BUCKET));
        h.succeedWhen(() -> h.assertTrue(tank.tank.getFluidAmount() == 1000 && has(spout, 0, Items.BUCKET, 1) && spout.tank.isEmpty(), "in the tank, and an empty bucket"));
    }

    /** A tool's tank fills up, however often it takes. A full one just goes through. */
    @GameTest(template = "empty")
    public static void spoutFillsTools(GameTestHelper h) {
        FluidSpoutBlockEntity spout = spout(h, ModFluids.DIESEL.source.get(), 4000);
        ItemStack tool = ModItems.FLAMETHROWER.toStack();
        int holds = tool.getCapability(Capabilities.FluidHandler.ITEM).getTankCapacity(0);
        h.assertTrue(put(spout, tool).isEmpty(), "takes it");
        for (int i = 0; i < 20 && spout.out.getStackInSlot(0).isEmpty(); i++) {
            spout.work(h.getLevel());
            spout.tank.fill(new FluidStack(ModFluids.DIESEL.source.get(), 4000), IFluidHandler.FluidAction.EXECUTE);
        }
        ItemStack full = spout.out.getStackInSlot(0).copy();
        h.assertTrue(full.is(ModItems.FLAMETHROWER) && full.getCapability(Capabilities.FluidHandler.ITEM).getFluidInTank(0).getAmount() == holds, "full");
        put(spout, full);
        spout.work(h.getLevel());
        h.assertTrue(spout.input.stack().isEmpty() && spout.out.getStackInSlot(1).is(ModItems.FLAMETHROWER), "goes through");
        h.succeed();
    }
}
