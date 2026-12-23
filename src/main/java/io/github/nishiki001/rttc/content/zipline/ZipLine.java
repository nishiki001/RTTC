package io.github.nishiki001.rttc.content.zipline;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** The rope between two posts: the same curve for whoever draws it and whoever rides on it. */
public record ZipLine(Vec3 from, Vec3 to) {
    /** In blocks. */
    public static final int LONGEST = 64;
    /** Where the rope is tied, above the bottom of a post. */
    private static final double KNOT = 0.9;
    /** How far it hangs down in the middle, for each block of its length. */
    private static final double SAG = 0.03;

    public static ZipLine between(BlockPos from, BlockPos to) {
        return new ZipLine(Vec3.atBottomCenterOf(from).add(0, KNOT, 0), Vec3.atBottomCenterOf(to).add(0, KNOT, 0));
    }

    public double length() {
        return this.from.distanceTo(this.to);
    }

    /** part goes from 0 to 1. */
    public Vec3 at(double part) {
        return this.from.lerp(this.to, part).subtract(0, 4 * part * (1 - part) * SAG * length(), 0);
    }

    /** Whether no block is in the way of the rope. The posts themselves don't count. */
    boolean isFree(Level level) {
        int steps = Mth.ceil(length());
        BlockPos first = BlockPos.containing(this.from), last = BlockPos.containing(this.to);
        for (int i = 0; i < steps; i++) {
            Vec3 start = at((double) i / steps), end = at((i + 1.0) / steps);
            HitResult hit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
            BlockPos pos = BlockPos.containing(hit.getLocation().add(end.subtract(start).normalize().scale(0.01)));
            if (hit.getType() != HitResult.Type.MISS && !pos.equals(first) && !pos.equals(last)) {
                return false;
            }
        }
        return true;
    }
}
