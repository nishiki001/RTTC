package io.github.nishiki001.rttc.content.trade;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemHandlerHelper;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class TradingPostTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);

    private static TradingPostBlockEntity post(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.TRADING_POST.get());
        TradingPostBlockEntity post = h.getBlockEntity(AT);
        post.energy.set(2000);
        return post;
    }

    private static MerchantOffer offer(ItemLike cost, int count, ItemStack goods, int uses) {
        return new MerchantOffer(new ItemCost(cost, count), goods, uses, 2, 0);
    }

    private static Villager villager(GameTestHelper h, MerchantOffer... offers) {
        Villager villager = h.spawnWithNoFreeWill(EntityType.VILLAGER, AT.east(2));
        MerchantOffers all = new MerchantOffers();
        all.addAll(List.of(offers));
        villager.setVillagerData(villager.getVillagerData().setProfession(VillagerProfession.FARMER));
        villager.setOffers(all);
        return villager;
    }

    private static boolean says(TradingPostBlockEntity post, String what) {
        return post.describe().getContents() instanceof TranslatableContents text && text.getKey().equals("message.rttc.trading_post." + what);
    }

    /** It takes only what they ask for, pays, and they learn from it until they have no more. */
    @GameTest(template = "empty", batch = "trading_post")
    public static void postSellsWheat(GameTestHelper h) {
        TradingPostBlockEntity post = post(h);
        Villager villager = villager(h, offer(Items.WHEAT, 20, new ItemStack(Items.EMERALD), 2), offer(Items.EMERALD, 1, new ItemStack(Items.BREAD, 6), 16));
        ItemStack wheat = new ItemStack(Items.WHEAT, 64);
        h.assertTrue(ItemHandlerHelper.insertItem(post.items, wheat, false).getCount() == 64, "nothing before one knows what for");
        post.wanted.setStackInSlot(0, new ItemStack(Items.EMERALD));
        post.second(h.getLevel());
        h.assertTrue(says(post, "no_payment"), "needs wheat");
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        h.useBlock(AT, player);
        h.assertTrue(player.getMainHandItem().is(Items.WATER_BUCKET), "no use for a bucket");
        h.assertTrue(ItemHandlerHelper.insertItem(post.items, new ItemStack(Items.BREAD), false).getCount() == 1, "bread is no payment");
        for (int i = 0; i < 3; i++) {
            h.assertTrue(ItemHandlerHelper.insertItem(post.items, wheat, false).getCount() == (i < 2 ? 0 : 64), "two slots of the same");
        }
        int xp = villager.getVillagerXp();
        post.second(h.getLevel());
        h.assertTrue(says(post, "trading") && post.out.getStackInSlot(0).is(Items.EMERALD) && post.payments[0].stack().getCount() == 44 && villager.getVillagerXp() == xp + 2 && !villager.isTrading(), "one trade");
        post.second(h.getLevel());
        post.second(h.getLevel());
        h.assertTrue(says(post, "sold_out") && post.out.getStackInSlot(0).getCount() == 2 && post.payments[0].stack().getCount() == 24 && post.energy.energy() == 2000 - 2 * TradingPostBlockEntity.WATTS, "then no more");
        h.succeed();
    }

    /** The price may lie in two slots and be two things. Nothing is lost when something is missing. */
    @GameTest(template = "empty", batch = "trading_post")
    public static void postPaysExactly(GameTestHelper h) {
        TradingPostBlockEntity post = post(h);
        MerchantOffer axe = new MerchantOffer(new ItemCost(Items.EMERALD, 40), Optional.of(new ItemCost(Items.BOOK)), new ItemStack(Items.IRON_AXE), 16, 1, 0);
        Villager villager = villager(h, axe);
        post.wanted.setStackInSlot(2, new ItemStack(Items.IRON_AXE));
        post.payments[0].setStackInSlot(0, new ItemStack(Items.EMERALD, 30));
        post.payments[3].setStackInSlot(0, new ItemStack(Items.EMERALD, 30));
        post.second(h.getLevel());
        h.assertTrue(says(post, "no_payment") && post.payments[0].stack().getCount() == 30, "no book");
        post.payments[1].setStackInSlot(0, new ItemStack(Items.BOOK));
        for (int slot = 0; slot < TradingPostBlockEntity.OUTPUTS; slot++) {
            post.out.setStackInSlot(slot, new ItemStack(Items.STONE));
        }
        post.second(h.getLevel());
        h.assertTrue(says(post, "full") && !post.payments[1].stack().isEmpty(), "no room");
        post.out.setStackInSlot(4, ItemStack.EMPTY);
        villager.setPos(villager.position().add(12, 0, 0));
        post.second(h.getLevel());
        h.assertTrue(says(post, "nobody"), "too far away");
        villager.setPos(villager.position().add(-12, 0, 0));
        h.setBlock(AT.west(), Blocks.REDSTONE_BLOCK);
        post.second(h.getLevel());
        h.assertTrue(says(post, "stopped"), "a signal");
        h.setBlock(AT.west(), Blocks.AIR);
        post.energy.set(10);
        post.second(h.getLevel());
        h.assertTrue(says(post, "no_power") && post.payments[0].stack().getCount() == 30, "no power");
        post.energy.set(2000);
        post.second(h.getLevel());
        h.assertTrue(post.out.getStackInSlot(4).is(Items.IRON_AXE) && post.payments[0].stack().isEmpty() && post.payments[1].stack().isEmpty() && post.payments[3].stack().getCount() == 20, "40 emeralds and the book");
        h.succeed();
    }

    /** Not every enchanted book, only the one in the picture. */
    @GameTest(template = "empty", batch = "trading_post")
    public static void postKnowsItsBooks(GameTestHelper h) {
        TradingPostBlockEntity post = post(h);
        var enchantments = h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        ItemStack mending = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantments.getOrThrow(Enchantments.MENDING), 1));
        ItemStack thorns = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantments.getOrThrow(Enchantments.THORNS), 1));
        villager(h, offer(Items.EMERALD, 5, thorns, 16), offer(Items.EMERALD, 5, mending, 16));
        post.wanted.setStackInSlot(0, mending);
        post.payments[0].setStackInSlot(0, new ItemStack(Items.EMERALD, 5));
        post.second(h.getLevel());
        h.assertTrue(ItemStack.isSameItemSameComponents(post.out.getStackInSlot(0), mending), "has " + post.out.getStackInSlot(0));
        h.succeed();
    }

    private static Piglin piglin(GameTestHelper h, BlockPos at) {
        Piglin piglin = h.spawn(EntityType.PIGLIN, at);
        piglin.setImmuneToZombification(true);
        piglin.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        return piglin;
    }

    private static int goods(TradingPostBlockEntity post) {
        return (int) IntStream.range(0, TradingPostBlockEntity.OUTPUTS).filter(slot -> !post.out.getStackInSlot(slot).isEmpty()).count();
    }

    /** Grown piglins only, each its own gold, and all of what they give ends up in the post. */
    @GameTest(template = "empty", batch = "trading_post", timeoutTicks = 400)
    public static void postBartersWithPiglins(GameTestHelper h) {
        TradingPostBlockEntity post = post(h);
        post.wanted.setStackInSlot(0, new ItemStack(Items.GOLD_INGOT));
        post.second(h.getLevel());
        h.assertTrue(says(post, "no_piglins"), "nobody there");
        Piglin first = piglin(h, AT.east(2)), second = piglin(h, AT.west(2)), child = piglin(h, AT.south(2));
        child.setBaby(true);
        post.second(h.getLevel());
        h.assertTrue(says(post, "no_gold"), "no gold");
        h.assertTrue(ItemHandlerHelper.insertItem(post.items, new ItemStack(Items.GOLD_INGOT, 2), false).isEmpty(), "takes gold");
        post.second(h.getLevel());
        h.assertTrue(first.getOffhandItem().is(Items.GOLD_INGOT) && second.getOffhandItem().is(Items.GOLD_INGOT) && child.getOffhandItem().isEmpty(), "both look at their gold");
        h.assertTrue(post.payments[0].stack().isEmpty() && goods(post) == 0 && says(post, "bartering"), "it takes a while");
        h.startSequence().thenWaitUntil(() -> h.assertTrue(first.getOffhandItem().isEmpty() && second.getOffhandItem().isEmpty(), "done")).thenExecute(() -> {
            h.assertTrue(goods(post) > 0, "goods in the post");
            h.assertItemEntityNotPresent(Items.GOLD_INGOT, AT, 8);
            h.assertTrue(h.getEntities(EntityType.ITEM, AT, 8).isEmpty(), "nothing on the ground");
        }).thenSucceed();
    }

    /** Without the post the piglin goes on by itself, as if a player had given it the gold. A full post gives none away. */
    @GameTest(template = "empty", batch = "trading_post", timeoutTicks = 400)
    public static void barterSurvivesThePost(GameTestHelper h) {
        TradingPostBlockEntity post = post(h);
        post.wanted.setStackInSlot(0, new ItemStack(Items.GOLD_INGOT));
        post.second(h.getLevel());
        Piglin piglin = piglin(h, AT.east(2));
        ItemHandlerHelper.insertItem(post.items, new ItemStack(Items.GOLD_INGOT), false);
        for (int slot = 0; slot < TradingPostBlockEntity.OUTPUTS; slot++) {
            post.out.setStackInSlot(slot, new ItemStack(Items.DIRT));
        }
        post.second(h.getLevel());
        h.assertTrue(says(post, "full") && piglin.getOffhandItem().isEmpty(), "full");
        for (int slot = 0; slot < TradingPostBlockEntity.OUTPUTS; slot++) {
            post.out.setStackInSlot(slot, ItemStack.EMPTY);
        }
        post.second(h.getLevel());
        h.assertTrue(piglin.getOffhandItem().is(Items.GOLD_INGOT), "has the gold");
        h.setBlock(AT, Blocks.AIR);
        h.succeedWhen(() -> h.assertTrue(piglin.getOffhandItem().isEmpty() && !h.getEntities(EntityType.ITEM, AT, 12).isEmpty(), "throws its goods"));
    }
}
