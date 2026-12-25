package io.github.nishiki001.rttc.content.freezer;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.content.oil.FluidGeneratorBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class MelterTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);

    private static void run(GameTestHelper h, MelterBlockEntity melter, int seconds) {
        for (int i = 0; i < seconds; i++) {
            melter.energy.set(melter.energy.capacity());
            melter.second(h.getLevel());
        }
    }

    /** Ice is quick and stone takes long, two liquids don't mix, and a tank beside it gets what is done. */
    @GameTest(template = "empty")
    public static void melterMelts(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.MELTER.get());
        MelterBlockEntity melter = h.getBlockEntity(AT);
        h.assertTrue(melter.in.insertItem(0, new ItemStack(Items.DIRT), true).getCount() == 1, "dirt doesn't melt");
        melter.in.setStackInSlot(0, new ItemStack(Items.ICE, 2));
        run(h, melter, MelterBlockEntity.ICE_SECONDS);
        FluidStack out = melter.outlet.getFluidInTank(0);
        h.assertTrue(out.is(Fluids.WATER) && out.getAmount() == 1000 && melter.in.stack().getCount() == 1, "a bucket of water: " + out);
        melter.in.setStackInSlot(0, new ItemStack(Items.COBBLESTONE, 2));
        run(h, melter, MelterBlockEntity.LAVA_SECONDS);
        h.assertTrue(melter.outlet.getFluidInTank(0).getAmount() == 1000 && melter.in.stack().getCount() == 2, "waits until the water is gone");
        h.setBlock(AT.east(), ModBlocks.TANKS.get(TankMaterial.GLASS).get());
        melter.second(h.getLevel());
        h.setBlock(AT.east(), Blocks.AIR);
        run(h, melter, MelterBlockEntity.LAVA_SECONDS - 2); // the first was the one in which the water went
        h.assertTrue(melter.outlet.getFluidInTank(0).isEmpty(), "not yet");
        run(h, melter, 1);
        h.assertTrue(melter.outlet.getFluidInTank(0).is(Fluids.LAVA) && melter.in.stack().getCount() == 1, "lava");
        melter.energy.set(0);
        melter.second(h.getLevel());
        h.assertTrue(melter.energy.energy() == 0 && melter.in.stack().getCount() == 1, "not without power");
        h.succeed();
    }

    /** Nobody runs a lava generator on its own lava, and nothing that comes out of the freezer is worth more than before. */
    @GameTest(template = "empty")
    public static void lavaCostsMoreThanItGives(GameTestHelper h) {
        double gives = FluidGeneratorBlock.Kind.LAVA.watts * FluidGeneratorBlock.Kind.LAVA.ticks(new FluidStack(Fluids.LAVA, 1)) / 20.0 * 1000;
        BuiltInRegistries.ITEM.forEach(item -> {
            Melting melting = Melting.of(new ItemStack(item));
            if (melting != null && melting.fluid() == Fluids.LAVA) {
                double costs = (double) MelterBlockEntity.WATTS * melting.seconds() * 1000 / melting.amount();
                h.assertTrue(costs >= 2 * gives, item + " costs " + costs + ", gives " + gives);
            }
        });
        h.succeed();
    }
}
