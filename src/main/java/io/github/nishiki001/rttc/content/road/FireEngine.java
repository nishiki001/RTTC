package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.content.farming.Watering;
import io.github.nishiki001.rttc.content.fluid.SeveralTanks;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** A car with a tank of water and a cannon that points where its driver looks. The jet puts out fires, wets fields, cools lava and pushes everybody away. */
public class FireEngine extends RoadCar {
    public static final float WIDTH = 1.8F, HEIGHT = 1.9F;
    /** In buckets, and in mB a tick: almost 3 minutes. */
    static final int WATER = 16, THIRST = 5;
    /** The way of the water: so many pieces at the most, blocks for each, and how much more it bends down in each. */
    private static final int PIECES = 20;
    private static final double SPEED = 1.5, FALLS = 0.045;
    /** Ticks from one look at what it hits to the next, and from one bucket out of a pond to the next; and how far away that may be. */
    private static final int INTERVAL = 4, FILL_INTERVAL = 20, POND = 3;
    /** Around where it hits, in blocks. */
    private static final int WET = 2;
    private static final double PUSH = 0.35, WIDE = 0.6;
    private static final float DAMAGE = 3;
    private static final double SEAT = 0.75, SIDE = 0.33, AHEAD = 0.2, CANNON_HEIGHT = 2.35, CANNON_BACK = 0.45, BARREL = 0.8;
    private static final int TONE = 12, SPLASHES = 6;
    private static final EntityDataAccessor<Boolean> JET = SynchedEntityData.defineId(FireEngine.class, EntityDataSerializers.BOOLEAN), SIREN = SynchedEntityData.defineId(FireEngine.class, EntityDataSerializers.BOOLEAN);

    private final FluidTank water = new FluidTank(WATER * FluidType.BUCKET_VOLUME, fluid -> fluid.is(FluidTags.WATER));
    private final IFluidHandler inlet = SeveralTanks.of(this.diesel, TankAccess.fillOnly(this.water));

    public FireEngine(EntityType<? extends FireEngine> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(JET, false);
        builder.define(SIREN, false);
    }

    @Override
    public IFluidHandler inlet() {
        return this.inlet;
    }

    public boolean hasJet() {
        return this.entityData.get(JET);
    }

    public boolean hasSiren() {
        return this.entityData.get(SIREN);
    }

    /** Siren and lights, on or off. */
    @Override
    public void onHorn() {
        this.entityData.set(SIREN, !hasSiren());
    }

    @Override
    public SoundEvent horn() {
        return SoundEvents.BELL_BLOCK;
    }

    @Override
    protected void jumped(ServerPlayer driver) {
        if (!hasJet() && this.water.getFluidAmount() < THIRST) {
            driver.displayClientMessage(Component.translatable("message.rttc.fire_engine.empty"), true);
        } else {
            this.entityData.set(JET, !hasJet());
        }
    }

    @Override
    Component status() {
        return Component.translatable("message.rttc.fire_engine.water", super.status(), this.water.getFluidAmount() / FluidType.BUCKET_VOLUME, WATER);
    }

    /** Where the water comes out, for somebody who looks that way. */
    public Vec3 nozzle(Vec3 at, float yaw, Vec3 way) {
        return at.add(0, CANNON_HEIGHT, 0).subtract(Vec3.directionFromRotation(0, yaw).scale(CANNON_BACK)).add(way.scale(BARREL));
    }

