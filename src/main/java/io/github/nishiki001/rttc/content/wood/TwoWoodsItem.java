package io.github.nishiki001.rttc.content.wood;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.state.BlockState;

/** Says what it is made of. */
public class TwoWoodsItem extends BlockItem {
    public TwoWoodsItem(TwoWoodsBlock block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        BlockState state = ((TwoWoodsBlock) getBlock()).stateOf(stack);
        Wood first = state.getValue(TwoWoodsBlock.FIRST), second = state.getValue(TwoWoodsBlock.SECOND);
        tooltip.add(first.planks().getName().withStyle(ChatFormatting.GRAY));
        if (first != second) {
            tooltip.add(second.planks().getName().withStyle(ChatFormatting.GRAY));
        }
    }
}
