package io.github.nishiki001.rttc.content.comfort;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/** A block to sit on. */
public interface Seat {
    /** Where somebody on it looks. Null if every side will do. */
    @Nullable
    Direction front(BlockState state);

    /** In blocks, from the bottom of the block. */
    default double height() {
        return 0.5;
    }

    /** Every tick on the server while somebody sits on it. */
    default void sits(ServerLevel level, BlockPos pos, LivingEntity sitter, int ticks) {}

    /** For useWithoutItem. */
    static InteractionResult sit(BlockState state, Level level, BlockPos pos, Player player) {
        if (player.isSecondaryUseActive() || player.isPassenger()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server && player instanceof ServerPlayer sitter && level.getEntitiesOfClass(SofaSeat.class, new AABB(pos)).isEmpty()) {
            Direction front = ((Seat) state.getBlock()).front(state);
            if (front != null) {
                sitter.connection.teleport(sitter.getX(), sitter.getY(), sitter.getZ(), front.toYRot(), 0); // or they would look at the back of it
            }
            SofaSeat seat = new SofaSeat(server, pos);
            level.addFreshEntity(seat);
            sitter.startRiding(seat);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
