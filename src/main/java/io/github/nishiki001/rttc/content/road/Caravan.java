package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.registry.ModItems;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent;

/** A trailer with a cupboard at its back and two beds inside. As with a sleeping bag, one still comes back to the bed at home. */
public class Caravan extends Trailer {
    public static final float WIDTH = 1.9F, HEIGHT = 2.3F;
    /** From its middle to its back. */
    public static final double HALF = 1.6;
    private static final double BAR = 2.4, BACK = 1.9;
    private static final int BEDS = 2;
    /** Within which monsters keep somebody awake, as with a bed: to the side, and up and down. */
    private static final double DANGER = 8, DANGER_HEIGHT = 5;
    private static final EntityDataAccessor<Boolean> OCCUPIED = SynchedEntityData.defineId(Caravan.class, EntityDataSerializers.BOOLEAN);

    /** Only on the server. Not saved: who comes back into the world isn't asleep any more. */
    private final Set<UUID> sleepers = new HashSet<>();

    public Caravan(EntityType<? extends Caravan> type, Level level) {
        super(type, level, BAR, BACK);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OCCUPIED, false);
    }

    public boolean isOccupied() {
        return this.entityData.get(OCCUPIED);
    }

    /** At the back is the cupboard, and everywhere else one gets into bed. */
    @Override
    protected void use(ServerPlayer player) {
        if (player.position().subtract(position()).dot(heading()) < -HALF) {
            super.use(player);
        } else {
            Component problem = sleep(player);
            if (problem != null) {
                player.displayClientMessage(problem, true);
            }
        }
    }

    /** Returns why not, or null. */
    @Nullable
    Component sleep(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos bed = blockPosition();
        if (!level.dimensionType().natural() || level.getBlockState(bed).hasProperty(HorizontalDirectionalBlock.FACING)) { // vanilla would take that for a bed
            return Component.translatable("message.rttc.sleeping_bag.not_here");
        }
        if (this.sleepers.size() >= BEDS) {
            return Component.translatable("block.minecraft.bed.occupied");
        }
        if (level.isDay()) {
            return Player.BedSleepingProblem.NOT_POSSIBLE_NOW.getMessage();
        }
        if (!player.isCreative() && isDangerous(player)) {
            return Player.BedSleepingProblem.NOT_SAFE.getMessage();
        }
        this.sleepers.add(player.getUUID()); // before vanilla asks whether they can go on
        Component problem = player.startSleepInBed(bed).left().map(Player.BedSleepingProblem::getMessage).orElse(null);
        if (!player.isSleeping()) {
            this.sleepers.remove(player.getUUID());
        }
        return problem;
    }

    boolean isDangerous(Player player) {
        AABB near = new AABB(position(), position()).inflate(DANGER, DANGER_HEIGHT, DANGER);
        return !level().getEntitiesOfClass(Monster.class, near, monster -> monster.isPreventingPlayerRest(player)).isEmpty();
    }

    private boolean isAsleepHere(Player player) {
        return player.isSleeping() && player.getSleepingPos().filter(blockPosition()::equals).isPresent();
    }

    /** There is no block to sleep on, but if the caravan is still there, that will do. */
    public static void onSleepOn(CanContinueSleepingEvent event) {
        if (event.getProblem() == Player.BedSleepingProblem.NOT_POSSIBLE_HERE && event.getEntity() instanceof ServerPlayer player && player.getSleepingPos().isPresent()
                && !player.serverLevel().getEntitiesOfClass(Caravan.class, new AABB(player.getSleepingPos().get()), caravan -> caravan.sleepers.contains(player.getUUID()) && caravan.isAsleepHere(player)).isEmpty()) {
            event.setContinueSleeping(true);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel level && !this.sleepers.isEmpty()) {
            this.sleepers.removeIf(id -> {
                if (!(level.getPlayerByUUID(id) instanceof ServerPlayer player)) {
                    return true;
                }
                if (isAsleepHere(player)) {
                    return false;
                }
                if (!player.isSleeping() && player.isAlive() && getBoundingBox().intersects(player.getBoundingBox())) {
                    letOut(player);
                }
                return true;
            });
        }
        if (!level().isClientSide) {
            this.entityData.set(OCCUPIED, !this.sleepers.isEmpty());
        }
    }

    /** Through the door on the right, or wherever else there is room. */
    private void letOut(ServerPlayer player) {
        double beside = getBbWidth() / 2 + 0.5;
        Vec3 ahead = heading(), right = new Vec3(-ahead.z, 0, ahead.x);
        for (Vec3 way : new Vec3[] {right.scale(beside), right.scale(-beside), ahead.scale(-HALF - 0.5), ahead.scale(BAR + 0.5)}) {
            for (int up = 0; up <= 1; up++) {
                Vec3 place = position().add(way).add(0, up, 0);
                if (level().noCollision(player, player.getDimensions(Pose.STANDING).makeBoundingBox(place))) {
                    player.connection.teleport(place.x, place.y, place.z, player.getYRot(), 0);
                    return;
                }
            }
        }
    }

    @Override
    protected Item getDropItem() {
        return ModItems.CARAVAN.get();
    }
}
