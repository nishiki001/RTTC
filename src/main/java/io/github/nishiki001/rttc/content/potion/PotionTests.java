package io.github.nishiki001.rttc.content.potion;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModPotions;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemHandlerHelper;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class PotionTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);

    private static BrewingVatBlockEntity vat(GameTestHelper h, Item... recipe) {
        h.setBlock(AT, ModBlocks.BREWING_VAT.get());
        BrewingVatBlockEntity vat = h.getBlockEntity(AT);
        for (int i = 0; i < recipe.length; i++) {
            vat.wanted.setStackInSlot(i, new ItemStack(recipe[i]));
        }
        return vat;
    }

    private static void work(GameTestHelper h, BrewingVatBlockEntity vat, int seconds) {
        for (int i = 0; i < seconds; i++) {
            vat.energy.set(2 * BrewingVatBlockEntity.WATTS);
            vat.second(h.getLevel());
        }
    }

    private static boolean makes(BrewingVatBlockEntity vat, Holder<Potion> potion) {
        return vat.recipe() != null && vat.recipe().is(potion);
    }

    /** By the brewing stand's rules, in order, and nothing that only changes the bottle. */
    @GameTest(template = "empty")
    public static void vatKnowsRecipes(GameTestHelper h) {
        h.assertTrue(makes(vat(h, Items.NETHER_WART, Items.SUGAR, Items.GLOWSTONE_DUST), Potions.STRONG_SWIFTNESS), "swiftness II");
        BrewingVatBlockEntity vat = h.getBlockEntity(AT);
        vat.wanted.setStackInSlot(3, new ItemStack(Items.FERMENTED_SPIDER_EYE));
        h.assertTrue(vat.recipe() == null, "there is no way on from swiftness II");
        vat.wanted.setStackInSlot(2, ItemStack.EMPTY);
        h.assertTrue(makes(vat, Potions.SLOWNESS), "an empty picture doesn't matter");
        vat.wanted.setStackInSlot(3, new ItemStack(Items.GUNPOWDER));
        h.assertTrue(vat.recipe() == null, "no splash potions in a tank");
        vat.wanted.setStackInSlot(0, new ItemStack(Items.SUGAR));
        h.assertTrue(vat.recipe() == null, "the order matters");
        h.succeed();
    }

    /** A bucket for one of each, bottles and arrows out of it, and nothing twice. */
    @GameTest(template = "empty")
    public static void vatBrewsAndFills(GameTestHelper h) {
        BrewingVatBlockEntity vat = vat(h, Items.NETHER_WART, Items.SUGAR);
        IFluidHandler back = vat.tank(Direction.UP), side = vat.tank(vat.getBlockState().getValue(FacingElectricBlock.FACING).getClockWise());
        h.assertTrue(back.fill(new FluidStack(Fluids.WATER, 1500), IFluidHandler.FluidAction.EXECUTE) == 1500 && side.fill(new FluidStack(Fluids.WATER, 100), IFluidHandler.FluidAction.EXECUTE) == 0, "water at the top, not at the side");
        h.assertTrue(vat.items.insertItem(0, new ItemStack(Items.SUGAR), true).getCount() == 1, "sugar is the second");
        for (Item item : List.of(Items.SUGAR, Items.NETHER_WART)) {
            h.assertTrue(ItemHandlerHelper.insertItem(vat.items, new ItemStack(item, 3), false).isEmpty(), "takes " + item);
        }
        vat.second(h.getLevel());
        int needs = 2 * BrewingVatBlockEntity.SECONDS;
        h.assertTrue(vat.potion.isEmpty(), "nothing without power");
        work(h, vat, needs - 1);
        h.assertTrue(vat.potion.isEmpty(), "not done yet");
        work(h, vat, 1 + 2 * needs);
        h.assertTrue(vat.potion.getFluidAmount() == 1000 && vat.water.getFluidAmount() == 500 && vat.ingredients[0].stack().getCount() == 2 && vat.ingredients[1].stack().getCount() == 2, "one bucket, there isn't water for more");
        h.assertTrue(ItemHandlerHelper.insertItem(vat.items, new ItemStack(Items.GLASS_BOTTLE, 2), false).isEmpty(), "takes bottles");
        work(h, vat, 4);
        ItemHandlerHelper.insertItem(vat.items, new ItemStack(Items.ARROW, 20), false);
        work(h, vat, 4);
        ItemStack arrows = vat.out.getStackInSlot(2);
        h.assertTrue(vat.out.getStackInSlot(0).is(Items.POTION) && vat.out.getStackInSlot(1).get(DataComponents.POTION_CONTENTS).is(Potions.SWIFTNESS), "two bottles");
        h.assertTrue(arrows.is(Items.TIPPED_ARROW) && arrows.getCount() == 16 && arrows.get(DataComponents.POTION_CONTENTS).is(Potions.SWIFTNESS), "and the rest is enough for 16 arrows, made " + arrows);
        h.assertTrue(vat.potion.isEmpty() && vat.vessels.stack().getCount() == 4, "nothing left over");
        BlockEntity again = BlockEntity.loadStatic(vat.getBlockPos(), vat.getBlockState(), vat.saveWithFullMetadata(h.getLevel().registryAccess()), h.getLevel().registryAccess());
        h.assertTrue(again instanceof BrewingVatBlockEntity saved && saved.ingredients[1].stack().getCount() == 2 && saved.wanted.getStackInSlot(1).is(Items.SUGAR), "keeps them");
        h.getLevel().destroyBlock(h.absolutePos(AT), true);
        h.assertItemEntityCountIs(Items.SUGAR, AT, 3, 2);
        h.assertItemEntityCountIs(Items.NETHER_WART, AT, 3, 2);
        h.succeed();
    }

    /** Out at the side, never into the tank with another one. */
    @GameTest(template = "empty")
    public static void vatFeedsVaporizer(GameTestHelper h) {
        BrewingVatBlockEntity vat = vat(h, Items.NETHER_WART, Items.SUGAR);
        BlockPos beside = AT.relative(vat.getBlockState().getValue(FacingElectricBlock.FACING).getClockWise());
        h.setBlock(beside, ModBlocks.VAPORIZER.get());
        VaporizerBlockEntity vaporizer = h.getBlockEntity(beside);
        IFluidHandler side = vat.tank(vat.getBlockState().getValue(FacingElectricBlock.FACING).getClockWise());
        vat.potion.setFluid(PotionFluid.of(new PotionContents(Potions.HEALING), 500));
        TankAccess.move(side, vaporizer.tank, 1000, false);
        h.assertTrue(vaporizer.tank.isEmpty() && vat.potion.getFluidAmount() == 500, "nothing that heals at once");
        vat.potion.setFluid(PotionFluid.of(new PotionContents(Potions.SWIFTNESS), 500));
        vat.second(h.getLevel());
        h.assertTrue(vaporizer.tank.isEmpty(), "nothing goes over by itself");
        TankAccess.move(side, vaporizer.tank, 1000, false);
        h.assertTrue(vaporizer.tank.getFluidAmount() == 500 && vat.potion.isEmpty(), "swiftness goes over");
        vat.potion.setFluid(PotionFluid.of(new PotionContents(Potions.STRONG_SWIFTNESS), 500));
        TankAccess.move(side, vaporizer.tank, 1000, false);
        h.assertTrue(vaporizer.tank.getFluidAmount() == 500 && vat.potion.getFluidAmount() == 500, "and isn't mixed");
        h.succeed();
    }

    /** Only who is meant, for the price of drinking it. */
    @GameTest(template = "empty", batch = "vaporizer")
    public static void vaporizerGivesEffects(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.VAPORIZER.get());
        VaporizerBlockEntity vaporizer = h.getBlockEntity(AT);
        Zombie zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 2, 1));
        Pig pig = h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(5, 2, 1));
        PotionContents slowness = new PotionContents(Potions.STRONG_SLOWNESS);
        int price = VaporizerBlockEntity.price(slowness);
        h.assertTrue(price == 63, "20 seconds a bottle, so a quarter of it, is " + price);
        vaporizer.tank.setFluid(PotionFluid.of(slowness, 1000));
        vaporizer.change();
        vaporizer.change();
        vaporizer.energy.set(10 * VaporizerBlockEntity.WATTS);
        vaporizer.second(h.getLevel(), true);
        h.assertTrue(zombie.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && zombie.getEffect(MobEffects.MOVEMENT_SLOWDOWN).getAmplifier() == 3 && !pig.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "only the monster");
        h.assertTrue(vaporizer.tank.getFluidAmount() == 1000 - price, "for one");
        for (int i = 1; i < VaporizerBlockEntity.EVERY; i++) {
            vaporizer.second(h.getLevel(), true);
        }
        h.assertTrue(vaporizer.tank.getFluidAmount() == 1000 - price, "once in five seconds");
        vaporizer.change();
        vaporizer.second(h.getLevel(), true);
        h.assertTrue(pig.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && vaporizer.tank.getFluidAmount() == 1000 - 3 * price, "now everybody");
        h.setBlock(AT.above(), Blocks.REDSTONE_BLOCK);
        double before = vaporizer.energy.energy();
        vaporizer.second(h.getLevel(), true);
        h.assertTrue(vaporizer.energy.energy() == before, "stopped by redstone");
        h.succeed();
    }

    /** Only on mycelium, where it spreads, and it makes the potion that nothing else makes, also in the vat. */
    @GameTest(template = "empty")
    public static void glowcapSpreadsAndBrewsHaste(GameTestHelper h) {
        BlockPos.betweenClosed(1, 1, 1, 5, 1, 5).forEach(pos -> h.setBlock(pos, Blocks.MYCELIUM));
        BlockPos middle = new BlockPos(3, 2, 3);
        BlockState cap = ModBlocks.GLOWCAP.get().defaultBlockState();
        h.setBlock(middle, cap);
        h.setBlock(1, 1, 1, Blocks.STONE);
        h.assertTrue(!cap.canSurvive(h.getLevel(), h.absolutePos(new BlockPos(1, 2, 1))) && cap.canSurvive(h.getLevel(), h.absolutePos(new BlockPos(2, 2, 1))), "only on mycelium");
        for (int i = 0; i < 3000; i++) {
            cap.randomTick(h.getLevel(), h.absolutePos(middle), h.getLevel().random);
        }
        long caps = BlockPos.betweenClosedStream(1, 2, 1, 5, 2, 5).filter(pos -> h.getBlockState(pos).is(ModBlocks.GLOWCAP)).count();
        h.assertTrue(caps == 5, "five close together, not " + caps);
        PotionBrewing brewing = h.getLevel().potionBrewing();
        ItemStack haste = brewing.mix(ModItems.GLOWCAP.toStack(), PotionContents.createItemStack(Items.POTION, Potions.AWKWARD));
        h.assertTrue(haste.get(DataComponents.POTION_CONTENTS).is(ModPotions.HASTE), "haste");
        h.assertTrue(brewing.mix(new ItemStack(Items.REDSTONE), haste).get(DataComponents.POTION_CONTENTS).is(ModPotions.LONG_HASTE)
                && brewing.mix(new ItemStack(Items.GLOWSTONE_DUST), haste).get(DataComponents.POTION_CONTENTS).is(ModPotions.STRONG_HASTE), "longer or stronger");
        h.succeed();
    }
}
