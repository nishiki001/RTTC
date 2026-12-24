package io.github.nishiki001.rttc.content.telegraph;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.rope.RopeEnd;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class TelegraphTests {
    private static final BlockPos NEAR = new BlockPos(1, 2, 3), POLE = new BlockPos(3, 3, 3), FAR = new BlockPos(6, 2, 3);

    /** Two telegraphs that look south, with a pole in between and a lamp in front of each. */
    private static void build(GameTestHelper h) {
        for (BlockPos end : new BlockPos[] {NEAR, FAR}) {
            h.setBlock(end, ModBlocks.TELEGRAPH.get().defaultBlockState().setValue(TelegraphBlock.FACING, Direction.SOUTH));
            h.setBlock(end.south(), Blocks.REDSTONE_LAMP);
        }
        h.setBlock(POLE, ModBlocks.TELEGRAPH_POLE.get());
        wire(h, NEAR, POLE);
        wire(h, POLE, FAR);
    }

    /** As a player does it. */
    private static void wire(GameTestHelper h, BlockPos from, BlockPos to) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack wire = new ItemStack(ModItems.TELEGRAPH_WIRE.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, wire);
        h.useBlock(from, player);
        h.useBlock(to, player);
        h.assertTrue(wire.isEmpty() && ((RopeEnd) h.getBlockEntity(from)).leadsTo(h.absolutePos(to)), "should be tied");
    }

    private static void lit(GameTestHelper h, BlockPos telegraph, boolean lit) {
        h.assertBlockProperty(telegraph.south(), RedstoneLampBlock.LIT, lit);
    }

    /** Redstone goes in behind and comes out in front of the other one, not of its own. Without the pole it is over. */
    @GameTest(template = "empty")
    public static void telegraphCarriesASignal(GameTestHelper h) {
        build(h);
        h.startSequence().thenIdle(3).thenExecute(() -> {
            lit(h, FAR, false);
            h.setBlock(NEAR.north(), Blocks.REDSTONE_BLOCK);
        }).thenIdle(4).thenExecute(() -> {
            lit(h, FAR, true);
            lit(h, NEAR, false);
            TelegraphLines saved = TelegraphLines.load(TelegraphLines.of(h.getLevel()).save(new CompoundTag(), h.getLevel().registryAccess()), h.getLevel().registryAccess());
            h.assertTrue(saved.hears(h.absolutePos(FAR)) && !saved.hears(h.absolutePos(NEAR)), "it is saved");
            h.setBlock(POLE, Blocks.AIR);
        }).thenIdle(8).thenExecute(() -> {
            lit(h, FAR, false);
            h.assertItemEntityCountIs(ModItems.TELEGRAPH_WIRE.get(), POLE, 4, 2);
            h.killAllEntities();
            h.setBlock(POLE, ModBlocks.TELEGRAPH_POLE.get());
            wire(h, FAR, POLE);
            wire(h, POLE, NEAR);
        }).thenIdle(4).thenExecute(() -> {
            lit(h, FAR, true);
            h.setBlock(NEAR, Blocks.AIR);
        }).thenIdle(8).thenExecute(() -> lit(h, FAR, false)).thenSucceed();
    }

    /** A tap by hand is a short signal. */
    @GameTest(template = "empty")
    public static void telegraphKeyIsTapped(GameTestHelper h) {
        build(h);
        h.startSequence().thenIdle(3).thenExecute(() -> h.useBlock(FAR)).thenIdle(4).thenExecute(() -> {
            lit(h, NEAR, true);
            h.assertBlockProperty(FAR, TelegraphBlock.SENDS, true);
        }).thenIdle(TelegraphBlockEntity.TAP + 6).thenExecute(() -> {
            lit(h, NEAR, false);
            h.assertBlockProperty(FAR, TelegraphBlock.SENDS, false);
        }).thenSucceed();
    }
}
