package io.github.nishiki001.rttc.kinetic;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Right-click any part with an empty hand to see how its network is doing. */
public final class KineticStatus {
    private KineticStatus() {}

    /** For useWithoutItem. That is also called with an item in hand, and must then let the player place blocks. */
    public static InteractionResult use(Level level, BlockPos pos, Player player) {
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
        if (network.isStuck()) {
            return Component.translatable("message.rttc.kinetic.stuck");
        }
        if (network.supply() > network.limit()) {
            return Component.translatable("message.rttc.kinetic.overload", network.supply(), network.limit());
        }
        if (network.supply() == 0) {
            return Component.translatable("message.rttc.kinetic.still");
        }
        int percent = network.demand() == 0 ? 0 : Math.round(100F * network.demand() / network.supply());
        String key = percent > 100 ? "message.rttc.kinetic.slow" : "message.rttc.kinetic.running";
        return Component.translatable(key, network.demand(), network.supply(), Math.round(100 * network.speed()));
    }
}
