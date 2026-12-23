package io.github.nishiki001.rttc.content.drinks;

import java.util.List;

import io.github.nishiki001.rttc.registry.ModAttachments;
import io.github.nishiki001.rttc.registry.ModTriggers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/** Who empties a cup together with somebody else feels better than alone, whatever was in it. */
public final class Cheers {
    /** In blocks, and in ticks between the two. */
    private static final int NEAR = 6, TOGETHER = 200;
    private static final int TIPSY = 1200, HEARTS = 2400;

    private Cheers() {}

    /** On the server. */
    public static void drunk(LivingEntity drinker) {
        if (!(drinker instanceof ServerPlayer player)) {
            return;
        }
        long now = player.level().getGameTime();
        List<ServerPlayer> round = player.serverLevel().players().stream()
                .filter(other -> other == player || other.distanceToSqr(player) <= NEAR * NEAR && isWithin(other.getData(ModAttachments.LAST_CUP), now, TOGETHER)).toList();
        player.setData(ModAttachments.LAST_CUP, now);
        if (round.size() < 2) {
            return;
        }
        for (ServerPlayer friend : round) {
            friend.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, HEARTS));
            friend.displayClientMessage(Component.translatable("message.rttc.cheers"), true);
            friend.serverLevel().sendParticles(ParticleTypes.HEART, friend.getX(), friend.getY() + 2.2, friend.getZ(), 3, 0.3, 0.1, 0.3, 0);
            ModTriggers.CHEERS.get().trigger(friend);
        }
        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.PLAYERS, 2, 1.5F);
    }

    static boolean isTipsy(LivingEntity drinker) {
        return isWithin(drinker.getData(ModAttachments.LAST_BREW), drinker.level().getGameTime(), TIPSY);
    }

    static void brewDrunk(LivingEntity drinker) {
        drinker.setData(ModAttachments.LAST_BREW, drinker.level().getGameTime());
    }

    /** 0 is never. */
    private static boolean isWithin(long last, long now, int ticks) {
        return last > 0 && now - last <= ticks;
    }
}
