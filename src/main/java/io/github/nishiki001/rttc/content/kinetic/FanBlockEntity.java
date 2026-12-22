package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Keeps nothing but how far the air gets. */
public class FanBlockEntity extends BlockEntity {
    /** Blocks at 1 rad/s. */
    public static final int REACH = 3;
    private static final int LOOK_INTERVAL = 10;
    /** What it adds to the speed each tick at 1 rad/s. From 2 rad/s it is stronger than gravity, which is 0.08. */
    private static final double PUSH = 0.05;
    /** In blocks a tick at 1 rad/s; it doesn't push what is faster. */
    private static final double MAX_SPEED = 0.15;

    private int reach;
    private long looked = Long.MIN_VALUE / 2;

    public FanBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FAN.get(), pos, state);
    }

    void blow() {
        Direction facing = getBlockState().getValue(FanBlock.FACING);
        int speed = getBlockState().getValue(KineticPart.SPEED);
        long now = this.level.getGameTime();
        if (now - this.looked >= LOOK_INTERVAL) {
            this.looked = now;
            this.reach = look(facing, REACH * speed);
        }
        if (this.reach == 0) {
            return;
        }
        BlockPos first = this.worldPosition.relative(facing);
        AABB air = AABB.encapsulatingFullBlocks(first, first.relative(facing, this.reach - 1));
        Vec3 ahead = Vec3.atLowerCornerOf(facing.getNormal());
        for (Entity entity : this.level.getEntitiesOfClass(Entity.class, air, EntitySelector.NO_SPECTATORS)) {
            push(entity, facing, ahead, speed);
        }
        if (this.level.isClientSide && now % 4 == 0) {
            RandomSource random = this.level.random;
            Vec3 at = Vec3.atCenterOf(this.worldPosition).add(ahead.scale(0.6)).add(
                    (random.nextDouble() - 0.5) * 0.7 * (1 - Math.abs(ahead.x)), (random.nextDouble() - 0.5) * 0.7 * (1 - Math.abs(ahead.y)), (random.nextDouble() - 0.5) * 0.7 * (1 - Math.abs(ahead.z)));
            Vec3 wind = ahead.scale(0.12 * speed);
            this.level.addParticle(ParticleTypes.POOF, at.x, at.y, at.z, wind.x, wind.y, wind.z);
        }
    }

    private static void push(Entity entity, Direction facing, Vec3 ahead, int speed) {
        if (entity.isShiftKeyDown() || entity.isPassenger() || entity.noPhysics || entity instanceof Player player && player.getAbilities().flying) {
            return;
        }
        Vec3 now = entity.getDeltaMovement();
        double missing = MAX_SPEED * speed - now.dot(ahead);
        if (missing <= 0) {
            return;
        }
        entity.setDeltaMovement(now.add(ahead.scale(Math.min(missing, PUSH * speed))));
        if (facing == Direction.UP && speed > 1) {
            entity.resetFallDistance();
        }
    }

    /** How many blocks in front of it are open, up to this many. Never loads a chunk. */
    private int look(Direction facing, int most) {
        BlockPos.MutableBlockPos pos = this.worldPosition.mutable();
        for (int i = 0; i < most; i++) {
            pos.move(facing);
            if (!this.level.isLoaded(pos)) {
                return i;
            }
            BlockState state = this.level.getBlockState(pos);
            if (state.isFaceSturdy(this.level, pos, facing) || state.isFaceSturdy(this.level, pos, facing.getOpposite())) {
                return i;
            }
        }
        return most;
    }
}
