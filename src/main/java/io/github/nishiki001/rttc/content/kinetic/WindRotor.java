package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.registry.ModAttachments;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

/**
 * The wheel of a windmill or a wind turbine. It looks at the place that it sweeps and at the air in front and behind, and asks {@link Wind} what
 * that is worth. All of them are known to their level, because they take each other's wind.
 *
 * @param viewFrom how far from the hub its lines of sight are
 * @param mast     whether it stands on something, which is no obstacle: then it doesn't look below the hub
 */
public record WindRotor(Direction.Axis axis, int radius, int viewFrom, boolean mast) {
    /** How far it looks to the front and to the back. */
    private static final int VIEW = 16;

    public enum State {
        RUNNING, NO_WIND, BLOCKED, TOO_CLOSE;

        @Nullable
        public Component problem() {
            return switch (this) {
                case RUNNING -> null;
                case NO_WIND -> Component.translatable("message.rttc.windmill.no_wind");
                case BLOCKED -> Component.translatable("message.rttc.windmill.blocked");
                case TOO_CLOSE -> Component.translatable("message.rttc.windmill.too_close");
            };
        }
    }

    public record Factors(double height, double space, double neighbours, double weather, double gusts) {
        /** Of a windmill, in Nm. */
        int power() {
            return Wind.power(this.height, this.space, this.neighbours, this.weather, this.gusts);
        }

        /** Of the most that there can be in clear weather. */
        public double all() {
            return this.height * this.space * this.neighbours * this.weather * this.gusts;
        }

        /** After how much it makes, all of them in percent. */
        public Component text(String key, int made) {
            return Component.translatable(key, made, percent(this.height), percent(this.space), percent(this.neighbours), percent(this.weather), percent(this.gusts));
        }

        private static long percent(double factor) {
            return Math.round(100 * factor);
        }
    }

    /** The factors are only there while it runs. */
    public record Found(State state, @Nullable Factors factors) {}

    public void join(ServerLevel level, BlockPos hub) {
        level.getData(ModAttachments.WIND_ROTORS).put(hub, this);
    }

    public static void leave(ServerLevel level, BlockPos hub) {
        level.getData(ModAttachments.WIND_ROTORS).remove(hub);
    }

    /** All blocks that it can see. */
    int allSpace() {
        return lines() * 2 * VIEW;
    }

    private int lines() {
        return this.mast ? 3 : 4;
    }

    /** Also counts the corners that it brushes past. */
    private int radiusSquared() {
        return this.radius * (this.radius + 1);
    }

    /** Null if some of the surroundings aren't loaded. */
    @Nullable
    public Found look(ServerLevel level, BlockPos hub) {
        if (!Wind.blows(level)) {
            return new Found(State.NO_WIND, null);
        }
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int up = -this.radius; up <= this.radius; up++) {
            for (int side = -this.radius; side <= this.radius; side++) {
                if (up * up + side * side <= radiusSquared() && (up != 0 || side != 0)) {
                    Boolean free = isFree(level, at(pos, hub, 0, up, side));
                    if (free == null) {
                        return null;
                    }
                    if (!free) {
                        return new Found(State.BLOCKED, null);
                    }
                }
            }
        }
        double stolen = 0;
        for (Map.Entry<BlockPos, WindRotor> entry : level.getData(ModAttachments.WIND_ROTORS).entrySet()) {
            BlockPos other = entry.getKey();
            if (!other.equals(hub) && other.closerThan(hub, Wind.REACH)) {
                if (touches(hub, entry.getValue(), other)) {
                    return new Found(State.TOO_CLOSE, null);
                }
                stolen += Wind.stolen(Math.sqrt(other.distSqr(hub)));
            }
        }
        int space = space(level, hub, pos);
        return space < 0 ? null : new Found(State.RUNNING, new Factors(Wind.height(hub.getY()), Wind.space(space, allSpace()), Wind.neighbours(stolen),
                Wind.weather(level.isRaining(), level.isThundering()), Wind.gusts(level.getGameTime())));
    }

    /** Free blocks along the lines of sight, or -1 if one leaves the loaded chunks. */
    private int space(ServerLevel level, BlockPos hub, BlockPos.MutableBlockPos pos) {
        int count = 0;
        for (int line = 0; line < lines(); line++) {
            int side = line == 0 ? this.viewFrom : line == 1 ? -this.viewFrom : 0, up = line == 2 ? this.viewFrom : line == 3 ? -this.viewFrom : 0;
            for (int way = -1; way <= 1; way += 2) {
                for (int i = 1; i <= VIEW; i++) {
                    Boolean free = isFree(level, at(pos, hub, way * i, up, side));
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

    private BlockPos at(BlockPos.MutableBlockPos pos, BlockPos hub, int along, int up, int side) {
        return this.axis == Direction.Axis.X ? pos.setWithOffset(hub, along, up, side) : pos.setWithOffset(hub, side, up, along);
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

    /** Whether both would sweep the same place. */
    private boolean touches(BlockPos hub, WindRotor other, BlockPos otherHub) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int up = -this.radius; up <= this.radius; up++) {
            for (int side = -this.radius; side <= this.radius; side++) {
                if (up * up + side * side <= radiusSquared()) {
                    at(pos, hub, 0, up, side);
                    if (pos.get(other.axis) == otherHub.get(other.axis) && pos.distSqr(otherHub) <= other.radiusSquared()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
