package io.github.nishiki001.rttc.content.party;

import io.github.nishiki001.rttc.content.paint.DyedBlock;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;

/** Wraps up what is in the other hand. */
public class WrappingPaperItem extends Item {
    public WrappingPaperItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack paper = player.getItemInHand(hand);
        InteractionHand other = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack content = player.getItemInHand(other);
        if (content.isEmpty() || !content.canFitInsideContainerItems()) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable(content.isEmpty() ? "message.rttc.present.nothing" : "message.rttc.present.no"), true);
            }
            return InteractionResultHolder.fail(paper);
        }
        if (!level.isClientSide) {
            ItemStack present = ModItems.PRESENT.toStack();
            present.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(DyedBlock.COLOUR, DyeColor.byId(level.random.nextInt(DyeColor.values().length))));
            present.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(content.copy())));
            present.set(DataComponents.LORE, new ItemLore(List.of(Component.translatable("message.rttc.present.from", player.getDisplayName()))));
            paper.consume(1, player);
            player.setItemInHand(other, present);
            level.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1, 0.8F);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
