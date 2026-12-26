package io.github.nishiki001.rttc.network;

import io.github.nishiki001.rttc.content.pipe.FluidPipeBlock;
import io.github.nishiki001.rttc.content.redstone.RedstoneCableBlock;
import io.github.nishiki001.rttc.electric.CableBlock;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModAttachments;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.PacketDistributor;

/** Shows the whole line that a cable, pipe or shaft belongs to, also through walls, and tells how it is doing. */
public class LineTesterItem extends Item {
    private static final int COOLDOWN = 10;

    public LineTesterItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    /** Before the block does something itself, and on both sides, or the other hand would do something as well. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Block block = context.getLevel().getBlockState(context.getClickedPos()).getBlock();
        Player player = context.getPlayer();
        if (player == null || !(block instanceof KineticPart || block instanceof CableBlock || block instanceof FluidPipeBlock || block instanceof RedstoneCableBlock)) {
            return InteractionResult.PASS;
        }
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResult.CONSUME;
        }
        if (context.getLevel() instanceof ServerLevel level && player instanceof ServerPlayer server) {
            show(level, context.getClickedPos(), server);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    private void show(ServerLevel level, BlockPos pos, ServerPlayer player) {
        BlockNetwork network = at(level, pos);
        if (network == null) {
            return;
        }
        LinePayload line = new LinePayload(network.places(), network.links(), network.machines());
        player.displayClientMessage(describe(level, pos, network, line.machines().size()), true);
        if (player.connection.hasChannel(LinePayload.TYPE)) {
            PacketDistributor.sendToPlayer(player, line);
        }
        player.getCooldowns().addCooldown(this, COOLDOWN);
    }

    /** Whatever line has a part there, or null. */
    @Nullable
    static BlockNetwork at(ServerLevel level, BlockPos pos) {
        List<AttachmentType<? extends BlockNetworks<?>>> kinds = List.of(ModAttachments.KINETIC_NETWORKS.get(), ModAttachments.ELECTRIC_NETWORKS.get(), ModAttachments.FLUID_NETWORKS.get(),
                ModAttachments.SIGNAL_NETWORKS.get());
        for (AttachmentType<? extends BlockNetworks<?>> kind : kinds) {
            BlockNetwork network = level.getData(kind).find(pos);
            if (network != null) {
                return network;
            }
        }
        return null;
    }

    static Component describe(ServerLevel level, BlockPos pos, BlockNetwork network, int machines) {
        MutableComponent text = Component.translatable("message.rttc.line_tester.size", network.size(), machines);
        if (network.isTooLong()) {
            text.append(" ").append(Component.translatable("message.rttc.line_tester.too_long"));
        } else if (!network.isComplete()) {
            text.append(" ").append(Component.translatable("message.rttc.line_tester.unloaded"));
        }
        if (network.detail() != null) {
            text.append(" ").append(network.detail());
        }
        Component state = Described.of(level, pos);
        return state == null ? text : text.append(" ").append(state);
    }
}
