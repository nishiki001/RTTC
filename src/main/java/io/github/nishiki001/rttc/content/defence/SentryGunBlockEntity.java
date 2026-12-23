package io.github.nishiki001.rttc.content.defence;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Looks around once a second. While it has a target it shoots twice a second. */
public class SentryGunBlockEntity extends ElectricBlockEntity implements Described {
    /** In J for each shot. */
    public static final int SHOT = 500;
    public static final int RANGE = 16;
    private static final int LOOK = 20, RELOAD = 10, TURN = 4;
    /** Blocks an arrow flies in a tick, and how much faster it falls after each. */
    private static final float SPEED = 3, GRAVITY = 0.05F;
    /** Around something, where arrows hit it already, and what an arrow this fast does. */
    private static final double TOUCHING = 0.3;
    private static final float DAMAGE = 6;
    /** From the middle of the block to the end of the barrel. */
    private static final double BARREL = 0.75;
    /** How high the gun is on its foot. */
    public static final double HEIGHT = 11 / 16.0;
    private static final int YAW = 0, PITCH = 1;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);
    public final ItemStackHandler arrows = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(ItemTags.ARROWS) && stack.getItem() instanceof ArrowItem;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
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
        if (!on || this.arrows.getStackInSlot(0).isEmpty() || this.energy.energy() < SHOT) {
            return;
        }
        Vec3 middle = Vec3.atBottomCenterOf(this.worldPosition).add(0, HEIGHT, 0);
        for (LivingEntity monster : Targets.near(level, middle, RANGE)) {
            if (monster instanceof EnderMan || monster.getType().is(EntityTypeTags.DEFLECTS_PROJECTILES)) {
                continue; // arrows never hit them
            }
            Vec3 way = ahead(monster, middle).subtract(middle), muzzle = middle.add(way.normalize().scale(BARREL)), at = monster.getBoundingBox().getCenter();
            if (Targets.sees(level, muzzle, at) && Targets.isSafe(level, muzzle, at)) {
                shoot(level, muzzle, way, monster);
                this.wait = RELOAD;
                return;
            }
        }
    }

    /** Where to aim so that the arrow meets the monster on its way, and on its own way down. */
    private static Vec3 ahead(LivingEntity monster, Vec3 from) {
        Vec3 at = monster.getBoundingBox().getCenter(), moved = monster.position().subtract(monster.xOld, monster.yOld, monster.zOld);
        double ticks = at.distanceTo(from) / SPEED;
        return at.add(moved.x * ticks, GRAVITY * ticks * ticks / 2, moved.z * ticks);
    }

    private void shoot(ServerLevel level, Vec3 muzzle, Vec3 way, LivingEntity monster) {
        ItemStack arrow = this.arrows.extractItem(0, 1, false);
        Projectile projectile = ((ArrowItem) arrow.getItem()).asProjectile(level, muzzle, arrow, Direction.UP); // as a dispenser does it
        projectile.shoot(way.x, way.y, way.z, SPEED, 0.5F);
        if (monster.getBoundingBox().inflate(TOUCHING).contains(muzzle)) { // an arrow doesn't hit what it is in already
            monster.hurt(level.damageSources().source(DamageTypes.ARROW, projectile), DAMAGE);
        } else {
            level.addFreshEntity(projectile);
        }
        this.energy.use(SHOT);
        setChanged();
        level.playSound(null, muzzle.x, muzzle.y, muzzle.z, SoundEvents.CROSSBOW_SHOOT, SoundSource.BLOCKS, 0.8F, 1.2F + level.random.nextFloat() * 0.2F);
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
        int count = this.arrows.getStackInSlot(0).getCount();
        return this.level.hasNeighborSignal(this.worldPosition) ? Component.translatable("message.rttc.tesla_coil.off")
                : count == 0 ? Component.translatable("message.rttc.sentry_gun.no_arrows")
                : this.energy.energy() < SHOT ? Component.translatable("message.rttc.sentry_gun.empty") : Component.translatable("message.rttc.sentry_gun.ready", count);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("arrows", this.arrows.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.arrows.deserializeNBT(registries, tag.getCompound("arrows"));
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.in(this.arrows, 0);
    }
}
