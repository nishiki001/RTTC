package io.github.nishiki001.rttc.multiblock;

import io.github.nishiki001.rttc.registry.ModTriggers;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;

/** Shows a player what an unfinished multiblock needs. The same for every machine. */
public final class MultiblockFeedback {
    private MultiblockFeedback() {}

    /** For a controller that was clicked: whether it is complete. If not, shows what is missing; if it is, that counts for the advancement. */
    public static <B extends Block & MultiblockController> boolean check(ServerLevel level, Player player, B controller, BlockPos pos, Direction facing) {
        if (controller.status(level, pos, facing) != MultiblockPattern.Status.FORMED) {
            show(level, player, controller.closest(level, pos, facing), pos, facing);
            return false;
        }
        if (player instanceof ServerPlayer builder) {
            ModTriggers.MULTIBLOCK.get().trigger(builder, controller);
        }
        return true;
    }

    public static void show(ServerLevel level, Player player, MultiblockPattern pattern, BlockPos controller, Direction facing) {
        List<MultiblockPattern.Problem> problems = pattern.problems(level, controller, facing);
        Map<Block, Integer> missing = new LinkedHashMap<>();
        for (MultiblockPattern.Problem problem : problems) {
            boolean clear = problem.part().block() == null;
            sparkle(level, clear ? ParticleTypes.LARGE_SMOKE : ParticleTypes.HAPPY_VILLAGER, problem.pos());
            if (!clear) {
                missing.merge(problem.part().block().get(), 1, Integer::sum);
            }
        }
        if (!missing.isEmpty()) {
            Component list = ComponentUtils.formatList(missing.entrySet(),
                    e -> Component.translatable("message.rttc.multiblock.count", e.getValue(), e.getKey().getName()));
            player.displayClientMessage(Component.translatable("message.rttc.multiblock.missing", list), true);
        } else if (!problems.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.rttc.multiblock.blocked"), true);
        } else {
            player.displayClientMessage(Component.translatable("message.rttc.multiblock.unloaded"), true);
        }
    }

    private static void sparkle(ServerLevel level, ParticleOptions particle, BlockPos p) {
        level.sendParticles(particle, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0);
    }
}
