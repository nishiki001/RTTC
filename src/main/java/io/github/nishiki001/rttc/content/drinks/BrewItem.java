package io.github.nishiki001.rttc.content.drinks;

import io.github.nishiki001.rttc.content.coffee.DrinkItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** A cup from a {@link KegBlock keg}. Two of them within a minute make you dizzy. */
public class BrewItem extends DrinkItem {
    private static final int DIZZY = 300, REACH = 5, FLAMES = 40, BURN = 4; // seconds
    private static final double CONE = 0.8, SPREAD = 0.25, SPEED = 0.35;

    private final Brew brew;

    public BrewItem(Brew brew, Properties properties) {
        super(brew.colour, properties);
        this.brew = brew;
    }

    @Override
    protected void drunk(LivingEntity drinker) {
        if (Cheers.isTipsy(drinker)) {
            drinker.addEffect(new MobEffectInstance(MobEffects.CONFUSION, DIZZY));
        }
        Cheers.brewDrunk(drinker);
        this.brew.effects.forEach(effect -> drinker.addEffect(new MobEffectInstance(effect)));
        if (this.brew == Brew.FIREWATER && drinker.level() instanceof ServerLevel level) {
            breatheFire(level, drinker);
        }
    }

    /** Sets on fire what stands in front of the drinker, but no blocks, nobody they may not fight, and no pets of theirs. */
    private static void breatheFire(ServerLevel level, LivingEntity drinker) {
        Vec3 from = drinker.getEyePosition().subtract(0, 0.2, 0), look = drinker.getLookAngle();
        RandomSource random = level.random;
        for (int i = 0; i < FLAMES; i++) { // a count of 0 gives one of them a direction
            level.sendParticles(ParticleTypes.FLAME, from.x + look.x * 0.5, from.y + look.y * 0.5, from.z + look.z * 0.5, 0,
                    look.x + random.nextGaussian() * SPREAD, look.y + random.nextGaussian() * SPREAD, look.z + random.nextGaussian() * SPREAD, SPEED * (0.3 + random.nextFloat()));
        }
        level.playSound(null, drinker.blockPosition(), SoundEvents.BLAZE_SHOOT, drinker.getSoundSource(), 1, 1);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, drinker.getBoundingBox().inflate(REACH))) {
            Vec3 way = target.getEyePosition().subtract(from);
            boolean friend = drinker instanceof Player player && target instanceof Player other && !player.canHarmPlayer(other)
                    || target instanceof OwnableEntity pet && drinker.getUUID().equals(pet.getOwnerUUID());
            if (target != drinker && !friend && way.length() <= REACH && way.normalize().dot(look) > CONE && drinker.hasLineOfSight(target)) {
                target.igniteForSeconds(BURN);
            }
        }
    }
}
