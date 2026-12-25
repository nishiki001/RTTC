package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Narrower and faster than the car, and better off the road. Where a slope ends it takes off. */
public class Motorbike extends RoadCar {
    public static final float WIDTH = 0.9F, HEIGHT = 1.1F;
    /** Of its wheels, in blocks. */
    public static final double RADIUS = 0.38;
    /** Blocks a tick: 22 and 10 a second. */
    static final double FAST = 1.1, SOFT = 0.5;
    private static final double SEAT = 0.55, SADDLE = -0.05, PILLION = -0.6;
    /** A jump: from how steep a way and how fast, and how much of its climbing it keeps. */
    private static final double STEEP = 0.12, QUICK = 0.4, KEEPS = 1.2, HIGHEST = 0.7;
    /** How soon it feels a slope, and how slowly it forgets it: its back wheel is still on the edge when the front one is long over it. */
    private static final double FEELS = 0.5, FORGETS = 0.15;
    /** How many more steps it takes in a tick. */
    private static final int STEPS = 3;
    /** Its springs are good for so many blocks. */
    private static final float SPRINGS = 10;

    /** Blocks that it has climbed a tick, lately. */
    private double climbing;

    public Motorbike(EntityType<? extends Motorbike> type, Level level) {
        super(type, level);
    }

    @Override
    void drive(float ahead, float left) {
        Vec3 before = position();
        double speed = getDeltaMovement().horizontalDistance();
        boolean ground = onGround();
        super.drive(ahead, left);
        climb(before, speed);
        if (onGround()) {
            double climbed = getY() - before.y;
            this.climbing = Mth.lerp(climbed > this.climbing ? FEELS : FORGETS, this.climbing, climbed);
            return;
        }
        Vec3 motion = getDeltaMovement();
        if (ground && this.climbing > STEEP && motion.horizontalDistance() > QUICK) {
            setDeltaMovement(motion.x, Math.min(HIGHEST, this.climbing * KEEPS), motion.z);
        }
        this.climbing = 0;
    }

    /** Vanilla goes up one step a tick and then stands still. On stairs it is faster than that. */
    private void climb(Vec3 before, double speed) {
        double y = before.y, forwards = position().subtract(before).dot(heading()) < 0 ? -1 : 1;
        for (int i = 0; i < STEPS && this.horizontalCollision && onGround() && getY() > y; i++) {
            y = getY();
            Vec3 way = heading().scale(forwards);
            double rest = speed - position().subtract(before).horizontalDistance();
            if (rest > 0) {
                setDeltaMovement(way.x * rest, -GRAVITY, way.z * rest);
                move(MoverType.SELF, getDeltaMovement());
            }
            setDeltaMovement(way.x * speed, getDeltaMovement().y, way.z * speed);
        }
    }

    /** In the air nothing slows it down. */
    @Override
    protected double top() {
        return !onGround() || super.top() == ROAD ? FAST : SOFT;
    }

    @Override
    protected double radius() {
        return RADIUS;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return distance > SPRINGS && super.causeFallDamage(distance - SPRINGS, multiplier, source);
    }

    @Override
    protected Vec3 exhaust() {
        return new Vec3(-0.25, 0.35, -0.95);
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return new Vec3(0, SEAT, getPassengers().indexOf(entity) == 1 ? PILLION : SADDLE).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.MOTORBIKE.get();
    }
}
