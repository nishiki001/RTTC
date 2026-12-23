package io.github.nishiki001.rttc.content.coffee;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/** Makes you run and dig faster. The next cup should wait until then. */
public class CoffeeItem extends DrinkItem {
    private static final int COLOUR = 0x4A2A12;
    /** In ticks. */
    public static final int AWAKE = 3600, JITTERS = 300;

    public CoffeeItem(Properties properties) {
        super(COLOUR, properties);
    }

    @Override
    protected void drunk(LivingEntity drinker) {
        if (isAwake(drinker, MobEffects.DIG_SPEED) && isAwake(drinker, MobEffects.MOVEMENT_SPEED)) {
            drinker.addEffect(new MobEffectInstance(MobEffects.CONFUSION, JITTERS));
        }
        drinker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, AWAKE));
        drinker.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, AWAKE));
    }

    /** A beacon doesn't count. */
    private static boolean isAwake(LivingEntity drinker, Holder<MobEffect> effect) {
        MobEffectInstance active = drinker.getEffect(effect);
        return active != null && !active.isAmbient();
    }
}
