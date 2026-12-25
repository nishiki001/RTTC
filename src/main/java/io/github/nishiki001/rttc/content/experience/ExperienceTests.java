package io.github.nishiki001.rttc.content.experience;

import io.github.nishiki001.rttc.registry.ModFluids;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.item.ItemEntity;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ExperienceTests {
    private static final BlockPos PLACE = new BlockPos(3, 2, 3);

    private ExperienceTests() {}

    private static ExperienceDrainBlockEntity drain(GameTestHelper h) {
        h.setBlock(PLACE, ModBlocks.EXPERIENCE_DRAIN.get());
        return h.getBlockEntity(PLACE);
    }

    /** All the way down from level 33 and up again, over all three of vanilla's formulas, without a point lost or won. */
    @GameTest(template = "empty")
    public static void levelsGoInAndOut(GameTestHelper h) {
        ExperienceDrainBlockEntity drain = drain(h);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.giveExperiencePoints(1758); // level 33 begins at 1758: 4.5 * 33 * 33 - 162.5 * 33 + 2220
        h.assertTrue(player.experienceLevel == 33 && Experience.points(player) == 1758, "level " + player.experienceLevel + ", points " + Experience.points(player));
        player.giveExperiencePoints(20);
        for (int i = 0; i < 40; i++) {
            drain.take(player);
            h.assertTrue(Experience.points(player) + drain.tank.getFluidAmount() / Experience.POINT == 1778, "lost some at level " + player.experienceLevel);
        }
        h.assertTrue(player.experienceLevel == 0 && Experience.points(player) == 0, "all of it");
        for (int i = 0; i < 40; i++) {
            drain.give(player);
            h.assertTrue(Experience.points(player) + drain.tank.getFluidAmount() / Experience.POINT == 1778, "lost some on the way back, at level " + player.experienceLevel);
        }
        h.assertTrue(player.experienceLevel == 33 && drain.tank.isEmpty(), "all of it is back");
        h.succeed();
    }

    /** An orb that falls on it, and a bottle; the second one finds too little. */
    @GameTest(template = "empty")
    public static void orbsFillBottles(GameTestHelper h) {
        ExperienceDrainBlockEntity drain = drain(h);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(h.absoluteVec(new Vec3(3.5, 20, 3.5))); // orbs fly to whoever is near
        Vec3 above = h.absoluteVec(new Vec3(3.5, 3.5, 3.5));
        ExperienceOrb orb = new ExperienceOrb(h.getLevel(), above.x, above.y, above.z, 10);
        orb.setDeltaMovement(Vec3.ZERO);
        h.getLevel().addFreshEntity(orb);
        h.succeedWhen(() -> {
            h.assertTrue(orb.isRemoved() && drain.tank.getFluidAmount() == 10 * Experience.POINT, "should be in");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE, 2));
            h.useBlock(PLACE, player);
            h.useBlock(PLACE, player);
            h.assertTrue(player.getInventory().countItem(Items.EXPERIENCE_BOTTLE) == 1 && player.getInventory().countItem(Items.GLASS_BOTTLE) == 1 && drain.tank.getFluidAmount() == 2 * Experience.POINT, "one bottle");
        });
    }

    /** Somebody moves house with 40 levels in it. */
    @GameTest(template = "empty")
    public static void drainKeepsItsContents(GameTestHelper h) {
        h.setBlock(PLACE, ModBlocks.EXPERIENCE_DRAIN.get());
        ExperienceDrainBlockEntity drain = h.getBlockEntity(PLACE);
        drain.tank.fill(new FluidStack(ModFluids.EXPERIENCE.source, 5000), IFluidHandler.FluidAction.EXECUTE);
        h.getLevel().destroyBlock(h.absolutePos(PLACE), true);
        var item = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(PLACE)).inflate(2)).getFirst();
        ItemStack stack = item.getItem().copy();
        item.discard();
        h.setBlock(PLACE, ModBlocks.EXPERIENCE_DRAIN.get());
        ExperienceDrainBlockEntity again = h.getBlockEntity(PLACE);
        again.applyComponentsFromItemStack(stack);
        h.assertTrue(again.tank.getFluidAmount() == 5000, "should keep it, has " + again.tank.getFluidAmount());
        h.succeed();
    }

    private static EngraverBlockEntity engraver(GameTestHelper h, int points) {
        BlockPos pos = new BlockPos(3, 2, 3);
        h.setBlock(pos, ModBlocks.ENGRAVER.get());
        EngraverBlockEntity machine = h.getBlockEntity(pos);
        machine.tank.setFluid(new FluidStack(ModFluids.EXPERIENCE.source, points * Experience.POINT));
        return machine;
    }

    private static void work(GameTestHelper h, EngraverBlockEntity machine, int rounds) {
        for (int i = 0; i < rounds * EngraverBlockEntity.SECONDS; i++) {
            machine.energy.set(2 * EngraverBlockEntity.WATTS);
            machine.second(h.getLevel());
        }
    }

    private static List<ItemStack> made(EngraverBlockEntity machine) {
        return IntStream.range(0, EngraverBlockEntity.OUTPUTS).mapToObj(machine.out::getStackInSlot).filter(stack -> !stack.isEmpty()).toList();
    }

    private static Holder<Enchantment> enchantment(GameTestHelper h, ResourceKey<Enchantment> key) {
        return h.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(key);
    }

    /** One book out of a stack for three lapis, and no more than the experience lasts. */
    @GameTest(template = "empty")
    public static void engraverEnchants(GameTestHelper h) {
        EngraverBlockEntity machine = engraver(h, 2 * EngraverBlockEntity.ENGRAVE - 1);
        h.assertTrue(machine.items.insertItem(0, new ItemStack(Items.DIRT), false).getCount() == 1 && machine.items.insertItem(1, new ItemStack(Items.BOOK), false).getCount() == 1, "no dirt, and lapis beside it");
        h.assertTrue(machine.items.insertItem(0, new ItemStack(Items.BOOK, 5), false).isEmpty() && machine.items.insertItem(1, new ItemStack(Items.LAPIS_LAZULI, 7), false).isEmpty(), "books and lapis");
        machine.second(h.getLevel());
        h.assertTrue(machine.items.getStackInSlot(0).getCount() == 5 && made(machine).isEmpty(), "nothing without power");
        work(h, machine, 3);
        List<ItemStack> made = made(machine);
        h.assertTrue(made.size() == 1 && made.getFirst().is(Items.ENCHANTED_BOOK) && !EnchantmentHelper.getEnchantmentsForCrafting(made.getFirst()).isEmpty(), "one book, made " + made);
        h.assertTrue(machine.item.stack().getCount() == 4 && machine.supply.stack().getCount() == 4 && machine.tank.getFluidAmount() == (EngraverBlockEntity.ENGRAVE - 1) * Experience.POINT, "for its price");
        ItemStack pick = new ItemStack(Items.DIAMOND_PICKAXE);
        pick.setDamageValue(100);
        machine.item.setStackInSlot(0, pick);
        machine.tank.fill(new FluidStack(ModFluids.EXPERIENCE.source, 1000), IFluidHandler.FluidAction.EXECUTE);
        work(h, machine, 1);
        ItemStack better = made(machine).getLast();
        h.assertTrue(better.is(Items.DIAMOND_PICKAXE) && better.isEnchanted() && better.getDamageValue() == 100, "a pickaxe, as worn as before");
        h.assertFalse(machine.item.isItemValid(0, better), "not twice");
        h.succeed();
    }

    /** Each on a book of its own, with its level. The curse and the wear stay. */
    @GameTest(template = "empty")
    public static void engraverLiftsOff(GameTestHelper h) {
        EngraverBlockEntity machine = engraver(h, 2 * EngraverBlockEntity.LIFT);
        machine.change();
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        h.assertFalse(machine.item.isItemValid(0, sword), "nothing on it");
        sword.setDamageValue(50);
        sword.enchant(enchantment(h, Enchantments.SHARPNESS), 4);
        sword.enchant(enchantment(h, Enchantments.MENDING), 1);
        sword.enchant(enchantment(h, Enchantments.VANISHING_CURSE), 1);
        h.assertTrue(machine.items.insertItem(0, sword, false).isEmpty() && machine.items.insertItem(1, new ItemStack(Items.BOOK, 3), false).isEmpty(), "takes both");
        work(h, machine, 1);
        h.assertTrue(made(machine).size() == 1 && machine.item.stack().isEnchanted(), "one after the other");
        work(h, machine, 3);
        List<ItemStack> made = made(machine);
        h.assertTrue(made.size() == 3 && machine.item.stack().isEmpty() && machine.supply.stack().getCount() == 1 && machine.tank.isEmpty(), "two books and the sword, made " + made);
        h.assertTrue(made.stream().anyMatch(book -> EnchantmentHelper.getEnchantmentsForCrafting(book).getLevel(enchantment(h, Enchantments.SHARPNESS)) == 4)
                && made.stream().anyMatch(book -> EnchantmentHelper.getEnchantmentsForCrafting(book).getLevel(enchantment(h, Enchantments.MENDING)) == 1), "with their levels");
        ItemStack bare = made.getLast();
        h.assertTrue(bare.is(Items.IRON_SWORD) && bare.getDamageValue() == 50 && EnchantmentHelper.getEnchantmentsForCrafting(bare).keySet().equals(Set.of(enchantment(h, Enchantments.VANISHING_CURSE))), "only the curse is left");
        h.assertFalse(machine.item.isItemValid(0, made.getFirst()), "a book with one enchantment is done");
        ItemStack both = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment(h, Enchantments.UNBREAKING), 3));
        both.enchant(enchantment(h, Enchantments.EFFICIENCY), 5);
        h.assertTrue(machine.item.isItemValid(0, both), "one with two can be split");
        h.succeed();
    }

    /** Two of the same level make the next one, what doesn't go together stays off, and it never gets too expensive. A book that adds nothing is kept. */
    @GameTest(template = "empty")
    public static void engraverPutsBooksOn(GameTestHelper h) {
        EngraverBlockEntity machine = engraver(h, 5 * EngraverBlockEntity.BIND);
        machine.change();
        machine.change();
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.enchant(enchantment(h, Enchantments.SHARPNESS), 4);
        sword.set(DataComponents.REPAIR_COST, 1000);
        ItemStack book = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment(h, Enchantments.SHARPNESS), 4));
        book.enchant(enchantment(h, Enchantments.SMITE), 5);
        book.enchant(enchantment(h, Enchantments.FORTUNE), 3);
        book.enchant(enchantment(h, Enchantments.UNBREAKING), 3);
        book.enchant(enchantment(h, Enchantments.VANISHING_CURSE), 1);
        h.assertTrue(machine.items.insertItem(0, sword, false).isEmpty() && machine.items.insertItem(1, book, false).isEmpty(), "takes both");
        h.assertFalse(machine.supply.isItemValid(0, new ItemStack(Items.BOOK)), "an empty book is no use");
        work(h, machine, 1);
        ItemStack made = made(machine).getFirst();
        ItemEnchantments all = EnchantmentHelper.getEnchantmentsForCrafting(made);
        h.assertTrue(all.size() == 2 && all.getLevel(enchantment(h, Enchantments.SHARPNESS)) == 5 && all.getLevel(enchantment(h, Enchantments.UNBREAKING)) == 3, "has " + all);
        h.assertTrue(machine.tank.getFluidAmount() == EngraverBlockEntity.BIND * Experience.POINT && machine.supply.stack().isEmpty(), "four levels are paid, and the book is used up");
        ItemStack same = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment(h, Enchantments.SHARPNESS), 5));
        machine.item.setStackInSlot(0, made.copy());
        machine.supply.setStackInSlot(0, same);
        work(h, machine, 2);
        h.assertTrue(made(machine).size() == 1 && !machine.supply.stack().isEmpty(), "five is the most, so the book is kept");
        machine.item.setStackInSlot(0, EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment(h, Enchantments.PROTECTION), 1)));
        machine.supply.setStackInSlot(0, EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment(h, Enchantments.PROTECTION), 1)));
        work(h, machine, 1);
        h.assertTrue(EnchantmentHelper.getEnchantmentsForCrafting(made(machine).getLast()).getLevel(enchantment(h, Enchantments.PROTECTION)) == 2, "two books make a better one");
        h.succeed();
    }

    /** A point for two uses, no more than it takes, and the enchantments stay. */
    @GameTest(template = "empty")
    public static void engraverMends(GameTestHelper h) {
        EngraverBlockEntity machine = engraver(h, 200);
        machine.change();
        machine.change();
        machine.change();
        h.assertTrue(machine.items.insertItem(1, new ItemStack(Items.BOOK), false).getCount() == 1, "needs nothing but experience");
        ItemStack pick = new ItemStack(Items.IRON_PICKAXE);
        h.assertFalse(machine.item.isItemValid(0, pick), "as good as new");
        pick.enchant(enchantment(h, Enchantments.EFFICIENCY), 2);
        pick.setDamageValue(EngraverBlockEntity.MEND * EngraverBlockEntity.WEAR + 21);
        h.assertTrue(machine.items.insertItem(0, pick, false).isEmpty(), "takes it");
        work(h, machine, 1);
        h.assertTrue(machine.item.stack().getDamageValue() == 21 && made(machine).isEmpty(), "one round isn't enough");
        work(h, machine, 2);
        List<ItemStack> made = made(machine);
        h.assertTrue(made.size() == 1 && !made.getFirst().isDamaged() && made.getFirst().isEnchanted() && machine.item.stack().isEmpty(), "whole again, made " + made);
        h.assertTrue(machine.tank.getFluidAmount() == (100 - 11) * Experience.POINT, "only what it took");
        h.succeed();
    }
}
