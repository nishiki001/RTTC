package io.github.nishiki001.rttc.content.satellite;

import io.github.nishiki001.rttc.content.weather.SkyRocket;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Takes a satellite up. */
public class SatelliteRocket extends SkyRocket {
    public SatelliteRocket(EntityType<? extends SatelliteRocket> type, Level level) {
        super(type, level);
    }

    SatelliteRocket(Level level, Vec3 at, ItemStack item) {
        super(ModEntities.SATELLITE_ROCKET.get(), level, at, item);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.LASER_SATELLITE.get();
    }

    @Override
    protected boolean arrive(ServerLevel level) {
        if (!Satellites.canFlyAbove(level) || !(getOwner() instanceof ServerPlayer owner)) {
            return false;
        }
        Satellites.of(level).add(owner.getUUID(), level.getGameTime());
        owner.displayClientMessage(Component.translatable("message.rttc.satellite.arrived"), true);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.AMBIENT, 8, 1.5F);
        level.sendParticles(ParticleTypes.END_ROD, getX(), getY(), getZ(), 40, 0.5, 0.5, 0.5, 0.2);
        return true;
    }
}
