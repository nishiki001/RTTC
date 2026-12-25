package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.machine.DrivenVehicle;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** The hook at the back of a car or of a trailer. */
public final class Hitch {
    /** behind: from the middle of what pulls it to its own. */
    public record Towed(Trailer trailer, double behind) {}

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

    /** All trailers behind it, the first one first. */
    public static List<Towed> towedBy(Entity vehicle) {
        List<Towed> trailers = new ArrayList<>();
        for (Entity at = vehicle; at instanceof Owner owner && !owner.hitch().isFree(); at = owner.hitch().trailer) {
            trailers.add(new Towed(owner.hitch().trailer, owner.hitch().back + owner.hitch().trailer.bar()));
        }
        return trailers;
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
