package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.content.thermal.Warmth;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Hot air carries gliders up, over whatever has a {@link Warmth}. Vanilla's levitation does the lifting, because then no server takes it for cheating. */
final class RisingAir {
    /** In ticks. */
    static final int INTERVAL = 5;
    /** How high it carries, in blocks for each step of warmth. A campfire on a hay bale carries twice as high, as its smoke does. */
    static final int REACH = 8;
    private static final int SIGNAL = 2, HIGHEST = 48;
    /** To each side: as wide as one flies circles. */
    static final int WIDE = 4;
    private static final int LASTS = 3 * INTERVAL, STRENGTH = 5;

    private RisingAir() {}

    static void lift(Player player) {
        if (player.tickCount % INTERVAL == 0 && carries(player.level(), player.position())) {
            player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, LASTS, STRENGTH, true, false, false));
        }
    }

    /** Whether something hot is below, with nothing but air in between. */
    static boolean carries(Level level, Vec3 at) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int top = Mth.floor(at.y), bottom = Math.max(level.getMinBuildHeight(), top - HIGHEST);
        for (int x = -WIDE; x <= WIDE; x++) {
            for (int z = -WIDE; z <= WIDE; z++) {
                pos.set(Mth.floor(at.x) + x, top, Mth.floor(at.z) + z);
                if (!level.isLoaded(pos)) {
                    continue;
                }
                BlockState state = level.getBlockState(pos);
                while (state.isAir() && pos.getY() > bottom) {
                    state = level.getBlockState(pos.move(0, -1, 0));
                }
                int warmth = Warmth.of(state);
                if (warmth > 0 && top - pos.getY() <= warmth * REACH * (state.getOptionalValue(CampfireBlock.SIGNAL_FIRE).orElse(false) ? SIGNAL : 1)) {
                    return true;
                }
            }
        }
        return false;
    }
}
