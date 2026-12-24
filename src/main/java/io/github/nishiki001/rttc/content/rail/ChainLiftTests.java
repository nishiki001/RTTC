package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.TestPower;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ChainLiftTests {
    private static final int Z = 2;
    private static final BlockPos FOOT = new BlockPos(1, 2, Z), TOP = new BlockPos(4, 4, Z);

    private ChainLiftTests() {}

    private static void rail(GameTestHelper h, BlockPos pos, BlockState state) {
        h.setBlock(pos.below(), Blocks.STONE);
        h.setBlock(pos, state);
    }

    private static BlockState chain(RailShape shape) {
        return ModBlocks.CHAIN_LIFT_RAIL.get().defaultBlockState().setValue(StraightRailBlock.SHAPE, shape);
    }

    /** Two plain rails with a wall behind them, two chains that climb up to there, and a level one. From the top, because a slope needs what it leans on. */
    private static void hill(GameTestHelper h) {
        BlockState plain = Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.EAST_WEST);
        rail(h, TOP, plain);
        rail(h, TOP.east(), plain);
        h.setBlock(TOP.east(2), Blocks.STONE);
        rail(h, FOOT.east(2).above(), chain(RailShape.ASCENDING_EAST));
        rail(h, FOOT.east(), chain(RailShape.ASCENDING_EAST));
        rail(h, FOOT, chain(RailShape.EAST_WEST));
    }

    private static Minecart cart(GameTestHelper h, double x, double y) {
        Minecart cart = EntityType.MINECART.create(h.getLevel());
        cart.setPos(h.absoluteVec(new Vec3(x, y, Z + 0.5)));
        h.getLevel().addFreshEntity(cart);
        return cart;
    }

    private static double x(GameTestHelper h, Minecart cart) {
        return h.relativeVec(cart.position()).x;
    }

    /** The power climbs with the track, and the chain takes a cart that stands at the foot of the slope over the top. */
    @GameTest(template = "empty", timeoutTicks = 300)
    public static void chainPullsCartUp(GameTestHelper h) {
        hill(h);
        TestPower.turn(h, FOOT);
        BlockPos last = FOOT.east(2).above();
        Minecart cart = cart(h, 2.4, 2.5);
        h.startSequence().thenWaitUntil(() -> h.assertBlockProperty(last, KineticPart.TURNING, true)).thenExecute(() -> {
            KineticNetwork network = KineticNetworks.at(h.getLevel(), h.absolutePos(last));
            h.assertTrue(network.demand() == 3 * ChainLiftRailBlock.POWER, "3 rails need 60 Nm, not " + network.demand());
        }).thenWaitUntil(() -> h.assertTrue(x(h, cart) > TOP.getX() + 0.5 && h.relativeVec(cart.position()).y >= TOP.getY(), "should be above, is at " + h.relativeVec(cart.position())))
                .thenExecute(() -> h.setBlock(FOOT.east(), Blocks.AIR))
                .thenWaitUntil(() -> h.assertBlockProperty(last, KineticPart.TURNING, false)).thenSucceed();
    }

    /** Without power it stays where it is, alone or in a train. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void chainHoldsCart(GameTestHelper h) {
        hill(h);
        Minecart cart = cart(h, 3.4, 3.5);
        double[] at = new double[1];
        h.startSequence().thenIdle(20).thenExecute(() -> at[0] = x(h, cart)).thenIdle(80)
                .thenExecute(() -> h.assertTrue(at[0] > 3 && Math.abs(x(h, cart) - at[0]) < 0.05, "should stay at " + at[0] + ", is at " + x(h, cart))).thenSucceed();
    }

    /** The chain has the first cart, and that one takes the other with it. */
    @GameTest(template = "empty", timeoutTicks = 300)
    public static void chainPullsTrainUp(GameTestHelper h) {
        hill(h);
        Minecart first = cart(h, 2.9, 2.95), second = cart(h, 1.5, 2.0625);
        double[] at = new double[1];
        h.startSequence().thenIdle(3).thenExecute(() -> TrainTests.couple(h, second)).thenIdle(20).thenExecute(() -> at[0] = x(h, first)).thenIdle(60)
                .thenExecute(() -> {
                    h.assertTrue(at[0] > 2 && Math.abs(x(h, first) - at[0]) < 0.05, "should stay at " + at[0] + ", is at " + x(h, first));
                    TestPower.turn(h, FOOT);
                })
                .thenWaitUntil(() -> h.assertTrue(x(h, first) > TOP.getX() + 0.5 && x(h, second) > FOOT.getX() + 1.5, "should climb, are at " + x(h, first) + " and " + x(h, second))).thenSucceed();
    }
}
