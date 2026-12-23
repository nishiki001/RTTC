package io.github.nishiki001.rttc.content.raid;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.nishiki001.rttc.registry.ModAttachments;
import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

/** Which siren a monster has come for, and in which of its raids. */
public record Raider(BlockPos siren, long raid) {
    public static final Raider NOBODY = new Raider(BlockPos.ZERO, 0);
    public static final Codec<Raider> CODEC = RecordCodecBuilder.create(i -> i.group(BlockPos.CODEC.fieldOf("siren").forGetter(Raider::siren), Codec.LONG.fieldOf("raid").forGetter(Raider::raid)).apply(i, Raider::new));

    /** Also after a reload, which forgets goals. */
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && event.getEntity() instanceof PathfinderMob mob && mob.hasData(ModAttachments.RAIDER)) {
            mob.goalSelector.addGoal(1, new March(mob, mob.getData(ModAttachments.RAIDER)));
        }
    }

    /** Dead, or gone in any other way than with its chunk. */
    public static void onLeave(EntityLeaveLevelEvent event) {
        Entity.RemovalReason reason = event.getEntity().getRemovalReason();
        if (!event.getLevel().isClientSide && reason != null && (reason.shouldDestroy() || reason == Entity.RemovalReason.CHANGED_DIMENSION) && event.getEntity().hasData(ModAttachments.RAIDER)) {
            Raider raider = event.getEntity().getData(ModAttachments.RAIDER);
            if (raider.siren(event.getLevel()) instanceof RaidSirenBlockEntity siren) {
                siren.raiderGone(raider.raid);
            }
        }
    }

    static void poof(Mob mob) {
        ((ServerLevel) mob.level()).sendParticles(ParticleTypes.POOF, mob.getX(), mob.getY(0.5), mob.getZ(), 20, 0.3, 0.5, 0.3, 0.02);
    }

    /** Only while it is loaded and this raid goes on. */
    @Nullable
    private RaidSirenBlockEntity siren(Level level) {
        return level.isLoaded(this.siren) && level.getBlockEntity(this.siren) instanceof RaidSirenBlockEntity siren && siren.isRaid(this.raid) ? siren : null;
    }

    /** To the siren and at it, as long as there is nobody to fight. When the raid is over, it leaves. */
    private static final class March extends Goal {
        private static final int STRIKE = 20;
        /** From the middle of the siren, in blocks. */
        private static final double REACH = 2.2;
        /** Strikes without getting nearer until it tries another way, as from a cliff or a roof. */
        private static final int PATIENCE = 15;
        private final PathfinderMob mob;
        private final Raider raider;
        private int wait;
        /** How near it has come, and how many strikes ago that was. */
        private double nearest = Double.MAX_VALUE;
        private int stuck;

        March(PathfinderMob mob, Raider raider) {
            this.mob = mob;
            this.raider = raider;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.mob.level().isLoaded(this.raider.siren) && this.raider.siren(this.mob.level()) == null) {
                poof(this.mob);
                this.mob.discard();
                return false;
            }
            return this.mob.getTarget() == null;
        }

        @Override
        public void tick() { // every other tick
            RaidSirenBlockEntity siren = this.raider.siren(this.mob.level());
            if (siren == null || (this.wait -= 2) > 0) {
                return;
            }
            this.wait = STRIKE;
            Vec3 middle = Vec3.atCenterOf(this.raider.siren);
            double distance = this.mob.position().distanceTo(middle);
            if (distance < this.nearest - 1) {
                this.nearest = distance;
                this.stuck = 0;
            } else if (++this.stuck > PATIENCE && siren.startAgain(this.mob, distance)) {
                this.nearest = Double.MAX_VALUE;
                this.stuck = 0;
                return;
            }
            if (this.mob.getBoundingBox().distanceToSqr(middle) < REACH * REACH) {
                this.mob.getNavigation().stop();
                this.mob.getLookControl().setLookAt(middle);
                this.mob.swing(InteractionHand.MAIN_HAND);
                siren.strike();
            } else if (this.mob.getNavigation().isDone()) {
                this.mob.getNavigation().moveTo(middle.x, middle.y, middle.z, 1);
            }
        }

        @Override
        public void stop() {
            this.mob.getNavigation().stop();
        }
    }
}
