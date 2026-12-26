package io.github.nishiki001.rttc.content.zipline;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.machine.Carrier;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.rope.RopeItem;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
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
        return RopeItem.tie(h.getLevel(), rope, h.getBlockEntity(pos), false);
    }

    private static ZipSeat tied(GameTestHelper h, Cow rider) {
        post(h, HIGH);
        post(h, LOW);
        ItemStack rope = new ItemStack(ModItems.ZIP_ROPE.get(), 2);
        h.assertTrue(tie(h, rope, HIGH).equals("first") && tie(h, rope, LOW).equals("tied") && rope.getCount() == 1, "should be tied, for one rope");
        ZipSeat seat = new ZipSeat(h.getLevel(), h.absolutePos(HIGH), h.absolutePos(LOW));
        h.getLevel().addFreshEntity(seat);
        rider.setPos(seat.position());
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

    /** The other post went while this one wasn't loaded: the rope comes back once, not twice. */
    @GameTest(template = EMPTY)
    public static void zipLineDropsLostRopeOnce(GameTestHelper h) {
        ZipPostBlockEntity high = post(h, HIGH);
        high.tie(post(h, LOW), ModItems.ZIP_ROPE.toStack());
        h.getLevel().removeBlockEntity(h.absolutePos(LOW)); // so that it can't say goodbye
        h.setBlock(LOW, Blocks.AIR);
        h.assertTrue(high.others().size() == 1, "doesn't know yet");
        h.setBlock(HIGH, Blocks.AIR);
        h.assertItemEntityCountIs(ModItems.ZIP_ROPE.get(), HIGH, 3, 1);
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void zipLineHasLimits(GameTestHelper h) {
        ZipPostBlockEntity low = post(h, LOW);
        BlockPos far = LOW.above(ZipPostBlockEntity.LONGEST + 1);
        post(h, far);
        ItemStack rope = new ItemStack(ModItems.ZIP_ROPE.get(), 9);
        tie(h, rope, LOW);
        String message = tie(h, rope, far);
        h.setBlock(far, Blocks.AIR);
        h.assertTrue(message.equals("too_long"), "should be too long, is " + message);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        h.assertTrue("no_rope".equals(ZipPostBlock.ride(h.getLevel(), low, player)), "nothing to ride on");
        for (int i = 0; i < ZipPostBlockEntity.MOST; i++) {
            BlockPos other = new BlockPos(1 + i, 5, 1);
            post(h, other);
            tie(h, rope, LOW);
            h.assertTrue(tie(h, rope, other).equals("tied"), "should take rope " + i);
        }
        h.assertTrue(tie(h, rope, LOW).equals("full") && rope.getCount() == 9 - ZipPostBlockEntity.MOST, "no more");
        h.assertTrue("look".equals(ZipPostBlock.ride(h.getLevel(), low, player)), "it isn't clear which one");
        player.setYRot(135);
        h.assertTrue("only_down".equals(ZipPostBlock.ride(h.getLevel(), low, player)), "not up");
        h.succeed();
    }

    /** At full speed one step is longer than a pane is thick. */
    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void zipLineStopsAtPane(GameTestHelper h) {
        Cow rider = h.spawnWithNoFreeWill(EntityType.COW, HIGH);
        ZipSeat seat = tied(h, rider);
        for (int y = 1; y < 7; y++) {
            for (int x = 0; x < 8; x++) {
                h.setBlock(new BlockPos(x, y, 4), Blocks.GLASS_PANE.defaultBlockState().setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true));
            }
        }
        h.succeedWhen(() -> {
            h.assertTrue(seat.isRemoved(), "should have stopped");
            h.assertTrue(h.relativeVec(rider.position()).z < 4.5, "in front of the pane, is at " + h.relativeVec(rider.position()));
        });
    }

    /** Three posts in a bend: whoever looks along the next rope goes on without a stop, and whoever looks elsewhere gets off. At a crossing it must be clear which one they mean. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void zipLineGoesOnWhereYouLook(GameTestHelper h) {
        BlockPos start = new BlockPos(0, 6, 1), bend = new BlockPos(6, 5, 1), end = new BlockPos(6, 4, 7);
        ItemStack rope = new ItemStack(ModItems.ZIP_ROPE.get(), 2);
        ZipPostBlockEntity first = post(h, start), middle = post(h, bend);
        middle.tie(first, rope.split(1));
        middle.tie(post(h, end), rope.split(1));
        Cow stays = h.spawnWithNoFreeWill(EntityType.COW, start), goes = h.spawnWithNoFreeWill(EntityType.COW, start);
        stays.setYRot(-90); // east
        goes.setYRot(0); // south
        h.assertTrue(ZipPostBlock.lookedAlong(middle, goes).equals(h.absolutePos(end)) && ZipPostBlock.lookedAlong(middle, stays) == null, "only along a rope");
        goes.setXRot(80);
        h.assertTrue(ZipPostBlock.lookedAlong(middle, goes) != null, "however far down they look");
        for (Cow cow : List.of(stays, goes)) {
            ZipSeat seat = new ZipSeat(h.getLevel(), h.absolutePos(start), h.absolutePos(bend));
            h.getLevel().addFreshEntity(seat);
            cow.setPos(seat.position());
            cow.startRiding(seat, true);
        }
        h.succeedWhen(() -> {
            h.assertTrue(!stays.isPassenger() && !goes.isPassenger(), "still riding");
            h.assertTrue(stays.blockPosition().closerThan(h.absolutePos(bend), 6) && goes.blockPosition().closerThan(h.absolutePos(end), 6), "at " + h.relativePos(stays.blockPosition()) + " and " + h.relativePos(goes.blockPosition()));
        });
    }

    /** Whoever leaves on the way arrives, but not through a wall that was built since. */
    @GameTest(template = EMPTY)
    public static void zipLineEndsWithLogout(GameTestHelper h) {
        tied(h, h.spawnWithNoFreeWill(EntityType.COW, HIGH));
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        for (boolean wall : new boolean[] {false, true}) {
            if (wall) {
                BlockPos.betweenClosed(0, 1, 4, 7, 6, 4).forEach(pos -> h.setBlock(pos, Blocks.STONE));
            }
            ZipSeat seat = new ZipSeat(h.getLevel(), h.absolutePos(HIGH), h.absolutePos(LOW));
            h.getLevel().addFreshEntity(seat);
            player.setPos(seat.position());
            player.startRiding(seat, true);
            Carrier.onLogout(new PlayerEvent.PlayerLoggedOutEvent(player));
            h.assertTrue(seat.isRemoved() && !player.isPassenger(), "the ride is over");
            h.assertTrue(player.blockPosition().equals(h.absolutePos((wall ? HIGH : LOW).above())), "wall " + wall + ", is at " + h.relativePos(player.blockPosition()));
        }
        h.succeed();
    }
}
