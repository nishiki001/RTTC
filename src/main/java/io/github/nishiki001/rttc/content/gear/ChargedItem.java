package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.electric.EnergyItem;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Anything with a battery inside that is neither a digging tool nor worn. */
public abstract class ChargedItem extends Item implements EnergyItem {
    private final int capacity;

    protected ChargedItem(int capacity, Properties properties) {
        super(properties.stacksTo(1));
        this.capacity = capacity;
    }

    @Override
    public int capacity() {
        return this.capacity;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return EnergyItem.filled(stack) < 1;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(PoweredToolItem.BAR_WIDTH * EnergyItem.filled(stack));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack after, boolean slotChanged) {
        return slotChanged || !after.is(before.getItem());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(EnergyItem.describe(stack));
    }
}
