package io.github.nishiki001.rttc.content.slide;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.slide.WaterSlideBlock.Shape;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class SlideTests {
    private SlideTests() {}

    private static void slide(GameTestHelper h, int x, int y, int z, Direction facing) {
        h.setBlock(new BlockPos(x, y, z), ModBlocks.WATER_SLIDE.get().defaultBlockState().setValue(WaterSlideBlock.FACING, facing));
    }

    private static void shape(GameTestHelper h, int x, int y, int z, Shape shape) {
        h.assertBlockProperty(new BlockPos(x, y, z), WaterSlideBlock.SHAPE, shape);
    }

    /** Down two slopes to the south, around to the east, and out. From the bottom up, so each finds its shape when the one before it comes. */
    private static void course(GameTestHelper h) {
        slide(h, 4, 1, 4, Direction.EAST);
        slide(h, 3, 1, 4, Direction.EAST);
        slide(h, 3, 1, 3, Direction.SOUTH);
        slide(h, 3, 2, 2, Direction.SOUTH);
        slide(h, 3, 3, 1, Direction.SOUTH);
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void slideTakesPigDown(GameTestHelper h) {
        course(h);
        shape(h, 3, 3, 1, Shape.FLAT);
        shape(h, 3, 2, 2, Shape.SLOPE);
        shape(h, 3, 1, 3, Shape.SLOPE);
        shape(h, 3, 1, 4, Shape.LEFT);
        shape(h, 4, 1, 4, Shape.FLAT);
        Pig pig = h.spawnWithNoFreeWill(EntityType.PIG, new Vec3(3.5, 3.2, 1.5));
        double[] last = {pig.getY(), 0};
        h.onEachTick(() -> {
            if (pig.getVehicle() instanceof SlideRide ride) {
                h.assertTrue(ride.getY() <= last[0] + 0.3, "should only go down");
                last[0] = ride.getY();
                last[1] = Math.max(last[1], ride.speed());
            }
        });
        double end = h.absolutePos(BlockPos.ZERO).getX() + 5;
        h.startSequence().thenWaitUntil(() -> h.assertTrue(pig.isPassenger(), "should slide")).thenWaitUntil(() -> h.assertTrue(!pig.isPassenger() && pig.getX() > end, "should come out in the east"))
                .thenExecute(() -> h.assertTrue(last[1] > SlideRide.FLOW + 0.05 && pig.getDeltaMovement().x > 0.1 && pig.getHealth() == pig.getMaxHealth(), "should be thrown out, but " + last[1] + ", " + pig.getDeltaMovement())).thenSucceed();
    }

    /** Without the first ones it is flat, and somebody whose slide is broken gets off. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void slideNoticesWhatIsMissing(GameTestHelper h) {
        course(h);
        h.setBlock(new BlockPos(3, 2, 2), Blocks.AIR);
        shape(h, 3, 1, 3, Shape.FLAT);
        // a ring has no beginning and no end
        slide(h, 5, 3, 5, Direction.EAST);
        slide(h, 6, 3, 5, Direction.SOUTH);
        slide(h, 6, 3, 6, Direction.WEST);
        slide(h, 5, 3, 6, Direction.NORTH);
        for (int x = 5; x <= 6; x++) {
            for (int z = 5; z <= 6; z++) {
                shape(h, x, 3, z, Shape.RIGHT);
            }
        }
        Pig pig = h.spawnWithNoFreeWill(EntityType.PIG, new Vec3(1.5, 1, 1.5));
        WaterSlideBlock.slide(h.getLevel(), h.absolutePos(new BlockPos(5, 3, 5)), pig);
        h.startSequence().thenExecuteFor(60, () -> h.assertTrue(pig.getVehicle() instanceof SlideRide, "should go round")).thenExecute(() -> {
            for (int x = 5; x <= 6; x++) {
                for (int z = 5; z <= 6; z++) {
                    h.setBlock(new BlockPos(x, 3, z), Blocks.AIR);
                }
            }
        }).thenIdle(2).thenExecute(() -> h.assertFalse(pig.isPassenger(), "should get off")).thenSucceed();
    }
}
