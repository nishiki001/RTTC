package io.github.nishiki001.rttc.content.wood;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.state.BlockState;

/** Says what it is made of. */
public class ParquetItem extends BlockItem {
    public ParquetItem(ParquetBlock block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        BlockState state = ((ParquetBlock) getBlock()).stateOf(stack);
        Wood first = state.getValue(ParquetBlock.FIRST), second = state.getValue(ParquetBlock.SECOND);
        tooltip.add(first.planks().getName().withStyle(ChatFormatting.GRAY));
        if (first != second) {
            tooltip.add(second.planks().getName().withStyle(ChatFormatting.GRAY));
        }
    }
}
