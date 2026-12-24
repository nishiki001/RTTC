package io.github.nishiki001.rttc.content.comfort;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.level.SleepFinishedTimeEvent;

/** For a nap by day: whoever sleeps in it wakes up in the evening. */
public class HammockBlock extends SleepingBagBlock {
    /** The time of day from which one can sleep in a bed. */
    public static final long EVENING = 12542;
    private static final long DAY = Level.TICKS_PER_DAY;
    private static final double LYING = 8 / 16.0;
    private static final VoxelShape SHAPE = box(0, 0, 0, 16, 8, 16);

    public HammockBlock(Properties properties) {
        super(properties);
    }

    @Override
    public double lying() {
        return LYING;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && !level.isDay() && !player.isSecondaryUseActive() && canSetSpawn(level)) {
            player.displayClientMessage(Component.translatable("message.rttc.hammock.not_now"), true);
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    /** The other way round than in a bed. */
    public static void onSleep(CanPlayerSleepEvent event) {
        if (event.getState().getBlock() instanceof HammockBlock) {
            if (!event.getLevel().isDay()) {
                event.setProblem(Player.BedSleepingProblem.OTHER_PROBLEM);
            } else if (event.getProblem() == Player.BedSleepingProblem.NOT_POSSIBLE_NOW) {
                event.setProblem(null);
            }
        }
    }

    /** Until it gets dark. */
    public static void onSleepOn(CanContinueSleepingEvent event) {
        if (isIn(event.getEntity())) {
            event.setContinueSleeping(event.getEntity().level().isDay());
        }
    }

    /** By day nobody sleeps in anything else. */
    public static void onSlept(SleepFinishedTimeEvent event) {
        if (event.getLevel() instanceof ServerLevel level && level.players().stream().anyMatch(HammockBlock::isIn)) {
            long now = level.getDayTime(), evening = now - Math.floorMod(now, DAY) + EVENING;
            event.setTimeAddition(evening > now ? evening : evening + DAY);
        }
    }

    private static boolean isIn(LivingEntity sleeper) {
        return sleeper.getSleepingPos().map(pos -> sleeper.level().getBlockState(pos).getBlock() instanceof HammockBlock).orElse(false);
    }
}
