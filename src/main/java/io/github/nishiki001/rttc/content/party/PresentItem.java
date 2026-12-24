package io.github.nishiki001.rttc.content.party;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;

/** Doesn't tell what is in it, and can't go into another one or into a shulker box. */
public class PresentItem extends BlockItem {
    public PresentItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        if (stack.has(DataComponents.CONTAINER)) {
            lines.add(Component.translatable("tooltip.rttc.present").withStyle(ChatFormatting.GRAY));
        }
    }

    /** Burnt, for example: what was inside falls out, as from a shulker box. */
    @Override
    public void onDestroyed(ItemEntity entity) {
        ItemContainerContents content = entity.getItem().set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        if (content != null) {
            ItemUtils.onContainerDestroyed(entity, content.nonEmptyItemsCopy());
        }
    }
}
