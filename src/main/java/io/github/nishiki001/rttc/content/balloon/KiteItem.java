package io.github.nishiki001.rttc.content.balloon;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;

/** Sends the {@link Kite} up and takes it back in. Sneaking lets out more string. */
public class KiteItem extends Item {
    static final int RED = 0xFFC83A2E;

    public KiteItem(Properties properties) {
        super(properties);
    }

    public static int colour(ItemStack stack) {
        return DyedItemColor.getOrDefault(stack, RED);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            Kite kite = Kite.of(player);
            if (kite == null) {
                Kite.fly(player, stack);
            } else if (player.isSecondaryUseActive()) {
                player.displayClientMessage(Component.translatable("message.rttc.kite.string", kite.letOut()), true);
            } else {
                kite.discard();
            }
            level.playSound(null, player.blockPosition(), kite == null ? SoundEvents.FISHING_BOBBER_THROW : SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.PLAYERS, 0.5F, 0.6F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
