package io.github.nishiki001.rttc.content.bees;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Hangs in an apiary. Wears out with every comb. */
public class FrameItem extends Item {
    /** In percent of the usual speed. */
    public final int bonus;
    /** Bees bear one step more of heat or cold. Two of them don't do more than one. */
    public final boolean insulates;

    public FrameItem(int bonus, boolean insulates, Properties properties) {
        super(properties);
        this.bonus = bonus;
        this.insulates = insulates;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        if (this.bonus > 0) {
            lines.add(Component.translatable("bees.rttc.frame.bonus", this.bonus).withStyle(ChatFormatting.GRAY));
        }
        if (this.insulates) {
            lines.add(Component.translatable("bees.rttc.frame.insulates").withStyle(ChatFormatting.GRAY));
        }
        lines.add(Component.translatable("bees.rttc.frame.lasts", stack.getMaxDamage() - stack.getDamageValue()).withStyle(ChatFormatting.DARK_GRAY));
    }
}
