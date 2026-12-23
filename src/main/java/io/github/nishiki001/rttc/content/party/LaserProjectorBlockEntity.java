package io.github.nishiki001.rttc.content.party;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Where the beams go. All of it follows from the level's time, so projectors dance together and nothing is saved or sent. */
public class LaserProjectorBlockEntity extends BlockEntity {
    public static final int BEAMS = 8, RANGE = 32;
    /** Ticks that a figure lasts, and those at its end in which it turns into the next one. */
    private static final int FIGURE = 200, CHANGE = 20;
    private static final int FIGURES = 4;
    private static final double LENS = 0.51;

    private final double[] lengths = new double[BEAMS];
    private long measured = Long.MIN_VALUE;

    public LaserProjectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LASER_PROJECTOR.get(), pos, state);
    }

    public Vec3 lens() {
        return Vec3.atCenterOf(this.worldPosition).relative(getBlockState().getValue(LaserProjectorBlock.FACING), LENS);
    }

    /** time is in ticks, the result one block long. */
    public Vec3 direction(int beam, double time) {
        int figure = Mth.floor(time / FIGURE);
        double into = Mth.clamp((time - figure * (double) FIGURE - (FIGURE - CHANGE)) / CHANGE, 0, 1);
        Vec3 aim = aim(Math.floorMod(figure, FIGURES), beam, time).lerp(aim(Math.floorMod(figure + 1, FIGURES), beam, time), into);
        Direction facing = getBlockState().getValue(LaserProjectorBlock.FACING);
        Direction right = facing.getAxis().isVertical() ? Direction.EAST : facing.getClockWise(), up = facing.getAxis().isVertical() ? Direction.SOUTH : Direction.UP;
        return new Vec3(facing.step()).add(new Vec3(right.step()).scale(aim.x)).add(new Vec3(up.step()).scale(aim.y)).normalize();
    }

    /** How far to the right and up it points, for one block ahead. */
    private static Vec3 aim(int figure, int beam, double time) {
        double across = (beam - (BEAMS - 1) / 2.0) / BEAMS * 2, round = Mth.TWO_PI * beam / BEAMS;
        return switch (figure) {
            case 0 -> { // a cone that breathes
                double wide = 0.55 + 0.25 * Math.sin(time * 0.05);
                yield new Vec3(Math.cos(round + time * 0.04) * wide, Math.sin(round + time * 0.04) * wide, 0);
            }
            case 1 -> new Vec3(across, 0.6 * Math.sin(time * 0.06), 0); // a fan that nods
            case 2 -> new Vec3(across, 0.5 * Math.sin(time * 0.09 + beam * 0.8), 0); // a wave
            default -> { // two fans that cross
                double swing = 0.7 * Math.sin(time * 0.07);
                yield beam % 2 == 0 ? new Vec3(across * 0.8 + swing, 0.3, 0) : new Vec3(across * 0.8 - swing, -0.3, 0);
            }
        };
    }

    /** In blocks, up to what is in its way. Looks for that once a tick at most. */
    public double length(int beam) {
        long now = this.level.getGameTime();
        if (now != this.measured) {
            this.measured = now;
            Vec3 lens = lens();
            for (int i = 0; i < BEAMS; i++) {
                Vec3 end = lens.add(direction(i, now).scale(RANGE));
                this.lengths[i] = this.level.clip(new ClipContext(lens, end, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty())).getLocation().distanceTo(lens);
            }
        }
        return this.lengths[beam];
    }
}
