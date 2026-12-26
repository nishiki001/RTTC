package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;

/** As a picture in a filter it stands for everything of a kind. A click changes the kind, with sneaking it goes back. */
public class SortingCardItem extends Item {
    public SortingCardItem(Properties properties) {
        super(properties.component(ModDataComponents.KIND, Kind.ENCHANTED));
    }

    public static Kind kind(ItemStack card) {
        return card.getOrDefault(ModDataComponents.KIND, Kind.ENCHANTED);
    }

    /** Whether this picture in a filter stands for this stack: the same item, or a card for its kind. */
    public static boolean stands(ItemStack picture, ItemStack stack) {
        return !stack.isEmpty() && (picture.getItem() instanceof SortingCardItem ? kind(picture).has(stack) : ItemStack.isSameItem(picture, stack));
    }

    /** Whether one of the pictures stands for it, or there are none. */
    public static boolean lets(IItemHandler pictures, ItemStack stack) {
        boolean any = true;
        for (int slot = 0; slot < pictures.getSlots(); slot++) {
            ItemStack picture = pictures.getStackInSlot(slot);
            if (stands(picture, stack)) {
                return true;
            }
            any &= picture.isEmpty();
        }
        return any && !stack.isEmpty();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack card = player.getItemInHand(hand);
        card.set(ModDataComponents.KIND, kind(card).next(player.isSecondaryUseActive() ? -1 : 1));
        player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.25F, 1.4F);
        return InteractionResultHolder.sidedSuccess(card, level.isClientSide);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.rttc.sorting_card.of", kind(stack).title());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.rttc.sorting_card.tooltip").withStyle(ChatFormatting.GRAY));
    }
}
