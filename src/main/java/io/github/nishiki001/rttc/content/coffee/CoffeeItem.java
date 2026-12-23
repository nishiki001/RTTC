package io.github.nishiki001.rttc.content.coffee;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Makes you run and dig faster. The next cup should wait until then. */
public class CoffeeItem extends Item {
    /** In ticks. */
    public static final int AWAKE = 3600, JITTERS = 300;

    public CoffeeItem(Properties properties) {
        super(properties);
    }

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
            if (isAwake(drinker, MobEffects.DIG_SPEED) && isAwake(drinker, MobEffects.MOVEMENT_SPEED)) {
                drinker.addEffect(new MobEffectInstance(MobEffects.CONFUSION, JITTERS));
            }
            drinker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, AWAKE));
            drinker.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, AWAKE));
        }
        return super.finishUsingItem(stack, level, drinker);
    }

    /** A beacon doesn't count. */
    private static boolean isAwake(LivingEntity drinker, Holder<MobEffect> effect) {
        MobEffectInstance active = drinker.getEffect(effect);
        return active != null && !active.isAmbient();
    }
}
