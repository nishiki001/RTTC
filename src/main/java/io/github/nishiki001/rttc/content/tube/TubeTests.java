package io.github.nishiki001.rttc.content.tube;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.machine.Carrier;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class TubeTests {
    private static final String EMPTY = "empty";
    private static final BlockPos START = new BlockPos(1, 2, 1), CORNER = new BlockPos(4, 2, 1);

    private TubeTests() {}

    /** East, then up, or south at the same corner. */
    private static void tubes(GameTestHelper h) {
        for (BlockPos pos : BlockPos.betweenClosed(START, CORNER)) {
            put(h, pos);
        }
        put(h, CORNER.above());
        put(h, CORNER.above(2));
        put(h, CORNER.south());
        put(h, CORNER.south(2));
    }

    private static void put(GameTestHelper h, BlockPos pos) {
        h.setBlock(pos, ModBlocks.PASSENGER_TUBE.get());
        for (Direction side : Direction.values()) { // as if a player had placed it
            BlockPos next = h.absolutePos(pos).relative(side);
            var state = h.getBlockState(pos).updateShape(side, h.getLevel().getBlockState(next), h.getLevel(), h.absolutePos(pos), next);
            h.setBlock(pos, state);
        }
    }

    private static LivingEntity ride(GameTestHelper h, float pitch, float yaw) {
        LivingEntity rider = h.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(1, 3, 4));
        TubeRide ride = new TubeRide(h.getLevel(), h.absolutePos(START), Direction.EAST);
        h.getLevel().addFreshEntity(ride);
        rider.setPos(ride.position());
        rider.startRiding(ride, true);
        h.onEachTick(() -> {
            rider.setXRot(pitch);
            rider.setYRot(yaw);
        });
        return rider;
    }

    /** The game lets a player touch everything between themselves and what they sit in. */
    @GameTest(template = EMPTY)
    public static void passengersPickUpNothingOnTheWayIn(GameTestHelper h) {
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        TubeRide ride = new TubeRide(h.getLevel(), h.absolutePos(START), Direction.EAST);
        player.setPos(ride.position().add(6, 0, 6));
        ItemEntity between = h.spawnItem(Items.STICK, h.relativeVec(ride.position().add(3, 0, 3)));
        h.getLevel().addFreshEntity(ride);
        h.assertTrue(player.startRiding(ride, true) && player.position().distanceTo(ride.position()) < 0.1, "should sit in it at once");
        h.runAfterDelay(3, () -> {
            h.assertTrue(between.isAlive() && player.getInventory().isEmpty(), "should leave the stick alone");
            h.getLevel().getServer().getPlayerList().remove(player);
            h.succeed();
        });
    }

    /** Where the tubes part, up is where they look, and the end lets them out. */
    @GameTest(template = EMPTY)
    public static void tubeGoesWhereYouLook(GameTestHelper h) {
        tubes(h);
        h.assertTrue(PassengerTubeBlock.ways(h.getBlockState(CORNER)).size() == 3 && PassengerTubeBlock.ways(h.getBlockState(START)).size() == 1, "should connect");
        LivingEntity rider = ride(h, -90, 0);
        boolean[] corner = new boolean[1];
        h.onEachTick(() -> {
            BlockPos at = rider.blockPosition().subtract(h.absolutePos(BlockPos.ZERO));
            corner[0] |= rider.isPassenger() && at.equals(CORNER.above());
            if (!rider.isPassenger()) {
                h.assertTrue(corner[0] && at.getY() >= CORNER.getY() + 3, "should come out at the top, is at " + at);
                h.succeed();
            }
        });
    }

    /** Round and round without an end, two up in every eight: the air is enough for four rounds and a half, and then they are back at the entrance. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void tubeAirRunsOut(GameTestHelper h) {
        put(h, START);
        BlockPos.betweenClosed(START.east(), START.offset(3, 2, 0)).forEach(pos -> {
            if (!pos.equals(START.offset(2, 1, 0))) {
                put(h, pos);
            }
        });
        LivingEntity rider = ride(h, -90, 0);
        int[] ticks = new int[1];
        h.onEachTick(() -> {
            ticks[0]++;
            if (!rider.isPassenger()) {
                h.assertTrue(ticks[0] > 50 && ticks[0] < 75, "one up counts as four, took " + ticks[0]);
                h.assertTrue(rider.blockPosition().equals(h.absolutePos(START.west())), "should be at the entrance");
                h.succeed();
            }
        });
    }

    @GameTest(template = EMPTY)
    public static void tubeLetsGoWhenBroken(GameTestHelper h) {
        tubes(h);
        LivingEntity rider = ride(h, 0, 0);
        h.runAfterDelay(2, () -> h.setBlock(CORNER.west(), Blocks.AIR));
        h.runAfterDelay(8, () -> {
            h.assertTrue(!rider.isPassenger() && h.getLevel().noCollision(rider), "should be out, and not stuck");
            h.assertEntityNotPresent(ModEntities.TUBE_RIDE.get());
            h.succeed();
        });
    }

    /** Not in the middle. Whoever logs out is back at the entrance. */
    @GameTest(template = EMPTY)
    public static void tubeAndLogout(GameTestHelper h) {
        tubes(h);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(h.absoluteVec(new Vec3(1.5, 2, 3.5)));
        h.useBlock(CORNER, player);
        h.assertFalse(player.isPassenger(), "not in the middle");
        h.useBlock(START, player);
        h.assertTrue(player.getVehicle() instanceof TubeRide, "should get in");
        h.runAfterDelay(3, () -> {
            Carrier.onLogout(new PlayerEvent.PlayerLoggedOutEvent(player));
            h.assertTrue(!player.isPassenger() && player.blockPosition().equals(h.absolutePos(START.west())) && player.getForcedPose() == null, "should stand at the entrance");
            h.succeed();
        });
    }

    /** Halfway through solid stone they are back at the entrance, not in the wall. */
    @GameTest(template = EMPTY)
    public static void tubeInARockLetsNobodySuffocate(GameTestHelper h) {
        BlockPos.betweenClosed(2, 1, 0, 7, 6, 4).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        tubes(h);
        LivingEntity rider = ride(h, 0, 0);
        h.runAfterDelay(4, () -> {
            h.assertTrue(rider.isPassenger() && rider.getX() > h.absolutePos(START).getX() + 1.5, "should be inside the rock");
            rider.stopRiding();
            h.assertTrue(rider.blockPosition().equals(h.absolutePos(START.west())), "should be at the entrance");
            h.succeed();
        });
    }
}
