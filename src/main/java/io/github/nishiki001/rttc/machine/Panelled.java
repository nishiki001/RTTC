package io.github.nishiki001.rttc.machine;

import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockFeedback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** A block entity with the screen that all simple machines share. {@link Described#use} and the shafts open it. */
public interface Panelled {
    /** Says what is on it, in the same order on both sides. What the parts show is only asked on the server, and only while somebody looks. */
    void panel(Panel panel);

    default Panel.Skin skin() {
        return Panel.Skin.METAL;
    }

    /** For useWithoutItem, whatever is in the hand, as with a furnace. A multiblock first tells what is missing. */
    static InteractionResult open(Level level, BlockPos pos, Player player) {
        if (level instanceof ServerLevel server) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof MultiblockController controller
                    && !check(server, player, state.getBlock(), controller, pos, state.getOptionalValue(BlockStateProperties.HORIZONTAL_FACING).orElse(Direction.NORTH))) {
                return InteractionResult.CONSUME;
            }
            Packet<?> now = level.getBlockEntity(pos).getUpdatePacket();
            if (player instanceof ServerPlayer user) {
                user.connection.send(new ClientboundBlockUpdatePacket(level, pos)); // a carrier frame may still slide it there on the screen
                if (now != null) {
                    user.connection.send(now); // a change of this tick would come after the screen, and what it shows can depend on it
                }
            }
            player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new PanelMenu(id, inventory, level.getBlockEntity(pos)), state.getBlock().getName()), pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @SuppressWarnings("unchecked")
    private static <B extends Block & MultiblockController> boolean check(ServerLevel level, Player player, Block block, MultiblockController controller, BlockPos pos, Direction facing) {
        return MultiblockFeedback.check(level, player, (B) block, pos, facing);
    }
}
