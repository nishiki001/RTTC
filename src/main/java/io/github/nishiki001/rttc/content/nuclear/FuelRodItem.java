package io.github.nishiki001.rttc.content.nuclear;

import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Fresh ones stack. How long it has burnt already is kept in {@link ModDataComponents#BURNT}. */
public class FuelRodItem extends Item {
    /** In seconds. */
    public static final int LIFE = 3600;

    public FuelRodItem(Properties properties) {
        super(properties);
    }

    /** A second in a reactor. Returns what is left: at the end that's the empty rod. */
    static ItemStack burn(ItemStack rod) {
        int burnt = burnt(rod) + 1;
        if (burnt >= LIFE) {
            return ModItems.EMPTY_FUEL_ROD.toStack();
        }
        rod.set(ModDataComponents.BURNT, burnt);
        return rod;
    }

    private static int burnt(ItemStack rod) {
        return rod.getOrDefault(ModDataComponents.BURNT, 0);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.rttc.fuel_rod", Mth.positiveCeilDiv(LIFE - burnt(stack), 60)).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return burnt(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(MAX_BAR_WIDTH * (1 - (float) burnt(stack) / LIFE));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x70F060;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack after, boolean slotChanged) {
        return slotChanged || !after.is(before.getItem());
    }
}
