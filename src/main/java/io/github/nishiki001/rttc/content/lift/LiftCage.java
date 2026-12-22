package io.github.nishiki001.rttc.content.lift;

import io.github.nishiki001.rttc.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** What hangs on the rope of a {@link WinchBlock}. It never moves by itself; whoever is inside stands. */
public class LiftCage extends Entity {
    /** In blocks. */
    public static final int HEIGHT = 2;
    private static final int PLACES = 2;
    private static final double FLOOR = 1 / 16.0;
    private static final EntityDataAccessor<BlockPos> WINCH = SynchedEntityData.defineId(LiftCage.class, EntityDataSerializers.BLOCK_POS);

    private double lerpY;
    private int lerpSteps;

    public LiftCage(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.blocksBuilding = true;
    }

    LiftCage(Level level, BlockPos winch) {
        this(ModEntities.LIFT_CAGE.get(), level);
        this.entityData.set(WINCH, winch);
    }

    public BlockPos winch() {
        return this.entityData.get(WINCH);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(WINCH, BlockPos.ZERO);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            if (this.lerpSteps > 0) {
                setPos(getX(), getY() + (this.lerpY - getY()) / this.lerpSteps--, getZ());
            }
        } else if (this.level().isLoaded(winch()) && !(this.level().getBlockEntity(winch()) instanceof WinchBlockEntity winch && winch.claim(this))) {
            discard();
        }
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        setPos(x, getY(), z);
        this.lerpY = y;
        this.lerpSteps = steps;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.isSecondaryUseActive() || !canAddPassenger(player)) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide) {
            board(player);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    void board(Entity passenger) {
        if (passenger.startRiding(this) && this.level().getBlockEntity(winch()) instanceof WinchBlockEntity winch) {
            winch.depart();
        }
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().size() < PLACES;
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction move) {
        double side = getPassengers().size() < 2 ? 0 : getPassengers().indexOf(passenger) == 0 ? -0.2 : 0.2;
        move.accept(passenger, getX() + side, getY() + FLOOR, getZ());
    }

    /** Next to the cage where there is a floor to stand on, else inside it. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        Direction first = passenger.getDirection();
        BlockPos floor = BlockPos.containing(getX(), getY() + 0.5, getZ());
        for (Direction side : new Direction[] {first, first.getClockWise(), first.getCounterClockWise(), first.getOpposite()}) {
            for (int up = 0; up >= -1; up--) {
                BlockPos pos = floor.relative(side).above(up);
                double height = this.level().getBlockFloorHeight(pos);
                AABB body = passenger.getLocalBoundsForPose(passenger.getPose());
                Vec3 at = Vec3.upFromBottomCenterOf(pos, height);
                if (DismountHelper.isBlockFloorValid(height) && DismountHelper.canDismountTo(this.level(), passenger, body.move(at))) {
                    return at;
                }
            }
        }
        return position().add(0, FLOOR, 0);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }

    /** With its rope. */
    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().expandTowards(0, Math.max(0, winch().getY() - getY() - HEIGHT), 0);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.put("winch", NbtUtils.writeBlockPos(winch()));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        NbtUtils.readBlockPos(tag, "winch").ifPresent(pos -> this.entityData.set(WINCH, pos));
    }
}
