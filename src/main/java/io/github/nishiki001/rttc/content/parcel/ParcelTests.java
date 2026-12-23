package io.github.nishiki001.rttc.content.parcel;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ParcelTests {
    private static final BlockPos PLACE = new BlockPos(3, 2, 3);

    private ParcelTests() {}

    /** The first one comes by itself. Too much isn't taken, and the pay is only paid once. */
    @GameTest(template = "empty")
    public static void parcelIsPaid(GameTestHelper h) {
        h.setBlock(PLACE, ModBlocks.PARCEL_OFFICE.get());
        ParcelOfficeBlockEntity office = h.getBlockEntity(PLACE);
        h.runAfterDelay(5, () -> {
            h.assertTrue(office.wanted() != null && office.missing() == ParcelOrder.of(office.wanted()).count(), "should want something");
            office.order(Items.BREAD, new ParcelOrder(10, 3));
            var player = h.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BREAD, 4));
            h.useBlock(PLACE, player);
            h.assertTrue(player.getMainHandItem().isEmpty() && office.missing() == 6, "4 of them by hand");
            h.assertTrue(office.items.insertItem(0, new ItemStack(Items.APPLE), false).getCount() == 1 && office.items.extractItem(1, 64, false).isEmpty(), "nothing else, and no pay yet");
            h.assertTrue(office.items.insertItem(0, new ItemStack(Items.BREAD, 8), true).getCount() == 2 && office.missing() == 6, "only asks");
            h.assertTrue(office.items.insertItem(0, new ItemStack(Items.BREAD, 8), false).getCount() == 2 && office.wanted() == null, "full");
            h.useBlock(PLACE, player);
            h.useBlock(PLACE, player);
            h.assertTrue(player.getInventory().countItem(Items.EMERALD) == 3, "3 emeralds, not " + player.getInventory().countItem(Items.EMERALD));
            h.assertTrue(h.getLevel().getBlockTicks().hasScheduledTick(h.absolutePos(PLACE), ModBlocks.PARCEL_OFFICE.get()), "the next one is on its way");
            h.succeed();
        });
    }

    /** Nothing is lost when an order is refused or the block is broken. */
    @GameTest(template = "empty")
    public static void parcelComesBack(GameTestHelper h) {
        h.setBlock(PLACE, ModBlocks.PARCEL_OFFICE.get());
        ParcelOfficeBlockEntity office = h.getBlockEntity(PLACE);
        office.order(Items.BREAD, new ParcelOrder(200, 70));
        office.items.insertItem(0, new ItemStack(Items.BREAD, 99), false);
        office.refuse();
        h.assertItemEntityCountIs(Items.BREAD, PLACE, 4, 99);
        h.assertTrue(office.wanted() == null, "waits");
        office.order(Items.BREAD, new ParcelOrder(1, 70));
        office.items.insertItem(0, new ItemStack(Items.BREAD), false);
        h.setBlock(PLACE, Blocks.AIR);
        h.assertItemEntityCountIs(Items.EMERALD, PLACE, 4, 70);
        h.killAllEntities();
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void ordersFitTheOffice(GameTestHelper h) {
        var orders = BuiltInRegistries.ITEM.getDataMap(ParcelOrder.MAP);
        h.assertTrue(orders.size() >= 20, "should have orders");
        orders.forEach((item, order) -> h.assertTrue(BuiltInRegistries.ITEM.containsKey(item.location()) && order.count() <= 64, "odd order: " + item));
        h.succeed();
    }
}
