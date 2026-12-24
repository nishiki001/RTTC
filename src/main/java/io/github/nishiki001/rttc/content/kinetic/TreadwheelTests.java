package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class TreadwheelTests {
    private static final BlockPos AT = new BlockPos(3, 4, 4), SHAFT = AT.east(), BELOW = AT.below(2);

    private TreadwheelTests() {}

    /** It catches a husk, which only runs when there is a villager; a block in the wheel stops it, and sneaking lets it go for good. */
    @GameTest(template = "empty", timeoutTicks = 400, batch = "treadwheel")
    public static void monsterRunsAfterVillager(GameTestHelper h) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        h.setBlock(AT, ModBlocks.TREADWHEEL.get().defaultBlockState().setValue(TreadwheelBlock.AXIS, Direction.Axis.X));
        h.setBlock(SHAFT, ModBlocks.SHAFTS.get(KineticMaterial.WOOD).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        TreadwheelBlockEntity wheel = h.getBlockEntity(AT);
        Mob cow = h.spawnWithNoFreeWill(EntityType.COW, BELOW), husk = h.spawnWithNoFreeWill(EntityType.HUSK, BELOW);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        BlockPos wall = BELOW.north(2);
        h.startSequence().thenWaitUntil(() -> h.assertTrue(husk.position().distanceTo(wheel.place()) < 0.01, "should be in the wheel")).thenIdle(25).thenExecute(() -> {
            h.assertTrue(wheel.supply() == 0 && wheel.problem() != null, "nobody to run after");
            h.assertTrue(cow.position().distanceTo(wheel.place()) > 0.1, "a cow is no monster");
            h.spawnWithNoFreeWill(EntityType.VILLAGER, BELOW.east(3));
        }).thenWaitUntil(() -> h.assertBlockProperty(SHAFT, KineticPart.TURNING, true)).thenExecute(() -> {
            h.assertTrue(wheel.supply() == TreadwheelBlockEntity.POWER && wheel.problem() == null, "runs");
            h.setBlock(wall, Blocks.STONE);
        }).thenWaitUntil(() -> h.assertBlockProperty(SHAFT, KineticPart.TURNING, false)).thenExecute(() -> {
            h.assertTrue(wheel.supply() == 0, "a stone in the wheel");
            h.setBlock(wall, Blocks.AIR);
        }).thenWaitUntil(() -> h.assertBlockProperty(SHAFT, KineticPart.TURNING, true)).thenExecute(() -> {
            player.setShiftKeyDown(true);
            h.useBlock(AT, player);
            husk.setPos(husk.position().add(new Vec3(0.3, 0, 0)));
        }).thenIdle(30).thenExecute(() -> h.assertTrue(wheel.supply() == 0 && husk.isAlive() && husk.position().distanceTo(wheel.place()) > 0.1, "let go")).thenSucceed();
    }

    /** One that is gone is forgotten, so that the next one can be caught. */
    @GameTest(template = "empty", timeoutTicks = 200, batch = "treadwheel_2")
    public static void deadRunnerIsForgotten(GameTestHelper h) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        h.setBlock(AT, ModBlocks.TREADWHEEL.get().defaultBlockState().setValue(TreadwheelBlock.AXIS, Direction.Axis.Z));
        TreadwheelBlockEntity wheel = h.getBlockEntity(AT);
        h.spawnWithNoFreeWill(EntityType.VILLAGER, BELOW.north(3));
        Mob first = h.spawnWithNoFreeWill(EntityType.HUSK, BELOW);
        Mob[] second = new Mob[1];
        h.startSequence().thenWaitUntil(() -> h.assertTrue(wheel.supply() > 0, "runs")).thenExecute(first::discard).thenWaitUntil(() -> h.assertTrue(wheel.supply() == 0, "gone"))
                .thenExecute(() -> second[0] = h.spawnWithNoFreeWill(EntityType.HUSK, BELOW)).thenWaitUntil(() -> h.assertTrue(wheel.supply() > 0 && second[0].isAlive(), "the next one")).thenSucceed();
    }
}
