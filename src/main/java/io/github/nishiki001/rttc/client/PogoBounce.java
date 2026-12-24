package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.games.PogoStickItem;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Throws the player up again who lands on a pogo stick. */
final class PogoBounce {
    /** What each bounce adds in the direction that the player walks, because the ground takes most of the speed. */
    private static final double FORWARD = 0.22;
    /** The highest place since the player has left the ground. */
    private static double top = Double.NEGATIVE_INFINITY;

    private PogoBounce() {}

    /** After the player has moved, because only then it is known whether that ended on the ground. */
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof LocalPlayer player)) {
            return;
        }
        if (!PogoStickItem.rides(player)) {
            top = Double.NEGATIVE_INFINITY;
        } else if (!player.onGround()) {
            top = Math.max(top, player.getY());
        } else {
            double height = player.isShiftKeyDown() ? 0 : PogoStickItem.height(top - player.getY(), player.input.jumping);
            top = Double.NEGATIVE_INFINITY;
            if (height > 0) {
                Vec3 motion = player.getDeltaMovement(), way = Vec3.directionFromRotation(0, player.getYRot()).scale(player.input.forwardImpulse > 0 ? FORWARD : 0);
                player.setDeltaMovement(motion.x + way.x, PogoStickItem.speed(height), motion.z + way.z);
                player.setOnGround(false); // or vanilla's own jump would come on top
                player.playSound(SoundEvents.SLIME_BLOCK_FALL, 0.6F, 1.4F);
            }
        }
    }
}
