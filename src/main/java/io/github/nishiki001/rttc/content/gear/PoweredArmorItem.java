package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.electric.EnergyItem;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Something to wear with a battery inside. It doesn't wear out. */
public class PoweredArmorItem extends ArmorItem implements EnergyItem {
    private final int capacity;

    public PoweredArmorItem(Holder<ArmorMaterial> material, Type type, int capacity, Properties properties) {
        super(material, type, properties.stacksTo(1));
        this.capacity = capacity;
    }

    @Override
    public int capacity() {
        return this.capacity;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(EnergyItem.describe(stack));
        PoweredSuit.Tier tier = PoweredSuit.tier(stack);
        if (tier != null) {
            lines.add(Component.translatable("tooltip.rttc.powered_suit", Math.round(tier.reduction * PoweredSuit.share(getType().getSlot()) * 100))
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return EnergyItem.filled(stack) < 1;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Mth.ceil(PoweredToolItem.BAR_WIDTH * EnergyItem.filled(stack));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }
}
