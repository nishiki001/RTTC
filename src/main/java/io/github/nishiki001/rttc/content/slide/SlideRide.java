package io.github.nishiki001.rttc.content.slide;

import io.github.nishiki001.rttc.content.slide.WaterSlideBlock.Shape;
import io.github.nishiki001.rttc.machine.Carrier;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

/** Takes somebody down a water slide, faster on slopes, and throws them out at its end. In a ring it goes round until they get off. */
public class SlideRide extends Carrier {
    /** Blocks a tick: as fast as the water flows, and the most. */
    static final double FLOW = 0.25, MOST = 0.95;
    private static final double FALL = 0.022, DRAG = 0.02;
    private static final double SLOPE = Math.sqrt(2), CURVE = Math.PI / 4;
    /** Somebody who sits is drawn this much above where they really are. */
    private static final double LOWER = 0.55;
    /** Out of the end: a bit up, and so far ahead. */
    private static final double HOP = 0.15, OUT = 0.5;

    private BlockPos at = BlockPos.ZERO;
    private double part, speed = FLOW;

    public SlideRide(EntityType<?> type, Level level) {
        super(type, level);
    }

    SlideRide(ServerLevel level, BlockPos at) {
        this(ModEntities.SLIDE_RIDE.get(), level);
        this.at = at.immutable(); // entityInside gets one that changes
        setPos(WaterSlideBlock.place(at, level.getBlockState(at), 0));
    }

    double speed() {
        return this.speed;
    }

    private static double length(BlockState state) {
        return switch (state.getValue(WaterSlideBlock.SHAPE)) {
            case FLAT -> 1;
            case SLOPE -> SLOPE;
            case LEFT, RIGHT -> CURVE;
        };
    }

    @Override
    protected void carry(ServerLevel level, LivingEntity rider) {
        LevelChunk chunk = BlockNetworks.loadedChunk(level, this.at);
        BlockState state = chunk == null ? null : chunk.getBlockState(this.at);
        if (state == null || !(state.getBlock() instanceof WaterSlideBlock)) {
            letGo(rider); // somebody has broken it
            return;
        }
        this.speed = Math.min(MOST, this.speed + (state.getValue(WaterSlideBlock.SHAPE) == Shape.SLOPE ? FALL : 0) - (this.speed - FLOW) * DRAG);
        double gone = this.part * length(state) + this.speed;
        while (gone >= length(state)) {
            Direction way = state.getValue(WaterSlideBlock.FACING);
            BlockPos ahead = this.at.relative(way);
            LevelChunk next = BlockNetworks.loadedChunk(level, ahead);
            if (next == null) {
                return; // it will come
            }
            boolean on = WaterSlideBlock.leadsOn(next.getBlockState(ahead), way, false);
            if (!on && !WaterSlideBlock.leadsOn(next.getBlockState(ahead.below()), way, true)) {
                setPos(WaterSlideBlock.place(this.at, state, 1));
                throwOff(rider, Vec3.atLowerCornerOf(way.getNormal()).scale(this.speed).add(0, HOP, 0));
                level.playSound(null, this.at, SoundEvents.PLAYER_SPLASH, SoundSource.BLOCKS, 0.4F, 1);
                return;
            }
            gone -= length(state);
            this.at = on ? ahead : ahead.below();
            state = next.getBlockState(this.at);
        }
        this.part = gone / length(state);
        setPos(WaterSlideBlock.place(this.at, state, this.part));
        rider.resetFallDistance();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide && isVehicle()) {
            Vec3 moved = position().subtract(this.xo, this.yo, this.zo);
            level().addParticle(ParticleTypes.SPLASH, getX() + this.random.nextDouble() - 0.5, getY() + 0.3, getZ() + this.random.nextDouble() - 0.5, moved.x, 0.1, moved.z);
        }
    }

    @Override
    public boolean shouldRiderSit() {
        return true;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction move) {
        move.accept(passenger, getX(), getY() - LOWER, getZ());
    }

    /** Ahead of the end, or else where they are, or on top of the slide. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        BlockState state = level().getBlockState(this.at);
        if (state.getBlock() instanceof WaterSlideBlock) {
            Vec3 ahead = position().add(Vec3.atLowerCornerOf(state.getValue(WaterSlideBlock.FACING).getNormal()).scale(OUT));
            for (Vec3 place : new Vec3[] {ahead, position()}) {
                if (level().noCollision(passenger, passenger.getDimensions(passenger.getPose()).makeBoundingBox(place))) {
                    return place;
                }
            }
        }
        return Vec3.atBottomCenterOf(this.at.above());
    }

    @Override
    protected void bringToSafety(Player rider) {
        rider.moveTo(Vec3.atBottomCenterOf(this.at.above()));
    }
}
