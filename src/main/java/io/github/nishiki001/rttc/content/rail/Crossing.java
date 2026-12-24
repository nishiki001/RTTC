package io.github.nishiki001.rttc.content.rail;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Takes a whole train through a portal in one tick, as soon as its first cart touches it. All carts come out on the first rail behind the other portal,
 * one in the other, and spread out by themselves when the train drives on.
 */
final class Crossing {
    /** How far from where a cart would come out the rails may begin: to the sides, down and up. */
    private static final int ASIDE = 3, BELOW = 3, ABOVE = 1;
    static final String LOADING = "loading";
    private static final double RAIL_HEIGHT = 0.0625, SLOW = 0.1;

    private Crossing() {}

    /** Returns what is wrong, or null if the train is gone. */
    @Nullable
    static String cross(Trains trains, ServerLevel level, Train train) {
        AbstractMinecart first = train.carts.getFirst();
        Direction way = train.direction();
        Vec3 motion = first.getDeltaMovement();
        first.setDeltaMovement(Vec3.atLowerCornerOf(way.getNormal()).scale(SLOW)); // the portal turns it like the train
        DimensionTransition exit = first.portalProcess == null ? null : first.portalProcess.getPortalDestination(level, first);
        first.setDeltaMovement(motion);
        if (exit == null) {
            return "no_rails";
        }
        ServerLevel there = exit.newLevel();
        RailMap.Gate out = rail(there, BlockPos.containing(exit.pos()), Direction.getNearest(exit.speed().x, 0, exit.speed().z));
        if (out == null) {
            return "no_rails";
        }
        BlockPos rail = out.rail().pos();
        if (!there.areEntitiesLoaded(ChunkPos.asLong(rail))) { // they come later than the blocks
            RouteSearch.load(there, rail);
            return LOADING;
        }
        if (!there.getEntitiesOfClass(AbstractMinecart.class, new AABB(rail).inflate(0.5)).isEmpty()) {
            return "not_free";
        }
        Vec3 ahead = Vec3.atLowerCornerOf(out.way().getNormal());
        DimensionTransition transition = new DimensionTransition(there, Vec3.atBottomCenterOf(rail).add(0, RAIL_HEIGHT, 0), ahead.scale(train.speed()), out.way().toYRot(), 0,
                exit.postDimensionTransition());
        BlockPos last = first.getCurrentRailPosition();
        RailMap.Gate in = new RailMap.Gate(GlobalPos.of(level.dimension(), BaseRailBlock.isRail(level, last) ? last : last.relative(way.getOpposite())), way);
        if (RailMap.of(level.getServer()).link(in, out)) {
            train.autopilot.forget();
            Signals.of(level).forgetLinks();
            Signals.of(there).forgetLinks();
        }
        train.turnCarts(ahead);
        List<AbstractMinecart> arrived = new ArrayList<>();
        trains.sendAway(() -> {
            for (AbstractMinecart cart : List.copyOf(train.carts)) {
                if (cart.changeDimension(transition) instanceof AbstractMinecart moved) {
                    moved.portalProcess = null;
                    moved.setPortalCooldown(0); // it isn't in the portal, and may have to go back soon
                    arrived.add(moved);
                }
            }
        });
        if (!arrived.isEmpty()) {
            Trains.in(there).arrive(new Train(arrived, false, train, ahead));
            Signals.of(there).arrive(arrived.getFirst(), rail, out.way());
        }
        return null;
    }

    /** The closest rail next to the portal, from which a train can drive on: rather straight on, else back out on the same side. */
    @Nullable
    private static RailMap.Gate rail(ServerLevel level, BlockPos portal, Direction ahead) {
        for (Direction way : new Direction[] {ahead, ahead.getOpposite()}) {
            for (int i = 0; i <= 2 * ASIDE; i++) {
                BlockPos beside = portal.relative(way).relative(way.getClockWise(), i % 2 == 0 ? i / 2 : -(i + 1) / 2);
                for (int y = ABOVE; y >= -BELOW; y--) {
                    BlockPos pos = beside.above(y);
                    if (BaseRailBlock.isRail(level, pos) && Rails.leads(level, pos, way.getOpposite())) {
                        return new RailMap.Gate(GlobalPos.of(level.dimension(), pos), way);
                    }
                }
            }
        }
        return null;
    }
}
