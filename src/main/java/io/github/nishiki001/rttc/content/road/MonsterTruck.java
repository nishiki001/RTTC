package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.mixin.LivingEntityAccessor;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModTags;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** It needs no road: it goes up two blocks at once, over parked cars too, and flattens plants, fences and monsters. The key for jumping makes it hop. */
public class MonsterTruck extends RoadCar {
    public static final float WIDTH = 2.4F, HEIGHT = 2.7F;
    /** Of its wheels, in blocks. */
    public static final double RADIUS = 0.8;
    /** Blocks a tick, on any ground: 14 a second. */
    private static final double SPEED = 0.7;
    private static final double HOP = 0.6;
    /** It flattens from this speed on, and so far around it and ahead. */
    private static final double QUICK = 0.15, AROUND = 0.3, AHEAD = 1.2;
    private static final float DAMAGE = 12;
    private static final double SEAT = 1.55, SIDE = 0.4, BACK = 0.1;
    /** Its springs are good for so many blocks. */
    private static final float SPRINGS = 12;

    /** Where it was a tick ago, on the server. */
    @Nullable
    private Vec3 last;

    public MonsterTruck(EntityType<? extends MonsterTruck> type, Level level) {
        super(type, level);
    }

    /** The driver's own game does the hop, as with all of the driving. */
    @Override
    protected void drive(@Nullable Player driver) {
        if (driver != null && onGround() && runs() && ((LivingEntityAccessor) driver).rttc$isJumping()) {
            hop();
        }
        super.drive(driver);
    }

    void hop() {
        setDeltaMovement(getDeltaMovement().with(Direction.Axis.Y, HOP));
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel level) {
            Vec3 way = this.last == null ? Vec3.ZERO : position().subtract(this.last).multiply(1, 0, 1);
            this.last = position();
            if (getControllingPassenger() instanceof ServerPlayer driver && way.length() > QUICK) {
                flatten(level, driver, way.normalize());
            }
        }
    }

    /** What is in its way. way is one block long. */
    void flatten(ServerLevel level, ServerPlayer driver, Vec3 way) {
        AABB place = getBoundingBox().inflate(AROUND, 0, AROUND).expandTowards(way.scale(AHEAD));
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, place, victim -> victim instanceof Enemy && !hasPassenger(victim))) {
            victim.hurt(damageSources().playerAttack(driver), DAMAGE);
        }
        BlockPos from = BlockPos.containing(place.minX, place.minY, place.minZ), to = BlockPos.containing(place.maxX, place.maxY, place.maxZ);
        for (BlockPos at : BlockPos.betweenClosed(from, to)) {
            if (level.isLoaded(at)) {
                BlockState state = level.getBlockState(at);
                if (state.is(ModTags.FLATTENED) && Digging.isAllowed(level, at.immutable(), state, driver)) {
                    level.destroyBlock(at.immutable(), true, driver);
                }
            }
        }
    }

    @Override
    protected double top() {
        return SPEED;
    }

    @Override
    protected double radius() {
        return RADIUS;
    }

    @Override
    public float maxUpStep() {
        return 2;
    }

    @Override
    protected int thirst() {
        return 3;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return distance > SPRINGS && super.causeFallDamage(distance - SPRINGS, multiplier, source);
    }

    @Override
    protected Vec3 exhaust() {
        return new Vec3(this.random.nextBoolean() ? 0.75 : -0.75, 3.1, -0.45);
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return new Vec3(getPassengers().indexOf(entity) == 1 ? -SIDE : SIDE, SEAT, BACK).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.MONSTER_TRUCK.get();
    }
}
