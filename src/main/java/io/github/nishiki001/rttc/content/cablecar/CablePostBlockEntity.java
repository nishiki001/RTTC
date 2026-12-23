package io.github.nishiki001.rttc.content.cablecar;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.rope.RopeEnd;
import io.github.nishiki001.rttc.rope.RopeLine;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A pylon, or a station at the end. Between two of them hang two ropes next to each other: cabins keep to the right. */
public class CablePostBlockEntity extends RopeEnd {
    static final int LONGEST = 64;
    /** From the middle of a post to each rope, and how far the ropes hang down. */
    public static final double ASIDE = 1.5;
    private static final double SAG = 0.02;
    /** Horizontal blocks between two posts, and how close to one of them something may be in the way: a platform, or the ground. */
    private static final int SHORTEST = 6, NEAR = 5;
    /** The cosine of the sharpest bend at a pylon. */
    private static final double BEND = 0.4;

    CablePostBlockEntity(BlockPos pos, BlockState state, int most) {
        super(ModBlockEntities.CABLE_POST.get(), pos, state, most, LONGEST);
    }

    /** Both blocks share a type, or a rope could not lead from one to the other. */
    public static CablePostBlockEntity create(BlockPos pos, BlockState state) {
        return state.getBlock() instanceof CableCarStationBlock ? new CableCarStationBlockEntity(pos, state) : new CablePostBlockEntity(pos, state, 2);
    }

    @Override
    protected boolean takes(ItemStack rope) {
        return rope.is(ModItems.STEEL_ROPE);
    }

    private static Vec3 flat(BlockPos way) {
        return new Vec3(way.getX(), 0, way.getZ()).normalize();
    }

    private static Vec3 rightOf(Vec3 way) {
        return new Vec3(-way.z, 0, way.x);
    }

    /** Across the ropes, one block long, or zero without any. At a bend it halves the angle. */
    public Vec3 across() {
        List<Rope> ropes = ropes();
        if (ropes.isEmpty()) {
            return Vec3.ZERO;
        }
        Vec3 way = flat(ropes.getFirst().way());
        return rightOf(ropes.size() == 1 ? way : way.subtract(flat(ropes.get(1).way())).normalize());
    }

    /** To the right of whoever travels this way past a post. */
    private static Vec3 right(Level level, BlockPos post, Vec3 way) {
        Vec3 right = rightOf(way);
        if (level.isLoaded(post) && level.getBlockEntity(post) instanceof CablePostBlockEntity end && !end.ropes().isEmpty()) {
            Vec3 across = end.across();
            return across.dot(right) < 0 ? across.reverse() : across;
        }
        return right;
    }

    /** The rope that a cabin hangs on, from one post to the next. */
    static RopeLine lane(Level level, BlockPos from, BlockPos to) {
        Vec3 way = flat(to.subtract(from));
        return lane(from, to, right(level, from, way), right(level, to, way));
    }

    private static RopeLine lane(BlockPos from, BlockPos to, Vec3 rightFrom, Vec3 rightTo) {
        RopeLine middle = RopeLine.between(from, to);
        return new RopeLine(middle.from().add(rightFrom.scale(ASIDE)), middle.to().add(rightTo.scale(ASIDE)), SAG);
    }

    @Override
    public List<RopeLine> lines(BlockPos other) {
        return List.of(lane(this.level, this.worldPosition, other), lane(this.level, other, this.worldPosition));
    }

    @Nullable
    @Override
    protected String objection(ServerLevel level, RopeEnd other) {
        BlockPos way = other.getBlockPos().subtract(this.worldPosition);
        double across = Math.sqrt(way.getX() * way.getX() + way.getZ() * way.getZ());
        if (across < SHORTEST) {
            return "too_close";
        }
        if (Math.abs(way.getY()) > across) {
            return "too_steep";
        }
        if (bendsTooMuch(way) || ((CablePostBlockEntity) other).bendsTooMuch(BlockPos.ZERO.subtract(way))) {
            return "too_sharp";
        }
        Vec3 right = rightOf(flat(way));
        for (Vec3 side : List.of(right, right.reverse())) {
            RopeLine lane = lane(this.worldPosition, other.getBlockPos(), side, side);
            double length = lane.length();
            for (double at = NEAR; at <= length - NEAR; at++) {
                if (!hasRoom(level, lane.at(at / length))) {
                    return "in_the_way";
                }
            }
        }
        return null;
    }

    private boolean bendsTooMuch(BlockPos way) {
        return !ropes().isEmpty() && flat(ropes().getFirst().way()).dot(flat(way)) > -BEND;
    }

    /** Whether something is too close to both posts to count. */
    static boolean isNearPost(double way, double length) {
        return way < NEAR || way > length - NEAR;
    }

    /** For a cabin that hangs here on its rope. */
    static boolean hasRoom(Level level, Vec3 rope) {
        return level.noBlockCollision(null, new AABB(rope.x - CableCar.WIDTH / 2, rope.y - CableCar.HANGS, rope.z - CableCar.WIDTH / 2,
                rope.x + CableCar.WIDTH / 2, rope.y - 0.2, rope.z + CableCar.WIDTH / 2));
    }

    void clientTick() {}
}
