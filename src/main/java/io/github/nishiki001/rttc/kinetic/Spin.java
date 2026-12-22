package io.github.nishiki001.rttc.kinetic;

import net.minecraft.util.Mth;

/** The angle of something that turns inside a machine; only on the client. */
public final class Spin {
    private final float degreesPerTick;
    private float angle, lastAngle;

    public Spin(float degreesPerTick) {
        this.degreesPerTick = degreesPerTick;
    }

    public void tick(boolean turning) {
        this.lastAngle = this.angle;
        if (turning) {
            this.angle += this.degreesPerTick;
            if (this.angle >= 360) {
                this.angle -= 360;
                this.lastAngle -= 360;
            }
        }
    }

    /** In degrees. */
    public float angle(float partialTick) {
        return Mth.lerp(partialTick, this.lastAngle, this.angle);
    }
}
