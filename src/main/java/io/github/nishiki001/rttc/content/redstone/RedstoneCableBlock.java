package io.github.nishiki001.rttc.content.redstone;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.pipe.PipeShapeBlock;
import io.github.nishiki001.rttc.registry.ModAttachments;
import io.github.nishiki001.rttc.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Carries a redstone signal anywhere, see {@link SignalNetwork}. Only connects to its own colour. It gives its signal to every block that it touches, but not through blocks. */
public class RedstoneCableBlock extends PipeShapeBlock {
    public final DyeColor color;

    public RedstoneCableBlock(DyeColor color, Properties properties) {
        super(2, properties);
        this.color = color;
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(p -> new RedstoneCableBlock(this.color, p));
    }

    @Override
    protected boolean isPipe(Block block) {
        return block instanceof RedstoneCableBlock;
    }

    @Override
    protected boolean joins(Block pipe) {
        return ((RedstoneCableBlock) pipe).color == this.color;
    }

    /** Only for the looks. */
    @Override
    protected boolean reaches(Level level, BlockState next, BlockPos pos, Direction side) {
        return next.is(ModTags.REDSTONE_CABLES_REACH) || next.canRedstoneConnectTo(level, pos, side);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter getter, BlockPos pos, Direction side) {
        if (!(getter instanceof ServerLevel level) || level.getData(ModAttachments.SIGNAL_NETWORKS).listening) {
            return 0;
        }
        SignalNetwork network = SignalNetworks.at(level, pos);
        return network == null ? 0 : network.strength();
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, from, movedByPiston);
        if (level instanceof ServerLevel server) {
            server.getData(ModAttachments.SIGNAL_NETWORKS).settleLater(pos);
        }
    }

    /** Also when it only connects differently. */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level instanceof ServerLevel server) {
            server.getData(ModAttachments.SIGNAL_NETWORKS).changed(pos);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (level instanceof ServerLevel server && !(newState.getBlock() instanceof RedstoneCableBlock)) { // else onPlace does it
            server.getData(ModAttachments.SIGNAL_NETWORKS).changed(pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            SignalNetwork network = SignalNetworks.at(server, pos);
            if (network != null) {
                player.displayClientMessage(Component.translatable(network.isTooLong() ? "message.rttc.redstone_cable.too_long" : "message.rttc.redstone_cable.signal",
                        network.isTooLong() ? SignalNetwork.MAX_PARTS : network.strength()), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
