package io.github.nishiki001.rttc.content.defence;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.FlashPayload;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.InputSlot;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Looks around once a second. While it has a target it shoots twice a second. */
public class SentryGunBlockEntity extends ElectricBlockEntity implements Described {
    public static final ResourceKey<DamageType> BULLET = ResourceKey.create(Registries.DAMAGE_TYPE, RTTC.id("bullet"));
    /** In J for each shot. */
    public static final int SHOT = 1000;
    public static final int RANGE = 24;
    /** For what a searchlight has marked. */
    public static final int MARKED_RANGE = 40;
    private static final int LOOK = 20, RELOAD = 10, TURN = 4;
    private static final float DAMAGE = 8;
    /** From the middle of the block to the end of the barrel. */
    private static final double BARREL = 0.75;
    /** How high the gun is on its foot. */
    public static final double HEIGHT = 11 / 16.0;
    private static final int YAW = 0, PITCH = 1;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);
    public final InputSlot bullets = new InputSlot(this, stack -> stack.is(ModItems.BULLET));
    private int wait = Math.floorMod(this.worldPosition.hashCode(), LOOK);
    /** On the client: in degrees, where it looked before and where it looks now. */
    private float oldYaw, yaw, oldPitch, pitch;
    private long turned;

    public SentryGunBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SENTRY_GUN.get(), pos, state, new EnergyStore(8 * SHOT, 2 * SHOT / 20.0));
    }

    @Override
    public void serverTick() {
        if (--this.wait > 0) {
            return;
        }
        this.wait = LOOK;
        ServerLevel level = (ServerLevel) this.level;
        boolean on = !level.hasNeighborSignal(this.worldPosition);
        this.energy.setOpen(on);
        if (!on || this.bullets.stack().isEmpty() || this.energy.energy() < SHOT) {
            return;
        }
        Vec3 middle = Vec3.atBottomCenterOf(this.worldPosition).add(0, HEIGHT, 0);
        for (LivingEntity monster : Targets.near(level, middle, MARKED_RANGE)) {
            if (!monster.hasEffect(MobEffects.GLOWING) && !monster.getBoundingBox().intersects(AABB.ofSize(middle, 2 * RANGE, 2 * RANGE, 2 * RANGE))) {
                continue;
            }
            Vec3 at = monster.getBoundingBox().getCenter(), way = at.subtract(middle), muzzle = middle.add(way.normalize().scale(BARREL));
            if (Targets.sees(level, muzzle, at) && Targets.isSafe(level, muzzle, at)) {
                shoot(level, muzzle, at, way, monster);
                this.wait = RELOAD;
                return;
            }
        }
    }

    /** It hits at once, as the lightning of a Tesla coil does. */
    private void shoot(ServerLevel level, Vec3 muzzle, Vec3 at, Vec3 way, LivingEntity monster) {
        this.bullets.use(1);
        monster.hurt(new DamageSource(level.damageSources().source(BULLET).typeHolder(), muzzle), DAMAGE); // with the place, or it is thrown anywhere
        FlashPayload.send(level, muzzle, at, FlashPayload.Look.BULLET);
        this.energy.use(SHOT);
        setChanged();
        level.playSound(null, muzzle.x, muzzle.y, muzzle.z, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.BLOCKS, 0.35F, 1.5F + level.random.nextFloat() * 0.2F);
        level.blockEvent(this.worldPosition, getBlockState().getBlock(), YAW, Mth.floor(Math.toDegrees(Mth.atan2(way.z, way.x)) * 256 / 360) & 255);
        level.blockEvent(this.worldPosition, getBlockState().getBlock(), PITCH, Mth.floor(Math.toDegrees(Mth.atan2(way.y, way.horizontalDistance()))) + 90);
    }

    /** The clients only hear where it aims when it shoots. */
    @Override
    public boolean triggerEvent(int id, int value) {
        if (id != YAW && id != PITCH) {
            return super.triggerEvent(id, value);
        }
        if (this.level.isClientSide) {
            if (id == YAW) {
                this.oldYaw = yaw(1);
                this.oldPitch = pitch(1);
                this.turned = this.level.getGameTime();
                this.yaw = value * 360 / 256F;
            } else {
                this.pitch = value - 90;
            }
        }
        return true;
    }

    /** In degrees from the east to the south. */
    public float yaw(float partialTick) {
        return Mth.rotLerp(progress(partialTick), this.oldYaw, this.yaw);
    }

    /** In degrees upwards. */
    public float pitch(float partialTick) {
        return Mth.lerp(progress(partialTick), this.oldPitch, this.pitch);
    }

    private float progress(float partialTick) {
        return Mth.clamp((this.level.getGameTime() - this.turned + partialTick) / TURN, 0, 1);
    }

    @Override
    public Component describe() {
        int count = this.bullets.stack().getCount();
        return this.level.hasNeighborSignal(this.worldPosition) ? Component.translatable("message.rttc.tesla_coil.off")
                : count == 0 ? Component.translatable("message.rttc.sentry_gun.no_bullets")
                : this.energy.energy() < SHOT ? Component.translatable("message.rttc.sentry_gun.empty") : Component.translatable("message.rttc.sentry_gun.ready", count);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("bullets", this.bullets.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.bullets.deserializeNBT(registries, tag.getCompound("bullets"));
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.in(this.bullets, 0);
    }
}
