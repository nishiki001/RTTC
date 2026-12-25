package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.content.gear.BatteryItem;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The only one that glides over a {@link Maglev} track. It drives on power, which it gets from the feeders below any rail, and on wheels elsewhere. */
public class SuperconductingLocomotive extends Locomotive {
    /** In J: over 400 blocks at full speed, or ten minutes on its wheels. */
    static final int CAPACITY = 512_000;
    /** In J, for a tick on its wheels, and for a block that it glides on top. */
    private static final int WHEELS = 40, GLIDE = 2000;
    /** In J. Less than this is only for its wheels, so that it always gets to the next feeder. */
    private static final int RESERVE = CAPACITY / 10;
    private static final int HUM_INTERVAL = 40;

    private double energy;

    public SuperconductingLocomotive(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    public double getMaxSpeedWithRail() {
        return fast();
    }

    @Override
    protected boolean hasFuel() {
        return this.energy >= WHEELS;
    }

    @Override
    protected void useFuel() {
        this.energy -= WHEELS;
    }

    boolean canGlide() {
        return isRunning() && this.energy > RESERVE;
    }

    void glide(double blocks) {
        this.energy = Math.max(0, this.energy - blocks * GLIDE);
    }

    double energy() {
        return this.energy;
    }

    /** From the feeder below this rail, if there is one. */
    void charge(ServerLevel level, BlockPos rail) {
        if (this.energy < CAPACITY && level.getBlockState(rail.below()).is(ModBlocks.MAGLEV_FEEDER) && level.getBlockEntity(rail.below()) instanceof MaglevFeederBlockEntity feeder) {
            this.energy += feeder.take(CAPACITY - this.energy);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel level) {
            charge(level, getCurrentRailPosition());
        }
    }

    /** Out of a battery. */
    @Override
    protected boolean fill(Player player, InteractionHand hand) {
        ItemStack battery = player.getItemInHand(hand);
        if (!(battery.getItem() instanceof BatteryItem)) {
            return false;
        }
        if (!this.level().isClientSide) {
            this.energy += EnergyItem.drain(battery, (int) (CAPACITY - this.energy));
            player.displayClientMessage(status(), true);
        }
        return true;
    }

    @Override
    protected SoundEvent horn() {
        return SoundEvents.NOTE_BLOCK_PLING.value();
    }

    @Override
    protected void puff() {
        if (this.tickCount % HUM_INTERVAL == 0) {
            this.level().playLocalSound(this, SoundEvents.BEACON_AMBIENT, SoundSource.NEUTRAL, 0.5F, 1.6F);
        }
    }

    @Override
    Component status() {
        return Component.translatable("message.rttc.superconducting_locomotive." + (!hasFuel() ? "no_fuel" : isRunning() ? "on" : "off"), (int) (100 * this.energy / CAPACITY));
    }

    @Override
    protected Item getDropItem() {
        return ModItems.SUPERCONDUCTING_LOCOMOTIVE.get();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putDouble("energy", this.energy);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.energy = Math.clamp(tag.getDouble("energy"), 0, CAPACITY);
    }
}
