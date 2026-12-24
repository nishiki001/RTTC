package io.github.nishiki001.rttc.content.carousel;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.kinetic.TestPower;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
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
public final class CarouselTests {
    /** Above a gearbox, so that an engine beside that can turn it. */
    private static final BlockPos AT = new BlockPos(3, 2, 3);

    private CarouselTests() {}

    private static CarouselBlockEntity carousel(GameTestHelper h) {
        BlockPos.betweenClosed(0, 0, 0, 7, 0, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE)); // a step lower than the carousel
        h.setBlock(AT, ModBlocks.CAROUSEL.get());
        return h.getBlockEntity(AT);
    }

    /** It takes riders around, each on their own horse, lets them down outside, and seven are too many. */
    @GameTest(template = "empty", batch = "carousel", timeoutTicks = 400)
    public static void carouselTakesRidersAround(GameTestHelper h) {
        CarouselBlockEntity carousel = carousel(h);
        Pig[] pigs = new Pig[CarouselBlockEntity.HORSES];
        for (int i = 0; i < pigs.length; i++) {
            pigs[i] = h.spawnWithNoFreeWill(EntityType.PIG, new Vec3(1.5, 2, 1.5));
            h.assertTrue(carousel.take(pigs[i]) && pigs[i].getVehicle() instanceof CarouselSeat, "there should be a horse for number " + i);
        }
        h.assertFalse(carousel.take(h.spawnWithNoFreeWill(EntityType.PIG, new Vec3(1.5, 2, 1.5))), "should be full");
        Vec3 middle = h.absoluteVec(Vec3.atBottomCenterOf(AT)), before = pigs[0].getVehicle().position();
        h.startSequence().thenIdle(20).thenExecute(() -> {
            h.assertTrue(pigs[0].getVehicle().position().equals(before), "should stand still without power");
            h.setBlock(AT.below(), ModBlocks.GEARBOXES.get(KineticMaterial.IRON).get());
            TestPower.turn(h, AT.below());
        }).thenIdle(100).thenExecute(() -> {
            for (Pig pig : pigs) {
                Vec3 at = pig.getVehicle().position().subtract(middle);
                h.assertTrue(Math.abs(at.horizontalDistance() - CarouselBlockEntity.RING) < 0.01 && at.y > 0.7 && at.y < 1.4, "should be on its horse, not at " + at);
            }
            h.assertTrue(pigs[0].getVehicle().position().distanceTo(before) > 1, "should have moved");
            pigs[0].stopRiding();
            h.assertTrue(pigs[0].position().subtract(middle).horizontalDistance() > 2.7, "should be outside, not at " + pigs[0].position().subtract(middle));
            h.setBlock(AT, Blocks.AIR);
        }).thenIdle(3).thenExecute(() -> h.assertTrue(!pigs[1].isPassenger(), "should be let go")).thenSucceed();
    }

    /** Nothing may stand in its way. */
    @GameTest(template = "empty", batch = "carousel_room", timeoutTicks = 200)
    public static void carouselNeedsRoom(GameTestHelper h) {
        CarouselBlockEntity carousel = carousel(h);
        h.startSequence().thenIdle(45).thenExecute(() -> {
            h.assertTrue(carousel.demand() == CarouselBlockEntity.POWER, "should be free");
            h.setBlock(AT.offset(2, 3, -2), Blocks.STONE);
        }).thenIdle(45).thenExecute(() -> h.assertTrue(carousel.demand() == 0 && carousel.problem() != null, "should be blocked")).thenSucceed();
    }
}
