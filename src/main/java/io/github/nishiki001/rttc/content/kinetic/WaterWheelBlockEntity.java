package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.RotorBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.HashSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

/**
 * Looks now and then at the eight places its paddles pass through. Water that flows along with them pushes; still water and water
 * that pushes both ways don't. Any clear push gives full power, so nobody has to count water levels.
 */
public class WaterWheelBlockEntity extends RotorBlockEntity {
    public static final int POWER = 200;
    public static final int CHECK_INTERVAL = 40;
    /** One paddle's place in slanted flow is just enough. */
    private static final double MIN_PUSH = 0.5;

    private enum State {
        NO_WATER, BOTH_WAYS, RUNNING, BLOCKED, TOO_CLOSE
    }

    private State state = State.NO_WATER;
    private boolean backwards;

    public WaterWheelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WATER_WHEEL.get(), pos, state, CHECK_INTERVAL, 45);
    }

    @Override
    public int supply() {
        return this.state == State.RUNNING ? POWER : 0;
    }

    @Override
    public int direction() {
        return this.backwards ? -1 : 1;
    }

    @Nullable
    @Override
    public Component problem() {
        return switch (this.state) {
            case RUNNING -> getBlockState().getValue(KineticPart.TURNING) && getBlockState().getValue(KineticPart.REVERSED) != this.backwards
                    ? Component.translatable("message.rttc.water_wheel.against") : null;
            case NO_WATER -> Component.translatable("message.rttc.water_wheel.no_water");
            case BOTH_WAYS -> Component.translatable("message.rttc.water_wheel.both_ways");
            case BLOCKED -> Component.translatable("message.rttc.water_wheel.blocked");
            case TOO_CLOSE -> Component.translatable("message.rttc.water_wheel.too_close");
        };
    }

    @Override
    protected boolean check(ServerLevel level) {
        BlockPos pos = this.worldPosition;
        for (int x = -3; x <= 3; x += 6) {
            for (int z = -3; z <= 3; z += 6) {
                if (KineticNetworks.loadedChunk(level, pos.offset(x, 0, z)) == null) {
                    return false;
                }
            }
        }
        Direction.Axis axis = getBlockState().getValue(WaterWheelBlock.AXIS);
        double push = 0;
        boolean pushed = false;
        State found = overlaps(level, axis) ? State.TOO_CLOSE : State.NO_WATER;
        for (BlockPos paddle : paddles(pos, axis)) {
            if (!level.getBlockState(paddle).getCollisionShape(level, paddle).isEmpty()) {
                found = State.BLOCKED;
                break;
            }
            double here = push(level, pos, paddle, axis);
            pushed |= Math.abs(here) >= MIN_PUSH;
            push += here;
        }
        if (found == State.NO_WATER && pushed) {
            found = Math.abs(push) >= MIN_PUSH ? State.RUNNING : State.BOTH_WAYS;
        }
        if (this.state != found || found == State.RUNNING && this.backwards != push < 0) {
            this.state = found;
            this.backwards = push < 0;
            setChanged();
        }
        return true;
    }

    /** The eight places around the axle. */
    private static Set<BlockPos> paddles(BlockPos pos, Direction.Axis axis) {
        Set<BlockPos> places = new HashSet<>();
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                if (a != 0 || b != 0) {
                    places.add(axis == Direction.Axis.X ? pos.offset(0, b, a) : pos.offset(a, b, 0));
                }
            }
        }
        return places;
    }

    private static boolean overlaps(ServerLevel level, Direction.Axis axis, BlockPos pos, BlockPos other) {
        Set<BlockPos> theirs = paddles(other, level.getBlockState(other).getValue(WaterWheelBlock.AXIS));
        return paddles(pos, axis).stream().anyMatch(theirs::contains);
    }

    private boolean overlaps(ServerLevel level, Direction.Axis axis) {
        BlockPos pos = this.worldPosition;
        for (BlockPos other : BlockPos.betweenClosed(pos.offset(-2, -2, -2), pos.offset(2, 2, 2))) {
            if (!other.equals(pos) && level.getBlockState(other).getBlock() instanceof WaterWheelBlock && overlaps(level, axis, pos, other)) {
                return true;
            }
        }
        return false;
    }

    /** How much the water at a paddle turns the wheel; the sign is the direction. */
    private static double push(ServerLevel level, BlockPos pos, BlockPos paddle, Direction.Axis axis) {
        FluidState fluid = level.getFluidState(paddle);
        if (!fluid.is(FluidTags.WATER)) {
            return 0;
        }
        boolean falling = !fluid.isSource() && fluid.hasProperty(FlowingFluid.FALLING) && fluid.getValue(FlowingFluid.FALLING);
        Vec3 flow = falling ? new Vec3(0, -1, 0) : fluid.getFlow(level, paddle);
        int up = paddle.getY() - pos.getY();
        return axis == Direction.Axis.X ? up * flow.z - (paddle.getZ() - pos.getZ()) * flow.y
                : (paddle.getX() - pos.getX()) * flow.y - up * flow.x;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("running", this.state == State.RUNNING); // so that shafts don't stop for a moment after loading
        tag.putBoolean("backwards", this.backwards);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.state = tag.getBoolean("running") ? State.RUNNING : State.NO_WATER;
        this.backwards = tag.getBoolean("backwards");
    }
}
