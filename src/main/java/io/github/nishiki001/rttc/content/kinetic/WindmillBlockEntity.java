package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.RotorBlock;
import io.github.nishiki001.rttc.kinetic.RotorBlockEntity;
import io.github.nishiki001.rttc.registry.ModAttachments;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/** Looks now and then at the place its sails sweep and the air in front and behind, and asks {@link Wind} what that is worth. */
public class WindmillBlockEntity extends RotorBlockEntity {
    /** Twice a water wheel's, which is what makes it worth the trouble. */
    public static final int SPEED = 2;
    private static final int CHECK_INTERVAL = 100;
    static final int RADIUS = 4;
    /** Also counts the corners the sails brush past. */
    private static final int RADIUS_SQUARED = 20;
    private static final int VIEW = 16, VIEW_FROM = 3;
    /** Four lines of sight in both directions. */
    static final int ALL_SPACE = 4 * 2 * VIEW;

    private enum State {
        RUNNING, NO_WIND, BLOCKED, TOO_CLOSE
    }

    private record Factors(double height, double space, double neighbours, double weather, double gusts) {
        int power() {
            return Wind.power(this.height, this.space, this.neighbours, this.weather, this.gusts);
        }
    }

    private State state = State.RUNNING;
    private int power;
    @Nullable
    private Factors factors; // null until the first check

    public WindmillBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WINDMILL.get(), pos, state, CHECK_INTERVAL, 90);
    }

    @Override
    public int supply() {
        return this.power;
    }

    @Override
    public int speed() {
        return SPEED;
    }

    @Nullable
    @Override
    public Component problem() {
        return switch (this.state) {
            case RUNNING -> null;
            case NO_WIND -> Component.translatable("message.rttc.windmill.no_wind");
            case BLOCKED -> Component.translatable("message.rttc.windmill.blocked");
            case TOO_CLOSE -> Component.translatable("message.rttc.windmill.too_close");
        };
    }

    @Nullable
    @Override
    public Component details() {
        Factors f = this.factors;
        return f == null ? null : Component.translatable("message.rttc.windmill.factors", this.power, percent(f.height), percent(f.space),
                percent(f.neighbours), percent(f.weather), percent(f.gusts));
    }

    private static long percent(double factor) {
        return Math.round(100 * factor);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level instanceof ServerLevel) {
            this.level.getData(ModAttachments.WINDMILLS).add(this.worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (this.level instanceof ServerLevel) {
            this.level.getData(ModAttachments.WINDMILLS).remove(this.worldPosition);
        }
    }

    @Override
    protected boolean check(ServerLevel level) {
        Direction.Axis axis = getBlockState().getValue(RotorBlock.AXIS);
        State found = State.RUNNING;
        Factors factors = null;
        if (!level.dimensionType().hasSkyLight() || Planet.of(level) != null) {
            found = State.NO_WIND;
        } else {
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            for (int up = -RADIUS; up <= RADIUS && found == State.RUNNING; up++) {
                for (int side = -RADIUS; side <= RADIUS; side++) {
                    if (up * up + side * side <= RADIUS_SQUARED && (up != 0 || side != 0)) {
                        Boolean free = isFree(level, at(pos, axis, 0, up, side));
                        if (free == null) {
                            return false;
                        }
                        if (!free) {
                            found = State.BLOCKED;
                            break;
                        }
                    }
                }
            }
            double stolen = 0;
            for (BlockPos other : level.getData(ModAttachments.WINDMILLS)) {
                if (!other.equals(this.worldPosition) && other.closerThan(this.worldPosition, Wind.REACH)) {
                    if (found == State.RUNNING && touches(level, axis, other)) {
                        found = State.TOO_CLOSE;
                    }
                    stolen += Wind.stolen(Math.sqrt(other.distSqr(this.worldPosition)));
                }
            }
            if (found == State.RUNNING) {
                int space = space(level, axis, pos);
                if (space < 0) {
                    return false;
                }
                factors = new Factors(Wind.height(this.worldPosition.getY()), Wind.space(space, ALL_SPACE), Wind.neighbours(stolen),
                        Wind.weather(level.isRaining(), level.isThundering()), Wind.gusts(level.getGameTime()));
            }
        }
        this.state = found;
        this.factors = factors;
        int power = factors == null ? 0 : factors.power();
        if (this.power != power) {
            this.power = power;
            level.blockEntityChanged(this.worldPosition); // only to be saved
        }
        return true;
    }

    /** Free blocks along the lines of sight, or -1 if one leaves the loaded chunks. */
    private int space(ServerLevel level, Direction.Axis axis, BlockPos.MutableBlockPos pos) {
        int count = 0;
        for (int line = 0; line < 4; line++) {
            int up = line == 0 ? VIEW_FROM : line == 1 ? -VIEW_FROM : 0, side = line == 2 ? VIEW_FROM : line == 3 ? -VIEW_FROM : 0;
            for (int way = -1; way <= 1; way += 2) {
                for (int i = 1; i <= VIEW; i++) {
                    Boolean free = isFree(level, at(pos, axis, way * i, up, side));
                    if (free == null) {
                        return -1;
                    }
                    if (!free) {
                        break;
                    }
                    count++;
                }
            }
        }
        return count;
    }

    private BlockPos at(BlockPos.MutableBlockPos pos, Direction.Axis axis, int along, int up, int side) {
        return axis == Direction.Axis.X ? pos.setWithOffset(this.worldPosition, along, up, side) : pos.setWithOffset(this.worldPosition, side, up, along);
    }

    /** Null if it isn't loaded. */
    @Nullable
    private static Boolean isFree(ServerLevel level, BlockPos pos) {
        LevelChunk chunk = KineticNetworks.loadedChunk(level, pos);
        if (chunk == null) {
            return null;
        }
        BlockState state = chunk.getBlockState(pos);
        return state.isAir() || state.getFluidState().isEmpty() && state.getCollisionShape(level, pos).isEmpty();
    }

    /** Whether the sails of both would sweep the same place. */
    private boolean touches(ServerLevel level, Direction.Axis axis, BlockPos other) {
        LevelChunk chunk = KineticNetworks.loadedChunk(level, other);
        if (chunk == null) {
            return false; // asleep, and must stay so
        }
        Direction.Axis otherAxis = chunk.getBlockState(other).getOptionalValue(RotorBlock.AXIS).orElse(axis);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int up = -RADIUS; up <= RADIUS; up++) {
            for (int side = -RADIUS; side <= RADIUS; side++) {
                if (up * up + side * side <= RADIUS_SQUARED) {
                    at(pos, axis, 0, up, side);
                    int along = otherAxis == Direction.Axis.X ? pos.getX() - other.getX() : pos.getZ() - other.getZ();
                    if (along == 0 && pos.distSqr(other) <= RADIUS_SQUARED) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("power", this.power); // so that shafts don't stop for a moment after loading
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.power = tag.getInt("power");
    }
}
