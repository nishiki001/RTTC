package io.github.nishiki001.rttc.content.livestock;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.livestock.SortingGateBlock.Who;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class SortingGateTests {
    private static final BlockPos GATE = new BlockPos(3, 0, 4);

    /** A pen, two high, with a gate on one side. */
    private static void build(GameTestHelper h, Who who) {
        for (int i = 0; i < 8; i++) {
            for (int y = 0; y < 2; y++) {
                h.setBlock(new BlockPos(i, y, 4), Blocks.STONE);
                h.setBlock(new BlockPos(i, y, 0), Blocks.STONE);
                h.setBlock(new BlockPos(0, y, Math.min(i, 4)), Blocks.STONE);
                h.setBlock(new BlockPos(7, y, Math.min(i, 4)), Blocks.STONE);
            }
        }
        BlockState gate = ModBlocks.SORTING_GATE.get().defaultBlockState().setValue(SortingGateBlock.WHO, who).setValue(SortingGateBlock.EAST, true).setValue(SortingGateBlock.WEST, true);
        h.setBlock(GATE, gate);
        h.setBlock(GATE.above(), gate);
    }

    private static boolean passes(GameTestHelper h, Who who, Entity entity) {
        BlockState gate = ModBlocks.SORTING_GATE.get().defaultBlockState().setValue(SortingGateBlock.WHO, who);
        return gate.getCollisionShape(h.getLevel(), h.absolutePos(GATE), CollisionContext.of(entity)).isEmpty();
    }

    @GameTest(template = "empty")
    public static void gateKnowsWhoIsWho(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        Cow cow = EntityType.COW.create(h.getLevel()), calf = EntityType.COW.create(h.getLevel());
        calf.setBaby(true);
        Zombie zombie = EntityType.ZOMBIE.create(h.getLevel());
        ItemEntity item = new ItemEntity(h.getLevel(), 0, 0, 0, new ItemStack(Items.EGG));
        List<Entity> all = List.of(player, cow, calf, zombie, item);
        for (Who who : Who.values()) {
            for (int i = 0; i < all.size(); i++) {
                h.assertTrue(passes(h, who, all.get(i)) == (i == who.ordinal()), who + " and " + all.get(i).getType());
            }
        }
        cow.setLeashedTo(player, false);
        h.assertTrue(passes(h, Who.PLAYERS, cow) && !passes(h, Who.PLAYERS, calf), "a cow on a lead comes along");
        h.assertFalse(ModBlocks.SORTING_GATE.get().defaultBlockState().getCollisionShape(h.getLevel(), h.absolutePos(GATE)).isEmpty(), "closed for whoever doesn't say");
        h.succeed();
    }

    /** Both want to the other side, one after the other, or they would block each other's way. */
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void onlyTheCalfWalksThrough(GameTestHelper h) {
        build(h, Who.YOUNG);
        Cow cow = h.spawnWithNoFreeWill(EntityType.COW, new BlockPos(1, 0, 1)), calf = h.spawnWithNoFreeWill(EntityType.COW, new BlockPos(4, 0, 1));
        calf.setBaby(true);
        Vec3 there = Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(3, 0, 6)));
        double wall = h.absolutePos(GATE).getZ() + 0.5;
        h.startSequence().thenWaitUntil(() -> {
            send(h, calf, there);
            h.assertTrue(calf.getZ() > wall + 0.6, "the calf is still inside at " + h.relativeVec(calf.position()));
        }).thenExecute(() -> {
            calf.discard();
        }).thenExecuteFor(100, () -> {
            send(h, cow, there);
            h.assertTrue(cow.getZ() < wall, "the cow got through at " + h.relativeVec(cow.position()));
        }).thenExecute(() -> h.assertTrue(cow.getZ() > wall - 1.5, "the cow didn't even try, at " + h.relativeVec(cow.position()))).thenSucceed();
    }

    private static void send(GameTestHelper h, Cow who, Vec3 there) {
        if (h.getTick() % 10 == 0) {
            who.getNavigation().moveTo(there.x, there.y, there.z, 1.3);
        }
    }

    @GameTest(template = "empty")
    public static void aClickChangesTheWholeGate(GameTestHelper h) {
        build(h, Who.YOUNG);
        BlockPos other = GATE.offset(2, 0, -3);
        h.setBlock(other, ModBlocks.SORTING_GATE.get());
        h.useBlock(GATE);
        h.assertBlockProperty(GATE, SortingGateBlock.WHO, Who.MONSTERS);
        h.assertBlockProperty(GATE.above(), SortingGateBlock.WHO, Who.MONSTERS);
        h.assertBlockProperty(other, SortingGateBlock.WHO, Who.ADULTS);
        h.succeed();
    }
}
