package io.github.nishiki001.rttc.content.radio;

import io.github.nishiki001.rttc.registry.ModDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A button for the pocket: radios on its colours give a short signal, and pagers beep. */
public class RemoteItem extends TunedItem {
    public RemoteItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            Channel channel = stack.get(ModDataComponents.CHANNEL);
            ServerLevel there = channel == null ? null : server.getServer().getLevel(channel.dimension());
            if (there == null) {
                player.displayClientMessage(Component.translatable("message.rttc.tuned.not"), true);
            } else {
                RadioWaves.of(there).pulse(there, channel.frequency());
                level.playSound(null, player.blockPosition(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.PLAYERS, 0.4F, 1.4F);
                player.getCooldowns().addCooldown(this, RadioWaves.PULSE);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
