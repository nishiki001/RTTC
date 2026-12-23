package io.github.nishiki001.rttc.content.coffee;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/** The calm one: against too much coffee, tired arms and phantoms. What is in it besides tea does something more. */
public class TeaItem extends DrinkItem {
    private static final List<Holder<MobEffect>> CURES = List.of(MobEffects.CONFUSION, MobEffects.DIG_SLOWDOWN, MobEffects.MOVEMENT_SLOWDOWN, MobEffects.WEAKNESS);
    private final List<MobEffectInstance> effects;

    public TeaItem(int colour, Properties properties, MobEffectInstance... effects) {
        super(colour, properties);
        this.effects = List.of(effects);
    }

    @Override
    protected void drunk(LivingEntity drinker) {
        CURES.forEach(drinker::removeEffect);
        this.effects.forEach(effect -> drinker.addEffect(new MobEffectInstance(effect)));
        if (drinker instanceof ServerPlayer player) {
            player.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST)); // as if after a good night
        }
    }
}
