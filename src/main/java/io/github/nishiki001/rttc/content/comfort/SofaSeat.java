package io.github.nishiki001.rttc.content.comfort;

import io.github.nishiki001.rttc.machine.Carrier;
import io.github.nishiki001.rttc.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Holds somebody on a {@link SofaBlock} until they get up or it is gone. */
public class SofaSeat extends Carrier {
    /** The feet of somebody who sits are drawn this much above where they really are. */
    private static final double LOWER = 0.3;

    public SofaSeat(EntityType<?> type, Level level) {
        super(type, level);
    }

    SofaSeat(ServerLevel level, BlockPos sofa) {
        this(ModEntities.SOFA_SEAT.get(), level);
        setPos(sofa.getX() + 0.5, sofa.getY() + 0.2, sofa.getZ() + 0.5);
    }

    @Override
    protected void carry(ServerLevel level, LivingEntity rider) {
        if (!(level.getBlockState(blockPosition()).getBlock() instanceof SofaBlock)) {
            letGo(rider);
        }
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction move) {
        move.accept(passenger, getX(), getY() - LOWER, getZ());
    }

    @Override
    public boolean shouldRiderSit() {
        return true;
    }

    /** In front of it, or on top if there is no room. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        BlockPos sofa = blockPosition();
        BlockState state = level().getBlockState(sofa);
        if (state.getBlock() instanceof SofaBlock) {
            Vec3 front = DismountHelper.findSafeDismountLocation(passenger.getType(), level(), sofa.relative(state.getValue(SofaBlock.FACING)), false);
            if (front != null) {
                return front;
            }
        }
        return Vec3.atBottomCenterOf(sofa).add(0, 0.5, 0);
    }

    @Override
    protected void bringToSafety(Player rider) {
        rider.moveTo(getDismountLocationForPassenger(rider));
    }
}
