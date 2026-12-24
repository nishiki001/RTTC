package io.github.nishiki001.rttc.content.rail;

import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.phys.Vec3;

/**
 * Drives a {@link Train} by the {@link Schedule} in one of its locomotives: finds the way to the next stop, sets each junction just before the first cart
 * gets there, and looks for a new way when the train is somewhere else than it should be. Not saved: after a restart it looks again from where it stands.
 */
final class Autopilot {
    /** From the middle of a junction. Even the fastest train is seen between these two; further away it might still wait at a signal. */
    private static final double SET = 1.5, ON = 0.95;
    private static final double GONE = 2, PASSED = 0.55;
    private static final int TRY_AGAIN = 200, STUCK = 200, TOO_FAR = 30;

    @Nullable
    private Route route;
    @Nullable
    private RouteSearch search;
    @Nullable
    private RailMap.Trip trip;
    private String to = "";
    private int turn, wait, still;
    private boolean on, noWay;
    private double driven;

    /** Whether it knows where to go; if not, the train must stand still. Called every tick while an engine runs. */
    boolean knowsWay(ServerLevel level, List<AbstractMinecart> carts, Vec3 ahead, String stop, Predicate<GlobalPos> taken) {
        if (!stop.equals(this.to)) {
            forget();
            this.to = stop;
        }
        if (this.route != null) {
            return true;
        }
        if (this.wait > 0) {
            this.wait--;
            return false;
        }
        RailMap map = RailMap.of(level.getServer());
        if (this.search == null) {
            RouteSearch.Place front = end(level, carts.getFirst(), ahead);
            Vec3 behind = carts.size() == 1 ? ahead.scale(-1) : carts.getLast().position().subtract(carts.get(carts.size() - 2).position());
            RouteSearch.Place back = end(level, carts.getLast(), behind);
            if (front == null || back == null) {
                this.wait = TRY_AGAIN;
                return false;
            }
            this.trip = new RailMap.Trip(front, back, stop);
            Route known = map.route(this.trip, level.getGameTime());
            if (known != null && (!taken.test(known.goal()) || Stations.platforms(level.getServer(), stop).size() == 1)) {
                begin(known, carts);
                return true;
            }
            this.search = new RouteSearch(front, back, Stations.platforms(level.getServer(), stop), taken);
        }
        if (this.search.tick()) {
            Route found = this.search.route();
            this.search = null;
            this.noWay = found == null;
            if (found == null) {
                this.wait = TRY_AGAIN;
            } else {
                map.remember(this.trip, found, level.getGameTime());
                begin(found, carts);
            }
        }
        return this.route != null;
    }

    /** The rail under a cart, and the end of it that is behind when it goes that way. */
    @Nullable
    private static RouteSearch.Place end(ServerLevel level, AbstractMinecart cart, Vec3 way) {
        BlockPos rail = cart.getCurrentRailPosition();
        if (!BaseRailBlock.isRail(level, rail)) {
            return null;
        }
        Direction behind = null;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (Rails.leads(level, rail, side) && (behind == null || along(way, side) < along(way, behind))) {
                behind = side;
            }
        }
        return new RouteSearch.Place(level, rail, behind);
    }

    private static double along(Vec3 way, Direction side) {
        return way.x * side.getStepX() + way.z * side.getStepZ();
    }

    private void begin(Route route, List<AbstractMinecart> carts) {
        this.route = route;
        this.turn = 0;
        this.still = 0;
        this.driven = 0;
        this.on = false;
        if (route.back()) {
            carts.forEach(cart -> {
                if (cart instanceof Locomotive engine) {
                    engine.turnAround();
                }
            });
        }
    }

    /** It has arrived, or has been sent somewhere else. */
    void forget() {
        this.route = null;
        this.search = null;
        this.wait = 0;
        this.noWay = false;
    }

    /** After the train has moved by itself, not while it waits for a signal. */
    void steer(ServerLevel level, AbstractMinecart first, double moved) {
        if (this.route == null) {
            return;
        }
        this.still = moved > 0 ? 0 : this.still + 1;
        this.driven += moved;
        if (this.still > STUCK || this.driven > this.route.length() + TOO_FAR) {
            lost(level);
            return;
        }
        if (this.turn >= this.route.turns().size()) {
            return;
        }
        Route.Turn next = this.route.turns().get(this.turn);
        if (!next.junction().dimension().equals(level.dimension())) {
            return; // it comes behind a portal
        }
        BlockPos junction = next.junction().pos();
        Vec3 away = first.position().subtract(Vec3.atBottomCenterOf(junction));
        double distance = away.horizontalDistance();
        if (Math.abs(away.y) > 1.5 || distance > SET) {
            if (this.on && distance > GONE) {
                lost(level);
            }
            return;
        }
        this.on |= distance < ON;
        if (this.on && along(away, next.to()) > PASSED) {
            this.on = false;
            this.turn++;
            steer(level, first, 0); // the next one may be close
        } else if (Rails.junction(level, junction).containsAll(List.of(next.from(), next.to()))) {
            Rails.set(level, junction, next.from(), next.to());
        } else {
            lost(level); // somebody has changed the rails
        }
    }

    /** Before a signal that lets nobody through: it looks for another way, but not every tick. */
    void leaveRoute() {
        if (this.route != null) {
            this.route = null;
            this.wait = 0;
        }
    }

    private void lost(ServerLevel level) {
        RailMap.of(level.getServer()).forget(this.route);
        forget();
    }

    @Nullable
    GlobalPos goal() {
        return this.route == null ? null : this.route.goal();
    }

    /** Blocks to the next stop, or -1 if it doesn't know the way yet. */
    double left() {
        return this.route == null ? -1 : Math.max(0, this.route.length() - this.driven);
    }

    Component describe(String stop) {
        return Component.translatable("message.rttc.schedule." + (this.noWay ? "no_way" : "next"), stop);
    }
}
