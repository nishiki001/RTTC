package io.github.nishiki001.rttc.content.livestock;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class BaitPostTests {
    private static final BlockPos AT = new BlockPos(1, 2, 1), FAR = new BlockPos(6, 2, 6);

    private BaitPostTests() {}

    private static BaitPostBlockEntity post(GameTestHelper h, Item bait) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        h.setBlock(AT, ModBlocks.BAIT_POST.get());
        BaitPostBlockEntity post = h.getBlockEntity(AT);
        post.show(new ItemStack(bait));
        return post;
    }

    @GameTest(template = "empty", batch = "bait_cow", timeoutTicks = 400)
    public static void cowComesForWheat(GameTestHelper h) {
        post(h, Items.WHEAT);
        var cow = h.spawn(EntityType.COW, FAR);
        h.succeedWhen(() -> h.assertTrue(cow.distanceToSqr(Vec3.atBottomCenterOf(h.absolutePos(AT))) < 7, "should come"));
    }

    /** Only for those who like it, not with a signal, and nobody who is held back. */
    @GameTest(template = "empty", batch = "bait_who", timeoutTicks = 200)
    public static void baitCallsTheRightOnes(GameTestHelper h) {
        BaitPostBlockEntity post = post(h, Items.WHEAT);
        var cow = h.spawnWithNoFreeWill(EntityType.COW, FAR);
        var husk = h.spawnWithNoFreeWill(EntityType.HUSK, FAR.north());
        var bob = h.spawnWithNoFreeWill(EntityType.HUSK, FAR.west());
        bob.setCustomName(Component.literal("Bob"));
        h.spawnWithNoFreeWill(EntityType.PIG, FAR.north(2));
        h.spawnWithNoFreeWill(EntityType.VILLAGER, FAR.west(2));
        h.assertTrue(post.guests(h.getLevel()).equals(List.of(cow)), "wheat is for the cow");
        post.show(new ItemStack(Items.ROTTEN_FLESH));
        h.assertTrue(post.guests(h.getLevel()).equals(List.of(husk)), "flesh is for monsters, but not for Bob");
        husk.setTarget(cow);
        h.assertTrue(post.guests(h.getLevel()).isEmpty(), "who hunts doesn't care");
        husk.setTarget(null);
        husk.moveTo(Vec3.atBottomCenterOf(h.absolutePos(AT.east(2))));
        h.assertTrue(post.guests(h.getLevel()).isEmpty(), "already here");
        post.show(new ItemStack(Items.WHEAT));
        h.setBlock(AT.west(), Blocks.REDSTONE_BLOCK);
        h.assertTrue(post.guests(h.getLevel()).isEmpty(), "a signal hides it");
        h.succeed();
    }

    /** In with a click, out with an empty hand, and nothing that nobody eats. */
    @GameTest(template = "empty")
    public static void baitGoesInAndOut(GameTestHelper h) {
        BaitPostBlockEntity post = post(h, Items.AIR);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE));
        h.useBlock(AT, player);
        h.assertTrue(post.shown().isEmpty(), "nobody eats stone");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CARROT));
        h.useBlock(AT, player);
        h.assertTrue(post.shown().is(Items.CARROT) && player.getMainHandItem().isEmpty(), "a carrot goes in");
        h.useBlock(AT, player);
        h.assertTrue(post.shown().isEmpty() && player.getInventory().contains(new ItemStack(Items.CARROT)), "and comes out");
        h.succeed();
    }
}
