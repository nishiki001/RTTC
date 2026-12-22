package io.github.nishiki001.rttc.content.iron;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Stays in the crafting grid and wears down by one each time. */
public class HammerItem extends Item {
    public static final int USES = 128;

    public HammerItem(Properties properties) {
        // vanilla's repair recipe would hand both hammers back as well as the repaired one
        super(properties.durability(USES).setNoRepair());
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return stack.getDamageValue() + 1 < stack.getMaxDamage();
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        if (!hasCraftingRemainingItem(stack)) {
            return ItemStack.EMPTY;
        }
        ItemStack worn = stack.copyWithCount(1);
        worn.setDamageValue(stack.getDamageValue() + 1);
        return worn;
    }
}
