package io.github.nishiki001.rttc.kinetic;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A source that looks at its surroundings now and then, and is drawn turning. */
public abstract class RotorBlockEntity extends BlockEntity implements KineticMachine {
    private static final int UPDATE_INTERVAL = 10;
    private static final float DEGREES_PER_TICK = 3; // at 1 rad/s
    private static final float CATCH_UP = 1.5F;

    private final int checkInterval;
    private final float symmetry;
    private boolean checked;
    private float angle, lastAngle; // client only

    /** checkInterval in ticks; symmetry is after how many degrees it looks the same. */
    protected RotorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int checkInterval, float symmetry) {
        super(type, pos, state);
        this.checkInterval = checkInterval;
        this.symmetry = symmetry;
    }

    /** Finds out how much power there is. Returns false, and changes nothing, if some of the surroundings aren't loaded. */
    protected abstract boolean check(ServerLevel level);

    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        long time = level.getGameTime() + (this.worldPosition.hashCode() & 0xFF); // not all in the same tick
        if (!this.checked || time % this.checkInterval == 0) {
            this.checked |= check(level);
        }
        if (time % UPDATE_INTERVAL == 0) { // so that shafts turn and strain even when nothing uses the power
            KineticNetwork network = KineticNetworks.at(level, this.worldPosition);
            if (network != null) {
                network.update();
            }
        }
    }

    /** All rotors follow the level's clock, so they turn as one. One that starts somewhere else catches up smoothly. */
    public void clientTick() {
        this.lastAngle = this.angle;
        BlockState state = getBlockState();
        if (state.getValue(KineticPart.TURNING)) {
            float step = (state.getValue(KineticPart.REVERSED) ? -DEGREES_PER_TICK : DEGREES_PER_TICK) * speed();
            float clock = this.level.getGameTime() % (long) (360 / DEGREES_PER_TICK) * step;
            float behind = Mth.positiveModulo(clock - this.angle - step + this.symmetry / 2, this.symmetry) - this.symmetry / 2;
            this.angle += step + Mth.clamp(behind, -CATCH_UP, CATCH_UP);
            if (Math.abs(this.angle) >= 360) {
                float turn = Math.copySign(360, this.angle);
                this.angle -= turn;
                this.lastAngle -= turn;
            }
        }
    }

    /** Degrees around the axis, for the renderer. */
    public float angle(float partialTick) {
        return this.lastAngle + (this.angle - this.lastAngle) * partialTick;
    }
}
