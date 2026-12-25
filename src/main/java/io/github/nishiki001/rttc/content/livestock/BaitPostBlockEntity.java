package io.github.nishiki001.rttc.content.livestock;

import io.github.nishiki001.rttc.content.factory.ShowcaseBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

/** Once a second it calls whoever would like the bait and isn't here yet. The bait is never eaten, like the one in a player's hand. */
public class BaitPostBlockEntity extends ShowcaseBlockEntity {
    static final Item FOR_MONSTERS = Items.ROTTEN_FLESH;
    /** How far they come from. */
    public static final int RANGE = 16;
    private static final int HEIGHT = 6, INTERVAL = 20, CALLED = 16;
    private static final double NEAR = 2.5, WALK = 1.1;

    public BaitPostBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BAIT_POST.get(), pos, state);
    }

    void serverTick(ServerLevel level) {
        if (shown().isEmpty() || Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) != 0) {
            return;
        }
        Vec3 here = Vec3.atBottomCenterOf(this.worldPosition);
        List<Mob> guests = guests(level);
        guests.stream().limit(CALLED).forEach(mob -> mob.getNavigation().moveTo(here.x, here.y, here.z, WALK));
    }

    /** Whoever should set out now. Others each time, because some may not find a way. */
    List<Mob> guests(ServerLevel level) {
        if (level.hasNeighborSignal(this.worldPosition)) {
            return List.of();
        }
        List<Mob> guests = level.getEntitiesOfClass(Mob.class, new AABB(this.worldPosition).inflate(RANGE, HEIGHT, RANGE), mob -> mob.isAlive() && likes(mob) && !isHere(mob) && !isComing(mob));
        Collections.shuffle(guests);
        return guests;
    }

    private boolean likes(Mob mob) {
        if (mob.isLeashed() || mob.isPassenger() || mob.isVehicle() || mob.getTarget() != null) {
            return false;
        }
        return switch (mob) {
            case TamableAnimal pet when pet.isOrderedToSit() -> false;
            case Animal animal -> animal.isFood(shown());
            case Enemy monster -> shown().is(FOR_MONSTERS) && !mob.hasCustomName() && !mob.getType().is(Tags.EntityTypes.BOSSES);
            default -> false;
        };
    }

    private boolean isHere(Mob mob) {
        return mob.distanceToSqr(Vec3.atBottomCenterOf(this.worldPosition)) <= NEAR * NEAR;
    }

    private boolean isComing(Mob mob) {
        return mob.getNavigation().isInProgress() && this.worldPosition.equals(mob.getNavigation().getTargetPos());
    }
}
