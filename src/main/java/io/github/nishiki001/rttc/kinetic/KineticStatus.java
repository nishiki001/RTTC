package io.github.nishiki001.rttc.kinetic;

import io.github.nishiki001.rttc.machine.Panelled;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Right-click any part with an empty hand to see how its network is doing; machines show it on their screen. */
public final class KineticStatus {
    private KineticStatus() {}

    /** For useWithoutItem. That is also called with an item in hand, and must then let the player place blocks. */
    public static InteractionResult use(Level level, BlockPos pos, Player player) {
        if (level.getBlockEntity(pos) instanceof Panelled) {
            return Panelled.open(level, pos, player);
        }
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            player.displayClientMessage(describe(server, pos), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static Component describe(ServerLevel level, BlockPos pos) {
        KineticNetwork network = KineticNetworks.at(level, pos);
        if (level.getBlockEntity(pos) instanceof KineticMachine machine && machine.problem() != null) {
            return machine.problem();
        }
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof ClutchBlock && !state.getValue(ClutchBlock.ENGAGED)) {
            return Component.translatable("message.rttc.kinetic.disengaged");
        }
        if (network == null) {
            return Component.translatable("message.rttc.kinetic.still");
        }
        network.update();
        if (network.isTooLong()) {
            return Component.translatable("message.rttc.kinetic.too_long", KineticNetwork.MAX_PARTS);
        }
        if (network.isMismatched()) {
            return Component.translatable("message.rttc.kinetic.mismatched");
        }
        if (network.isStuck()) {
            return Component.translatable("message.rttc.kinetic.stuck");
        }
        if (level.getBlockEntity(pos) instanceof KineticMachine machine && machine.details() != null) {
            return machine.details();
        }
        if (network.supply() > network.limit()) {
            return Component.translatable("message.rttc.kinetic.overload", network.supply(), network.limit());
        }
        if (network.isStalled()) {
            return Component.translatable("message.rttc.kinetic.stalled", network.demand(), network.supply());
        }
        if (network.supply() == 0) {
            return Component.translatable("message.rttc.kinetic.still");
        }
        return Component.translatable("message.rttc.kinetic.running", network.demand(), network.supply(), network.speed());
    }
}
