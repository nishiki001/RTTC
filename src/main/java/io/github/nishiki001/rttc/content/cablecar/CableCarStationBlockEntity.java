package io.github.nishiki001.rttc.content.cablecar;

import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.network.BlockNetworks;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * One end of a line with two cabins, like a real one: when one leaves, the one at the other end does too, and they pass each other on the way. So there is always one
 * at each end, and nobody ever has to call it.
 */
public class CableCarStationBlockEntity extends CablePostBlockEntity implements KineticMachine {
    /** In Nm, while somebody is in a cabin of this station. */
    public static final int POWER = 200;
    /** Blocks a tick at 1 rad/s, and the most: 5 and 15 a second. */
    private static final double SPEED = 0.25, FASTEST = 0.75;
    private static final int LOOK = 20;
    @Nullable
    private CableCar waiting;
    /** Left the other end together with the last one that left here. */
    @Nullable
    private CableCar coming;
    /** On their way. */
    private final List<CableCar> sent = new ArrayList<>();
    /** Pylons of a line at most, to find its other end. */
    private static final int LONGEST_LINE = 256;
    private final Spin wheel = new Spin(4);

    CableCarStationBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state, 1);
    }

    void serverTick() {
        if (Math.floorMod(this.level.getGameTime() + this.worldPosition.hashCode(), LOOK) != 0) {
            return;
        }
        this.sent.removeIf(car -> !car.isOnItsWayFrom(this.worldPosition));
        ServerLevel level = (ServerLevel) this.level;
        if ((this.waiting == null || this.waiting.isRemoved()) && this.sent.isEmpty() && (this.coming == null || this.coming.isRemoved()) && !others().isEmpty() && level.isPositionEntityTicking(this.worldPosition)) {
            this.waiting = new CableCar(level, this.worldPosition, others().getFirst());
            level.addFreshEntity(this.waiting);
        }
    }

    @Nullable
    CableCar waiting() {
        return this.waiting;
    }

    void leaves(CableCar car) {
        this.sent.add(car);
        this.waiting = null;
    }

    void expect(CableCar car) {
        this.coming = car;
    }

    /** Where the line ends, if all of it is loaded. */
    @Nullable
    CableCarStationBlockEntity otherEnd(ServerLevel level) {
        BlockPos last = this.worldPosition, post = others().isEmpty() ? null : others().getFirst();
        for (int i = 0; i < LONGEST_LINE && post != null; i++) {
            if (BlockNetworks.loadedChunk(level, post) == null || !(level.getBlockEntity(post) instanceof CablePostBlockEntity end)) {
                return null;
            }
            if (end instanceof CableCarStationBlockEntity station) {
                return station;
            }
            BlockPos before = last;
            last = post;
            post = end.others().stream().filter(pos -> !pos.equals(before)).findFirst().orElse(null);
        }
        return null;
    }

    /** One that came from the other end stays here. Returns false if there is one with somebody in it. */
    boolean takesIn(CableCar car) {
        if (this.waiting != null && !this.waiting.isRemoved()) {
            if (this.waiting.isVehicle()) {
                return false;
            }
            this.waiting.discard();
        }
        this.waiting = car;
        this.coming = null;
        return true;
    }

    /** Of a cabin, in blocks a tick, or 0 without enough power. */
    double cabinSpeed() {
        KineticNetwork network = KineticNetworks.at((ServerLevel) this.level, this.worldPosition);
        return network == null || !network.isTurning() ? 0 : Math.min(network.speed() * SPEED, FASTEST);
    }

    @Override
    public int demand() {
        return !this.sent.isEmpty() || this.waiting != null && !this.waiting.isRemoved() && this.waiting.isVehicle() ? POWER : 0;
    }

    @Nullable
    @Override
    public Component problem() {
        return others().isEmpty() ? Component.translatable("message.rttc.cable_car.no_rope") : null;
    }

    /** The cabin hangs in the wrong place now. */
    @Override
    protected void ropesChanged() {
        if (this.waiting != null) {
            this.waiting.close();
            this.waiting = null;
        }
    }

    @Override
    void clientTick() {
        this.wheel.tick(getBlockState().getValue(KineticPart.TURNING));
    }

    /** Of the wheel, in degrees, for the renderer. */
    public float angle(float partialTick) {
        return this.wheel.angle(partialTick);
    }
}
