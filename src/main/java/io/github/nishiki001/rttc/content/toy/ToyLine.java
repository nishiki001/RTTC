package io.github.nishiki001.rttc.content.toy;

import io.github.nishiki001.rttc.content.toy.ToyRailsBlock.Track;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** The toy rails that a train can reach from where it was put down, and where on them it is after so many blocks. A ring is driven round and round, any other line up and down. */
public final class ToyLine {
    /** In rails. */
    static final int LONGEST = 256;
    private static final double CURVE = Math.PI / 4;

    /** One rail of the line, with the sides where it is entered and left. */
    private record Step(BlockPos pos, Direction from, Direction to) {
        double length() {
            return this.from.getAxis() == this.to.getAxis() ? 1 : CURVE;
        }

        /** On the ground in the middle of the track, part of the way through. */
        Vec3 at(double part) {
            Vec3 middle = Vec3.atBottomCenterOf(this.pos), in = Vec3.atLowerCornerOf(this.from.getNormal()).scale(0.5), out = Vec3.atLowerCornerOf(this.to.getNormal()).scale(0.5);
            if (this.from.getAxis() == this.to.getAxis()) {
                return middle.add(in.scale(1 - 2 * part));
            }
            double angle = part * Math.PI / 2; // around the corner between both sides
            return middle.add(in).add(out).subtract(out.scale(Math.cos(angle))).subtract(in.scale(Math.sin(angle)));
        }
    }

    private final List<Step> steps;
    private final double[] ends;
    private final boolean ring;

    private ToyLine(List<Step> steps, boolean ring) {
        this.steps = steps;
        this.ring = ring;
        this.ends = new double[steps.size()];
        double length = 0;
        for (int i = 0; i < this.ends.length; i++) {
            this.ends[i] = length += steps.get(i).length();
        }
    }

    /** Null if there are no rails at pos. */
    static ToyLine from(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof ToyRailsBlock)) {
            return null;
        }
        Track track = state.getValue(ToyRailsBlock.TRACK);
        Step start = new Step(pos.immutable(), track.one, track.other);
        Deque<Step> steps = new ArrayDeque<>();
        steps.add(start);
        for (Step next = next(level, start); next != null; next = next(level, next)) {
            if (next.equals(start)) {
                return new ToyLine(new ArrayList<>(steps), true);
            }
            if (steps.size() == LONGEST) {
                break;
            }
            steps.addLast(next);
        }
        Step back = next(level, new Step(start.pos, start.to, start.from));
        for (; back != null && steps.size() < LONGEST; back = next(level, back)) {
            steps.addFirst(new Step(back.pos, back.to, back.from));
        }
        return new ToyLine(new ArrayList<>(steps), false);
    }

    private static Step next(BlockGetter level, Step step) {
        BlockPos pos = step.pos.relative(step.to);
        BlockState state = level.getBlockState(pos);
        Direction from = step.to.getOpposite();
        if (!(state.getBlock() instanceof ToyRailsBlock) || !state.getValue(ToyRailsBlock.TRACK).leads(from)) {
            return null;
        }
        return new Step(pos, from, state.getValue(ToyRailsBlock.TRACK).through(from));
    }

    public boolean isRing() {
        return this.ring;
    }

    public int rails() {
        return this.steps.size();
    }

    public double length() {
        return this.ends[this.ends.length - 1];
    }

    /** Where something is that has driven so far, and so much behind the front of a train that is as long as given. */
    public Vec3 at(double driven, double behind, double train) {
        double length = length();
        double place;
        if (this.ring) {
            place = Mth.positiveModulo(driven - behind, length);
        } else {
            double free = Math.max(0, length - train), there = free == 0 ? 0 : Mth.positiveModulo(driven, 2 * free);
            place = Mth.clamp(Math.min(length, train) + (there > free ? 2 * free - there : there) - behind, 0, length);
        }
        int i = 0;
        while (i < this.ends.length - 1 && this.ends[i] < place) {
            i++;
        }
        Step step = this.steps.get(i);
        return step.at(1 - (this.ends[i] - place) / step.length());
    }
}
