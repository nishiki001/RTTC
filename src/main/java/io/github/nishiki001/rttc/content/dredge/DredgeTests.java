package io.github.nishiki001.rttc.content.dredge;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.kinetic.TestPower;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class DredgeTests {
    /** High above the other tests, because the pool is larger than their rooms. The front faces south, the water is in the north. */
    private static final BlockPos AT = new BlockPos(3, 40, 6);

    private DredgeTests() {}

    private static AABB pool(int deep) {
        BlockPos middle = AT.north(DredgeBlockEntity.AHEAD);
        int side = DredgeBlockEntity.WIDE / 2;
        return AABB.encapsulatingFullBlocks(middle.offset(-side, -deep, -side), middle.offset(side, -1, side));
    }

    private static DredgeBlockEntity build(GameTestHelper h, int deep) {
        BlockPos.betweenClosedStream(pool(deep).inflate(1, 0, 1).expandTowards(0, -1, 0).contract(0, 0, 0)).filter(pos -> !pool(deep).contains(pos.getCenter())).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        BlockPos.betweenClosedStream(pool(deep)).filter(pos -> pool(deep).contains(pos.getCenter())).forEach(pos -> h.setBlock(pos, Blocks.WATER));
        DredgeBlock.PATTERN.forEach(AT, Direction.SOUTH, (pos, part) -> h.setBlock(pos, part.block() == null ? Blocks.AIR : part.block().get()));
        h.setBlock(AT, ModBlocks.DREDGE.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.SOUTH));
        h.setBlock(AT.south(), Blocks.CHEST);
        h.setBlock(AT.above(), ModBlocks.GEARBOXES.get(KineticMaterial.IRON).get());
        TestPower.turn(h, AT.above());
        return h.getBlockEntity(AT);
    }

    private static void remove(GameTestHelper h) {
        h.<ChestBlockEntity>getBlockEntity(AT.south()).clearContent();
        BlockPos.betweenClosedStream(pool(5).inflate(2, 0, 2).minmax(new AABB(AT).inflate(2, 3, 5))).forEach(pos -> h.getLevel().setBlock(h.absolutePos(pos), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS));
    }

    /** A bucket a second at 4 rad/s, into the chest at its front, and the pool stays as it is. */
    @GameTest(template = "empty", batch = "dredge", timeoutTicks = 600)
    public static void dredgeBringsUpTheBottom(GameTestHelper h) {
        DredgeBlockEntity dredge = build(h, 3);
        h.startSequence()
                .thenWaitUntil(() -> h.assertFalse(h.<ChestBlockEntity>getBlockEntity(AT.south()).isEmpty(), "something in the chest"))
                .thenExecute(() -> h.assertTrue(dredge.problem() == null && dredge.demand() == DredgeBlockEntity.POWER, "works"))
                .thenExecuteAfter(100, () -> {
                    ChestBlockEntity chest = h.getBlockEntity(AT.south());
                    int items = 0;
                    for (int slot = 0; slot < chest.getContainerSize(); slot++) {
                        items += chest.getItem(slot).getCount();
                    }
                    h.assertTrue(items >= 5 && items < 40, "about 6 buckets: " + items);
                    h.assertBlockPresent(Blocks.WATER, AT.north(DredgeBlockEntity.AHEAD).below());
                    h.assertBlockPresent(Blocks.STONE, AT.north(DredgeBlockEntity.AHEAD).below(4));
                    remove(h);
                }).thenSucceed();
    }

    /** A puddle isn't enough, and then it needs no power. */
    @GameTest(template = "empty", batch = "dredge_puddle")
    public static void dredgeNeedsDeepWater(GameTestHelper h) {
        DredgeBlockEntity dredge = build(h, 2);
        h.runAfterDelay(60, () -> {
            boolean waits = dredge.isWhole() && dredge.problem() != null && dredge.demand() == 0 && h.<ChestBlockEntity>getBlockEntity(AT.south()).isEmpty();
            remove(h);
            h.assertTrue(waits, "whole, and says that the water isn't deep enough");
            h.succeed();
        });
    }

    /** Both tables exist, and only the sea has what comes from the sea. */
    @GameTest(template = "empty")
    public static void dredgeFindsOtherThingsInTheSea(GameTestHelper h) {
        LootParams params = new LootParams.Builder(h.getLevel()).create(LootContextParamSets.EMPTY);
        Map<Item, Integer> river = new HashMap<>(), sea = new HashMap<>();
        for (int i = 0; i < 5000; i++) {
            h.getLevel().getServer().reloadableRegistries().getLootTable(DredgeBlockEntity.RIVER).getRandomItems(params).forEach(stack -> river.merge(stack.getItem(), stack.getCount(), Integer::sum));
            h.getLevel().getServer().reloadableRegistries().getLootTable(DredgeBlockEntity.SEA).getRandomItems(params).forEach(stack -> sea.merge(stack.getItem(), stack.getCount(), Integer::sum));
        }
        h.assertTrue(river.getOrDefault(Items.CLAY_BALL, 0) > 3000 && river.containsKey(Items.GOLD_NUGGET) && !river.containsKey(Items.NAUTILUS_SHELL), "river: " + river);
        h.assertTrue(sea.getOrDefault(Items.SAND, 0) > 1500 && sea.containsKey(Items.NAUTILUS_SHELL) && sea.containsKey(Items.WET_SPONGE) && !sea.containsKey(Items.GOLD_NUGGET), "sea: " + sea);
        h.succeed();
    }
}
