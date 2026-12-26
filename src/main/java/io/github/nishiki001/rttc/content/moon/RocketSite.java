package io.github.nishiki001.rttc.content.moon;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A block entity where a rocket stands, takes off and comes down: {@link MissionControlBlockEntity} at home and {@link LandedRocketBlockEntity} where it brings
 * somebody. A flight is only a phase and the time it began, so no entity can get lost, and it goes on while nobody is near.
 */
public interface RocketSite {
    /** In ticks; 0 lasts until something happens, or as long as the {@link Planet} is far. */
    enum Phase {
        ON_THE_PAD(0), COUNTDOWN(200), RISING(200), AWAY(0), LANDING(200), OUT_THERE(0);

        final int ticks;

        Phase(int ticks) {
            this.ticks = ticks;
        }
    }

    /** Blocks a tick, each tick. */
    double FASTER = 0.012;
    /** How high it has come when it is out of sight. */
    double TOP = FASTER * 200 * 200 / 2;
    /** How far away one hears it, sees its smoke and is told about it. */
    int NEAR = 24, FAR = 256, LOUD = 8;
    float HOT = 8;

    Level getLevel();

    BlockPos getBlockPos();

    Rocket rocket();

    Phase phase();

    /** The game time at which the phase began. */
    long since();

    /** Whether somebody flies along. */
    boolean crewed();

    /** Between which two places it flies: null is home. */
    Planet planet();

    /** How much of the rocket stands there, from 0 to 1. */
    float built();

    /** The block the rocket stands on. */
    BlockPos pad();

    Direction facing();

    /** How far away from the middle of the pad it burns. */
    int fire();

    /** Brings somebody out of their seat to the other end of the flight. False if there is no such place. */
    boolean arrive(ServerPlayer player);

    /** How high the rocket is, or -1 if it can't be seen. It comes down as it went up. Whoever flies along sees it until they are there. */
    default double height(float partialTick) {
        double ticks = getLevel().getGameTime() - since() + partialTick;
        return switch (phase()) {
            case RISING -> FASTER * ticks * ticks / 2;
            case LANDING -> FASTER * Mth.square(Math.max(0, phase().ticks - ticks)) / 2;
            case AWAY -> crewed() && ticks < planet().ride ? TOP : -1;
            case OUT_THERE -> -1;
            default -> 0;
        };
    }

    /** From 0 on the ground to 1 when the sky is black, and then how far the way is done, from 0 to 1. For the rider's own game. */
    default float space(float partialTick) {
        return phase() == Phase.AWAY ? 1 : phase() == Phase.RISING ? (float) Math.clamp(height(partialTick) / TOP * 1.3 - 0.3, 0, 1) : 0;
    }

    default float way(float partialTick) {
        return phase() == Phase.AWAY ? Math.clamp((getLevel().getGameTime() - since() + partialTick) / planet().ride, 0, 1) : 0;
    }

    private List<RocketSeat> seated(ServerLevel level) {
        return level.getEntitiesOfClass(RocketSeat.class, new AABB(pad().above()).inflate(2, 0, 2).expandTowards(0, 8, 0),
                seat -> seat.belongsTo(getBlockPos()) && seat.isVehicle());
    }

    default boolean hasCrew(ServerLevel level) {
        return !seated(level).isEmpty();
    }

    /** During the countdown there are seats up to {@link Rocket#seats}. */
    default boolean board(ServerLevel level, Player player) {
        if (phase() != Phase.COUNTDOWN || player.isPassenger()) {
            return false;
        }
        List<RocketSeat> seated = seated(level);
        if (seated.size() >= rocket().seats) {
            player.displayClientMessage(Component.translatable("message.rttc.moon.full"), false);
            return false;
        }
        int slot = 0;
        while (slot < rocket().seats) {
            int candidate = slot;
            if (seated.stream().noneMatch(seat -> seat.seat() == candidate)) {
                break;
            }
            slot++;
        }
        RocketSeat seat = new RocketSeat(level, getBlockPos(), pad(), facing(), rocket(), slot);
        level.addFreshEntity(seat);
        return player.startRiding(seat, true);
    }

    /** Fire and smoke below the rocket. Nobody should stand on the pad. */
    default void burn(ServerLevel level) {
        double height = height(0);
        Rocket rocket = rocket();
        Vec3 nozzle = Vec3.atBottomCenterOf(pad().above()).add(0, height, 0);
        if (level.getGameTime() % 2 == 0) {
            particles(level, ParticleTypes.FLAME, nozzle, 12, 0.3 * rocket.scale);
            particles(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, nozzle, 4, 0.4 * rocket.scale);
            if (height < rocket.padHeight) {
                particles(level, ParticleTypes.LARGE_SMOKE, Vec3.atBottomCenterOf(pad().above()), 20, 1.8 * rocket.scale);
            }
        }
        if (level.getGameTime() % 5 == 0) {
            sound(level, height, SoundEvents.BLAZE_SHOOT, LOUD, 0.5F);
        }
        if (height < rocket.padHeight && level.getGameTime() % 10 == 0) {
            for (LivingEntity burnt : level.getEntitiesOfClass(LivingEntity.class, new AABB(pad().above()).inflate(fire(), 0, fire()).expandTowards(0, 2, 0), near -> !(near.getVehicle() instanceof RocketSeat))) {
                burnt.igniteForSeconds(4);
                burnt.hurt(level.damageSources().inFire(), HOT);
            }
        }
    }

    private static void particles(ServerLevel level, ParticleOptions kind, Vec3 at, int count, double spread) {
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(at) < FAR * FAR) {
                level.sendParticles(player, kind, true, at.x, at.y, at.z, count, spread, 0.1, spread, 0.02);
            }
        }
    }

    default void sound(ServerLevel level, double height, SoundEvent sound, float loud, float pitch) {
        level.playSound(null, pad().getX() + 0.5, pad().getY() + height, pad().getZ() + 0.5, sound, SoundSource.BLOCKS, loud, pitch);
    }

    /** The seconds until lift-off, loudly. */
    default void count(ServerLevel level, long left) {
        if (left % 20 == 0) {
            tell(level, Component.literal(Long.toString(left / 20)).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            sound(level, 0, SoundEvents.NOTE_BLOCK_BIT.value(), 2, left == 20 ? 1.6F : 0.8F);
        }
    }

    default void tell(ServerLevel level, Component text) {
        for (ServerPlayer player : level.players()) {
            if (player.blockPosition().closerThan(getBlockPos(), NEAR)) {
                player.displayClientMessage(text, true);
            }
        }
    }
}
