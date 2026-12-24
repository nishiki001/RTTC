package io.github.nishiki001.rttc.content.party;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.machine.VehicleItem;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class BumperCarTests {
    private BumperCarTests() {}

    /** No redstone at the edge: next to an arena is a command block that starts its test again. */
    private static void floor(GameTestHelper h, boolean lit) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> {
            boolean edge = pos.getX() % 7 == 0 || pos.getZ() % 7 == 0;
            h.setBlock(pos.below(), lit || edge ? Blocks.STONE : Blocks.REDSTONE_BLOCK);
            h.setBlock(pos, ModBlocks.DISCO_FLOOR.get());
        });
    }

    /** Facing along z of the test, or back. */
    private static BumperCar car(GameTestHelper h, double x, double z, boolean back) {
        Vec3 ahead = h.absoluteVec(new Vec3(0, 0, back ? -1 : 1)).subtract(h.absoluteVec(Vec3.ZERO));
        BumperCar car = VehicleItem.at(ModEntities.BUMPER_CAR.get(), h.getLevel(), h.absoluteVec(new Vec3(x, 2, z)), (float) Math.toDegrees(Math.atan2(-ahead.x, ahead.z)));
        h.getLevel().addFreshEntity(car);
        return car;
    }

    private static double z(GameTestHelper h, BumperCar car) {
        return h.relativeVec(car.position()).z;
    }

    /** Only while the floor is on. */
    @GameTest(template = "empty")
    public static void bumperCarNeedsLitFloor(GameTestHelper h) {
        floor(h, false);
        BumperCar car = car(h, 4, 2, false);
        h.runAfterDelay(5, () -> {
            for (int i = 0; i < 10; i++) {
                car.drive(1, 0);
            }
            h.assertTrue(Math.abs(z(h, car) - 2) < 0.01, "should stand still on a dark floor");
            floor(h, true);
            for (int i = 0; i < 10; i++) {
                car.drive(1, 0);
            }
            h.assertTrue(z(h, car) > 2.8, "should drive on a lit one, is at " + z(h, car));
            h.succeed();
        });
    }

    /** One runs into another, which flies on while the first one is thrown back. It counts for the first, and once. */
    @GameTest(template = "empty")
    public static void bumperCarsBump(GameTestHelper h) {
        floor(h, true);
        BumperCar car = car(h, 4, 1.2, false), other = car(h, 4, 4, false);
        h.onEachTick(() -> {
            if (car.bumps() == 0) {
                car.drive(1, 0);
            }
        });
        h.startSequence().thenWaitUntil(() -> h.assertTrue(car.bumps() == 1, "should touch")).thenIdle(8).thenExecute(() -> {
            h.assertTrue(z(h, other) > 4.6, "should push the other one, is at " + z(h, other));
            h.assertTrue(z(h, car) < 2.6, "should be thrown back, is at " + z(h, car));
            h.assertTrue(car.bumps() == 1 && other.bumps() == 0, "one bump, for the one that drove");
        }).thenSucceed();
    }

    /** Who drives away from another one, or stands beside it, doesn't bump. */
    @GameTest(template = "empty")
    public static void bumperCarsPassEachOther(GameTestHelper h) {
        floor(h, true);
        BumperCar car = car(h, 2.5, 2, false), behind = car(h, 2.5, 0.55, false);
        h.onEachTick(() -> car.drive(1, 0));
        h.runAfterDelay(30, () -> {
            h.assertTrue(z(h, car) > 4, "should have driven off, is at " + z(h, car));
            h.assertTrue(car.bumps() == 0 && behind.bumps() == 0, "nobody ran into anybody");
            h.succeed();
        });
    }

    /** An empty one waits until somebody drives, and then it comes. */
    @GameTest(template = "empty", timeoutTicks = 300)
    public static void emptyBumperCarsChase(GameTestHelper h) {
        floor(h, true);
        BumperCar car = car(h, 1.5, 1.5, false), empty = car(h, 5.5, 6, true);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(car.position());
        h.startSequence().thenIdle(40).thenExecute(() -> {
            h.assertTrue(Math.abs(z(h, empty) - 6) < 0.01, "should wait");
            car.interact(player, InteractionHand.MAIN_HAND);
            h.assertTrue(player.getVehicle() == car, "should sit in it");
        }).thenWaitUntil(() -> h.assertTrue(empty.bumps() > 0, "should run into the driver")).thenExecute(player::stopRiding).thenSucceed();
    }
}
