package io.github.nishiki001.rttc.content.radio;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Listens to the three colours of a radio, from everywhere, also from another dimension. It does nothing until one there begins to send. */
public class PagerItem extends Item {
    public record Channel(ResourceKey<Level> dimension, int frequency) {
        public static final Codec<Channel> CODEC = RecordCodecBuilder.create(i -> i.group(ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(Channel::dimension),
                Codec.INT.fieldOf("frequency").forGetter(Channel::frequency)).apply(i, Channel::new));
        public static final StreamCodec<ByteBuf, Channel> STREAM_CODEC = StreamCodec.composite(ResourceKey.streamCodec(Registries.DIMENSION), Channel::dimension,
                ByteBufCodecs.VAR_INT, Channel::frequency, Channel::new);
    }

    public PagerItem(Properties properties) {
        super(properties);
    }

    /** On the same colours as this radio. */
    static void tune(ItemStack pager, Player player, RadioBlockEntity radio) {
        pager.set(ModDataComponents.PAGER_CHANNEL, new Channel(radio.getLevel().dimension(), radio.frequency()));
        player.displayClientMessage(Component.translatable("message.rttc.pager.tuned", (Object[]) RadioBlockEntity.colours(radio.frequency())), true);
        player.playNotifySound(SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 0.5F, 1.4F);
    }

    /** Somebody begins to send there. */
    static void page(ServerLevel level, int frequency, int strength) {
        Channel channel = new Channel(level.dimension(), frequency);
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            ItemStack pager = pager(player, channel);
            if (!pager.isEmpty()) {
                player.sendSystemMessage(Component.translatable("message.rttc.pager.beeps", pager.getHoverName(), strength).withStyle(ChatFormatting.GOLD));
                player.playNotifySound(SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 1, 2);
            }
        }
    }

    /** The first one that listens there, or none. */
    static ItemStack pager(Player player, Channel channel) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(ModItems.PAGER) && channel.equals(stack.get(ModDataComponents.PAGER_CHANNEL))) {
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
            Channel channel = stack.get(ModDataComponents.PAGER_CHANNEL);
            ServerLevel there = channel == null ? null : server.getServer().getLevel(channel.dimension());
            int strength = there == null ? 0 : RadioWaves.of(there).strength(channel.frequency());
            player.displayClientMessage(there == null ? Component.translatable("message.rttc.pager.not_tuned") : strength == 0 ? Component.translatable("message.rttc.pager.quiet", stack.getHoverName())
                    : Component.translatable("message.rttc.pager.beeps", stack.getHoverName(), strength), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        Channel channel = stack.get(ModDataComponents.PAGER_CHANNEL);
        lines.add((channel == null ? Component.translatable("message.rttc.pager.not_tuned")
                : Component.translatable("message.rttc.pager.tuned", (Object[]) RadioBlockEntity.colours(channel.frequency()))).withStyle(ChatFormatting.GRAY));
    }
}
