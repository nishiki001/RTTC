package io.github.nishiki001.rttc.content.radio;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Something small that gets its three colours from a click on a radio, and works from everywhere, also from another dimension. */
public abstract class TunedItem extends Item {
    public record Channel(ResourceKey<Level> dimension, int frequency) {
        public static final Codec<Channel> CODEC = RecordCodecBuilder.create(i -> i.group(ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(Channel::dimension),
                Codec.INT.fieldOf("frequency").forGetter(Channel::frequency)).apply(i, Channel::new));
        public static final StreamCodec<ByteBuf, Channel> STREAM_CODEC = StreamCodec.composite(ResourceKey.streamCodec(Registries.DIMENSION), Channel::dimension,
                ByteBufCodecs.VAR_INT, Channel::frequency, Channel::new);
    }

    protected TunedItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    /** On the same colours as this radio. */
    static void tune(ItemStack stack, Player player, RadioBlockEntity radio) {
        stack.set(ModDataComponents.CHANNEL, new Channel(radio.getLevel().dimension(), radio.frequency()));
        player.displayClientMessage(describe(stack), true);
        player.playNotifySound(SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 0.5F, 1.4F);
    }

    private static Component describe(ItemStack stack) {
        Channel channel = stack.get(ModDataComponents.CHANNEL);
        return channel == null ? Component.translatable("message.rttc.tuned.not") : Component.translatable("message.rttc.tuned", (Object[]) RadioBlockEntity.colours(channel.frequency()));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(describe(stack).copy().withStyle(ChatFormatting.GRAY));
    }
}
