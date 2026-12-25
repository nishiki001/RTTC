package io.github.nishiki001.rttc.content.saucer;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class SaucerTests {
    /** Both are too tall for a test's room, so they are above it. */
    private static final BlockPos AT = new BlockPos(3, 60, 2), GROUND = new BlockPos(3, 60, 3);

    private SaucerTests() {}

    /** It takes nothing but a record, doesn't work below a roof, and in the end somebody comes. */
    @GameTest(template = "empty", batch = "saucer_telescope", timeoutTicks = 500)
    public static void radioTelescopeCallsSaucer(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.RADIO_TELESCOPE.get());
        h.setBlock(AT.east(), ModBlocks.BANK_TERMINAL.get());
        h.setBlock(AT.west(), ModBlocks.ITEM_HATCH.get());
        BlockPos roof = AT.south(RadioTelescopeBlock.TO_MIDDLE).above(RadioTelescopeBlock.TOP + 5);
        h.setBlock(roof, Blocks.STONE);
        RadioTelescopeBlockEntity telescope = h.getBlockEntity(AT);
        IItemHandler hatch = telescope.itemsBehind(h.absolutePos(AT.west()));
        h.assertTrue(hatch.insertItem(0, new ItemStack(Items.GOLD_INGOT), false).getCount() == 1, "takes only records");
        h.assertTrue(hatch.insertItem(0, new ItemStack(ModItems.GOLDEN_RECORD.get()), false).isEmpty(), "takes a record");
        BlockPos landing = h.absolutePos(AT.north(RadioTelescopeBlockEntity.AHEAD));
        ChunkPos there = new ChunkPos(landing); // not always one that the test has loaded
        h.getLevel().setChunkForced(there.x, there.z, true);
        h.startSequence().thenExecuteAfter(3, () -> {
            h.assertTrue(telescope.energy.wanted() == 0 && telescope.describe().equals(Component.translatable("message.rttc.radio_telescope.no_sky")), "there is a roof");
            h.setBlock(roof, Blocks.AIR);
        }).thenWaitUntil(() -> h.assertTrue(telescope.terminalStore() != null && telescope.energy.wanted() > 0, "should want power")).thenExecute(() -> {
            telescope.finish(h.getLevel()); // the rest would take two minutes
        }).thenWaitUntil(() -> h.assertTrue(Saucer.isAt(h.getLevel(), landing), "somebody should come")).thenExecute(() -> {
            h.assertTrue(telescope.items.getStackInSlot(0).isEmpty(), "the record is gone");
            h.getLevel().getEntitiesOfClass(Saucer.class, new AABB(landing).inflate(1, 400, 1)).forEach(Saucer::discard);
            h.getLevel().setChunkForced(there.x, there.z, false);
            RadioTelescopeBlock.PATTERN.forEach(AT, Direction.NORTH, (pos, part) -> h.setBlock(pos, Blocks.AIR));
            h.setBlock(AT, Blocks.AIR);
        }).thenSucceed();
    }

    /** They take honey and a cow, but no dirt, no calf and no cow with a name. After sixteen things they go. */
    @GameTest(template = "empty", batch = "saucer_trade", timeoutTicks = 800)
    public static void saucerTrades(GameTestHelper h) {
        for (BlockPos pos : BlockPos.betweenClosed(GROUND.offset(-3, -1, -3), GROUND.offset(3, -1, 3))) {
            h.setBlock(pos, Blocks.STONE);
        }
        Saucer saucer = Saucer.visit(h.getLevel(), h.absolutePos(GROUND));
        ItemEntity dirt = drop(h, new ItemStack(Items.DIRT)), honey = drop(h, new ItemStack(Items.HONEY_BOTTLE, Saucer.TRADES - 1));
        Cow cow = cow(h), calf = cow(h), named = cow(h);
        calf.setBaby(true);
        named.setCustomName(Component.literal("Berta"));
        AABB place = new AABB(h.absolutePos(GROUND)).inflate(4, 12, 4);
        h.startSequence().thenExecuteAfter(Saucer.ARRIVES - 10, () -> h.assertTrue(cow.onGround() && honey.onGround(), "nothing happens before they are there"))
                .thenWaitUntil(() -> h.assertTrue(saucer.trades() <= 0, "still has " + saucer.trades())).thenExecuteAfter(Saucer.LEAVES + 5, () -> {
                    h.assertTrue(saucer.isRemoved(), "they should be gone");
                    h.assertTrue(cow.isRemoved(), "the cow is the sixteenth");
                    h.assertTrue(dirt.isAlive() && calf.isAlive() && named.isAlive() && calf.onGround() && named.onGround(), "these stay");
                    int paid = 0;
                    for (ItemEntity item : h.getLevel().getEntitiesOfClass(ItemEntity.class, place)) {
                        paid += item.getItem().is(ModItems.MOON_CRYSTAL) || item.getItem().is(Items.NETHERITE_SCRAP) ? item.getItem().getCount() : 0;
                        item.discard();
                    }
                    h.assertTrue(paid == Saucer.TRADES, "paid " + paid);
                    calf.discard();
                    named.discard();
                    BlockPos.betweenClosedStream(GROUND.offset(-3, -1, -3), GROUND.offset(3, -1, 3)).forEach(pos -> h.setBlock(pos, Blocks.AIR));
                }).thenSucceed();
    }

    private static ItemEntity drop(GameTestHelper h, ItemStack stack) {
        Vec3 at = h.absoluteVec(Vec3.atBottomCenterOf(GROUND));
        ItemEntity item = new ItemEntity(h.getLevel(), at.x, at.y, at.z, stack, 0, 0, 0);
        h.getLevel().addFreshEntity(item);
        return item;
    }

    private static Cow cow(GameTestHelper h) {
        return h.spawnWithNoFreeWill(EntityType.COW, Vec3.atBottomCenterOf(GROUND));
    }
}
