package io.github.nishiki001.rttc.content.drinks;

import java.util.List;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class DrinksTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);

    private DrinksTests() {}

    /** With this in hand, near one corner of the top. */
    private static void click(GameTestHelper h, Player player, BlockPos at, ItemStack stack, double x, double z) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos pos = h.absolutePos(at);
        BlockHitResult hit = new BlockHitResult(Vec3.atLowerCornerOf(pos).add(x, 1, z), Direction.UP, pos, false);
        BlockState state = h.getLevel().getBlockState(pos);
        if (!state.useItemOn(player.getMainHandItem(), h.getLevel(), player, InteractionHand.MAIN_HAND, hit).consumesAction()) {
            state.useWithoutItem(h.getLevel(), player, hit);
        }
    }

    private static KegContent content(GameTestHelper h, BlockPos at) {
        return h.getBlockEntity(at).collectComponents().get(ModDataComponents.KEG.get());
    }

    /** Eight of a fruit, some time, eight cups; and nothing goes in before those are gone. */
    @GameTest(template = "empty")
    public static void kegTurnsFruitIntoCups(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.KEG.get());
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        click(h, player, AT, new ItemStack(Items.APPLE, 7), 0.5, 0.5);
        h.assertTrue(content(h, AT) == null && player.getMainHandItem().getCount() == 7, "seven are too few");
        click(h, player, AT, new ItemStack(Items.APPLE, 10), 0.5, 0.5);
        h.assertTrue(content(h, AT) != null && content(h, AT).brew() == Brew.CIDER && player.getMainHandItem().getCount() == 2, "should take eight");
        click(h, player, AT, ModItems.CUP.toStack(), 0.5, 0.5);
        h.assertTrue(player.getMainHandItem().is(ModItems.CUP), "not yet");
        ItemStack keg = Block.getDrops(h.getBlockState(AT), h.getLevel(), h.absolutePos(AT), h.getBlockEntity(AT)).getFirst();
        h.assertTrue(content(h, AT).equals(keg.get(ModDataComponents.KEG)), "should take it along");
        keg.set(ModDataComponents.KEG, new KegContent(Brew.CIDER, KegBlockEntity.CUPS, h.getLevel().getGameTime()));
        h.getBlockEntity(AT).applyComponentsFromItemStack(keg);
        click(h, player, AT, new ItemStack(Items.WHEAT, 8), 0.5, 0.5);
        h.assertTrue(player.getMainHandItem().getCount() == 8 && content(h, AT).brew() == Brew.CIDER, "is full");
        for (int i = 0; i < KegBlockEntity.CUPS; i++) {
            click(h, player, AT, ModItems.CUP.toStack(), 0.5, 0.5);
            h.assertTrue(player.getMainHandItem().is(ModItems.BREWS.get(Brew.CIDER)), "cup " + i + " should be cider");
        }
        click(h, player, AT, ModItems.CUP.toStack(), 0.5, 0.5);
        h.assertTrue(content(h, AT) == null && player.getMainHandItem().is(ModItems.CUP), "should be empty");
        h.succeed();
    }

    /** One thing in each quarter, back into the hand, and nothing is lost with the table. */
    @GameTest(template = "empty")
    public static void tableCanBeLaid(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        h.setBlock(AT, ModBlocks.TABLE.get());
        click(h, player, AT, new ItemStack(Items.STICK), 0.2, 0.2);
        h.assertBlockPresent(Blocks.AIR, AT.above());
        click(h, player, AT, new ItemStack(Items.BREAD, 2), 0.2, 0.2);
        click(h, player, AT, ModItems.BREWS.get(Brew.ALE).toStack(), 0.8, 0.8);
        click(h, player, AT.above(), new ItemStack(Items.APPLE), 0.2, 0.2);
        h.assertTrue(player.getMainHandItem().is(Items.APPLE), "that quarter is taken");
        LaidTableBlockEntity table = h.getBlockEntity(AT.above());
        h.assertTrue(table.get(0).is(Items.BREAD) && table.get(0).getCount() == 1 && table.get(3).is(ModItems.BREWS.get(Brew.ALE)), "should be where somebody clicked");
        player.getInventory().clearContent();
        click(h, player, AT.above(), ItemStack.EMPTY, 0.8, 0.8);
        h.assertTrue(player.getInventory().contains(ModItems.BREWS.get(Brew.ALE).toStack()) && table.get(3).isEmpty(), "should be taken again");
        h.setBlock(AT, Blocks.AIR);
        h.assertBlockPresent(Blocks.AIR, AT.above());
        h.assertItemEntityPresent(Items.BREAD, AT, 3);
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void emptyTableIsGone(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        h.setBlock(AT, ModBlocks.TABLE.get());
        click(h, player, AT, ModItems.CUP.toStack(), 0.8, 0.2);
        h.assertBlockPresent(ModBlocks.LAID_TABLE.get(), AT.above());
        click(h, player, AT.above(), ItemStack.EMPTY, 0.8, 0.2);
        h.assertBlockPresent(Blocks.AIR, AT.above());
        h.succeed();
    }

    /** Only with somebody near who drinks, too. */
    @GameTest(template = "empty", batch = "cheers")
    public static void drinkingTogetherIsBetter(GameTestHelper h) {
        List<ServerPlayer> players = List.of(h.makeMockServerPlayerInLevel(), h.makeMockServerPlayerInLevel(), h.makeMockServerPlayerInLevel());
        for (int i = 0; i < players.size(); i++) {
            Vec3 at = h.absoluteVec(new Vec3(1.5 + i, 2, 1.5));
            players.get(i).moveTo(at.x, at.y, at.z);
        }
        ServerPlayer first = players.get(0), second = players.get(1), sober = players.get(2);
        Item cider = ModItems.BREWS.get(Brew.CIDER).get();
        cider.finishUsingItem(new ItemStack(cider), h.getLevel(), first);
        h.assertTrue(first.hasEffect(MobEffects.REGENERATION) && !first.hasEffect(MobEffects.ABSORPTION), "alone it is just cider");
        ModItems.TEA.get().finishUsingItem(ModItems.TEA.toStack(), h.getLevel(), second);
        h.assertTrue(first.hasEffect(MobEffects.ABSORPTION) && second.hasEffect(MobEffects.ABSORPTION), "together it is more, also with tea");
        h.assertFalse(sober.hasEffect(MobEffects.ABSORPTION), "only for who drinks");
        h.assertFalse(first.hasEffect(MobEffects.CONFUSION), "one is not too much");
        cider.finishUsingItem(new ItemStack(cider), h.getLevel(), first);
        h.assertTrue(first.hasEffect(MobEffects.CONFUSION), "two at once are");
        players.forEach(h.getLevel().getServer().getPlayerList()::remove);
        players.forEach(h.getLevel().getServer().getPlayerList()::remove);
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void firewaterBurnsWhatIsInFront(GameTestHelper h) {
        Pig ahead = h.spawnWithNoFreeWill(EntityType.PIG, new Vec3(3.5, 2, 5.5)), behind = h.spawnWithNoFreeWill(EntityType.PIG, new Vec3(3.5, 2, 1));
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        Vec3 at = h.absoluteVec(new Vec3(3.5, 2, 3));
        player.moveTo(at.x, at.y, at.z, 0, 15); // south
        Item firewater = ModItems.BREWS.get(Brew.FIREWATER).get();
        firewater.finishUsingItem(new ItemStack(firewater), h.getLevel(), player);
        h.assertTrue(ahead.getRemainingFireTicks() > 0, "should burn");
        h.assertTrue(behind.getRemainingFireTicks() <= 0 && player.getRemainingFireTicks() <= 0, "nobody else");
        h.succeed();
    }
}
