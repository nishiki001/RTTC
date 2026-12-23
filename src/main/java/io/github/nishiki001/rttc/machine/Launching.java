package io.github.nishiki001.rttc.machine;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** For everything that throws whoever stands on it. */
public final class Launching {
    private Launching() {}

    /** Like with a wind charge, only the part of the fall below this place hurts a player. */
    public static void launch(Entity rider, Vec3 motion) {
        rider.setDeltaMovement(motion);
        rider.setOnGround(false);
        rider.resetFallDistance();
        rider.hurtMarked = true;
        if (rider instanceof Player player) {
            player.currentImpulseImpactPos = player.position();
            player.setIgnoreFallDamageFromCurrentImpulse(true);
        }
    }
}
