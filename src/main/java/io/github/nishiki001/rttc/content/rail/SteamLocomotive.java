package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.content.steam.CoalBunker;
import io.github.nishiki001.rttc.kinetic.MachineFilling;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModSounds;
import java.util.Locale;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Burns coal and boils water. */
public class SteamLocomotive extends Locomotive {
    public static final int BUCKETS = 8;
    /** Ticks of driving for 1 mB of water: a bucket for 100 seconds, which is 800 blocks. */
    private static final int WATER_TICKS = 2;
    private static final int CHUFF_INTERVAL = 8;

    public final CoalBunker fuel = new CoalBunker(() -> {});
    private final FluidTank tank = new FluidTank(BUCKETS * FluidType.BUCKET_VOLUME, f -> f.is(FluidTags.WATER));
    /** For pumps and pipes. */
    public final IFluidHandler water = TankAccess.fillOnly(this.tank);
    private int burning, driven;

    public SteamLocomotive(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected boolean hasFuel() {
        return !this.tank.isEmpty() && (this.burning > 0 || this.fuel.count() > 0);
    }

    @Override
    protected void useFuel() {
        if (this.burning <= 0) {
            this.burning = this.fuel.burnOne();
        }
        this.burning--;
        if (++this.driven >= WATER_TICKS) {
            this.driven = 0;
            this.tank.drain(1, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    @Override
    protected boolean fill(Player player, InteractionHand hand) {
        return MachineFilling.use(player.getItemInHand(hand), this.level(), player, hand, this.water, this.fuel).consumesAction();
    }

    @Override
    protected SoundEvent horn() {
        return ModSounds.STEAM_WHISTLE.get();
    }

    @Override
    protected void puff() {
        Vec3 chimney = position().add(heading().scale(0.4)).add(0, 1.3, 0);
        this.level().addParticle(this.random.nextInt(3) == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.CLOUD, chimney.x, chimney.y, chimney.z, 0, 0.05, 0);
        if (this.tickCount % CHUFF_INTERVAL == 0) {
            this.level().playLocalSound(this, SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.06F, 0.6F);
        }
    }

    @Override
    Component status() {
        String key = this.tank.isEmpty() ? "no_water" : !hasFuel() ? "no_fuel" : isRunning() ? "on" : "off";
        return Component.translatable("message.rttc.locomotive." + key, this.fuel.count(),
                String.format(Locale.ROOT, "%.1f", this.tank.getFluidAmount() / (float) FluidType.BUCKET_VOLUME), BUCKETS);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.LOCOMOTIVE.get();
    }

    @Override
    protected void dropContents() {
        spawnAtLocation(this.fuel.getStackInSlot(0).copy());
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("fuel", this.fuel.serializeNBT(registryAccess()));
        tag.put("water", this.tank.writeToNBT(registryAccess(), new CompoundTag()));
        tag.putInt("burning", this.burning);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.fuel.deserializeNBT(registryAccess(), tag.getCompound("fuel"));
        this.tank.readFromNBT(registryAccess(), tag.getCompound("water"));
        this.burning = tag.getInt("burning");
    }
}
