package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.machine.DrivenVehicle;
import javax.annotation.Nullable;
import net.minecraft.world.phys.Vec3;

/** The hook at the back of a car or of a trailer. */
final class Hitch {
    /** What has one. */
    interface Owner {
        Hitch hitch();
    }

    final DrivenVehicle vehicle;
    /** In blocks from the middle of the vehicle. */
    private final double back;
    @Nullable
    private Trailer trailer;
    private long moved = -1;

    Hitch(DrivenVehicle vehicle, double back) {
        this.vehicle = vehicle;
        this.back = back;
    }

    Vec3 place() {
        return this.vehicle.position().subtract(Vec3.directionFromRotation(0, this.vehicle.getYRot()).scale(this.back));
    }

    boolean isFree() {
        return this.trailer == null || this.trailer.isRemoved() || this.trailer.tower() != this;
    }

    void pull(Trailer trailer) {
        this.trailer = trailer;
    }

    /** Whether the vehicle has already moved in this tick. */
    boolean hasMoved() {
        return this.moved == this.vehicle.level().getGameTime();
    }

    /** After the vehicle has moved. A trailer that was ticked before it has waited for that, so that it is never a tick behind. */
    void moved() {
        this.moved = this.vehicle.level().getGameTime();
        if (!isFree()) {
            this.trailer.towerMoved();
        }
    }
}
