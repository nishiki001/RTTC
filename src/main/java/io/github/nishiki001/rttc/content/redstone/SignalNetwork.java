package io.github.nishiki001.rttc.content.redstone;

import io.github.nishiki001.rttc.content.pipe.PipeShapeBlock;
import io.github.nishiki001.rttc.network.BlockNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Connected redstone cables. All of them have the strongest signal that any of them gets, or none if there are too many of them. */
public final class SignalNetwork extends BlockNetwork {
    private final SignalNetworks owner;
    private int strength;
    /** The tick it has listened in, and whether the blocks around it know the result. */
    private long listenedAt = -1;
    private boolean told;

    SignalNetwork(SignalNetworks owner, ServerLevel level) {
        super(owner, level);
        this.owner = owner;
    }

    @Override
    protected boolean connects(BlockState part, Direction side) {
        return PipeShapeBlock.isConnected(part, side);
    }

    /** From 0 to 15. */
    int strength() {
        if (this.listenedAt < 0) {
            listen();
        }
        return this.strength;
    }

    /** Once a tick at most, however many of its neighbours have changed. */
    void settle() {
        if (this.told && this.listenedAt == this.level.getGameTime()) {
            return;
        }
        int before = this.strength;
        listen();
        if (!this.told || this.strength != before) {
            this.told = true;
            tell();
        }
    }

    private void listen() {
        this.listenedAt = this.level.getGameTime();
        this.owner.listening = true;
        try {
            this.strength = hear();
        } finally {
            this.owner.listening = false;
        }
    }

    private int hear() {
        if (isTooLong()) {
            return 0;
        }
        int strongest = 0;
        BlockPos.MutableBlockPos next = new BlockPos.MutableBlockPos();
        for (int i = 0; i < this.parts.size(); i++) {
            long part = this.parts.getLong(i);
            for (Direction side : Direction.values()) {
                next.set(part).move(side);
                BlockState state = loadedState(next);
                if (state == null || state.isAir() || state.getBlock() instanceof RedstoneCableBlock) {
                    continue;
                }
                strongest = Math.max(strongest, weaker(state, state.getSignal(this.level, next, side)));
                if (state.shouldCheckWeakPower(this.level, next, side)) {
                    strongest = Math.max(strongest, through(next));
                }
                if (strongest == 15) {
                    return strongest;
                }
            }
        }
        return strongest;
    }

    /** What dust says may come from this cable. It gets weaker here, so that the two can't keep each other on. */
    private static int weaker(BlockState state, int signal) {
        return state.is(Blocks.REDSTONE_WIRE) ? Math.min(signal, state.getValue(RedStoneWireBlock.POWER) - 1) : signal;
    }

    /** Like {@code getDirectSignalTo}, but dust on or around the block counts less here, too. */
    private int through(BlockPos block) {
        int strongest = 0;
        for (Direction side : Direction.values()) {
            BlockPos next = block.relative(side);
            BlockState state = loadedState(next);
            if (state != null) {
                strongest = Math.max(strongest, weaker(state, state.getDirectSignal(this.level, next, side)));
            }
        }
        return strongest;
    }

    private void tell() {
        for (long part : this.parts.toLongArray()) {
            BlockPos pos = BlockPos.of(part);
            BlockState cable = loadedState(pos);
            if (cable == null || !(cable.getBlock() instanceof RedstoneCableBlock)) {
                continue; // something that was told has broken it
            }
            for (Direction side : Direction.values()) {
                BlockPos next = pos.relative(side);
                BlockState state = loadedState(next);
                if (state != null && !state.isAir() && !(state.getBlock() instanceof RedstoneCableBlock)) {
                    this.level.neighborChanged(next, cable.getBlock(), pos);
                }
            }
        }
    }
}
