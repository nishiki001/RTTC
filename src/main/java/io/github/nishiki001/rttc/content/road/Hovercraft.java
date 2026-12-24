package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

/** Floats on a cushion of air, over land and water alike. A big fan pushes it, so it slides on where it was going when it turns. */
public class Hovercraft extends RoadCar {
    public static final float WIDTH = 1.9F, HEIGHT = 1.2F;
    /** Blocks a tick: 13 a second. */
    static final double FAST = 0.65;
    /** What is left of its speed after a tick; without a driver or fuel the skirt drags. */
    private static final double SLIDES = 0.97, DRAGS = 0.9, BACKWARDS = 0.4;
    private static final float TURN = 3;
    /** Above the water, so that a bank as high as the water is no step, and how far down it looks for it. */
    private static final double CUSHION = 0.15, RISE = 0.3, NEAR = 0.05;
    private static final int DOWN = 2;
    private static final float FAN = 0.9F;

    /** On the client: radians. */
    private float fan, oldFan;

    public Hovercraft(EntityType<? extends Hovercraft> type, Level level) {
        super(type, level);
    }

    @Override
    void drive(float ahead, float left) {
        Vec3 motion = getDeltaMovement();
        boolean runs = isFuelled() && !isInWater() && (ahead != 0 || left != 0);
        if (isFuelled()) {
            this.turned = -left * TURN;
            setYRot(getYRot() + this.turned);
        }
        double slides = runs ? SLIDES : DRAGS;
        Vec3 push = heading().scale(runs ? FAST * (1 - SLIDES) * (ahead > 0 ? ahead : ahead * BACKWARDS) : 0);
        double y = (motion.y - GRAVITY) * AIR, above = getY() - surface() - CUSHION;
        if (above <= NEAR) {
            y = Mth.clamp(-above * RISE, -RISE, RISE);
            setOnGround(true); // then it climbs a bank
            resetFallDistance();
        } else {
            y = Math.max(y, -above);
        }
        setDeltaMovement(motion.x * slides + push.x, y, motion.z * slides + push.z);
        move(MoverType.SELF, getDeltaMovement());
    }

    /** How high the water under it is; far down if there is none. */
    private double surface() {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(getX(), 0, getZ());
        int top = Mth.floor(getY() + 0.6);
        for (int y = top; y >= top - DOWN; y--) {
            FluidState fluid = level().getFluidState(pos.setY(y));
            if (fluid.is(FluidTags.WATER)) {
                return y + fluid.getHeight(level(), pos);
            }
        }
        return Double.NEGATIVE_INFINITY;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) {
            return;
        }
        this.oldFan = this.fan;
        LivingEntity driver = getControllingPassenger();
        if (driver == null || !isFuelled()) {
            return;
        }
        this.fan += FAN;
        if (surface() > getY() - 1 && position().distanceToSqr(this.xo, this.yo, this.zo) > 0.01) {
            for (int side = -1; side <= 1; side += 2) {
                Vec3 at = position().add(new Vec3(side * WIDTH / 2, 0, 0.6 - 1.6 * this.random.nextDouble()).yRot(-getYRot() * Mth.DEG_TO_RAD));
                level().addParticle(ParticleTypes.SPLASH, at.x, at.y + 0.1, at.z, 0, 0.1, 0);
            }
        }
    }

    public float fan(float partialTick) {
        return Mth.lerp(partialTick, this.oldFan, this.fan);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.HOVERCRAFT.get();
    }
}
