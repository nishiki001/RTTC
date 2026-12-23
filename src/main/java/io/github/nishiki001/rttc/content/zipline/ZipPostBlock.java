package io.github.nishiki001.rttc.content.zipline;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.network.BlockNetworks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Holds up to four ropes, see {@link io.github.nishiki001.rttc.rope.RopeItem}. Right-click it to slide down the one you look along. */
public class ZipPostBlock extends BaseEntityBlock {
    public static final MapCodec<ZipPostBlock> CODEC = simpleCodec(ZipPostBlock::new);
    private static final VoxelShape SHAPE = box(6, 0, 6, 10, 16, 10);

    public ZipPostBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<ZipPostBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ZipPostBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof ZipPostBlockEntity post) {
            post.check(server);
            String problem = ride(server, post, player);
            if (problem != null) {
                player.displayClientMessage(Component.translatable("message.rttc.zip_line." + problem), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Returns why not, or null. */
    static String ride(ServerLevel level, ZipPostBlockEntity post, Player player) {
        Vec3 look = player.getLookAngle();
        BlockPos from = post.getBlockPos(), best = null;
        double closest = -2;
        for (BlockPos other : post.others()) {
            double along = Vec3.atLowerCornerOf(other.subtract(from)).normalize().dot(look);
            if (other.getY() <= from.getY() && along > closest) {
                closest = along;
                best = other;
            }
        }
        if (best == null) {
            return post.others().isEmpty() ? "no_rope" : "only_down";
        }
        if (BlockNetworks.loadedChunk(level, best) == null) {
            return "too_far";
        }
        ZipSeat seat = new ZipSeat(level, from, best);
        if (player.isPassenger() || !level.addFreshEntity(seat)) {
            return "busy";
        }
        if (!player.startRiding(seat, true)) { // even right after the last ride, for chains of posts
            seat.discard();
            return "busy";
        }
        return null;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof ZipPostBlockEntity post) {
            post.untieAll(server);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
