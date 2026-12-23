package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.content.oil.DieselTank;
import io.github.nishiki001.rttc.kinetic.MachineFilling;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;

/** Needs only diesel, and is faster. */
public class DieselLocomotive extends Locomotive {
    public static final int BUCKETS = 16;
    private static final double FASTER = 1.5;
    /** Less than a block in a tick, or it would jump over stations and signals. */
    private static final double MOST = 0.95;
    private static final int KNOCK_INTERVAL = 4;

    private final DieselTank tank = new DieselTank(BUCKETS);
    public final IFluidHandler diesel = this.tank.inlet;

    public DieselLocomotive(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    public double getMaxSpeedWithRail() {
        return Math.min(MOST, super.getMaxSpeedWithRail() * FASTER);
    }

    @Override
    protected boolean hasFuel() {
        return !this.tank.isEmpty();
    }

    @Override
    protected void useFuel() {
        this.tank.burn();
    }

    @Override
    protected boolean fill(Player player, InteractionHand hand) {
        return MachineFilling.use(player.getItemInHand(hand), this.level(), player, hand, this.diesel, EmptyItemHandler.INSTANCE).consumesAction();
    }

    @Override
    protected SoundEvent horn() {
        return SoundEvents.NOTE_BLOCK_DIDGERIDOO.value();
    }

    @Override
    protected void puff() {
        if (this.random.nextInt(3) == 0) {
            Vec3 exhaust = position().add(heading().scale(0.1)).add(0, 1.3, 0);
            this.level().addParticle(ParticleTypes.SMOKE, exhaust.x, exhaust.y, exhaust.z, 0, 0.04, 0);
        }
        if (this.tickCount % KNOCK_INTERVAL == 0) {
            this.level().playLocalSound(this, SoundEvents.PISTON_CONTRACT, SoundSource.NEUTRAL, 0.05F, 0.5F);
        }
    }

    @Override
    Component status() {
        return Component.translatable("message.rttc.diesel_locomotive." + (this.tank.isEmpty() ? "no_fuel" : isRunning() ? "on" : "off"),
                this.tank.buckets(), BUCKETS);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.DIESEL_LOCOMOTIVE.get();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.tank.save(tag, registryAccess());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.tank.load(tag, registryAccess());
    }
}