    /** The way of the water until it hits something: from the nozzle, point by point. hit gets the block, if there is one. */
    public static List<Vec3> path(Level level, Entity source, Vec3 from, Vec3 way, BlockHitResult[] hit) {
        List<Vec3> path = new ArrayList<>(PIECES + 1);
        path.add(from);
        Vec3 at = from, motion = way.scale(SPEED);
        for (int i = 0; i < PIECES; i++) {
            Vec3 next = at.add(motion);
            BlockHitResult block = level.clip(new ClipContext(at, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, source));
            path.add(block.getLocation());
            if (block.getType() != HitResult.Type.MISS) {
                hit[0] = block;
                break;
            }
            at = next;
            motion = motion.add(0, -FALLS, 0);
        }
        return path;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) {
            return;
        }
        if (!(getControllingPassenger() instanceof ServerPlayer driver)) {
            if (hasJet() || hasSiren()) {
                this.entityData.set(JET, false);
                this.entityData.set(SIREN, false);
            }
            return;
        }
        if (hasJet()) {
            this.water.drain(THIRST, IFluidHandler.FluidAction.EXECUTE);
            if (this.water.getFluidAmount() < THIRST) {
                this.entityData.set(JET, false);
                driver.displayClientMessage(Component.translatable("message.rttc.fire_engine.empty"), true);
            } else if (this.tickCount % INTERVAL == 0) {
                spray(level, driver);
            }
        } else if (this.tickCount % FILL_INTERVAL == 0 && Math.abs(driver.zza) < 0.01F && this.water.getSpace() > 0 && isAtPond(level)) {
            this.water.fill(new FluidStack(Fluids.WATER, FluidType.BUCKET_VOLUME), IFluidHandler.FluidAction.EXECUTE);
            playSound(SoundEvents.BUCKET_FILL, 0.6F, 0.8F);
            driver.displayClientMessage(status(), true);
        }
    }

    private boolean isAtPond(ServerLevel level) {
        BlockPos middle = blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-POND, -POND, -POND), middle.offset(POND, 0, POND))) {
            if (level.isLoaded(pos) && level.getFluidState(pos).isSourceOfType(Fluids.WATER)) {
                return true;
            }
        }
        return false;
    }

    void spray(ServerLevel level, ServerPlayer driver) {
        Vec3 way = driver.getLookAngle();
        BlockHitResult[] hit = new BlockHitResult[1];
        List<Vec3> path = path(level, this, nozzle(position(), getYRot(), way), way, hit);
        Set<Entity> wet = new HashSet<>();
        for (int i = 1; i < path.size(); i++) {
            Vec3 from = path.get(i - 1), to = path.get(i);
            for (Entity other : level.getEntities(this, new AABB(from, to).inflate(WIDE), other -> !other.isSpectator() && !isPassengerOfSameVehicle(other))) {
                if (wet.add(other)) {
                    hose(other, driver, to.subtract(from).normalize());
                }
            }
            BlockPos pos = BlockPos.containing(to);
            if (level.isLoaded(pos)) {
                Watering.wet(level, pos, level.getBlockState(pos));
            }
        }
        if (hit[0] != null) {
            BlockPos middle = hit[0].getBlockPos();
            for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-WET, -1, -WET), middle.offset(WET, WET, WET))) {
                if (level.isLoaded(pos)) {
                    BlockState state = level.getBlockState(pos);
                    if (state.is(Blocks.LAVA) && driver.mayBuild()) {
                        cool(level, pos.immutable(), state, driver);
                    } else {
                        Watering.wet(level, pos, state);
                    }
                }
            }
        }
    }

    /** As if water had run into it. */
    private static void cool(ServerLevel level, BlockPos pos, BlockState lava, ServerPlayer driver) {
        if (Digging.place(level, pos, (lava.getFluidState().isSource() ? Blocks.OBSIDIAN : Blocks.COBBLESTONE).defaultBlockState(), driver)) {
            level.levelEvent(1501, pos, 0); // vanilla's hiss and steam
        }
    }

    /** Nobody burns any longer. It hurts those that can't stand water, and pushes everybody but players that the driver may not fight. */
    private static void hose(Entity other, ServerPlayer driver, Vec3 way) {
        other.clearFire();
        if (other instanceof Player player && !driver.canHarmPlayer(player)) {
            return;
        }
        if (other instanceof LivingEntity living && living.isSensitiveToWater()) {
            living.hurt(living.damageSources().playerAttack(driver), DAMAGE);
        }
        if (other.isPushable()) {
            other.push(way.x * PUSH, 0.08, way.z * PUSH);
            other.hurtMarked = true;
        }
    }

    @Override
    protected void animate(double moved) {
        super.animate(moved);
        if (hasSiren() && this.tickCount % TONE == 0) {
            level().playLocalSound(this, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.NEUTRAL, 2, this.tickCount / TONE % 2 == 0 ? 0.94F : 1.26F);
        }
        LivingEntity driver = getControllingPassenger();
        if (!hasJet() || driver == null) {
            return;
        }
        List<Vec3> path = path(level(), this, nozzle(position(), getYRot(), driver.getLookAngle()), driver.getLookAngle(), new BlockHitResult[1]);
        Vec3 end = path.getLast();
        for (int i = 0; i < SPLASHES; i++) {
            level().addParticle(i == 0 ? ParticleTypes.CLOUD : ParticleTypes.SPLASH, end.x + this.random.nextGaussian() * 0.5, end.y + 0.1, end.z + this.random.nextGaussian() * 0.5, 0, 0.05, 0);
        }
        if (this.tickCount % INTERVAL == 0) {
            level().playLocalSound(this, SoundEvents.WEATHER_RAIN, SoundSource.NEUTRAL, 0.4F, 1.4F);
        }
    }

    /** Behind the bonnet; the driver on the left. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return new Vec3(getPassengers().indexOf(entity) == 1 ? -SIDE : SIDE, SEAT, AHEAD).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected Vec3 exhaust() {
        return new Vec3(0.6, 0.4, -1.9);
    }

    @Override
    protected double radius() {
        return 0.39;
    }

    /** The jet reaches far out of it. */
    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(hasJet() ? PIECES * SPEED : 1.5);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.FIRE_ENGINE.get();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("water", this.water.writeToNBT(registryAccess(), new CompoundTag()));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.water.readFromNBT(registryAccess(), tag.getCompound("water"));
    }
}
