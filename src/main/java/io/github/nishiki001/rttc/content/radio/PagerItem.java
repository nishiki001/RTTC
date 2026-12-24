package io.github.nishiki001.rttc.content.radio;

import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Listens to the three colours of a radio, from everywhere, also from another dimension. It does nothing until one there begins to send. */
public class PagerItem extends TunedItem {
    public PagerItem(Properties properties) {
        super(properties);
    }

    /** Somebody begins to send there. */
    static void page(ServerLevel level, int frequency, int strength) {
        Channel channel = new Channel(level.dimension(), frequency);
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            ItemStack pager = pager(player, channel);
            if (!pager.isEmpty()) {
                beep(player, pager, strength);
            }
        }
    }

    private static void beep(ServerPlayer player, ItemStack pager, int strength) {
        player.sendSystemMessage(Component.translatable("message.rttc.pager.beeps", pager.getHoverName(), strength).withStyle(ChatFormatting.GOLD));
        player.playNotifySound(SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 1, 2);
    }

    /** Whoever comes back hears what began while they were away and still goes on. */
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
                ItemStack stack = player.getInventory().getItem(slot);
                int strength = stack.is(ModItems.PAGER) ? strength(player.server, stack.get(ModDataComponents.CHANNEL)) : 0;
                if (strength > 0) {
                    beep(player, stack, strength);
                }
            }
        }
    }

    /** On the air there now; 0 also if there is no such place. */
    private static int strength(MinecraftServer server, @Nullable Channel channel) {
        ServerLevel there = channel == null ? null : server.getLevel(channel.dimension());
        return there == null ? 0 : RadioWaves.of(there).strength(channel.frequency(), there.getGameTime());
    }

    /** The first one that listens there, or none. */
    static ItemStack pager(Player player, Channel channel) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(ModItems.PAGER) && channel.equals(stack.get(ModDataComponents.CHANNEL))) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    /** What is on the air there now. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            Channel channel = stack.get(ModDataComponents.CHANNEL);
            int strength = strength(server.getServer(), channel);
            player.displayClientMessage(channel == null ? Component.translatable("message.rttc.tuned.not") : strength == 0 ? Component.translatable("message.rttc.pager.quiet", stack.getHoverName())
                    : Component.translatable("message.rttc.pager.beeps", stack.getHoverName(), strength), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
