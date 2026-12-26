package io.github.nishiki001.rttc.content.games;

import io.github.nishiki001.rttc.RTTC;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class GamesTests {
    private static final BlockPos AT = new BlockPos(3, 2, 6);

    private GamesTests() {}

    private static void shoot(GameTestHelper h, Player player, BlockPos duck) {
        Snowball ball = new Snowball(h.getLevel(), player);
        BlockPos pos = h.absolutePos(duck);
        h.getLevel().getBlockState(pos).onProjectileHit(h.getLevel(), h.getBlockState(duck), new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false), ball);
    }
    /** As fast as its trim it goes down evenly, one block for eight forward. Much faster, it goes over its back. On the Moon it falls like a stone. */
    @GameTest(template = "empty")
    public static void gliderFliesByItself(GameTestHelper h) {
        double far = 0, down = 0;
        Gliding soft = new Gliding(Gliding.TRIM, -0.12), hard = new Gliding(Gliding.TRIM * 2.2, 0), moon = new Gliding(Gliding.TRIM, 0);
        double steepest = 0;
        for (int tick = 0; tick < 200; tick++) {
            soft.step(1, true);
            hard.step(1, true);
            moon.step(1 / 6.0, false);
            far += soft.forward();
            down -= soft.up();
            steepest = Math.max(steepest, hard.climb);
        }
        h.assertTrue(far > 50 && Math.abs(far / down - 8) < 1.5, "should glide 8 to 1, went " + far + " and down " + down);
        h.assertTrue(steepest > Math.PI, "should turn a loop, got to " + steepest);
        h.assertTrue(moon.up() < -1 && moon.climb < -1, "nothing carries it without air");
        h.succeed();
    }
}
