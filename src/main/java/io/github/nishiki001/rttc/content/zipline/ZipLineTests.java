package io.github.nishiki001.rttc.content.zipline;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ZipLineTests {
    private static final String EMPTY = "empty";
    private static final BlockPos HIGH = new BlockPos(1, 5, 1), LOW = new BlockPos(6, 3, 6);

    private ZipLineTests() {}

    private static ZipPostBlockEntity post(GameTestHelper h, BlockPos pos) {
        h.setBlock(pos, ModBlocks.ZIP_POST.get());
        return h.getBlockEntity(pos);
    }

    private static String tie(GameTestHelper h, ItemStack rope, BlockPos pos) {
        return ZipRopeItem.tie(h.getLevel(), rope, h.getBlockEntity(pos), false);
    }

    private static ZipSeat tied(GameTestHelper h, Cow rider) {
        post(h, HIGH);
        post(h, LOW);
        ItemStack rope = new ItemStack(ModItems.ZIP_ROPE.get(), 2);
        h.assertTrue(tie(h, rope, HIGH).equals("first") && tie(h, rope, LOW).equals("tied") && rope.getCount() == 1, "should be tied, for one rope");
        ZipSeat seat = new ZipSeat(h.getLevel(), h.absolutePos(HIGH), h.absolutePos(LOW));
        h.getLevel().addFreshEntity(seat);
        rider.startRiding(seat, true);
        return seat;
    }

    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void zipLineTakesDown(GameTestHelper h) {
        Cow rider = h.spawnWithNoFreeWill(EntityType.COW, HIGH);
        ZipSeat seat = tied(h, rider);
        h.succeedWhen(() -> {
            h.assertTrue(seat.isRemoved() && !rider.isPassenger(), "should have arrived");
            h.assertTrue(rider.blockPosition().closerThan(h.absolutePos(LOW), 4), "near the other post, is at " + h.relativePos(rider.blockPosition()));
            h.assertTrue(rider.getHealth() == rider.getMaxHealth(), "unhurt");
        });
    }

    /** Both ends forget a rope, it comes back as an item, and whoever is on it falls. */
    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void zipLineFallsWithPost(GameTestHelper h) {
        Cow rider = h.spawnWithNoFreeWill(EntityType.COW, HIGH);
        ZipSeat seat = tied(h, rider);
        h.runAfterDelay(4, () -> {
            h.setBlock(LOW, Blocks.AIR);
            h.assertTrue(((ZipPostBlockEntity) h.getBlockEntity(HIGH)).others().isEmpty(), "should have let go");
            h.assertItemEntityCountIs(ModItems.ZIP_ROPE.get(), LOW, 3, 1);
        });
        h.runAfterDelay(8, () -> {
            h.assertTrue(seat.isRemoved() && !rider.isPassenger(), "nothing to hold on to");
            h.assertEntityNotPresent(ModEntities.ZIP_SEAT.get());
            h.succeed();
        });
    }

    @GameTest(template = EMPTY)
    public static void zipLineNeedsRoom(GameTestHelper h) {
        ZipPostBlockEntity high = post(h, HIGH);
        post(h, LOW);
        h.setBlock(new BlockPos(3, 4, 3), Blocks.STONE);
        h.setBlock(new BlockPos(3, 3, 3), Blocks.STONE);
        ItemStack rope = new ItemStack(ModItems.ZIP_ROPE.get());
        tie(h, rope, HIGH);
        String blocked = tie(h, rope, LOW);
        h.assertTrue(blocked.equals("blocked") && rope.getCount() == 1 && high.others().isEmpty(), "should be blocked, is " + blocked);
        h.setBlock(new BlockPos(3, 4, 3), Blocks.AIR);
        h.setBlock(new BlockPos(3, 3, 3), Blocks.AIR);
        tie(h, rope, HIGH);
        h.assertTrue(tie(h, rope, HIGH).equals("first"), "not to itself");
        h.assertTrue(tie(h, rope, LOW).equals("tied") && rope.isEmpty(), "should be tied now");
        rope = new ItemStack(ModItems.ZIP_ROPE.get());
        tie(h, rope, HIGH);
        h.assertTrue(tie(h, rope, LOW).equals("tied_already") && rope.getCount() == 1, "only once");
        h.succeed();
    }
}
