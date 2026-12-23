package io.github.nishiki001.rttc.content.comfort;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** A block to sit on, half a block high. */
public interface Seat {
    /** Where somebody on it looks. */
    Direction front(BlockState state);

    /** For useWithoutItem. */
    static InteractionResult sit(BlockState state, Level level, BlockPos pos, Player player) {
        if (player.isSecondaryUseActive() || player.isPassenger()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server && player instanceof ServerPlayer sitter && level.getEntitiesOfClass(SofaSeat.class, new AABB(pos)).isEmpty()) {
            sitter.connection.teleport(sitter.getX(), sitter.getY(), sitter.getZ(), ((Seat) state.getBlock()).front(state).toYRot(), 0); // or they would look at the back of it
            SofaSeat seat = new SofaSeat(server, pos);
            level.addFreshEntity(seat);
            sitter.startRiding(seat);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
