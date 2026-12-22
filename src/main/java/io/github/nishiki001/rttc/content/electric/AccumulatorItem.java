package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.EnergyItem;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

/** Says what is left in it. */
public class AccumulatorItem extends BlockItem {
    public AccumulatorItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(EnergyItem.describe(EnergyItem.energy(stack), AccumulatorBlockEntity.CAPACITY));
    }
}
