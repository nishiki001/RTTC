package io.github.nishiki001.rttc.content.gear;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

/** Carries things in itself, like a shulker box, but opens in the hand. Can be dyed. */
public class BackpackItem extends Item {
    public static final int ROWS = 2;
    /** Undyed leather's, the same as on vanilla's armour. */
    public static final int LEATHER = 0xFFA06540;
    private static final int LINES = 5;

    public BackpackItem(Properties properties) {
        super(properties.stacksTo(1).component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
    }

    static ItemContainerContents contents(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new BackpackMenu(id, inventory, stack, hand), stack.getHoverName()), data -> data.writeEnum(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** Not into another one, nor into a shulker box. */
    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public void onDestroyed(ItemEntity item) {
        ItemContainerContents contents = contents(item.getItem());
        item.getItem().set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        ItemUtils.onContainerDestroyed(item, contents.nonEmptyItemsCopy());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        int kinds = 0;
        for (ItemStack item : contents(stack).nonEmptyItems()) {
            if (++kinds <= LINES) {
                lines.add(Component.translatable("container.shulkerBox.itemCount", item.getHoverName(), item.getCount()).withStyle(ChatFormatting.GRAY));
            }
        }
        if (kinds > LINES) {
            lines.add(Component.translatable("container.shulkerBox.more", kinds - LINES).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
    }
}
