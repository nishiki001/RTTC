package io.github.nishiki001.rttc.kinetic;

import io.github.nishiki001.rttc.hearth.AirHatchBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

/** Finds the fire behind the air hatch in front of something that blows, and looks again now and then. Each blower keeps one. */
public final class AirSupply {
    private static final int SEARCH_INTERVAL = 40;
    /** From a hatch to its controller: enough for a multiblock 3 wide. */
    private static final int SEARCH_RANGE = 2;

    @Nullable
    private BlockPos fire;
    private boolean searched, hatch;

    /** Called every tick; null if there is no fireplace. */
    @Nullable
    public Stokable target(ServerLevel level, BlockPos blower, Direction facing) {
        if (!this.searched || (level.getGameTime() + (blower.hashCode() & 0xFF)) % SEARCH_INTERVAL == 0) {
            this.searched = true;
            this.fire = search(level, blower.relative(facing), facing);
        }
        return this.fire == null ? null : stokable(level, this.fire);
    }

    /** What is wrong with where it points, or null. */
    @Nullable
    public Component problem() {
        return !this.hatch ? Component.translatable("message.rttc.bellows.no_hatch")
                : this.fire == null ? Component.translatable("message.rttc.bellows.no_fire") : null;
    }

    /** Hearths can share a wall, so one that burns goes first. */
    @Nullable
    private BlockPos search(ServerLevel level, BlockPos wall, Direction facing) {
        LevelChunk chunk = KineticNetworks.loadedChunk(level, wall);
        BlockState front = chunk == null ? null : chunk.getBlockState(wall);
        this.hatch = front != null && front.getBlock() instanceof AirHatchBlock && front.getValue(AirHatchBlock.FACING) == facing.getOpposite();
        if (!this.hatch) {
            return null;
        }
        BlockPos unlit = null;
        for (BlockPos pos : BlockPos.betweenClosed(wall.offset(-SEARCH_RANGE, 0, -SEARCH_RANGE), wall.offset(SEARCH_RANGE, 0, SEARCH_RANGE))) {
            Stokable found = stokable(level, pos);
            if (found != null && found.takesAirAt(wall)) {
                if (found.isBurning()) {
                    return pos.immutable();
                }
                unlit = unlit == null ? pos.immutable() : unlit;
            }
        }
        return unlit;
    }

    @Nullable
    private static Stokable stokable(ServerLevel level, BlockPos pos) {
        LevelChunk chunk = KineticNetworks.loadedChunk(level, pos);
        return chunk != null && chunk.getBlockState(pos).hasBlockEntity() && chunk.getBlockEntity(pos) instanceof Stokable fire ? fire : null;
    }
}
