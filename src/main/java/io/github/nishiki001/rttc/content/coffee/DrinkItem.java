package io.github.nishiki001.rttc.content.coffee;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Out of a cup, which stays. */
public abstract class DrinkItem extends Item {
    protected DrinkItem(Properties properties) {
        super(properties);
    }

    /** Only on the server. */
    protected abstract void drunk(LivingEntity drinker);

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public SoundEvent getEatingSound() {
        return SoundEvents.GENERIC_DRINK;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity drinker) {
        if (!level.isClientSide) {
            drunk(drinker);
        }
        return super.finishUsingItem(stack, level, drinker);
    }
}
