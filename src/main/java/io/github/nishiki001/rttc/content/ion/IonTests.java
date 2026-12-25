package io.github.nishiki001.rttc.content.ion;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class IonTests {
    private static final BlockPos AT = new BlockPos(0, 2, 18_000);

    private static void load(GameTestHelper h, boolean on) {
        ChunkPos.rangeClosed(new ChunkPos(h.absolutePos(AT)), 1).forEach(chunk -> h.getLevel().setChunkForced(chunk.x, chunk.z, on));
    }

    /** It fills up, pays for that with a loss, charges whoever is near enough and no one else, and only while it stands. */
    @GameTest(template = "empty", batch = "induction_spire", timeoutTicks = 2000)
    public static void spireChargesWhoIsNear(GameTestHelper h) {
        load(h, true);
        ElectricTests.build(h, AT, ModBlocks.INDUCTION_SPIRE.get());
        h.setBlock(AT.east(), ModBlocks.BANK_TERMINAL.get());
        InductionSpireBlockEntity spire = h.getBlockEntity(AT);
        double[] given = {0};
        h.onEachTick(() -> {
            double joules = spire.energy.wanted();
            spire.energy.add(joules);
            given[0] += joules;
        });
        Player near = player(h, InductionSpireBlockEntity.RADIUS - 1), far = player(h, InductionSpireBlockEntity.RADIUS + 1);
        int full = InductionSpireBlockEntity.CAPACITY, round = InductionSpireBlockEntity.ROUND, yield = InductionSpireBlockEntity.YIELD;
        h.startSequence().thenWaitUntil(() -> h.assertTrue(spire.charge() == full, "should fill up")).thenIdle(20).thenExecute(() -> {
            h.assertTrue(Math.abs(given[0] - (double) full * round / yield) <= InductionSpireBlockEntity.WATTS / 10.0, "paid for it, and takes no more: " + given[0]);
            spire.give(h.getLevel(), List.of(far, near));
            h.assertTrue(EnergyItem.energy(far.getMainHandItem()) == 0, "too far");
            h.assertTrue(EnergyItem.energy(near.getMainHandItem()) == yield / 2 && spire.charge() == full - yield / 2 && spire.gives(), "half a second of it");
            near.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
            spire.give(h.getLevel(), List.of(near));
            h.assertTrue(spire.charge() == full - yield / 2 && !spire.gives(), "nothing for a stick");
        }).thenWaitUntil(() -> h.assertTrue(spire.charge() == full - yield / 2, "less than a round is missing")).thenExecute(() -> {
            near.setItemInHand(InteractionHand.MAIN_HAND, ModItems.MAGNET.toStack());
            h.setBlock(AT.south(InductionSpireBlock.TO_MIDDLE).above(InductionSpireBlock.TOP), Blocks.AIR);
        }).thenWaitUntil(() -> h.assertTrue(spire.terminalStore() == null, "not whole")).thenExecute(() -> {
            spire.give(h.getLevel(), List.of(near));
            h.assertTrue(EnergyItem.energy(near.getMainHandItem()) == 0, "nothing without its crystal");
            load(h, false);
        }).thenSucceed();
    }

    private static Player player(GameTestHelper h, int away) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(h.absolutePos(AT.south(InductionSpireBlock.TO_MIDDLE).east(away))));
        player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.MAGNET.toStack());
        return player;
    }
}
